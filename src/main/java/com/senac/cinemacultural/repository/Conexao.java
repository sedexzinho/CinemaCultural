package com.senac.cinemacultural.repository;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexao {
    private Conexao() {
    }

    public static Connection abrir() throws SQLException {
        String arquivo = System.getProperty("cinema.config", "db.properties");
        Path caminho = Path.of(arquivo);
        Properties configuracao = new Properties();
        if (Files.exists(caminho) || System.getProperty("cinema.config") != null) {
            try (Reader leitor = Files.newBufferedReader(caminho)) {
                configuracao.load(leitor);
            } catch (IOException | IllegalArgumentException ex) {
                throw new SQLException("Falha ao ler db.properties.", ex);
            }
        }
        String url = obter(configuracao, "url", "jdbc:mysql://localhost:3306/cinemacultural?connectTimeout=3000&socketTimeout=5000");
        return DriverManager.getConnection(url, obter(configuracao, "user", "cinema_app"),
                obter(configuracao, "password", ""));
    }

    private static String obter(Properties configuracao, String chave, String padrao) {
        String valor = System.getenv("CINEMA_DB_" + chave.toUpperCase(java.util.Locale.ROOT));
        return valor == null ? configuracao.getProperty(chave, padrao) : valor;
    }
}
