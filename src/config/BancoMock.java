
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Banco FALSO, só para testes. Usa o H2, um banco que roda dentro do
// próprio Java e guarda tudo na memória (não precisa de XAMPP).
// O ConexaoDB chama esta classe quando o app é aberto pelo UbiDarpioMock.
public class BancoMock {

    // MODE=MySQL           -> o H2 entende o SQL do jeito do MySQL
    // DATABASE_TO_LOWER    -> nomes de tabela/coluna em minúsculo, como no MySQL
    // DB_CLOSE_DELAY=-1    -> o banco continua existindo entre uma conexão e outra
    private static final String URL =
            "jdbc:h2:mem:ubidarpio;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    // Arquivo com as tabelas e os dados de exemplo
    private static final String SCRIPT = "database/mock_h2.sql";

    // Para criar as tabelas só na primeira conexão
    private static boolean bancoCriado = false;

    // synchronized: se duas partes do app conectarem ao mesmo tempo,
    // só uma delas cria as tabelas
    public static synchronized Connection conectar() throws SQLException {

        Connection conexao = DriverManager.getConnection(URL, "sa", "");

        if (!bancoCriado) {

            try (Statement comando = conexao.createStatement()) {
                comando.execute(
                    "RUNSCRIPT FROM '" + SCRIPT + "' CHARSET 'UTF-8'"
                );
            }

            bancoCriado = true;

            System.out.println("[MOCK] Banco falso criado a partir de " + SCRIPT);
        }

        return conexao;
    }
}
