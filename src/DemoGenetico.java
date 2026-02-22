import ambiente.Ambiente;
import genetico.AlgoritmoGenetico;
import genetico.Cromossomo;
import motor.Simulador;
import javax.swing.JOptionPane;

public class DemoGenetico {

    public static void main(String[] args) {
        int tamanhoMapa = 10; 
        
        System.out.println("DEMONSTRAÇÃO VISUAL DO AGENTE GENÉTICO");
        System.out.println("Gerando Mapa " + tamanhoMapa + "x" + tamanhoMapa + "...");
        
        Ambiente ambiente = new Ambiente(tamanhoMapa);
        
        ambiente.imprimirMapa(); 
        
        System.out.println("\nTreinando Agente (Aguarde, isso é rápido no modo texto)...");
        
        long inicio = System.currentTimeMillis();
        
        AlgoritmoGenetico ga = new AlgoritmoGenetico(ambiente);
        Cromossomo campeao = ga.executar();
        
        long fim = System.currentTimeMillis();
        System.out.println("Treinamento concluído em " + (fim - inicio) + "ms!");
        System.out.println("Melhor Fitness encontrado: " + campeao.getFitness());
        
        String msg = "Treinamento Finalizado!\nFitness: " + campeao.getFitness() + "\nVamos assistir?";
        JOptionPane.showMessageDialog(null, msg);
        
        Simulador visualizador = new Simulador();
        
        visualizador.visualizarCromossomo(ambiente, campeao.getGenes());
    }
}