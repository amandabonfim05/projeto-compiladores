package staticchecker;

/**
 * Situacao devolvida pelo analisador lexico a cada chamada.
 * OK    - um atomo foi formado.
 * EOF   - fim do texto fonte (so restavam brancos, comentarios ou filtrados).
 * AVISO - trecho que nao forma atomo valido (ex.: cadeia sem fechamento).
 *         Nao interrompe a analise e nao entra no .LEX como atomo.
 */
public enum StatusLex {
    OK, EOF, AVISO
}
