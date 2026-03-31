package exercice1_2_3_IHM;

import exercice5.Exercice5;
import graphicLayer.GSpace;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import javax.imageio.ImageIO;
import stree.parser.SNode;

/**
 * Classe RobiServer : serveur TCP qui reçoit des scripts, les interprète
 * graphiquement, et retourne une image encodée en base64 du résultat visuel.
 */

public class RobiServer {
	private static Exercice5 exo5; // instance partagée de l’exercice graphique

	/**
	 * Point d’entrée principal du serveur. Il attend des connexions sur le port
	 * 8000, lit les commandes, exécute les scripts, et retourne l’image résultante.
	 */

	public static void main(String[] args) throws IOException {
		ServerSocket serverSocket = new ServerSocket(8000); // crée le serveur sur le port 8000
		System.out.println("[SERVEUR] Démarré sur le port 8000...");

		while (true) { // boucle infinie pour accepter plusieurs clients successivement
			try (Socket socket = serverSocket.accept()) { // accepte une nouvelle connexion client
				System.out.println("[SERVEUR] Client connecté : " + socket.getInetAddress());
				exo5 = new Exercice5(); // réinitialise l’espace graphique pour chaque client

				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // pour lire les
																										// données du
																										// client
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true); // pour envoyer des réponses au
																					// client

				String input; // chaîne de caractères pour stocker la commande du client
				// lecture continue tant que le client envoie des lignes

				while ((input = in.readLine()) != null) {
					System.out.println("[SERVEUR] Reçu : " + input);

					if (input.equals("SEND_BLOCK")) { // si le client va envoyer un bloc multi-lignes
						StringBuilder scriptBuilder = new StringBuilder(); // contiendra tout le script
						String line;
						// lecture ligne par ligne jusqu’à "END_SCRIPT"

						while ((line = in.readLine()) != null && !line.equals("END_SCRIPT")) {
							scriptBuilder.append(line).append("\n"); // ajoute chaque ligne avec un retour
						}
						String script = scriptBuilder.toString(); // récupère le script complet
						System.out.println("[SERVEUR] Script multi-ligne reçu :\n" + script);
						exo5.parseScript(script); // analyse le script et crée les instructions internes
						if (exo5.itor == null || !exo5.itor.hasNext()) {
							System.out.println("[SERVEUR] Itérateur vide ou null après parsing");
							out.println("ERROR:Script invalide");
						} else {
							out.println("OK");
						}
					} else {
						// commande simple de type SEND, EXEC_TOUT ou EXEC_PAS_A_PAS

						String response = processCommand(input); // appelle la méthode pour traiter la commande
						System.out.println("[SERVEUR] Réponse envoyée : "
								+ response.substring(0, Math.min(response.length(), 50)) + "...");
						out.println(response);// envoie la réponse au client
					}
				}
			} catch (IOException e) {
				System.err.println("[SERVEUR] Erreur client : " + e.getMessage());
			}
		}
	}

	/**
	 * Traite une commande textuelle envoyée par le client.
	 *
	 * @param command la commande envoyée par le client
	 * @return une réponse à envoyer au client (message ou image encodée en base64)
	 */
	private static String processCommand(String command) {
		if (command.startsWith("SEND:")) { // si c’est une commande pour envoyer un script
			String script = command.substring(5);
			System.out.println("[SERVEUR] Envoi du script à Exercice5 : " + script);
			exo5.parseScript(script);
			if (exo5.itor == null || !exo5.itor.hasNext()) {
				System.out.println("[SERVEUR] Itérateur vide ou null après parsing");
				return "ERROR:Script invalide";
			}
			return "OK";
		} else if (command.equals("EXEC_TOUT")) {
			System.out.println("[SERVEUR] Exécution complète demandée");
			exo5.exec();
			return getImageBase64();
		} else if (command.equals("EXEC_PAS_A_PAS")) {
			System.out.println("[SERVEUR] Exécution pas-à-pas demandée");
			if (exo5.itor != null && exo5.itor.hasNext()) {
				SNode next = exo5.itor.next(); // récupère la prochaine instruction
				System.out.println("[SERVEUR] Exécution de : " + next);
				new exercice5.Interpreter(exo5.environment).compute(next);
				return getImageBase64(); // retourne l’image résultante encodée
			}
			System.out.println("[SERVEUR] Aucune instruction restante");
			return "ERROR:Pas d'instruction suivante";
		}
		System.out.println("[SERVEUR] Commande inconnue : " + command);
		return "ERROR:Commande inconnue";
	}

	/**
	 * Capture l’image actuelle du canvas graphique et la convertit en chaîne
	 * base64.
	 *
	 * @return une chaîne base64 représentant l’image actuelle du canvas
	 */
	private static String getImageBase64() {
		try {
			System.out.println("[SERVEUR] Capture de l'image");
			GSpace space = exo5.getSpace(); // récupère l’espace graphique
			space.repaint(); // Forcer un dernier rafraîchissement
			Thread.sleep(100); // Attendre que le rendu soit complet
			// création d’une image en mémoire de la taille du canvas

			BufferedImage image = new BufferedImage(space.getWidth(), space.getHeight(), BufferedImage.TYPE_INT_RGB);
			space.paint(image.getGraphics()); // dessine l’espace graphique dans l’image

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(image, "png", baos); // encode l’image au format PNG
			String base64 = java.util.Base64.getEncoder().encodeToString(baos.toByteArray());
			System.out.println("[SERVEUR] Image capturée, taille : " + base64.length()); // encode les octets en base64
			return base64; // retourne la chaîne base64
		} catch (Exception e) {
			System.err.println("[SERVEUR] Erreur image : " + e.getMessage());
			return "ERROR:Image non générée";
		}
	}
}