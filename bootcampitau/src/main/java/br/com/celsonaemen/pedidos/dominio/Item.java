package br.com.celsonaemen.pedidos.dominio;

import java.math.BigDecimal;

public record Item(String nome, BigDecimal preco, BigDecimal pesoKg, int quantidade) {

    public Item {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome do item é obrigatório");
        if (preco == null || preco.signum() < 0) throw new IllegalArgumentException("Preço inválido");
        if (pesoKg == null || pesoKg.signum() < 0) throw new IllegalArgumentException("Peso inválido");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");
    }

    public BigDecimal subtotal() {
        return preco.multiply(BigDecimal.valueOf(quantidade));
    }

    public BigDecimal pesoTotal() {
        return pesoKg.multiply(BigDecimal.valueOf(quantidade));
    }
}
