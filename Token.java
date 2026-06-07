public class Token {
    public enum TokenType {
        // Keywords
        INT, FLOAT, CHAR, DOUBLE, VOID,
        IF, ELSE, FOR, WHILE, DO, SWITCH, CASE, DEFAULT,
        BREAK, CONTINUE, RETURN, GOTO, STRUCT,
        
        // Identifiers and Literals
        IDENTIFIER, INTEGER_LITERAL, FLOAT_LITERAL, CHAR_LITERAL, STRING_LITERAL,
        
        // Operators
        PLUS, MINUS, MULTIPLY, DIVIDE, MODULO,
        ASSIGN, EQ, NE, LT, GT, LE, GE,
        AND, OR, NOT, BITWISE_AND, BITWISE_OR, BITWISE_XOR,
        
        // Delimiters
        LPAREN, RPAREN, LBRACE, RBRACE, LBRACKET, RBRACKET,
        SEMICOLON, COMMA, COLON, DOT, ARROW,
        
        // Special
        EOF, ERROR
    }
    
    private TokenType type;
    private String value;
    private int line;
    private int column;
    
    public Token(TokenType type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }
    
    public TokenType getType() { return type; }
    public String getValue() { return value; }
    public int getLine() { return line; }
    public int getColumn() { return column; }
    
    @Override
    public String toString() {
        return String.format("<%s, \"%s\"> at line %d:%d", type, value, line, column);
    }
}
