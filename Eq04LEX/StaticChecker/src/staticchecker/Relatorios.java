package staticchecker;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Geracao dos relatorios .LEX e .TAB (modulo principal). */
public final class Relatorios {

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final String SEPARADOR =
        "----------------------------------------------------------------";

    private Relatorios() {
    }

    public static void gravarLex(Path arquivo, String equipe, List<String> componentes,
                                 String nomeFonte, List<ResultadoLex> registros) throws IOException {
        BufferedWriter w = Files.newBufferedWriter(arquivo, UTF8);
        try {
            cabecalho(w, equipe, componentes, "RELAT\u00d3RIO DA AN\u00c1LISE L\u00c9XICA.", nomeFonte);
            for (ResultadoLex r : registros) {
                String indice = r.getIndiceTabSimb() > 0 ? String.valueOf(r.getIndiceTabSimb()) : "-";
                w.write(String.format("Lexeme: %-32s C\u00f3digo: %s, indiceTabSimb: %s, Linha: %d.",
                        r.getLexeme() + ",", r.getCodigo(), indice, r.getLinha()));
                w.newLine();
            }
        } finally {
            w.close();
        }
    }

    public static void gravarTab(Path arquivo, String equipe, List<String> componentes,
                                 String nomeFonte, TabelaSimbolos tabela) throws IOException {
        BufferedWriter w = Files.newBufferedWriter(arquivo, UTF8);
        try {
            cabecalho(w, equipe, componentes, "RELAT\u00d3RIO DA TABELA DE S\u00cdMBOLOS.", nomeFonte);
            for (int i = 1; i <= tabela.quantidade(); i++) {
                EntradaTabSimb e = tabela.obter(i);
                if (i > 1) {
                    w.write(SEPARADOR);
                    w.newLine();
                }
                w.write("Entrada: " + e.getEntrada() + ", C\u00f3digo: " + e.getCodigo()
                        + ", Lexeme: " + e.getLexeme() + ",");
                w.newLine();
                w.write("QtdCharsAntesTrunc: " + e.getQtdCharsAntesTrunc()
                        + ", QtdCharDepoisTrunc: " + e.getQtdCharsDepoisTrunc() + ",");
                w.newLine();
                w.write("TipoSimb: " + e.getTipoSimb() + ", Linhas: (" + juntar(e.getLinhas()) + ").");
                w.newLine();
            }
        } finally {
            w.close();
        }
    }

    private static void cabecalho(BufferedWriter w, String equipe, List<String> componentes,
                                  String titulo, String nomeFonte) throws IOException {
        w.write("C\u00f3digo da Equipe: " + equipe);
        w.newLine();
        w.newLine();
        w.write("Componentes:");
        w.newLine();
        for (String c : componentes) {
            w.write(c);
            w.newLine();
        }
        w.newLine();
        w.write("                    " + titulo);
        w.newLine();
        w.write("                    Texto fonte analisado: " + nomeFonte);
        w.newLine();
        w.newLine();
    }

    private static String juntar(List<Integer> linhas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < linhas.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(linhas.get(i));
        }
        return sb.toString();
    }
}
