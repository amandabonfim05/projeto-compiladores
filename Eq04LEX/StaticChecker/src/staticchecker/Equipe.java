package staticchecker;

import java.util.Arrays;
import java.util.List;

/** Dados fixos da equipe usados no cabecalho dos relatorios. */
public final class Equipe {

    private Equipe() {
    }

    public static final String CODIGO = "Eq04";

    public static final List<String> COMPONENTES = Arrays.asList(
        "\u00c1lvaro Filipe Silva Dultra; alvaro.dultra@ucsal.edu.br; (71)99981-2530",
        "Amanda Torres Case Bonfim; amanda.bonfim@ucsal.edu.br; (71)99705-0205",
        "Luca Requi\u00e3o Da Silva Fran\u00e7a; lucarequiao.franca@ucsal.edu.br; (71)98896-1695",
        "Melissa Victor Ara\u00fajo; melissa.araujo@ucsal.edu.br; (71)99623-3886"
    );
}
