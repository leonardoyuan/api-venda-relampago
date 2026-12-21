package com.leonardoyuan.vendarelampago.pedido;

import java.math.BigDecimal;
import java.time.Instant;

public record PedidoResponse(Long id, Long produtoId, Integer quantidade, BigDecimal valorTotal, Instant criadoEm) {

	public static PedidoResponse de(Pedido pedido) {
		return new PedidoResponse(
				pedido.getId(),
				pedido.getProduto().getId(),
				pedido.getQuantidade(),
				pedido.getValorTotal(),
				pedido.getCriadoEm());
	}

}
