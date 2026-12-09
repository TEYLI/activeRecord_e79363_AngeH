package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Classe representant une personne
 */
public class Personne {
    //Attributs
    private int id;
    private String nom;
    private String prenom;

    //Constructeurs

    /**
     * construit une nouvelle personne avec un id initialise a -1
     *
     * @param nom    le nom de la personne
     * @param prenom le prenom de la personne
     */
    public Personne(String nom, String prenom) {
        this.id = -1;
        this.nom = nom;
        this.prenom = prenom;
    }

    /**
     * constructeur prive pour la recuperation depuis la base
     *
     * @param id     identifiant en base
     * @param nom    nom de la personne
     * @param prenom prenom de la personne
     */
    private Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    /**
     * recupere l'ensemble des tuples de la table Personne sous forme d'objets
     *
     * @return la liste de toutes les personnes en base
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Personne> findAll() throws SQLException {
        //Init
        ArrayList<Personne> personnes = new ArrayList<>();
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Personne";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        ResultSet rs = prep.executeQuery();
        while (rs.next()) {
            personnes.add(new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom")));
        }
        return personnes;
    }

    /**
     * retourne la personne correspondant a l'id passe en parametre, ou null si absente
     *
     * @param id identifiant recherche
     * @return la personne trouvee ou null
     * @throws SQLException en cas d'erreur SQL
     */
    public static Personne findById(int id) throws SQLException {
        //Init
        Personne p = null;
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Personne WHERE id = ?";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, id);
        ResultSet rs = prep.executeQuery();
        if (rs.next()) {
            p = new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"));
        }
        return p;
    }

    /**
     * retourne la liste des personnes dont le nom correspond au parametre
     *
     * @param nom nom recherche
     * @return la liste des personnes correspondantes
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Personne> findByName(String nom) throws SQLException {
        //Init
        ArrayList<Personne> personnes = new ArrayList<>();
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Personne WHERE nom = ?";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, nom);
        ResultSet rs = prep.executeQuery();
        while (rs.next()) {
            personnes.add(new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom")));
        }
        return personnes;
    }

    /**
     * cree la table Personne dans la base courante si elle n'existe pas
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void createTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String createString = "CREATE TABLE IF NOT EXISTS Personne ("
                + "id INT AUTO_INCREMENT, "
                + "nom VARCHAR(40) NOT NULL, "
                + "prenom VARCHAR(40) NOT NULL, "
                + "PRIMARY KEY (id))";

        //Action
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(createString);
    }

    /**
     * supprime la table Personne de la base courante si elle existe
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void deleteTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Action
        Statement stmt = connect.createStatement();
        stmt.executeUpdate("DROP TABLE IF EXISTS Personne");
    }

    /**
     * supprime la personne courante de la table Personne et remet son id a -1
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void delete() throws SQLException {
        if (id != -1) {
            //Init
            Connection connect = DBConnection.getConnection();

            //Requete
            String sql = "DELETE FROM Personne WHERE id = ?";

            //Action
            PreparedStatement prep = connect.prepareStatement(sql);
            prep.setInt(1, id);
            prep.executeUpdate();
            id = -1;
        }
    }

    /**
     * sauvegarde l'objet Personne dans la base (insertion si id == -1, mise a jour sinon)
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void save() throws SQLException {
        if (id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    /**
     * insere une nouvelle personne et met a jour son id auto-incremente
     *
     * @throws SQLException en cas d'erreur SQL
     */
    private void saveNew() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "INSERT INTO Personne (nom, prenom) VALUES (?, ?)";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, nom);
        prep.setString(2, prenom);
        prep.executeUpdate();

        ResultSet rs = prep.getGeneratedKeys();
        if (rs.next()) {
            id = rs.getInt(1);
        }
    }

    /**
     * met a jour le tuple correspondant a la personne courante
     *
     * @throws SQLException en cas d'erreur SQL
     */
    private void update() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "UPDATE Personne SET nom = ?, prenom = ? WHERE id = ?";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, nom);
        prep.setString(2, prenom);
        prep.setInt(3, id);
        prep.executeUpdate();
    }

    //Getteurs et setteurs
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
