package activeRecord;

/**
 * Exception levee quand on sauvegarde un film dont le realisateur n'est pas en base
 */
public class RealisateurAbsentException extends Exception {

    public RealisateurAbsentException() {
        super("le realisateur du film n'est pas dans la base");
    }
}
