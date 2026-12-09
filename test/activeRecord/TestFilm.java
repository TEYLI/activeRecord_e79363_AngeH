package activeRecord;

import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit pour l'Active Record
 */
public class TestFilm {

    @BeforeEach
    public void setUp() {
        DBConnection.setNomDB("testpersonne");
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
}
