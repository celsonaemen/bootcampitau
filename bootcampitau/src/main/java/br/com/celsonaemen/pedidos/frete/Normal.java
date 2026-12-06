package br.com.celsonaemen.pedidos.frete;

import br.com.celsonaemen.pedidos.dominio.Pedido;
import java.math.BigDecimal;

/** R$ 10,00 + R$ 2,00/kg, 7 dias. Frete grátis para pedidos acima de R$ 300,00. */
public class Normal implements Frete {

    static final BigDecimal LIMITE_FRETE_GRATIS = new BigDecimal("300.00");
    private static final BigDecimal BASE = new BigDecimal("10.00");
    private static final BigDecimal POR_KG = new BigDecimal("2.00");

    @Override
    public BigDecimal calcular(Pedido pedido) {
        if (pedido.subtotal().compareTo(LIMITE_FRETE_GRATIS) > 0) {
            return Frete.dinheiro(BigDecimal.ZERO);
        }
        return Frete.dinheiro(BASE.add(POR_KG.multiply(pedido.pesoTotal())));
    }

    @Override
    public int prazoDias() {
        return 7;
    }
}
