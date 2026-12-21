package com.leonardoyuan.vendarelampago.produto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProdutoResponse(Long id, String nome, BigDecimal preco, Integer estoque, Instant criadoEm) {

	public static ProdutoResponse de(Produto produto) {
		return new ProdutoResponse(
				produto.getId(),
				produto.getNome(),
				produto.getPreco(),
				produto.getEstoque(),
				produto.getCriadoEm());
	}

}
