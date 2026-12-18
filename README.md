# 🎓 TCD - Compilador para a Linguagem LPS1 (Linguagem de Programação Simples 1)

**Instituição:** CEUB - Centro Universitário de Brasília  
**Curso:** Bacharelado em Ciência da Computação  
**Disciplina:** Compiladores  
**Professor:** Leonardo Pol  
**Aluno:** Gabriel Madureira de Jesus Silva

---

## 📌 Descrição do Projeto

Este projeto consiste na implementação prática de um compilador funcional completo para a linguagem **LPS1**, cujo objetivo final é ler um código-fonte estruturado nesta gramática proprietária e realizar a tradução automatizada para código nativo em linguagem **C**.

O compilador foi desenvolvido integralmente em **Java**, dividindo-se de maneira modular entre:
1. **Analisador Léxico (Scanner):** Responsável pela quebra do fluxo de caracteres em blocos lógicos estruturados (Tokens) e identificação de erros de grafia.
2. **Analisador Sintático (Parser):** Baseado na técnica de *Descida Recursiva Preditiva*, validando a ordem estrutural da gramática.
3. **Gerador de Código:** Acoplado diretamente e de forma mista às rotinas sintáticas, traduzindo as instruções LPS1 para a sintaxe ANSI C via saída padrão (`System.out.println`).

---

## ⚙️ Regras Sintáticas Relevantes da LPS1

* **Palavras-chave:** Possuem o tamanho estrito de uma única letra maiúscula (`G` para leitura, `P` para impressão, `I` para decisão condicional, `W` para laço de repetição).
* **Variáveis:** Definidas por qualquer letra minúscula (`a` até `z`), assumindo tipagem implícita estrita de números inteiros (`int`).
* **Literais:** Números compostos obrigatoriamente por um único dígito em código físico.
* **Operadores Relacionais:** `=` (Igualdade), `<` (Menor que), e `#` (Diferente de).

---

## 🚀 Como Executar o Compilador

Como o compilador foi criado utilizando bibliotecas nativas estáveis do Java Standard Edition, ele não possui dependências externas e pode ser rodado em qualquer terminal:

1. Salve o código principal no arquivo chamado `LPS1Compiler.java`.
2. Abra o seu terminal de comandos e compile o arquivo Java:
   ```bash
   javac LPS1Compiler.java