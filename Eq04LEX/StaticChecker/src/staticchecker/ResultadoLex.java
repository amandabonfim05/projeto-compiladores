package staticchecker;

/** Resultado de uma chamada ao analisador lexico (um atomo). */
public class ResultadoLex {

    StatusLex status;
    String codigo;          // "A19", "B04", "C01", ...
    String lexeme;          // em maiusculas, ja truncado
    int indiceTabSimb = -1; // -1 se nao for guardado na tabela de simbolos
    int linha;              // linha onde o atomo comeca
    String mensagem;        // preenchida apenas em AVISO

    static ResultadoLex ok(String codigo, String lexeme, int indice, int linha) {
        ResultadoLex r = new ResultadoLex();
        r.status = StatusLex.OK;
        r.codigo = codigo;
        r.lexeme = lexeme;
        r.indiceTabSimb = indice;
        r.linha = linha;
        return r;
    }

    static ResultadoLex eof(int linha) {
        ResultadoLex r = new ResultadoLex();
        r.status = StatusLex.EOF;
        r.linha = linha;
        return r;
    }

    static ResultadoLex aviso(String mensagem, int linha) {
        ResultadoLex r = new ResultadoLex();
        r.status = StatusLex.AVISO;
        r.mensagem = mensagem;
        r.linha = linha;
        return r;
    }

    public StatusLex getStatus() { return status; }
    public String getCodigo() { return codigo; }
    public String getLexeme() { return lexeme; }
    public int getIndiceTabSimb() { return indiceTabSimb; }
    public int getLinha() { return linha; }
    public String getMensagem() { return mensagem; }
}
