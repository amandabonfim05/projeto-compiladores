package staticchecker;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabela de palavras e simbolos reservados (Apendice A).
 * Carregada uma vez no construtor e somente leitura depois disso.
 */
public class TabelaReservados {

    private final Map<String, String> tabela = new HashMap<String, String>();

    public TabelaReservados() {
        // Palavras reservadas A01..A26 (guardadas em maiusculas)
        put("BOOLEAN", "A01");
        put("BREAK", "A02");
        put("CHARACTER", "A03");
        put("DECLARATIONS", "A04");
        put("ELSE", "A05");
        put("ENDDECLARATIONS", "A06");
        put("ENDFUNCTION", "A07");
        put("ENDFUNCTIONS", "A08");
        put("ENDIF", "A09");
        put("ENDPROGRAM", "A10");
        put("ENDWHILE", "A11");
        put("FALSE", "A12");
        put("FUNCTIONS", "A13");
        put("FUNCTYPE", "A14");
        put("IF", "A15");
        put("INTEGER", "A16");
        put("PARAMTYPE", "A17");
        put("PRINT", "A18");
        put("PROGRAM", "A19");
        put("REAL", "A20");
        put("RETURN", "A21");
        put("STRING", "A22");
        put("TRUE", "A23");
        put("VARTYPE", "A24");
        put("VOID", "A25");
        put("WHILE", "A26");

        // Simbolos reservados B01..B22
        put(";", "B01");
        put(",", "B02");
        put(":", "B03");
        put(":=", "B04");
        put("?", "B05");
        put("(", "B06");
        put(")", "B07");
        put("[", "B08");
        put("]", "B09");
        put("{", "B10");
        put("}", "B11");
        put("+", "B12");
        put("-", "B13");
        put("*", "B14");
        put("/", "B15");
        put("%", "B16");
        put("==", "B17");
        put("!=", "B18");
        put("#", "B18"); // alias de != (Apendice A)
        put("<", "B19");
        put("<=", "B20");
        put(">", "B21");
        put(">=", "B22");
    }

    private void put(String lexeme, String codigo) {
        tabela.put(lexeme, codigo);
    }

    /** Devolve o codigo do atomo reservado ou null se nao existir. */
    public String buscar(String lexeme) {
        return tabela.get(lexeme);
    }

    public int quantidade() {
        return tabela.size();
    }
}
