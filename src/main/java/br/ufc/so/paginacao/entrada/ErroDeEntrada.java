package br.ufc.so.paginacao.entrada;

// Argumento ou arquivo .trace inválido: o programa mostra a mensagem e termina sem simular.
public class ErroDeEntrada extends Exception {

    private static final long serialVersionUID = 1L;

    public ErroDeEntrada(String mensagem) {
        super(mensagem);
    }
}
