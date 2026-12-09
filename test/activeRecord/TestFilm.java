package activeRecord;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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
    public void setUp() throws SQLException, RealisateurAbsentException {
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
    public void testSaveNew() throws SQLException, RealisateurAbsentException {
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
    public void testSaveUpdate() throws SQLException, RealisateurAbsentException {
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

    /**
     * verif que save() lève RealisateurAbsentException si le réalisateur n'est pas en base id=-1.
     */
    @Test
    public void testSaveRealisateurHorsBase() {
        //Init la personne est hors bd
        Personne nolan = new Personne("Nolan", "Christopher");
        Film f = new Film("Inception", nolan);

        //action et Assert
        assertThrows(RealisateurAbsentException.class, f::save,
                "save() doit lever RealisateurAbsentException lorsque id_real vaut -1");
        assertEquals(-1, f.getId(), "L'id du film doit rester à -1 en cas d'échec");
    }

    /**
     * Vérifie que save() lève RealisateurAbsentException si le réalisateur passé au constructeur est null.
     */
    @Test
    public void testSaveRealisateurNull() {
        Film f = new Film("Sans realisateur", null);

        assertThrows(RealisateurAbsentException.class, f::save,
                "save() doit lever RealisateurAbsentException lorsque le réalisateur est null");
        assertEquals(-1, f.getId());
    }

    /**
     * verif que la mise à jour update via save() leve aussi RealisateurAbsentException si id  du reali vaut -1.
     */
    @Test
    public void testUpdateRealisateurAbsent() throws SQLException {
        //Init
        try (Statement stmt = DBConnection.getConnection().createStatement()) {
            stmt.executeUpdate("INSERT INTO Film (titre, id_rea) VALUES ('Film orphelin', NULL);");
        }
        Film f = Film.findById(8);
        assertNotNull(f);
        assertEquals(-1, f.getIdReal());

        f.setTitre("Nouveau titre");

        //Action & Assert
        assertThrows(RealisateurAbsentException.class, f::save,
                "update() via save() doit lever RealisateurAbsentException lorsque id_real vaut -1");
    }

    /**
     * Vérifie que findByRealisateur() retourne bien tous les films d'un réalisateur existant
     */
    @Test
    public void testFindByRealisateurExistant() throws SQLException {
        //Init
        Personne spielberg = Personne.findById(1);
        assertNotNull(spielberg);

        //Action
        ArrayList<Film> filmsSpielberg = Film.findByRealisateur(spielberg);

        //Asserts
        assertNotNull(filmsSpielberg);
        assertEquals(2, filmsSpielberg.size(), "Spielberg doit avoir 2 films");
        assertEquals(1, filmsSpielberg.get(0).getId());
        assertEquals("Arche perdue", filmsSpielberg.get(0).getTitre());
        assertEquals(3, filmsSpielberg.get(1).getId());
        assertEquals("Temple Maudit", filmsSpielberg.get(1).getTitre());

        //Init
        Personne kubrick = Personne.findById(3);
        assertNotNull(kubrick);

        //Action
        ArrayList<Film> filmsKubrick = Film.findByRealisateur(kubrick);

        //Asserts
        assertEquals(1, filmsKubrick.size(), "Kubrick doit avoir 1 film");
        assertEquals(7, filmsKubrick.get(0).getId());
        assertEquals("Orange Mecanique", filmsKubrick.get(0).getTitre());
    }

    /**
     * Vérif que findByRealisateur() retourne une liste vide pour un réalisateur sans film
     */
    @Test
    public void testFindByRealisateurSansFilm() throws SQLException {
        Personne nolan = new Personne("Nolan", "Christopher");
        nolan.save();

        ArrayList<Film> films = Film.findByRealisateur(nolan);

        assertNotNull(films);
        assertTrue(films.isEmpty(), "Un réalisateur sans film doit retourner une liste vide");
    }

    /**
     * Vérifie que findByRealisateur() retourne une liste vide pour une personne hors base ou null.
     */
    @Test
    public void testFindByRealisateurHorsBaseOuNull() throws SQLException {
        Personne horsBase = new Personne("Inconnu", "Test");

        ArrayList<Film> filmsHorsBase = Film.findByRealisateur(horsBase);
        assertNotNull(filmsHorsBase);
        assertTrue(filmsHorsBase.isEmpty());

        ArrayList<Film> filmsNull = Film.findByRealisateur(null);
        assertNotNull(filmsNull);
        assertTrue(filmsNull.isEmpty());
    }

    /**
     * verifie le comportement d'un Film construit à partir d'une Personne hors base
     * puis après sauvegarde de cette Personne
     */
    @Test
    public void testInteractionPersonneHorsBasePuisSauvegardee() throws SQLException, RealisateurAbsentException {
        //Init 
        Personne nolan = new Personne("Nolan", "Christopher");
        Film filmAvantSave = new Film("Inception", nolan);

        //Asserts avant sauvegarde de la personne
        assertEquals(-1, filmAvantSave.getIdReal());
        assertNull(filmAvantSave.getRealisateur());
        try {
            filmAvantSave.save();
            fail("save() doit lever RealisateurAbsentException pour un réalisateur hors base");
        } catch (RealisateurAbsentException e) {
            // Comportement attendu
        }

        // Sauvegarde de la personne en base
        nolan.save();
        assertTrue(nolan.getId() > 0);

        try {
            filmAvantSave.save();
            fail("Le film construit avant la sauvegarde de la personne garde id_real == -1");
        } catch (RealisateurAbsentException e) {
            // Comportement attendu
        }

        // Un nouveau film construit après nolan.save() peut bien être sauvegardé
        Film filmApresSave = new Film("Interstellar", nolan);
        filmApresSave.save();
        assertTrue(filmApresSave.getId() > 0);

        Personne real = filmApresSave.getRealisateur();
        assertNotNull(real);
        assertEquals(nolan.getId(), real.getId());
        assertEquals("Nolan", real.getNom());
        assertEquals("Christopher", real.getPrenom());
    }

    /**
     * verifie que la suppression d'un Film ne supprime pas son réalisateur de la table Personne (Q12.4).
     */
    @Test
    public void testInteractionDeleteFilmConservePersonne() throws SQLException {
        //Init
        Film f = Film.findById(7);
        assertNotNull(f);

        //Action
        f.delete();

        //Asserts
        assertNull(Film.findById(7), "Le film doit être supprimé");
        Personne kubrick = Personne.findById(3);
        assertNotNull(kubrick, "Le réalisateur doit rester présent dans la table Personne");
        assertTrue(Film.findByRealisateur(kubrick).isEmpty(), "Kubrick ne doit plus avoir de film");
    }

    /**
     * verif l'interaction de clé étrangère lors de la suppression d'une Personne
     * qui possède encore des films, puis après suppression de ses films (Q12.4).
     */
    @Test
    public void testInteractionDeletePersonneAvecFilms() throws SQLException {
        //Init : Spielberg id 1 a 2 films en base
        Personne spielberg = Personne.findById(1);
        assertNotNull(spielberg);

        // Tant que ses films existent la contrainte de clé étrangère empêche la suppression
        try {
            spielberg.delete();
            fail("Supprimer une personne référencée par des films doit lever une SQLException");
        } catch (SQLException e) {
            // Comportement attendu : contrainte de clé étrangère
            assertEquals(1, spielberg.getId(), "L'id ne doit pas être remis à -1 en cas d'échec SQL");
        }

        // Après suppression de tous ses films la suppression de la personne réussit
        for (Film f : Film.findByRealisateur(spielberg)) {
            f.delete();
        }
        spielberg.delete();

        assertEquals(-1, spielberg.getId());
        assertNull(Personne.findById(1), "La personne doit être supprimée une fois ses films supprimés");
    }
}
