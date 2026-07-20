package wumpus;

import java.util.Random;

public class GenomaWumpus implements Comparable<GenomaWumpus> {
    private int limiar;
    private int agressividade;
    private int fitness;

    public GenomaWumpus(int limiar, int agressividade) {
        this.limiar = Math.max(1, Math.min(4, limiar));
        this.agressividade = Math.max(0, Math.min(100, agressividade));
    }

    public void mutar(double taxaMutacao, Random random) {
        if (random.nextDouble() < taxaMutacao) {
            limiar = 1 + random.nextInt(4);
        }
        if (random.nextDouble() < taxaMutacao) {
            agressividade = random.nextInt(101);
        }
    }

    public int getLimiar() { return limiar; }
    public int getAgressividade() { return agressividade; }
    public int getFitness() { return fitness; }
    public void setFitness(int fitness) { this.fitness = fitness; }

    @Override
    public int compareTo(GenomaWumpus outro) {
        return Integer.compare(outro.fitness, this.fitness);
    }
}