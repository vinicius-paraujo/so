package br.ufc.so.paginacao.visual;

import br.ufc.so.paginacao.nucleo.EstadoFrame;
import br.ufc.so.paginacao.nucleo.Passo;
import br.ufc.so.paginacao.nucleo.Referencia;
import br.ufc.so.paginacao.nucleo.Resultado;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;
import javax.swing.JComponent;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.ToolTipManager;

// Tabela frames × passos, como nos livros: uma coluna por referência, uma linha por frame, e embaixo o
// resultado (falta ou acerto) e a página que saiu. Colunas já processadas mostram o estado dos frames
// após a referência; a coluna do passo atual fica destacada; as futuras mostram só a referência.
@SuppressWarnings("serial")
public final class TabelaPassos extends JComponent implements Scrollable {

    static final int MARGEM = 12;
    static final int LARGURA_ROTULOS = 92;
    static final int ALTURA_CABECALHO = 48;
    static final int ALTURA_FRAME = 40;
    static final int ALTURA_RODAPE = 30;

    // Modo compacto, usado na comparação para que as duas tabelas caibam inteiras na altura da janela
    static final int ALTURA_CABECALHO_COMPACTA = 38;
    static final int ALTURA_FRAME_COMPACTA = 30;
    static final int ALTURA_RODAPE_COMPACTA = 24;
    static final int LARGURA_MINIMA_COLUNA = 38;
    static final int LARGURA_MAXIMA_COLUNA = 72;

    // Linhas especiais na grade, além dos frames 0..n-1
    static final int LINHA_CABECALHO = -1;

    // Posição na grade: coluna = índice do passo (0 = primeira referência); linha = frame, cabeçalho
    // (-1), resultado (numeroFrames) ou página que saiu (numeroFrames + 1).
    record Celula(int coluna, int linha) {
    }

    // Transição ao avançar um passo: a página removida desce até a linha "Saiu", depois a nova página
    // aparece no frame; num acerto, a borda do frame acessado pulsa. Só a coluna recém-processada anima.
    static final int DURACAO_ANIMACAO_MS = 450;

    private int alturaCabecalho = ALTURA_CABECALHO;
    private int alturaFrame = ALTURA_FRAME;
    private int alturaRodape = ALTURA_RODAPE;
    private SimulacaoPassoAPasso simulacao;
    private IntConsumer aoEscolherPasso = posicao -> { };
    private boolean animacoes = true;
    private int duracaoAnimacao = DURACAO_ANIMACAO_MS;
    private int colunaAnimada = -1;
    private long inicioAnimacao;
    private double progresso = 1.0;
    private final Timer animador = new Timer(15, evento -> avancaAnimacao());

    public TabelaPassos() {
        setOpaque(true);
        setBackground(Tema.SUPERFICIE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ToolTipManager.sharedInstance().registerComponent(this);
        ToolTipManager.sharedInstance().setInitialDelay(150);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                Celula celula = celulaEm(evento.getX(), evento.getY());
                if (celula != null) {
                    // Clicar numa coluna leva ao estado após aquela referência
                    aoEscolherPasso.accept(celula.coluna() + 1);
                }
            }
        });
    }

    public void mostra(SimulacaoPassoAPasso novaSimulacao) {
        interrompeAnimacao();
        simulacao = novaSimulacao;
        revalidate();
        repaint();
    }

    // ---- animação ----

    public void defineAnimacoes(boolean ligadas) {
        animacoes = ligadas;
        if (!ligadas) {
            interrompeAnimacao();
        }
    }

    public boolean animacoesLigadas() {
        return animacoes;
    }

    // Na reprodução rápida, a transição encurta para terminar antes do passo seguinte.
    public void defineDuracaoAnimacao(int milissegundos) {
        duracaoAnimacao = Math.max(1, Math.min(DURACAO_ANIMACAO_MS, milissegundos));
    }

    // Anima a chegada ao passo atual. Chamado só quando se avança exatamente um passo.
    public void animaPassoAtual() {
        if (!animacoes || simulacao == null || simulacao.noInicio()) {
            interrompeAnimacao();
            return;
        }
        colunaAnimada = simulacao.posicao() - 1;
        progresso = 0.0;
        inicioAnimacao = System.nanoTime();
        animador.start();
        repaint();
    }

    // Mostra na hora o estado final. Todo movimento que não é "avançar um passo" (voltar, reiniciar,
    // saltar, ir ao fim) passa por aqui, então nunca exibe quadros intermediários.
    public void interrompeAnimacao() {
        animador.stop();
        colunaAnimada = -1;
        progresso = 1.0;
        repaint();
    }

    boolean animando() {
        return colunaAnimada >= 0;
    }

    double progresso() {
        return progresso;
    }

    // Para inspecionar um quadro intermediário: fixa o progresso e para o relógio da animação.
    void congelaAnimacao(double novoProgresso) {
        animador.stop();
        progresso = novoProgresso;
        repaint();
    }

    private void avancaAnimacao() {
        double decorrido = (System.nanoTime() - inicioAnimacao) / 1_000_000.0;
        progresso = Math.min(1.0, decorrido / duracaoAnimacao);
        if (progresso >= 1.0) {
            interrompeAnimacao();
        } else {
            repaint();
        }
    }

    private static double limita(double valor) {
        return Math.max(0.0, Math.min(1.0, valor));
    }

    // Desaceleração no fim do movimento (ease-out cúbico)
    private static double suaviza(double t) {
        return 1 - Math.pow(1 - t, 3);
    }

    private static void defineAlfa(Graphics2D g, double alfa) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) limita(alfa)));
    }

    public void defineCompacta(boolean compacta) {
        alturaCabecalho = compacta ? ALTURA_CABECALHO_COMPACTA : ALTURA_CABECALHO;
        alturaFrame = compacta ? ALTURA_FRAME_COMPACTA : ALTURA_FRAME;
        alturaRodape = compacta ? ALTURA_RODAPE_COMPACTA : ALTURA_RODAPE;
        revalidate();
        repaint();
    }

    public void aoEscolherPasso(IntConsumer acao) {
        aoEscolherPasso = acao;
    }

    // Rola a tabela para que a coluna do passo atual fique visível.
    public void mostraPassoAtual() {
        if (simulacao == null || simulacao.noInicio()) {
            scrollRectToVisible(new Rectangle(0, 0, 1, 1));
            return;
        }
        int coluna = simulacao.posicao() - 1;
        // Inclui à esquerda a largura dos rótulos fixos, para a coluna não ficar escondida sob eles
        int rotulos = MARGEM + LARGURA_ROTULOS;
        scrollRectToVisible(new Rectangle(xDaColuna(coluna) - rotulos - larguraColuna(), 0,
                rotulos + 3 * larguraColuna(), 1));
    }

    // ---- geometria ----

    private int numeroColunas() {
        return simulacao == null ? 0 : simulacao.total();
    }

    private int numeroFrames() {
        return simulacao == null ? 0 : simulacao.resultado().numeroFrames();
    }

    int larguraColuna() {
        int colunas = numeroColunas();
        if (colunas == 0) {
            return LARGURA_MINIMA_COLUNA;
        }
        int disponivel = getWidth() - MARGEM - LARGURA_ROTULOS - MARGEM;
        return Math.max(LARGURA_MINIMA_COLUNA, Math.min(LARGURA_MAXIMA_COLUNA, disponivel / colunas));
    }

    int xDaColuna(int coluna) {
        return MARGEM + LARGURA_ROTULOS + coluna * larguraColuna();
    }

    int yDaLinha(int linha) {
        int topoFrames = MARGEM + alturaCabecalho;
        if (linha == LINHA_CABECALHO) {
            return MARGEM;
        }
        if (linha <= numeroFrames()) {
            return topoFrames + linha * alturaFrame;
        }
        return topoFrames + numeroFrames() * alturaFrame + alturaRodape;
    }

    int alturaDaLinha(int linha) {
        if (linha == LINHA_CABECALHO) {
            return alturaCabecalho;
        }
        return linha < numeroFrames() ? alturaFrame : alturaRodape;
    }

    // Célula na posição do mouse, ou null fora da grade.
    Celula celulaEm(int x, int y) {
        int colunas = numeroColunas();
        if (colunas == 0 || x < xDaColuna(0) || x >= xDaColuna(colunas)) {
            return null;
        }
        // Os rótulos das linhas ficam fixos à esquerda da área visível, sobre as colunas roladas
        if (x < getVisibleRect().x + MARGEM + LARGURA_ROTULOS) {
            return null;
        }
        int coluna = (x - xDaColuna(0)) / larguraColuna();
        for (int linha = LINHA_CABECALHO; linha <= numeroFrames() + 1; linha++) {
            if (y >= yDaLinha(linha) && y < yDaLinha(linha) + alturaDaLinha(linha)) {
                return new Celula(coluna, linha);
            }
        }
        return null;
    }

    @Override
    public Dimension getPreferredSize() {
        int largura = MARGEM + LARGURA_ROTULOS + numeroColunas() * LARGURA_MINIMA_COLUNA + MARGEM;
        int altura = yDaLinha(numeroFrames() + 1) + alturaRodape + MARGEM;
        return new Dimension(largura, altura);
    }

    // ---- dica ao passar o mouse ----

    @Override
    public String getToolTipText(MouseEvent evento) {
        Celula celula = celulaEm(evento.getX(), evento.getY());
        return celula == null ? null : dica(celula);
    }

    String dica(Celula celula) {
        Passo passo = simulacao.resultado().passos().get(celula.coluna());
        int numero = passo.numero();
        boolean processado = numero <= simulacao.posicao();
        Referencia referencia = passo.referencia();

        if (celula.linha() == LINHA_CABECALHO) {
            return "<html><b>Passo " + numero + "</b><br>" + (referencia.escrita() ? "Escrita" : "Leitura")
                    + " da página " + referencia.pagina() + "<br>Clique para ir a este passo</html>";
        }
        if (!processado) {
            return "<html>Passo " + numero + " ainda não processado<br>Clique para ir a este passo</html>";
        }
        if (celula.linha() == numeroFrames()) {
            return "<html><b>Passo " + numero + ": " + (passo.acerto() ? "acerto" : "falta de página") + "</b><br>"
                    + (passo.acerto() ? "A página " + referencia.pagina() + " já estava no frame "
                    : "A página " + referencia.pagina() + " foi carregada no frame ") + passo.frame() + "</html>";
        }
        if (celula.linha() == numeroFrames() + 1) {
            if (passo.paginaRemovida() == null) {
                return "<html>Passo " + numero + ": nenhuma página saiu</html>";
            }
            return "<html><b>Passo " + numero + ": saiu a página " + passo.paginaRemovida() + "</b><br>"
                    + (passo.escreveuEmDisco() ? "Estava modificada (M = 1): escrita em disco"
                    : "Não estava modificada: sem escrita em disco") + "</html>";
        }
        EstadoFrame estado = passo.depois().get(celula.linha());
        if (estado.vazio()) {
            return "<html><b>Frame " + celula.linha() + "</b> · passo " + numero + "<br>Vazio</html>";
        }
        return "<html><b>Frame " + celula.linha() + "</b> · após o passo " + numero
                + "<br>Página: " + estado.pagina()
                + "<br>Carregada no passo: " + estado.cargaEm()
                + "<br>Último acesso: passo " + estado.ultimoAcesso()
                + "<br>Acessos desde a carga: " + estado.contadorAcessos()
                + "<br>R = " + (estado.bitR() ? 1 : 0) + " · M = " + (estado.bitM() ? 1 : 0) + "</html>";
    }

    // ---- desenho ----

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());

        if (numeroColunas() == 0) {
            g.setColor(Tema.TEXTO_SUAVE);
            g.setFont(Tema.fonte(14f, false));
            g.drawString("Abra um arquivo .trace ou arraste-o para a janela.", MARGEM + 8, MARGEM + 28);
            g.dispose();
            return;
        }

        int atual = simulacao.posicao() - 1;
        if (atual >= 0) {
            g.setColor(Tema.COLUNA_ATUAL);
            g.fillRect(xDaColuna(atual), MARGEM, larguraColuna(), yDaLinha(numeroFrames() + 1) + alturaRodape - MARGEM);
        }
        for (int coluna = 0; coluna < numeroColunas(); coluna++) {
            desenhaColuna(g, coluna, coluna < simulacao.posicao());
        }
        desenhaGrade(g);
        if (atual >= 0) {
            g.setColor(Tema.ACENTO);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(xDaColuna(atual), MARGEM, larguraColuna(), yDaLinha(numeroFrames() + 1) + alturaRodape - MARGEM);
        }
        desenhaRotulos(g);
        g.dispose();
    }

    // Desenhados por último e presos à borda esquerda da área visível, para seguirem legíveis ao rolar.
    private void desenhaRotulos(Graphics2D g) {
        int esquerda = getVisibleRect().x;
        int base = yDaLinha(numeroFrames() + 1) + alturaRodape;
        g.setColor(getBackground());
        g.fillRect(esquerda, 0, MARGEM + LARGURA_ROTULOS, base + MARGEM);
        g.setColor(Tema.BORDA);
        g.setStroke(new BasicStroke(1f));
        for (int linha = LINHA_CABECALHO; linha <= numeroFrames() + 1; linha++) {
            g.drawLine(esquerda + MARGEM, yDaLinha(linha), esquerda + MARGEM + LARGURA_ROTULOS, yDaLinha(linha));
        }
        g.drawLine(esquerda + MARGEM, base, esquerda + MARGEM + LARGURA_ROTULOS, base);
        g.drawLine(esquerda + MARGEM, MARGEM, esquerda + MARGEM, base);
        g.drawLine(esquerda + MARGEM + LARGURA_ROTULOS, MARGEM, esquerda + MARGEM + LARGURA_ROTULOS, base);

        g.setFont(Tema.fonte(12.5f, true));
        g.setColor(Tema.TEXTO_SUAVE);
        int x = esquerda + MARGEM + 6;
        centralizaVertical(g, "Referência", x, yDaLinha(LINHA_CABECALHO), alturaCabecalho);
        for (int frame = 0; frame < numeroFrames(); frame++) {
            centralizaVertical(g, "Frame " + frame, x, yDaLinha(frame), alturaFrame);
        }
        centralizaVertical(g, "Resultado", x, yDaLinha(numeroFrames()), alturaRodape);
        centralizaVertical(g, "Saiu", x, yDaLinha(numeroFrames() + 1), alturaRodape);
    }

    private void desenhaColuna(Graphics2D g, int coluna, boolean processado) {
        Passo passo = simulacao.resultado().passos().get(coluna);
        int x = xDaColuna(coluna);
        int largura = larguraColuna();

        // Cabeçalho: número do passo e a referência (página e tipo de acesso)
        int yCabecalho = yDaLinha(LINHA_CABECALHO);
        g.setFont(Tema.fonte(10.5f, false));
        g.setColor(processado ? Tema.TEXTO_SUAVE : Tema.TEXTO_FUTURO);
        centraliza(g, String.valueOf(passo.numero()), x, yCabecalho + 4, largura, 14);
        g.setFont(Tema.fonteMonoespacada(14f, true));
        g.setColor(processado ? Tema.TEXTO : Tema.TEXTO_FUTURO);
        String tipo = passo.referencia().escrita() ? "W" : "R";
        centraliza(g, passo.referencia().pagina() + tipo, x, yCabecalho + 20, largura, 24);
        if (!processado) {
            return;
        }

        // Fases da transição desta coluna (todas valem 1 fora da animação)
        double t = coluna == colunaAnimada ? progresso : 1.0;
        boolean houveRemocao = passo.paginaRemovida() != null;
        double saida = suaviza(limita(t / 0.5));
        double entrada = houveRemocao ? suaviza(limita((t - 0.35) / 0.65)) : suaviza(t);
        int ySaiu = yDaLinha(numeroFrames() + 1);

        boolean mostraBitR = usaBitR();
        for (int frame = 0; frame < numeroFrames(); frame++) {
            EstadoFrame estado = passo.depois().get(frame);
            int y = yDaLinha(frame);
            boolean entrou = !passo.acerto() && frame == passo.frame();
            defineAlfa(g, entrou ? entrada : 1.0);
            if (estado.vazio()) {
                g.setFont(Tema.fonteMonoespacada(14f, false));
                g.setColor(Tema.TEXTO_FUTURO);
                centraliza(g, ".", x, y, largura, alturaFrame);
                continue;
            }
            boolean acessado = passo.acerto() && frame == passo.frame();
            if (entrou) {
                // A célula cresce até o tamanho final enquanto aparece
                int recuo = 4 + (int) Math.round((1 - entrada) * 8);
                g.setColor(Tema.ENTROU_FUNDO);
                g.fillRoundRect(x + recuo, y + recuo, largura - 2 * recuo, alturaFrame - 2 * recuo, 8, 8);
                g.setColor(Tema.ENTROU);
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(x + recuo, y + recuo, largura - 2 * recuo, alturaFrame - 2 * recuo, 8, 8);
            } else if (acessado) {
                // Pulso: a borda começa mais grossa e volta à espessura normal
                g.setColor(Tema.ACERTO);
                g.setStroke(new BasicStroke((float) (2 + 3 * (1 - suaviza(t)))));
                g.drawRoundRect(x + 4, y + 4, largura - 8, alturaFrame - 8, 8, 8);
            }
            g.setFont(Tema.fonteMonoespacada(15f, entrou || acessado));
            g.setColor(entrou ? Tema.ENTROU : Tema.TEXTO);
            centraliza(g, String.valueOf(estado.pagina()), x, y - 2, largura, alturaFrame);

            // Bits: R só nos algoritmos que o consultam; M sempre que ligado (decide a escrita em disco)
            g.setFont(Tema.fonte(9f, true));
            int yBits = y + alturaFrame - 7;
            if (mostraBitR && estado.bitR()) {
                g.setColor(Tema.ACENTO);
                g.drawString("R", x + 7, yBits);
            }
            if (estado.bitM()) {
                g.setColor(Tema.ESCRITA_EM_DISCO);
                g.drawString("M", x + largura - 7 - g.getFontMetrics().stringWidth("M"), yBits);
            }
        }
        defineAlfa(g, 1.0);

        // A página removida desce do frame até a linha "Saiu"
        if (houveRemocao && saida < 1.0) {
            int yOrigem = yDaLinha(passo.frame());
            // Desce da altura de uma linha de frame para a da linha "Saiu", diminuindo até a fonte de lá
            int yAtual = (int) Math.round(yOrigem + saida * (ySaiu - yOrigem));
            int alturaAtual = (int) Math.round(alturaFrame + saida * (alturaRodape - alturaFrame));
            g.setFont(Tema.fonteMonoespacada((float) (15 - 2 * saida), true));
            g.setColor(Tema.SAIU);
            centraliza(g, String.valueOf(passo.paginaRemovida()), x, yAtual, largura, alturaAtual);
        }

        if (passo.ponteiroDepois() != null) {
            desenhaPonteiro(g, x, yDaLinha(passo.ponteiroDepois()));
        }

        // Resultado: letra além da cor, para não depender só dela
        int yResultado = yDaLinha(numeroFrames());
        defineAlfa(g, suaviza(limita(t / 0.3)));
        g.setColor(passo.acerto() ? Tema.ACERTO_FUNDO : Tema.FALTA_FUNDO);
        g.fillRoundRect(x + 4, yResultado + 4, largura - 8, alturaRodape - 8, 6, 6);
        g.setFont(Tema.fonte(13f, true));
        g.setColor(passo.acerto() ? Tema.ACERTO : Tema.FALTA);
        centraliza(g, passo.acerto() ? "✓" : "F", x, yResultado, largura, alturaRodape);
        defineAlfa(g, 1.0);

        if (houveRemocao && saida >= 1.0) {
            g.setFont(Tema.fonteMonoespacada(13f, true));
            String texto = passo.paginaRemovida() + (passo.escreveuEmDisco() ? "↓" : "");
            g.setColor(passo.escreveuEmDisco() ? Tema.ESCRITA_EM_DISCO : Tema.SAIU);
            centraliza(g, texto, x, ySaiu, largura, alturaRodape);
        }
    }

    private boolean usaBitR() {
        String algoritmo = simulacao.resultado().algoritmo();
        return algoritmo.equals("CLOCK") || algoritmo.equals("NRU");
    }

    // Triângulo na borda esquerda da célula do frame para onde o ponteiro do Clock aponta.
    private void desenhaPonteiro(Graphics2D g, int x, int y) {
        int meio = y + alturaFrame / 2;
        g.setColor(Tema.PONTEIRO);
        g.fillPolygon(new int[]{x + 1, x + 7, x + 1}, new int[]{meio - 5, meio, meio + 5}, 3);
    }

    private void desenhaGrade(Graphics2D g) {
        g.setColor(Tema.BORDA);
        g.setStroke(new BasicStroke(1f));
        int esquerda = MARGEM;
        int direita = xDaColuna(numeroColunas());
        int topo = MARGEM;
        int base = yDaLinha(numeroFrames() + 1) + alturaRodape;
        for (int linha = LINHA_CABECALHO; linha <= numeroFrames() + 1; linha++) {
            g.drawLine(esquerda, yDaLinha(linha), direita, yDaLinha(linha));
        }
        g.drawLine(esquerda, base, direita, base);
        g.drawLine(esquerda, topo, esquerda, base);
        for (int coluna = 0; coluna <= numeroColunas(); coluna++) {
            g.drawLine(xDaColuna(coluna), topo, xDaColuna(coluna), base);
        }
        // Linha mais forte separando os frames do resultado
        g.setColor(Tema.TEXTO_FUTURO);
        g.drawLine(esquerda, yDaLinha(numeroFrames()), direita, yDaLinha(numeroFrames()));
    }

    private static void centraliza(Graphics2D g, String texto, int x, int y, int largura, int altura) {
        FontMetrics metricas = g.getFontMetrics();
        int xTexto = x + (largura - metricas.stringWidth(texto)) / 2;
        int yTexto = y + (altura - metricas.getHeight()) / 2 + metricas.getAscent();
        g.drawString(texto, xTexto, yTexto);
    }

    private static void centralizaVertical(Graphics2D g, String texto, int x, int y, int altura) {
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(texto, x, y + (altura - metricas.getHeight()) / 2 + metricas.getAscent());
    }

    // ---- Scrollable: a tabela ocupa a largura da janela quando cabe; senão, rola na horizontal ----

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
        return orientacao == SwingConstants.HORIZONTAL ? larguraColuna() : alturaFrame;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
        return orientacao == SwingConstants.HORIZONTAL ? visivel.width - larguraColuna() : visivel.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() instanceof JViewport viewport && viewport.getWidth() >= getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport viewport && viewport.getHeight() >= getPreferredSize().height;
    }
}
