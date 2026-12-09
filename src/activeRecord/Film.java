package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
