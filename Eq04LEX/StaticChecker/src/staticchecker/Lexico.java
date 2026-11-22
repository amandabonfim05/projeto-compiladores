package staticchecker;

/**
 * Modulo 1 - Analisador lexico da linguagem Ali2026-2.
 *
 * Cada chamada a proximoAtomo() forma exatamente um atomo a partir da
 * posicao corrente (ou devolve EOF / AVISO). Regras seguidas (Etapa 1, secao 5):
 *  - tudo e convertido para maiusculas;
 *  - caracteres invalidos sao descartados sem delimitar o atomo (filtro de 1o nivel);
 *  - brancos e comentarios sao descartados e funcionam como delimitadores;
 *  - criterio do maximo comprimento;
 *  - atomos com no maximo 30 caracteres validos (truncagem coerente).
 */
public class Lexico {

    public static final int TAM_MAX = 30;

    /** Simbolos validos da linguagem que nao sao letra, digito nem branco. */
    private static final String SIMBOLOS_VALIDOS = "_$.\"';,:=?()[]{}+-*/%!#<>";

    private final String texto;
    private final int n;
    private final TabelaReservados reservados;
    private final TabelaSimbolos tabSimb;

    private int pos = 0;   // posicao corrente no texto
    private int linha = 1; // linha corrente

    public Lexico(String texto, TabelaReservados reservados, TabelaSimbolos tabSimb) {
        this.texto = paraMaiusculas(texto);
        this.n = this.texto.length();
        this.reservados = reservados;
        this.tabSimb = tabSimb;
    }

    // ------------------------------------------------------------------
    // Chamada principal
    // ------------------------------------------------------------------

    public ResultadoLex proximoAtomo(Contexto ctx) {
        while (true) {
            if (pos >= n) {
                return ResultadoLex.eof(linha);
            }
            char c = texto.charAt(pos);

            // 1) filtro de primeiro nivel
            if (!ehValido(c)) {
                pos++;
                continue;
            }
            // 2) brancos (LF conta linha; CR e tratado como branco)
            if (c == '\n') {
                linha++;
                pos++;
                continue;
            }
            if (c == ' ' || c == '\t' || c == '\r') {
                pos++;
                continue;
            }
            // 3) comentarios
            if (c == '/' && pos + 1 < n && texto.charAt(pos + 1) == '*') {
                pularComentarioBloco();
                continue;
            }
            if (c == '/' && pos + 1 < n && texto.charAt(pos + 1) == '/') {
                pularComentarioLinha();
                continue;
            }

            // 4) inicio de um atomo: escolhe o padrao pelo primeiro caractere
            int linhaInicio = linha;
            if (ehLetra(c) || c == '_') {
                return identificadorOuReservada(ctx, linhaInicio);
            }
            if (ehDigito(c)) {
                return numero(linhaInicio);
            }
            if (c == '"') {
                return cadeia(linhaInicio);
            }
            if (c == '\'') {
                return caractere(linhaInicio);
            }
            ResultadoLex simbolo = simboloReservado(linhaInicio);
            if (simbolo != null) {
                return simbolo;
            }
            // Caractere valido que nao inicia nenhum atomo sozinho
            // ('.', '$', '=' isolado, '!' isolado): descartado.
            pos++;
        }
    }

    // ------------------------------------------------------------------
    // Comentarios
    // ------------------------------------------------------------------

    /** Consome de /* ate o fechamento (ou ate o fim do arquivo). */
    private void pularComentarioBloco() {
        pos += 2;
        while (pos < n) {
            char c = texto.charAt(pos);
            if (c == '*' && pos + 1 < n && texto.charAt(pos + 1) == '/') {
                pos += 2;
                return;
            }
            if (c == '\n') {
                linha++;
            }
            pos++;
        }
    }

    /** Consome de // ate o fim da linha (o LF fica para o laco principal contar). */
    private void pularComentarioLinha() {
        pos += 2;
        while (pos < n && texto.charAt(pos) != '\n') {
            pos++;
        }
    }

    // ------------------------------------------------------------------
    // Identificadores e palavras reservadas
    // ------------------------------------------------------------------

    private ResultadoLex identificadorOuReservada(Contexto ctx, int linhaInicio) {
        StringBuilder lexeme = new StringBuilder();
        int total = 0;
        boolean temSublinhado = false;

        while (pos < n) {
            char c = texto.charAt(pos);
            if (!ehValido(c)) {          // filtrado: nao delimita
                pos++;
                continue;
            }
            if (ehLetra(c) || ehDigito(c) || c == '_') {
                if (total < TAM_MAX) {
                    lexeme.append(c);
                }
                if (c == '_') {
                    temSublinhado = true;
                }
                total++;
                pos++;
            } else {
                break;                   // delimitador (nao consumido)
            }
        }

        String lex = lexeme.toString();
        String codReservado = reservados.buscar(lex);
        if (codReservado != null) {
            return ResultadoLex.ok(codReservado, lex, -1, linhaInicio);
        }

        // Identificador: o contexto decide entre C03, C02 e C01.
        // Com '_' so casa com o padrao de variable.
        String codigo;
        if (temSublinhado) {
            codigo = "C01";
        } else if (ctx != null && ctx.esperaProgramName) {
            codigo = "C03";
        } else if (ctx != null && ctx.esperaFunctionName) {
            codigo = "C02";
        } else {
            codigo = "C01";
        }
        int indice = tabSimb.inserirOuBuscar(lex, codigo, total, lex.length(), linhaInicio);
        return ResultadoLex.ok(codigo, lex, indice, linhaInicio);
    }

    // ------------------------------------------------------------------
    // Numeros: intConst (C06) e realConst (C07)
    // ------------------------------------------------------------------

    private ResultadoLex numero(int linhaInicio) {
        StringBuilder completo = new StringBuilder(); // todos os chars validos
        boolean real = false;

        lerDigitos(completo);

        // parte fracionaria: '.' seguido de digito
        int p = proximoValido(pos);
        if (p < n && texto.charAt(p) == '.') {
            int q = proximoValido(p + 1);
            if (q < n && ehDigito(texto.charAt(q))) {
                real = true;
                completo.append('.');
                pos = p + 1;
                lerDigitos(completo);

                // parte exponencial: E [+|-] digitos
                int e = proximoValido(pos);
                if (e < n && texto.charAt(e) == 'E') {
                    int s = proximoValido(e + 1);
                    if (s < n && ehDigito(texto.charAt(s))) {
                        completo.append('E');
                        pos = e + 1;
                        lerDigitos(completo);
                    } else if (s < n && (texto.charAt(s) == '+' || texto.charAt(s) == '-')) {
                        int d = proximoValido(s + 1);
                        if (d < n && ehDigito(texto.charAt(d))) {
                            completo.append('E').append(texto.charAt(s));
                            pos = s + 1;
                            lerDigitos(completo);
                        }
                    }
                    // senao: o numero termina antes do E (o E inicia outro atomo)
                }
            }
            // senao: fica intConst e o '.' sera descartado na proxima chamada
        }

        int total = completo.length();
        String lex = completo.toString();
        if (total > TAM_MAX) {
            lex = lex.substring(0, TAM_MAX);
            if (real) {
                lex = recuarRealValido(lex);
                if (lex.indexOf('.') < 0) {
                    real = false;        // virou intConst depois do corte
                }
            }
        }

        String codigo = real ? "C07" : "C06";
        int indice = tabSimb.inserirOuBuscar(lex, codigo, total, lex.length(), linhaInicio);
        tabSimb.setTipo(indice, real ? "FP" : "IN");
        return ResultadoLex.ok(codigo, lex, indice, linhaInicio);
    }

    /** Le digitos a partir de pos (pulando filtrados) e acrescenta em sb. */
    private void lerDigitos(StringBuilder sb) {
        while (pos < n) {
            char c = texto.charAt(pos);
            if (!ehValido(c)) {
                pos++;
                continue;
            }
            if (ehDigito(c)) {
                sb.append(c);
                pos++;
            } else {
                break;
            }
        }
    }

    /** Se o corte terminou em '.', 'E', 'E+' ou 'E-', recua ate um prefixo valido. */
    private static String recuarRealValido(String lex) {
        String r = lex;
        if (r.endsWith("+") || r.endsWith("-")) {
            r = r.substring(0, r.length() - 1);
        }
        if (r.endsWith("E")) {
            r = r.substring(0, r.length() - 1);
        }
        if (r.endsWith(".")) {
            r = r.substring(0, r.length() - 1);
        }
        return r;
    }

    // ------------------------------------------------------------------
    // Cadeias: stringConst (C04) e charConst (C05)
    // ------------------------------------------------------------------

    private ResultadoLex cadeia(int linhaInicio) {
        StringBuilder completo = new StringBuilder("\"");
        pos++; // aspa de abertura

        while (true) {
            if (pos >= n) {
                return ResultadoLex.aviso("stringConst sem aspa de fechamento (fim do arquivo)", linhaInicio);
            }
            char c = texto.charAt(pos);
            if (c == '"') {
                completo.append('"');
                pos++;
                break;
            }
            if (c == '\n') { // o LF fica para o laco principal contar a linha
                return ResultadoLex.aviso("stringConst sem aspa de fechamento na linha", linhaInicio);
            }
            if (ehMioloCadeia(c)) {
                completo.append(c);
            }
            // demais caracteres (invalidos, TAB, CR, simbolos) nao fazem parte
            // do miolo da cadeia e sao descartados
            pos++;
        }

        if (completo.length() == 2) {
            return ResultadoLex.aviso("stringConst vazia (\"\") nao e permitida pela gramatica", linhaInicio);
        }

        int total = completo.length();
        String lex = completo.toString();
        if (total > TAM_MAX) {
            // o caractere 30 passa a ser a aspa de fechamento
            lex = lex.substring(0, TAM_MAX - 1) + "\"";
        }
        int indice = tabSimb.inserirOuBuscar(lex, "C04", total, lex.length(), linhaInicio);
        tabSimb.setTipo(indice, "ST");
        return ResultadoLex.ok("C04", lex, indice, linhaInicio);
    }

    private ResultadoLex caractere(int linhaInicio) {
        pos++; // aspa simples de abertura
        int p = proximoValido(pos);
        if (p < n && ehLetra(texto.charAt(p))) {
            int q = proximoValido(p + 1);
            if (q < n && texto.charAt(q) == '\'') {
                String lex = "'" + texto.charAt(p) + "'";
                pos = q + 1;
                int indice = tabSimb.inserirOuBuscar(lex, "C05", 3, 3, linhaInicio);
                tabSimb.setTipo(indice, "CH");
                return ResultadoLex.ok("C05", lex, indice, linhaInicio);
            }
        }
        // nao segue o padrao ' letra ': descarta so a aspa e segue a analise
        return ResultadoLex.aviso("charConst mal formado (esperado ' letra ')", linhaInicio);
    }

    // ------------------------------------------------------------------
    // Simbolos reservados
    // ------------------------------------------------------------------

    private ResultadoLex simboloReservado(int linhaInicio) {
        char c = texto.charAt(pos);
        String lex = null;

        switch (c) {
            case ':': case '<': case '>': case '=': case '!': {
                int p = proximoValido(pos + 1);
                boolean seguidoDeIgual = p < n && texto.charAt(p) == '=';
                if (seguidoDeIgual) {
                    lex = c + "=";
                    pos = p + 1;
                } else if (c == ':' || c == '<' || c == '>') {
                    lex = String.valueOf(c);
                    pos++;
                }
                // '=' ou '!' sozinhos nao formam atomo -> descartados no laco
                break;
            }
            case ';': case ',': case '?': case '(': case ')': case '[': case ']':
            case '{': case '}': case '+': case '-': case '*': case '/': case '%': case '#':
                lex = String.valueOf(c);
                pos++;
                break;
            default:
                return null;
        }

        if (lex == null) {
            return null;
        }
        String codigo = reservados.buscar(lex);
        return ResultadoLex.ok(codigo, lex, -1, linhaInicio);
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    /** Primeira posicao >= p cujo caractere nao e filtrado. */
    private int proximoValido(int p) {
        while (p < n && !ehValido(texto.charAt(p))) {
            p++;
        }
        return p;
    }

    static boolean ehLetra(char c) {
        return c >= 'A' && c <= 'Z';
    }

    static boolean ehDigito(char c) {
        return c >= '0' && c <= '9';
    }

    static boolean ehValido(char c) {
        return ehLetra(c) || ehDigito(c)
            || c == ' ' || c == '\t' || c == '\n' || c == '\r'
            || SIMBOLOS_VALIDOS.indexOf(c) >= 0;
    }

    /** Caracteres aceitos dentro de uma stringConst (miolo-cadeia). */
    static boolean ehMioloCadeia(char c) {
        return ehLetra(c) || ehDigito(c) || c == ' ' || c == '$' || c == '_' || c == '.';
    }

    /** Converte a..z para A..Z sem mexer nos demais caracteres. */
    private static String paraMaiusculas(String s) {
        char[] v = s.toCharArray();
        for (int i = 0; i < v.length; i++) {
            if (v[i] >= 'a' && v[i] <= 'z') {
                v[i] = (char) (v[i] - 'a' + 'A');
            }
        }
        return new String(v);
    }
}
