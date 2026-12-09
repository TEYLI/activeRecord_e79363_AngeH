package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Classe représentant un film
 * selon le patron Active Record
 */
public class Film {
    //Attribut
    private String titre;
    private int id;
    private int id_real;

    //constructeurs

    /**
     * construit un nouveau Film à partir de son titre et de son réalisateur
     *
     * @param titre       le titre du film
     * @param realisateur le réalisateur du film
     */
    public Film(String titre, Personne realisateur) {
        this.id = -1;
        this.titre = titre;
        this.id_real = (realisateur != null) ? realisateur.getId() : -1;
    }

    /**
     * Constructeur privé peut utilise lors de la recupération d'un tuple existant en base
     *
     * @param id      identifiant du film en base
     * @param titre   le titre du film
     * @param id_real identifiant du réalisateur en base
     */
    private Film(int id, String titre, int id_real) {
        this.id = id;
        this.titre = titre;
        this.id_real = id_real;
    }

    /**
     * retourne l'objet Film correspondant au tuple avec l'id passé en param
     * ou null si aucun film ne correspond.
     *
     * @param id l'identifiant du film recherche
     * @return le Film trouvé ou null si inexistant
     * @throws SQLException en cas d'erreur SQL
     */
    public static Film findById(int id) throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Film WHERE id = ?;";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setInt(1, id);
            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    int idRes = rs.getInt("id");
                    String titreRes = rs.getString("titre");
                    int idRealRes = rs.getInt("id_rea");
                    if (rs.wasNull()) {
                        idRealRes = -1;
                    }
                    return new Film(idRes, titreRes, idRealRes);
                }
            }
        }
        return null;
    }

    /**
     * Retourne l'objet Personne correspondant au réalisateur du film
     * null si le réalisateur n'existe pas ou n'est pas en base
     *
     * @return le realisateur du film
     * @throws SQLException en cas d'erreur SQL
     */
    public Personne getRealisateur() throws SQLException {
        if (this.id_real == -1) {
            return null;
        }
        return Personne.findById(this.id_real);
    }

    /**
     * Retourne la liste de tous les films réalisés par la personne passée en parametre
     *
     * @param p le réalisateur recherche
     * @return la liste des films réalisés par p (vide si aucun ou si p n'est pas en base)
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException {
        //Init
        ArrayList<Film> films = new ArrayList<>();
        if (p == null || p.getId() == -1) {
            return films;
        }
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "SELECT * FROM Film WHERE id_rea = ?;";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setInt(1, p.getId());
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    int idRes = rs.getInt("id");
                    String titreRes = rs.getString("titre");
                    int idRealRes = rs.getInt("id_rea");
                    films.add(new Film(idRes, titreRes, idRealRes));
                }
            }
        }
        return films;
    }

    /**
     * cree la table Film dans la base de données courante si elle n'existe pas
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void createTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String createString = "CREATE TABLE IF NOT EXISTS Film ("
                + "id INT(11) NOT NULL AUTO_INCREMENT, "
                + "titre VARCHAR(40) NOT NULL, "
                + "id_rea INT(11) DEFAULT NULL, "
                + "PRIMARY KEY (id), "
                + "KEY id_rea (id_rea), "
                + "FOREIGN KEY (id_rea) REFERENCES Personne (id)"
                + ") ENGINE=InnoDB;";

        //Action
        try (Statement stmt = connect.createStatement()) {
            stmt.executeUpdate(createString);
        }
    }

    /**
     * Supprime la table Film de la base de données courante si elle existe.
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void deleteTable() throws SQLException {
        //Init
        Connection connect = DBConnection.getConnection();

        //Action
        try (Statement stmt = connect.createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS Film;");
        }
    }

    /**
     * Supprime le film courant de la table Film et remet son id à -1.
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void delete() throws SQLException {
        if (this.id != -1) {
            //Init
            Connection connect = DBConnection.getConnection();

            //Requete
            String sql = "DELETE FROM Film WHERE id = ?;";

            //action
            try (PreparedStatement prep = connect.prepareStatement(sql)) {
                prep.setInt(1, this.id);
                prep.executeUpdate();
            }
            this.id = -1;
        }
    }

    /**
     * Sauv l'objet Film courant dans la table Film
     *
     * @throws SQLException en cas d'erreur SQL
     * @throws RealisateurAbsentException si id vaut -1
     */
    public void save() throws SQLException, RealisateurAbsentException {
        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    /**
     * Ins un nouveau film dans la table Film et met à jour son id auto-incrémenté
     *
     * @throws SQLException en cas d'erreur SQL
     * @throws RealisateurAbsentException si id vaut -1
     */
    private void saveNew() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException("Impossible de sauvegarder le film : réalisateur absent de la base (id_real == -1).");
        }

        //Init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "INSERT INTO Film (titre, id_rea) VALUES (?, ?);";

        //action
        try (PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            prep.setString(1, this.titre);
            prep.setInt(2, this.id_real);
            prep.executeUpdate();

            try (ResultSet rs = prep.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }
        }
    }

    /**
     * met à jour le tuple existant correspondant au film courant
     *
     * @throws SQLException en cas d'erreur SQL
     * @throws RealisateurAbsentException si id vaut -1
     */
    private void update() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException("Impossible de mettre à jour le film : realisateur absent de la bd id = -1");
        }

        //init
        Connection connect = DBConnection.getConnection();

        //Requete
        String sql = "UPDATE Film SET titre = ?, id_rea = ? WHERE id = ?;";

        //Action
        try (PreparedStatement prep = connect.prepareStatement(sql)) {
            prep.setString(1, this.titre);
            prep.setInt(2, this.id_real);
            prep.setInt(3, this.id);
            prep.executeUpdate();
        }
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
