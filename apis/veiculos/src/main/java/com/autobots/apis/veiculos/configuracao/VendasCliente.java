package com.autobots.apis.veiculos.configuracao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;

// GET na API vendas repassando o token do chamador
@Component
public class VendasCliente {
	private final RestTemplate http;
	private final String base;

	public VendasCliente(RestTemplate http, @Value("${vendas.url}") String base) {
		this.http = http;
		this.base = base;
	}

	public JsonNode obter(String caminho, String autorizacao) {
		HttpHeaders cabecalhos = new HttpHeaders();
		cabecalhos.set(HttpHeaders.AUTHORIZATION, autorizacao);
		return http.exchange(base + caminho, HttpMethod.GET, new HttpEntity<>(cabecalhos), JsonNode.class).getBody();
	}
}
