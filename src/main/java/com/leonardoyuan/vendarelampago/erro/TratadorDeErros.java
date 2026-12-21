package com.leonardoyuan.vendarelampago.erro;

import com.leonardoyuan.vendarelampago.pedido.EstoqueInsuficienteException;
import com.leonardoyuan.vendarelampago.pedido.PedidoNaoEncontradoException;
import com.leonardoyuan.vendarelampago.produto.ProdutoNaoEncontradoException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/**
 * Converte exceções em respostas HTTP no formato padrão Problem Details (RFC 9457).
 * Herdar de {@link ResponseEntityExceptionHandler} já cobre os erros do próprio Spring
 * (JSON malformado, tipo errado na URL, método não suportado etc.).
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

	@ExceptionHandler({ProdutoNaoEncontradoException.class, PedidoNaoEncontradoException.class})
	ProblemDetail naoEncontrado(RuntimeException ex) {
		return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
	}

	@ExceptionHandler(EstoqueInsuficienteException.class)
	ProblemDetail estoqueInsuficiente(EstoqueInsuficienteException ex) {
		return problema(HttpStatus.CONFLICT, "Estoque insuficiente", ex.getMessage());
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

		Map<String, String> erros = new TreeMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

		ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
				"Um ou mais campos estão inválidos");
		problema.setProperty("erros", erros);
		return ResponseEntity.badRequest().body(problema);
	}

	private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
		problema.setTitle(titulo);
		return problema;
	}

}
