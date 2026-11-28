package br.ufc.so.alocacao.visual;

import br.ufc.so.alocacao.nucleo.Bloco;
import br.ufc.so.alocacao.nucleo.Memoria;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.text.JTextComponent;
import javax.swing.table.DefaultTableCellRenderer;

// Tela da simulação: roteiro e blocos à esquerda; passo atual, explicação, mapa, legenda e estatísticas
// no centro; controles embaixo. Tudo o que é exibido vem da SimulacaoPassoAPasso.
@SuppressWarnings("serial")
public final class PainelSimulacao extends JPanel {
    private static final String INTERVALO_INICIAL = "0,5";

    private SimulacaoPassoAPasso simulacao = new SimulacaoPassoAPasso(List.of());
    private boolean atualizando;
    // Passo que o mapa está mostrando; só a ida para o passo seguinte é animada.
    private int passoNoMapa = -1;

    private final JLabel rotuloArquivo = new JLabel("Nenhum roteiro carregado: abra um ou arraste um arquivo .cmd para a janela");
    private final JLabel rotuloPasso = new JLabel();
    private final JLabel rotuloComando = new JLabel();
    private final JTextArea explicacao = new JTextArea();
    private final JLabel mensagemErro = new JLabel();
    private final MapaMemoria mapa = new MapaMemoria();
    private final DefaultListModel<String> modeloPassos = new DefaultListModel<>();
    private final JList<String> listaPassos = new JList<>(modeloPassos);
    private final ModeloBlocos modeloBlocos = new ModeloBlocos();
    private final JTable tabelaBlocos = new JTable(modeloBlocos);
    private final JLabel ocupado = valorDeEstatistica();
    private final JLabel livre = valorDeEstatistica();
    private final JLabel buracos = valorDeEstatistica();
    private final JLabel maiorBuraco = valorDeEstatistica();
    private final JLabel usoEfetivo = valorDeEstatistica();
    private final Botao botaoReiniciar = new Botao("⟲ Reiniciar", false);
    private final Botao botaoVoltar = new Botao("◀ Voltar", false);
    private final Botao botaoAvancar = new Botao("Avançar ▶", true);
    private final Botao botaoReproduzir = new Botao("▶ Reproduzir", false);
    private final JTextField campoIntervalo = new JTextField(INTERVALO_INICIAL, 4);
    private final JCheckBox caixaAnimacoes = new JCheckBox("Animações", true);

    // Modo comparação: o roteiro carregado também é executado com cada um dos quatro algoritmos.
    private final JCheckBox caixaComparar = new JCheckBox("Comparar os 4 algoritmos", false);
    private final PainelComparacao painelComparacao = new PainelComparacao();
    private final CardLayout cartoesDoMapa = new CardLayout();
    private final JPanel areaDoMapa = new JPanel(cartoesDoMapa);
    private final JLabel tituloDoMapa = titulo("Mapa da memória");
    private final JPanel estatisticas = new JPanel(new GridLayout(1, 5, 12, 0));
    private List<String> linhasDoRoteiro = List.of();
    private SimulacaoComparativa comparacao;
    private final Timer temporizador = new Timer(500, evento -> passoAutomatico());

    public PainelSimulacao() {
        super(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(barraSuperior(), BorderLayout.NORTH);

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, painelLateral(), painelCentral());
        divisao.setDividerLocation(300);
        divisao.setDividerSize(6);
        divisao.setBorder(BorderFactory.createEmptyBorder());
        divisao.setContinuousLayout(true);
        add(divisao, BorderLayout.CENTER);
        add(barraDeControles(), BorderLayout.SOUTH);

        configuraAtalhos();
        configuraSoltura();
        atualiza();
    }

    public void carrega(Path caminho) {
        try {
            carrega(caminho.getFileName().toString(), Files.readAllLines(caminho, StandardCharsets.UTF_8));
        } catch (IOException erro) {
            JOptionPane.showMessageDialog(this, "Não foi possível ler o roteiro:\n" + caminho,
                    "Erro ao abrir roteiro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void carrega(String nome, List<String> linhas) {
        pausa();
        simulacao = new SimulacaoPassoAPasso(linhas);
        linhasDoRoteiro = List.copyOf(linhas);
        comparacao = caixaComparar.isSelected() ? new SimulacaoComparativa(linhasDoRoteiro) : null;
        passoNoMapa = -1;
        rotuloArquivo.setText(nome + "  ·  " + simulacao.totalPassos() + " passos");
        modeloPassos.clear();
        modeloPassos.addElement("Estado inicial");
        List<String> comandos = simulacao.comandos();
        for (int i = 0; i < comandos.size(); i++) {
            modeloPassos.addElement(String.format(Locale.ROOT, "%2d   %s", i + 1, comandos.get(i)));
        }
        atualiza();
    }

    SimulacaoPassoAPasso simulacao() {
        return simulacao;
    }

    boolean reproduzindo() {
        return temporizador.isRunning();
    }

    MapaMemoria mapa() {
        return mapa;
    }

    void defineAnimacoes(boolean ligadas) {
        caixaAnimacoes.setSelected(ligadas);
    }

    void defineComparacao(boolean ligada) {
        caixaComparar.setSelected(ligada);
    }

    SimulacaoComparativa comparacao() {
        return comparacao;
    }

    PainelComparacao painelComparacao() {
        return painelComparacao;
    }

    // ---- montagem da tela ----

    private JComponent barraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setBackground(Tema.BARRA_SUPERIOR);
        barra.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel titulo = new JLabel("Simulador de Alocação de Memória");
        titulo.setFont(Tema.fonte(18f, true));
        titulo.setForeground(Color.WHITE);
        rotuloArquivo.setFont(Tema.fonte(13f, false));
        rotuloArquivo.setForeground(new Color(0xCBD5E1));
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(rotuloArquivo);

        caixaComparar.setOpaque(false);
        caixaComparar.setFocusable(false);
        caixaComparar.setForeground(Color.WHITE);
        caixaComparar.setFont(Tema.fonte(13.5f, true));
        caixaComparar.setToolTipText("Executa o roteiro com First, Best, Worst e Next Fit lado a lado, "
                + "trocando o algoritmo de cada alloc");
        caixaComparar.addItemListener(evento -> alternaComparacao());

        Botao abrir = new Botao("Abrir roteiro…", true);
        abrir.setToolTipText("Escolhe um arquivo de roteiro; também dá para arrastar o arquivo para a janela");
        abrir.addActionListener(evento -> escolheRoteiro());
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        direita.setOpaque(false);
        direita.add(caixaComparar);
        direita.add(Box.createHorizontalStrut(18));
        direita.add(abrir);

        barra.add(textos, BorderLayout.CENTER);
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }

    private JComponent painelLateral() {
        listaPassos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPassos.setFont(Tema.fonteMonoespacada(13f, false));
        listaPassos.setCellRenderer(new RenderizadorDePasso());
        listaPassos.setFixedCellHeight(26);
        listaPassos.addListSelectionListener(evento -> {
            if (!atualizando && !evento.getValueIsAdjusting() && listaPassos.getSelectedIndex() >= 0) {
                pausa();
                simulacao.vaiPara(listaPassos.getSelectedIndex());
                atualiza();
            }
        });
        JScrollPane rolagemPassos = rolagem(listaPassos);

        tabelaBlocos.setRowHeight(24);
        tabelaBlocos.setShowVerticalLines(false);
        tabelaBlocos.setFocusable(false);
        tabelaBlocos.setRowSelectionAllowed(false);
        tabelaBlocos.getTableHeader().setReorderingAllowed(false);
        tabelaBlocos.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorDeBloco());
        DefaultTableCellRenderer aDireita = new DefaultTableCellRenderer();
        aDireita.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int coluna = 1; coluna < modeloBlocos.getColumnCount(); coluna++) {
            tabelaBlocos.getColumnModel().getColumn(coluna).setCellRenderer(aDireita);
        }
        tabelaBlocos.getColumnModel().getColumn(0).setPreferredWidth(110);
        JScrollPane rolagemBlocos = rolagem(tabelaBlocos);

        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                secao("Roteiro", "clique em um passo para ir até ele", rolagemPassos),
                secao("Blocos", "passe o mouse no mapa para ver detalhes", rolagemBlocos));
        divisao.setResizeWeight(0.55);
        divisao.setDividerSize(6);
        divisao.setBorder(BorderFactory.createEmptyBorder());
        divisao.setMinimumSize(new Dimension(240, 200));
        return divisao;
    }

    // O cartão do mapa ocupa a altura que sobra; os demais ficam com a altura de que precisam.
    private JComponent painelCentral() {
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        rotuloPasso.setFont(Tema.fonte(13f, true));
        rotuloPasso.setForeground(Tema.ACENTO);
        rotuloComando.setFont(Tema.fonteMonoespacada(22f, true));
        explicacao.setEditable(false);
        explicacao.setFocusable(false);
        explicacao.setLineWrap(true);
        explicacao.setWrapStyleWord(true);
        explicacao.setOpaque(false);
        explicacao.setFont(Tema.fonte(14f, false));
        explicacao.setForeground(Tema.TEXTO);
        explicacao.setRows(2);
        mensagemErro.setFont(Tema.fonte(13.5f, true));
        mensagemErro.setForeground(Tema.ERRO);
        mensagemErro.setBackground(Tema.ERRO_FUNDO);
        mensagemErro.setOpaque(true);
        mensagemErro.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JPanel passo = new JPanel(new BorderLayout(0, 6));
        passo.setOpaque(false);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 2));
        cabecalho.setOpaque(false);
        cabecalho.add(rotuloPasso, BorderLayout.NORTH);
        cabecalho.add(rotuloComando, BorderLayout.CENTER);
        passo.add(cabecalho, BorderLayout.NORTH);
        passo.add(explicacao, BorderLayout.CENTER);
        passo.add(mensagemErro, BorderLayout.SOUTH);

        areaDoMapa.setOpaque(false);
        areaDoMapa.add(mapa, "um");
        areaDoMapa.add(painelComparacao, "comparacao");
        JPanel mapaComLegenda = new JPanel(new BorderLayout(0, 8));
        mapaComLegenda.setOpaque(false);
        mapaComLegenda.add(tituloDoMapa, BorderLayout.NORTH);
        mapaComLegenda.add(areaDoMapa, BorderLayout.CENTER);
        mapaComLegenda.add(legenda(), BorderLayout.SOUTH);

        estatisticas.setOpaque(false);
        estatisticas.add(cartaoDeEstatistica("Ocupado", ocupado));
        estatisticas.add(cartaoDeEstatistica("Livre", livre));
        estatisticas.add(cartaoDeEstatistica("Buracos", buracos));
        estatisticas.add(cartaoDeEstatistica("Maior buraco", maiorBuraco));
        estatisticas.add(cartaoDeEstatistica("Uso efetivo", usoEfetivo));

        GridBagConstraints posicao = new GridBagConstraints();
        posicao.gridx = 0;
        posicao.fill = GridBagConstraints.BOTH;
        posicao.weightx = 1;
        posicao.insets = new Insets(0, 0, 12, 0);
        centro.add(cartao(passo), posicao);
        posicao.weighty = 1;
        centro.add(cartao(mapaComLegenda), posicao);
        posicao.weighty = 0;
        posicao.insets = new Insets(0, 0, 0, 0);
        centro.add(estatisticas, posicao);
        return centro;
    }

    private JComponent legenda() {
        // Grade de duas linhas, para a legenda inteira caber mesmo com a janela estreita.
        JPanel legenda = new JPanel(new GridLayout(2, 4, 12, 6));
        legenda.setOpaque(false);
        legenda.add(itemDaLegenda(Amostra.Tipo.ALOCADO, "bloco alocado"));
        legenda.add(itemDaLegenda(Amostra.Tipo.BURACO, "buraco"));
        legenda.add(itemDaLegenda(Amostra.Tipo.EXAMINADO, "examinado"));
        legenda.add(itemDaLegenda(Amostra.Tipo.ESCOLHIDO, "escolhido"));
        legenda.add(itemDaLegenda(Amostra.Tipo.LIBERADO, "liberado / unido"));
        legenda.add(itemDaLegenda(Amostra.Tipo.MOVIDO, "movido pelo defrag"));
        legenda.add(itemDaLegenda(Amostra.Tipo.PONTEIRO, "ponteiro do Next Fit"));
        return legenda;
    }

    private static JLabel itemDaLegenda(Amostra.Tipo tipo, String texto) {
        JLabel item = new JLabel(texto, new Amostra(tipo), SwingConstants.LEFT);
        item.setIconTextGap(6);
        item.setFont(Tema.fonte(12f, false));
        item.setForeground(Tema.TEXTO_SUAVE);
        return item;
    }

    private JComponent barraDeControles() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        botaoReiniciar.setToolTipText("Volta ao estado anterior ao primeiro comando (Home)");
        botaoVoltar.setToolTipText("Desfaz o último passo (←)");
        botaoAvancar.setToolTipText("Executa o próximo comando (→)");
        botaoReproduzir.setToolTipText("Avança sozinho a cada intervalo; para no fim do roteiro (Espaço)");
        botaoReiniciar.addActionListener(evento -> manual(simulacao::reinicia));
        botaoVoltar.addActionListener(evento -> manual(simulacao::volta));
        botaoAvancar.addActionListener(evento -> manual(simulacao::avanca));
        botaoReproduzir.addActionListener(evento -> alternaReproducao());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(botaoReiniciar);
        botoes.add(botaoVoltar);
        botoes.add(botaoAvancar);
        botoes.add(Box.createHorizontalStrut(12));
        botoes.add(botaoReproduzir);
        JLabel rotuloIntervalo = new JLabel("a cada");
        rotuloIntervalo.setForeground(Tema.TEXTO_SUAVE);
        botoes.add(rotuloIntervalo);
        campoIntervalo.setFont(Tema.fonte(14f, false));
        campoIntervalo.setHorizontalAlignment(SwingConstants.CENTER);
        campoIntervalo.setToolTipText("Segundos entre os passos; aceita decimais, como 0,5");
        campoIntervalo.setBorder(bordaDoIntervalo(true));
        campoIntervalo.getDocument().addDocumentListener(new AoMudarIntervalo());
        botoes.add(campoIntervalo);
        JLabel segundos = new JLabel("segundos");
        segundos.setForeground(Tema.TEXTO_SUAVE);
        botoes.add(segundos);
        botoes.add(Box.createHorizontalStrut(12));
        caixaAnimacoes.setOpaque(false);
        caixaAnimacoes.setFocusable(false);
        caixaAnimacoes.setForeground(Tema.TEXTO_SUAVE);
        caixaAnimacoes.setToolTipText("Anima a passagem de um passo para o seguinte (blocos deslizando no defrag)");
        caixaAnimacoes.addActionListener(evento -> mostraNoMapa(false));
        botoes.add(caixaAnimacoes);

        JLabel atalhos = new JLabel("Atalhos:  →  ←  Espaço  Home");
        atalhos.setToolTipText("→ avançar · ← voltar · Espaço reproduzir/pausar · Home reiniciar");
        atalhos.setFont(Tema.fonte(12f, false));
        atalhos.setForeground(Tema.TEXTO_SUAVE);

        barra.add(botoes, BorderLayout.WEST);
        barra.add(atalhos, BorderLayout.EAST);
        return barra;
    }

    // ---- comportamento ----

    // Soltar um arquivo em qualquer ponto da janela o carrega. Lista, tabela e texto da explicação têm
    // receptores próprios que recusariam o arquivo, então recebem o mesmo; o campo do intervalo fica com o seu.
    private void configuraSoltura() {
        ReceptorDeRoteiro receptor = new ReceptorDeRoteiro(this::carrega);
        setTransferHandler(receptor);
        trocaReceptores(this, receptor);
    }

    private void trocaReceptores(Container conteiner, ReceptorDeRoteiro receptor) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JComponent componente && componente.getTransferHandler() != null
                    && componente != campoIntervalo) {
                componente.setTransferHandler(receptor);
            }
            if (filho instanceof Container filhoConteiner) {
                trocaReceptores(filhoConteiner, receptor);
            }
        }
    }

    private void escolheRoteiro() {
        Path pastaDosRoteiros = Path.of("roteiros");
        JFileChooser seletor = new JFileChooser(Files.isDirectory(pastaDosRoteiros)
                ? pastaDosRoteiros.toAbsolutePath().toFile() : Path.of("").toAbsolutePath().toFile());
        seletor.setDialogTitle("Abrir roteiro");
        seletor.setFileFilter(new FileNameExtensionFilter("Roteiros (.cmd, .txt)", "cmd", "txt"));
        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            carrega(seletor.getSelectedFile().toPath());
        }
    }

    // Avançar, voltar e reiniciar pelo usuário pausam a reprodução automática.
    private void manual(Runnable acao) {
        pausa();
        acao.run();
        atualiza();
    }

    private void alternaReproducao() {
        if (temporizador.isRunning()) {
            pausa();
            return;
        }
        OptionalInt intervalo = Intervalo.emMilissegundos(campoIntervalo.getText());
        if (intervalo.isEmpty() || !simulacao.podeAvancar()) {
            return;
        }
        temporizador.setInitialDelay(intervalo.getAsInt());
        temporizador.setDelay(intervalo.getAsInt());
        temporizador.start();
        atualiza();
    }

    private void passoAutomatico() {
        simulacao.avanca();
        if (!simulacao.podeAvancar()) {
            pausa();
        }
        atualiza();
    }

    private void pausa() {
        if (temporizador.isRunning()) {
            temporizador.stop();
            atualiza();
        }
    }

    private void atualiza() {
        atualizando = true;
        int passo = simulacao.passoAtual();
        rotuloPasso.setText("PASSO " + passo + " DE " + simulacao.totalPassos());
        String comando = simulacao.comandoAtual();
        rotuloComando.setText(comando == null ? "Antes do primeiro comando" : comando);
        if (simulacao.totalPassos() == 0) {
            explicacao.setText("Abra um roteiro: um arquivo de texto com um comando por linha (init, alloc, freeid, "
                    + "freeaddr, defrag).");
        } else if (comando == null) {
            explicacao.setText("Memória ainda vazia. Use Avançar (→) ou Reproduzir para executar o roteiro.");
        } else if (comparacao != null && comando.toLowerCase(Locale.ROOT).startsWith("alloc")) {
            explicacao.setText("Cada mapa executa este alloc com um algoritmo diferente, no lugar do escrito no "
                    + "roteiro: compare onde cada um colocou o bloco.");
        } else {
            explicacao.setText(DescricaoPasso.descreve(comando, simulacao.execucaoAtual(),
                    simulacao.memoriaAntesDoPasso(), simulacao.memoria()));
        }
        // No modo comparação, cada algoritmo mostra a própria falha no título do seu mapa.
        mensagemErro.setVisible(comparacao == null && simulacao.passoAtualFalhou());
        mensagemErro.setText(simulacao.passoAtualFalhou() ? simulacao.execucaoAtual().saida() : "");

        Memoria memoria = simulacao.memoria();
        if (passo != passoNoMapa) {
            mostraNoMapa(caixaAnimacoes.isSelected() && passo == passoNoMapa + 1);
        }
        modeloBlocos.mostra(memoria);
        boolean inicializada = memoria.tamanho() > 0;
        ocupado.setText(inicializada ? memoria.ocupado() + " B" : "—");
        livre.setText(inicializada ? memoria.livre() + " B" : "—");
        buracos.setText(inicializada ? String.valueOf(memoria.quantidadeBuracos()) : "—");
        maiorBuraco.setText(inicializada ? memoria.maiorBuraco() + " B" : "—");
        usoEfetivo.setText(inicializada ? String.format(Locale.ROOT, "%.2f%%", memoria.usoEfetivo()) : "—");

        if (modeloPassos.size() > passo) {
            listaPassos.setSelectedIndex(passo);
            listaPassos.ensureIndexIsVisible(passo);
        }
        listaPassos.repaint();
        botaoReiniciar.setEnabled(simulacao.podeVoltar());
        botaoVoltar.setEnabled(simulacao.podeVoltar());
        botaoAvancar.setEnabled(simulacao.podeAvancar());
        botaoReproduzir.setEnabled(temporizador.isRunning() || simulacao.podeAvancar());
        botaoReproduzir.setText(temporizador.isRunning() ? "❚❚ Pausar" : "▶ Reproduzir");
        atualizando = false;
    }

    // Voltar, reiniciar e saltos pela lista mostram o estado na hora; a animação nunca altera o estado.
    private void mostraNoMapa(boolean animar) {
        mapa.mostra(simulacao.memoria(), simulacao.comandoAtual(), simulacao.execucaoAtual(), simulacao.usaNextFit(),
                animar ? simulacao.memoriaAntesDoPasso() : null);
        if (comparacao != null) {
            comparacao.vaiPara(simulacao.passoAtual());
            painelComparacao.mostra(comparacao, animar);
        }
        passoNoMapa = simulacao.passoAtual();
    }

    // As estatísticas do roteiro original dão lugar ao resumo de cada algoritmo, ao lado de cada mapa.
    private void alternaComparacao() {
        boolean comparando = caixaComparar.isSelected();
        comparacao = comparando ? new SimulacaoComparativa(linhasDoRoteiro) : null;
        cartoesDoMapa.show(areaDoMapa, comparando ? "comparacao" : "um");
        tituloDoMapa.setText(comparando ? "Mapa da memória com cada algoritmo" : "Mapa da memória");
        estatisticas.setVisible(!comparando);
        mostraNoMapa(false);
        atualiza();
        revalidate();
    }

    // Os atalhos valem na janela inteira. Lista, tabela, rolagens e divisores têm ações próprias para setas,
    // espaço e Home e as consumiriam antes; o campo do intervalo continua usando as setas para editar o texto.
    private void configuraAtalhos() {
        atalho(KeyEvent.VK_RIGHT, "avancar", () -> manual(simulacao::avanca));
        atalho(KeyEvent.VK_LEFT, "voltar", () -> manual(simulacao::volta));
        atalho(KeyEvent.VK_SPACE, "reproduzir", this::alternaReproducao);
        atalho(KeyEvent.VK_HOME, "reiniciar", () -> manual(simulacao::reinicia));
        liberaTeclasDosDescendentes(this);
    }

    private static void liberaTeclasDosDescendentes(Container conteiner) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JTextComponent) {
                continue;
            }
            if (filho instanceof JComponent componente) {
                liberaTeclas(componente.getInputMap(JComponent.WHEN_FOCUSED));
                liberaTeclas(componente.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT));
            }
            if (filho instanceof Container filhoConteiner) {
                liberaTeclasDosDescendentes(filhoConteiner);
            }
        }
    }

    private void atalho(int tecla, String nome, Runnable acao) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), nome);
        getActionMap().put(nome, new Acao(acao));
    }

    private static void liberaTeclas(InputMap mapa) {
        for (int tecla : new int[] {KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_SPACE, KeyEvent.VK_HOME}) {
            mapa.put(KeyStroke.getKeyStroke(tecla, 0), "nenhuma");
        }
    }

    // ---- peças visuais ----

    private static JScrollPane rolagem(JComponent conteudo) {
        JScrollPane rolagem = new JScrollPane(conteudo);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        return rolagem;
    }

    private static JComponent secao(String titulo, String dica, JComponent conteudo) {
        JPanel secao = new JPanel(new BorderLayout(0, 6));
        secao.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 6));
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.add(titulo(titulo), BorderLayout.WEST);
        JLabel textoDica = new JLabel(dica);
        textoDica.setFont(Tema.fonte(11.5f, false));
        textoDica.setForeground(Tema.TEXTO_SUAVE);
        cabecalho.add(textoDica, BorderLayout.SOUTH);
        secao.add(cabecalho, BorderLayout.NORTH);
        secao.add(conteudo, BorderLayout.CENTER);
        return secao;
    }

    private static JLabel titulo(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(Tema.fonte(15f, true));
        return titulo;
    }

    private static JPanel cartao(JComponent conteudo) {
        JPanel cartao = new JPanel(new BorderLayout());
        cartao.setBackground(Tema.SUPERFICIE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA), BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        cartao.add(conteudo, BorderLayout.CENTER);
        return cartao;
    }

    private static JLabel valorDeEstatistica() {
        JLabel valor = new JLabel("—");
        valor.setFont(Tema.fonte(22f, true));
        return valor;
    }

    private static JPanel cartaoDeEstatistica(String nome, JLabel valor) {
        JPanel conteudo = new JPanel(new BorderLayout(0, 2));
        conteudo.setOpaque(false);
        JLabel rotulo = new JLabel(nome.toUpperCase(Locale.ROOT));
        rotulo.setFont(Tema.fonte(11.5f, true));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        conteudo.add(rotulo, BorderLayout.NORTH);
        conteudo.add(valor, BorderLayout.CENTER);
        return cartao(conteudo);
    }

    private static javax.swing.border.Border bordaDoIntervalo(boolean valido) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(valido ? Tema.BORDA : Tema.ERRO, valido ? 1 : 2),
                BorderFactory.createEmptyBorder(5, 6, 5, 6));
    }

    private final class AoMudarIntervalo implements DocumentListener {
        private void verifica() {
            OptionalInt intervalo = Intervalo.emMilissegundos(campoIntervalo.getText());
            campoIntervalo.setBorder(bordaDoIntervalo(intervalo.isPresent()));
            if (intervalo.isPresent()) {
                temporizador.setDelay(intervalo.getAsInt());
            }
        }

        @Override
        public void insertUpdate(DocumentEvent evento) {
            verifica();
        }

        @Override
        public void removeUpdate(DocumentEvent evento) {
            verifica();
        }

        @Override
        public void changedUpdate(DocumentEvent evento) {
            verifica();
        }
    }

    private static final class Acao extends AbstractAction {
        private final transient Runnable acao;

        Acao(Runnable acao) {
            this.acao = acao;
        }

        @Override
        public void actionPerformed(ActionEvent evento) {
            acao.run();
        }
    }

    // Passo atual destacado; passos ainda não executados em cinza.
    private final class RenderizadorDePasso extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean selecionado, boolean comFoco) {
            super.getListCellRendererComponent(lista, valor, indice, selecionado, false);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            boolean atual = indice == simulacao.passoAtual();
            setBackground(atual ? Tema.ACENTO_CLARO : Tema.SUPERFICIE);
            setForeground(indice > simulacao.passoAtual() ? Tema.TEXTO_SUAVE : Tema.TEXTO);
            setFont(Tema.fonteMonoespacada(13f, atual));
            if (atual) {
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, Tema.ACENTO),
                        BorderFactory.createEmptyBorder(0, 6, 0, 10)));
            }
            return this;
        }
    }

    private static final class RenderizadorDeBloco extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                boolean comFoco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, "", false, false, linha, coluna);
            Bloco bloco = (Bloco) valor;
            if (bloco.estaLivre()) {
                setIcon(new Amostra(Amostra.Tipo.BURACO));
                setText("buraco");
                setForeground(Tema.TEXTO_SUAVE);
            } else {
                setIcon(new Amostra(Amostra.Tipo.ALOCADO, Tema.corDoBloco(bloco.id())));
                setText("id=" + bloco.id());
                setForeground(Tema.TEXTO);
            }
            setIconTextGap(8);
            return this;
        }
    }

    private static final class ModeloBlocos extends AbstractTableModel {
        private static final String[] COLUNAS = {"Bloco", "Início", "Fim", "Tamanho"};
        private transient List<Bloco> blocos = List.of();

        void mostra(Memoria memoria) {
            blocos = List.copyOf(memoria.blocos());
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return blocos.size();
        }

        @Override
        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int coluna) {
            return COLUNAS[coluna];
        }

        @Override
        public Object getValueAt(int linha, int coluna) {
            Bloco bloco = blocos.get(linha);
            return switch (coluna) {
                case 0 -> bloco;
                case 1 -> "@" + bloco.inicio();
                case 2 -> "@" + (bloco.inicio() + bloco.tamanho() - 1);
                default -> bloco.tamanho() + " B";
            };
        }
    }
}
