package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Classe représentant une personne 
 */
public class Personne {
    //Attributs
    private int id;
    private String nom;
    private String prenom;

    //Constructeur

    /**
     * Construit une nouvelle Personne non encore présente en base de données et son id est init a -1
     *
     * @param nom    le nom de la personne
     * @param prenom le prénom de la personne
     */
    public Personne(String nom, String prenom) {
        this.id = -1;
        this.nom = nom;
        this.prenom = prenom;
    }

    /**
     * Constructeur privé pour la récup dans la base
     *
     * @param id     l'identifiant en base de données
     * @param nom    le nom de la personne
     * @param prenom le prénom de la personne
     */
    private Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    /**
     * récupere l'ensemble des tuple de Personne en objets
     *
     * @return la liste de toutes les personnes présentes en base
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Personne> findAll() throws SQLException {
        //Init
        ArrayList<Personne> personnes = new ArrayList<>();
        Connection connect = DBConnection.getConnection();

        //Recupération a partir de requete sql
        String sql = "SELECT * FROM Personne;";
        try (PreparedStatement prep = connect.prepareStatement(sql);
             ResultSet rs = prep.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                personnes.add(new Personne(id, nom, prenom));
            }
        }
        return personnes;
    }

    /**
     * Retourne l'objet Personne correspondant au tuple avec l'id passé en param,
     * ou null si aucun 
     *
     * @param id l'identifiant recherché
     * @return la Personne trouvée ou null si inexistante
     * @throws SQLException en cas d'erreur SQL
     */
    public static Personne findById(int id) throws SQLException {
        //init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Personne WHERE id = ?;";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setInt(1, id);
            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    int idRes = rs.getInt("id");
                    String nom = rs.getString("nom");
                    String prenom = rs.getString("prenom");
                    return new Personne(idRes, nom, prenom);
                }
            }
        }
        return null;
    }

    /**
     * retourne la liste des objet Personne correspondant aux tuple dont le nom
     * est passé en paramètre
     *
     * @param nom le nom recherché
     * @return la liste des personnes correspondantes vide si aucun
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Personne> findByName(String nom) throws SQLException {
        //Init
        ArrayList<Personne> personnes = new ArrayList<>();
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Personne WHERE nom = ?;";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setString(1, nom);
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    int idRes = rs.getInt("id");
                    String nomRes = rs.getString("nom");
                    String prenomRes = rs.getString("prenom");
                    personnes.add(new Personne(idRes, nomRes, prenomRes));
                }
            }
        }
        return personnes;
    }

    /**
     * cree la table Personne dans la base de donnees courante si elle n'existe pas
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void createTable() throws SQLException {
        //init
        Connection connect = DBConnection.getConnection();

        //Requete
        String createString = "CREATE TABLE IF NOT EXISTS Personne ("
                + "id INT(11) NOT NULL AUTO_INCREMENT, "
                + "nom VARCHAR(40) NOT NULL, "
                + "prenom VARCHAR(40) NOT NULL, "
                + "PRIMARY KEY (id)"
                + ") ENGINE=InnoDB;";

        //Action
        try (Statement stmt = connect.createStatement()) {
            stmt.executeUpdate(createString);
        }
    }

    /**
     * supprime la table Personne de la base de données courante si elle existe
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void deleteTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //action
        try (Statement stmt = connect.createStatement()) {
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0;");
            try {
                stmt.executeUpdate("DROP TABLE IF EXISTS Personne;");
            } finally {
                stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1;");
            }
        }
    }

    /**
     * supprime la personne courante de la table Personne, remet son id à -1
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void delete() throws SQLException {
        if (this.id != -1) {
            //Init
            Connection connect = DBConnection.getConnection();

            //Requete
            String sql = "DELETE FROM Personne WHERE id = ?;";

            //Action
            try (PreparedStatement prep = connect.prepareStatement(sql)) {
                prep.setInt(1, this.id);
                prep.executeUpdate();
            }
            this.id = -1;
        }
    }

    /**
     * sauvegarde l'objet Personne courant dans la base de donnee
     * insertion si id = -1 mise à jour sino
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void save() throws SQLException {
        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    /**
     * insère une nouvelle personne dans la table Personne et met à jour son id auto-incrémenté
     *
     * @throws SQLException en cas d'erreur SQL
     */
    private void saveNew() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "INSERT INTO Personne (nom, prenom) VALUES (?, ?);";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            prep.setString(1, this.nom);
            prep.setString(2, this.prenom);
            prep.executeUpdate();

            try (ResultSet rs = prep.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }
        }
    }

    /**
     * met à jour le tuple existant correspondant à la personne courante
     *
     * @throws SQLException en cas d'erreur SQL
     */
    private void update() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "UPDATE Personne SET nom = ?, prenom = ? WHERE id = ?;";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setString(1, this.nom);
            prep.setString(2, this.prenom);
            prep.setInt(3, this.id);
            prep.executeUpdate();
        }
    }

    //Methode et getteur
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    @Override
    public String toString() {
        return "Personne(" + id + ", " + nom + ", " + prenom + ")";
    }
}
