package interacao;

import java.util.ArrayList;
import java.util.List;

public class DilemaPrisioneiro {

    private final int T, R, P, S;
    private final int disputas;
    private final int rodadasPorDisputa;

    public DilemaPrisioneiro(int T, int R, int P, int S, int disputas, int rodadasPorDisputa) {
        this.T = T;
        this.R = R;
        this.P = P;
        this.S = S;
        this.disputas = disputas;
        this.rodadasPorDisputa = rodadasPorDisputa;
    }

    public ResultadoDilema jogar(EstrategiaIPD jogadorA, EstrategiaIPD jogadorB) {
        int pontosA = 0;
        int pontosB = 0;

        for (int d = 0; d < disputas; d++) {
            List<Boolean> historicoA = new ArrayList<>();
            List<Boolean> historicoB = new ArrayList<>();

            for (int r = 0; r < rodadasPorDisputa; r++) {
                boolean cooperaA = jogadorA.decidirCooperar(historicoA, historicoB);
                boolean cooperaB = jogadorB.decidirCooperar(historicoB, historicoA);

                int[] pagamento = calcularPagamento(cooperaA, cooperaB);
                pontosA += pagamento[0];
                pontosB += pagamento[1];

                historicoA.add(cooperaA);
                historicoB.add(cooperaB);
            }
        }

        boolean jogadorAVenceu = pontosA >= pontosB; 
        return new ResultadoDilema(pontosA, pontosB, jogadorAVenceu);
    }

    private int[] calcularPagamento(boolean cooperaA, boolean cooperaB) {
        if (cooperaA && cooperaB) return new int[]{R, R};
        if (!cooperaA && !cooperaB) return new int[]{P, P};
        if (cooperaA && !cooperaB) return new int[]{S, T};
        return new int[]{T, S};
    }

    public static class ResultadoDilema {
        public final int pontosJogadorA;
        public final int pontosJogadorB;
        public final boolean jogadorAVenceu;

        public ResultadoDilema(int pontosJogadorA, int pontosJogadorB, boolean jogadorAVenceu) {
            this.pontosJogadorA = pontosJogadorA;
            this.pontosJogadorB = pontosJogadorB;
            this.jogadorAVenceu = jogadorAVenceu;
        }
    }
}