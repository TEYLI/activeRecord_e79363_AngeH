package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Classe qui gere la connexion a la base de donnees (patron Singleton)
 */
public class DBConnection {

    //Attributs
    private static DBConnection instance;
    private Connection connect;

    private String userName = "root";
    private String password = "";
    private String serverName = "127.0.0.1";
    private String portNumber = "3306";
    private static String dbName = "testpersonne";

    /**
     * constructeur prive qui cree la connexion a la base
     *
     * @throws SQLException si la connexion echoue
     */
    private DBConnection() throws SQLException {
        Properties connectionProps = new Properties();
        connectionProps.put("user", userName);
        connectionProps.put("password", password);
        String urlDB = "jdbc:mysql://" + serverName + ":" + portNumber + "/" + dbName;
        connect = DriverManager.getConnection(urlDB, connectionProps);
    }

    /**
     * retourne la connexion unique, la cree si elle n'existe pas encore
     *
     * @return la connexion a la base
     * @throws SQLException si la connexion echoue
     */
    public static Connection getConnection() throws SQLException {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance.connect;
    }

    /**
     * change le nom de la base, une nouvelle connexion sera creee au prochain getConnection()
     *
     * @param nomDB nom de la nouvelle base
     */
    public static void setNomDB(String nomDB) {
        dbName = nomDB;
        instance = null;
    }
}
