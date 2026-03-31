package testJUnit;

import java.io.*;
import java.net.Socket;

import org.junit.BeforeClass;
import org.junit.AfterClass;
import org.junit.Test;

import exercice1_2_3_IHM.RobiServer;

public class RobiServerTest {

	private static Thread serverThread;

	// Démarre le serveur dans un thread séparé
	@BeforeClass
	public static void startServer() {
		serverThread = new Thread(() -> {
			try {
				RobiServer.main(null);
			} catch (IOException e) {
				e.printStackTrace();
			}
		});
		serverThread.setDaemon(true);
		serverThread.start();

		// Attendre que le serveur soit prêt
		try {
			Thread.sleep(1000);
		} catch (InterruptedException ignored) {
		}
	}

	// Arrêter le serveur après les tests
	@AfterClass
	public static void stopServer() {

		System.out.println("Le serveur a été arrêté (ou vous devez ajouter du code pour l'arrêter).");
	}

	// Tester la commande SEND avec un script simple
	@Test
	public void testSendScriptCreateRobi() {
		try (Socket socket = new Socket("localhost", 8000)) {
			PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

			out.println("SEND:create robi");
			String response = in.readLine();

			System.out.println("Réponse du serveur pour SEND:create robi : " + response);

		} catch (IOException e) {
			System.out.println("Erreur de communication avec le serveur : " + e.getMessage());
		}
	}

	// Tester la commande EXEC_TOUT
	@Test
	public void testExecTout() {
		try (Socket socket = new Socket("localhost", 8000)) {
			PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

			out.println("EXEC_TOUT");
			String response = in.readLine();

			System.out.println("Réponse du serveur pour EXEC_TOUT : " + response);
			// La réponse devrait être une image encodée en base64 ou un message d'erreur

		} catch (IOException e) {
			System.out.println("Erreur de communication avec le serveur : " + e.getMessage());
		}
	}

	// Tester la commande EXEC_PAS_A_PAS
	@Test
	public void testExecPasAPas() {
		try (Socket socket = new Socket("localhost", 8000)) {
			PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

			out.println("EXEC_PAS_A_PAS");
			String response = in.readLine();

			System.out.println("Réponse du serveur pour EXEC_PAS_A_PAS : " + response);
			// La réponse devrait être l'image en base64 ou un message d'erreur

		} catch (IOException e) {
			System.out.println("Erreur de communication avec le serveur : " + e.getMessage());
		}
	}

	// Tester la commande SEND_BLOCK
	@Test
	public void testSendBlock() {
		try (Socket socket = new Socket("localhost", 8000)) {
			PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

			// Envoi d'un script multi-lignes
			out.println("SEND_BLOCK");
			out.println("create robi");
			out.println("END_SCRIPT");
			String response = in.readLine();

			System.out.println("Réponse du serveur pour SEND_BLOCK : " + response);

		} catch (IOException e) {
			System.out.println("Erreur de communication avec le serveur : " + e.getMessage());
		}
	}

	// Tester une commande inconnue
	@Test
	public void testUnknownCommand() {
		try (Socket socket = new Socket("localhost", 8000)) {
			PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

			out.println("COMMANDE");
			String response = in.readLine();

			System.out.println("Réponse du serveur pour commande inconnue : " + response);

		} catch (IOException e) {
			System.out.println("Erreur de communication avec le serveur : " + e.getMessage());
		}
	}
}
