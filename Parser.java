import java.util.*;

public class Parser {
    private List<Token> tokens;
    private int pos;
    private SymbolTable symbolTable;
    private ParseTree parseTree;
    private List<String> errors;
    
    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
        this.symbolTable = new SymbolTable();
        this.parseTree = new ParseTree();
        this.errors = new ArrayList<>();
    }
    
    public ParseTree parse() {
        ParseTree.Node root = parseTranslationUnit();
        parseTree.setRoot(root);
        return parseTree;
    }
    
    private ParseTree.Node parseTranslationUnit() {
        ParseTree.Node node = new ParseTree.Node("TranslationUnit");
        
        while (current().getType() != Token.TokenType.EOF) {
            if (isDeclarationOrFunction()) {
                if (isFunctionDefinition()) {
                    node.addChild(parseFunctionDefinition());
                } else {
                    node.addChild(parseDeclaration());
                }
            } else {
                errors.add("Expected declaration or function at line " + current().getLine());
                break;
            }
        }
        
        return node;
    }
    
    private ParseTree.Node parseFunctionDefinition() {
        ParseTree.Node node = new ParseTree.Node("FunctionDefinition");
        
        // Parse return type
        ParseTree.Node typeNode = new ParseTree.Node("Type");
        typeNode.addChild(new ParseTree.Node(current().getValue()));
        String returnType = current().getValue();
        consume();
        node.addChild(typeNode);
        
        // Parse function name
        ParseTree.Node nameNode = new ParseTree.Node("FunctionName");
        nameNode.addChild(new ParseTree.Node(current().getValue()));
        String functionName = current().getValue();
        consume();
        node.addChild(nameNode);
        
        // Add function to symbol table
        symbolTable.addSymbol(functionName, returnType, "function");
        
        // Enter scope for parameters and body
        symbolTable.enterScope();
        
        // Parse parameters
        node.addChild(parseParameterList());
        
        // Parse body without entering scope again
        node.addChild(parseCompoundStatementInternal(false));
        
        symbolTable.exitScope();
        
        return node;
    }
    
    private ParseTree.Node parseParameterList() {
        ParseTree.Node node = new ParseTree.Node("ParameterList");
        
        consume(); // consume '('
        
        if (current().getType() != Token.TokenType.RPAREN) {
            node.addChild(parseParameterDeclaration());
            
            while (current().getType() == Token.TokenType.COMMA) {
                consume();
                node.addChild(parseParameterDeclaration());
            }
        }
        
        consume(); // consume ')'
        return node;
    }
    
    private ParseTree.Node parseParameterDeclaration() {
        ParseTree.Node node = new ParseTree.Node("ParameterDeclaration");
        
        String type = current().getValue();
        ParseTree.Node typeNode = new ParseTree.Node("Type");
        typeNode.addChild(new ParseTree.Node(current().getValue()));
        consume();
        node.addChild(typeNode);
        
        String name = current().getValue();
        ParseTree.Node nameNode = new ParseTree.Node("Identifier");
        nameNode.addChild(new ParseTree.Node(current().getValue()));
        consume();
        node.addChild(nameNode);
        
        // Add parameter to symbol table
        symbolTable.addSymbol(name, type, "parameter");
        
        return node;
    }
    
    private ParseTree.Node parseCompoundStatement() {
        return parseCompoundStatementInternal(true);
    }
    
    private ParseTree.Node parseCompoundStatementInternal(boolean enterNewScope) {
        ParseTree.Node node = new ParseTree.Node("CompoundStatement");
        
        if (enterNewScope) {
            symbolTable.enterScope();
        }
        
        consume(); // consume '{'
        
        while (current().getType() != Token.TokenType.RBRACE && 
               current().getType() != Token.TokenType.EOF) {
            if (isDeclaration()) {
                node.addChild(parseDeclaration());
            } else {
                node.addChild(parseStatement());
            }
        }
        
        if (current().getType() == Token.TokenType.RBRACE) {
            consume();
        }
        
        if (enterNewScope) {
            symbolTable.exitScope();
        }
        
        return node;
    }
    
    private ParseTree.Node parseDeclaration() {
        ParseTree.Node node = new ParseTree.Node("Declaration");
        
        String type = current().getValue();
        ParseTree.Node typeNode = new ParseTree.Node("Type");
        typeNode.addChild(new ParseTree.Node(current().getValue()));
        consume();
        node.addChild(typeNode);
        
        ParseTree.Node initNode = parseInitDeclaratorList(type);
        node.addChild(initNode);
        
        if (current().getType() == Token.TokenType.SEMICOLON) {
            consume();
        }
        
        return node;
    }
    
    private ParseTree.Node parseInitDeclaratorList(String type) {
        ParseTree.Node node = new ParseTree.Node("InitDeclaratorList");
        
        node.addChild(parseInitDeclarator(type));
        
        while (current().getType() == Token.TokenType.COMMA) {
            consume();
            node.addChild(parseInitDeclarator(type));
        }
        
        return node;
    }
    
    private ParseTree.Node parseInitDeclarator(String type) {
        ParseTree.Node node = new ParseTree.Node("InitDeclarator");
        
        String name = current().getValue();
        ParseTree.Node nameNode = new ParseTree.Node("Identifier");
        nameNode.addChild(new ParseTree.Node(current().getValue()));
        consume();
        node.addChild(nameNode);
        
        // Add variable to symbol table with its actual type
        symbolTable.addSymbol(name, type, "variable");
        
        if (current().getType() == Token.TokenType.ASSIGN) {
            consume();
            node.addChild(parseExpression());
        }
        
        return node;
    }
    
    private ParseTree.Node parseStatement() {
        Token.TokenType type = current().getType();
        
        if (type == Token.TokenType.IF) {
            return parseIfStatement();
        } else if (type == Token.TokenType.FOR) {
            return parseForStatement();
        } else if (type == Token.TokenType.WHILE) {
            return parseWhileStatement();
        } else if (type == Token.TokenType.DO) {
            return parseDoWhileStatement();
        } else if (type == Token.TokenType.RETURN) {
            return parseReturnStatement();
        } else if (type == Token.TokenType.LBRACE) {
            return parseCompoundStatement();
        } else {
            return parseExpressionStatement();
        }
    }
    
    private ParseTree.Node parseIfStatement() {
        ParseTree.Node node = new ParseTree.Node("IfStatement");
        consume(); // consume 'if'
        consume(); // consume '('
        node.addChild(parseExpression());
        consume(); // consume ')'
        node.addChild(parseStatement());
        
        if (current().getType() == Token.TokenType.ELSE) {
            consume();
            ParseTree.Node elseNode = new ParseTree.Node("Else");
            elseNode.addChild(parseStatement());
            node.addChild(elseNode);
        }
        
        return node;
    }
    
    private ParseTree.Node parseForStatement() {
        ParseTree.Node node = new ParseTree.Node("ForStatement");
        consume(); // consume 'for'
        consume(); // consume '('
        
        if (current().getType() != Token.TokenType.SEMICOLON) {
            node.addChild(parseExpression());
        }
        consume(); // consume ';'
        
        if (current().getType() != Token.TokenType.SEMICOLON) {
            node.addChild(parseExpression());
        }
        consume(); // consume ';'
        
        if (current().getType() != Token.TokenType.RPAREN) {
            node.addChild(parseExpression());
        }
        consume(); // consume ')'
        
        node.addChild(parseStatement());
        return node;
    }
    
    private ParseTree.Node parseWhileStatement() {
        ParseTree.Node node = new ParseTree.Node("WhileStatement");
        consume(); // consume 'while'
        consume(); // consume '('
        node.addChild(parseExpression());
        consume(); // consume ')'
        node.addChild(parseStatement());
        return node;
    }
    
    private ParseTree.Node parseDoWhileStatement() {
        ParseTree.Node node = new ParseTree.Node("DoWhileStatement");
        consume(); // consume 'do'
        node.addChild(parseStatement());
        consume(); // consume 'while'
        consume(); // consume '('
        node.addChild(parseExpression());
        consume(); // consume ')'
        if (current().getType() == Token.TokenType.SEMICOLON) {
            consume();
        }
        return node;
    }
    
    private ParseTree.Node parseReturnStatement() {
        ParseTree.Node node = new ParseTree.Node("ReturnStatement");
        consume(); // consume 'return'
        
        if (current().getType() != Token.TokenType.SEMICOLON) {
            node.addChild(parseExpression());
        }
        
        if (current().getType() == Token.TokenType.SEMICOLON) {
            consume();
        }
        
        return node;
    }
    
    private ParseTree.Node parseExpressionStatement() {
        ParseTree.Node node = new ParseTree.Node("ExpressionStatement");
        
        if (current().getType() != Token.TokenType.SEMICOLON) {
            node.addChild(parseExpression());
        }
        
        if (current().getType() == Token.TokenType.SEMICOLON) {
            consume();
        }
        
        return node;
    }
    
    private ParseTree.Node parseExpression() {
        return parseAssignmentExpression();
    }
    
    private ParseTree.Node parseAssignmentExpression() {
        ParseTree.Node node = parseLogicalOrExpression();
        
        if (current().getType() == Token.TokenType.ASSIGN) {
            ParseTree.Node assignNode = new ParseTree.Node("Assignment");
            assignNode.addChild(node);
            consume();
            assignNode.addChild(parseAssignmentExpression());
            return assignNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseLogicalOrExpression() {
        ParseTree.Node node = parseLogicalAndExpression();
        
        while (current().getType() == Token.TokenType.OR) {
            ParseTree.Node opNode = new ParseTree.Node("||");
            opNode.addChild(node);
            consume();
            opNode.addChild(parseLogicalAndExpression());
            node = opNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseLogicalAndExpression() {
        ParseTree.Node node = parseEqualityExpression();
        
        while (current().getType() == Token.TokenType.AND) {
            ParseTree.Node opNode = new ParseTree.Node("&&");
            opNode.addChild(node);
            consume();
            opNode.addChild(parseEqualityExpression());
            node = opNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseEqualityExpression() {
        ParseTree.Node node = parseRelationalExpression();
        
        while (current().getType() == Token.TokenType.EQ || 
               current().getType() == Token.TokenType.NE) {
            ParseTree.Node opNode = new ParseTree.Node(current().getValue());
            opNode.addChild(node);
            consume();
            opNode.addChild(parseRelationalExpression());
            node = opNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseRelationalExpression() {
        ParseTree.Node node = parseAdditiveExpression();
        
        while (current().getType() == Token.TokenType.LT || 
               current().getType() == Token.TokenType.GT ||
               current().getType() == Token.TokenType.LE || 
               current().getType() == Token.TokenType.GE) {
            ParseTree.Node opNode = new ParseTree.Node(current().getValue());
            opNode.addChild(node);
            consume();
            opNode.addChild(parseAdditiveExpression());
            node = opNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseAdditiveExpression() {
        ParseTree.Node node = parseMultiplicativeExpression();
        
        while (current().getType() == Token.TokenType.PLUS || 
               current().getType() == Token.TokenType.MINUS) {
            ParseTree.Node opNode = new ParseTree.Node(current().getValue());
            opNode.addChild(node);
            consume();
            opNode.addChild(parseMultiplicativeExpression());
            node = opNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseMultiplicativeExpression() {
        ParseTree.Node node = parseUnaryExpression();
        
        while (current().getType() == Token.TokenType.MULTIPLY || 
               current().getType() == Token.TokenType.DIVIDE ||
               current().getType() == Token.TokenType.MODULO) {
            ParseTree.Node opNode = new ParseTree.Node(current().getValue());
            opNode.addChild(node);
            consume();
            opNode.addChild(parseUnaryExpression());
            node = opNode;
        }
        
        return node;
    }
    
    private ParseTree.Node parseUnaryExpression() {
        if (current().getType() == Token.TokenType.PLUS || 
            current().getType() == Token.TokenType.MINUS ||
            current().getType() == Token.TokenType.NOT) {
            ParseTree.Node node = new ParseTree.Node(current().getValue());
            consume();
            node.addChild(parseUnaryExpression());
            return node;
        }
        
        return parsePostfixExpression();
    }
    
    private ParseTree.Node parsePostfixExpression() {
        ParseTree.Node node = parsePrimaryExpression();
        
        while (true) {
            if (current().getType() == Token.TokenType.LPAREN) {
                node = parseFunctionCall(node);
            } else if (current().getType() == Token.TokenType.LBRACKET) {
                node = parseArrayAccess(node);
            } else {
                break;
            }
        }
        
        return node;
    }
    
    private ParseTree.Node parseFunctionCall(ParseTree.Node funcNode) {
        ParseTree.Node node = new ParseTree.Node("FunctionCall");
        node.addChild(funcNode);
        consume(); // consume '('
        
        ParseTree.Node argsNode = new ParseTree.Node("Arguments");
        if (current().getType() != Token.TokenType.RPAREN) {
            argsNode.addChild(parseExpression());
            while (current().getType() == Token.TokenType.COMMA) {
                consume();
                argsNode.addChild(parseExpression());
            }
        }
        
        node.addChild(argsNode);
        consume(); // consume ')'
        return node;
    }
    
    private ParseTree.Node parseArrayAccess(ParseTree.Node arrayNode) {
        ParseTree.Node node = new ParseTree.Node("ArrayAccess");
        node.addChild(arrayNode);
        consume(); // consume '['
        node.addChild(parseExpression());
        consume(); // consume ']'
        return node;
    }
    
    private ParseTree.Node parsePrimaryExpression() {
        Token.TokenType type = current().getType();
        
        if (type == Token.TokenType.IDENTIFIER) {
            ParseTree.Node node = new ParseTree.Node("Identifier");
            node.addChild(new ParseTree.Node(current().getValue()));
            consume();
            return node;
        } else if (type == Token.TokenType.INTEGER_LITERAL || 
                   type == Token.TokenType.FLOAT_LITERAL) {
            ParseTree.Node node = new ParseTree.Node("Number");
            node.addChild(new ParseTree.Node(current().getValue()));
            consume();
            return node;
        } else if (type == Token.TokenType.CHAR_LITERAL || 
                   type == Token.TokenType.STRING_LITERAL) {
            ParseTree.Node node = new ParseTree.Node("Literal");
            node.addChild(new ParseTree.Node(current().getValue()));
            consume();
            return node;
        } else if (type == Token.TokenType.LPAREN) {
            consume();
            ParseTree.Node node = parseExpression();
            consume(); // consume ')'
            return node;
        }
        
        errors.add("Unexpected token in expression: " + current() + " at line " + current().getLine());
        consume();
        return new ParseTree.Node("Error");
    }
    
    // Helper methods
    private boolean isDeclarationOrFunction() {
        Token.TokenType type = current().getType();
        return type == Token.TokenType.INT || 
               type == Token.TokenType.FLOAT || 
               type == Token.TokenType.CHAR || 
               type == Token.TokenType.DOUBLE || 
               type == Token.TokenType.VOID;
    }
    
    private boolean isFunctionDefinition() {
        int savedPos = pos;
        
        // Skip type
        consume();
        
        // Check if it's an identifier
        if (current().getType() != Token.TokenType.IDENTIFIER) {
            pos = savedPos;
            return false;
        }
        consume();
        
        // Check if followed by '('
        boolean isFunc = (current().getType() == Token.TokenType.LPAREN);
        pos = savedPos;
        return isFunc;
    }
    
    private boolean isDeclaration() {
        Token.TokenType type = current().getType();
        return type == Token.TokenType.INT || 
               type == Token.TokenType.FLOAT || 
               type == Token.TokenType.CHAR || 
               type == Token.TokenType.DOUBLE;
    }
    
    private Token current() {
        return tokens.get(pos);
    }
    
    private void consume() {
        if (pos < tokens.size() - 1) {
            pos++;
        }
    }
    
    public SymbolTable getSymbolTable() {
        return symbolTable;
    }
    
    public List<String> getErrors() {
        return errors;
    }
}
