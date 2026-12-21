package com.leonardoyuan.vendarelampago.pedido;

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

@Tag(name = "Pedidos")
@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

	private final CompraService compraService;
	private final PedidoService pedidoService;

	@Operation(summary = "Compra um produto",
			description = "Baixa o estoque e cria o pedido numa única transação. Seguro para compras simultâneas.")
	@ApiResponse(responseCode = "201", description = "Pedido criado")
	@ApiResponse(responseCode = "400", description = "Dados inválidos")
	@ApiResponse(responseCode = "404", description = "Produto não encontrado")
	@ApiResponse(responseCode = "409", description = "Estoque insuficiente")
	@PostMapping
	public ResponseEntity<PedidoResponse> comprar(@Valid @RequestBody CriarPedidoRequest request) {
		Pedido pedido = compraService.comprar(request.produtoId(), request.quantidade());
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(pedido.getId())
				.toUri();
		return ResponseEntity.created(location).body(PedidoResponse.de(pedido));
	}

	@Operation(summary = "Consulta um pedido")
	@ApiResponse(responseCode = "200", description = "Pedido encontrado")
	@ApiResponse(responseCode = "404", description = "Pedido não encontrado")
	@GetMapping("/{id}")
	public PedidoResponse buscar(@PathVariable Long id) {
		return PedidoResponse.de(pedidoService.buscar(id));
	}

}
