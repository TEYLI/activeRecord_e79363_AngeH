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

    /**
     * verifie que findById() retourne bien la personne correspondant à un id existant
     */
    @Test
    public void testFindByIdExistant() throws SQLException {
        Personne p1 = Personne.findById(1);
        assertNotNull(p1, "La personne d'id 1 doit exister");
        assertEquals(1, p1.getId());
        assertEquals("Spielberg", p1.getNom());
        assertEquals("Steven", p1.getPrenom());

        Personne p2 = Personne.findById(2);
        assertNotNull(p2, "La personne d'id 2 doit exister");
        assertEquals(2, p2.getId());
        assertEquals("Scott", p2.getNom());
        assertEquals("Ridley", p2.getPrenom());
    }

    /**
     * verifie que findById() retourne null lorsqu'aucune personne ne correspond à l'id
     */
    @Test
    public void testFindByIdInexistant() throws SQLException {
        assertNull(Personne.findById(999), "Un id inexistant doit retourner null");
        assertNull(Personne.findById(-1), "L'id -1 doit retourner null");
    }
}
