package com.autobots.apis.veiculos.controles;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.apis.veiculos.configuracao.VendasCliente;
import com.autobots.apis.veiculos.excecoes.ParametroInvalidoException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/empresa/{empresaId}/veiculos")
public class VeiculoControle {
	@Autowired
	private VendasCliente vendas;

	// veículos atendidos = veículos que constam em vendas da empresa (consulta a API vendas)
	@GetMapping
	public List<JsonNode> listar(@PathVariable long empresaId,
			@RequestParam(required = false) String inicio, @RequestParam(required = false) String fim,
			@RequestHeader("Authorization") String autorizacao) {
		StringBuilder caminho = new StringBuilder("/empresa/" + empresaId + "/vendas");
		String separador = "?";
		if (inicio != null && !inicio.isBlank()) {
			caminho.append(separador).append("inicio=").append(validar(inicio, "inicio"));
			separador = "&";
		}
		if (fim != null && !fim.isBlank()) {
			caminho.append(separador).append("fim=").append(validar(fim, "fim"));
		}
		JsonNode lista = vendas.obter(caminho.toString(), autorizacao);
		Map<Long, ObjectNode> atendidos = new LinkedHashMap<>();
		for (JsonNode venda : lista) {
			JsonNode veiculo = venda.path("veiculo");
			if (!veiculo.isObject()) {
				continue;
			}
			long id = veiculo.path("id").asLong();
			ObjectNode saida = atendidos.get(id);
			if (saida == null) {
				saida = ((ObjectNode) veiculo).deepCopy();
				saida.set("cliente", venda.path("cliente"));
				saida.put("atendimentos", 0);
				atendidos.put(id, saida);
			}
			saida.put("atendimentos", saida.path("atendimentos").asInt() + 1);
		}
		return new ArrayList<>(atendidos.values());
	}

	private String validar(String valor, String nome) {
		try {
			return LocalDate.parse(valor.trim()).toString();
		} catch (DateTimeParseException e) {
			throw new ParametroInvalidoException("Parâmetro '" + nome + "' inválido: use yyyy-MM-dd");
		}
	}
}
