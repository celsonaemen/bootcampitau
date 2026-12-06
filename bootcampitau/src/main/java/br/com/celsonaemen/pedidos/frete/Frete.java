package br.com.celsonaemen.pedidos.frete;

import br.com.celsonaemen.pedidos.dominio.Pedido;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Strategy: cada transportadora implementa sua própria regra de cálculo. */
public interface Frete {

    BigDecimal calcular(Pedido pedido);

    int prazoDias();

    /** Normaliza valores monetários: 2 casas, HALF_UP. */
    static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
