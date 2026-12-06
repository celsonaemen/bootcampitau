package br.com.celsonaemen.pedidos.frete;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FreteFactoryTest {

    @Test
    void retornaEstrategiaParaCadaTipo() {
        assertInstanceOf(Sedex.class, FreteFactory.de(TipoFrete.SEDEX));
        assertInstanceOf(Normal.class, FreteFactory.de(TipoFrete.NORMAL));
        assertInstanceOf(Retirada.class, FreteFactory.de(TipoFrete.RETIRADA));
    }

    @Test
    void tipoNuloEhInvalido() {
        assertThrows(IllegalArgumentException.class, () -> FreteFactory.de(null));
    }
}
