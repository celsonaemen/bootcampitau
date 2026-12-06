package br.com.celsonaemen.pedidos.notificacao;

import br.com.celsonaemen.pedidos.dominio.EventoPedido;
import br.com.celsonaemen.pedidos.dominio.Pedido;
import br.com.celsonaemen.pedidos.dominio.PedidoObserver;
import java.io.PrintStream;

public class SmsNotificador implements PedidoObserver {

    private final PrintStream saida;

    public SmsNotificador(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void atualizar(Pedido pedido, EventoPedido evento) {
        saida.printf("[SMS]    Pedido %s: %s%n", pedido.id(), evento);
    }
}
