package com.leonardoyuan.vendarelampago.pedido;

public class PedidoNaoEncontradoException extends RuntimeException {

	public PedidoNaoEncontradoException(Long pedidoId) {
		super("Pedido %d não encontrado".formatted(pedidoId));
	}

}
