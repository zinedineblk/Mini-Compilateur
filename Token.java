public class Token {
    private final TypeToken type;
    private final String lexeme;
    private final int ligne;

    public Token(TypeToken type, String lexeme, int ligne) {
        this.type = type;
        this.lexeme = lexeme;
        this.ligne = ligne;
    }

    public TypeToken getType() { return type; }
    public String getLexeme() { return lexeme; }
    public int getLigne() { return ligne; }

    @Override
    public String toString() {
        return "Ligne " + ligne + " : [" + type + "] " + lexeme;
    }
}
