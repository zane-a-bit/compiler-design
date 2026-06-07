import java.util.*;

public class ParseTree {
    public static class Node {
        private String label;
        private List<Node> children;
        private Node parent;
        
        public Node(String label) {
            this.label = label;
            this.children = new ArrayList<>();
            this.parent = null;
        }
        
        public void addChild(Node child) {
            this.children.add(child);
            child.parent = this;
        }
        
        public String getLabel() { return label; }
        public List<Node> getChildren() { return children; }
        public Node getParent() { return parent; }
        
        public String toString(int indent) {
            StringBuilder sb = new StringBuilder();
            String prefix = "  ".repeat(indent);
            sb.append(prefix + label + "\n");
            
            for (Node child : children) {
                sb.append(child.toString(indent + 1));
            }
            
            return sb.toString();
        }
        
        @Override
        public String toString() {
            return toString(0);
        }
    }
    
    private Node root;
    
    public ParseTree() {
        this.root = null;
    }
    
    public void setRoot(Node root) {
        this.root = root;
    }
    
    public Node getRoot() {
        return root;
    }
    
    @Override
    public String toString() {
        return root != null ? root.toString() : "Empty tree";
    }
    
    public String toIndentedString() {
        if (root == null) return "Empty tree";
        
        StringBuilder sb = new StringBuilder();
        sb.append("Parse Tree:\n");
        sb.append(root.toString());
        return sb.toString();
    }
}
