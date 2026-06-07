import java.util.*;
import java.io.*;

public class Lexer {
    private String input;
    private int pos;
    private int line;
    private int column;
    private List<Token> tokens;
    private List<String> errors;
    
    // C Keywords
    private static final Map<String, Token.TokenType> KEYWORDS = new HashMap<>();
    static {
        KEYWORDS.put("int", Token.TokenType.INT);
        KEYWORDS.put("float", Token.TokenType.FLOAT);
        KEYWORDS.put("char", Token.TokenType.CHAR);
        KEYWORDS.put("double", Token.TokenType.DOUBLE);
        KEYWORDS.put("void", Token.TokenType.VOID);
        KEYWORDS.put("if", Token.TokenType.IF);
        KEYWORDS.put("else", Token.TokenType.ELSE);
        KEYWORDS.put("for", Token.TokenType.FOR);
        KEYWORDS.put("while", Token.TokenType.WHILE);
        KEYWORDS.put("do", Token.TokenType.DO);
        KEYWORDS.put("switch", Token.TokenType.SWITCH);
        KEYWORDS.put("case", Token.TokenType.CASE);
        KEYWORDS.put("default", Token.TokenType.DEFAULT);
        KEYWORDS.put("break", Token.TokenType.BREAK);
        KEYWORDS.put("continue", Token.TokenType.CONTINUE);
        KEYWORDS.put("return", Token.TokenType.RETURN);
        KEYWORDS.put("goto", Token.TokenType.GOTO);
        KEYWORDS.put("struct", Token.TokenType.STRUCT);
    }
    
    public Lexer(String input) {
        this.input = input;
        this.pos = 0;
        this.line = 1;
        this.column = 1;
        this.tokens = new ArrayList<>();
        this.errors = new ArrayList<>();
    }
    
    public List<Token> tokenize() {
        while (pos < input.length()) {
            int prevPos;
            do {
                prevPos = pos;
                skipWhitespace();
                skipComments();
            } while (pos < input.length() && pos != prevPos);
            
            if (pos >= input.length()) break;
            
            char c = peek();
            
            if (Character.isLetter(c) || c == '_') {
                tokens.add(readIdentifierOrKeyword());
            } else if (Character.isDigit(c)) {
                tokens.add(readNumber());
            } else if (c == '"') {
                tokens.add(readString());
            } else if (c == '\'') {
                tokens.add(readCharLiteral());
            } else {
                tokens.add(readOperatorOrDelimiter());
            }
        }
        
        tokens.add(new Token(Token.TokenType.EOF, "", line, column));
        return tokens;
    }
    
    private void skipWhitespace() {
        while (pos < input.length() && Character.isWhitespace(peek())) {
            if (peek() == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
            pos++;
        }
    }
    
    private void skipComments() {
        if (pos + 1 < input.length()) {
            if (peek() == '/' && peekNext() == '/') {
                // Single-line comment
                while (pos < input.length() && peek() != '\n') {
                    pos++;
                    column++;
                }
            } else if (peek() == '/' && peekNext() == '*') {
                // Multi-line comment
                pos += 2;
                column += 2;
                while (pos + 1 < input.length()) {
                    if (peek() == '*' && peekNext() == '/') {
                        pos += 2;
                        column += 2;
                        break;
                    }
                    if (peek() == '\n') {
                        line++;
                        column = 1;
                    } else {
                        column++;
                    }
                    pos++;
                }
            }
        }
    }
    
    private Token readIdentifierOrKeyword() {
        int startLine = line;
        int startColumn = column;
        StringBuilder sb = new StringBuilder();
        
        while (pos < input.length() && (Character.isLetterOrDigit(peek()) || peek() == '_')) {
            sb.append(peek());
            column++;
            pos++;
        }
        
        String text = sb.toString();
        Token.TokenType type = KEYWORDS.getOrDefault(text, Token.TokenType.IDENTIFIER);
        return new Token(type, text, startLine, startColumn);
    }
    
    private Token readNumber() {
        int startLine = line;
        int startColumn = column;
        StringBuilder sb = new StringBuilder();
        boolean isFloat = false;
        
        while (pos < input.length() && (Character.isDigit(peek()) || peek() == '.')) {
            if (peek() == '.') {
                if (isFloat) break;
                isFloat = true;
            }
            sb.append(peek());
            column++;
            pos++;
        }
        
        String text = sb.toString();
        Token.TokenType type = isFloat ? Token.TokenType.FLOAT_LITERAL : Token.TokenType.INTEGER_LITERAL;
        return new Token(type, text, startLine, startColumn);
    }
    
    private Token readString() {
        int startLine = line;
        int startColumn = column;
        StringBuilder sb = new StringBuilder();
        sb.append(peek());
        column++;
        pos++;
        
        while (pos < input.length() && peek() != '"') {
            if (peek() == '\\') {
                sb.append(peek());
                pos++;
                column++;
                if (pos < input.length()) {
                    sb.append(peek());
                    pos++;
                    column++;
                }
            } else {
                if (peek() == '\n') {
                    line++;
                    column = 1;
                } else {
                    column++;
                }
                sb.append(peek());
                pos++;
            }
        }
        
        if (pos < input.length()) {
            sb.append(peek());
            column++;
            pos++;
        } else {
            errors.add(String.format("Unterminated string at line %d:%d", startLine, startColumn));
        }
        
        return new Token(Token.TokenType.STRING_LITERAL, sb.toString(), startLine, startColumn);
    }
    
    private Token readCharLiteral() {
        int startLine = line;
        int startColumn = column;
        StringBuilder sb = new StringBuilder();
        sb.append(peek());
        column++;
        pos++;
        
        while (pos < input.length() && peek() != '\'') {
            if (peek() == '\\') {
                sb.append(peek());
                pos++;
                column++;
                if (pos < input.length()) {
                    sb.append(peek());
                    pos++;
                    column++;
                }
            } else {
                sb.append(peek());
                column++;
                pos++;
            }
        }
        
        if (pos < input.length()) {
            sb.append(peek());
            column++;
            pos++;
        } else {
            errors.add(String.format("Unterminated character literal at line %d:%d", startLine, startColumn));
        }
        
        return new Token(Token.TokenType.CHAR_LITERAL, sb.toString(), startLine, startColumn);
    }
    
    private Token readOperatorOrDelimiter() {
        int startLine = line;
        int startColumn = column;
        char c = peek();
        column++;
        pos++;
        
        switch (c) {
            case '+': return new Token(Token.TokenType.PLUS, "+", startLine, startColumn);
            case '-': 
                if (pos < input.length() && peek() == '>') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.ARROW, "->", startLine, startColumn);
                }
                return new Token(Token.TokenType.MINUS, "-", startLine, startColumn);
            case '*': return new Token(Token.TokenType.MULTIPLY, "*", startLine, startColumn);
            case '/': return new Token(Token.TokenType.DIVIDE, "/", startLine, startColumn);
            case '%': return new Token(Token.TokenType.MODULO, "%", startLine, startColumn);
            
            case '=':
                if (pos < input.length() && peek() == '=') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.EQ, "==", startLine, startColumn);
                }
                return new Token(Token.TokenType.ASSIGN, "=", startLine, startColumn);
                
            case '!':
                if (pos < input.length() && peek() == '=') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.NE, "!=", startLine, startColumn);
                }
                return new Token(Token.TokenType.NOT, "!", startLine, startColumn);
                
            case '<':
                if (pos < input.length() && peek() == '=') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.LE, "<=", startLine, startColumn);
                }
                return new Token(Token.TokenType.LT, "<", startLine, startColumn);
                
            case '>':
                if (pos < input.length() && peek() == '=') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.GE, ">=", startLine, startColumn);
                }
                return new Token(Token.TokenType.GT, ">", startLine, startColumn);
                
            case '&':
                if (pos < input.length() && peek() == '&') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.AND, "&&", startLine, startColumn);
                }
                return new Token(Token.TokenType.BITWISE_AND, "&", startLine, startColumn);
                
            case '|':
                if (pos < input.length() && peek() == '|') {
                    column++;
                    pos++;
                    return new Token(Token.TokenType.OR, "||", startLine, startColumn);
                }
                return new Token(Token.TokenType.BITWISE_OR, "|", startLine, startColumn);
                
            case '(': return new Token(Token.TokenType.LPAREN, "(", startLine, startColumn);
            case ')': return new Token(Token.TokenType.RPAREN, ")", startLine, startColumn);
            case '{': return new Token(Token.TokenType.LBRACE, "{", startLine, startColumn);
            case '}': return new Token(Token.TokenType.RBRACE, "}", startLine, startColumn);
            case '[': return new Token(Token.TokenType.LBRACKET, "[", startLine, startColumn);
            case ']': return new Token(Token.TokenType.RBRACKET, "]", startLine, startColumn);
            case ';': return new Token(Token.TokenType.SEMICOLON, ";", startLine, startColumn);
            case ',': return new Token(Token.TokenType.COMMA, ",", startLine, startColumn);
            case ':': return new Token(Token.TokenType.COLON, ":", startLine, startColumn);
            case '.': return new Token(Token.TokenType.DOT, ".", startLine, startColumn);
            
            default:
                errors.add(String.format("Unexpected character '%c' at line %d:%d", c, startLine, startColumn));
                return new Token(Token.TokenType.ERROR, String.valueOf(c), startLine, startColumn);
        }
    }
    
    private char peek() {
        return input.charAt(pos);
    }
    
    private char peekNext() {
        return (pos + 1 < input.length()) ? input.charAt(pos + 1) : '\0';
    }
    
    public List<String> getErrors() {
        return errors;
    }
}
