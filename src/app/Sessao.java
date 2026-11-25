
package app;

import model.Usuario;

// Guarda quem fez login enquanto o programa está aberto.
// "static" = existe uma cópia só, e qualquer tela consegue ler.
public class Sessao {

    private static Usuario usuarioLogado;

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static void setUsuarioLogado(Usuario usuario) {
        usuarioLogado = usuario;
    }
}
