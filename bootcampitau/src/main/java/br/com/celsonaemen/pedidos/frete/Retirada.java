package br.com.celsonaemen.pedidos.frete;

import br.com.celsonaemen.pedidos.dominio.Pedido;
import java.math.BigDecimal;

/** Retirada na loja: sem custo e sem prazo. */
public class Retirada implements Frete {

    @Override
    public BigDecimal calcular(Pedido pedido) {
        return Frete.dinheiro(BigDecimal.ZERO);
    }

    @Override
    public int prazoDias() {
        return 0;
    }
}
