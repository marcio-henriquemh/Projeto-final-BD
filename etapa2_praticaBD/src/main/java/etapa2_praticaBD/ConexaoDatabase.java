package etapa2_praticaBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDatabase {

    private static final String URL = "jdbc:postgresql://database-2.c3t4kwgtzl4m.us-east-1.rds.amazonaws.com:5432/etapa2-db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Vini144571";

    public static Connection getConnection() {
        Connection connection = null;
        try {

            connection = DriverManager.getConnection(URL, USER, PASSWORD);
    

        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao banco de dados! Verifique a URL, usuário e senha.");
            e.printStackTrace();
        }
        return connection;
    }
}