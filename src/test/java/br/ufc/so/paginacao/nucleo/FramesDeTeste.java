package br.ufc.so.paginacao.nucleo;

// Dá a testes de outros pacotes acesso à carga de frames, que é restrita ao núcleo.
public final class FramesDeTeste {

    private FramesDeTeste() {
    }

    public static Frame carregado(int pagina, int cargaEm) {
        Frame frame = new Frame();
        frame.carrega(pagina, cargaEm, false);
        return frame;
    }
}
