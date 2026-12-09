package activeRecord;

import java.sql.SQLException;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit pour tester personne
 */
public class TestPersonne {

    @BeforeEach
    public void setUp() {
        DBConnection.setNomDB("testpersonne");
    }

    /**
     * verfie la methode findAll() retourne bien les 4 personnes présentes dans la base testpersonne.
     */
    @Test
    public void testFindAll() throws SQLException {
        //Init
        ArrayList<Personne> personnes = Personne.findAll();

        //Asserts
        assertNotNull(personnes, "La liste retournée ne doit pas être nulle");
        assertEquals(4, personnes.size(), "La table Personne doit contenir 4 personnes");

        assertEquals(1, personnes.get(0).getId());
        assertEquals("Spielberg", personnes.get(0).getNom());
        assertEquals("Steven", personnes.get(0).getPrenom());

        assertEquals(2, personnes.get(1).getId());
        assertEquals("Scott", personnes.get(1).getNom());
        assertEquals("Ridley", personnes.get(1).getPrenom());

        assertEquals(3, personnes.get(2).getId());
        assertEquals("Kubrick", personnes.get(2).getNom());
        assertEquals("Stanley", personnes.get(2).getPrenom());

        assertEquals(4, personnes.get(3).getId());
        assertEquals("Fincher", personnes.get(3).getNom());
        assertEquals("David", personnes.get(3).getPrenom());
    }
}
