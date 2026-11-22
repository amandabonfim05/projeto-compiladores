package staticchecker;

import java.util.ArrayList;
import java.util.List;

/** Uma entrada (registro) da tabela de simbolos. */
public class EntradaTabSimb {

    public static final int MAX_LINHAS = 5;

    private final int entrada;        // imutavel
    private final String codigo;      // imutavel (C01..C07)
    private final String lexeme;      // imutavel (maiusculas, max. 30)
    private int qtdCharsAntesTrunc;   // mutavel (ultima ocorrencia)
    private int qtdCharsDepoisTrunc;  // mutavel
    private String tipoSimb = "-";    // mutavel
    private final List<Integer> linhas = new ArrayList<Integer>(); // ate 5

    EntradaTabSimb(int entrada, String codigo, String lexeme) {
        this.entrada = entrada;
        this.codigo = codigo;
        this.lexeme = lexeme;
    }

    void registrarOcorrencia(int antes, int depois, int linha) {
        this.qtdCharsAntesTrunc = antes;
        this.qtdCharsDepoisTrunc = depois;
        if (linhas.size() < MAX_LINHAS) {
            linhas.add(linha);
        }
    }

    void setTipoSimb(String tipo) { this.tipoSimb = tipo; }

    public int getEntrada() { return entrada; }
    public String getCodigo() { return codigo; }
    public String getLexeme() { return lexeme; }
    public int getQtdCharsAntesTrunc() { return qtdCharsAntesTrunc; }
    public int getQtdCharsDepoisTrunc() { return qtdCharsDepoisTrunc; }
    public String getTipoSimb() { return tipoSimb; }
    public List<Integer> getLinhas() { return linhas; }
}
