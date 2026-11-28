# Static Checker — Linguagem Ali2026-2

> Analisador léxico e tabela de símbolos em **Java** para a linguagem acadêmica Ali2026-2. É a primeira etapa de um compilador, desenvolvida em equipe na disciplina de Compiladores da UCSAL (2026.2).

![Java](https://img.shields.io/badge/Java_8+-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Eclipse](https://img.shields.io/badge/Eclipse-2C2255?style=flat&logo=eclipseide&logoColor=white)
![Status](https://img.shields.io/badge/etapa-análise_léxica-blue?style=flat)

## O que faz

O programa lê um código-fonte `.262`, quebra o texto em átomos (*tokens*) e gera dois relatórios:

- **`.LEX`**: cada átomo encontrado, com código, índice na tabela de símbolos e linha.
- **`.TAB`**: a tabela de símbolos, com tamanho antes e depois da truncagem, tipo e todas as linhas onde o símbolo aparece.

Exemplo com `3.14e-2 7.5 12`:

```
Lexeme: 3.14E-2,   Código: C07, indiceTabSimb: 1, Linha: 1.
Lexeme: 7.5,       Código: C07, indiceTabSimb: 2, Linha: 1.
Lexeme: 12,        Código: C06, indiceTabSimb: 3, Linha: 1.
```

### Destaques técnicos

- **Autômato léxico escrito à mão**, sem geradores como JFlex ou ANTLR: identificadores, inteiros, reais com notação científica, strings, comentários de linha e de bloco.
- **Regras da linguagem:** *case-insensitive*, truncagem de átomos em 30 caracteres válidos (sem deixar um número real cortado de forma inválida), filtragem de caracteres inválidos e tratamento de comentário não fechado.
- **Tabela de símbolos** com registro de todas as ocorrências, e marcas de contexto que permitem ao léxico distinguir nome de programa, nome de função e variável.
- **Tabela de reservados** com 48 palavras e símbolos (A01–A26, B01–B22).
- **Bateria de 20 testes** (`testes/`), cada um com a entrada `.262` e as saídas esperadas `.LEX` e `.TAB`.

## Arquitetura

| Classe | Responsabilidade |
|---|---|
| `Lexico` | Analisador léxico (autômato) |
| `TabelaSimbolos` / `EntradaTabSimb` | Tabela de símbolos e seus registros |
| `TabelaReservados` | Palavras e símbolos reservados |
| `Contexto` | Marcas de contexto (programa / função / variável) |
| `Relatorios` | Geração dos arquivos `.LEX` e `.TAB` |
| `Principal` | Ponto de entrada (futuro analisador sintático) |

## Como executar

Requer Java 8 ou superior.

```bash
cd Eq04LEX/testes
java -jar ../executavel/StaticChecker.jar T05_numeros   # nome do fonte, sem a extensão .262
```

Para abrir no Eclipse: *File → Import → Existing Projects into Workspace* e selecione `Eq04LEX/StaticChecker`.

## Equipe

Projeto da Equipe 04: Álvaro Dultra, **Amanda Bonfim**, Luca França e Melissa Araújo.
Disciplina de Compiladores, UCSAL 2026.2, Prof. Osvaldo Requião Melo.

---

## 🇺🇸 English

**Lexical analyzer and symbol table, written in Java for Ali2026-2, an academic programming language.** This is the first stage of a compiler, built as a team project for the Compilers course at UCSAL (Brazil).

The lexer is a hand-written automaton, with no generator tools. It handles identifiers, integers, real numbers in scientific notation, strings and comments, along with the language rules: case-insensitivity, truncation of tokens at 30 valid characters, and filtering of invalid characters. For each source file it outputs a token report (`.LEX`) and a symbol table report (`.TAB`). The repository includes a suite of 20 test cases with their expected outputs.
