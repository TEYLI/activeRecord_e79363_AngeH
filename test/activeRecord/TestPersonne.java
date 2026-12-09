package activeRecord;

import java.sql.SQLException;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit pour tester Personne
 */
public class TestPersonne {

    /**
     * init la table Personne et la complete
     */
    @BeforeEach
    public void setUp() throws SQLException {
        DBConnection.setNomDB("testpersonne");
        Film.deleteTable(); // Film a une cle etrangere vers Personne
        Personne.deleteTable();
        Personne.createTable();

        //complet
        new Personne("Spielberg", "Steven").save();
        new Personne("Scott", "Ridley").save();
        new Personne("Kubrick", "Stanley").save();
        new Personne("Fincher", "David").save();
    }

    /**
     * supprime la table Personne apres chaque test
     */
    @AfterEach
    public void tearDown() throws SQLException {
        Personne.deleteTable();
    }

    /**
     * verifie que findAll() retourne bien les 4 personnes presentes dans la base testpersonne
     */
    @Test
    public void testFindAll() throws SQLException {
        //Init
        ArrayList<Personne> personnes = Personne.findAll();

        //Asserts
        assertNotNull(personnes);
        assertEquals(4, personnes.size());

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
     * verifie que findById() retourne bien la personne correspondant a un id existant
     */
    @Test
    public void testFindByIdExistant() throws SQLException {
        //Init
        Personne p1 = Personne.findById(1);

        //Asserts
        assertNotNull(p1);
        assertEquals(1, p1.getId());
        assertEquals("Spielberg", p1.getNom());
        assertEquals("Steven", p1.getPrenom());

        //Init
        Personne p2 = Personne.findById(2);

        //Asserts
        assertNotNull(p2);
        assertEquals(2, p2.getId());
        assertEquals("Scott", p2.getNom());
        assertEquals("Ridley", p2.getPrenom());
    }

    /**
     * verifie que findById() retourne null lorsqu'aucune personne ne correspond a l'id
     */
    @Test
    public void testFindByIdInexistant() throws SQLException {
        //Assert
        assertNull(Personne.findById(999));
        assertNull(Personne.findById(-1));
    }

    /**
     * verifie que findByName() retourne les personnes correspondant a un nom existant
     */
    @Test
    public void testFindByNameExistant() throws SQLException {
        //Init
        ArrayList<Personne> result = Personne.findByName("Fincher");

        //Asserts
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getId());
        assertEquals("Fincher", result.get(0).getNom());
        assertEquals("David", result.get(0).getPrenom());
    }

    /**
     * verifie que findByName() retourne une liste vide pour un nom inexistant
     */
    @Test
    public void testFindByNameInexistant() throws SQLException {
        //Init
        ArrayList<Personne> result = Personne.findByName("Inexistant");

        //Asserts
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * verifie que delete() supprime bien le tuple en base et remet l'id de l'objet a -1
     */
    @Test
    public void testDeleteExistant() throws SQLException {
        //Init
        Personne p1 = Personne.findById(1);
        assertNotNull(p1);

        //Action
        p1.delete();

        //Asserts
        assertEquals(-1, p1.getId());
        assertNull(Personne.findById(1));
        assertEquals(3, Personne.findAll().size());

        p1.delete();
        assertEquals(-1, p1.getId());
        assertEquals(3, Personne.findAll().size());
    }

    /**
     * verifie que delete() sur une personne non presente en base (id == -1) ne modifie pas la table
     */
    @Test
    public void testDeleteNonSauvegarde() throws SQLException {
        //Init
        Personne p = new Personne("Nolan", "Christopher");

        //Action
        p.delete();

        //Asserts
        assertEquals(-1, p.getId());
        assertEquals(4, Personne.findAll().size());
    }

    /**
     * verifie que save() insere une nouvelle personne (id == -1) et met a jour son id auto-incremente
     */
    @Test
    public void testSaveNew() throws SQLException {
        //Init
        Personne p = new Personne("Nolan", "Christopher");
        assertEquals(-1, p.getId());

        //Action
        p.save();

        //Asserts
        assertEquals(5, p.getId());
        assertEquals(5, Personne.findAll().size());

        Personne fromDb = Personne.findById(p.getId());
        assertNotNull(fromDb);
        assertEquals("Nolan", fromDb.getNom());
        assertEquals("Christopher", fromDb.getPrenom());
    }

    /**
     * verifie que save() met a jour un tuple existant (id != -1) sans creer de doublon
     */
    @Test
    public void testSaveUpdate() throws SQLException {
        //Init
        Personne p = Personne.findById(2);
        assertNotNull(p);
        p.setNom("R_i_d_l_e_y");
        p.setPrenom("S_c_o_t_t");

        //Action
        p.save();

        //Asserts
        assertEquals(2, p.getId());
        assertEquals(4, Personne.findAll().size());

        Personne fromDb = Personne.findById(2);
        assertNotNull(fromDb);
        assertEquals("R_i_d_l_e_y", fromDb.getNom());
        assertEquals("S_c_o_t_t", fromDb.getPrenom());
    }
}
