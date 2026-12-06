package br.com.celsonaemen.pedidos.dominio;

/** Violação de regra de negócio (ex.: pagar um pedido que ainda não foi criado). */
public class PedidoException extends RuntimeException {
    public PedidoException(String mensagem) {
        super(mensagem);
    }
}
