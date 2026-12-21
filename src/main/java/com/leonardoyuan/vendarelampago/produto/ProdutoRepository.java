package com.leonardoyuan.vendarelampago.produto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

	/**
	 * Baixa o estoque de forma atômica: a verificação ({@code estoque >= quantidade}) e a
	 * subtração acontecem no mesmo comando, dentro do banco.
	 * <p>
	 * O Postgres trava a linha durante o UPDATE. Se duas transações disputam o mesmo produto,
	 * a segunda espera a primeira terminar e reavalia o WHERE com o estoque já atualizado,
	 * então é impossível vender mais do que existe.
	 *
	 * @return quantidade de linhas alteradas: 1 se a baixa foi feita, 0 se o produto não existe
	 *         ou não tem estoque suficiente
	 */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("""
			UPDATE Produto p
			   SET p.estoque = p.estoque - :quantidade
			 WHERE p.id = :id
			   AND p.estoque >= :quantidade
			""")
	int baixarEstoque(@Param("id") Long id, @Param("quantidade") int quantidade);

}
