package wumpus;

import agentes.AgenteGenerico;
import agentes.AgenteLogico;
import ambiente.Ambiente;
import interacao.AmbienteMultiagente;
import interacao.ResultadoMultiagente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WumpusAlgoritmoGenetico {

    private static final int TAM_POPULACAO = 50;
    private static final int NUM_GERACOES = 1000;
    private static final double TAXA_CRUZAMENTO = 0.85;
    private static final double TAXA_MUTACAO = 0.05;
    private static final int EXECUCOES_POR_AVALIACAO = 30; 

    private final int dimensaoAmbiente;
    private final List<GenomaWumpus> populacao = new ArrayList<>();
    private final Random random = new Random();
    private final List<double[]> historicoGeracoes = new ArrayList<>(); 

    public WumpusAlgoritmoGenetico(int dimensaoAmbiente) {
        this.dimensaoAmbiente = dimensaoAmbiente;
        inicializarPopulacao();
    }

    private void inicializarPopulacao() {
        for (int i = 0; i < TAM_POPULACAO; i++) {
            int limiar = 1 + random.nextInt(4);
            int agressividade = random.nextInt(101);
            populacao.add(new GenomaWumpus(limiar, agressividade));
        }
    }

    public GenomaWumpus executar() {
        for (int g = 0; g < NUM_GERACOES; g++) {
            for (GenomaWumpus genoma : populacao) {
                genoma.setFitness(avaliarFitness(genoma));
            }

            registrarEstatisticasGeracao(g);

            Collections.sort(populacao);

            if (g % 50 == 0) {
                System.out.println(g + ";" + populacao.get(0).getFitness());
            }

            List<GenomaWumpus> novaPopulacao = new ArrayList<>();
            novaPopulacao.add(populacao.get(0)); 

            while (novaPopulacao.size() < TAM_POPULACAO) {
                GenomaWumpus pai1 = torneio();
                GenomaWumpus pai2 = torneio();

                GenomaWumpus filho1, filho2;
                if (random.nextDouble() < TAXA_CRUZAMENTO) {
                    filho1 = new GenomaWumpus(pai1.getLimiar(), pai2.getAgressividade());
                    filho2 = new GenomaWumpus(pai2.getLimiar(), pai1.getAgressividade());
                } else {
                    filho1 = new GenomaWumpus(pai1.getLimiar(), pai1.getAgressividade());
                    filho2 = new GenomaWumpus(pai2.getLimiar(), pai2.getAgressividade());
                }

                filho1.mutar(TAXA_MUTACAO, random);
                filho2.mutar(TAXA_MUTACAO, random);

                novaPopulacao.add(filho1);
                if (novaPopulacao.size() < TAM_POPULACAO) novaPopulacao.add(filho2);
            }

            populacao.clear();
            populacao.addAll(novaPopulacao);
        }

        for (GenomaWumpus genoma : populacao) {
            genoma.setFitness(avaliarFitness(genoma));
        }
        Collections.sort(populacao);
        return populacao.get(0);
    }

    private GenomaWumpus torneio() {
        GenomaWumpus a = populacao.get(random.nextInt(TAM_POPULACAO));
        GenomaWumpus b = populacao.get(random.nextInt(TAM_POPULACAO));
        return a.getFitness() > b.getFitness() ? a : b;
    }

    private int avaliarFitness(GenomaWumpus genoma) {
        int somaFitness = 0;

        for (int i = 0; i < EXECUCOES_POR_AVALIACAO; i++) {
            Ambiente ambiente = new Ambiente(dimensaoAmbiente);
            AgenteGenerico agenteOponente = new AgenteLogico(dimensaoAmbiente);
            WumpusGenetico wumpus = new WumpusGenetico(
                    ambiente.getWumpusX(), ambiente.getWumpusY(),
                    new int[]{genoma.getLimiar(), genoma.getAgressividade()}
            );

            AmbienteMultiagente jogo = new AmbienteMultiagente(ambiente, agenteOponente, wumpus, true);
            ResultadoMultiagente resultado = jogo.rodar();

            boolean impediuAgente = !resultado.motivo.equals("VITORIA_AGENTE");

            if (impediuAgente) {
                somaFitness += 500;
                boolean capturaDireta = resultado.motivo.equals("MORTE_CONTATO_WUMPUS")
                        || resultado.motivo.equals("MORTE_ATAQUE_WUMPUS");
                if (capturaDireta) {
                    somaFitness += (500 - resultado.passos); 
                }
            } else {
                somaFitness -= 500;
            }
        }

        return somaFitness / EXECUCOES_POR_AVALIACAO;
    }

    private void registrarEstatisticasGeracao(int geracao) {
        int melhor = Integer.MIN_VALUE;
        int pior = Integer.MAX_VALUE;
        long soma = 0;

        for (GenomaWumpus genoma : populacao) {
            int f = genoma.getFitness();
            if (f > melhor) melhor = f;
            if (f < pior) pior = f;
            soma += f;
        }

        double media = (double) soma / populacao.size();
        historicoGeracoes.add(new double[]{geracao, melhor, pior, media});
    }

    public List<double[]> getHistoricoGeracoes() {
        return historicoGeracoes;
    }
}