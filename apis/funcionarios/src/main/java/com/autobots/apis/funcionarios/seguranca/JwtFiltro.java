package com.autobots.apis.funcionarios.seguranca;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

// Valida o JWT emitido pelo automanager (mesmo segredo). Perfil e empresa quem decide é o automanager.
@Component
public class JwtFiltro extends OncePerRequestFilter {
	@Value("${jwt.secret}")
	private String segredo;

	@Override
	protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
			throws ServletException, IOException {
		String cabecalho = req.getHeader("Authorization");
		if (cabecalho != null && cabecalho.startsWith("Bearer ") && valido(cabecalho.substring(7).trim())) {
			chain.doFilter(req, res);
			return;
		}
		res.setStatus(401);
		res.setContentType("application/json;charset=UTF-8");
		res.getWriter().write("{\"erro\": \"Autenticação necessária ou token inválido\"}");
	}

	private boolean valido(String jwt) {
		try {
			Jwts.parser().setSigningKey(segredo.getBytes(StandardCharsets.UTF_8)).parseClaimsJws(jwt);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}
}
