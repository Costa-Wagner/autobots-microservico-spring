package com.autobots.apis.catalogo.controles;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.apis.catalogo.configuracao.AutomanagerCliente;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/empresa/{empresaId}/catalogo")
public class CatalogoControle {
	@Autowired
	private AutomanagerCliente automanager;

	// mercadorias com estoque (quantidade > 0) e todos os serviços da empresa
	@GetMapping
	public Map<String, List<JsonNode>> obter(@PathVariable long empresaId,
			@RequestHeader("Authorization") String autorizacao) {
		JsonNode mercadorias = automanager.obter("/empresa/" + empresaId + "/mercadoria", autorizacao);
		JsonNode servicos = automanager.obter("/empresa/" + empresaId + "/servico", autorizacao);
		List<JsonNode> disponiveis = new ArrayList<>();
		for (JsonNode m : mercadorias) {
			if (m.path("quantidade").asLong(0) > 0) {
				disponiveis.add(limpar(m));
			}
		}
		List<JsonNode> todosServicos = new ArrayList<>();
		for (JsonNode s : servicos) {
			todosServicos.add(limpar(s));
		}
		Map<String, List<JsonNode>> corpo = new LinkedHashMap<>();
		corpo.put("mercadorias", disponiveis);
		corpo.put("servicos", todosServicos);
		return corpo;
	}

	private JsonNode limpar(JsonNode no) {
		if (no instanceof ObjectNode) {
			((ObjectNode) no).remove(List.of("links", "_links"));
		}
		no.forEach(this::limpar);
		return no;
	}
}
