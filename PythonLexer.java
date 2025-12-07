import java.util.ArrayList;
import java.util.List;

public class PythonLexer {
    private final String source;
    private int pos = 0;
    private int ligne = 1;
    
    
    private final String[] MOTS_CLES = {
        "for", "in", "if", "else", "elif", "while", "def", "class", 
        "return", "import", "from", "as", "pass", "break", "continue",
        "and", "or", "not",  "None", "True", "False", "return",
        "Bellik", "Zineddine" 
    };

    public PythonLexer(String source) {
        this.source = source;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (peek() != '\0') {
            char c = peek();

            if (c == ' ' && (tokens.isEmpty() || tokens.get(tokens.size()-1).getType() == TypeToken.NOUVELLE_LIGNE)) {
                StringBuilder espaces = new StringBuilder();
                while (peek() == ' ') {
                    espaces.append(peek());
                    advance();
                }
                tokens.add(new Token(TypeToken.INDENTATION, espaces.toString(), ligne));
                continue;
            }

            if (c == ' ' || c == '\t' || c == '\r') {
                advance();
                continue;
            }

            if (c == '\n') {
                tokens.add(new Token(TypeToken.NOUVELLE_LIGNE, "\\n", ligne));
                ligne++;
                advance();
                continue;
            }

            // Commentaires
            if (c == '#') {
                while (peek() != '\n' && peek() != '\0') {
                    advance();
                }
                continue;
            }

            // Opérateurs et Délimiteurs
            if (estOperateur(c)) {
                if (peekNext() == '=') {
                    tokens.add(new Token(TypeToken.OPERATEUR, "" + c + advance(), ligne));
                } else {
                    tokens.add(new Token(TypeToken.OPERATEUR, String.valueOf(c), ligne));
                    advance();
                }
                continue;
            }
            
            if (estDelimiteur(c)) {
                tokens.add(new Token(TypeToken.DELIMITEUR, String.valueOf(c), ligne));
                advance();
                continue;
            }

            // Nombres
            if (estChiffre(c)) {
                StringBuilder sb = new StringBuilder();
                while (estChiffre(peek())) {
                    sb.append(advance());
                }
                tokens.add(new Token(TypeToken.NOMBRE, sb.toString(), ligne));
                continue;
            }

            // Mots 
            if (estLettre(c)) {
                StringBuilder sb = new StringBuilder();
                while (estLettre(peek()) || estChiffre(peek()) || peek() == '_') {
                    sb.append(advance());
                }
                String mot = sb.toString();
                
                if (estMotCle(mot)) {
                    tokens.add(new Token(TypeToken.MOT_CLE, mot, ligne));
                } else {
                    tokens.add(new Token(TypeToken.IDENTIFIANT, mot, ligne));
                }
                continue;
            }

            // Chaines de caractères 
            if (c == '"' || c == '\'') {
                char quote = advance(); 
                StringBuilder sb = new StringBuilder();
                sb.append(quote);
                while (peek() != '\0' && peek() != quote) {
                    sb.append(advance());
                }
                if (peek() == quote) sb.append(advance()); 
                tokens.add(new Token(TypeToken.CHAINE, sb.toString(), ligne));
                continue;
            }

            // Caractère inconnu 
            System.err.println("Erreur Lexicale Ligne " + ligne + " : Caractère inattendu '" + c + "'");
            advance();
        }
        tokens.add(new Token(TypeToken.FIN_DE_FICHIER, "EOF", ligne));
        return tokens;
    }



    private char peek() {
        try { return source.charAt(pos); } catch (Exception e) { return '\0'; }
    }
    
    private char peekNext() {
        try { return source.charAt(pos + 1); } catch (Exception e) { return '\0'; }
    }

    private char advance() {
        char c = peek();
        if (c != '\0') pos++;
        return c;
    }

    private boolean estChiffre(char c) { return c >= '0' && c <= '9'; }
    private boolean estLettre(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }
    
    private boolean estOperateur(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '=' || c == '<' || c == '>' || c == '!';
    }
    
    private boolean estDelimiteur(char c) {
        return c == ':' || c == '(' || c == ')' || c == '[' || c == ']' || c == ',' || c == '.';
    }

    private boolean estMotCle(String mot) {
        for (String k : MOTS_CLES) {
            if (k.equals(mot)) return true;
        }
        return false;
    }
}