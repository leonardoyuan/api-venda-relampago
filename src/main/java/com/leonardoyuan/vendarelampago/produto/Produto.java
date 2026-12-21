package com.leonardoyuan.vendarelampago.produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "produto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Produto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String nome;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal preco;

	/**
	 * Sem setter de propósito: o estoque só é alterado por um UPDATE atômico no banco,
	 * nunca lendo o valor, mudando em memória e salvando de volta (isso causaria race condition).
	 */
	@Column(nullable = false)
	private Integer estoque;

	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	public Produto(String nome, BigDecimal preco, int estoque) {
		this.nome = nome;
		this.preco = preco;
		this.estoque = estoque;
		this.criadoEm = Instant.now();
	}

}
