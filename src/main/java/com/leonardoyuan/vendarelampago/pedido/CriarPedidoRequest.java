package com.leonardoyuan.vendarelampago.pedido;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CriarPedidoRequest(

		@Schema(example = "1")
		@NotNull(message = "é obrigatório")
		Long produtoId,

		@Schema(example = "1", description = "Limite de " + CriarPedidoRequest.MAXIMO_POR_PEDIDO + " unidades por pedido")
		@NotNull(message = "é obrigatório")
		@Min(value = 1, message = "deve ser no mínimo 1")
		@Max(value = CriarPedidoRequest.MAXIMO_POR_PEDIDO, message = "deve ser no máximo {value} por pedido")
		Integer quantidade
) {

	/** Regra da venda relâmpago: limita unidades por pedido para o estoque não ir todo para um comprador só. */
	public static final int MAXIMO_POR_PEDIDO = 5;

}
