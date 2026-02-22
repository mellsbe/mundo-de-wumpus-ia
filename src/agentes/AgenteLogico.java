package agentes;

import java.util.*;

public class AgenteLogico extends AgenteGenerico {    
    private enum StatusCelula {
        DESCONHECIDO,
        SEGURO,        
        VISITADO,      
        PERIGO_POSSIVEL, 
        PERIGO_CONFIRMADO 
    }

    private class Coordenada {
        int r, c; 
        Coordenada(int r, int c) { this.r = r; this.c = c; }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Coordenada)) return false;
            Coordenada that = (Coordenada) o;
            return r == that.r && c == that.c;
        }
        @Override
        public int hashCode() { return Objects.hash(r, c); }
    }

    private StatusCelula[][] mapaMental = new StatusCelula[4][4];
    private Queue<Coordenada> fronteiraSegura = new LinkedList<>(); 
    private Queue<Integer> filaDeMovimentos = new LinkedList<>(); 
    private Random random = new Random();

    public AgenteLogico() {
        for(int i=0; i<4; i++) {
            for(int j=0; j<4; j++) {
                mapaMental[i][j] = StatusCelula.DESCONHECIDO;
            }
        }
    }

    @Override
    public int escolherAcao(boolean brisa, boolean fedor, boolean resplendor, boolean colidiu) {
        
        atualizarBaseDeConhecimento(x, y, brisa, fedor);

        if (resplendor && !temOuro) {
            System.out.println("Agente Lógico: BRILHO! Pegando o ouro.");
            fronteiraSegura.clear(); 
            filaDeMovimentos.clear();
            return PEGAR_OURO;
        }

        if (temOuro) {
            if (x == 0 && y == 0) return SAIR;
            if (filaDeMovimentos.isEmpty()) {
                List<Integer> caminho = calcularCaminho(new Coordenada(x, y), new Coordenada(0, 0));
                filaDeMovimentos.addAll(caminho);
            }
            if (!filaDeMovimentos.isEmpty()) return filaDeMovimentos.poll();
            return random.nextInt(4);
        }

        if (!filaDeMovimentos.isEmpty()) {
            return filaDeMovimentos.poll();
        }

        int movimentoSeguro = buscarVizinhoSeguroImediato();
        if (movimentoSeguro != -1) {
            return movimentoSeguro;
        }

        while (!fronteiraSegura.isEmpty()) {
            Coordenada destino = fronteiraSegura.poll();
            
            if (mapaMental[destino.r][destino.c] != StatusCelula.VISITADO) {
                System.out.println("Agente Lógico: Voltando para área segura em [" + destino.r + "," + destino.c + "]...");
                List<Integer> caminho = calcularCaminho(new Coordenada(x, y), destino);
                if (caminho != null && !caminho.isEmpty()) {
                    filaDeMovimentos.addAll(caminho);
                    return filaDeMovimentos.poll();
                }
            }
        }

        if (fedor && temFlecha) {
             int direcaoTiro = tentarMatarWumpus();
             if (direcaoTiro != -1) return direcaoTiro;
        }

        System.out.println("Agente Lógico: Sem certezas... vou ter que ARRISCAR!");
        
        return escolherMovimentoArriscado();

    }

    private void atualizarBaseDeConhecimento(int lin, int col, boolean brisa, boolean fedor) {
        mapaMental[lin][col] = StatusCelula.VISITADO;

        boolean aquiEhSeguro = !brisa && !fedor;

        List<Coordenada> vizinhos = getCoordenadasVizinhas(lin, col);

        for (Coordenada c : vizinhos) {
            if (mapaMental[c.r][c.c] == StatusCelula.VISITADO || 
                mapaMental[c.r][c.c] == StatusCelula.SEGURO) {
                continue;
            }

            if (aquiEhSeguro) {
                mapaMental[c.r][c.c] = StatusCelula.SEGURO;
                if (!fronteiraSegura.contains(c)) {
                    fronteiraSegura.add(c); 
                }
            } else {
                if (mapaMental[c.r][c.c] == StatusCelula.DESCONHECIDO) {
                    mapaMental[c.r][c.c] = StatusCelula.PERIGO_POSSIVEL;
                }
            }
        }
    }

    private int buscarVizinhoSeguroImediato() {
        if (ehSeguroENaoVisitado(x - 1, y)) return CIMA;
        if (ehSeguroENaoVisitado(x + 1, y)) return BAIXO;
        if (ehSeguroENaoVisitado(x, y - 1)) return ESQUERDA;
        if (ehSeguroENaoVisitado(x, y + 1)) return DIREITA;
        return -1;
    }

    private boolean ehSeguroENaoVisitado(int r, int c) {
        if (r < 0 || r > 3 || c < 0 || c > 3) return false;
        return mapaMental[r][c] == StatusCelula.SEGURO;
    }

    private List<Integer> calcularCaminho(Coordenada inicio, Coordenada fim) {
        Queue<Coordenada> fila = new LinkedList<>();
        Map<Coordenada, Coordenada> veioDe = new HashMap<>();
        Map<Coordenada, Integer> movimentoParaChegar = new HashMap<>();
        
        fila.add(inicio);
        veioDe.put(inicio, null);

        boolean encontrou = false;

        while(!fila.isEmpty()) {
            Coordenada atual = fila.poll();

            if (atual.equals(fim)) {
                encontrou = true;
                break;
            }

            for (Coordenada viz : getCoordenadasVizinhas(atual.r, atual.c)) {
                boolean transitavel = (mapaMental[viz.r][viz.c] == StatusCelula.VISITADO) || viz.equals(fim);
                
                if (transitavel && !veioDe.containsKey(viz)) {
                    fila.add(viz);
                    veioDe.put(viz, atual);
                    movimentoParaChegar.put(viz, getDirecaoEntre(atual, viz));
                }
            }
        }

        if (!encontrou) return new ArrayList<>(); 

        LinkedList<Integer> caminho = new LinkedList<>();
        Coordenada atual = fim;
        while (!atual.equals(inicio)) {
            caminho.addFirst(movimentoParaChegar.get(atual));
            atual = veioDe.get(atual);
        }
        return caminho;
    }


    private List<Coordenada> getCoordenadasVizinhas(int r, int c) {
        List<Coordenada> lista = new ArrayList<>();
        if (r > 0) lista.add(new Coordenada(r - 1, c)); // Cima
        if (r < 3) lista.add(new Coordenada(r + 1, c)); // Baixo
        if (c > 0) lista.add(new Coordenada(r, c - 1)); // Esquerda
        if (c < 3) lista.add(new Coordenada(r, c + 1)); // Direita
        return lista;
    }

    private int getDirecaoEntre(Coordenada de, Coordenada para) {
        if (para.r < de.r) return CIMA;
        if (para.r > de.r) return BAIXO;
        if (para.c < de.c) return ESQUERDA;
        if (para.c > de.c) return DIREITA;
        return -1;
    }

    private int tentarMatarWumpus() {
        System.out.println("Agente Lógico: Sinto fedor e estou encurralado. Hora de MATAR!");
        
        if (x > 0 && mapaMental[x-1][y] != StatusCelula.VISITADO) {
            return ATIRAR_CIMA; 
        }
        
        if (x < 3 && mapaMental[x+1][y] != StatusCelula.VISITADO) {
            return ATIRAR_BAIXO;
        }
        
        if (y > 0 && mapaMental[x][y-1] != StatusCelula.VISITADO) {
            return ATIRAR_ESQUERDA;
        }
        
        if (y < 3 && mapaMental[x][y+1] != StatusCelula.VISITADO) {
            return ATIRAR_DIREITA;
        }
        
        return -1;
    }

    private int escolherMovimentoArriscado() {
        List<Integer> validos = new ArrayList<>();
        if (x > 0) validos.add(CIMA);
        if (x < 3) validos.add(BAIXO);
        if (y > 0) validos.add(ESQUERDA);
        if (y < 3) validos.add(DIREITA);
        if (validos.isEmpty()) return random.nextInt(4);
        return validos.get(random.nextInt(validos.size()));
    }
}