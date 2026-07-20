package motor;

import agentes.AgenteLogico;
import ambiente.Ambiente;
import modelo.Celula;
import javax.swing.JOptionPane;

public class Simulador {

    private Ambiente ambiente;
    private AgenteLogico agente;
    private WumpusGUI gui;
    private boolean jogoRodando;
    private int pontuacao;
    private int passos;

    private static final int CIMA = 0;
    private static final int BAIXO = 1;
    private static final int ESQUERDA = 2;
    private static final int DIREITA = 3;
    private static final int PEGAR_OURO = 4;
    private static final int SAIR = 5;
    private static final int ATIRAR_CIMA = 6;
    private static final int ATIRAR_BAIXO = 7;
    private static final int ATIRAR_ESQUERDA = 8;
    private static final int ATIRAR_DIREITA = 9;


    public Simulador() {
        this(true); 
    }

    public Simulador(boolean comGui) {
        this.ambiente = new Ambiente(4);
        this.agente = new AgenteLogico();
        
        if (comGui) {
            this.gui = new WumpusGUI(); 
        }
        
        this.pontuacao = 0;
        this.passos = 0;
        this.jogoRodando = true;
        
        if (ambiente.getCelula(0, 0) != null) {
            ambiente.getCelula(0, 0).temAgente = true;
        }
    }

    public void rodarJogo() {
        System.out.println("Simulação Wumpus - Agente v.3 (Com GUI)");
        ambiente.imprimirMapa(); 

        while (jogoRodando) {
            passos++;
            pontuacao--;

            int ax = agente.getX();
            int ay = agente.getY();
            
            Celula celulaAtual = ambiente.getCelula(ax, ay);
            celulaAtual.setVisitada(true); 
            
            boolean brisa = celulaAtual.hasBrisa();
            boolean fedor = celulaAtual.hasFedor();
            boolean resplendor = celulaAtual.hasOuro();
            boolean impacto = false; 

            String percepcaoTxt = "";
            if (brisa) percepcaoTxt += "~Brisa ";
            if (fedor) percepcaoTxt += "xFedor ";
            if (resplendor) percepcaoTxt += "*BRILHO!";

            atualizarGrafico(ax, ay, percepcaoTxt);

            int acao = agente.escolherAcao(brisa, fedor, resplendor, impacto);

            executarAcao(acao, ax, ay);

            if (passos >= 200) {
                finalizarJogo("TIMEOUT (Limite de passos)", -1000);
            }
        }
    }

    public int rodarLogicoSemGUI(Ambiente ambienteFixo) {
        this.ambiente = ambienteFixo;
        this.agente = new AgenteLogico(ambienteFixo.getDimensao()); 
        this.pontuacao = 0;
        this.passos = 0;
        
        agente.setX(0);
        agente.setY(0);
        
        boolean ativo = true;
        boolean pegouOuro = false;

        while (ativo) {
            passos++;
            pontuacao--; 

            if (passos > 1000) {
                pontuacao -= 1000;
                break;
            }

            int ax = agente.getX();
            int ay = agente.getY();
            
            Celula c = null;
            try {
                c = ambiente.getCelula(ax, ay);
            } catch (Exception e) {
                pontuacao -= 1000; 
                break;
            }
            
            c.setVisitada(true);

            boolean brisa = c.hasBrisa();
            boolean fedor = c.hasFedor();
            boolean resplendor = c.hasOuro();
            boolean impacto = false;

            int acao = agente.escolherAcao(brisa, fedor, resplendor, impacto);

            switch (acao) {
                case CIMA:      if(ax > 0) agente.setX(ax - 1); break;
                case BAIXO:     if(ax < 3) agente.setX(ax + 1); break; 
                case ESQUERDA:  if(ay > 0) agente.setY(ay - 1); break;
                case DIREITA:   if(ay < 3) agente.setY(ay + 1); break; 
                
                case PEGAR_OURO:
                    if (c.hasOuro()) {
                        pontuacao += 1000;
                        pegouOuro = true;
                        ativo = false; 
                    }
                    break;
                case SAIR:
                    if (ax==0 && ay==0 && pegouOuro) ativo = false;
                    break;
                
                case ATIRAR_CIMA:
                case ATIRAR_BAIXO:
                case ATIRAR_ESQUERDA:
                case ATIRAR_DIREITA:
                    pontuacao -= 10;
                    agente.usarFlecha();
                    break;
            }

            try {
                Celula novaC = ambiente.getCelula(agente.getX(), agente.getY());
                if (novaC.hasPoco() || novaC.hasWumpus()) {
                    pontuacao -= 1000;
                    ativo = false;
                }
            } catch (Exception e) {}
        }
        return pontuacao;
    }


    public static int avaliarCromossomo(Ambiente ambienteFixo, int[] cromossomo) {
        int x = 0;
        int y = 0;
        int score = 0;
        boolean vivo = true;
        boolean pegouOuro = false;
        
        for (int acao : cromossomo) {
            if (!vivo || pegouOuro) break;
            score--; 
            
            int novoX = x;
            int novoY = y;
            
            if (acao == CIMA) novoX--;
            else if (acao == BAIXO) novoX++;
            else if (acao == ESQUERDA) novoY--;
            else if (acao == DIREITA) novoY++;
            
            Celula c = null;
            try {
               c = ambienteFixo.getCelula(novoX, novoY);
            } catch (Exception e) {
               c = null;
            }
            
            if (c == null) {
                score -= 1; 
                continue; 
            }

            x = novoX;
            y = novoY;
            
            if (c.hasPoco() || c.hasWumpus()) {
                score -= 1000;
                vivo = false;
            } else if (c.hasOuro()) {
                score += 1000;
                pegouOuro = true;
            }
        }
        return score;
    }

    public void visualizarCromossomo(Ambiente ambienteFixo, int[] cromossomo) {
        if (this.gui == null) this.gui = new WumpusGUI();
        if (!gui.isVisible()) gui.setVisible(true);
        
        this.ambiente = ambienteFixo; 
        
        agente.setX(0);
        agente.setY(0);
        agente.setTemOuro(false);
        agente.setVivo(true);
        
        atualizarGrafico(0, 0, "Iniciando Replay...");
        
        try { Thread.sleep(1000); } catch (Exception e) {} 
        
        boolean vivo = true;
        boolean ganhou = false;
        
        for (int acao : cromossomo) {
            if (!vivo || ganhou) break;
            
            int ax = agente.getX();
            int ay = agente.getY();
            
            executarAcao(acao, ax, ay);
            
            int novoX = agente.getX();
            int novoY = agente.getY();
            Celula celulaAtual = ambiente.getCelula(novoX, novoY);
            
            String percept = "";
            if (celulaAtual.hasBrisa()) percept += "~Brisa ";
            if (celulaAtual.hasFedor()) percept += "xFedor ";
            if (celulaAtual.hasOuro()) percept += "*BRILHO"; 
            
            atualizarGrafico(novoX, novoY, percept);

            if (celulaAtual.hasOuro()) {
                ganhou = true;
                celulaAtual.setOuro(false);
                celulaAtual.setResplendor(false);
                agente.setTemOuro(true);
                
                JOptionPane.showMessageDialog(gui, "VITÓRIA! O Agente encontrou o Ouro!\n(Fitness preservado)");
                break; // 
            }
            
            if (celulaAtual.hasPoco() || celulaAtual.hasWumpus()) {
                vivo = false;
                JOptionPane.showMessageDialog(gui, "O Agente Morreu no Replay!");
                break;
            }
            
            try { Thread.sleep(300); } catch (Exception e) {}
        }

        if (this.gui != null) {
            this.gui.dispose(); 
        }
        System.exit(0);
    }

    private void executarAcao(int acao, int ax, int ay) {
        switch (acao) {
            case CIMA:
            case BAIXO:
            case ESQUERDA:
            case DIREITA:
                moverAgente(acao);
                break;
            case PEGAR_OURO:
                Celula c = ambiente.getCelula(ax, ay);
                if (c.hasOuro()) {
                    c.setOuro(false);       
                    c.setResplendor(false); 
                    agente.setTemOuro(true);
                    pontuacao += 1000;
                    System.out.println("AÇÃO: Agente pegou o OURO! 💰");
                }
                break;
            case SAIR:
                if (ax == 0 && ay == 0 && agente.temOuro()) {
                    finalizarJogo("VITÓRIA! O Agente saiu da caverna com o Ouro!", pontuacao);
                }
                break;
            case ATIRAR_CIMA:
            case ATIRAR_BAIXO:
            case ATIRAR_ESQUERDA:
            case ATIRAR_DIREITA:
                processarTiro(acao, ax, ay);
                break;
        }
        verificarMorte(agente.getX(), agente.getY());
    }

    private void moverAgente(int direcao) {
        int x = agente.getX();
        int y = agente.getY();
        int nx = x, ny = y;

        if (direcao == CIMA) nx--;
        else if (direcao == BAIXO) nx++;
        else if (direcao == ESQUERDA) ny--;
        else if (direcao == DIREITA) ny++;

        if (nx < 0 || nx > 3 || ny < 0 || ny > 3) {
            System.out.println("AÇÃO: Bateu na parede!");
        } else {
            ambiente.getCelula(x, y).temAgente = false;
            ambiente.getCelula(nx, ny).temAgente = true;
            agente.setX(nx);
            agente.setY(ny);
            System.out.println("AÇÃO: Agente moveu para [" + nx + "," + ny + "]");
        }
    }

    private void processarTiro(int direcao, int x, int y) {
        pontuacao -= 10;
        agente.usarFlecha();
        System.out.print("AÇÃO: Disparou flecha... ");
        
        boolean acertou = false;
        try {
            if (direcao == ATIRAR_CIMA && x > 0 && ambiente.getCelula(x-1, y).hasWumpus()) acertou = true;
            if (direcao == ATIRAR_BAIXO && x < 3 && ambiente.getCelula(x+1, y).hasWumpus()) acertou = true;
            if (direcao == ATIRAR_ESQUERDA && y > 0 && ambiente.getCelula(x, y-1).hasWumpus()) acertou = true;
            if (direcao == ATIRAR_DIREITA && y < 3 && ambiente.getCelula(x, y+1).hasWumpus()) acertou = true;
        } catch (Exception e) {}

        if (acertou) {
            System.out.println("GRITO! O Wumpus foi morto! 🏹🦁");
            ambiente.matarWumpus(); 
        } else {
            System.out.println("Errou.");
        }
        try { Thread.sleep(200); } catch (Exception e) {}
    }

    private void verificarMorte(int x, int y) {
        Celula c = ambiente.getCelula(x, y);
        if (c.hasPoco()) {
            System.out.println("MORREU! Caiu em um Poço.");
            finalizarJogo("DERROTA! Caiu no poço.", pontuacao - 1000);
        } else if (c.hasWumpus()) {
            System.out.println("MORREU! Devorado pelo Wumpus.");
            finalizarJogo("DERROTA! Comido pelo Wumpus.", pontuacao - 1000);
        }
    }

    private void finalizarJogo(String motivo, int pts) {
        jogoRodando = false;
        System.out.println("\n--- FIM DE JOGO ---");
        System.out.println(motivo);
        System.out.println("Pontuação Final: " + pts);
        
        if (gui != null) {
            JOptionPane.showMessageDialog(gui, motivo + "\nPontuação Final: " + pts);
            gui.dispose();
        }
    }

    private void atualizarGrafico(int ax, int ay, String percepcao) {
        if (gui == null) return; 

        String[][] mapaVisual = new String[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                mapaVisual[i][j] = "";
                try {
                    Celula c = ambiente.getCelula(i, j);
                    if (c.hasPoco()) mapaVisual[i][j] += "P";
                    if (c.hasWumpus()) mapaVisual[i][j] += "W";
                    if (c.hasOuro()) mapaVisual[i][j] += "O";
                } catch(Exception e) {}
            }
        }
        gui.atualizar(mapaVisual, ax, ay, percepcao);
    }
}