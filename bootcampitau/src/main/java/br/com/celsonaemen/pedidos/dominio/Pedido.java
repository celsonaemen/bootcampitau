package br.com.celsonaemen.pedidos.dominio;

import br.com.celsonaemen.pedidos.frete.Frete;
import br.com.celsonaemen.pedidos.frete.FreteFactory;
import br.com.celsonaemen.pedidos.frete.TipoFrete;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Subject do Observer. Também é o contexto da Strategy de frete. */
public class Pedido {

    private static final Logger LOG = Logger.getLogger(Pedido.class.getName());

    private final String id;
    private final List<Item> itens;
    private final TipoFrete tipoFrete;
    private final List<PedidoObserver> observers = new CopyOnWriteArrayList<>();
    private EventoPedido ultimoEvento;

    public Pedido(String id, List<Item> itens, TipoFrete tipoFrete) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Id do pedido é obrigatório");
        if (itens == null || itens.isEmpty()) throw new IllegalArgumentException("Pedido precisa de ao menos um item");
        if (tipoFrete == null) throw new IllegalArgumentException("Tipo de frete é obrigatório");
        this.id = id;
        this.itens = List.copyOf(itens);
        this.tipoFrete = tipoFrete;
    }

    // --- Observer ---------------------------------------------------------

    public void adicionarObserver(PedidoObserver observer) {
        if (observer == null) throw new IllegalArgumentException("Observer é obrigatório");
        observers.add(observer);
    }

    public void removerObserver(PedidoObserver observer) {
        observers.remove(observer);
    }

    private void publicar(EventoPedido evento) {
        ultimoEvento = evento;
        for (PedidoObserver observer : observers) {
            try {
                observer.atualizar(this, evento);
            } catch (RuntimeException e) {
                // Um observer com falha não pode derrubar o fluxo nem os demais.
                LOG.log(Level.WARNING, "Observer " + observer.getClass().getSimpleName() + " falhou", e);
            }
        }
    }

    // --- Ciclo de vida ----------------------------------------------------

    public void criar() {
        if (ultimoEvento != null) throw new PedidoException("Pedido " + id + " já foi criado");
        publicar(EventoPedido.CRIADO);
    }

    public void pagar() {
        if (ultimoEvento != EventoPedido.CRIADO) throw new PedidoException("Só é possível pagar um pedido recém-criado");
        publicar(EventoPedido.PAGO);
    }

    public void enviar() {
        if (ultimoEvento != EventoPedido.PAGO) throw new PedidoException("Só é possível enviar um pedido pago");
        publicar(EventoPedido.ENVIADO);
    }

    // --- Strategy ---------------------------------------------------------

    public BigDecimal frete() {
        return estrategiaFrete().calcular(this);
    }

    public int prazoDias() {
        return estrategiaFrete().prazoDias();
    }

    private Frete estrategiaFrete() {
        return FreteFactory.de(tipoFrete);
    }

    // --- Consultas --------------------------------------------------------

    public BigDecimal subtotal() {
        return itens.stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal pesoTotal() {
        return itens.stream().map(Item::pesoTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal total() {
        return subtotal().add(frete());
    }

    public String id() {
        return id;
    }

    public List<Item> itens() {
        return itens;
    }

    public TipoFrete tipoFrete() {
        return tipoFrete;
    }
}
