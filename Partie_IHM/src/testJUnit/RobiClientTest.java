package testJUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exercice1_2_3_IHM.RobiClient;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class RobiClientTest {
	private RobiClient client;
	private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
	private final PrintStream originalOut = System.out;

	@BeforeEach
	void setUp() {

		client = new RobiClient(null);

		System.setOut(new PrintStream(outContent));
	}

	@Test
	void testConnect() {
		try {
			client.connect();
			System.out.println("Test de connexion: Succès");
			String output = outContent.toString();
			assertTrue(output.contains("[CLIENT] Connecté au serveur"), "Le message de connexion doit être affiché");
		} catch (Exception e) {
			System.out.println("Test de connexion: Échec - " + e.getMessage());
			fail("La connexion a échoué: " + e.getMessage());
		}
	}

	@Test
	void testSendCommand() {

		try {
			client.connect();
			String command = "TEST_COMMAND";
			client.send(command);
			System.out.println("Test d'envoi de commande: Commande '" + command + "' envoyée");
			String output = outContent.toString();
			assertTrue(output.contains("[CLIENT] Envoyé : " + command), "Le message d'envoi doit contenir la commande");
		} catch (Exception e) {
			System.out.println("Test d'envoi de commande: Échec - " + e.getMessage());
			fail("L'envoi de la commande a échoué: " + e.getMessage());
		}
	}

	@AfterEach
	void restoreSystemOut() {
		System.setOut(originalOut);
	}
}