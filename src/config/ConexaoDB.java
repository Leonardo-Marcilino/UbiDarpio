
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB {

    private static final String URL =
            "jdbc:mysql://localhost:3306/ubidarpio";

    private static final String USUARIO = "root";

    private static final String SENHA = "";

    public static Connection conectar() throws SQLException {

        // Modo de teste: usa o banco falso em memória (ver UbiDarpioMock)
        if (Boolean.getBoolean("ubidarpio.mock")) {
            return BancoMock.conectar();
        }

        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
