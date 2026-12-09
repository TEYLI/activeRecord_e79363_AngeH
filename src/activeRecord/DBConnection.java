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
     * Constructeur privé du Singleton.
     */
    private DBConnection() {
    }

    /**
     * Retourne l'instance unique
     *
     * @return l'instance unique du gestionnaire de connexion
     */
    private static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Ouvre une nouvelle connexion JDBC avec les paramètres courant
     *
     * @throws SQLException en cas d'erreur de connexion à la base
     */
    private void openConnection() throws SQLException {
        Properties connectionProps = new Properties();
        connectionProps.put("user", userName);
        connectionProps.put("password", password);
        String urlDB = "jdbc:mysql://" + serverName + ":" + portNumber + "/" + dbName;
        this.connect = DriverManager.getConnection(urlDB, connectionProps);
    }

    /**
     * Retourne l'instance unique(la crée si nécessaire).
     *
     * @return la connexion active à la base de données
     * @throws SQLException en cas d'erreur lors de l'ouverture de la connexion
     */
    public static synchronized Connection getConnection() throws SQLException {
        DBConnection db = getInstance();
        if (db.connect == null || db.connect.isClosed()) {
            db.openConnection();
        }
        return db.connect;
    }

    /**
     * Change le nom de la base de données cible et réinitialise la connexion
     * pour la creation de la BD
     *
     * @param nomDB le nom de la nouvelle base de données
     */
    public static synchronized void setNomDB(String nomDB) {
        DBConnection db = getInstance();
        db.dbName = nomDB;
        db.connect = null;
    }
}
