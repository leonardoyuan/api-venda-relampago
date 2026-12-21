package com.leonardoyuan.vendarelampago.pedido;

import com.leonardoyuan.vendarelampago.produto.Produto;
import com.leonardoyuan.vendarelampago.produto.ProdutoNaoEncontradoException;
import com.leonardoyuan.vendarelampago.produto.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompraService {

	private final ProdutoRepository produtoRepository;
	private final PedidoRepository pedidoRepository;

	/**
	 * Baixa o estoque e registra o pedido na mesma transação.
	 * <p>
	 * Se qualquer passo falhar (ex.: erro ao salvar o pedido), a transação faz rollback
	 * e a baixa de estoque é desfeita: nunca fica estoque baixado sem pedido, nem pedido sem estoque.
	 */
	@Transactional
	public Pedido comprar(Long produtoId, int quantidade) {
		if (quantidade <= 0) {
			throw new IllegalArgumentException("A quantidade deve ser maior que zero");
		}

		int linhasAlteradas = produtoRepository.baixarEstoque(produtoId, quantidade);

		if (linhasAlteradas == 0) {
			// O UPDATE não diz por que falhou, então descobrimos aqui para dar o erro certo.
			if (!produtoRepository.existsById(produtoId)) {
				throw new ProdutoNaoEncontradoException(produtoId);
			}
			throw new EstoqueInsuficienteException(produtoId, quantidade);
		}

		Produto produto = produtoRepository.findById(produtoId)
				.orElseThrow(() -> new ProdutoNaoEncontradoException(produtoId));

		return pedidoRepository.save(new Pedido(produto, quantidade));
	}

}
