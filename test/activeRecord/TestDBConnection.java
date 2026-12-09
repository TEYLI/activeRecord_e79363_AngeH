package activeRecord;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit verifiant le bon fonctionnement du patron Singleton
 * et du changement de base
 */
public class TestDBConnection {

    @BeforeEach
    public void setUp() {
        DBConnection.setNomDB("testpersonne");
    }

    @AfterEach
    public void tearDown() {
        DBConnection.setNomDB("testpersonne");
    }

    /**
     * verifie qu'un seul objet Connection est retourne meme apres plusieurs appels
     */
    @Test
    public void testUniqueConnexion() throws SQLException {
        //Init
        Connection c1 = DBConnection.getConnection();
        Connection c2 = DBConnection.getConnection();

        //Asserts
        assertNotNull(c1);
        assertSame(c1, c2);
    }

    /**
     * verifie que l'objet retourne par getConnection() est bien de type java.sql.Connection
     */
    @Test
    public void testTypeConnexion() throws SQLException {
        //Init
        Object conn = DBConnection.getConnection();

        //Assert
        assertNotNull(conn);
        assertTrue(conn instanceof Connection);
    }

    /**
     * verifie qu'il est possible de changer de base avec setNomDB() et que le
     * Singleton marche bien sur la nouvelle BD
     */
    // la base testpersonne2 doit avoir ete creee avant (phpMyAdmin)
    @Test
    public void testChangementBase() throws SQLException {
        //Init
        Connection c1 = DBConnection.getConnection();
        assertNotNull(c1);

        DBConnection.setNomDB("testpersonne2");
        Connection c2 = DBConnection.getConnection();

        //Asserts
        assertNotNull(c2);
        assertTrue(c2 instanceof Connection);
        assertNotSame(c1, c2);
        assertEquals("testpersonne2", c2.getCatalog());

        Connection c3 = DBConnection.getConnection();
        assertSame(c2, c3);
    }

    /**
     * verifie qu'un appel a setNomDB() entraine la creation d'une nouvelle
     * connexion au prochain appel de getConnection()
     */
    @Test
    public void testSetNomDBRecreeConnexion() throws SQLException {
        //Init
        Connection c1 = DBConnection.getConnection();
        DBConnection.setNomDB("testpersonne");
        Connection c2 = DBConnection.getConnection();

        //Assert
        assertNotSame(c1, c2);
    }
}
