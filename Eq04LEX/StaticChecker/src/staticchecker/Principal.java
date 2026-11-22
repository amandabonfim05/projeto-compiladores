package staticchecker;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Modulo 3 - Programa principal (nucleo do futuro analisador sintatico).
 *
 * Uso: java -jar StaticChecker.jar NomeDoFonte
 *      (sem a extensao .262; pode conter o caminho completo)
 * Se o nome nao for passado por parametro, ele e pedido ao usuario.
 */
public class Principal {

    public static final String EXTENSAO = ".262";

    public static void main(String[] args) {
        System.exit(executar(args));
    }

    /** Devolve 0 em caso de sucesso e diferente de zero em caso de erro. */
    static int executar(String[] args) {
        // 1) Nome do fonte (parametro ou pergunta)
        String nome;
        if (args.length > 0) {
            nome = args[0].trim();
        } else {
            System.out.print("Informe o nome do texto fonte (sem a extensao " + EXTENSAO + "): ");
            Scanner sc = new Scanner(System.in);
            nome = sc.hasNextLine() ? sc.nextLine().trim() : "";
        }
        if (nome.isEmpty()) {
            System.out.println("Erro: nome do texto fonte nao informado.");
            return 1;
        }
        // Tolerancia: se o usuario digitar a extensao, ela nao e duplicada
        if (nome.toLowerCase().endsWith(EXTENSAO)) {
            nome = nome.substring(0, nome.length() - EXTENSAO.length());
        }

        // 2) Abertura: caminho informado ou diretorio corrente
        Path fonte = Paths.get(nome + EXTENSAO).toAbsolutePath();
        if (!Files.isRegularFile(fonte)) {
            System.out.println("Erro: texto fonte nao encontrado: " + fonte);
            return 2;
        }

        String texto;
        try {
            // ISO-8859-1: cada byte vira um caractere; os nao-ASCII sao filtrados pelo lexico
            texto = new String(Files.readAllBytes(fonte), Charset.forName("ISO-8859-1"));
        } catch (IOException e) {
            System.out.println("Erro ao ler o texto fonte: " + e.getMessage());
            return 3;
        }

        // 3) Inicializacoes
        TabelaReservados reservados = new TabelaReservados();
        TabelaSimbolos tabSimb = new TabelaSimbolos();
        Lexico lexico = new Lexico(texto, reservados, tabSimb);
        Contexto ctx = new Contexto();

        // 4) Laco de analise
        List<ResultadoLex> registros = new ArrayList<ResultadoLex>();
        List<ResultadoLex> avisos = new ArrayList<ResultadoLex>();
        while (true) {
            ResultadoLex r = lexico.proximoAtomo(ctx);
            if (r.getStatus() == StatusLex.EOF) {
                break;
            }
            if (r.getStatus() == StatusLex.AVISO) {
                avisos.add(r);
                continue;
            }
            registros.add(r);
            ctx.atualizar(r.getCodigo()); // controle de escopo para a proxima chamada
        }

        // 5) Relatorios na mesma pasta do fonte, com o mesmo nome base
        String base = fonte.getFileName().toString();
        base = base.substring(0, base.length() - EXTENSAO.length());
        Path pasta = fonte.getParent();
        Path arqLex = pasta.resolve(base + ".LEX");
        Path arqTab = pasta.resolve(base + ".TAB");
        String nomeFonte = fonte.getFileName().toString();

        try {
            Relatorios.gravarLex(arqLex, Equipe.CODIGO, Equipe.COMPONENTES, nomeFonte, registros);
            Relatorios.gravarTab(arqTab, Equipe.CODIGO, Equipe.COMPONENTES, nomeFonte, tabSimb);
        } catch (IOException e) {
            System.out.println("Erro ao gravar os relatorios: " + e.getMessage());
            return 4;
        }

        for (ResultadoLex a : avisos) {
            System.out.println("Aviso (linha " + a.getLinha() + "): " + a.getMensagem());
        }
        System.out.println("Analise concluida: " + registros.size() + " atomos, "
                + tabSimb.quantidade() + " simbolos na tabela.");
        System.out.println("Gerados: " + arqLex);
        System.out.println("         " + arqTab);
        return 0;
    }
}
