package com.leonardoyuan.vendarelampago.produto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CriarProdutoRequest(

		@Schema(example = "iPhone 17")
		@NotBlank(message = "é obrigatório")
		@Size(max = 120, message = "deve ter no máximo 120 caracteres")
		String nome,

		@Schema(example = "4999.90")
		@NotNull(message = "é obrigatório")
		@DecimalMin(value = "0.01", message = "deve ser maior que zero")
		@Digits(integer = 10, fraction = 2, message = "deve ter no máximo 2 casas decimais")
		BigDecimal preco,

		@Schema(example = "10")
		@NotNull(message = "é obrigatório")
		@PositiveOrZero(message = "não pode ser negativo")
		Integer estoque
) {
}
