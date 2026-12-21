package com.leonardoyuan.vendarelampago.produto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Produtos")
@RestController
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

	private final ProdutoService produtoService;

	@Operation(summary = "Cadastra um produto com estoque inicial")
	@ApiResponse(responseCode = "201", description = "Produto criado")
	@ApiResponse(responseCode = "400", description = "Dados inválidos")
	@PostMapping
	public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody CriarProdutoRequest request) {
		Produto produto = produtoService.criar(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(produto.getId())
				.toUri();
		return ResponseEntity.created(location).body(ProdutoResponse.de(produto));
	}

	@Operation(summary = "Consulta um produto e seu estoque atual")
	@ApiResponse(responseCode = "200", description = "Produto encontrado")
	@ApiResponse(responseCode = "404", description = "Produto não encontrado")
	@GetMapping("/{id}")
	public ProdutoResponse buscar(@PathVariable Long id) {
		return ProdutoResponse.de(produtoService.buscar(id));
	}

}
