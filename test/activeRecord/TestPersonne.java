package activeRecord;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit pour tester personne
 */
public class TestPersonne {

    /**
     * init la table Personne et la complete
     */
    @BeforeEach
    public void setUp() throws SQLException {
        DBConnection.setNomDB("testpersonne");
        // supprime la table Film résiduelle éventuelle (clé étrangère sur Personne)
        try (Statement stmt = DBConnection.getConnection().createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS Film;");
        }
        //init table
        Personne.deleteTable();
        Personne.createTable();

        //complet
        new Personne("Spielberg", "Steven").save();
        new Personne("Scott", "Ridley").save();
        new Personne("Kubrick", "Stanley").save();
        new Personne("Fincher", "David").save();
    }

    /**
     * supprime la table Personne après chaque test
     */
    @AfterEach
    public void tearDown() throws SQLException {
        Personne.deleteTable();
    }

    /**
     * verifie la methode findAll() retourne bien les 4 personnes presente dans la base testpersonne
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
        //init
        Personne p1 = Personne.findById(1);

        //Asserts
        assertNotNull(p1, "La personne d'id 1 doit exister");
        assertEquals(1, p1.getId());
        assertEquals("Spielberg", p1.getNom());
        assertEquals("Steven", p1.getPrenom());

        //Init
        Personne p2 = Personne.findById(2);

        //Asserts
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
        //Assert
        assertNull(Personne.findById(999), "Un id inexistant doit retourner null");
        assertNull(Personne.findById(-1), "L'id -1 doit retourner null");
    }

    /**
     * verifie que findbyname retourne les personne correspondant a un nom existant
     */
    @Test
    public void testFindByNameExistant() throws SQLException {
        //Init
        ArrayList<Personne> result = Personne.findByName("Fincher");

        //Asserts
        assertNotNull(result, "La liste retournée ne doit pas être nulle");
        assertEquals(1, result.size(), "Il doit y avoir exactement 1 personne nommée Fincher");
        assertEquals(4, result.get(0).getId());
        assertEquals("Fincher", result.get(0).getNom());
        assertEquals("David", result.get(0).getPrenom());
    }

    /**
     * Vérifie que findByName retourne une liste vide pour un nom inexistant
     */
    @Test
    public void testFindByNameInexistant() throws SQLException {
        //Init
        ArrayList<Personne> result = Personne.findByName("Inexistant");

        //Asserts
        assertNotNull(result, "La liste retournée ne doit pas être nulle");
        assertTrue(result.isEmpty(), "La liste doit être vide pour un nom inexistant");
    }

    /**
     * verifie que delete() supprime bien le tuple en base,remet l'id de l'objet à -1
     */
    @Test
    public void testDeleteExistant() throws SQLException {
        //Init
        Personne p1 = Personne.findById(1);
        assertNotNull(p1, "La personne d'id 1 doit exister avant suppression");

        //Action
        p1.delete();

        //Asserts
        assertEquals(-1, p1.getId(), "L'id doit être remis à -1 après delete()");
        assertNull(Personne.findById(1), "La personne supprimée ne doit plus être en base");
        assertEquals(3, Personne.findAll().size(), "Il ne doit rester que 3 personnes en base");

        // Un second appel à delete() sur l'objet déjà supprimé (id == -1) ne doit rien modifier
        p1.delete();
        assertEquals(-1, p1.getId());
        assertEquals(3, Personne.findAll().size());
    }

    /**
     * Vérifie que delete() sur une personne non présente en base (id == -1) ne modifie pas la table
     */
    @Test
    public void testDeleteNonSauvegarde() throws SQLException {
        //Init
        Personne p = new Personne("Nolan", "Christopher");

        //Action
        p.delete();

        //Asserts
        assertEquals(-1, p.getId(), "L'id doit rester à -1");
        assertEquals(4, Personne.findAll().size(), "La table doit toujours contenir les 4 personnes");
    }

    /**
     * verifie que save() insère une nouvelle personne (id == -1) et met à jour son id auto-incrémenté
     */
    @Test
    public void testSaveNew() throws SQLException {
        //Init
        Personne p = new Personne("Nolan", "Christopher");
        assertEquals(-1, p.getId(), "L'id initial doit être -1 avant insertion");

        //Action
        p.save();

        //Asserts
        assertEquals(5, p.getId(), "L'id doit être mis à jour avec la clé auto-incrémentée (5)");
        assertEquals(5, Personne.findAll().size(), "La table doit maintenant contenir 5 personnes");

        Personne fromDb = Personne.findById(p.getId());
        assertNotNull(fromDb, "La personne insérée doit être retrouvée en base");
        assertEquals("Nolan", fromDb.getNom());
        assertEquals("Christopher", fromDb.getPrenom());
    }

    /**
     * verifie que save() met à jour un tuple existant (id != -1) sans creer de doublon
     */
    @Test
    public void testSaveUpdate() throws SQLException {
        //Init
        Personne p = Personne.findById(2);
        assertNotNull(p, "La personne d'id 2 doit exister");
        p.setNom("R_i_d_l_e_y");
        p.setPrenom("S_c_o_t_t");

        //Action
        p.save();

        //Asserts
        assertEquals(2, p.getId(), "L'id ne doit pas changer lors d'un update");
        assertEquals(4, Personne.findAll().size(), "Le nombre de tuples doit rester 4");

        Personne fromDb = Personne.findById(2);
        assertNotNull(fromDb);
        assertEquals("R_i_d_l_e_y", fromDb.getNom());
        assertEquals("S_c_o_t_t", fromDb.getPrenom());
    }
}
