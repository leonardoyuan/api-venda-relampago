package com.leonardoyuan.vendarelampago.pedido;

public class EstoqueInsuficienteException extends RuntimeException {

	public EstoqueInsuficienteException(Long produtoId, int quantidadeSolicitada) {
		super("Estoque insuficiente para o produto %d (quantidade solicitada: %d)"
				.formatted(produtoId, quantidadeSolicitada));
	}

}
