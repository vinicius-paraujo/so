package br.ufc.so.paginacao.nucleo;

// Quadro de memória física e os atributos da página que o ocupa. Os atributos ficam no frame,
// e não numa tabela por página, para que sejam reiniciados sempre que outra página é carregada
// (o contador do LFU/MFU "volta a zero quando ela é removida").
// Tempos são lógicos: o número da referência no traço, a partir de 1.
public class Frame {

    private Integer pagina;          // null = frame vazio
    private int cargaEm;             // referência em que a página entrou
    private int ultimoAcesso;        // última referência à página
    private int contadorAcessos;     // acessos desde a carga
    private boolean bitR;            // referência
    private boolean bitM;            // modificação

    public boolean vazio() {
        return pagina == null;
    }

    public Integer pagina() {
        return pagina;
    }

    public int cargaEm() {
        return cargaEm;
    }

    public int ultimoAcesso() {
        return ultimoAcesso;
    }

    public int contadorAcessos() {
        return contadorAcessos;
    }

    public boolean bitR() {
        return bitR;
    }

    public boolean bitM() {
        return bitM;
    }

    // Usado pelo Clock ao dar a segunda chance e pela zeragem periódica do NRU.
    public void zeraBitR() {
        bitR = false;
    }

    void carrega(int novaPagina, int instante, boolean escrita) {
        pagina = novaPagina;
        cargaEm = instante;
        ultimoAcesso = instante;
        contadorAcessos = 1;
        bitR = true;
        bitM = escrita;
    }

    void registraAcesso(int instante, boolean escrita) {
        ultimoAcesso = instante;
        contadorAcessos++;
        bitR = true;
        if (escrita) {
            bitM = true;
        }
    }
}
