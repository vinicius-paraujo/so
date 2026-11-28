package br.ufc.so.alocacao.visual;

import br.ufc.so.alocacao.comandos.Execucao;
import br.ufc.so.alocacao.nucleo.Memoria;
import br.ufc.so.alocacao.nucleo.Relato;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Quatro mapas compactos, um por algoritmo, cada um com o resultado do passo e um resumo das estatísticas.
@SuppressWarnings("serial")
public final class PainelComparacao extends JPanel {
    private final List<JLabel> titulos = new ArrayList<>();
    private final List<JLabel> resumos = new ArrayList<>();
    private final List<MapaMemoria> mapas = new ArrayList<>();

    public PainelComparacao() {
        super(new GridLayout(4, 1, 0, 6));
        setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JLabel titulo = new JLabel();
            titulo.setFont(Tema.fonte(13.5f, true));
            JLabel resumo = new JLabel();
            resumo.setFont(Tema.fonte(12.5f, false));
            resumo.setForeground(Tema.TEXTO_SUAVE);
            JPanel cabecalho = new JPanel(new BorderLayout(12, 0));
            cabecalho.setOpaque(false);
            cabecalho.setBorder(BorderFactory.createEmptyBorder(0, MapaMemoria.MARGEM, 0, MapaMemoria.MARGEM));
            cabecalho.add(titulo, BorderLayout.WEST);
            cabecalho.add(resumo, BorderLayout.EAST);

            MapaMemoria mapa = new MapaMemoria(true);
            JPanel linha = new JPanel(new BorderLayout());
            linha.setOpaque(false);
            linha.add(cabecalho, BorderLayout.NORTH);
            linha.add(mapa, BorderLayout.CENTER);
            add(linha);
            titulos.add(titulo);
            resumos.add(resumo);
            mapas.add(mapa);
        }
    }

    public void mostra(SimulacaoComparativa comparacao, boolean animar) {
        List<SimulacaoComparativa.Coluna> colunas = comparacao.colunas();
        for (int i = 0; i < colunas.size(); i++) {
            SimulacaoComparativa.Coluna coluna = colunas.get(i);
            SimulacaoPassoAPasso simulacao = coluna.simulacao();
            titulos.get(i).setText(coluna.nome() + resultadoDoPasso(simulacao.comandoAtual(), simulacao.execucaoAtual()));
            titulos.get(i).setForeground(simulacao.passoAtualFalhou() ? Tema.ERRO : Tema.TEXTO);
            resumos.get(i).setText(resumo(simulacao.memoria()));
            mapas.get(i).mostra(simulacao.memoria(), simulacao.comandoAtual(), simulacao.execucaoAtual(),
                    coluna.nome().equals("Next Fit"), animar ? simulacao.memoriaAntesDoPasso() : null);
        }
    }

    List<MapaMemoria> mapas() {
        return mapas;
    }

    // Só o alloc tem resultado diferente entre os algoritmos: o buraco escolhido ou a falha.
    static String resultadoDoPasso(String comando, Execucao execucao) {
        if (comando == null || execucao == null || execucao.relato() == null
                || !comando.toLowerCase(Locale.ROOT).startsWith("alloc")) {
            return "";
        }
        Relato relato = execucao.relato();
        if (!relato.sucesso()) {
            return "  ·  sem espaço contíguo";
        }
        return "  ·  " + DescricaoPasso.descreve(relato.blocoAfetado()) + " no buraco "
                + DescricaoPasso.descreve(relato.buracoEscolhido());
    }

    static String resumo(Memoria memoria) {
        if (memoria.tamanho() == 0) {
            return "memória não inicializada";
        }
        int buracos = memoria.quantidadeBuracos();
        return String.format(Locale.ROOT, "uso %.2f%%  ·  %d %s  ·  maior %d B", memoria.usoEfetivo(), buracos,
                buracos == 1 ? "buraco" : "buracos", memoria.maiorBuraco());
    }
}
