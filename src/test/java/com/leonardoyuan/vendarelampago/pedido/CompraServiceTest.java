package com.leonardoyuan.vendarelampago.pedido;

import com.leonardoyuan.vendarelampago.produto.Produto;
import com.leonardoyuan.vendarelampago.produto.ProdutoNaoEncontradoException;
import com.leonardoyuan.vendarelampago.produto.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Testa as regras do CompraService isoladas do banco.
 * O comportamento sob concorrência real está em {@link CompraServiceIntegrationTest}.
 */
@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

	private static final Long PRODUTO_ID = 1L;

	@Mock
	private ProdutoRepository produtoRepository;

	@Mock
	private PedidoRepository pedidoRepository;

	@InjectMocks
	private CompraService compraService;

	@Test
	@DisplayName("Com estoque suficiente, cria o pedido com o valor total calculado")
	void criaPedidoQuandoHaEstoque() {
		Produto produto = new Produto("iPhone", new BigDecimal("4999.90"), 10);
		when(produtoRepository.baixarEstoque(PRODUTO_ID, 2)).thenReturn(1);
		when(produtoRepository.findById(PRODUTO_ID)).thenReturn(Optional.of(produto));
		when(pedidoRepository.save(any(Pedido.class))).thenAnswer(chamada -> chamada.getArgument(0));

		Pedido pedido = compraService.comprar(PRODUTO_ID, 2);

		assertThat(pedido.getProduto()).isSameAs(produto);
		assertThat(pedido.getQuantidade()).isEqualTo(2);
		assertThat(pedido.getValorTotal()).isEqualByComparingTo("9999.80");
	}

	@Test
	@DisplayName("Sem estoque suficiente, recusa a compra e não cria pedido")
	void recusaQuandoEstoqueInsuficiente() {
		when(produtoRepository.baixarEstoque(PRODUTO_ID, 3)).thenReturn(0);
		when(produtoRepository.existsById(PRODUTO_ID)).thenReturn(true);

		assertThatThrownBy(() -> compraService.comprar(PRODUTO_ID, 3))
				.isInstanceOf(EstoqueInsuficienteException.class);

		verify(pedidoRepository, never()).save(any());
	}

	@Test
	@DisplayName("Produto inexistente: lança ProdutoNaoEncontrado em vez de estoque insuficiente")
	void recusaQuandoProdutoNaoExiste() {
		when(produtoRepository.baixarEstoque(PRODUTO_ID, 1)).thenReturn(0);
		when(produtoRepository.existsById(PRODUTO_ID)).thenReturn(false);

		assertThatThrownBy(() -> compraService.comprar(PRODUTO_ID, 1))
				.isInstanceOf(ProdutoNaoEncontradoException.class);

		verify(pedidoRepository, never()).save(any());
	}

	@Test
	@DisplayName("Quantidade zero ou negativa é recusada antes de tocar no banco")
	void recusaQuantidadeInvalida() {
		assertThatThrownBy(() -> compraService.comprar(PRODUTO_ID, 0))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> compraService.comprar(PRODUTO_ID, -1))
				.isInstanceOf(IllegalArgumentException.class);

		verify(produtoRepository, never()).baixarEstoque(anyLong(), anyInt());
		verifyNoInteractions(pedidoRepository);
	}

}
