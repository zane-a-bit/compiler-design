import java.util.*;

public class SymbolTable {
    public static class Symbol {
        private String name;
        private String type;
        private String category; // variable, function, parameter
        private int scope;
        private String value;
        
        public Symbol(String name, String type, String category, int scope) {
            this.name = name;
            this.type = type;
            this.category = category;
            this.scope = scope;
            this.value = "";
        }
        
        public String getName() { return name; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public int getScope() { return scope; }
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        
        @Override
        public String toString() {
            return String.format("%-20s %-15s %-12s %-8s %s", 
                name, type, category, scope, value);
        }
    }
    
    private List<Symbol> symbols;
    private List<Map<String, Symbol>> scopeStack;
    
    public SymbolTable() {
        this.symbols = new ArrayList<>();
        this.scopeStack = new ArrayList<>();
        // Global scope is at index 0
        this.scopeStack.add(new HashMap<>());
    }
    
    public void addSymbol(String name, String type, String category) {
        int currentScope = getCurrentScope();
        Map<String, Symbol> currentMap = scopeStack.get(currentScope);
        if (currentMap.containsKey(name)) {
            System.out.println("Warning: Symbol '" + name + "' already exists in scope " + currentScope);
            return;
        }
        
        Symbol symbol = new Symbol(name, type, category, currentScope);
        symbols.add(symbol);
        currentMap.put(name, symbol);
    }
    
    public Symbol lookup(String name) {
        // Search from current scope to global scope
        for (int i = scopeStack.size() - 1; i >= 0; i--) {
            Map<String, Symbol> map = scopeStack.get(i);
            if (map.containsKey(name)) {
                return map.get(name);
            }
        }
        return null;
    }
    
    public void enterScope() {
        scopeStack.add(new HashMap<>());
    }
    
    public void exitScope() {
        if (scopeStack.size() > 1) {
            scopeStack.remove(scopeStack.size() - 1);
        }
    }
    
    public int getCurrentScope() {
        return scopeStack.size() - 1;
    }
    
    public List<Symbol> getAllSymbols() {
        return new ArrayList<>(symbols);
    }
    
    public String toTableString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-20s %-15s %-12s %-8s %s\n", 
            "Name", "Type", "Category", "Scope", "Value"));
        sb.append("-".repeat(80) + "\n");
        
        for (Symbol symbol : symbols) {
            sb.append(symbol.toString() + "\n");
        }
        
        return sb.toString();
    }
}
