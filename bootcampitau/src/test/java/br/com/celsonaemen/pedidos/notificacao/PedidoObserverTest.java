package br.com.celsonaemen.pedidos.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.celsonaemen.pedidos.dominio.EventoPedido;
import br.com.celsonaemen.pedidos.dominio.Item;
import br.com.celsonaemen.pedidos.dominio.Pedido;
import br.com.celsonaemen.pedidos.dominio.PedidoException;
import br.com.celsonaemen.pedidos.dominio.PedidoObserver;
import br.com.celsonaemen.pedidos.frete.TipoFrete;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PedidoObserverTest {

    private Pedido pedido;

    @BeforeEach
    void setUp() {
        pedido = new Pedido("P-1",
                List.of(new Item("Livro", new BigDecimal("40.00"), new BigDecimal("0.5"), 1)),
                TipoFrete.NORMAL);
    }

    private static class Gravador implements PedidoObserver {
        final List<EventoPedido> eventos = new ArrayList<>();

        @Override
        public void atualizar(Pedido p, EventoPedido evento) {
            eventos.add(evento);
        }
    }

    @Test
    void notificaTodosOsObservers() {
        Gravador a = new Gravador();
        Gravador b = new Gravador();
        pedido.adicionarObserver(a);
        pedido.adicionarObserver(b);

        pedido.criar();
        pedido.pagar();

        assertEquals(List.of(EventoPedido.CRIADO, EventoPedido.PAGO), a.eventos);
        assertEquals(List.of(EventoPedido.CRIADO, EventoPedido.PAGO), b.eventos);
    }

    @Test
    void observerRemovidoNaoRecebeMais() {
        Gravador a = new Gravador();
        pedido.adicionarObserver(a);
        pedido.criar();
        pedido.removerObserver(a);
        pedido.pagar();

        assertEquals(List.of(EventoPedido.CRIADO), a.eventos);
    }

    @Test
    void falhaDeUmObserverNaoAfetaOsDemais() {
        Gravador depois = new Gravador();
        pedido.adicionarObserver((p, e) -> { throw new RuntimeException("falha proposital"); });
        pedido.adicionarObserver(depois);

        pedido.criar();

        assertEquals(List.of(EventoPedido.CRIADO), depois.eventos);
    }

    @Test
    void cicloDeVidoRespeitaAOrdem() {
        assertThrows(PedidoException.class, () -> pedido.pagar());
        pedido.criar();
        assertThrows(PedidoException.class, () -> pedido.enviar());
        assertThrows(PedidoException.class, () -> pedido.criar());
    }

    @Test
    void pedidoSemItensEhInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Pedido("X", List.of(), TipoFrete.NORMAL));
    }
}
