package staticchecker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tabela de simbolos: guarda apenas identificadores e constantes (C01..C07).
 * Vetor de registros (indice 1..N, ordem de insercao) + mapa lexeme -> indice
 * para busca rapida e para garantir que cada lexeme tenha uma unica entrada.
 */
public class TabelaSimbolos {

    private final List<EntradaTabSimb> entradas = new ArrayList<EntradaTabSimb>();
    private final Map<String, Integer> indicePorLexeme = new HashMap<String, Integer>();

    public TabelaSimbolos() {
    }

    /**
     * Se o lexeme ja existe: atualiza os campos mutaveis e devolve o indice.
     * Se nao existe: cria a entrada e devolve o novo indice (a partir de 1).
     */
    public int inserirOuBuscar(String lexeme, String codigo,
                               int qtdAntesTrunc, int qtdDepoisTrunc, int linha) {
        Integer indice = indicePorLexeme.get(lexeme);
        if (indice == null) {
            indice = entradas.size() + 1;
            entradas.add(new EntradaTabSimb(indice, codigo, lexeme));
            indicePorLexeme.put(lexeme, indice);
        }
        obter(indice).registrarOcorrencia(qtdAntesTrunc, qtdDepoisTrunc, linha);
        return indice;
    }

    /** Tipos: FP, IN, ST, CH, BL, VD, AF, AI, AS, AC, AB */
    public void setTipo(int indice, String tipo) {
        obter(indice).setTipoSimb(tipo);
    }

    public EntradaTabSimb obter(int indice) {
        return entradas.get(indice - 1);
    }

    public int quantidade() {
        return entradas.size();
    }
}
