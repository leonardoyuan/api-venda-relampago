package com.leonardoyuan.vendarelampago.produto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProdutoService produtoService;

	@Test
	@DisplayName("POST /produtos válido: 201 com Location e o produto no corpo")
	void criarRetorna201() throws Exception {
		when(produtoService.criar(any())).thenReturn(produto(1L));

		mockMvc.perform(post("/produtos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome": "iPhone 17", "preco": 4999.90, "estoque": 10}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/produtos/1"))
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nome").value("iPhone 17"))
				.andExpect(jsonPath("$.estoque").value(10));
	}

	@Test
	@DisplayName("POST /produtos inválido: 400 listando cada campo, sem chamar o service")
	void criarComDadosInvalidosRetorna400() throws Exception {
		mockMvc.perform(post("/produtos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nome": "", "preco": 10.999, "estoque": -1}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.nome").value("é obrigatório"))
				.andExpect(jsonPath("$.erros.preco").value("deve ter no máximo 2 casas decimais"))
				.andExpect(jsonPath("$.erros.estoque").value("não pode ser negativo"));

		verifyNoInteractions(produtoService);
	}

	@Test
	@DisplayName("GET /produtos/{id} existente: 200 com estoque atual")
	void buscarRetorna200() throws Exception {
		when(produtoService.buscar(1L)).thenReturn(produto(1L));

		mockMvc.perform(get("/produtos/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("iPhone 17"))
				.andExpect(jsonPath("$.estoque").value(10));
	}

	@Test
	@DisplayName("GET /produtos/{id} inexistente: 404")
	void buscarInexistenteRetorna404() throws Exception {
		when(produtoService.buscar(99L)).thenThrow(new ProdutoNaoEncontradoException(99L));

		mockMvc.perform(get("/produtos/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Produto 99 não encontrado"));
	}

	@Test
	@DisplayName("GET /produtos/{id} com id não numérico: 400")
	void buscarComIdInvalidoRetorna400() throws Exception {
		mockMvc.perform(get("/produtos/abc"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(produtoService);
	}

	private static Produto produto(Long id) {
		Produto produto = new Produto("iPhone 17", new BigDecimal("4999.90"), 10);
		ReflectionTestUtils.setField(produto, "id", id);
		return produto;
	}

}
