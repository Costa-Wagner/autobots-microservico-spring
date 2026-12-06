package com.autobots.apis.vendas.controles;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.apis.vendas.configuracao.AutomanagerCliente;
import com.autobots.apis.vendas.excecoes.ParametroInvalidoException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/empresa/{empresaId}/vendas")
public class VendaControle {
	private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

	@Autowired
	private AutomanagerCliente automanager;

	// vendas (com mercadorias e serviços) no período [inicio, fim], ambos opcionais e inclusivos (yyyy-MM-dd)
	@GetMapping
	public List<JsonNode> listar(@PathVariable long empresaId,
			@RequestParam(required = false) String inicio, @RequestParam(required = false) String fim,
			@RequestHeader("Authorization") String autorizacao) {
		LocalDate de = data(inicio, "inicio");
		LocalDate ate = data(fim, "fim");
		if (de != null && ate != null && de.isAfter(ate)) {
			throw new ParametroInvalidoException("'inicio' não pode ser depois de 'fim'");
		}
		JsonNode vendas = automanager.obter("/empresa/" + empresaId + "/venda", autorizacao);
		List<JsonNode> resultado = new ArrayList<>();
		for (JsonNode venda : vendas) {
			LocalDate dia = dataDaVenda(venda);
			boolean aposInicio = de == null || (dia != null && !dia.isBefore(de));
			boolean antesFim = ate == null || (dia != null && !dia.isAfter(ate));
			if (aposInicio && antesFim) {
				resultado.add(limpar(venda));
			}
		}
		return resultado;
	}

	private LocalDate data(String valor, String nome) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(valor.trim());
		} catch (DateTimeParseException e) {
			throw new ParametroInvalidoException("Parâmetro '" + nome + "' inválido: use yyyy-MM-dd");
		}
	}

	private LocalDate dataDaVenda(JsonNode venda) {
		JsonNode cadastro = venda.path("cadastro");
		try {
			if (cadastro.isNumber()) {
				return Instant.ofEpochMilli(cadastro.asLong()).atZone(ZONA).toLocalDate();
			}
			if (cadastro.isTextual()) {
				return OffsetDateTime.parse(cadastro.asText()).atZoneSameInstant(ZONA).toLocalDate();
			}
		} catch (DateTimeParseException e) {
			// data ilegível: a venda fica fora de qualquer filtro por período
		}
		return null;
	}

	private JsonNode limpar(JsonNode no) {
		if (no instanceof ObjectNode) {
			((ObjectNode) no).remove(List.of("links", "_links", "credenciais"));
		}
		no.forEach(this::limpar);
		return no;
	}
}
