package activeRecord;

import java.sql.SQLException;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit pour l'Active Record Film
 */
public class TestFilm {

    /**
     * initialise les tables Personne et Film et les peuple avant chaque test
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
     * supprime les tables Film et Personne apres chaque test
     */
    @AfterEach
    public void tearDown() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }

    /**
     * verifie que findById() retourne bien le film correspondant a un id existant
     */
    @Test
    public void testFindByIdExistant() throws SQLException {
        //Init
        Film f1 = Film.findById(1);

        //Asserts
        assertNotNull(f1);
        assertEquals(1, f1.getId());
        assertEquals("Arche perdue", f1.getTitre());
        assertEquals(1, f1.getIdReal());

        //Init
        Film f7 = Film.findById(7);

        //Asserts
        assertNotNull(f7);
        assertEquals(7, f7.getId());
        assertEquals("Orange Mecanique", f7.getTitre());
        assertEquals(3, f7.getIdReal());
    }

    /**
     * verifie que findById() retourne null lorsqu'aucun film ne correspond a l'id
     */
    @Test
    public void testFindByIdInexistant() throws SQLException {
        assertNull(Film.findById(999));
        assertNull(Film.findById(-1));
    }

    /**
     * verifie que getRealisateur() retourne bien l'objet Personne correspondant au realisateur du film
     */
    @Test
    public void testGetRealisateur() throws SQLException {
        //Init
        Film f1 = Film.findById(1);
        assertNotNull(f1);

        //Action
        Personne real1 = f1.getRealisateur();

        //Asserts
        assertNotNull(real1);
        assertEquals(1, real1.getId());
        assertEquals("Spielberg", real1.getNom());
        assertEquals("Steven", real1.getPrenom());

        //Init
        Film f6 = Film.findById(6);
        assertNotNull(f6);

        //Action
        Personne real6 = f6.getRealisateur();

        //Asserts
        assertNotNull(real6);
        assertEquals(4, real6.getId());
        assertEquals("Fincher", real6.getNom());
        assertEquals("David", real6.getPrenom());
    }

    /**
     * verifie que getRealisateur() retourne null pour un film dont le realisateur n'est pas en base
     */
    @Test
    public void testGetRealisateurNonEnBase() throws SQLException {
        Personne inconnu = new Personne("Nolan", "Christopher");
        Film f = new Film("Inception", inconnu);

        assertNull(f.getRealisateur());
    }

    /**
     * verifie que save() insere un nouveau film (id == -1) et met a jour son id auto-incremente
     */
    @Test
    public void testSaveNew() throws SQLException, RealisateurAbsentException {
        //Init
        Personne fincher = Personne.findById(4);
        assertNotNull(fincher);
        Film f = new Film("Seven", fincher);
        assertEquals(-1, f.getId());

        //Action
        f.save();

        //Asserts
        assertEquals(8, f.getId());
        Film fromDb = Film.findById(f.getId());
        assertNotNull(fromDb);
        assertEquals("Seven", fromDb.getTitre());
        assertEquals(4, fromDb.getIdReal());
    }

    /**
     * verifie que save() met a jour un film existant (id != -1)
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
        assertEquals(1, f.getId());
        Film fromDb = Film.findById(1);
        assertNotNull(fromDb);
        assertEquals("Les Aventuriers de l'arche perdue", fromDb.getTitre());
        assertEquals(1, fromDb.getIdReal());
    }

    /**
     * verifie que delete() supprime bien le film en base et remet son id a -1
     */
    @Test
    public void testDeleteExistant() throws SQLException {
        //Init
        Film f = Film.findById(2);
        assertNotNull(f);

        //Action
        f.delete();

        //Asserts
        assertEquals(-1, f.getId());
        assertNull(Film.findById(2));

        f.delete();
        assertEquals(-1, f.getId());
    }

    /**
     * verifie que delete() sur un film non sauvegarde (id == -1) ne modifie rien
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
     * verifie que save() leve RealisateurAbsentException si le realisateur n'est pas en base (id == -1)
     */
    @Test
    public void testSaveRealisateurHorsBase() throws SQLException {
        //Init
        Personne nolan = new Personne("Nolan", "Christopher");
        Film f = new Film("Inception", nolan);

        //Action & Assert
        try {
            f.save();
            fail("une RealisateurAbsentException aurait du etre levee");
        } catch (RealisateurAbsentException e) {
            assertEquals(-1, f.getId());
        }
    }

    /**
     * verifie que findByRealisateur() retourne bien tous les films d'un realisateur existant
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
        assertEquals(2, filmsSpielberg.size());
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
        assertEquals(1, filmsKubrick.size());
        assertEquals(7, filmsKubrick.get(0).getId());
        assertEquals("Orange Mecanique", filmsKubrick.get(0).getTitre());
    }

    /**
     * verifie que findByRealisateur() retourne une liste vide pour un realisateur sans film
     */
    @Test
    public void testFindByRealisateurSansFilm() throws SQLException {
        Personne nolan = new Personne("Nolan", "Christopher");
        nolan.save();

        ArrayList<Film> films = Film.findByRealisateur(nolan);

        assertNotNull(films);
        assertTrue(films.isEmpty());
    }

    /**
     * verifie que findByRealisateur() retourne une liste vide pour une personne hors base
     */
    @Test
    public void testFindByRealisateurHorsBase() throws SQLException {
        Personne horsBase = new Personne("Inconnu", "Test");

        ArrayList<Film> filmsHorsBase = Film.findByRealisateur(horsBase);
        assertNotNull(filmsHorsBase);
        assertTrue(filmsHorsBase.isEmpty());
    }

    /**
     * verifie le comportement d'un Film construit a partir d'une Personne hors base
     * puis apres sauvegarde de cette Personne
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
            fail("save() doit lever RealisateurAbsentException pour un realisateur hors base");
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

        // Un nouveau film construit apres nolan.save() peut bien etre sauvegarde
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
     * verifie que la suppression d'un Film ne supprime pas son realisateur de la table Personne
     */
    @Test
    public void testInteractionDeleteFilmConservePersonne() throws SQLException {
        //Init
        Film f = Film.findById(7);
        assertNotNull(f);

        //Action
        f.delete();

        //Asserts
        assertNull(Film.findById(7));
        Personne kubrick = Personne.findById(3);
        assertNotNull(kubrick);
        assertTrue(Film.findByRealisateur(kubrick).isEmpty());
    }

    /**
     * verifie l'interaction de cle etrangere lors de la suppression d'une Personne
     * qui possede encore des films, puis apres suppression de ses films
     */
    @Test
    public void testInteractionDeletePersonneAvecFilms() throws SQLException {
        //Init : Spielberg id 1 a 2 films en base
        Personne spielberg = Personne.findById(1);
        assertNotNull(spielberg);

        // Tant que ses films existent la contrainte de cle etrangere empeche la suppression
        try {
            spielberg.delete();
            fail("Supprimer une personne referencee par des films doit lever une SQLException");
        } catch (SQLException e) {
            assertEquals(1, spielberg.getId());
        }

        // Apres suppression de tous ses films la suppression de la personne reussit
        for (Film f : Film.findByRealisateur(spielberg)) {
            f.delete();
        }
        spielberg.delete();

        assertEquals(-1, spielberg.getId());
        assertNull(Personne.findById(1));
    }
}
