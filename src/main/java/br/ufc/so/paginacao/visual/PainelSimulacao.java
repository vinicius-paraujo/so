package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.entrada.ErroDeEntrada;
import br.ufc.so.paginacao.entrada.LeitorTrace;
import br.ufc.so.paginacao.nucleo.Passo;
import br.ufc.so.paginacao.nucleo.Referencia;
import br.ufc.so.paginacao.nucleo.Simulador;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.InputMap;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

// Tela da simulação: configuração no topo; tabela frames × referências e legenda no centro; passo atual,
// explicação e métricas à direita; controles embaixo. Tudo o que é exibido vem dos passos do Simulador.
@SuppressWarnings("serial")
public final class PainelSimulacao extends JPanel {

    // Valor de --algo e o nome mostrado na lista
    record OpcaoAlgoritmo(String valor, String rotulo) {
        @Override
        public String toString() {
            return rotulo;
        }
    }

    static final List<OpcaoAlgoritmo> ALGORITMOS = List.of(
            new OpcaoAlgoritmo("fifo", "FIFO"),
            new OpcaoAlgoritmo("lru", "LRU"),
            new OpcaoAlgoritmo("opt", "Ótimo (OPT)"),
            new OpcaoAlgoritmo("clock", "Segunda Chance (Clock)"),
            new OpcaoAlgoritmo("nru", "NRU"),
            new OpcaoAlgoritmo("lfu", "LFU"),
            new OpcaoAlgoritmo("mfu", "MFU"));

    private static final int MAXIMO_FRAMES = 64;

    private List<Referencia> referencias;
    private SimulacaoPassoAPasso simulacao;

    private final JComboBox<OpcaoAlgoritmo> listaAlgoritmos = new JComboBox<>(ALGORITMOS.toArray(OpcaoAlgoritmo[]::new));
    private final JSpinner campoFrames = new JSpinner(new SpinnerNumberModel(3, 1, MAXIMO_FRAMES, 1));
    private final JLabel rotuloArquivo =
            new JLabel("Nenhum traço carregado: abra um ou arraste um arquivo .trace para a janela");
    private final TabelaPassos tabela = new TabelaPassos();
    private final JLabel rotuloPasso = new JLabel();
    private final JTextArea explicacao = new JTextArea();
    private final JLabel metricaReferencias = valorDeMetrica();
    private final JLabel metricaFaltas = valorDeMetrica();
    private final JLabel metricaTaxa = valorDeMetrica();
    private final JLabel metricaEviccoes = valorDeMetrica();
    private final JLabel metricaEscritas = valorDeMetrica();
    private final Botao botaoReiniciar = new Botao("⟲ Reiniciar", false);
    private final Botao botaoVoltar = new Botao("◀ Voltar", false);
    private final Botao botaoReproduzir = new Botao("▶ Reproduzir", false);
    private final Botao botaoAvancar = new Botao("Avançar ▶", true);
    private final Botao botaoFim = new Botao("Ir ao fim ⏭", false);
    private final JSlider velocidade = new JSlider(1, 10, 5);
    private final JCheckBox caixaAnimacoes = new JCheckBox("Animações", true);
    private final Timer temporizador = new Timer(600, evento -> passoAutomatico());
    private Consumer<String> avisaErro = mensagem -> JOptionPane.showMessageDialog(this, mensagem,
            "Arquivo .trace inválido", JOptionPane.ERROR_MESSAGE);

    public PainelSimulacao() {
        super(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(barraSuperior(), BorderLayout.NORTH);
        add(areaCentral(), BorderLayout.CENTER);
        add(barraDeControles(), BorderLayout.SOUTH);
        configuraAtalhos();
        configuraSoltura();
        // Os demais componentes não recebem foco; sem um dono de foco dentro da tela, o foco ficaria
        // na própria janela e as teclas não chegariam aos atalhos
        setFocusable(true);
        tabela.aoEscolherPasso(posicao -> {
            requestFocusInWindow();
            mova(() -> simulacao.irPara(posicao));
        });
        atualiza();
    }

    // ---- operações (usadas pelos botões, pelos atalhos e pelos testes) ----

    public void carrega(Path caminho) throws ErroDeEntrada {
        referencias = LeitorTrace.le(caminho);
        rotuloArquivo.setText(caminho.getFileName() + "  ·  " + referencias.size()
                + (referencias.size() == 1 ? " referência" : " referências"));
        resimula(0);
    }

    public void defineAlgoritmo(String valor) {
        for (OpcaoAlgoritmo opcao : ALGORITMOS) {
            if (opcao.valor().equals(valor)) {
                listaAlgoritmos.setSelectedItem(opcao);
                return;
            }
        }
        throw new IllegalArgumentException("Algoritmo desconhecido: " + valor);
    }

    public void defineFrames(int frames) {
        campoFrames.setValue(Math.max(1, Math.min(MAXIMO_FRAMES, frames)));
    }

    void avanca() {
        mova(() -> simulacao.avanca());
    }

    void volta() {
        mova(() -> simulacao.volta());
    }

    void reinicia() {
        mova(() -> simulacao.reinicia());
    }

    void vaiParaOFim() {
        mova(() -> simulacao.vaiParaOFim());
    }

    void alternaReproducao() {
        if (simulacao == null) {
            return;
        }
        if (temporizador.isRunning()) {
            pausa();
        } else {
            if (simulacao.noFim()) {
                simulacao.reinicia();
            }
            temporizador.setDelay(atrasoDoPasso());
            temporizador.start();
            atualiza();
        }
    }

    boolean reproduzindo() {
        return temporizador.isRunning();
    }

    SimulacaoPassoAPasso simulacao() {
        return simulacao;
    }

    void defineAnimacoes(boolean ligadas) {
        caixaAnimacoes.setSelected(ligadas);
    }

    TabelaPassos tabela() {
        return tabela;
    }

    String textoDaExplicacao() {
        return explicacao.getText();
    }

    String textoDoPasso() {
        return rotuloPasso.getText();
    }

    private void mova(Runnable movimento) {
        if (simulacao == null) {
            return;
        }
        pausa();
        int antes = simulacao.posicao();
        movimento.run();
        tabela.defineDuracaoAnimacao(TabelaPassos.DURACAO_ANIMACAO_MS);
        anima(antes);
        atualiza();
    }

    // Só a ida para o passo seguinte é animada; qualquer outro movimento mostra o estado final na hora.
    private void anima(int posicaoAnterior) {
        if (simulacao.posicao() == posicaoAnterior + 1) {
            tabela.animaPassoAtual();
        } else {
            tabela.interrompeAnimacao();
        }
    }

    private void pausa() {
        temporizador.stop();
        botaoReproduzir.setText("▶ Reproduzir");
    }

    private void passoAutomatico() {
        if (simulacao == null || simulacao.noFim()) {
            pausa();
            atualiza();
            return;
        }
        int antes = simulacao.posicao();
        simulacao.avanca();
        // A transição termina antes do passo seguinte da reprodução
        tabela.defineDuracaoAnimacao(atrasoDoPasso() * 4 / 5);
        anima(antes);
        atualiza();
    }

    // Mesmo traço com outro algoritmo ou número de frames: refaz a simulação e mantém o passo mostrado.
    private void resimula(int posicao) {
        if (referencias == null) {
            return;
        }
        OpcaoAlgoritmo algoritmo = (OpcaoAlgoritmo) listaAlgoritmos.getSelectedItem();
        int frames = (Integer) campoFrames.getValue();
        simulacao = new SimulacaoPassoAPasso(Simulador.simula(algoritmo.valor(), frames, referencias));
        simulacao.irPara(posicao);
        tabela.mostra(simulacao);
        atualiza();
    }

    private int atrasoDoPasso() {
        // Velocidade 1 = 1,5 s por passo; 10 = 0,15 s por passo
        return 1650 - 150 * velocidade.getValue();
    }

    private void atualiza() {
        boolean carregado = simulacao != null;
        botaoReiniciar.setEnabled(carregado && !simulacao.noInicio());
        botaoVoltar.setEnabled(carregado && !simulacao.noInicio());
        botaoAvancar.setEnabled(carregado && !simulacao.noFim());
        botaoFim.setEnabled(carregado && !simulacao.noFim());
        botaoReproduzir.setEnabled(carregado);
        botaoReproduzir.setText(temporizador.isRunning() ? "⏸ Pausar" : "▶ Reproduzir");

        if (!carregado) {
            rotuloPasso.setText("Nenhum traço carregado");
            explicacao.setText("Abra um arquivo .trace (ou arraste-o para a janela) para começar. Depois escolha "
                    + "o algoritmo e o número de frames no topo da janela.");
            for (JLabel metrica : List.of(metricaReferencias, metricaFaltas, metricaTaxa, metricaEviccoes,
                    metricaEscritas)) {
                metrica.setText("—");
            }
            tabela.repaint();
            return;
        }

        Passo passo = simulacao.passoAtual();
        if (passo == null) {
            rotuloPasso.setText("Antes da primeira referência");
            explicacao.setText("Todos os frames estão vazios. Use Avançar (→) para processar uma referência, "
                    + "Reproduzir (espaço) para avançar sozinho ou Ir ao fim (End) para executar tudo.");
        } else {
            rotuloPasso.setText("Passo " + passo.numero() + " de " + simulacao.total() + "  ·  "
                    + (passo.referencia().escrita() ? "escrita" : "leitura") + " da página "
                    + passo.referencia().pagina());
            explicacao.setText(DescricaoPasso.descreve(simulacao.resultado(), passo));
        }
        explicacao.setCaretPosition(0);

        metricaReferencias.setText(simulacao.posicao() + " / " + simulacao.total());
        metricaFaltas.setText(String.valueOf(simulacao.faltas()));
        metricaTaxa.setText(String.format(Locale.ROOT, "%.2f%%", simulacao.taxaDeFaltas()));
        metricaEviccoes.setText(String.valueOf(simulacao.eviccoes()));
        metricaEscritas.setText(String.valueOf(simulacao.escritasEmDisco()));

        tabela.repaint();
        // Depois do layout, para que a largura das colunas já esteja calculada
        SwingUtilities.invokeLater(tabela::mostraPassoAtual);
    }

    private void escolheTraco() {
        JFileChooser seletor = new JFileChooser(Files.isDirectory(Path.of("traces")) ? Path.of("traces").toFile() : null);
        seletor.setDialogTitle("Abrir arquivo de referências");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos de referências (*.trace)", "trace"));
        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            abre(seletor.getSelectedFile().toPath());
        }
    }

    // Caminho comum do seletor de arquivo e do arquivo arrastado: erros viram um aviso na tela.
    void abre(Path caminho) {
        pausa();
        try {
            carrega(caminho);
        } catch (ErroDeEntrada erro) {
            avisaErro.accept(erro.getMessage());
        }
    }

    void defineAvisoDeErro(Consumer<String> aviso) {
        avisaErro = aviso;
    }

    // Soltar um arquivo em qualquer ponto da janela o abre. Componentes que já trazem um receptor próprio
    // (como a área de texto, que aceita texto colado) passam a usar este, senão recusariam o arquivo.
    private void configuraSoltura() {
        ReceptorDeTraco receptor = new ReceptorDeTraco(this::abre);
        setTransferHandler(receptor);
        trocaReceptores(this, receptor);
    }

    private static void trocaReceptores(Container conteiner, ReceptorDeTraco receptor) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JComponent componente && componente.getTransferHandler() != null) {
                componente.setTransferHandler(receptor);
            }
            if (filho instanceof Container filhoConteiner) {
                trocaReceptores(filhoConteiner, receptor);
            }
        }
    }

    // ---- montagem da tela ----

    private JComponent barraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setBackground(Tema.BARRA_SUPERIOR);
        barra.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel titulo = new JLabel("Simulador de Paginação");
        titulo.setFont(Tema.fonte(18f, true));
        titulo.setForeground(Color.WHITE);
        rotuloArquivo.setFont(Tema.fonte(13f, false));
        rotuloArquivo.setForeground(new Color(0xCBD5E1));
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(rotuloArquivo);

        // Lista e campo sem foco: setas e espaço ficam sempre com os atalhos da simulação
        listaAlgoritmos.setFocusable(false);
        listaAlgoritmos.setToolTipText("Algoritmo de substituição de páginas");
        listaAlgoritmos.addActionListener(evento -> {
            pausa();
            resimula(simulacao == null ? 0 : simulacao.posicao());
        });
        ((JSpinner.DefaultEditor) campoFrames.getEditor()).getTextField().setFocusable(false);
        ((JSpinner.DefaultEditor) campoFrames.getEditor()).getTextField().setColumns(3);
        campoFrames.setToolTipText("Número de frames da memória física");
        campoFrames.addChangeListener(evento -> {
            pausa();
            resimula(simulacao == null ? 0 : simulacao.posicao());
        });
        Botao abrir = new Botao("Abrir traço…", true);
        abrir.setToolTipText("Escolhe um arquivo .trace; também dá para arrastar o arquivo para a janela");
        abrir.addActionListener(evento -> escolheTraco());

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        direita.setOpaque(false);
        direita.add(rotuloDaBarra("Algoritmo"));
        direita.add(listaAlgoritmos);
        direita.add(Box.createHorizontalStrut(10));
        direita.add(rotuloDaBarra("Frames"));
        direita.add(campoFrames);
        direita.add(Box.createHorizontalStrut(10));
        direita.add(abrir);

        barra.add(textos, BorderLayout.WEST);
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }

    private JComponent areaCentral() {
        JPanel area = new JPanel(new BorderLayout(16, 0));
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        // Redesenha a tabela inteira ao rolar (em vez de copiar pixels), por causa dos rótulos fixos
        rolagem.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        JPanel cartaoTabela = cartao("Frames × referências");
        cartaoTabela.add(rolagem, BorderLayout.CENTER);
        cartaoTabela.add(new Legenda(), BorderLayout.SOUTH);

        JPanel lateral = new JPanel(new BorderLayout(0, 16));
        lateral.setOpaque(false);
        lateral.setPreferredSize(new Dimension(360, 0));

        JPanel cartaoPasso = cartao("Passo atual");
        rotuloPasso.setFont(Tema.fonte(14f, true));
        explicacao.setEditable(false);
        explicacao.setFocusable(false);
        explicacao.setLineWrap(true);
        explicacao.setWrapStyleWord(true);
        explicacao.setFont(Tema.fonte(14f, false));
        explicacao.setForeground(Tema.TEXTO);
        explicacao.setBackground(Tema.SUPERFICIE);
        explicacao.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JScrollPane rolagemExplicacao = new JScrollPane(explicacao);
        rolagemExplicacao.setBorder(BorderFactory.createEmptyBorder());
        JPanel conteudoPasso = new JPanel(new BorderLayout());
        conteudoPasso.setOpaque(false);
        conteudoPasso.add(rotuloPasso, BorderLayout.NORTH);
        conteudoPasso.add(rolagemExplicacao, BorderLayout.CENTER);
        cartaoPasso.add(conteudoPasso, BorderLayout.CENTER);

        JPanel cartaoMetricas = cartao("Métricas até aqui");
        JPanel grade = new JPanel(new GridLayout(0, 2, 12, 10));
        grade.setOpaque(false);
        grade.add(metrica("Referências", metricaReferencias));
        grade.add(metrica("Faltas de página", metricaFaltas));
        grade.add(metrica("Taxa de faltas", metricaTaxa));
        grade.add(metrica("Evicções", metricaEviccoes));
        grade.add(metrica("Escritas em disco", metricaEscritas));
        cartaoMetricas.add(grade, BorderLayout.CENTER);

        lateral.add(cartaoPasso, BorderLayout.CENTER);
        lateral.add(cartaoMetricas, BorderLayout.SOUTH);

        area.add(cartaoTabela, BorderLayout.CENTER);
        area.add(lateral, BorderLayout.EAST);
        return area;
    }

    private JComponent barraDeControles() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        botaoReiniciar.setToolTipText("Volta ao início (Home)");
        botaoReiniciar.addActionListener(evento -> reinicia());
        botaoVoltar.setToolTipText("Volta um passo (←)");
        botaoVoltar.addActionListener(evento -> volta());
        botaoReproduzir.setToolTipText("Avança sozinho, um passo por vez (espaço)");
        botaoReproduzir.addActionListener(evento -> alternaReproducao());
        botaoAvancar.setToolTipText("Avança um passo (→)");
        botaoAvancar.addActionListener(evento -> avanca());
        botaoFim.setToolTipText("Executa tudo de uma vez (End)");
        botaoFim.addActionListener(evento -> vaiParaOFim());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(botaoReiniciar);
        botoes.add(botaoVoltar);
        botoes.add(botaoReproduzir);
        botoes.add(botaoAvancar);
        botoes.add(botaoFim);

        velocidade.setFocusable(false);
        velocidade.setOpaque(false);
        velocidade.setPreferredSize(new Dimension(140, velocidade.getPreferredSize().height));
        velocidade.addChangeListener(evento -> temporizador.setDelay(atrasoDoPasso()));
        caixaAnimacoes.setFocusable(false);
        caixaAnimacoes.setOpaque(false);
        caixaAnimacoes.setFont(Tema.fonte(12.5f, false));
        caixaAnimacoes.setForeground(Tema.TEXTO);
        caixaAnimacoes.setToolTipText("Transição curta ao avançar um passo: a página que sai desce e a nova aparece");
        caixaAnimacoes.addItemListener(evento -> tabela.defineAnimacoes(caixaAnimacoes.isSelected()));
        JLabel atalhos = new JLabel("Atalhos: ← → espaço Home End");
        atalhos.setFont(Tema.fonte(12f, false));
        atalhos.setForeground(Tema.TEXTO_SUAVE);
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        direita.setOpaque(false);
        direita.add(rotuloSuave("Velocidade"));
        direita.add(velocidade);
        direita.add(Box.createHorizontalStrut(12));
        direita.add(caixaAnimacoes);
        direita.add(Box.createHorizontalStrut(12));
        direita.add(atalhos);

        barra.add(botoes, BorderLayout.WEST);
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }

    private void configuraAtalhos() {
        InputMap teclas = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        atalho(teclas, KeyEvent.VK_RIGHT, "avancar", this::avanca);
        atalho(teclas, KeyEvent.VK_LEFT, "voltar", this::volta);
        atalho(teclas, KeyEvent.VK_SPACE, "reproduzir", this::alternaReproducao);
        atalho(teclas, KeyEvent.VK_HOME, "reiniciar", this::reinicia);
        atalho(teclas, KeyEvent.VK_END, "fim", this::vaiParaOFim);
    }

    private void atalho(InputMap teclas, int tecla, String nome, Runnable acao) {
        teclas.put(KeyStroke.getKeyStroke(tecla, 0), nome);
        getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                acao.run();
            }
        });
    }

    private static JPanel cartao(String titulo) {
        JPanel cartao = new JPanel(new BorderLayout(0, 10));
        cartao.setBackground(Tema.SUPERFICIE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel rotulo = new JLabel(titulo.toUpperCase(Locale.ROOT));
        rotulo.setFont(Tema.fonte(11.5f, true));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        cartao.add(rotulo, BorderLayout.NORTH);
        return cartao;
    }

    private static JLabel valorDeMetrica() {
        JLabel valor = new JLabel("—");
        valor.setFont(Tema.fonte(20f, true));
        valor.setForeground(Tema.TEXTO);
        return valor;
    }

    private static JComponent metrica(String nome, JLabel valor) {
        JPanel painel = new JPanel(new BorderLayout(0, 2));
        painel.setOpaque(false);
        painel.add(rotuloSuave(nome), BorderLayout.NORTH);
        painel.add(valor, BorderLayout.CENTER);
        return painel;
    }

    private static JLabel rotuloSuave(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.fonte(12f, false));
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        return rotulo;
    }

    private static JLabel rotuloDaBarra(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.fonte(13f, true));
        rotulo.setForeground(new Color(0xCBD5E1));
        return rotulo;
    }
}
