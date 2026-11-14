
package service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import dao.UsuarioDAO;
import model.Usuario;

public class AuthService {

    private final UsuarioDAO usuarioDAO;
    private static final int ITERACOES = 210_000;
    private static final int TAMANHO_CHAVE = 256;

    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public int cadastrar(Usuario usuario) throws SQLException {

        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não informado.");
        }

        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome.");
        }

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("Informe o e-mail.");
        }

        if (usuario.getSenha() == null || usuario.getSenha().length() < 8) {
            throw new IllegalArgumentException(
                "A senha precisa ter pelo menos 8 caracteres."
            );
        }

        if (usuario.getTipo() == null ||
            !usuario.getTipo().matches("ADMIN|ATENDENTE|COZINHEIRO")) {
            throw new IllegalArgumentException("Tipo de usuário inválido.");
        }

        usuario.setNome(usuario.getNome().trim());
        usuario.setEmail(usuario.getEmail().trim().toLowerCase());

        if (usuarioDAO.buscarPorEmail(usuario.getEmail()) != null) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }

        usuario.setSenha(gerarHash(usuario.getSenha()));
        usuario.setAtivo(true);

        return usuarioDAO.cadastrar(usuario);
    }

    public Usuario autenticar(String email, String senha)
            throws SQLException {

        if (email == null || email.isBlank() ||
            senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                "Informe o e-mail e a senha."
            );
        }

        Usuario usuario = usuarioDAO.buscarPorEmail(
            email.trim().toLowerCase()
        );

        if (usuario == null || !usuario.isAtivo()) {
            return null;
        }

        if (!verificarSenha(senha, usuario.getSenha())) {
            return null;
        }

        return usuario;
    }

    private String gerarHash(String senha) {

        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            PBEKeySpec especificacao = new PBEKeySpec(
                senha.toCharArray(),
                salt,
                ITERACOES,
                TAMANHO_CHAVE
            );

            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );

            byte[] hash = fabrica.generateSecret(especificacao).getEncoded();

            especificacao.clearPassword();

            return ITERACOES + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);

        } catch (Exception erro) {
            throw new IllegalStateException(
                "Erro ao proteger a senha.", erro
            );
        }
    }

    private boolean verificarSenha(String senha, String senhaArmazenada) {

        try {
            String[] partes = senhaArmazenada.split(":");

            int iteracoes = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[2]);

            PBEKeySpec especificacao = new PBEKeySpec(
                senha.toCharArray(),
                salt,
                iteracoes,
                hashOriginal.length * 8
            );

            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );

            byte[] hashCalculado = fabrica.generateSecret(
                especificacao
            ).getEncoded();

            especificacao.clearPassword();

            return MessageDigest.isEqual(hashOriginal, hashCalculado);

        } catch (Exception erro) {
            return false;
        }
    }
}
