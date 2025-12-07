import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Interface {

    public static void main(String[] args) {
        JFrame fenetre = new JFrame("Validateur Syntaxique Python (BNF Récursif)");
        fenetre.setSize(900, 600);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLayout(new BorderLayout());

        
        JTextArea zoneCode = new JTextArea();
        zoneCode.setText("for i in range(5):\n    print(i)\n    x = x + 1\n\nfor k in liste\n    print(k)\n");
        zoneCode.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        
        JTextArea zoneResultat = new JTextArea();
        zoneResultat.setEditable(false);
        zoneResultat.setFont(new Font("Monospaced", Font.BOLD, 14));
        zoneResultat.setBackground(new Color(230, 230, 230));

        JPanel panneauCentral = new JPanel(new GridLayout(1, 2, 10, 10));
        panneauCentral.add(new JScrollPane(zoneCode));
        panneauCentral.add(new JScrollPane(zoneResultat));
        panneauCentral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton bouton = new JButton(">>> VÉRIFIER LA SYNTAXE <<<");
        bouton.setFont(new Font("Arial", Font.BOLD, 20));
        bouton.setBackground(new Color(50, 100, 200)); // Bleu
        bouton.setForeground(Color.WHITE);
        
        bouton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                zoneResultat.setText(""); 
                
                try {
                    String texte = zoneCode.getText();
                    
                    
                    PythonLexer lexer = new PythonLexer(texte);
                    List<Token> tokens = lexer.tokenize();
                    
                    
                    PythonParser parser = new PythonParser(tokens);
                    parser.parse(); 
                    
                    List<String> erreurs = parser.getErreurs();
                    StringBuilder sb = new StringBuilder();

                    
                    if (!erreurs.isEmpty()) {
                        sb.append("##############################\n");
                        sb.append("#      ERREURS DETECTEES     #\n");
                        sb.append("##############################\n\n");
                        for (String err : erreurs) {
                            sb.append("[X] ").append(err).append("\n\n");
                        }
                        zoneResultat.setForeground(Color.RED);
                    } else {
                        sb.append("##############################\n");
                        sb.append("#      SYNTAXE VALIDE        #\n");
                        sb.append("##############################\n\n");
                        sb.append("Le code respecte la grammaire définie.\n");
                        sb.append("Analyse récursive terminée avec succès.");
                        zoneResultat.setForeground(new Color(0, 128, 0)); 
                    }

                    zoneResultat.setText(sb.toString());

                } catch (Exception ex) {
                    zoneResultat.setText("ERREUR INTERNE : " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        });

        fenetre.add(panneauCentral, BorderLayout.CENTER);
        fenetre.add(bouton, BorderLayout.SOUTH);
        fenetre.setVisible(true);
    }
}

