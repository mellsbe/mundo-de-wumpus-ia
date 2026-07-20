package interacao;

import java.util.List;
import java.util.Random;

public class Estrategias {

    private Estrategias() {}

    public static class Aleatoria implements EstrategiaIPD {
        private Random random = new Random();
        @Override
        public boolean decidirCooperar(List<Boolean> meuHistorico, List<Boolean> historicoOponente) {
            return random.nextBoolean();
        }
    }

    public static class SempreCooperar implements EstrategiaIPD {
        @Override
        public boolean decidirCooperar(List<Boolean> meuHistorico, List<Boolean> historicoOponente) {
            return true;
        }
    }

    public static class SempreTrair implements EstrategiaIPD {
        @Override
        public boolean decidirCooperar(List<Boolean> meuHistorico, List<Boolean> historicoOponente) {
            return false;
        }
    }

    public static class TitForTat implements EstrategiaIPD {
        @Override
        public boolean decidirCooperar(List<Boolean> meuHistorico, List<Boolean> historicoOponente) {
            if (historicoOponente.isEmpty()) return true;
            return historicoOponente.get(historicoOponente.size() - 1);
        }
    }
}