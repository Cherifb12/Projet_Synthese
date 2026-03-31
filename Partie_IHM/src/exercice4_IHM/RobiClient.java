package exercice4_IHM;

import javafx.scene.image.Image;

import java.io.*;
import java.net.Socket;

public class RobiClient {
	private Socket socket;
	private PrintWriter out;
	private BufferedReader in;
	private ClientController controller;

	/**
	 * Une classe représentant un client réseau qui se connecte à un serveur pour
	 * envoyer des commandes et recevoir des réponses. Utilisée dans une application
	 * avec une interface graphique contrôlée par un ClientController.
	 */
	public RobiClient(ClientController controller) {
		this.controller = controller;
	}

	public void connect() {
		try {
			socket = new Socket("localhost", 8000); // Connexion au serveur local sur le port 8000
			out = new PrintWriter(socket.getOutputStream(), true); // Flux de sortie avec auto-flush
			in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // Flux d’entrée
			System.out.println("[CLIENT] Connecté au serveur");
			new Thread(this::listen).start(); // Lance un thread pour écouter les réponses du serveur
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur connexion : " + e.getMessage());
		}
	}

	public void send(String command) {
		out.println(command); // Envoie la commande via le flux de sortie
		System.out.println("[CLIENT] Envoyé : " + command);
	}

	public void sendScriptBlock(String script) {
		try {
			out.println("SEND_BLOCK"); // Indique au serveur qu’un bloc de script commence
			for (String line : script.split("\\R")) {
				out.println(line); // Envoie chaque ligne individuellement
			}
			out.println("END_SCRIPT");
			System.out.println("[CLIENT] Script multi-ligne envoyé");
		} catch (Exception e) {
			System.err.println("[CLIENT] Erreur envoi script bloc : " + e.getMessage());
		}
	}

	private void listen() {
		try {
			String response;

			// Boucle pour lire les réponses tant que la connexion est active
			while ((response = in.readLine()) != null) {
				System.out.println("[CLIENT] Reçu : " + response.substring(0, Math.min(response.length(), 50)) + "...");
				controller.handleResponse(response); // Transférer toute réponse au controller
			}
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur réception : " + e.getMessage());
		}
	}
}