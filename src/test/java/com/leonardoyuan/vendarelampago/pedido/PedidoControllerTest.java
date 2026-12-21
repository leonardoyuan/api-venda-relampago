package com.leonardoyuan.vendarelampago.pedido;

import com.leonardoyuan.vendarelampago.produto.Produto;
import com.leonardoyuan.vendarelampago.produto.ProdutoNaoEncontradoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa só a camada HTTP: rotas, status, validação e formato dos erros.
 * Os services são mocks, então não sobe banco.
 */
@WebMvcTest(PedidoController.class)
class PedidoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CompraService compraService;

	@MockitoBean
	private PedidoService pedidoService;

	@Test
	@DisplayName("POST /pedidos válido: 201 com Location e o pedido no corpo")
	void comprarRetorna201() throws Exception {
		when(compraService.comprar(1L, 2)).thenReturn(pedido(10L, 1L, 2));

		mockMvc.perform(post("/pedidos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId": 1, "quantidade": 2}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/pedidos/10"))
				.andExpect(jsonPath("$.id").value(10))
				.andExpect(jsonPath("$.produtoId").value(1))
				.andExpect(jsonPath("$.quantidade").value(2))
				.andExpect(jsonPath("$.valorTotal").value(9999.80));
	}

	@Test
	@DisplayName("POST /pedidos sem estoque: 409")
	void comprarSemEstoqueRetorna409() throws Exception {
		when(compraService.comprar(1L, 1)).thenThrow(new EstoqueInsuficienteException(1L, 1));

		mockMvc.perform(post("/pedidos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId": 1, "quantidade": 1}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.title").value("Estoque insuficiente"))
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	@DisplayName("POST /pedidos com produto inexistente: 404")
	void comprarProdutoInexistenteRetorna404() throws Exception {
		when(compraService.comprar(99L, 1)).thenThrow(new ProdutoNaoEncontradoException(99L));

		mockMvc.perform(post("/pedidos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"produtoId": 99, "quantidade": 1}
								"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Produto 99 não encontrado"));
	}

	@Test
	@DisplayName("POST /pedidos inválido: 400 listando cada campo, sem chamar o service")
	void comprarComDadosInvalidosRetorna400() throws Exception {
		mockMvc.perform(post("/pedidos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantidade": 6}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Dados inválidos"))
				.andExpect(jsonPath("$.erros.produtoId").value("é obrigatório"))
				.andExpect(jsonPath("$.erros.quantidade").value("deve ser no máximo 5 por pedido"));

		verifyNoInteractions(compraService);
	}

	@Test
	@DisplayName("POST /pedidos com JSON malformado: 400")
	void comprarComJsonMalformadoRetorna400() throws Exception {
		mockMvc.perform(post("/pedidos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"produtoId\":"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(compraService);
	}

	@Test
	@DisplayName("GET /pedidos/{id} existente: 200")
	void buscarRetorna200() throws Exception {
		when(pedidoService.buscar(10L)).thenReturn(pedido(10L, 1L, 2));

		mockMvc.perform(get("/pedidos/10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(10))
				.andExpect(jsonPath("$.produtoId").value(1));
	}

	@Test
	@DisplayName("GET /pedidos/{id} inexistente: 404")
	void buscarInexistenteRetorna404() throws Exception {
		when(pedidoService.buscar(anyLong())).thenThrow(new PedidoNaoEncontradoException(99L));

		mockMvc.perform(get("/pedidos/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Recurso não encontrado"));
	}

	private static Pedido pedido(Long id, Long produtoId, int quantidade) {
		Produto produto = new Produto("iPhone", new BigDecimal("4999.90"), 10);
		ReflectionTestUtils.setField(produto, "id", produtoId);
		Pedido pedido = new Pedido(produto, quantidade);
		ReflectionTestUtils.setField(pedido, "id", id);
		return pedido;
	}

}
