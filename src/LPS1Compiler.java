import java.io.BufferedReader;
import java.io.StringReader;
import java.io.IOException;

/**
 * CEUB - Centro Universitário de Brasília
 * Disciplina: Compiladores - Prof. Leonardo Pol
 * Trabalho de Conclusão da Disciplina (TCD) - Projeto B
 * * PARTE (a): Analisador Sintático + Geração de Código em C (Instruções Mistas)
 */
public class LPS1Compiler {

    // ==========================================
    // 1. ENUMERADOR DE TOKENS (Analisador Léxico)
    // ==========================================
    enum TokenType {
        ASSIGN, GET, ADD, SUB, MULT, DIV, MOD, PRINT, IF, WHILE,
        LBRACE, RBRACE,         // '{' e '}'
        OP_EQ, OP_LT, OP_NEQ,   // '=', '<', '#'
        VARIABLE, NUMBER, EOF
    }

    // Classe representativa de um Token
    static class Token {
        TokenType type;
        String lexeme;
        int line;

        Token(TokenType type, String lexeme, int line) {
            this.type = type;
            this.lexeme = lexeme;
            this.line = line;
        }

        @Override
        public String toString() {
            return "Token{" + "type=" + type + ", lexeme='" + lexeme + '\'' + ", line=" + line + '}';
        }
    }

    // ==========================================
    // 2. ANALISADOR LÉXICO (Scanner)
    // ==========================================
    static class Lexer {
        private final BufferedReader reader;
        private int currentChar;
        private int currentLine;

        public Lexer(String input) {
            this.reader = new BufferedReader(new StringReader(input));
            this.currentLine = 1;
            readNextChar();
        }

        private void readNextChar() {
            try {
                currentChar = reader.read();
            } catch (IOException e) {
                currentChar = -1;
            }
        }

        public Token nextToken() {
            while (currentChar != -1) {
                char ch = (char) currentChar;

                // Ignora espaços em branco e pula linhas
                if (ch == ' ' || ch == '\t' || ch == '\r') {
                    readNextChar();
                    continue;
                }
                if (ch == '\n') {
                    currentLine++;
                    readNextChar();
                    continue;
                }

                // Palavras-chave de uma única letra maiúscula
                if (Character.isUpperCase(ch)) {
                    readNextChar();
                    switch (ch) {
                        case 'G': return new Token(TokenType.GET, "G", currentLine);
                        case 'P': return new Token(TokenType.PRINT, "P", currentLine);
                        case 'I': return new Token(TokenType.IF, "I", currentLine);
                        case 'W': return new Token(TokenType.WHILE, "W", currentLine);
                        default:
                            throw new RuntimeException("Erro Léxico na linha " + currentLine + ": Comando inexistente '" + ch + "'");
                    }
                }

                // Variáveis (letras minúsculas de 'a' a 'z')
                if (Character.isLowerCase(ch)) {
                    readNextChar();
                    return new Token(TokenType.VARIABLE, String.valueOf(ch), currentLine);
                }

                // Números de um único dígito (0-9)
                if (Character.isDigit(ch)) {
                    readNextChar();
                    return new Token(TokenType.NUMBER, String.valueOf(ch), currentLine);
                }

                // Operadores e delimitadores pontuais
                readNextChar();
                switch (ch) {
                    case '=': return new Token(TokenType.ASSIGN, "=", currentLine); // Pode ser Atribuição ou Operador Relacional
                    case '+': return new Token(TokenType.ADD, "+", currentLine);
                    case '-': return new Token(TokenType.SUB, "-", currentLine);
                    case '*': return new Token(TokenType.MULT, "*", currentLine);
                    case '/': return new Token(TokenType.DIV, "/", currentLine);
                    case '%': return new Token(TokenType.MOD, "%", currentLine);
                    case '{': return new Token(TokenType.LBRACE, "{", currentLine);
                    case '}': return new Token(TokenType.RBRACE, "}", currentLine);
                    case '<': return new Token(TokenType.OP_LT, "<", currentLine);
                    case '#': return new Token(TokenType.OP_NEQ, "#", currentLine);
                    default:
                        throw new RuntimeException("Erro Léxico na linha " + currentLine + ": Caractere inválido '" + ch + "'");
                }
            }
            return new Token(TokenType.EOF, "EOF", currentLine);
        }
    }

    // =======================================================
    // 3. ANALISADOR SINTÁTICO E GERADOR DE CÓDIGO (Parser)
    // =======================================================
    static class Parser {
        private final Lexer lexer;
        private Token currentToken;
        private final StringBuilder codeBuffer;
        private int indentLevel;

        public Parser(Lexer lexer) {
            this.lexer = lexer;
            this.codeBuffer = new StringBuilder();
            this.indentLevel = 1; // Recuo inicial dentro do main()
            advance();
        }

        private void advance() {
            this.currentToken = lexer.nextToken();
        }

        private void consume(TokenType type, String errorMessage) {
            if (currentToken.type == type) {
                advance();
            } else {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": " + errorMessage);
            }
        }

        private String getIndent() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < indentLevel; i++) {
                sb.append("    ");
            }
            return sb.toString();
        }

        // Program ::= Command { Command }
        public String parseProgram() {
            // Emite o cabeçalho padrão da linguagem C exigido pelo edital
            codeBuffer.append("#include <stdio.h>\n\n");
            codeBuffer.append("int main() {\n");
            // Aloca e inicializa todas as variáveis de 'a' até 'z' automaticamente
            codeBuffer.append("    int a=0, b=0, c=0, d=0, e=0, f=0, g=0, h=0, i=0, j=0, k=0, l=0, m=0, n=0, o=0, p=0, q=0, r=0, s=0, t=0, u=0, v=0, w=0, x=0, y=0, z=0;\n");
            codeBuffer.append("    char str[512]; // auxiliar na leitura com G\n\n");

            // Processa um ou mais comandos obrigatórios
            parseCommand();
            while (currentToken.type != TokenType.EOF && currentToken.type != TokenType.RBRACE) {
                parseCommand();
            }

            // Garante que o arquivo acabou sem tokens soltos perdidos
            if (currentToken.type != TokenType.EOF) {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Fechamento de bloco '}' inesperado ou órfão.");
            }

            codeBuffer.append("    return 0;\n");
            codeBuffer.append("}\n");
            return codeBuffer.toString();
        }

        // Command ::= AssignCommand | GetCommand | AddCommand | SubCommand | MultCommand | ...
        private void parseCommand() {
            switch (currentToken.type) {
                case ASSIGN:
                    parseAssignCommand();
                    break;
                case GET:
                    parseGetCommand();
                    break;
                case ADD:
                case SUB:
                case MULT:
                case DIV:
                case MOD:
                    parseArithmeticCommand();
                    break;
                case PRINT:
                    parsePrintCommand();
                    break;
                case IF:
                    parseIfCommand();
                    break;
                case WHILE:
                    parseWhileCommand();
                    break;
                case LBRACE:
                    parseCompositeCommand();
                    break;
                default:
                    throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Comando inexistente.");
            }
        }

        // AssignCommand ::= "=" Variable Value
        private void parseAssignCommand() {
            consume(TokenType.ASSIGN, "'=' esperado.");

            if (currentToken.type != TokenType.VARIABLE) {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Variável esperada para atribuição.");
            }
            String varName = currentToken.lexeme;
            advance();

            String value = parseValue();
            codeBuffer.append(getIndent()).append(varName).append(" = ").append(value).append(";\n");
        }

        // GetCommand ::= "G" Variable
        private void parseGetCommand() {
            consume(TokenType.GET, "'G' esperado.");

            if (currentToken.type != TokenType.VARIABLE) {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Variável esperada para leitura.");
            }
            String varName = currentToken.lexeme;
            advance();

            codeBuffer.append(getIndent()).append("{ gets(str); sscanf(str, \"%d\", &").append(varName).append("); }\n");
        }

        // AddCommand, SubCommand, MultCommand, DivCommand, ModCommand
        private void parseArithmeticCommand() {
            TokenType opType = currentToken.type;
            String opSymbol = "";
            switch (opType) {
                case ADD: opSymbol = "+"; break;
                case SUB: opSymbol = "-"; break;
                case MULT: opSymbol = "*"; break;
                case DIV: opSymbol = "/"; break;
                case MOD: opSymbol = "%"; break;
            }
            advance(); // Consome o operador matemático

            if (currentToken.type != TokenType.VARIABLE) {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Variável destino esperada.");
            }
            String targetVar = currentToken.lexeme;
            advance();

            String val1 = parseValue();
            String val2 = parseValue();

            codeBuffer.append(getIndent())
                    .append(targetVar)
                    .append(" = ")
                    .append(val1)
                    .append(" ")
                    .append(opSymbol)
                    .append(" ")
                    .append(val2)
                    .append(";\n");
        }

        // PrintCommand ::= "P" Value
        private void parsePrintCommand() {
            consume(TokenType.PRINT, "'P' esperado.");
            String val = parseValue();
            codeBuffer.append(getIndent()).append("printf(\"%d\\n\", ").append(val).append(");\n");
        }

        // IfCommand ::= "I" Comparison Command
        private void parseIfCommand() {
            consume(TokenType.IF, "'I' esperado.");
            String condition = parseComparison();

            codeBuffer.append(getIndent()).append("if (").append(condition).append(") {\n");
            indentLevel++;

            parseCommand();

            indentLevel--;
            codeBuffer.append(getIndent()).append("}\n");
        }

        // WhileCommand ::= "W" Comparison Command
        private void parseWhileCommand() {
            consume(TokenType.WHILE, "'W' esperado.");
            String condition = parseComparison();

            codeBuffer.append(getIndent()).append("while (").append(condition).append(") {\n");
            indentLevel++;

            parseCommand();

            indentLevel--;
            codeBuffer.append(getIndent()).append("}\n");
        }

        // CompositeCommand ::= "{" Command { Command } "}"
        private void parseCompositeCommand() {
            consume(TokenType.LBRACE, "'{' esperado.");

            // Tratamento interno das chaves para manter escopos estruturados se necessário, 
            // mas mantendo a identação limpa conforme especificado
            while (currentToken.type != TokenType.RBRACE && currentToken.type != TokenType.EOF) {
                parseCommand();
            }

            consume(TokenType.RBRACE, "'}' esperado.");
        }

        // Comparison ::= Variable Operator Value
        private String parseComparison() {
            if (currentToken.type != TokenType.VARIABLE) {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Variável esperada para comparação.");
            }
            String leftVar = currentToken.lexeme;
            advance();

            String op;
            if (currentToken.type == TokenType.ASSIGN) { // O '=' mapeia para igualdade relacional '=='
                op = "==";
            } else if (currentToken.type == TokenType.OP_LT) {
                op = "<";
            } else if (currentToken.type == TokenType.OP_NEQ) { // O '#' mapeia para diferente de '!='
                op = "!=";
            } else {
                throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Operador relacional (=, <, #) esperado.");
            }
            advance();

            String rightValue = parseValue();
            return leftVar + " " + op + " " + rightValue;
        }

        // Value ::= Variable | Number
        private String parseValue() {
            if (currentToken.type == TokenType.VARIABLE || currentToken.type == TokenType.NUMBER) {
                String val = currentToken.lexeme;
                advance();
                return val;
            }
            throw new RuntimeException("Erro Sintático na linha " + currentToken.line + ": Número ou Variável esperada.");
        }
    }

    // ==========================================
    // 4. MODO DE TESTE PRINCIPAL (EXECUÇÃO)
    // ==========================================
    public static void main(String[] args) {
        // Exemplo 1 extraído do documento oficial do TCD
        String exemplo1 = "Gn\nGp\n= i 0\nWi # n {\n* a p i\nPa\n+ i i 1\n}";

        System.out.println("==================================================");
        System.out.println(" Letra (a) - Compilador Direto (Saída Gerada)");
        System.out.println("==================================================\n");

        try {
            Lexer lexer = new Lexer(exemplo1);
            Parser parser = new Parser(lexer);
            String codigoC = parser.parseProgram();

            // Emite diretamente na Saída Padrão (System.out) conforme o edital exige
            System.out.print(codigoC);

        } catch (Exception e) {
            System.err.println("\n[FALHA NO COMPILADOR]: " + e.getMessage());
        }
    }
}