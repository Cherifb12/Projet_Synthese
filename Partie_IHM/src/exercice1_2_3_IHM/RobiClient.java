package exercice1_2_3_IHM;

import javafx.scene.image.Image;
import java.io.*;
import java.net.Socket;

public class RobiClient {
	private Socket socket;
	private PrintWriter out;
	private BufferedReader in;
	private ClientController controller;

	/**
	 * Classe représentant un client réseau qui se connecte à un serveur pour
	 * envoyer des commandes ou scripts et recevoir des réponses, notamment des
	 * images encodées en Base64 à afficher via un contrôleur.
	 */
	public RobiClient(ClientController controller) {
		this.controller = controller;
	}

	/**
	 * Établit une connexion avec le serveur sur localhost au port 8000. Initialise
	 * les flux d’entrée/sortie et lance un thread pour écouter les réponses.
	 */
	public void connect() {
		try {
			socket = new Socket("localhost", 8000); // Connexion au serveur local sur le port 8000
			out = new PrintWriter(socket.getOutputStream(), true); // Flux de sortie avec auto-flush
			in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // Flux d’entrée
			System.out.println("[CLIENT] Connecté au serveur");
			new Thread(this::listen).start(); // Lance un thread pour écouter les réponses
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur connexion : " + e.getMessage());
		}
	}

	public void send(String command) {
		out.println(command);
		System.out.println("[CLIENT] Envoyé : " + command);
	}

	/**
	 * Envoie un script multi-ligne au serveur sous forme de bloc. Utilise
	 * "SEND_BLOCK" comme marqueur de début et "END_SCRIPT" comme marqueur de fin.
	 * 
	 * @param script Le script à envoyer, pouvant contenir plusieurs lignes
	 */
	public void sendScriptBlock(String script) {
		try {
			out.println("SEND_BLOCK");
			for (String line : script.split("\\R")) { // \\R = toute fin de ligne
				out.println(line);
			}
			out.println("END_SCRIPT");
			System.out.println("[CLIENT] Script multi-ligne envoyé");
		} catch (Exception e) {
			System.err.println("[CLIENT] Erreur envoi script bloc : " + e.getMessage());
		}
	}

	/**
	 * Écoute en continu les réponses du serveur dans un thread séparé. Traite les
	 * réponses comme des images Base64 (si ce n’est ni "OK" ni "ERROR"), ou logue
	 * les erreurs.
	 */
	private void listen() {
		try {
			String response;
			// Boucle pour lire les réponses tant que la connexion est active
			while ((response = in.readLine()) != null) {
				// Affiche un aperçu de la réponse (limité à 50 caractères pour lisibilité)
				System.out.println("[CLIENT] Reçu : " + response.substring(0, Math.min(response.length(), 50)) + "...");
				if (!response.equals("OK") && !response.startsWith("ERROR")) {
					displayImage(response);
				} else if (response.startsWith("ERROR")) {
					System.out.println("[CLIENT] Erreur reçue : " + response);
				}
			}
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur réception : " + e.getMessage());
		}
	}

	/**
	 * Décode une chaîne Base64 en image et la passe au contrôleur pour affichage.
	 * 
	 * @param base64 La chaîne Base64 représentant une image
	 */
	private void displayImage(String base64) {
		try {
			System.out.println("[CLIENT] Tentative d'affichage de l'image, taille base64 : " + base64.length());
			byte[] bytes = java.util.Base64.getDecoder().decode(base64); // Décode la chaîne Base64 en tableau d’octets
			Image image = new Image(new ByteArrayInputStream(bytes)); // Crée une image JavaFX à partir des octets
			controller.setImage(image);
			System.out.println("[CLIENT] Image affichée avec succès");
		} catch (Exception e) {
			System.err.println("[CLIENT] Erreur affichage image : " + e.getMessage());
		}
	}
}