package br.com.celsonaemen.pedidos.frete;

import java.util.EnumMap;
import java.util.Map;

/**
 * Factory: devolve a estratégia certa para cada {@link TipoFrete}.
 * Para criar uma nova transportadora: nova classe + uma linha no mapa (OCP).
 */
public final class FreteFactory {

    private static final Map<TipoFrete, Frete> ESTRATEGIAS = new EnumMap<>(TipoFrete.class);

    static {
        ESTRATEGIAS.put(TipoFrete.SEDEX, new Sedex());
        ESTRATEGIAS.put(TipoFrete.NORMAL, new Normal());
        ESTRATEGIAS.put(TipoFrete.RETIRADA, new Retirada());
    }

    private FreteFactory() {
    }

    public static Frete de(TipoFrete tipo) {
        if (tipo == null) throw new IllegalArgumentException("Tipo de frete é obrigatório");
        Frete frete = ESTRATEGIAS.get(tipo);
        if (frete == null) throw new IllegalArgumentException("Tipo de frete sem estratégia: " + tipo);
        return frete;
    }
}
