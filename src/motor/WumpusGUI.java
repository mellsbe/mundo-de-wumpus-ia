package motor; 

import javax.swing.*;
import java.awt.*;
import javax.swing.border.LineBorder;

public class WumpusGUI extends JFrame {
    
    private JPanel[][] celulas = new JPanel[4][4];
    private JLabel[][] labels = new JLabel[4][4];

    public WumpusGUI() {
        setTitle("Mundo de Wumpus - Agente Inteligente");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 4));

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                celulas[i][j] = new JPanel();
                celulas[i][j].setLayout(new BorderLayout());
                celulas[i][j].setBorder(new LineBorder(Color.BLACK));
                celulas[i][j].setBackground(Color.WHITE);
                
                labels[i][j] = new JLabel("", SwingConstants.CENTER);
                labels[i][j].setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40)); // Fonte para Emojis
                
                celulas[i][j].add(labels[i][j], BorderLayout.CENTER);
                add(celulas[i][j]);
            }
        }
        
        setLocationRelativeTo(null); 
        setVisible(true);
    }

    public void atualizar(String[][] mapa, int agenteX, int agenteY, String infoPercepcao) {
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                String conteudo = mapa[i][j];
                StringBuilder texto = new StringBuilder("<html><center>");
                
                Color fundo = new Color(245, 245, 245); 
                
                if (conteudo.contains("P")) {
                    texto.append("🕳️<br>"); 
                    fundo = new Color(50, 50, 50); 
                }
                if (conteudo.contains("W")) {
                    texto.append("🦁<br>"); 
                    fundo = new Color(200, 100, 100); 
                }
                if (conteudo.contains("O")) {
                    texto.append("💰<br>"); 
                    fundo = new Color(255, 215, 0); 
                }
                
                if (i == agenteX && j == agenteY) {
                    texto.append("🤖"); 
                    fundo = Color.CYAN; 
                    
                    if (!infoPercepcao.isEmpty()) {
                        texto.append("<br><span style='font-size:8px;'>" + infoPercepcao + "</span>");
                    }
                }

                texto.append("</center></html>");
                labels[i][j].setText(texto.toString());
                celulas[i][j].setBackground(fundo);
                
                if (i == agenteX && j == agenteY && (conteudo.contains("P") || conteudo.contains("W"))) {
                   celulas[i][j].setBackground(Color.RED);
                }
            }
        }
        
        this.revalidate();
        this.repaint();
        
        try {
            Thread.sleep(500); 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}