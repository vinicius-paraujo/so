package br.ufc.so.paginacao.nucleo;

// Retrato imutável de um frame num instante, guardado nos passos para a explicação e a visualização.
public record EstadoFrame(Integer pagina, int cargaEm, int ultimoAcesso, int contadorAcessos,
                          boolean bitR, boolean bitM) {

    static EstadoFrame de(Frame frame) {
        return new EstadoFrame(frame.pagina(), frame.cargaEm(), frame.ultimoAcesso(), frame.contadorAcessos(),
                frame.bitR(), frame.bitM());
    }

    public boolean vazio() {
        return pagina == null;
    }
}
