Eq04 - Etapa 7 (LEX) - Static Checker Ali2026-2
Compiladores - UCSal - 2026-2 - Prof. Osvaldo Requiao Melo

CONTEUDO DA ENTREGA
  StaticChecker/   Projeto Eclipse (fontes Java em src/staticchecker)
  executavel/      StaticChecker.jar (executavel) + StaticChecker.bat (Windows)
                   + StaticChecker.sh (Linux/macOS)
  testes/          Textos fonte .262 de teste e os .LEX/.TAB gerados

COMO EXECUTAR (requer Java 8 ou superior)
  java -jar StaticChecker.jar NomeDoFonte
    - NomeDoFonte SEM a extensao .262 (ex.: Teste para Teste.262)
    - Sem caminho: procura no diretorio corrente.
    - Com caminho: procura no caminho informado (ex.: C:\fontes\Teste).
    - Sem parametro: o programa pergunta o nome.
  Saidas: NomeDoFonte.LEX e NomeDoFonte.TAB na mesma pasta do fonte
  (relatorios em UTF-8).

COMO ABRIR NO ECLIPSE
  File > Import > General > Existing Projects into Workspace >
  selecionar a pasta StaticChecker.
  Executar a classe staticchecker.Principal com o nome do fonte em
  Run Configurations > Arguments.

CLASSES (conforme o projeto da Etapa 1)
  Principal          Modulo 3 - programa principal (futuro sintatico)
  Lexico             Modulo 1 - analisador lexico
  TabelaSimbolos     Modulo 2 - tabela de simbolos (EntradaTabSimb = registro)
  TabelaReservados   Tabela de palavras e simbolos reservados (A01..A26, B01..B22)
  Contexto           Controle de escopo (programName / functionName / variable)
  Relatorios         Geracao dos arquivos .LEX e .TAB
  ResultadoLex, StatusLex, Equipe   Estruturas auxiliares
