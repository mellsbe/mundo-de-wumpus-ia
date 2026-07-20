package wumpus;

import java.util.Random;

public class WumpusGenetico extends WumpusGenerico {

    private static final int CIMA = 0, BAIXO = 1, ESQUERDA = 2, DIREITA = 3;

    // Genoma evoluído pelo Algoritmo Genético:
    // genoma[0] = limiar de confirmação (1 a 4 turnos consecutivos)
    // genoma[1] = agressividade (0 a 100): chance de arriscar ataque sem confirmação plena
    private final int limiarConfirmacao;
    private final int agressividade;

    private int[] contagemConsecutiva = new int[4];
    private boolean temAtaque = true;
    private Random random = new Random();

    public WumpusGenetico(int x, int y, int[] genoma) {
        super(x, y);
        this.limiarConfirmacao = Math.max(1, Math.min(4, genoma[0]));
        this.agressividade = Math.max(0, Math.min(100, genoma[1]));
    }

    @Override
    public int escolherAcao(
            boolean cheiroCima,
            boolean cheiroBaixo,
            boolean cheiroEsquerda,
            boolean cheiroDireita,
            boolean agenteNaMesmaCasa) {

        atualizarMemoria(cheiroCima, cheiroBaixo, cheiroEsquerda, cheiroDireita);

        if (!temAtaque) {
            return FICAR;
        }

        int direcaoConfirmada = buscarDirecao(limiarConfirmacao);
        if (direcaoConfirmada != -1) {
            temAtaque = false;
            return direcaoParaAcao(direcaoConfirmada);
        }

        int direcaoParcial = buscarDirecao(1);
        if (direcaoParcial != -1 && random.nextInt(100) < agressividade) {
            temAtaque = false;
            return direcaoParaAcao(direcaoParcial);
        }

        return FICAR;
    }

    private int buscarDirecao(int limiarMinimo) {
        int melhorDirecao = -1;
        int maiorContagem = 0;
        for (int d = 0; d < 4; d++) {
            if (contagemConsecutiva[d] >= limiarMinimo && contagemConsecutiva[d] > maiorContagem) {
                maiorContagem = contagemConsecutiva[d];
                melhorDirecao = d;
            }
        }
        return melhorDirecao;
    }

    private void atualizarMemoria(boolean c, boolean b, boolean e, boolean d) {
        contagemConsecutiva[CIMA]      = c ? contagemConsecutiva[CIMA] + 1 : 0;
        contagemConsecutiva[BAIXO]     = b ? contagemConsecutiva[BAIXO] + 1 : 0;
        contagemConsecutiva[ESQUERDA]  = e ? contagemConsecutiva[ESQUERDA] + 1 : 0;
        contagemConsecutiva[DIREITA]   = d ? contagemConsecutiva[DIREITA] + 1 : 0;
    }

    private int direcaoParaAcao(int direcao) {
        switch (direcao) {
            case CIMA: return ATACAR_CIMA;
            case BAIXO: return ATACAR_BAIXO;
            case ESQUERDA: return ATACAR_ESQUERDA;
            case DIREITA: return ATACAR_DIREITA;
            default: return FICAR;
        }
    }
}