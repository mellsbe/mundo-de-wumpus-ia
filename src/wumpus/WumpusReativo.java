package wumpus;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WumpusReativo extends WumpusGenerico {

    private boolean temAtaque = true; 
    private Random random = new Random();

    public WumpusReativo(int x, int y) {
        super(x, y);
    }

    @Override
    public int escolherAcao(
            boolean cheiroCima,
            boolean cheiroBaixo,
            boolean cheiroEsquerda,
            boolean cheiroDireita,
            boolean agenteNaMesmaCasa) {

        if (!temAtaque) {
            return FICAR;
        }

        List<Integer> direcoesComCheiro = new ArrayList<>();
        if (cheiroCima) direcoesComCheiro.add(ATACAR_CIMA);
        if (cheiroBaixo) direcoesComCheiro.add(ATACAR_BAIXO);
        if (cheiroEsquerda) direcoesComCheiro.add(ATACAR_ESQUERDA);
        if (cheiroDireita) direcoesComCheiro.add(ATACAR_DIREITA);

        if (direcoesComCheiro.isEmpty()) {
            return FICAR;
        }

        int acaoEscolhida = direcoesComCheiro.get(random.nextInt(direcoesComCheiro.size()));
        temAtaque = false;
        return acaoEscolhida;
    }
}