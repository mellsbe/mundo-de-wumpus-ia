package genetico;

import java.util.Random;

public class Cromossomo implements Comparable<Cromossomo> {
    private int[] genes; 
    private int fitness;
    private Random random = new Random();

    public Cromossomo(int tamanho) {
        this.genes = new int[tamanho];
        for (int i = 0; i < tamanho; i++) {
            genes[i] = random.nextInt(4); 
        }
    }
    
    public Cromossomo(int[] genes) {
        this.genes = genes;
    }

    public int[] getGenes() { return genes; }
    public int getFitness() { return fitness; }
    public void setFitness(int fitness) { this.fitness = fitness; }

    public void mutar(double taxaMutacao) {
        for (int i = 0; i < genes.length; i++) {
            if (random.nextDouble() < taxaMutacao) {
                genes[i] = random.nextInt(4);
            }
        }
    }

    @Override
    public int compareTo(Cromossomo outro) {
        return Integer.compare(outro.fitness, this.fitness);
    }
}