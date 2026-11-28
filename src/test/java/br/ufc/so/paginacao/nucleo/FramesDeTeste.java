package br.ufc.so.paginacao.nucleo;

// Dá a testes de outros pacotes acesso à carga de frames, que é restrita ao núcleo.
public final class FramesDeTeste {

    private FramesDeTeste() {
    }

    public static Frame carregado(int pagina, int cargaEm) {
        return carregado(pagina, cargaEm, false);
    }

    public static Frame carregado(int pagina, int cargaEm, boolean escrita) {
        Frame frame = new Frame();
        frame.carrega(pagina, cargaEm, escrita);
        return frame;
    }
}
