
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import config.ConexaoDB;
import model.Usuario;

public class UsuarioDAO {

    public int cadastrar(Usuario usuario) throws SQLException {

        String sql = """
            INSERT INTO usuarios
            (nome, email, senha, tipo, ativo)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getSenha());
            comando.setString(4, usuario.getTipo());
            comando.setBoolean(5, usuario.isAtivo());

            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível cadastrar o usuário.");
    }

    public Usuario buscarPorEmail(String email) throws SQLException {

        String sql = """
            SELECT * FROM usuarios
            WHERE email = ?
            LIMIT 1
        """;

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, email);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {

                    Usuario usuario = new Usuario();

                    usuario.setId(resultado.getInt("id"));
                    usuario.setNome(resultado.getString("nome"));
                    usuario.setEmail(resultado.getString("email"));
                    usuario.setSenha(resultado.getString("senha"));
                    usuario.setTipo(resultado.getString("tipo"));
                    usuario.setAtivo(resultado.getBoolean("ativo"));

                    return usuario;
                }
            }
        }

        return null;
    }
}
