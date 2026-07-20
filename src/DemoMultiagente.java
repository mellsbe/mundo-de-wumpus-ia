import ambiente.Ambiente;
import agentes.AgenteGenerico;
import agentes.AgenteLogico;
import interacao.AmbienteMultiagente;
import interacao.DilemaPrisioneiro;
import interacao.Estrategias;
import interacao.ResultadoMultiagente;
import wumpus.WumpusGenerico;
import wumpus.WumpusLogico;

public class DemoMultiagente {

    public static void main(String[] args) {
        int tamanhoMapa = 6;

        int T = 5, R = 3, P = 1, S = 0;
        int disputas = 3;
        int rodadasPorDisputa = 10;

        DilemaPrisioneiro dilema = new DilemaPrisioneiro(T, R, P, S, disputas, rodadasPorDisputa);

        DilemaPrisioneiro.ResultadoDilema resultadoDilema = dilema.jogar(
                new Estrategias.TitForTat(),  // representa o Agente
                new Estrategias.Aleatoria()   // representa o Wumpus
        );

        System.out.println("Placar do Dilema -> Agente: " + resultadoDilema.pontosJogadorA
                + " | Wumpus: " + resultadoDilema.pontosJogadorB);

        boolean prioridadeAgente = resultadoDilema.jogadorAVenceu;
        System.out.println(prioridadeAgente
                ? "O Agente venceu o dilema e age primeiro a cada turno."
                : "O Wumpus venceu o dilema e age primeiro a cada turno.");

        Ambiente ambiente = new Ambiente(tamanhoMapa);
        AgenteGenerico agente = new AgenteLogico();
        WumpusGenerico wumpus = new WumpusLogico(ambiente.getWumpusX(), ambiente.getWumpusY());

        AmbienteMultiagente jogo = new AmbienteMultiagente(ambiente, agente, wumpus, prioridadeAgente);
        ResultadoMultiagente resultado = jogo.rodar();

        System.out.println("\nFIM DO AMBIENTE MULTIAGENTE");
        System.out.println("Motivo: " + resultado.motivo);
        System.out.println("Pontuação do Agente: " + resultado.pontuacaoAgente);
        System.out.println("Passos: " + resultado.passos);
        System.out.println("Wumpus sobreviveu: " + resultado.wumpusSobreviveu);
    }
}