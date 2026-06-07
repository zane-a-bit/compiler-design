# C Compiler - Lexical and Syntax Analyzer

## Project Overview

This project implements a lexer and parser for the C programming language using Java. It includes a graphical user interface for easy interaction.

## Team Members

1. Dagem Feleke
2. Omer Seid
3. Dawit Fitsum
4. Abdurahman Mohammed
5. Mahi Imran

## Features

### Lexical Analyzer (Lexer)

- Tokenizes C source code into meaningful tokens
- Supports all C keywords
- Handles:
  - Identifiers
  - Integer and floating-point literals
  - Character and string literals
  - Operators (arithmetic, relational, logical, bitwise)
  - Delimiters and special symbols
  - Single-line and multi-line comments
- Error detection for invalid characters

### Syntax Analyzer (Parser)

- Implements recursive descent parsing
- Supports C grammar constructs:
  - Function definitions
  - Variable declarations
  - Assignment statements
  - Control structures (if-else, for, while, do-while)
  - Return statements
  - Expressions (arithmetic, logical, relational)
  - Function calls
  - Array access
- Builds parse tree
- Creates symbol table
- Reports syntax errors with line numbers

### Symbol Table

- Tracks variables, functions, and parameters
- Manages scope levels dynamically via a Scope Stack
- Stores type information
- Detects duplicate declarations

### Parse Tree

- Visual representation of program structure
- Hierarchical node structure
- Shows grammatical relationships

### Graphical User Interface

- Modern Dark-themed Developer Interface
- Load C source files
- View tokens, symbol table, parse tree
- Error reporting
- Monospaced, clear layout

## Language Specifications

### Supported C Constructs

#### Keywords

int, float, char, double, void, if, else, for, while, do, switch, case,
default, break, continue, return, goto, struct

#### Data Types

- int: Integer type
- float: Floating-point type
- char: Character type
- double: Double-precision floating-point
- void: No type

#### Operators

- Arithmetic: +, -, \*, /, %
- Relational: <, >, <=, >=, ==, !=
- Logical: &&, ||, !
- Bitwise: &, |, ^
- Assignment: =
- Special: ->, ., [], ()

#### Statements

- Declaration statements
- Assignment statements
- If-else statements
- For loops
- While loops
- Do-while loops
- Return statements
- Expression statements
- Compound statements (blocks)

#### Expressions

- Arithmetic expressions
- Boolean/logical expressions
- Function calls
- Array access

## Grammar Rules (BNF)

```
TranslationUnit → ExternalDeclaration | TranslationUnit ExternalDeclaration

ExternalDeclaration → FunctionDefinition | Declaration

FunctionDefinition → Type Identifier '(' ParameterList ')' CompoundStatement

ParameterList → ParameterDeclaration | ParameterList ',' ParameterDeclaration | ε

ParameterDeclaration → Type Identifier

Declaration → Type InitDeclaratorList ';'

InitDeclaratorList → InitDeclarator | InitDeclaratorList ',' InitDeclarator

InitDeclarator → Identifier | Identifier '=' Expression

CompoundStatement → '{' DeclarationList StatementList '}'

Statement → CompoundStatement
          | IfStatement
          | ForStatement
          | WhileStatement
          | DoWhileStatement
          | ReturnStatement
          | ExpressionStatement

IfStatement → 'if' '(' Expression ')' Statement ('else' Statement)?

ForStatement → 'for' '(' Expression? ';' Expression? ';' Expression? ')' Statement

WhileStatement → 'while' '(' Expression ')' Statement

DoWhileStatement → 'do' Statement 'while' '(' Expression ')' ';'

ReturnStatement → 'return' Expression? ';'

ExpressionStatement → Expression? ';'

Expression → AssignmentExpression

AssignmentExpression → LogicalOrExpression | LogicalOrExpression '=' AssignmentExpression

LogicalOrExpression → LogicalAndExpression ('||' LogicalAndExpression)*

LogicalAndExpression → EqualityExpression ('&&' EqualityExpression)*

EqualityExpression → RelationalExpression (('==' | '!=') RelationalExpression)*

RelationalExpression → AdditiveExpression (('<' | '>' | '<=' | '>=') AdditiveExpression)*

AdditiveExpression → MultiplicativeExpression (('+' | '-') MultiplicativeExpression)*

MultiplicativeExpression → UnaryExpression (('*' | '/' | '%') UnaryExpression)*

UnaryExpression → ('+' | '-' | '!') UnaryExpression | PostfixExpression

PostfixExpression → PrimaryExpression (('(' ArgumentList? ')' | '[' Expression ']'))*

PrimaryExpression → Identifier | Number | Literal | '(' Expression ')'

ArgumentList → Expression (',' Expression)*
```

## Installation and Usage

### Prerequisites

- Java Development Kit (JDK) 8 or higher
- Java compiler (javac)

### Compilation

```bash
# Compile all Java files
javac *.java
```

### Running the Application

```bash
# Run the GUI application
java CompilerGUI
```

### Using the Application

1. Launch the application
2. Load a C source file using the "Load File" button
3. Click "Compile" to analyze the code
4. View results in different tabs:
   - **Tokens**: List of all tokens generated
   - **Symbol Table**: Variables, functions, and parameters with their types and scopes
   - **Parse Tree**: Hierarchical structure
   - **Errors**: Any lexical or syntax errors with line/column details

## Project Structure

```
CompilerProject/
├── Token.java              # Token class and types
├── Lexer.java              # Lexical analyzer
├── SymbolTable.java        # Symbol table implementation
├── ParseTree.java          # Parse tree implementation
├── Parser.java             # Syntax analyzer
├── CompilerGUI.java        # Main GUI application
├── TestCProgram.c          # Sample test program
└── README.md               # This file
```

## Error Handling

### Lexical Errors

- Invalid characters
- Unterminated strings
- Invalid number format

### Syntax Errors

- Missing semicolons
- Mismatched parentheses/braces
- Invalid expressions
- Incorrect statement structure

## Implementation Details

### Lexer Implementation

- Character-by-character scanning
- Lookahead for multi-character operators
- Keyword recognition via hash map
- Line and column tracking for error reporting

### Parser Implementation

- Recursive descent parsing
- Top-down approach
- Left-factored grammar to avoid left recursion
- Predictive parsing based on token types

### Symbol Table Implementation

- Scopes tracked dynamically via a Stack of Maps
- Symbol categorization (variable, function, parameter)
- Supports nested block scoping

### Parse Tree Implementation

- Tree data structure with parent-child relationships
- Node labels represent grammar rules
- Indented string representation for visualization

```

```
