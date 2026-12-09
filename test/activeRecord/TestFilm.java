package activeRecord;

import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit pour l'Active Record
 */
public class TestFilm {

    /**
     * Initialise les tables Personne et Film et les peuple avec les tuples de test avant chaque test
     */
    @BeforeEach
    public void setUp() throws SQLException {
        DBConnection.setNomDB("testpersonne");

        // refais les tables dans le bon ordre
        Film.deleteTable();
        Personne.deleteTable();
        Personne.createTable();
        Film.createTable();

        //Personne
        Personne spielberg = new Personne("Spielberg", "Steven");
        spielberg.save();
        Personne scott = new Personne("Scott", "Ridley");
        scott.save();
        Personne kubrick = new Personne("Kubrick", "Stanley");
        kubrick.save();
        Personne fincher = new Personne("Fincher", "David");
        fincher.save();

        //Film 
        new Film("Arche perdue", spielberg).save();
        new Film("Alien", scott).save();
        new Film("Temple Maudit", spielberg).save();
        new Film("Blade Runner", scott).save();
        new Film("Alien3", fincher).save();
        new Film("Fight Club", fincher).save();
        new Film("Orange Mecanique", kubrick).save();
    }

    /**
     * Supprime les tables Film et Personne après chaque test.
     */
    @AfterEach
    public void tearDown() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }

    /**
     * verifie que findById() retourne bien le film correspondant à un id existant
     */
    @Test
    public void testFindByIdExistant() throws SQLException {
        //Init
        Film f1 = Film.findById(1);

        //Asserts
        assertNotNull(f1, "Le film d'id 1 doit exister");
        assertEquals(1, f1.getId());
        assertEquals("Arche perdue", f1.getTitre());
        assertEquals(1, f1.getIdReal());

        //Init
        Film f7 = Film.findById(7);

        //Asserts
        assertNotNull(f7, "Le film d'id 7 doit exister");
        assertEquals(7, f7.getId());
        assertEquals("Orange Mecanique", f7.getTitre());
        assertEquals(3, f7.getIdReal());
    }

    /**
     * verifie que findById() retourne null lorsqu'aucun film ne correspond a l'id
     */
    @Test
    public void testFindByIdInexistant() throws SQLException {
        assertNull(Film.findById(999), "Un id inexistant doit retourner null");
        assertNull(Film.findById(-1), "L'id -1 doit retourner null");
    }

    /**
     * verifie que getRealisateur() retourne bien l'objet Personne correspondant au réalisateur du film.
     */
    @Test
    public void testGetRealisateur() throws SQLException {
        //Init
        Film f1 = Film.findById(1);
        assertNotNull(f1);

        //Action
        Personne real1 = f1.getRealisateur();

        //Asserts
        assertNotNull(real1, "Le réalisateur du film 1 doit exister");
        assertEquals(1, real1.getId());
        assertEquals("Spielberg", real1.getNom());
        assertEquals("Steven", real1.getPrenom());

        //Init
        Film f6 = Film.findById(6);
        assertNotNull(f6);

        //Action
        Personne real6 = f6.getRealisateur();

        //Asserts
        assertNotNull(real6, "Le réalisateur du film 6 doit exister");
        assertEquals(4, real6.getId());
        assertEquals("Fincher", real6.getNom());
        assertEquals("David", real6.getPrenom());
    }

    /**
     * verifie que getRealisateur() retourne null pour un film dont le réalisateur n'est pas en base.
     */
    @Test
    public void testGetRealisateurNonEnBase() throws SQLException {
        Personne inconnu = new Personne("Nolan", "Christopher");
        Film f = new Film("Inception", inconnu);

        assertNull(f.getRealisateur(), "Un réalisateur non enregistré en base doit retourner null");
    }

    /**
     * verifie que save() insère un nouveau film id = -1 et met à jour son id auto-incrémente
     */
    @Test
    public void testSaveNew() throws SQLException {
        //Init
        Personne fincher = Personne.findById(4);
        assertNotNull(fincher);
        Film f = new Film("Seven", fincher);
        assertEquals(-1, f.getId(), "L'id initial doit être -1 avant insertion");

        //Action
        f.save();

        //Asserts
        assertEquals(8, f.getId(), "L'id doit être mis à jour avec la clé auto-incrémentée (8)");
        Film fromDb = Film.findById(f.getId());
        assertNotNull(fromDb, "Le film inséré doit être retrouvé en base");
        assertEquals("Seven", fromDb.getTitre());
        assertEquals(4, fromDb.getIdReal());
    }

    /**
     * Vérifie que save() met à jour un film existant (id != -1).
     */
    @Test
    public void testSaveUpdate() throws SQLException {
        //Init
        Film f = Film.findById(1);
        assertNotNull(f);
        f.setTitre("Les Aventuriers de l'arche perdue");

        //Action
        f.save();

        //Asserts
        assertEquals(1, f.getId(), "L'id ne doit pas changer lors d'un update");
        Film fromDb = Film.findById(1);
        assertNotNull(fromDb);
        assertEquals("Les Aventuriers de l'arche perdue", fromDb.getTitre());
        assertEquals(1, fromDb.getIdReal());
    }

    /**
     * Vérifie que delete() supprime bien le film en base et remet son id à -1.
     */
    @Test
    public void testDeleteExistant() throws SQLException {
        //Init
        Film f = Film.findById(2);
        assertNotNull(f, "Le film d'id 2 doit exister avant suppression");

        //Action
        f.delete();

        //Asserts
        assertEquals(-1, f.getId(), "L'id doit être remis à -1 après delete()");
        assertNull(Film.findById(2), "Le film supprimé ne doit plus être en base");

        // Un second appel sur un objet déjà supprimé ne doit pas échouer
        f.delete();
        assertEquals(-1, f.getId());
    }

    /**
     * Vérifie que delete() sur un film non sauvegardé (id == -1) ne modifie rien.
     */
    @Test
    public void testDeleteNonSauvegarde() throws SQLException {
        Personne spielberg = Personne.findById(1);
        Film f = new Film("Jurassic Park", spielberg);

        f.delete();

        assertEquals(-1, f.getId());
        assertNotNull(Film.findById(1));
    }
}
