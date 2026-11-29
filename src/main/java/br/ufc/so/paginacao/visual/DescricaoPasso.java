package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.algoritmos.NRU;
import br.ufc.so.paginacao.algoritmos.Otimo;
import br.ufc.so.paginacao.nucleo.EstadoFrame;
import br.ufc.so.paginacao.nucleo.Passo;
import br.ufc.so.paginacao.nucleo.Referencia;
import br.ufc.so.paginacao.nucleo.Resultado;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

// Explicação em texto de um passo, a partir do estado dos frames antes da referência. Reproduz o
// raciocínio de cada algoritmo com os números daquele passo, para acompanhar a decisão na tela.
public final class DescricaoPasso {

    private DescricaoPasso() {
    }

    public static String descreve(Resultado resultado, Passo passo) {
        String algoritmo = resultado.algoritmo();
        int pagina = passo.referencia().pagina();
        boolean escrita = passo.referencia().escrita();
        StringBuilder texto = new StringBuilder();

        if (passo.acerto()) {
            texto.append("Acerto: a página ").append(pagina).append(" já está no frame ").append(passo.frame()).append('.');
            texto.append(efeitoDoAcesso(algoritmo, passo));
            if (escrita && !passo.antes().get(passo.frame()).bitM()) {
                texto.append(" Por ser uma escrita, a página passa a modificada (M = 1).");
            }
        } else {
            if (passo.paginaRemovida() == null) {
                texto.append("Falta: a página ").append(pagina).append(" é carregada no frame ")
                        .append(passo.frame()).append(", o menor frame livre.");
            } else {
                texto.append("Falta com todos os frames ocupados. ");
                texto.append(algoritmo.equals("CLOCK") ? motivoClock(passo) : motivo(resultado, passo));
                texto.append(" A página ").append(pagina).append(" entra no frame ").append(passo.frame()).append('.');
                if (passo.escreveuEmDisco()) {
                    texto.append(" Como a página ").append(passo.paginaRemovida())
                            .append(" estava modificada (M = 1), ela é gravada em disco antes de sair.");
                }
            }
            if (escrita) {
                texto.append(" Por ser uma escrita, a página entra modificada (M = 1).");
            }
        }

        if (algoritmo.equals("NRU") && NRU.zeraNoInstante(passo.numero())) {
            texto.append(" Fim da ").append(passo.numero())
                    .append("ª referência: o NRU zera o bit R de todas as páginas.");
        }
        return texto.toString();
    }

    private static String efeitoDoAcesso(String algoritmo, Passo passo) {
        EstadoFrame depois = passo.depois().get(passo.frame());
        return switch (algoritmo) {
            case "LRU" -> " O último acesso passa a ser o passo " + passo.numero() + ".";
            case "LFU", "MFU" -> " O contador de acessos passa a " + depois.contadorAcessos() + ".";
            case "CLOCK" -> " O bit R passa a 1; o ponteiro não se move.";
            case "NRU" -> " O bit R passa a 1.";
            default -> "";
        };
    }

    // Critério numérico de cada algoritmo, como na escolha da vítima.
    private record Criterio(String descricao, ToIntFunction<EstadoFrame> valor, boolean maior, String motivo) {
    }

    private static String motivo(Resultado resultado, Passo passo) {
        String algoritmo = resultado.algoritmo();
        List<Referencia> referencias = resultado.passos().stream().map(Passo::referencia).toList();
        Criterio criterio = switch (algoritmo) {
            case "FIFO" -> new Criterio("o momento da carga", EstadoFrame::cargaEm, false,
                    "residente há mais tempo");
            case "LRU" -> new Criterio("o último acesso", EstadoFrame::ultimoAcesso, false,
                    "o acesso mais antigo");
            case "OPT" -> new Criterio("o próximo acesso",
                    estado -> Otimo.proximoAcesso(referencias, estado.pagina(), passo.numero()), true,
                    "o próximo acesso mais distante");
            case "NRU" -> new Criterio("as classes 2·R + M", estado -> NRU.classe(estado.bitR(), estado.bitM()),
                    false, "a menor classe");
            case "LFU" -> new Criterio("os contadores de acesso", EstadoFrame::contadorAcessos, false,
                    "o menor contador");
            case "MFU" -> new Criterio("os contadores de acesso", EstadoFrame::contadorAcessos, true,
                    "o maior contador");
            default -> throw new IllegalArgumentException("Algoritmo sem explicação: " + algoritmo);
        };

        List<String> valores = new ArrayList<>();
        for (EstadoFrame estado : passo.antes()) {
            valores.add(estado.pagina() + " → " + valorLegivel(algoritmo, criterio.valor().applyAsInt(estado)));
        }
        EstadoFrame vitima = passo.antes().get(passo.frame());
        int valorDaVitima = criterio.valor().applyAsInt(vitima);

        StringBuilder texto = new StringBuilder(algoritmo).append(" compara ").append(criterio.descricao())
                .append(": ").append(String.join(", ", valores)).append('.');
        List<Integer> empatadas = new ArrayList<>();
        for (EstadoFrame estado : passo.antes()) {
            if (criterio.valor().applyAsInt(estado) == valorDaVitima) {
                empatadas.add(estado.pagina());
            }
        }
        if (empatadas.size() > 1) {
            texto.append(" Empate entre as páginas ").append(junta(empatadas))
                    .append(": vale a carregada há mais tempo.");
        }
        String motivo = algoritmo.equals("OPT") && valorDaVitima == Otimo.SEM_ACESSO_FUTURO
                ? "não será mais acessada"
                : criterio.motivo();
        texto.append(" Sai a página ").append(vitima.pagina()).append(" (").append(motivo).append(").");
        return texto.toString();
    }

    private static String valorLegivel(String algoritmo, int valor) {
        return switch (algoritmo) {
            case "FIFO", "LRU" -> "passo " + valor;
            case "OPT" -> valor == Otimo.SEM_ACESSO_FUTURO ? "nunca mais" : "passo " + valor;
            case "NRU" -> "classe " + valor;
            default -> valor == 1 ? "1 acesso" : valor + " acessos";
        };
    }

    // Refaz o caminho do ponteiro a partir do estado anterior: os R = 1 encontrados ganham segunda chance.
    private static String motivoClock(Passo passo) {
        List<EstadoFrame> antes = passo.antes();
        int numeroFrames = antes.size();
        boolean[] bitR = new boolean[numeroFrames];
        for (int i = 0; i < numeroFrames; i++) {
            bitR[i] = antes.get(i).bitR();
        }
        List<Integer> segundaChance = new ArrayList<>();
        int indice = passo.ponteiroAntes();
        while (bitR[indice]) {
            bitR[indice] = false;
            segundaChance.add(antes.get(indice).pagina());
            indice = (indice + 1) % numeroFrames;
        }

        StringBuilder texto = new StringBuilder("Clock: o ponteiro está no frame ").append(passo.ponteiroAntes()).append('.');
        if (!segundaChance.isEmpty()) {
            texto.append(segundaChance.size() == 1 ? " A página " : " As páginas ").append(junta(segundaChance))
                    .append(segundaChance.size() == 1
                            ? " tem R = 1: ganha segunda chance (R volta a 0)"
                            : " têm R = 1: ganham segunda chance (R volta a 0)")
                    .append(" e o ponteiro avança.");
        }
        texto.append(segundaChance.size() == numeroFrames ? " Após uma volta completa, a página " : " A página ")
                .append(passo.paginaRemovida()).append(", no frame ").append(passo.frame())
                .append(", tem R = 0 e sai. O ponteiro segue para o frame ").append(passo.ponteiroDepois()).append('.');
        return texto.toString();
    }

    private static String junta(List<Integer> paginas) {
        List<String> textos = paginas.stream().map(String::valueOf).toList();
        if (textos.size() == 1) {
            return textos.get(0);
        }
        return String.join(", ", textos.subList(0, textos.size() - 1)) + " e " + textos.get(textos.size() - 1);
    }
}
