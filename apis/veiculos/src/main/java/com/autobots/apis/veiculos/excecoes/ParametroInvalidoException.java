package com.autobots.apis.veiculos.excecoes;

public class ParametroInvalidoException extends RuntimeException {
	public ParametroInvalidoException(String mensagem) {
		super(mensagem);
	}
}
