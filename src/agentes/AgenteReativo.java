package agentes;

import java.util.Random;

public class AgenteReativo extends AgenteGenerico {
    private Random random = new Random();

    @Override
    public int escolherAcao(boolean brisa, boolean fedor, boolean resplendor, boolean colidiu) {
        
        if (resplendor && !temOuro) {
            System.out.println("Agente v1: Viu brilho! Pegando ouro.");
            return PEGAR_OURO;
        }

        if (temOuro && x == 0 && y == 0) {
            System.out.println("Agente v1: Tenho ouro e estou em casa. Tchau!");
            return SAIR;
        }
        
        return random.nextInt(4);
    }
}