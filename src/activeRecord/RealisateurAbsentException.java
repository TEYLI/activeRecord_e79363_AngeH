package activeRecord;

/**
 * Exception levée lorsqu'on tente de sauvegarder ou mettre à jour
 * dont le réalisateur n'est pas présent en base de données id = -1
 */
public class RealisateurAbsentException extends Exception {

    public RealisateurAbsentException() {
        super("Le réalisateur du film est absent de la base de donnee");
    }

    public RealisateurAbsentException(String message) {
        super(message);
    }
}
