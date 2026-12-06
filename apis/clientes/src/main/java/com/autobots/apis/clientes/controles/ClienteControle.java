package com.autobots.apis.clientes.controles;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.apis.clientes.configuracao.AutomanagerCliente;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/empresa/{empresaId}/clientes")
public class ClienteControle {
	@Autowired
	private AutomanagerCliente automanager;

	@GetMapping
	public List<JsonNode> listar(@PathVariable long empresaId, @RequestHeader("Authorization") String autorizacao) {
		JsonNode usuarios = automanager.obter("/empresa/" + empresaId + "/usuario", autorizacao);
		List<JsonNode> clientes = new ArrayList<>();
		for (JsonNode usuario : usuarios) {
			for (JsonNode perfil : usuario.path("perfis")) {
				if ("CLIENTE".equals(perfil.asText())) {
					clientes.add(limpar(usuario));
					break;
				}
			}
		}
		return clientes;
	}

	// dado para parceiro externo: sem credenciais e sem links internos do automanager
	private JsonNode limpar(JsonNode no) {
		if (no instanceof ObjectNode) {
			((ObjectNode) no).remove(List.of("links", "_links", "credenciais"));
		}
		no.forEach(this::limpar);
		return no;
	}
}
