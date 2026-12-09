package activeRecord;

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
