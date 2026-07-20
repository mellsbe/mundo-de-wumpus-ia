package wumpus;

public class WumpusLogico extends WumpusGenerico {

    private static final int LIMIAR_CONFIRMACAO = 2;
    private static final int CIMA = 0, BAIXO = 1, ESQUERDA = 2, DIREITA = 3;

    private int[] contagemConsecutiva = new int[4];
    private boolean temAtaque = true;

    public WumpusLogico(int x, int y) {
        super(x, y);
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

        int direcaoMaisConfiavel = -1;
        int maiorContagem = 0;

        for (int d = 0; d < 4; d++) {
            if (contagemConsecutiva[d] >= LIMIAR_CONFIRMACAO && contagemConsecutiva[d] > maiorContagem) {
                maiorContagem = contagemConsecutiva[d];
                direcaoMaisConfiavel = d;
            }
        }

        if (direcaoMaisConfiavel != -1) {
            temAtaque = false;
            return direcaoParaAcao(direcaoMaisConfiavel);
        }

        return FICAR;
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