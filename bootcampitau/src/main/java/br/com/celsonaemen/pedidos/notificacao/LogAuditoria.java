package br.com.celsonaemen.pedidos.notificacao;

import br.com.celsonaemen.pedidos.dominio.EventoPedido;
import br.com.celsonaemen.pedidos.dominio.Pedido;
import br.com.celsonaemen.pedidos.dominio.PedidoObserver;
import java.io.PrintStream;
import java.time.Instant;

public class LogAuditoria implements PedidoObserver {

    private final PrintStream saida;

    public LogAuditoria(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void atualizar(Pedido pedido, EventoPedido evento) {
        saida.printf("[AUDIT]  %s pedido=%s evento=%s total=R$ %s%n",
                Instant.now(), pedido.id(), evento, pedido.total());
    }
}
