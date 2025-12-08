import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.nio.file.Files;   // <--- NOUVEAU
import java.nio.file.Paths;   // <--- NOUVEAU
import java.io.IOException;   // <--- NOUVEAU

public class Interface {

    public static void main(String[] args) {
        JFrame fenetre = new JFrame("Validateur Syntaxique Python (BNF Récursif)");
        fenetre.setSize(900, 600);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLayout(new BorderLayout());

 
        JTextArea zoneCode = new JTextArea();
        zoneCode.setFont(new Font("Monospaced", Font.PLAIN, 14));

        
        try {
            
            String contenu = new String(Files.readAllBytes(Paths.get("test.py")));
            zoneCode.setText(contenu);
        } catch (IOException e) {
            
            zoneCode.setText("# Fichier 'test.py' non trouvé.\n" +
                             "# Créez un fichier test.py à côté de l'exécutable\n" +
                             "# pour charger votre code automatiquement.");
        }
        // --- FIN MODIFICATION ---
        
        // Zone de Résultat (Droite)
        JTextArea zoneResultat = new JTextArea();
        zoneResultat.setEditable(false);
        zoneResultat.setFont(new Font("Monospaced", Font.BOLD, 14));
        zoneResultat.setBackground(new Color(230, 230, 230));

        JPanel panneauCentral = new JPanel(new GridLayout(1, 2, 10, 10));
        panneauCentral.add(new JScrollPane(zoneCode));
        panneauCentral.add(new JScrollPane(zoneResultat));
        panneauCentral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Bouton Analyser
        JButton bouton = new JButton("Analyser le Code");
        bouton.setFont(new Font("SansSerif", Font.BOLD, 16));
        bouton.setBackground(new Color(70, 130, 180));
        bouton.setForeground(Color.WHITE);

        bouton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String codeSource = zoneCode.getText(); // On prend le texte affiché
                
                // Analyse Lexicale
                PythonLexer lexer = new PythonLexer(codeSource);
                List<Token> tokens = lexer.tokenize();

                // Analyse Syntaxique
                PythonParser parser = new PythonParser(tokens);
                parser.parse();
                List<String> erreurs = parser.getErreurs();

                StringBuilder sb = new StringBuilder();

                // --- AFFICHAGE RESULTAT ---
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
                    sb.append("Le code respecte la grammaire BNF définie.\n");
                    sb.append("Analyse récursive terminée avec succès.");
                    zoneResultat.setForeground(new Color(0, 128, 0)); // Vert foncé
                }

                zoneResultat.setText(sb.toString());
            }
        });

        fenetre.add(panneauCentral, BorderLayout.CENTER);
        fenetre.add(bouton, BorderLayout.SOUTH);
        fenetre.setVisible(true);
    }
}
