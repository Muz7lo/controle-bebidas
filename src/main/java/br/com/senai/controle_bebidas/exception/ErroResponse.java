package br.com.senai.controle_bebidas.exception;

import java.time.OffsetDateTime;

public record ErroResponse(Integer status, String mensagem, OffsetDateTime timestamp) {
}
