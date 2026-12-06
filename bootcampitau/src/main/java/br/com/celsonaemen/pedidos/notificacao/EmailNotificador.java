package br.com.celsonaemen.pedidos.notificacao;

import br.com.celsonaemen.pedidos.dominio.EventoPedido;
import br.com.celsonaemen.pedidos.dominio.Pedido;
import br.com.celsonaemen.pedidos.dominio.PedidoObserver;
import java.io.PrintStream;

public class EmailNotificador implements PedidoObserver {

    private final PrintStream saida;

    public EmailNotificador(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void atualizar(Pedido pedido, EventoPedido evento) {
        saida.printf("[E-MAIL] Pedido %s: %s%n", pedido.id(), evento);
    }
}
