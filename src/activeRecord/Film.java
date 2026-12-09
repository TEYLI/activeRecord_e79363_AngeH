package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Classe representant un film selon le patron Active Record
 */
public class Film {
    //Attributs
    private String titre;
    private int id;
    private int id_real;

    //Constructeurs

    /**
     * construit un nouveau film a partir de son titre et de son realisateur
     *
     * @param titre       le titre du film
     * @param realisateur le realisateur du film
     */
    public Film(String titre, Personne realisateur) {
        id = -1;
        this.titre = titre;
        id_real = realisateur.getId();
    }

    /**
     * constructeur prive pour la recuperation depuis la base
     *
     * @param id      identifiant du film
     * @param titre   titre du film
     * @param id_real identifiant du realisateur
     */
    private Film(int id, String titre, int id_real) {
        this.id = id;
        this.titre = titre;
        this.id_real = id_real;
    }

    /**
     * retourne le film correspondant a l'id passe en parametre, ou null si absent
     *
     * @param id identifiant du film recherche
     * @return le film trouve ou null
     * @throws SQLException en cas d'erreur SQL
     */
    public static Film findById(int id) throws SQLException {
        //Init
        Film f = null;
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Film WHERE id = ?";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, id);
        ResultSet rs = prep.executeQuery();
        if (rs.next()) {
            f = new Film(rs.getInt("id"), rs.getString("titre"), rs.getInt("id_rea"));
        }
        return f;
    }

    /**
     * retourne le realisateur du film
     *
     * @return l'objet Personne correspondant au realisateur, ou null
     * @throws SQLException en cas d'erreur SQL
     */
    public Personne getRealisateur() throws SQLException {
        return Personne.findById(id_real);
    }

    /**
     * retourne la liste des films realises par la personne passee en parametre
     *
     * @param p le realisateur recherche
     * @return la liste des films realises par p
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException {
        //Init
        ArrayList<Film> films = new ArrayList<>();
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Film WHERE id_rea = ?";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, p.getId());
        ResultSet rs = prep.executeQuery();
        while (rs.next()) {
            films.add(new Film(rs.getInt("id"), rs.getString("titre"), rs.getInt("id_rea")));
        }
        return films;
    }

    /**
     * cree la table Film dans la base courante si elle n'existe pas
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void createTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String createString = "CREATE TABLE IF NOT EXISTS Film ("
                + "id INT AUTO_INCREMENT, "
                + "titre VARCHAR(40) NOT NULL, "
                + "id_rea INT, "
                + "PRIMARY KEY (id), "
                + "FOREIGN KEY (id_rea) REFERENCES Personne(id))";

        //Action
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(createString);
    }

    /**
     * supprime la table Film de la base courante si elle existe
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void deleteTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Action
        Statement stmt = connect.createStatement();
        stmt.executeUpdate("DROP TABLE IF EXISTS Film");
    }

    /**
     * supprime le film courant de la table Film et remet son id a -1
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void delete() throws SQLException {
        if (id != -1) {
            //Init
            Connection connect = DBConnection.getConnection();

            //Requete
            String sql = "DELETE FROM Film WHERE id = ?";

            //Action
            PreparedStatement prep = connect.prepareStatement(sql);
            prep.setInt(1, id);
            prep.executeUpdate();
            id = -1;
        }
    }

    /**
     * sauvegarde le film dans la table Film (insertion si id == -1, mise a jour sinon)
     *
     * @throws SQLException               en cas d'erreur SQL
     * @throws RealisateurAbsentException si le realisateur n'est pas en base (id_real == -1)
     */
    public void save() throws SQLException, RealisateurAbsentException {
        if (id_real == -1) {
            throw new RealisateurAbsentException();
        }
        if (id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    /**
     * insere un nouveau film et met a jour son id auto-incremente
     *
     * @throws SQLException en cas d'erreur SQL
     */
    private void saveNew() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "INSERT INTO Film (titre, id_rea) VALUES (?, ?)";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, titre);
        prep.setInt(2, id_real);
        prep.executeUpdate();

        ResultSet rs = prep.getGeneratedKeys();
        if (rs.next()) {
            id = rs.getInt(1);
        }
    }

    /**
     * met a jour le tuple correspondant au film courant
     *
     * @throws SQLException en cas d'erreur SQL
     */
    private void update() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "UPDATE Film SET titre = ?, id_rea = ? WHERE id = ?";

        //Action
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, titre);
        prep.setInt(2, id_real);
        prep.setInt(3, id);
        prep.executeUpdate();
    }

    //Getteurs et setteurs
    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public int getIdReal() {
        return id_real;
    }

    @Override
    public String toString() {
        return "Film(" + id + ", " + titre + ", id_real=" + id_real + ")";
    }
}
