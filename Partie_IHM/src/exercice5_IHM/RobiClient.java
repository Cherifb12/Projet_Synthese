package exercice5_IHM;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Client pour la communication avec le serveur ROBI. Gère la connexion réseau,
 * l'envoi de commandes et la réception des réponses.
 *
 * <p>
 * Cette classe est le composant réseau de l'application cliente, responsable de
 * :
 * </p>
 * <ul>
 * <li>Établir la connexion avec le serveur</li>
 * <li>Envoyer des scripts et commandes</li>
 * <li>Recevoir et traiter les réponses</li>
 * <li>Transmettre les résultats au contrôleur</li>
 * </ul>
 *
 */
public class RobiClient {
	// Socket de connexion au serveur
	private Socket socket;
	// flux de sortie pour envoyer des données au serveur
	private PrintWriter out;
	// Flux d'entrée pour recevoir des données du serveur

	private BufferedReader in;
	// Référence au contrôleur pour mettre à jour l'interface
	private ClientController controller;

	/**
	 * Constructeur du client ROBI.
	 * 
	 * @param controller Le contrôleur principal à notifier des réponses
	 */

	public RobiClient(ClientController controller) {
		this.controller = controller;
	}

	/**
	 * Établit la connexion avec le serveur.
	 * <p>
	 * Se connecte à localhost:8000 et démarre un thread d'écoute.
	 * </p>
	 */

	public void connect() {
		try {
			// création de la socket client
			socket = new Socket("localhost", 8000);
			// initialisation des flux de communication

			out = new PrintWriter(socket.getOutputStream(), true);
			in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			System.out.println("[CLIENT] Connecté au serveur");
			// Démarre un thread pour écouter les réponses du serveur
			new Thread(this::listen).start();
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur connexion : " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Envoie une commande simple au serveur.
	 * 
	 * @param command La commande à envoyer (ex: "EXEC_TOUT")
	 */

	public void send(String command) {
		out.println(command);
		System.out.println("[CLIENT] Envoyé : " + command);
	}

	/**
	 * Envoie un bloc de script complet au serveur.
	 * 
	 * @param script Le code ROBI à exécuter
	 */
	public void sendScriptBlock(String script) {
		System.out.println("[CLIENT] Envoi du script :\n" + script);
		// Envoie le marqueur de début de script
		out.println("SEND_BLOCK");
		for (String line : script.split("\\R")) {
			out.println(line);
		}
		// Envoie le marqueur de fin de script
		out.println("END_SCRIPT");
		System.out.println("[CLIENT] Script envoyé");
	}

	/**
	 * Méthode d'écoute des réponses du serveur (exécutée dans un thread séparé).
	 * <p>
	 * Reçoit et traite les différents types de réponses :
	 * </p>
	 * <ul>
	 * <li>Accusés de réception ("OK")</li>
	 * <li>Messages d'erreur ("ERROR")</li>
	 * <li>Images encodées ("IMAGE:...")</li>
	 * <li>Commandes graphiques</li>
	 * </ul>
	 */
	private void listen() {
		try {
			String response;
			while ((response = in.readLine()) != null) {
				System.out.println("[CLIENT] Reçu : " + response);
				// traitement des réponses simples
				if (response.equals("OK")) {
					System.out.println("[CLIENT] Script bien reçu par le serveur");
				} else if (response.startsWith("ERROR")) {
					System.out.println("[CLIENT] Erreur reçue : " + response);
					// traitement des réponses complexes image et commandes
				} else if (response.startsWith("IMAGE:")) {
					String base64Image = response.substring(6);
					List<String> commandLines = new ArrayList<>();
					String nextLine;
					// lecture des commandes associées
					while ((nextLine = in.readLine()) != null) {
						System.out.println("[CLIENT] Reçu (suite) : " + nextLine);
						if (nextLine.equals("COMMANDS_START")) {
							// collecte des commandes jusqu'au marqueur de fin
							while (!(nextLine = in.readLine()).equals("COMMANDS_END")) {
								commandLines.add(nextLine);
							}
							break;
						}
					}
					System.out.println("[CLIENT] Traitement : " + commandLines.size() + " commandes, image : "
							+ (base64Image != null ? "présente" : "absente"));
					// transmission au contrôleur
					displayResponse(base64Image, commandLines);
				}
			}
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur réception : " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Transmet la réponse du serveur au contrôleur.
	 * 
	 * @param base64Image  L'image encodée en base64 (peut être null)
	 * @param commandLines La liste des commandes graphiques à afficher
	 */
	void displayResponse(String base64Image, List<String> commandLines) {
		System.out.println("[CLIENT] Affichage de la réponse");
		if (base64Image != null && !base64Image.startsWith("ERROR")) {
			controller.setImage(base64Image);
		}
		if (!commandLines.isEmpty()) {
			controller.drawCommands(commandLines);
		}
	}

	/**
	 * Ferme proprement la connexion avec le serveur.
	 * <p>
	 * Ferme tous les flux réseau et la socket.
	 * </p>
	 */
	public void disconnect() {
		try {
			if (in != null)
				in.close();
			if (out != null)
				out.close();
			if (socket != null)
				socket.close();
			System.out.println("[CLIENT] Déconnecté du serveur");
		} catch (IOException e) {
			System.err.println("[CLIENT] Erreur déconnexion : " + e.getMessage());
		}
	}
}