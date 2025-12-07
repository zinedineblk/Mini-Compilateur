import java.util.ArrayList;
import java.util.List;

public class PythonParser {
    private final List<Token> tokens;
    private int current = 0;
    private final List<String> erreurs = new ArrayList<>();

    public PythonParser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<String> getErreurs() { return erreurs; }


    public void parse() {
        analyserSuiteInstructions();
    }



    private void analyserSuiteInstructions() {

        if (estFini()) {
            return;
        }

        try {
  
            if (check(TypeToken.NOUVELLE_LIGNE) || check(TypeToken.INDENTATION)) {
                avancer();
                analyserSuiteInstructions(); 
                return;
            }

 
            if (matchMotCle("for")) {
                analyserFor();
            } 
            else if (matchMotCle("if") || matchMotCle("while") || matchMotCle("def")) {
                ignorerInstruction(); 
            } 
            else if (check(TypeToken.IDENTIFIANT)) {
   
                Token next = peekNext();
                
                if (next.getLexeme().equals("=")) {
                    analyserAssignation();
                } 
                else if (next.getLexeme().equals("(")) {

                    analyserInstructionSimple();
                } 
                else {

                    throw new RuntimeException("Instruction invalide : '" + regarder().getLexeme() + 
                        "'. Attendu '=' ou '(' après l'identifiant.");
                }
            } 
            else {
                throw new RuntimeException("Début d'instruction non reconnu : " + regarder().getLexeme());
            }

            analyserSuiteInstructions();

        } catch (Exception e) {
            erreurs.add("Erreur Ligne " + regarder().getLigne() + " : " + e.getMessage());
            synchroniser(); 
            analyserSuiteInstructions();
        }
    }

    private void analyserFor() {

        consommer(TypeToken.IDENTIFIANT, "Nom de variable attendu après 'for'");
        consommer(TypeToken.MOT_CLE, "in");
        
        recupererResteDeLigneAvantDeuxPoints(); 
        
        consommer(TypeToken.DELIMITEUR, ":");
        consommer(TypeToken.NOUVELLE_LIGNE, "Saut de ligne attendu après ':'");

        if (!check(TypeToken.INDENTATION)) {
            throw new RuntimeException("Bloc indenté attendu après la ligne 'for'");
        }
        
        String indentLevel = regarder().getLexeme();
        

        analyserBloc(indentLevel);
    }

    private void analyserBloc(String indentLevel) {

        if (!check(TypeToken.INDENTATION)) return;
        if (regarder().getLexeme().length() < indentLevel.length()) return;

        avancer(); 

    
        if (check(TypeToken.IDENTIFIANT)) {
  
            Token next = peekNext();
            if (next.getLexeme().equals("=")) {
                analyserAssignation();
            } else if (next.getLexeme().equals("(")) {
                analyserInstructionSimple();
            } else {
                 throw new RuntimeException("Instruction invalide dans le bloc : '" + regarder().getLexeme() + 
                        "'. Attendu '=' ou '('.");
            }
        } 
        else if (matchMotCle("if") || matchMotCle("while")) {
            ignorerInstruction(); 
        } 
        else {

             avancer();
        }


        analyserBloc(indentLevel);
    }

    private void analyserAssignation() {
        avancer(); 
        avancer(); 
        recupererResteDeLigne(); 
        if (check(TypeToken.NOUVELLE_LIGNE)) avancer();
    }

    private void analyserInstructionSimple() {
       
        recupererResteDeLigne();
        if (check(TypeToken.NOUVELLE_LIGNE)) avancer();
    }



    private void ignorerInstruction() {
        recupererResteDeLigne();
        if (check(TypeToken.NOUVELLE_LIGNE)) avancer();
        if (check(TypeToken.INDENTATION)) {
            ignorerBlocRecursif(regarder().getLexeme());
        }
    }

    private void ignorerBlocRecursif(String indentLevel) {
        if (!check(TypeToken.INDENTATION) || !regarder().getLexeme().equals(indentLevel)) {
            return;
        }
        recupererResteDeLigne();
        if (check(TypeToken.NOUVELLE_LIGNE)) avancer();
        ignorerBlocRecursif(indentLevel);
    }

    private void synchroniser() {
        if (estFini() || check(TypeToken.NOUVELLE_LIGNE)) {
            if (!estFini()) avancer();
            return;
        }
        avancer();
        synchroniser();
    }

    private String recupererResteDeLigneAvantDeuxPoints() {
        StringBuilder sb = new StringBuilder();
        while (!check(TypeToken.NOUVELLE_LIGNE) && !estFini()) {
            if (regarder().getType() == TypeToken.DELIMITEUR && regarder().getLexeme().equals(":")) break;
            sb.append(avancer().getLexeme()).append(" ");
        }
        return sb.toString().trim();
    }
    
    private String recupererResteDeLigne() {
        StringBuilder sb = new StringBuilder();
        while (!check(TypeToken.NOUVELLE_LIGNE) && !estFini()) {
            sb.append(avancer().getLexeme()).append(" ");
        }
        return sb.toString().trim();
    }

    private Token consommer(TypeToken type, String erreur) {
        if (check(type)) return avancer();
        throw new RuntimeException(erreur);
    }
    
    private Token consommer(TypeToken type, String lexeme, String erreur) {
        if (check(type) && regarder().getLexeme().equals(lexeme)) return avancer();
        throw new RuntimeException(erreur != null ? erreur : "Attendu '" + lexeme + "'");
    }

    private boolean matchMotCle(String mot) {
        if (check(TypeToken.MOT_CLE) && regarder().getLexeme().equals(mot)) {
            avancer();
            return true;
        }
        return false;
    }

    private boolean check(TypeToken type) {
        if (estFini()) return false;
        return regarder().getType() == type;
    }

    private Token regarder() { return tokens.get(current); }
    
    private Token peekNext() { 
        if (current + 1 < tokens.size()) return tokens.get(current + 1);
        return tokens.get(current);
    }
    
    private Token avancer() { 
        if (!estFini()) current++; 
        return tokens.get(current - 1); 
    }
    
    private boolean estFini() { return regarder().getType() == TypeToken.FIN_DE_FICHIER; }
}