package ambiente;

import modelo.Celula;
import java.util.Random;

public class Ambiente {
    private Celula[][] mapa;
    private int dimensao;
    private Random random;
    private int wumpusX;
    private int wumpusY;
    private boolean wumpusVivo;

    public Ambiente(int dimensao) {
        this.dimensao = dimensao;
        this.mapa = new Celula[dimensao][dimensao];
        this.random = new Random();
        inicializar();
    }

    private void inicializar() {
        for (int i = 0; i < dimensao; i++) {
            for (int j = 0; j < dimensao; j++) {
                mapa[i][j] = new Celula();
            }
        }

        for (int i = 0; i < dimensao; i++) {
            for (int j = 0; j < dimensao; j++) {
                if (i == 0 && j == 0) continue; 
                
                if (random.nextDouble() < 0.2) { 
                    mapa[i][j].setPoco(true);
                }
            }
        }

        posicionarElementoUnico("WUMPUS");

        posicionarElementoUnico("OURO");

        calcularPercepcoes();
    }

private void posicionarElementoUnico(String tipo) {
        int x, y;
        boolean posicaoValida = false;
        
        while (!posicaoValida) {
            x = random.nextInt(dimensao);
            y = random.nextInt(dimensao);

            if ((x == 0 && y == 0) || mapa[x][y].hasPoco()) {
                continue; 
            }
            
            if (tipo.equals("WUMPUS")) {
                mapa[x][y].setWumpus(true);
                this.wumpusX = x;
                this.wumpusY = y;
                this.wumpusVivo = true;
                posicaoValida = true; 
            } else if (tipo.equals("OURO")) {
                mapa[x][y].setOuro(true);
                posicaoValida = true; 
            }
        }
    }

    private void calcularPercepcoes() {
        for (int i = 0; i < dimensao; i++) {
            for (int j = 0; j < dimensao; j++) {
                if (mapa[i][j].hasWumpus()) espalharSensacao(i, j, "FEDOR");
                
                if (mapa[i][j].hasPoco()) espalharSensacao(i, j, "BRISA");
                
                if (mapa[i][j].hasOuro()) mapa[i][j].setResplendor(true);
            }
        }
    }

    private void espalharSensacao(int x, int y, String tipo) {
        int[] dx = {-1, 1, 0, 0};
        int[] dy = {0, 0, -1, 1};

        for (int k = 0; k < 4; k++) {
            int nx = x + dx[k];
            int ny = y + dy[k];

            if (nx >= 0 && nx < dimensao && ny >= 0 && ny < dimensao) {
                if (tipo.equals("FEDOR")) mapa[nx][ny].setFedor(true);
                if (tipo.equals("BRISA")) mapa[nx][ny].setBrisa(true);
            }
        }
    }

    public void imprimirMapa() {
        System.out.println("\n--- MAPA DO MUNDO (" + dimensao + "x" + dimensao + ") ---");
        for (int i = 0; i < dimensao; i++) {
            for (int j = 0; j < dimensao; j++) {
                System.out.print(mapa[i][j].toString() + "\t");
            }
            System.out.println("\n"); 
        }
        System.out.println("Legenda: P=Poço, W=Wumpus, O=Ouro, ~=Brisa, x=Fedor, *=Brilho");
    }

    public Celula getCelula(int x, int y) {
        return mapa[x][y];
    }

    public void matarWumpus() {
        for (int i = 0; i < dimensao; i++) {
            for (int j = 0; j < dimensao; j++) {
                if (mapa[i][j].hasWumpus()) {
                    mapa[i][j].setWumpus(false);
                    removerFedorVizinhos(i, j);
                    this.wumpusVivo = false;
                    return;
                }
            }
        }
    }

    private void removerFedorVizinhos(int x, int y) {
        if(x > 0) mapa[x-1][y].setFedor(false);
        if(x < dimensao-1) mapa[x+1][y].setFedor(false);
        if(y > 0) mapa[x][y-1].setFedor(false);
        if(y < dimensao-1) mapa[x][y+1].setFedor(false);
    }

    public int getWumpusX() { return wumpusX; }
    public int getWumpusY() { return wumpusY; }
    public boolean wumpusVivo() { return wumpusVivo; }

    public boolean[] calcularCheirosWumpus(int agenteX, int agenteY) {
        boolean cima      = (agenteX == wumpusX - 1 && agenteY == wumpusY);
        boolean baixo     = (agenteX == wumpusX + 1 && agenteY == wumpusY);
        boolean esquerda  = (agenteX == wumpusX && agenteY == wumpusY - 1);
        boolean direita   = (agenteX == wumpusX && agenteY == wumpusY + 1);
        return new boolean[]{cima, baixo, esquerda, direita};
    }

    public boolean agenteNaCasaDoWumpus(int agenteX, int agenteY) {
        return agenteX == wumpusX && agenteY == wumpusY;
    }

    public int getDimensao() { return dimensao; }

}