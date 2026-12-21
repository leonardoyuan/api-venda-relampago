package com.leonardoyuan.vendarelampago.produto;

public class ProdutoNaoEncontradoException extends RuntimeException {

	public ProdutoNaoEncontradoException(Long produtoId) {
		super("Produto %d não encontrado".formatted(produtoId));
	}

}
