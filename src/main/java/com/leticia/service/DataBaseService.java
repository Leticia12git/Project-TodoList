package com.leticia.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DataBaseService {

    private static final Logger logger = LoggerFactory.getLogger(DataBaseService.class);
    
    private static final String URL = "jdbc:h2:mem:testdb";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private static DataBaseService instance;
    private Connection connection;

    private DataBaseService() {}

    public static DataBaseService getInstance() {
        if (instance == null) {
            instance = new DataBaseService();
        }
        return instance;
    }

    public void conection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                logger.debug("Conexão estabelecida com sucesso: {}", URL);
                createTable();
            }
        } catch (SQLException e) {
            logger.error("Erro na conexão com o banco de dados", e);
            throw new RuntimeException("Falha ao conectar com o banco", e);
        }
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "name VARCHAR(255) NOT NULL, " +
                "done BOOLEAN DEFAULT FALSE)";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            logger.debug("Tabela 'tasks' criada/verificada com sucesso");
        } catch (SQLException e) {
            logger.error("Erro ao criar tabela", e);
            throw new RuntimeException("Falha ao criar tabela", e);
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                conection();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar conexão", e);
        }
        return connection;
    }

    public void closedConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.debug("Conexão fechada com sucesso");
            }
        } catch (SQLException e) {
            logger.error("Erro ao fechar conexão", e);
        }
    }
}