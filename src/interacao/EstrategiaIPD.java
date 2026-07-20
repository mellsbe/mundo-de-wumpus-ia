package interacao;

import java.util.List;

public interface EstrategiaIPD {
    boolean decidirCooperar(List<Boolean> meuHistorico, List<Boolean> historicoOponente);
}