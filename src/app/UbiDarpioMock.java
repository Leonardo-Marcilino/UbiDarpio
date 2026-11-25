
package app;

import javafx.application.Application;

// Abre o UbiDarpio usando o BANCO FALSO (não precisa de XAMPP/phpMyAdmin).
//
// Como rodar:
//   - IntelliJ: clique no ▶ ao lado do main desta classe
//   - Terminal: .\mvnw.cmd javafx:run@mock
//
// Login de teste: admin@ubidarpio.com / admin123
// Tudo o que você cadastrar some quando fechar o programa.
public class UbiDarpioMock {

    public static void main(String[] args) {

        // Avisa o ConexaoDB para usar o BancoMock em vez do MySQL
        System.setProperty("ubidarpio.mock", "true");

        // Abre o mesmo app de sempre
        Application.launch(UbiDarpioApp.class, args);
    }
}
