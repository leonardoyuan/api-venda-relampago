package com.leonardoyuan.vendarelampago.pedido;

import com.leonardoyuan.vendarelampago.TestcontainersConfiguration;
import com.leonardoyuan.vendarelampago.produto.Produto;
import com.leonardoyuan.vendarelampago.produto.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * Testes contra um Postgres real (Testcontainers): concorrência e transação
 * dependem do comportamento do banco, então não dá para testar com mock.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CompraServiceIntegrationTest {

	@Autowired
	private CompraService compraService;

	@Autowired
	private ProdutoRepository produtoRepository;

	@MockitoSpyBean
	private PedidoRepository pedidoRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	@DisplayName("50 compradores simultâneos disputando 10 unidades: exatamente 10 vendas")
	void naoVendeMaisDoQueOEstoqueComComprasSimultaneas() throws Exception {
		Long produtoId = criarProduto(10);

		ResultadoDisputa resultado = dispararComprasSimultaneas(produtoId, 50, 1);

		assertThat(resultado.errosInesperados()).isEmpty();
		assertThat(resultado.vendas()).isEqualTo(10);
		assertThat(resultado.recusadasPorFaltaDeEstoque()).isEqualTo(40);
		assertThat(estoqueDe(produtoId)).isZero();
		assertThat(pedidosDe(produtoId)).isEqualTo(10);
	}

	@Test
	@DisplayName("Compras de 3 unidades disputando 10: vende 3 pedidos e sobra 1 unidade")
	void naoVendePedidoMaiorQueOEstoqueRestante() throws Exception {
		Long produtoId = criarProduto(10);

		ResultadoDisputa resultado = dispararComprasSimultaneas(produtoId, 20, 3);

		assertThat(resultado.errosInesperados()).isEmpty();
		assertThat(resultado.vendas()).isEqualTo(3);
		assertThat(resultado.recusadasPorFaltaDeEstoque()).isEqualTo(17);
		assertThat(estoqueDe(produtoId)).isEqualTo(1);
		assertThat(pedidosDe(produtoId)).isEqualTo(3);
	}

	@Test
	@DisplayName("Se salvar o pedido falhar, a baixa de estoque é desfeita (rollback)")
	void desfazBaixaDeEstoqueQuandoSalvarPedidoFalha() {
		Long produtoId = criarProduto(5);
		doThrow(new RuntimeException("falha simulada ao salvar pedido"))
				.when(pedidoRepository).save(any(Pedido.class));

		assertThatThrownBy(() -> compraService.comprar(produtoId, 2))
				.hasMessage("falha simulada ao salvar pedido");

		assertThat(estoqueDe(produtoId)).isEqualTo(5);
		assertThat(pedidosDe(produtoId)).isZero();
	}

	/**
	 * Dispara várias compras em paralelo. Todas as threads esperam a mesma "largada"
	 * (CountDownLatch) para começar juntas e maximizar a disputa pelo estoque.
	 */
	private ResultadoDisputa dispararComprasSimultaneas(Long produtoId, int compradores, int quantidadePorCompra)
			throws InterruptedException {
		CountDownLatch largada = new CountDownLatch(1);
		AtomicInteger vendas = new AtomicInteger();
		AtomicInteger recusadas = new AtomicInteger();
		List<Throwable> errosInesperados = Collections.synchronizedList(new ArrayList<>());

		try (ExecutorService executor = Executors.newFixedThreadPool(compradores)) {
			for (int i = 0; i < compradores; i++) {
				executor.submit(() -> {
					try {
						largada.await();
						compraService.comprar(produtoId, quantidadePorCompra);
						vendas.incrementAndGet();
					} catch (EstoqueInsuficienteException e) {
						recusadas.incrementAndGet();
					} catch (Throwable t) {
						errosInesperados.add(t);
					}
				});
			}
			largada.countDown();
		} // close() espera todas as threads terminarem

		return new ResultadoDisputa(vendas.get(), recusadas.get(), errosInesperados);
	}

	private record ResultadoDisputa(int vendas, int recusadasPorFaltaDeEstoque, List<Throwable> errosInesperados) {
	}

	private Long criarProduto(int estoque) {
		return produtoRepository.save(new Produto("iPhone", new BigDecimal("5000.00"), estoque)).getId();
	}

	private int estoqueDe(Long produtoId) {
		return jdbcTemplate.queryForObject("SELECT estoque FROM produto WHERE id = ?", Integer.class, produtoId);
	}

	private int pedidosDe(Long produtoId) {
		return jdbcTemplate.queryForObject("SELECT count(*) FROM pedido WHERE produto_id = ?", Integer.class, produtoId);
	}

}
