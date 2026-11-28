package br.ufc.so.paginacao.saida;

import br.ufc.so.paginacao.nucleo.Passo;
import br.ufc.so.paginacao.nucleo.Resultado;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Textos da saída, com os rótulos exatamente como no enunciado.
public final class FormatadorSaida {

    private static final String VAZIO = ".";

    private FormatadorSaida() {
    }

    public static String resumo(Resultado resultado) {
        List<String> linhas = new ArrayList<>();
        linhas.add("Algoritmo: " + resultado.algoritmo());
        linhas.add("Frames: " + resultado.numeroFrames());
        linhas.add("Referências: " + resultado.referencias());
        linhas.add("Faltas de página: " + resultado.faltasDePagina());
        linhas.add("Taxa de faltas: " + taxaDeFaltas(resultado));
        linhas.add("Evicções: " + resultado.eviccoes());
        linhas.add("Escritas em disco: " + resultado.escritasEmDisco());
        linhas.add("Conjunto residente final:");

        List<String> frameIds = new ArrayList<>();
        List<String> pageIds = new ArrayList<>();
        for (int i = 0; i < resultado.numeroFrames(); i++) {
            frameIds.add(String.valueOf(i));
            pageIds.add(celula(resultado.framesFinais().get(i)));
        }
        // Colunas de 4 caracteres, como no exemplo do enunciado, alargadas se algum número não couber
        int largura = 1 + Math.max(3, Math.max(maiorTamanho(frameIds), maiorTamanho(pageIds)));
        linhas.add(String.format("%-10s", "frame_ids:") + colunas(frameIds, largura));
        linhas.add(String.format("%-10s", "page_ids:") + colunas(pageIds, largura));

        return String.join(System.lineSeparator(), linhas);
    }

    // Uma linha por referência: passo, página com o tipo de acesso, frames após a referência e resultado.
    //   4  ref=2R  [2 0 1]  falta (remove 7)
    public static List<String> verbose(Resultado resultado) {
        List<Passo> passos = resultado.passos();
        int larguraPasso = String.valueOf(passos.size()).length();
        int larguraRef = 0;
        int larguraPagina = 1;
        for (Passo passo : passos) {
            larguraRef = Math.max(larguraRef, referencia(passo).length());
            for (Integer pagina : passo.framesDepois()) {
                larguraPagina = Math.max(larguraPagina, celula(pagina).length());
            }
        }

        List<String> linhas = new ArrayList<>(passos.size());
        for (Passo passo : passos) {
            List<String> frames = new ArrayList<>();
            for (Integer pagina : passo.framesDepois()) {
                frames.add(String.format("%" + larguraPagina + "s", celula(pagina)));
            }
            linhas.add(String.format("%" + larguraPasso + "d  %-" + larguraRef + "s  [%s]  %s",
                    passo.numero(), referencia(passo), String.join(" ", frames), desfecho(passo)));
        }
        return linhas;
    }

    private static String taxaDeFaltas(Resultado resultado) {
        double taxa = resultado.referencias() == 0
                ? 0.0
                : 100.0 * resultado.faltasDePagina() / resultado.referencias();
        // Locale.ROOT garante o ponto decimal do enunciado (60.00%), qualquer que seja o idioma do sistema
        return String.format(Locale.ROOT, "%.2f%%", taxa);
    }

    // O tipo de acesso (R ou W) acompanha a página para explicar as escritas em disco
    private static String referencia(Passo passo) {
        return "ref=" + passo.referencia().pagina() + (passo.referencia().escrita() ? "W" : "R");
    }

    private static String desfecho(Passo passo) {
        if (passo.acerto()) {
            return "acerto";
        }
        if (passo.paginaRemovida() == null) {
            return "falta";
        }
        return "falta (remove " + passo.paginaRemovida() + (passo.escreveuEmDisco() ? ", escrita em disco" : "") + ")";
    }

    private static String celula(Integer pagina) {
        return pagina == null ? VAZIO : String.valueOf(pagina);
    }

    private static int maiorTamanho(List<String> textos) {
        int maior = 0;
        for (String texto : textos) {
            maior = Math.max(maior, texto.length());
        }
        return maior;
    }

    private static String colunas(List<String> valores, int largura) {
        StringBuilder texto = new StringBuilder();
        for (String valor : valores) {
            texto.append(String.format("%" + largura + "s", valor));
        }
        return texto.toString();
    }
}
