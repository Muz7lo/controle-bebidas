package br.com.senai.controle_bebidas.util;

import br.com.senai.controle_bebidas.enums.UnidadeMedida;
import br.com.senai.controle_bebidas.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

public final class Validacao {

    private Validacao() {
    }

    public static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O campo " + campo + " é obrigatório");
        }
        return valor.trim();
    }

    public static void objetoObrigatorio(Object valor, String campo) {
        if (valor == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O campo " + campo + " é obrigatório");
        }
    }

    public static Boolean filtroAtivo(String ativo) {
        if (ativo == null || ativo.isBlank() || "true".equalsIgnoreCase(ativo)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(ativo)) {
            return Boolean.FALSE;
        }
        if ("todos".equalsIgnoreCase(ativo)) {
            return null;
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Parâmetro ativo inválido");
    }

    public static BigDecimal naoNegativo(BigDecimal valor, String campo) {
        objetoObrigatorio(valor, campo);
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O campo " + campo + " não pode ser negativo");
        }
        return valor;
    }

    public static void validarQuantidade(BigDecimal quantidade, UnidadeMedida unidade) {
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A quantidade deve ser maior que zero");
        }
        validarCasasDecimais(quantidade, unidade);
    }

    public static void validarEstoqueMinimo(BigDecimal estoqueMinimo, UnidadeMedida unidade) {
        naoNegativo(estoqueMinimo, "estoqueMinimo");
        validarCasasDecimais(estoqueMinimo, unidade);
    }

    private static void validarCasasDecimais(BigDecimal valor, UnidadeMedida unidade) {
        int casas = valor.stripTrailingZeros().scale();
        if (unidade == UnidadeMedida.UN && casas > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Para a unidade UN, a quantidade deve ser inteira");
        }
        if (unidade != UnidadeMedida.UN && casas > 3) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "A quantidade deve ter no máximo três casas decimais");
        }
    }

    public static String cnpj(String valor) {
        String cnpj = textoObrigatorio(valor, "cnpj").replaceAll("\\D", "");
        if (cnpj.length() != 14) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O CNPJ deve conter 14 dígitos");
        }
        return cnpj;
    }
}
