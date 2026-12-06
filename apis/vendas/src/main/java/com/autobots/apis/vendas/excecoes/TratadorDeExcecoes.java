package com.autobots.apis.vendas.excecoes;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

@RestControllerAdvice
public class TratadorDeExcecoes {

	// 401, 403, 404... do automanager: devolve o mesmo status e corpo
	@ExceptionHandler(HttpStatusCodeException.class)
	public ResponseEntity<String> tratarRemoto(HttpStatusCodeException e) {
		String corpo = e.getResponseBodyAsString();
		if (corpo == null || corpo.isBlank()) {
			corpo = "{\"erro\": \"Erro no automanager\"}";
		}
		return ResponseEntity.status(e.getStatusCode()).contentType(MediaType.APPLICATION_JSON).body(corpo);
	}

	// automanager fora do ar ou lento (conexão recusada, timeout) → 503
	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<Map<String, String>> tratarIndisponivel(ResourceAccessException e) {
		return erro(HttpStatus.SERVICE_UNAVAILABLE, "Serviço automanager indisponível");
	}

	// parâmetro de consulta inválido (ex: data fora do formato yyyy-MM-dd) → 400
	@ExceptionHandler(ParametroInvalidoException.class)
	public ResponseEntity<Map<String, String>> tratarParametro(ParametroInvalidoException e) {
		return erro(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> tratarGenerico(Exception e) {
		e.printStackTrace();
		return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro inesperado no servidor");
	}

	private ResponseEntity<Map<String, String>> erro(HttpStatus status, String mensagem) {
		Map<String, String> corpo = new LinkedHashMap<>();
		corpo.put("erro", mensagem);
		return ResponseEntity.status(status).body(corpo);
	}
}
