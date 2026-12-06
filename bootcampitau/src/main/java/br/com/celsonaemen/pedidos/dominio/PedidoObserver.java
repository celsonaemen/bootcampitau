package br.com.celsonaemen.pedidos.dominio;

/** Observer: reage a eventos do {@link Pedido}. */
public interface PedidoObserver {
    void atualizar(Pedido pedido, EventoPedido evento);
}
