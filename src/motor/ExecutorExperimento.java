package motor;

import ambiente.Ambiente;
import genetico.AlgoritmoGenetico;
import genetico.Cromossomo;
import javax.swing.JOptionPane;

public class ExecutorExperimento {

    public static void main(String[] args) {
        int[] tamanhos = {10};
        int execucoes = 20; 

        Ambiente melhorAmbienteDoMundo = null;
        Cromossomo melhorCromossomoDoMundo = null;
        int melhorScoreRegistrado = -99999;

        System.out.println("INICIANDO EXPERIMENTOS (Isso pode levar alguns segundos)");
        System.out.println("Tabela de Resultados (Média de 20 execuções)");
        System.out.println("Tam\t| Agente v.2 (Lógico)\t| Agente v.3 (Genético)");
        System.out.println("----------------------------------------------------");

        for (int tam : tamanhos) {
            double somaScoreV2 = 0;
            double somaScoreV3 = 0;

            for (int i = 0; i < execucoes; i++) {
                Ambiente ambiente = new Ambiente(tam);

                AlgoritmoGenetico ga = new AlgoritmoGenetico(ambiente);
                Cromossomo melhorDaRodada = ga.executar();
                int scoreV3 = melhorDaRodada.getFitness();
                somaScoreV3 += scoreV3;

                if (tam == 10 && scoreV3 > melhorScoreRegistrado) {
                    melhorScoreRegistrado = scoreV3;
                    melhorAmbienteDoMundo = ambiente;
                    melhorCromossomoDoMundo = melhorDaRodada;
                }

                Simulador sim = new Simulador(false); 
                somaScoreV2 += sim.rodarLogicoSemGUI(ambiente); 
            }

            double mediaV2 = somaScoreV2 / execucoes;
            double mediaV3 = somaScoreV3 / execucoes;

            System.out.println(tam + "x" + tam + "\t| " + String.format("%.2f", mediaV2) + "\t\t| " + String.format("%.2f", mediaV3));
        }

        if (melhorCromossomoDoMundo != null) {
            String msg = "Experimentos Finalizados com Sucesso!\n\n" +
                         "Melhor Agente Genético (Map 10x10) fez: " + melhorScoreRegistrado + " pontos.\n" +
                         "Clique OK para assistir o Replay dessa jogada.";
            
            JOptionPane.showMessageDialog(null, msg);

            Simulador visualizador = new Simulador(true);
            visualizador.visualizarCromossomo(melhorAmbienteDoMundo, melhorCromossomoDoMundo.getGenes());
        } else {
            System.out.println("Nenhum resultado qualificado para replay.");
        }
    }
}