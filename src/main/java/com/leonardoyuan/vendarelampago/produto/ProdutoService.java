package com.leonardoyuan.vendarelampago.produto;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProdutoService {

	private final ProdutoRepository produtoRepository;

	@Transactional
	public Produto criar(CriarProdutoRequest request) {
		return produtoRepository.save(new Produto(request.nome(), request.preco(), request.estoque()));
	}

	@Transactional(readOnly = true)
	public Produto buscar(Long id) {
		return produtoRepository.findById(id)
				.orElseThrow(() -> new ProdutoNaoEncontradoException(id));
	}

}
