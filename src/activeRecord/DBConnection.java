package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Classe gérant la connexion unique à la base de données MySQL
 * selon le patron Singleton couplé à Factory.
 */
public class DBConnection {

    private String userName = "root";
    private String password = "";
    private String serverName = "127.0.0.1";
    private String portNumber = "3306";
    private String dbName = "testpersonne";

    private Connection connect;
    private static DBConnection instance;

    /**
     * Constructeur privé qui initialise la connexion JDBC.
     *
     * @throws SQLException en cas d'erreur de connexion à la base
     */
    private DBConnection() throws SQLException {
        Properties connectionProps = new Properties();
        connectionProps.put("user", userName);
        connectionProps.put("password", password);
        String urlDB = "jdbc:mysql://" + serverName + ":" + portNumber + "/" + dbName;
        this.connect = DriverManager.getConnection(urlDB, connectionProps);
    }

    /**
     * Retourne l'instance unique de {@link Connection} (la crée si nécessaire).
     *
     * @return la connexion active à la base de données
     * @throws SQLException en cas d'erreur lors de l'ouverture de la connexion
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (instance == null || instance.connect == null || instance.connect.isClosed()) {
            instance = new DBConnection();
        }
        return instance.connect;
    }
}
