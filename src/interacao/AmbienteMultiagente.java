package interacao;

import agentes.AgenteGenerico;
import ambiente.Ambiente;
import modelo.Celula;
import wumpus.WumpusGenerico;

public class AmbienteMultiagente {

    private static final int CIMA = 0, BAIXO = 1, ESQUERDA = 2, DIREITA = 3;
    private static final int PEGAR_OURO = 4, SAIR = 5;
    private static final int ATIRAR_CIMA = 6, ATIRAR_BAIXO = 7, ATIRAR_ESQUERDA = 8, ATIRAR_DIREITA = 9;
    private static final int LIMITE_PASSOS = 500;

    private final Ambiente ambiente;
    private final AgenteGenerico agente;
    private final WumpusGenerico wumpus;
    private final boolean prioridadeAgente; 
    private int pontuacaoAgente = 0;
    private boolean jogoAtivo = true;
    private String motivoFim = "";

    public AmbienteMultiagente(Ambiente ambiente, AgenteGenerico agente, WumpusGenerico wumpus, boolean prioridadeAgente) {
        this.ambiente = ambiente;
        this.agente = agente;
        this.wumpus = wumpus;
        this.prioridadeAgente = prioridadeAgente;
        this.agente.setX(0);
        this.agente.setY(0);
    }

    public ResultadoMultiagente rodar() {
        int passos = 0;

        while (jogoAtivo) {
            passos++;
            pontuacaoAgente--;

            if (passos > LIMITE_PASSOS) {
                finalizar("TIMEOUT", pontuacaoAgente - 1000);
                break;
            }

            if (prioridadeAgente) {
                turnoAgente();
                if (jogoAtivo) turnoWumpus();
            } else {
                turnoWumpus();
                if (jogoAtivo) turnoAgente();
            }
        }

        return new ResultadoMultiagente(pontuacaoAgente, motivoFim, passos, wumpus.isVivo());
    }

    private void turnoAgente() {
        int ax = agente.getX();
        int ay = agente.getY();
        Celula c = ambiente.getCelula(ax, ay);

        boolean brisa = c.hasBrisa();
        boolean fedor = c.hasFedor();
        boolean resplendor = c.hasOuro();

        int acao = agente.escolherAcao(brisa, fedor, resplendor, false);
        executarAcaoAgente(acao, ax, ay);
    }

    private void executarAcaoAgente(int acao, int ax, int ay) {
        switch (acao) {
            case CIMA: moverAgenteSeValido(ax - 1, ay); break;
            case BAIXO: moverAgenteSeValido(ax + 1, ay); break;
            case ESQUERDA: moverAgenteSeValido(ax, ay - 1); break;
            case DIREITA: moverAgenteSeValido(ax, ay + 1); break;
            case PEGAR_OURO:
                Celula atual = ambiente.getCelula(ax, ay);
                if (atual.hasOuro()) {
                    atual.setOuro(false);
                    atual.setResplendor(false);
                    agente.setTemOuro(true);
                    pontuacaoAgente += 1000;
                }
                break;
            case SAIR:
                if (ax == 0 && ay == 0 && agente.temOuro()) {
                    finalizar("VITORIA_AGENTE", pontuacaoAgente);
                }
                break;
            case ATIRAR_CIMA: case ATIRAR_BAIXO:
            case ATIRAR_ESQUERDA: case ATIRAR_DIREITA:
                processarTiro(acao, ax, ay);
                break;
        }

        if (jogoAtivo) verificarMorteAgente();
    }

    private void moverAgenteSeValido(int nx, int ny) {
        try {
            ambiente.getCelula(nx, ny); 
            agente.setX(nx);
            agente.setY(ny);
        } catch (Exception e) {
        }
    }

    private void processarTiro(int direcao, int x, int y) {
        pontuacaoAgente -= 10;
        agente.usarFlecha();
        boolean acertou = false;
        try {
            if (direcao == ATIRAR_CIMA && ambiente.getCelula(x - 1, y).hasWumpus()) acertou = true;
            if (direcao == ATIRAR_BAIXO && ambiente.getCelula(x + 1, y).hasWumpus()) acertou = true;
            if (direcao == ATIRAR_ESQUERDA && ambiente.getCelula(x, y - 1).hasWumpus()) acertou = true;
            if (direcao == ATIRAR_DIREITA && ambiente.getCelula(x, y + 1).hasWumpus()) acertou = true;
        } catch (Exception e) {}

        if (acertou) {
            ambiente.matarWumpus();
            wumpus.matar();
        }
    }

    private void verificarMorteAgente() {
        Celula c = ambiente.getCelula(agente.getX(), agente.getY());
        if (c.hasPoco()) {
            finalizar("MORTE_POCO", pontuacaoAgente - 1000);
        } else if (wumpus.isVivo() && ambiente.agenteNaCasaDoWumpus(agente.getX(), agente.getY())) {
            finalizar("MORTE_CONTATO_WUMPUS", pontuacaoAgente - 1000);
        }
    }

    private void turnoWumpus() {
        if (!wumpus.isVivo()) return;

        int ax = agente.getX();
        int ay = agente.getY();

        if (ambiente.agenteNaCasaDoWumpus(ax, ay)) {
            finalizar("MORTE_CONTATO_WUMPUS", pontuacaoAgente - 1000);
            return;
        }

        boolean[] cheiros = ambiente.calcularCheirosWumpus(ax, ay);
        int acao = wumpus.escolherAcao(cheiros[0], cheiros[1], cheiros[2], cheiros[3], false);

        boolean acertouAtaque =
            (acao == WumpusGenerico.ATACAR_CIMA && cheiros[0]) ||
            (acao == WumpusGenerico.ATACAR_BAIXO && cheiros[1]) ||
            (acao == WumpusGenerico.ATACAR_ESQUERDA && cheiros[2]) ||
            (acao == WumpusGenerico.ATACAR_DIREITA && cheiros[3]);

        if (acertouAtaque) {
            finalizar("MORTE_ATAQUE_WUMPUS", pontuacaoAgente - 1000);
        }
    }

    private void finalizar(String motivo, int pontuacaoFinal) {
        this.pontuacaoAgente = pontuacaoFinal;
        this.motivoFim = motivo;
        this.jogoAtivo = false;
    }
}