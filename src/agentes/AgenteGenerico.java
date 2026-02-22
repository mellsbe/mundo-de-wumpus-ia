package agentes;

public abstract class AgenteGenerico {
    
    protected int x = 0;
    protected int y = 0;
    protected boolean temOuro = false;
    protected boolean temFlecha = true;
    protected boolean estaVivo = true;
    protected int pontuacao = 0;

    public static final int CIMA = 0;
    public static final int BAIXO = 1;
    public static final int ESQUERDA = 2;
    public static final int DIREITA = 3;
    public static final int PEGAR_OURO = 4;
    public static final int SAIR = 5;
    public static final int ATIRAR_CIMA = 6;
    public static final int ATIRAR_BAIXO = 7;
    public static final int ATIRAR_ESQUERDA = 8;
    public static final int ATIRAR_DIREITA = 9;

    public abstract int escolherAcao(boolean brisa, boolean fedor, boolean resplendor, boolean colidiu);


    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public boolean temOuro() { return temOuro; }
    public void setTemOuro(boolean temOuro) { this.temOuro = temOuro; }

    public boolean temFlecha() { return temFlecha; }
    public void usarFlecha() { this.temFlecha = false; }

    public boolean isVivo() { return estaVivo; }
    public void setVivo(boolean vivo) { this.estaVivo = vivo; }
}