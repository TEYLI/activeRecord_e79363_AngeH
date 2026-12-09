package activeRecord;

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
}
