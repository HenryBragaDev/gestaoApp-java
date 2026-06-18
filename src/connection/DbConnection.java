package connection;

import java.sql.Connection;
import java.sql.DriverManager;

public class DbConnection {

    private static final String URL = "sua_url";
    private static final String USUARIO = "seu_usuario";
    private static final String SENHA = "sua_senha";

    public static Connection getConexao() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
