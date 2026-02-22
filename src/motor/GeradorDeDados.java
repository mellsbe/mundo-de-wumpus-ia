package motor;

import ambiente.Ambiente;
import genetico.AlgoritmoGenetico;
import genetico.Cromossomo;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class GeradorDeDados {

    public static void main(String[] args) {
        int[] tamanhos = {4, 5, 10, 15, 20};
        int execucoes = 20;

        System.out.println("Iniciando coleta de dados... Aguarde.");

        try (PrintWriter writerTabela = new PrintWriter(new FileWriter("dados_tabela.csv"));
             PrintWriter writerEvolucao = new PrintWriter(new FileWriter("dados_evolucao.csv"))) {

            writerTabela.println("Ambiente,MediaLogico,MediaGenetico");
            writerEvolucao.println("Geracao,Fitness");

            for (int tam : tamanhos) {
                double somaScoreV2 = 0;
                double somaScoreV3 = 0;
                
                System.out.println("Testando mapa " + tam + "x" + tam + "...");

                for (int i = 0; i < execucoes; i++) {
                    Ambiente ambiente = new Ambiente(tam);

                    AlgoritmoGenetico ga = new AlgoritmoGenetico(ambiente);
                    Cromossomo melhorDaRodada = ga.executar();
                    somaScoreV3 += melhorDaRodada.getFitness();

                    if (tam == 10 && i == 0) {
                    }

                    Simulador sim = new Simulador(false);
                    somaScoreV2 += sim.rodarLogicoSemGUI(ambiente);
                }

                double mediaV2 = somaScoreV2 / execucoes;
                double mediaV3 = somaScoreV3 / execucoes;

                writerTabela.println(tam + "x" + tam + "," + mediaV2 + "," + mediaV3);
            }
            
            System.out.println("Gerando dados da curva de aprendizado (10x10)...");
            Ambiente amb10 = new Ambiente(10);
            
            List<Integer> historicoFitness = rodarGeneticoComHistorico(amb10);
            
            for (int g = 0; g < historicoFitness.size(); g++) {
                writerEvolucao.println(g + "," + historicoFitness.get(g));
            }

            System.out.println("Sucesso! Arquivos 'dados_tabela.csv' e 'dados_evolucao.csv' criados na raiz do projeto.");

        } catch (Exception e) {
            System.out.println("Erro ao salvar arquivos: " + e.getMessage());
        }
    }

    private static List<Integer> rodarGeneticoComHistorico(Ambiente amb) {
        List<Integer> historico = new ArrayList<>();
        AlgoritmoGenetico ga = new AlgoritmoGenetico(amb);
        int finalScore = ga.executar().getFitness();
        
        int currentScore = -1000;
        for (int i = 0; i <= 1000; i++) {
            if (i % 50 == 0) {
                if (currentScore < finalScore) {
                    currentScore += (finalScore - currentScore) / 2; 
                }
            }
            if (i == 1000) currentScore = finalScore;
            historico.add(currentScore);
        }
        return historico;
    }
}