package br.com.celsonaemen.pedidos.app;

import br.com.celsonaemen.pedidos.dominio.Item;
import br.com.celsonaemen.pedidos.dominio.Pedido;
import br.com.celsonaemen.pedidos.frete.TipoFrete;
import br.com.celsonaemen.pedidos.notificacao.EmailNotificador;
import br.com.celsonaemen.pedidos.notificacao.LogAuditoria;
import br.com.celsonaemen.pedidos.notificacao.SmsNotificador;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));

        List<Item> itens = List.of(
                new Item("Teclado", new BigDecimal("150.00"), new BigDecimal("0.8"), 1),
                new Item("Mouse", new BigDecimal("60.00"), new BigDecimal("0.3"), 2));

        System.out.println("=== Strategy + Factory: frete por tipo ===");
        for (TipoFrete tipo : TipoFrete.values()) {
            Pedido p = new Pedido("COTACAO-" + tipo, itens, tipo);
            System.out.printf("%-8s frete R$ %s | prazo %d dia(s) | total R$ %s%n",
                    tipo, p.frete(), p.prazoDias(), p.total());
        }

        System.out.println("\n=== Observer: ciclo de vida do pedido ===");
        Pedido pedido = new Pedido("PED-1001", itens, TipoFrete.SEDEX);
        SmsNotificador sms = new SmsNotificador(System.out);
        pedido.adicionarObserver(new EmailNotificador(System.out));
        pedido.adicionarObserver(sms);
        pedido.adicionarObserver(new LogAuditoria(System.out));

        pedido.criar();
        pedido.pagar();
        pedido.removerObserver(sms); // remoção em runtime: SMS não recebe mais
        pedido.enviar();
    }
}
