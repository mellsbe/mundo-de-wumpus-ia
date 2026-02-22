package genetico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import ambiente.Ambiente;
import motor.Simulador;

public class AlgoritmoGenetico {

    private static final int TAM_POPULACAO = 50;
    private static final int NUM_GERACOES = 1000;
    private static final double TAXA_CRUZAMENTO = 0.85;
    private static final double TAXA_MUTACAO = 0.05;
    
    private int tamanhoCromossomo; 
    
    private Ambiente ambiente;
    private List<Cromossomo> populacao;
    private Random random = new Random();

    public AlgoritmoGenetico(Ambiente ambiente) {
        this.ambiente = ambiente;
        this.tamanhoCromossomo = 60; 
        this.populacao = new ArrayList<>();
        inicializarPopulacao();
    }

    private void inicializarPopulacao() {
        for (int i = 0; i < TAM_POPULACAO; i++) {
            populacao.add(new Cromossomo(tamanhoCromossomo));
        }
    }

    public Cromossomo executar() {
        for (int g = 0; g < NUM_GERACOES; g++) {
            for (Cromossomo c : populacao) {
                int score = Simulador.avaliarCromossomo(ambiente, c.getGenes());
                c.setFitness(score);
            }

            Collections.sort(populacao);

            //if (g % 100 == 0) System.out.println("Geração " + g + " | Melhor: " + populacao.get(0).getFitness());
            // Imprime a cada 50 gerações para não lotar o console
            if (g % 50 == 0) System.out.println(g + ";" + populacao.get(0).getFitness());

            List<Cromossomo> novaPopulacao = new ArrayList<>();
            
            novaPopulacao.add(populacao.get(0));

            while (novaPopulacao.size() < TAM_POPULACAO) {
                Cromossomo pai1 = torneio();
                Cromossomo pai2 = torneio();

                Cromossomo filho1, filho2;
                if (random.nextDouble() < TAXA_CRUZAMENTO) {
                    Cromossomo[] filhos = cruzamento(pai1, pai2);
                    filho1 = filhos[0];
                    filho2 = filhos[1];
                } else {
                    filho1 = new Cromossomo(pai1.getGenes().clone());
                    filho2 = new Cromossomo(pai2.getGenes().clone());
                }

                filho1.mutar(TAXA_MUTACAO);
                filho2.mutar(TAXA_MUTACAO);

                novaPopulacao.add(filho1);
                if (novaPopulacao.size() < TAM_POPULACAO) novaPopulacao.add(filho2);
            }
            
            this.populacao = novaPopulacao;
        }
        
        for (Cromossomo c : populacao) {
            c.setFitness(Simulador.avaliarCromossomo(ambiente, c.getGenes()));
        }
        Collections.sort(populacao);
        
        return populacao.get(0); 
    }

    private Cromossomo torneio() {
        Cromossomo a = populacao.get(random.nextInt(TAM_POPULACAO));
        Cromossomo b = populacao.get(random.nextInt(TAM_POPULACAO));
        if (a.getFitness() > b.getFitness()) return a;
        return b;
    }

    private Cromossomo[] cruzamento(Cromossomo pai1, Cromossomo pai2) {
        int pontoCorte = random.nextInt(tamanhoCromossomo);
        int[] genesF1 = new int[tamanhoCromossomo];
        int[] genesF2 = new int[tamanhoCromossomo];

        for (int i = 0; i < tamanhoCromossomo; i++) {
            if (i < pontoCorte) {
                genesF1[i] = pai1.getGenes()[i];
                genesF2[i] = pai2.getGenes()[i];
            } else {
                genesF1[i] = pai2.getGenes()[i];
                genesF2[i] = pai1.getGenes()[i];
            }
        }
        return new Cromossomo[] { new Cromossomo(genesF1), new Cromossomo(genesF2) };
    }
}