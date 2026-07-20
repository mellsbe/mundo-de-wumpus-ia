package motor;

import agentes.AgenteGenerico;
import agentes.AgenteLogico;
import ambiente.Ambiente;
import interacao.AmbienteMultiagente;
import interacao.ResultadoMultiagente;
import wumpus.GenomaWumpus;
import wumpus.WumpusAlgoritmoGenetico;
import wumpus.WumpusGenerico;
import wumpus.WumpusGenetico;
import wumpus.WumpusLogico;
import wumpus.WumpusReativo;
import java.io.FileWriter;
import java.io.PrintWriter;

public class ExecutorExperimentoWumpus {

    public static void main(String[] args) {
    int[] tamanhos = {4, 5, 10, 15, 20};
    int execucoes = 100;

    System.out.println("VALIDACAO DO WUMPUS COMO AGENTE (Etapa 8) - sem ambiente de interacao social");
    System.out.println("Oponente fixo: Agente Logico (v.2) | Prioridade fixa: Agente age primeiro");
    System.out.println("Tam\t| Captura v.1(%)\t| Captura v.2(%)\t| Captura v.3(%)\t| Passos medios v.3");

    try (PrintWriter writerTabela = new PrintWriter(new FileWriter("dados_tabela_wumpus.csv"));
         PrintWriter writerEvolucao = new PrintWriter(new FileWriter("dados_evolucao_wumpus.csv"))) {

        writerTabela.println("Ambiente,CapturaV1,CapturaV2,CapturaV3,PassosMediosV3");
        writerEvolucao.println("Dimensao,Geracao,Melhor,Pior,Media");

        for (int tam : tamanhos) {
            int capturasV1 = 0, capturasV2 = 0, capturasV3 = 0;
            long somaPassosV3 = 0;

            System.out.println("Treinando Wumpus Genetico para mapas " + tam + "x" + tam + "...");
            WumpusAlgoritmoGenetico ga = new WumpusAlgoritmoGenetico(tam);
            GenomaWumpus melhorGenoma = ga.executar();
            System.out.println("Genoma evoluido -> limiar=" + melhorGenoma.getLimiar()
                    + " agressividade=" + melhorGenoma.getAgressividade()
                    + " (fitness=" + melhorGenoma.getFitness() + ")");

            for (double[] linha : ga.getHistoricoGeracoes()) {
                writerEvolucao.println(tam + "," + (int) linha[0] + "," + (int) linha[1]
                        + "," + (int) linha[2] + "," + linha[3]);
            }

            for (int i = 0; i < execucoes; i++) {
                if (rodarUmaPartida(tam, new WumpusReativoFactory())) capturasV1++;
                if (rodarUmaPartida(tam, new WumpusLogicoFactory())) capturasV2++;

                ResultadoMultiagente r3 = rodarPartidaGenetica(tam, melhorGenoma);
                if (foiCapturaPeloWumpus(r3.motivo)) capturasV3++;
                somaPassosV3 += r3.passos;
            }

            double pctV1 = 100.0 * capturasV1 / execucoes;
            double pctV2 = 100.0 * capturasV2 / execucoes;
            double pctV3 = 100.0 * capturasV3 / execucoes;
            double mediaPassosV3 = (double) somaPassosV3 / execucoes;

            System.out.println(tam + "x" + tam + "\t| " + String.format("%.1f", pctV1)
                    + "\t\t| " + String.format("%.1f", pctV2)
                    + "\t\t| " + String.format("%.1f", pctV3)
                    + "\t\t| " + String.format("%.1f", mediaPassosV3));

            writerTabela.println(tam + "x" + tam + "," + pctV1 + "," + pctV2 + "," + pctV3 + "," + mediaPassosV3);
        }

        System.out.println("\nSucesso! Arquivos 'dados_tabela_wumpus.csv' e 'dados_evolucao_wumpus.csv' criados na raiz do projeto.");

    } catch (Exception e) {
        System.out.println("Erro ao salvar arquivos: " + e.getMessage());
    }
}

    private interface WumpusFactory {
        WumpusGenerico criar(Ambiente ambiente);
    }

    private static class WumpusReativoFactory implements WumpusFactory {
        public WumpusGenerico criar(Ambiente ambiente) {
            return new WumpusReativo(ambiente.getWumpusX(), ambiente.getWumpusY());
        }
    }

    private static class WumpusLogicoFactory implements WumpusFactory {
        public WumpusGenerico criar(Ambiente ambiente) {
            return new WumpusLogico(ambiente.getWumpusX(), ambiente.getWumpusY());
        }
    }

    private static boolean rodarUmaPartida(int tam, WumpusFactory fabrica) {
        Ambiente ambiente = new Ambiente(tam);
        AgenteGenerico agente = new AgenteLogico(tam);
        WumpusGenerico wumpus = fabrica.criar(ambiente);

        AmbienteMultiagente jogo = new AmbienteMultiagente(ambiente, agente, wumpus, true);
        ResultadoMultiagente resultado = jogo.rodar();
        return foiCapturaPeloWumpus(resultado.motivo);
    }

    private static ResultadoMultiagente rodarPartidaGenetica(int tam, GenomaWumpus genoma) {
        Ambiente ambiente = new Ambiente(tam);
        AgenteGenerico agente = new AgenteLogico(tam);
        WumpusGenetico wumpus = new WumpusGenetico(
                ambiente.getWumpusX(), ambiente.getWumpusY(),
                new int[]{genoma.getLimiar(), genoma.getAgressividade()}
        );
        AmbienteMultiagente jogo = new AmbienteMultiagente(ambiente, agente, wumpus, true);
        return jogo.rodar();
    }

    private static boolean foiCapturaPeloWumpus(String motivo) {
        return motivo.equals("MORTE_CONTATO_WUMPUS") || motivo.equals("MORTE_ATAQUE_WUMPUS");
    }
}