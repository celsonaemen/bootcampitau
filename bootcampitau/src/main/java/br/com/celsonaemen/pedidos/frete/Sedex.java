package br.com.celsonaemen.pedidos.frete;

import br.com.celsonaemen.pedidos.dominio.Pedido;
import java.math.BigDecimal;

/** R$ 20,00 + R$ 5,00/kg, 2 dias. Nunca tem frete grátis. */
public class Sedex implements Frete {

    private static final BigDecimal BASE = new BigDecimal("20.00");
    private static final BigDecimal POR_KG = new BigDecimal("5.00");

    @Override
    public BigDecimal calcular(Pedido pedido) {
        return Frete.dinheiro(BASE.add(POR_KG.multiply(pedido.pesoTotal())));
    }

    @Override
    public int prazoDias() {
        return 2;
    }
}
