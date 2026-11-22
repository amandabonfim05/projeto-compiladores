package staticchecker;

/**
 * Marcas de contexto sintatico que o programa principal passa ao lexico
 * (secao 4.3 da Etapa 1). Sem elas o lexico nao consegue distinguir
 * programName (C03), functionName (C02) e variable (C01).
 */
public class Contexto {

    /** Verdadeiro logo apos o atomo program (A19). */
    boolean esperaProgramName;

    /** Verdadeiro logo apos a sequencia funcType Tipo ":" . */
    boolean esperaFunctionName;

    /*
     * Estado interno para reconhecer "funcType Tipo :".
     * 0 = nada; 1 = viu funcType; 2 = viu funcType + tipo.
     */
    private int estadoFunc = 0;

    /**
     * Atualiza as marcas com o atomo que acabou de ser formado.
     * As marcas valem apenas para o atomo seguinte: assim que o
     * identificador esperado (ou qualquer outro atomo) chega, sao zeradas.
     */
    public void atualizar(String codigo) {
        esperaProgramName = codigo.equals("A19");
        esperaFunctionName = (estadoFunc == 2 && codigo.equals("B03"));

        if (codigo.equals("A14")) {
            estadoFunc = 1;
        } else if (estadoFunc == 1 && ehTipo(codigo)) {
            estadoFunc = 2;
        } else {
            estadoFunc = 0;
        }
    }

    /** real, integer, string, boolean, character, void */
    private static boolean ehTipo(String codigo) {
        return codigo.equals("A20") || codigo.equals("A16") || codigo.equals("A22")
            || codigo.equals("A01") || codigo.equals("A03") || codigo.equals("A25");
    }
}
