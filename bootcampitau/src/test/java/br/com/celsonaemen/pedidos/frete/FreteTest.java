package br.com.celsonaemen.pedidos.frete;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.com.celsonaemen.pedidos.dominio.Item;
import br.com.celsonaemen.pedidos.dominio.Pedido;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class FreteTest {

    private static Pedido pedido(TipoFrete tipo, String preco, String pesoKg, int qtd) {
        return new Pedido("T-1", List.of(new Item("X", new BigDecimal(preco), new BigDecimal(pesoKg), qtd)), tipo);
    }

    @Test
    void sedexCalcula20MaisCincoPorKg() {
        assertEquals(new BigDecimal("35.00"), pedido(TipoFrete.SEDEX, "50.00", "3", 1).frete());
    }

    @Test
    void sedexComPesoZeroCobraSoABase() {
        assertEquals(new BigDecimal("20.00"), pedido(TipoFrete.SEDEX, "50.00", "0", 1).frete());
    }

    @Test
    void sedexNuncaTemFreteGratis() {
        assertEquals(new BigDecimal("25.00"), pedido(TipoFrete.SEDEX, "1000.00", "1", 1).frete());
    }

    @Test
    void normalCalcula10MaisDoisPorKg() {
        assertEquals(new BigDecimal("16.00"), pedido(TipoFrete.NORMAL, "50.00", "3", 1).frete());
    }

    @Test
    void normalComPesoAltoMultiplicaPorQuantidade() {
        // 10 + 2 * (25kg * 4) = 210
        assertEquals(new BigDecimal("210.00"), pedido(TipoFrete.NORMAL, "10.00", "25", 4).frete());
    }

    @Test
    void normalNoLimiteDe300AindaCobra() {
        assertEquals(new BigDecimal("12.00"), pedido(TipoFrete.NORMAL, "300.00", "1", 1).frete());
    }

    @Test
    void normalAcimaDe300EhGratis() {
        assertEquals(new BigDecimal("0.00"), pedido(TipoFrete.NORMAL, "300.01", "1", 1).frete());
    }

    @Test
    void retiradaEhSempreZero() {
        assertEquals(new BigDecimal("0.00"), pedido(TipoFrete.RETIRADA, "999.00", "50", 1).frete());
    }

    @Test
    void prazosDeEntrega() {
        assertEquals(2, new Sedex().prazoDias());
        assertEquals(7, new Normal().prazoDias());
        assertEquals(0, new Retirada().prazoDias());
    }

    @Test
    void totalSomaSubtotalEFrete() {
        assertEquals(new BigDecimal("66.00"), pedido(TipoFrete.NORMAL, "50.00", "3", 1).total());
    }
}
