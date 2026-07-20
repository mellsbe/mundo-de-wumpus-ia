package wumpus;

public abstract class WumpusGenerico {
    protected int x;
    protected int y;
    protected boolean estaVivo = true;

    public static final int FICAR = 0;
    public static final int ATACAR_CIMA = 1;
    public static final int ATACAR_BAIXO = 2;
    public static final int ATACAR_ESQUERDA = 3;
    public static final int ATACAR_DIREITA = 4;

    public WumpusGenerico(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract int escolherAcao(
        boolean cheiroCima,
        boolean cheiroBaixo,
        boolean cheiroEsquerda,
        boolean cheiroDireita,
        boolean agenteNaMesmaCasa
    );

    public int getX() { return x; }
    public int getY() { return y; }

    public boolean isVivo() { return estaVivo; }
    public void matar() { this.estaVivo = false; }
}