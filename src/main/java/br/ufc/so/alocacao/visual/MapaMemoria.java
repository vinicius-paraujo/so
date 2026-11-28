package br.ufc.so.alocacao.visual;

import br.ufc.so.alocacao.comandos.Execucao;
import br.ufc.so.alocacao.nucleo.Bloco;
import br.ufc.so.alocacao.nucleo.Memoria;
import br.ufc.so.alocacao.nucleo.Relato;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.ToolTipManager;

// Desenha a memória inteira na largura disponível, com escala de endereços, e destaca o que mudou no passo.
// Componentes Swing não são serializados neste programa.
@SuppressWarnings("serial")
public final class MapaMemoria extends JComponent {
    static final int MARGEM = 20;
    private static final int ESPACO_MINIMO_DA_ESCALA = 56;
    static final long DURACAO_DA_ANIMACAO_MS = 450;

    private Memoria memoria = new Memoria();
    private String comando;
    private Execucao execucao;
    private boolean mostrarPonteiro;

    // Estado anterior durante a transição animada; null quando não há animação em curso.
    private Memoria anterior;
    private long inicioDaAnimacao;
    private final Timer quadros = new Timer(15, evento -> proximoQuadro());

    // Espaço acima da barra (marca do ponteiro), limites da altura da barra e espaço da escala embaixo.
    private final boolean compacto;
    private final int topo;
    private final int alturaMinima;
    private final int alturaMaxima;
    private final int espacoDaEscala;

    public MapaMemoria() {
        this(false);
    }

    // A versão compacta é usada no modo comparação, com quatro mapas empilhados.
    public MapaMemoria(boolean compacto) {
        this.compacto = compacto;
        topo = compacto ? 20 : 36;
        alturaMinima = compacto ? 30 : 70;
        alturaMaxima = compacto ? 90 : 170;
        espacoDaEscala = compacto ? 20 : 34;
        setOpaque(true);
        setBackground(Tema.SUPERFICIE);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void mostra(Memoria memoria, String comando, Execucao execucao, boolean mostrarPonteiro) {
        mostra(memoria, comando, execucao, mostrarPonteiro, null);
    }

    // Com o estado anterior, anima a passagem dele para o novo. A animação é só visual: o estado mostrado
    // e o usado pelas dicas do mouse já são os novos desde o início.
    public void mostra(Memoria memoria, String comando, Execucao execucao, boolean mostrarPonteiro, Memoria anterior) {
        this.memoria = memoria;
        this.comando = comando;
        this.execucao = execucao;
        this.mostrarPonteiro = mostrarPonteiro;
        boolean animavel = anterior != null && anterior.tamanho() == memoria.tamanho() && memoria.tamanho() > 0;
        this.anterior = animavel ? anterior : null;
        if (animavel) {
            inicioDaAnimacao = System.nanoTime();
            quadros.start();
        } else {
            quadros.stop();
        }
        repaint();
    }

    public boolean animando() {
        return anterior != null;
    }

    private double progresso() {
        double decorrido = (System.nanoTime() - inicioDaAnimacao) / 1_000_000.0;
        return Math.min(1.0, decorrido / DURACAO_DA_ANIMACAO_MS);
    }

    private void proximoQuadro() {
        if (progresso() >= 1.0) {
            anterior = null;
            quadros.stop();
        }
        repaint();
    }

    // Aceleração e desaceleração suaves: começa e termina devagar.
    static double suaviza(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    // Um bloco alocado em um quadro da transição: posição e tamanho interpolados e a opacidade.
    record Peca(Bloco bloco, double inicio, double tamanho, double opacidade) {
    }

    // Blocos presentes antes e depois deslizam de uma posição para a outra (defrag); blocos novos crescem
    // a partir do início do buraco e aparecem (alloc); blocos liberados desaparecem (free). t vai de 0 a 1.
    static List<Peca> pecasDaTransicao(Memoria antes, Memoria depois, double t) {
        Map<Integer, Bloco> blocosAntes = new HashMap<>();
        for (Bloco bloco : antes.blocos()) {
            if (!bloco.estaLivre()) {
                blocosAntes.put(bloco.id(), bloco);
            }
        }
        List<Peca> pecas = new ArrayList<>();
        for (Bloco bloco : depois.blocos()) {
            if (bloco.estaLivre()) {
                continue;
            }
            Bloco era = blocosAntes.remove(bloco.id());
            if (era == null) {
                pecas.add(new Peca(bloco, bloco.inicio(), bloco.tamanho() * t, t));
            } else {
                pecas.add(new Peca(bloco, era.inicio() + (bloco.inicio() - era.inicio()) * t,
                        era.tamanho() + (bloco.tamanho() - era.tamanho()) * t, 1));
            }
        }
        for (Bloco liberado : blocosAntes.values()) {
            pecas.add(new Peca(liberado, liberado.inicio(), liberado.tamanho(), 1 - t));
        }
        return pecas;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(640, topo + (alturaMinima + alturaMaxima) / 2 + espacoDaEscala);
    }

    // A barra cresce com a altura disponível, dentro de limites que mantêm a leitura confortável.
    private int alturaDaBarra() {
        if (!mostraEscala()) {
            return Math.max(16, getHeight() - topo - 2);
        }
        int disponivel = getHeight() - topo - espacoDaEscala;
        return Math.max(alturaMinima, Math.min(alturaMaxima, disponivel));
    }

    // Na versão compacta, sem altura para barra e escala, a escala sai e a barra fica com o espaço;
    // os endereços continuam nas dicas do mouse.
    private boolean mostraEscala() {
        return !compacto || getHeight() - topo - espacoDaEscala >= alturaMinima;
    }

    // Posição horizontal do endereço; o fim da memória coincide com a borda direita da barra.
    static double xDoEndereco(double endereco, int tamanhoMemoria, int larguraTotal) {
        return MARGEM + endereco * (larguraTotal - 2 * MARGEM) / tamanhoMemoria;
    }

    // Endereço sob a posição x, ou -1 fora da barra.
    static int enderecoNaPosicao(int x, int tamanhoMemoria, int larguraTotal) {
        int larguraUtil = larguraTotal - 2 * MARGEM;
        if (tamanhoMemoria <= 0 || larguraUtil <= 0 || x < MARGEM || x >= MARGEM + larguraUtil) {
            return -1;
        }
        return (int) ((long) (x - MARGEM) * tamanhoMemoria / larguraUtil);
    }

    static Bloco blocoNaPosicao(Memoria memoria, int x, int larguraTotal) {
        int endereco = enderecoNaPosicao(x, memoria.tamanho(), larguraTotal);
        for (Bloco bloco : memoria.blocos()) {
            if (bloco.inicio() <= endereco && endereco < bloco.inicio() + bloco.tamanho()) {
                return bloco;
            }
        }
        return null;
    }

    // Intervalo entre marcas da escala (1, 2, 5, 10, 20, 50...), o menor que deixa as marcas legíveis.
    static int passoDaEscala(int tamanhoMemoria, int larguraUtil) {
        if (larguraUtil <= 0) {
            return Math.max(1, tamanhoMemoria);
        }
        int[] multiplicadores = {1, 2, 5};
        for (long potencia = 1; ; potencia *= 10) {
            for (int multiplicador : multiplicadores) {
                long passo = potencia * multiplicador;
                if (passo * larguraUtil / tamanhoMemoria >= ESPACO_MINIMO_DA_ESCALA || passo >= tamanhoMemoria) {
                    return (int) passo;
                }
            }
        }
    }

    static String dicaDoBloco(Bloco bloco) {
        String extensao = "@" + bloco.inicio() + " até @" + (bloco.inicio() + bloco.tamanho() - 1)
                + " · " + bloco.tamanho() + (bloco.tamanho() == 1 ? " byte" : " bytes");
        String titulo = bloco.estaLivre() ? "Buraco" : "Bloco id=" + bloco.id();
        return "<html><b>" + titulo + "</b><br>" + extensao + "</html>";
    }

    @Override
    public String getToolTipText(MouseEvent evento) {
        if (evento.getY() < topo || evento.getY() > topo + alturaDaBarra()) {
            return null;
        }
        Bloco bloco = blocoNaPosicao(memoria, evento.getX(), getWidth());
        return bloco == null ? null : dicaDoBloco(bloco);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());

        if (memoria.tamanho() == 0) {
            g.setColor(Tema.TEXTO_SUAVE);
            g.setFont(Tema.fonte(14f, false));
            String aviso = "Memória ainda não inicializada: avance até o init.";
            FontMetrics metricas = g.getFontMetrics();
            g.drawString(aviso, (getWidth() - metricas.stringWidth(aviso)) / 2, topo + alturaDaBarra() / 2);
            g.dispose();
            return;
        }

        double t = animando() ? suaviza(progresso()) : 1;
        if (animando()) {
            // Fundo inteiro como buraco; os blocos são desenhados por cima, nas posições do quadro.
            desenhaBuraco(g, faixa(0, memoria.tamanho()));
            for (Peca peca : pecasDaTransicao(anterior, memoria, t)) {
                Graphics2D gPeca = (Graphics2D) g.create();
                gPeca.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) peca.opacidade()));
                desenhaAlocado(gPeca, faixa(peca.inicio(), peca.tamanho()), peca.bloco());
                gPeca.dispose();
            }
        } else {
            for (Bloco bloco : memoria.blocos()) {
                if (bloco.estaLivre()) {
                    desenhaBuraco(g, faixa(bloco.inicio(), bloco.tamanho()));
                } else {
                    desenhaAlocado(g, faixa(bloco.inicio(), bloco.tamanho()), bloco);
                }
            }
        }
        g.setColor(Tema.BORDA);
        g.setStroke(new BasicStroke(1f));
        g.draw(new Rectangle2D.Double(MARGEM, topo, getWidth() - 2 * MARGEM, alturaDaBarra()));
        Graphics2D gDestaques = (Graphics2D) g.create();
        gDestaques.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) t));
        desenhaDestaques(gDestaques);
        gDestaques.dispose();
        if (mostraEscala()) {
            desenhaEscala(g);
        }
        if (mostrarPonteiro) {
            double ponteiroAnterior = animando() ? anterior.ponteiroNextFit() : memoria.ponteiroNextFit();
            desenhaPonteiro(g, ponteiroAnterior + (memoria.ponteiroNextFit() - ponteiroAnterior) * t);
        }
        g.dispose();
    }

    private Rectangle2D faixa(double inicio, double tamanho) {
        double x1 = xDoEndereco(inicio, memoria.tamanho(), getWidth());
        double x2 = xDoEndereco(inicio + tamanho, memoria.tamanho(), getWidth());
        return new Rectangle2D.Double(x1, topo, x2 - x1, alturaDaBarra());
    }

    private void desenhaBuraco(Graphics2D g, Rectangle2D area) {
        g.setColor(Tema.BURACO);
        g.fill(area);
        Shape recorteAnterior = g.getClip();
        g.clip(area);
        g.setColor(Tema.HACHURA);
        g.setStroke(new BasicStroke(1f));
        for (int x = (int) area.getX() - alturaDaBarra(); x < area.getMaxX(); x += 9) {
            g.drawLine(x, topo + alturaDaBarra(), x + alturaDaBarra(), topo);
        }
        g.setClip(recorteAnterior);
    }

    private void desenhaAlocado(Graphics2D g, Rectangle2D area, Bloco bloco) {
        Color cor = Tema.corDoBloco(bloco.id());
        g.setColor(cor);
        g.fill(area);
        g.setColor(Tema.SUPERFICIE);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Rectangle2D.Double(area.getX(), area.getY(), area.getWidth(), area.getHeight()));

        g.setColor(Tema.textoSobre(cor));
        String nome = "id=" + bloco.id();
        String posicao = "@" + bloco.inicio() + " +" + bloco.tamanho() + "B";
        g.setFont(Tema.fonte(14f, true));
        FontMetrics metricasNome = g.getFontMetrics();
        if (metricasNome.stringWidth(nome) + 8 > area.getWidth()) {
            return;
        }
        double centro = area.getCenterX();
        int linhaBase = topo + alturaDaBarra() / 2;
        g.setFont(Tema.fonte(11.5f, false));
        boolean cabePosicao = g.getFontMetrics().stringWidth(posicao) + 8 <= area.getWidth() && alturaDaBarra() >= 50;
        g.setFont(Tema.fonte(14f, true));
        g.drawString(nome, (float) (centro - metricasNome.stringWidth(nome) / 2.0), cabePosicao ? linhaBase - 2 : linhaBase + 5);
        if (cabePosicao) {
            g.setFont(Tema.fonte(11.5f, false));
            FontMetrics metricas = g.getFontMetrics();
            g.drawString(posicao, (float) (centro - metricas.stringWidth(posicao) / 2.0), linhaBase + 15);
        }
    }

    private void desenhaDestaques(Graphics2D g) {
        if (execucao == null || execucao.relato() == null || comando == null) {
            return;
        }
        Relato relato = execucao.relato();
        String tipo = comando.strip().toLowerCase(Locale.ROOT).split("\\s+")[0];
        switch (tipo) {
            case "alloc" -> {
                for (Bloco buraco : relato.buracosExaminados()) {
                    boolean ehEscolhido = relato.buracoEscolhido() != null
                            && buraco.inicio() == relato.buracoEscolhido().inicio();
                    if (!ehEscolhido) {
                        contorna(g, buraco.inicio(), buraco.tamanho(), Tema.EXAMINADO, true);
                    }
                }
                if (relato.buracoEscolhido() != null) {
                    contorna(g, relato.buracoEscolhido().inicio(), relato.buracoEscolhido().tamanho(), Tema.ESCOLHIDO, false);
                }
            }
            case "freeid", "freeaddr" -> {
                if (relato.sucesso()) {
                    Bloco buraco = blocoQueContem(relato.blocoAfetado().inicio());
                    contorna(g, buraco.inicio(), buraco.tamanho(), Tema.LIBERADO, false);
                }
            }
            case "defrag" -> {
                for (Bloco movido : relato.blocosMovidos()) {
                    contorna(g, movido.inicio(), movido.tamanho(), Tema.MOVIDO, false);
                }
            }
            default -> {
            }
        }
    }

    private Bloco blocoQueContem(int endereco) {
        for (Bloco bloco : memoria.blocos()) {
            if (bloco.inicio() <= endereco && endereco < bloco.inicio() + bloco.tamanho()) {
                return bloco;
            }
        }
        throw new IllegalStateException("endereço fora da memória: " + endereco);
    }

    // Contorno com uma faixa branca por dentro, para se destacar sobre qualquer cor de bloco.
    private void contorna(Graphics2D g, int inicio, int tamanho, Color cor, boolean tracejado) {
        Rectangle2D area = faixa(inicio, tamanho);
        RoundRectangle2D forma = new RoundRectangle2D.Double(
                area.getX() + 2, area.getY() - 4, Math.max(4, area.getWidth() - 4), area.getHeight() + 8, 8, 8);
        Stroke traco = tracejado
                ? new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[] {7f, 5f}, 0f)
                : new BasicStroke(3.5f);
        g.setStroke(new BasicStroke(6f));
        g.setColor(new Color(255, 255, 255, 200));
        g.draw(forma);
        g.setStroke(traco);
        g.setColor(cor);
        g.draw(forma);
    }

    private void desenhaEscala(Graphics2D g) {
        int tamanho = memoria.tamanho();
        int larguraUtil = getWidth() - 2 * MARGEM;
        int passo = passoDaEscala(tamanho, larguraUtil);
        int base = topo + alturaDaBarra() + (compacto ? 2 : 4);
        g.setFont(Tema.fonte(compacto ? 10f : 11f, false));
        FontMetrics metricas = g.getFontMetrics();
        g.setStroke(new BasicStroke(1f));
        double xDoFim = xDoEndereco(tamanho, tamanho, getWidth());
        // O fim da memória sempre tem marca; uma marca intermediária colada nele é omitida.
        for (int endereco = 0; endereco < tamanho; endereco += passo) {
            double x = xDoEndereco(endereco, tamanho, getWidth());
            if (xDoFim - x < ESPACO_MINIMO_DA_ESCALA * 0.7) {
                continue;
            }
            marcaDaEscala(g, metricas, x, base, endereco);
        }
        marcaDaEscala(g, metricas, xDoFim, base, tamanho);
    }

    private void marcaDaEscala(Graphics2D g, FontMetrics metricas, double x, int base, int endereco) {
        g.setColor(Tema.TEXTO_SUAVE);
        g.drawLine((int) Math.round(x), base, (int) Math.round(x), base + (compacto ? 3 : 5));
        String rotulo = String.valueOf(endereco);
        int largura = metricas.stringWidth(rotulo);
        int xTexto = (int) Math.round(x - largura / 2.0);
        xTexto = Math.max(2, Math.min(getWidth() - largura - 2, xTexto));
        g.drawString(rotulo, xTexto, base + (compacto ? 14 : 18));
    }

    // Durante a animação a marca desliza até a posição nova; o rótulo já mostra o valor novo.
    private void desenhaPonteiro(Graphics2D g, double posicao) {
        int ponteiro = memoria.ponteiroNextFit();
        int x = (int) Math.round(xDoEndereco(posicao, memoria.tamanho(), getWidth()));
        int ponta = topo - 2;
        g.setColor(Tema.PONTEIRO);
        g.fillPolygon(new Polygon(new int[] {x - 7, x + 7, x}, new int[] {ponta - 11, ponta - 11, ponta}, 3));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(x, topo, x, topo + alturaDaBarra());
        g.setFont(Tema.fonte(11.5f, true));
        String rotulo = "ponteiro Next Fit @" + ponteiro;
        int largura = g.getFontMetrics().stringWidth(rotulo);
        if (compacto) {
            // Sem espaço acima do triângulo: o rótulo fica ao lado dele, do lado em que couber.
            int xTexto = x + 10 + largura <= getWidth() ? x + 10 : x - 10 - largura;
            g.drawString(rotulo, xTexto, ponta - 1);
            return;
        }
        int xTexto = Math.max(2, Math.min(getWidth() - largura - 2, x - largura / 2));
        g.drawString(rotulo, xTexto, ponta - 15);
    }
}
