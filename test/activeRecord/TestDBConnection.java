package activeRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test junit vérifiant le bon fonctionnement du patron Singleton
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
     * Vérifie qu'un seul objet Connection est retourner même après plusieurs appels.
     */
    @Test
    public void testUniqueConnexion() throws SQLException {
        //Init
        Connection c1 = DBConnection.getConnection();
        Connection c2 = DBConnection.getConnection();

        //Asserts
        assertNotNull(c1, "La connexion ne doit pas être nulle");
        assertSame(c1, c2, "getConnection() doit retourner exactement la même instance de Connection");
    }

    /**
     * Vérifie que l'objet retourné par getConnection() est bien de type java.sql.Connection.
     */
    @Test
    public void testTypeConnexion() throws SQLException {
        //Init
        Object conn = DBConnection.getConnection();

        //Assert
        assertNotNull(conn, "La connexion ne doit pas être nulle");
        assertInstanceOf(Connection.class, conn, "L'objet retourné doit être de type java.sql.Connection");
    }

    /**
     * Vérifie qu'il est possible de changer de base avec setNomDB() et que le
     * Singleton marche bien sur la nouv BD
     */
    @Test
    public void testChangementBase() throws SQLException {
        //Init
        Connection c1 = DBConnection.getConnection();
        assertNotNull(c1, "La connexion initiale ne doit pas être nulle");

        
        //on verifie que la bd existe bien
        try (Statement stmt = c1.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS testpersonne2");
        }

        DBConnection.setNomDB("testpersonne2");
        Connection c2 = DBConnection.getConnection();

        //Asserts
        assertNotNull(c2, "La nouvelle connexion ne doit pas être nulle");
        assertInstanceOf(Connection.class, c2, "La nouvelle connexion doit être de type java.sql.Connection");
        assertNotSame(c1, c2, "Un changement de base doit créer une nouvelle instance de Connection");
        assertTrue("testpersonne2".equalsIgnoreCase(c2.getCatalog()),
                "La connexion doit pointer sur la base testpersonne2");
        assertNotEquals(c1.getCatalog(), c2.getCatalog(),
                "Le nom de la base active doit avoir changé");

        Connection c3 = DBConnection.getConnection();
        assertSame(c2, c3, "Le Singleton doit aussi retourner la même instance sur la seconde base");
    }

    /**
     * Vérifie qu'un appel à setNomDB() entraîne la création d'une nouvelle
     * connexion au prochain appel de getConnection(), même avec le même nom.
     */
    @Test
    public void testSetNomDBRecreeConnexion() throws SQLException {
        //init
        Connection c1 = DBConnection.getConnection();
        DBConnection.setNomDB("testpersonne");
        Connection c2 = DBConnection.getConnection();

        //Assert
        assertNotSame(c1, c2, "setNomDB() doit forcer la création d'une nouvelle connexion au prochain getConnection()");
    }
}
