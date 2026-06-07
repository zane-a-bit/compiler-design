import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.io.*;
import java.nio.file.*;

public class CompilerGUI extends JFrame {
    private JTextArea codeTextArea;
    private JTextArea lineNumbersTextArea;
    private JTextArea tokensTextArea;
    private JTextArea symbolTableTextArea;
    private JTextArea parseTreeTextArea;
    private JTextArea errorsTextArea;
    private JTabbedPane outputTabbedPane;
    private JLabel statusLabel;
    
    private Lexer lexer;
    private Parser parser;
    private String currentFilePath;
    
    // Theme Colors
    private static final Color BG_DARK = new Color(30, 30, 30);
    private static final Color BG_EDITOR = new Color(30, 30, 30);
    private static final Color BG_PANEL = new Color(37, 37, 38);
    private static final Color BG_TAB_BAR = new Color(45, 45, 48);
    private static final Color BG_BUTTON = new Color(14, 99, 156);
    private static final Color BG_BUTTON_HOVER = new Color(17, 119, 187);
    private static final Color FG_TEXT = new Color(220, 220, 220);
    private static final Color FG_MUTED = new Color(150, 150, 150);
    private static final Color BORDER_COLOR = new Color(60, 60, 60);
    private static final Color ACCENT_GREEN = new Color(78, 201, 176);
    private static final Color ACCENT_RED = new Color(244, 75, 75);
    
    private static final Font MONO_FONT = new Font("Consolas", Font.PLAIN, 14);
    private static final Font SANS_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    
    public CompilerGUI() {
        setTitle("C Compiler IDE - Lexical & Syntax Analyzer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to default
        }
        
        initComponents();
        styleComponents();
        layoutComponents();
        
        statusLabel.setText(" Ready");
    }
    
    private void initComponents() {
        // Source Code Input Panel
        codeTextArea = new JTextArea();
        codeTextArea.setTabSize(4);
        
        lineNumbersTextArea = new JTextArea("  1 ");
        lineNumbersTextArea.setEditable(false);
        lineNumbersTextArea.setFocusable(false);
        
        codeTextArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateLineNumbers();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                updateLineNumbers();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                updateLineNumbers();
            }
        });
        
        // Output fields
        tokensTextArea = new JTextArea();
        tokensTextArea.setEditable(false);
        
        symbolTableTextArea = new JTextArea();
        symbolTableTextArea.setEditable(false);
        
        parseTreeTextArea = new JTextArea();
        parseTreeTextArea.setEditable(false);
        
        errorsTextArea = new JTextArea();
        errorsTextArea.setEditable(false);
        
        statusLabel = new JLabel(" ");
    }
    
    private void styleComponents() {
        styleEditorArea(codeTextArea);
        
        lineNumbersTextArea.setFont(MONO_FONT);
        lineNumbersTextArea.setBackground(BG_PANEL);
        lineNumbersTextArea.setForeground(FG_MUTED);
        lineNumbersTextArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 0, 12, 0)
        ));
        
        styleOutputArea(tokensTextArea);
        styleOutputArea(symbolTableTextArea);
        styleOutputArea(parseTreeTextArea);
        styleOutputArea(errorsTextArea);
        
        errorsTextArea.setForeground(ACCENT_RED);
        
        statusLabel.setFont(SANS_FONT);
        statusLabel.setForeground(FG_MUTED);
        statusLabel.setBackground(BG_PANEL);
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }
    
    private void styleEditorArea(JTextArea textArea) {
        textArea.setFont(MONO_FONT);
        textArea.setBackground(BG_EDITOR);
        textArea.setForeground(FG_TEXT);
        textArea.setCaretColor(Color.WHITE);
        textArea.setMargin(new Insets(12, 12, 12, 12));
        textArea.setSelectionColor(new Color(38, 79, 120));
    }
    
    private void styleOutputArea(JTextArea textArea) {
        textArea.setFont(MONO_FONT);
        textArea.setBackground(BG_DARK);
        textArea.setForeground(FG_TEXT);
        textArea.setMargin(new Insets(12, 12, 12, 12));
        textArea.setSelectionColor(new Color(38, 79, 120));
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(BG_BUTTON.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(BG_BUTTON_HOVER);
                } else {
                    g2.setColor(BG_BUTTON);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                
                super.paintChildren(g);
            }
        };
        button.setFont(SANS_FONT);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(110, 32));
        return button;
    }
    
    private void layoutComponents() {
        // Main Container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);
        
        // Code panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(BG_PANEL);
        
        JLabel inputTitle = new JLabel(" C SOURCE CODE");
        inputTitle.setFont(SANS_FONT.deriveFont(Font.BOLD, 12f));
        inputTitle.setForeground(FG_MUTED);
        inputTitle.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        inputPanel.add(inputTitle, BorderLayout.NORTH);
        
        JScrollPane codeScrollPane = new JScrollPane(codeTextArea);
        codeScrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER_COLOR));
        codeScrollPane.setRowHeaderView(lineNumbersTextArea);
        inputPanel.add(codeScrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(BG_PANEL);
        
        JButton loadButton = createStyledButton("Load File");
        JButton compileButton = createStyledButton("Compile");
        JButton clearButton = createStyledButton("Clear");
        
        loadButton.addActionListener(e -> loadFile());
        compileButton.addActionListener(e -> compile());
        clearButton.addActionListener(e -> clearAll());
        
        buttonPanel.add(loadButton);
        buttonPanel.add(compileButton);
        buttonPanel.add(clearButton);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Output Tabbed Pane
        outputTabbedPane = new JTabbedPane(JTabbedPane.TOP) {
            @Override
            public Color getBackgroundAt(int index) {
                return (getSelectedIndex() == index) ? BG_DARK : BG_TAB_BAR;
            }
            @Override
            public Color getForegroundAt(int index) {
                return FG_TEXT;
            }
        };
        outputTabbedPane.setFont(SANS_FONT);
        outputTabbedPane.setBackground(BG_TAB_BAR);
        outputTabbedPane.setForeground(FG_TEXT);
        
        // Wrap and add output areas
        addTabWithStyling("Tokens", tokensTextArea);
        addTabWithStyling("Symbol Table", symbolTableTextArea);
        addTabWithStyling("Parse Tree", parseTreeTextArea);
        addTabWithStyling("Errors", errorsTextArea);
        
        // Split pane
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setBackground(BG_DARK);
        mainSplitPane.setLeftComponent(inputPanel);
        mainSplitPane.setRightComponent(outputTabbedPane);
        mainSplitPane.setDividerLocation(650);
        mainSplitPane.setDividerSize(4);
        mainSplitPane.setBorder(null);
        
        mainPanel.add(mainSplitPane, BorderLayout.CENTER);
        
        // Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(BG_PANEL);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        statusBar.add(statusLabel, BorderLayout.WEST);
        mainPanel.add(statusBar, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    private void addTabWithStyling(String title, JTextArea textArea) {
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(null);
        outputTabbedPane.addTab(title, scrollPane);
    }
    
    private void loadFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("C Files (*.c)", "c"));
        fileChooser.setAcceptAllFileFilterUsed(false);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                currentFilePath = fileChooser.getSelectedFile().getAbsolutePath();
                String content = new String(Files.readAllBytes(Paths.get(currentFilePath)));
                codeTextArea.setText(content);
                setTitle("C Compiler IDE - " + fileChooser.getSelectedFile().getName());
                statusLabel.setText(" Loaded file: " + currentFilePath);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error loading file: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
                statusLabel.setText(" Failed to load file");
            }
        }
    }
    
    private void compile() {
        String code = codeTextArea.getText();
        if (code.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter or load some C code first.",
                "No Code", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        statusLabel.setText(" Compiling...");
        
        try {
            // Lexical Analysis
            lexer = new Lexer(code);
            java.util.List<Token> tokens = lexer.tokenize();
            
            // Display tokens
            displayTokens(tokens);
            
            // Display lexer errors
            java.util.List<String> lexerErrors = lexer.getErrors();
            
            // Syntax Analysis
            parser = new Parser(tokens);
            ParseTree parseTree = parser.parse();
            
            // Display parse tree
            displayParseTree(parseTree);
            
            // Display symbol table
            displaySymbolTable(parser.getSymbolTable());
            
            // Display errors
            java.util.List<String> parserErrors = parser.getErrors();
            displayErrors(lexerErrors, parserErrors);
            
            int totalErrors = lexerErrors.size() + parserErrors.size();
            if (totalErrors == 0) {
                statusLabel.setText(" Compilation successful! No errors found.");
                outputTabbedPane.setSelectedIndex(0); // Switch to tokens tab
                JOptionPane.showMessageDialog(this, 
                    "Compilation successful! No errors found.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                statusLabel.setText(" Compilation failed with " + totalErrors + " error(s).");
                outputTabbedPane.setSelectedIndex(3); // Switch to errors tab
                JOptionPane.showMessageDialog(this, 
                    "Compilation completed with " + totalErrors + " error(s).",
                    "Compilation Failed", JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (Exception e) {
            statusLabel.setText(" Compilation crashed.");
            JOptionPane.showMessageDialog(this, 
                "Compilation error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void displayTokens(java.util.List<Token> tokens) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tokens Generated:\n");
        sb.append("=".repeat(80) + "\n\n");
        
        int count = 0;
        for (Token token : tokens) {
            if (token.getType() == Token.TokenType.EOF) break;
            sb.append(String.format(" %3d: %s\n", ++count, token.toString()));
        }
        
        sb.append("\n" + "=".repeat(80) + "\n");
        sb.append("Total tokens: " + count);
        
        tokensTextArea.setText(sb.toString());
        tokensTextArea.setCaretPosition(0);
    }
    
    private void displaySymbolTable(SymbolTable symbolTable) {
        StringBuilder sb = new StringBuilder();
        sb.append("Symbol Table:\n");
        sb.append("=".repeat(80) + "\n\n");
        sb.append(symbolTable.toTableString());
        
        symbolTableTextArea.setText(sb.toString());
        symbolTableTextArea.setCaretPosition(0);
    }
    
    private void displayParseTree(ParseTree parseTree) {
        StringBuilder sb = new StringBuilder();
        sb.append("Parse Tree:\n");
        sb.append("=".repeat(80) + "\n\n");
        sb.append(parseTree.toIndentedString());
        
        parseTreeTextArea.setText(sb.toString());
        parseTreeTextArea.setCaretPosition(0);
    }
    
    private void displayErrors(java.util.List<String> lexerErrors, java.util.List<String> parserErrors) {
        StringBuilder sb = new StringBuilder();
        
        if (!lexerErrors.isEmpty()) {
            sb.append("Lexical Errors:\n");
            sb.append("-".repeat(40) + "\n");
            for (String error : lexerErrors) {
                sb.append(" [Lexer Error] " + error + "\n");
            }
            sb.append("\n");
        }
        
        if (!parserErrors.isEmpty()) {
            sb.append("Syntax Errors:\n");
            sb.append("-".repeat(40) + "\n");
            for (String error : parserErrors) {
                sb.append(" [Parser Error] " + error + "\n");
            }
        }
        
        if (lexerErrors.isEmpty() && parserErrors.isEmpty()) {
            sb.append("No errors found!");
        }
        
        errorsTextArea.setText(sb.toString());
        errorsTextArea.setCaretPosition(0);
    }
    
    private void updateLineNumbers() {
        int lineCount = codeTextArea.getLineCount();
        if (lineCount < 1) lineCount = 1;
        int digits = Math.max(3, String.valueOf(lineCount).length());
        String format = " %" + digits + "d \n";
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= lineCount; i++) {
            sb.append(String.format(format, i));
        }
        lineNumbersTextArea.setText(sb.toString());
    }

    private void clearAll() {
        codeTextArea.setText("");
        tokensTextArea.setText("");
        symbolTableTextArea.setText("");
        parseTreeTextArea.setText("");
        errorsTextArea.setText("");
        currentFilePath = null;
        setTitle("C Compiler IDE - Lexical & Syntax Analyzer");
        statusLabel.setText(" Cleared");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CompilerGUI compiler = new CompilerGUI();
            compiler.setVisible(true);
        });
    }
}
