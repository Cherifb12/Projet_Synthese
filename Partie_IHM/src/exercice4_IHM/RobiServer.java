package exercice4_IHM;

import com.fasterxml.jackson.databind.ObjectMapper;
import exercice5.Environment;
import exercice5.Exercice5;
import graphicLayer.GSpace;
import stree.parser.SNode;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Classe principale du serveur Robi. Gère les connexions clients et l'exécution
 * de scripts en utilisant Exercice5.
 */

public class RobiServer {
	private static Exercice5 exo5;
	// objet Jackson pour sérialisation/désérialisation JSON
	private static final ObjectMapper mapper = new ObjectMapper();

	/**
	 * Point d'entrée principal du serveur. Initialise un serveur socket sur le port
	 * 8000 et traite les commandes entrantes.
	 * 
	 * @param args arguments de ligne de commande
	 * @throws IOException si une erreur d'entrée/sortie survient
	 */

	public static void main(String[] args) throws IOException {
		// création du serveur sur le port 8000

		ServerSocket serverSocket = new ServerSocket(8000);
		System.out.println("[SERVEUR] Démarré sur le port 8000...");

		// boucle infinie pour accepter des connexions

		while (true) {
			try (Socket socket = serverSocket.accept()) {
				System.out.println("[SERVEUR] Client connecté : " + socket.getInetAddress());
				// nouvelle instance d'Exercice5 pour chaque client

				exo5 = new Exercice5();

				// flux pour lire et écrire sur la socket
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

				String input;
				// lecture des commandes ligne par ligne
				while ((input = in.readLine()) != null) {
					System.out.println("[SERVEUR] Reçu : " + input);

					if (input.equals("SEND_BLOCK")) {
						StringBuilder scriptBuilder = new StringBuilder();
						String line;
						// lire jusqu'à la ligne "END_SCRIPT"
						while ((line = in.readLine()) != null && !line.equals("END_SCRIPT")) {
							scriptBuilder.append(line).append("\n");
						}
						String script = scriptBuilder.toString();
						System.out.println("[SERVEUR] Script multi-ligne reçu :\n" + script);
						// parsing du script
						exo5.parseScript(script);
						if (exo5.itor == null || !exo5.itor.hasNext()) {
							System.out.println("[SERVEUR] Itérateur vide ou null après parsing");
							// envoi d'une réponse d'erreur
							out.println(
									mapper.writeValueAsString(Map.of("status", "ERROR", "message", "Script invalide")));
						} else {
							// envoi d'une réponse de succès

							out.println(mapper.writeValueAsString(Map.of("status", "OK")));
						}
					} else {
						// traitement des commandes normales
						String response = processCommand(input);
						System.out.println("[SERVEUR] Réponse envoyée : "
								+ response.substring(0, Math.min(response.length(), 50)) + "...");
						out.println(response);
					}
				}
			} catch (IOException e) {
				System.err.println("[SERVEUR] Erreur client : " + e.getMessage());
			}
		}
	}

	/**
	 * Traite une commande client et génère une réponse JSON
	 * 
	 * @param command la commande à traiter
	 * @return la réponse JSON
	 */
	private static String processCommand(String command) {
		// méthode pour traiter les commandes reçues du client
		try {
			// crée une Map pour stocker la réponse JSON
			Map<String, Object> response = new HashMap<>();
			// vérifie si la commande commence par "SEND:" (envoi de script)

			if (command.startsWith("SEND:")) {
				// extrait le script après "SEND:"
				String script = command.substring(5);
				// log le script reçu
				System.out.println("[SERVEUR] Envoi du script à Exercice5 : " + script);
				// parse le script dans Exercice5
				exo5.parseScript(script);
				// Vérifie si le script est valide (itérateur non null et avec éléments)
				if (exo5.itor == null || !exo5.itor.hasNext()) {
					response.put("status", "ERROR");
					response.put("message", "Script invalide");
				} else {
					response.put("status", "OK");
				}
			} else if (command.equals("EXEC_TOUT")) {
				// vérifie si la commande est "EXEC_TOUT" (exécution complète)
				System.out.println("[SERVEUR] Exécution complète demandée");
				// exécute tout le script
				exo5.exec();
				// crée une vue simplifiée de l'environnement
				SimpleEnvironment simpleEnv = new SimpleEnvironment(exo5.environment);
				// log l'état de l'environnement
				System.out.println("[SERVEUR] Environnement : " + simpleEnv.getReferences());
				// prépare la réponse avec status, image et environnement
				response.put("status", "OK");
				response.put("image", getImageBase64());
				response.put("environment", simpleEnv.getReferences());
				// vérifie si la commande est "EXEC_PAS_A_PAS" (exécution pas à pas)
			} else if (command.equals("EXEC_PAS_A_PAS")) {
				System.out.println("[SERVEUR] Exécution pas-à-pas demandée");
				// vérifie s'il reste des instructions à exécuter
				if (exo5.itor != null && exo5.itor.hasNext()) {
					// Récupère la prochaine instruction
					SNode next = exo5.itor.next();
					System.out.println("[SERVEUR] Exécution de : " + next);
					// exécute l'instruction
					new exercice5.Interpreter(exo5.environment).compute(next);
					// récupère l'espace graphique

					GSpace space = exo5.getSpace();
					// si l'espace existe le rafraîchit
					if (space != null) {
						space.repaint();
						Thread.sleep(100);
					}
					// crée une vue simplifiée de l'environnement
					SimpleEnvironment simpleEnv = new SimpleEnvironment(exo5.environment);
					// log l'état de l'environnement

					System.out.println("[SERVEUR] Environnement : " + simpleEnv.getReferences());
					response.put("status", "OK");
					response.put("image", getImageBase64());
					response.put("environment", simpleEnv.getReferences());
					response.put("snode", mapper.convertValue(new SimpleSNode(next), Map.class));
				} else {
					response.put("status", "ERROR");
					response.put("message", "Pas d'instruction suivante");
				}
			} else {
				// si commande non reconnue, renvoie une erreur
				response.put("status", "ERROR");
				response.put("message", "Commande inconnue");
			}
			// Convertit la Map en JSON et renvoie
			return mapper.writeValueAsString(response);
		} catch (Exception e) {
			// en cas d'erreur, log et renvoie une erreur JSON
			System.err.println("[SERVEUR] Erreur processCommand : " + e.getMessage());
			return "{\"status\":\"ERROR\",\"message\":\"" + e.getMessage() + "\"}";
		}
	}

	/**
	 * Capture l'image courante et la convertit en base64
	 * 
	 * @return String l'image encodée en base64
	 */
	private static String getImageBase64() {
		try {
			System.out.println("[SERVEUR] Capture de l'image");
			// récupère l'espace graphique
			GSpace space = exo5.getSpace();
			// rafraîchit l'affichage
			space.repaint();
			Thread.sleep(100);
			// crée une image tampon de la même taille que l'espace
			BufferedImage image = new BufferedImage(space.getWidth(), space.getHeight(), BufferedImage.TYPE_INT_RGB);
			// dessine l'espace dans l'image
			space.paint(image.getGraphics());
			// crée un flux de sortie en mémoire
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			// écrit l'image en PNG dans le flux
			ImageIO.write(image, "png", baos);
			// encode l'image en base64
			String base64 = java.util.Base64.getEncoder().encodeToString(baos.toByteArray());
			System.out.println("[SERVEUR] Image capturée, taille : " + base64.length());
			return base64;
		} catch (Exception e) {
			System.err.println("[SERVEUR] Erreur image : " + e.getMessage());
			return "ERROR:Image non générée";
		}
	}

	/**
	 * Classe utilitaire pour simplifier l'environnement pour le JSON
	 */
	static class SimpleEnvironment {
		// Map des références simplifiées
		private Map<String, String> references;
		// Constructeur prenant un Environment complet

		public SimpleEnvironment(Environment env) {
			references = new HashMap<>();
			// Pour chaque variable dans l'environnement
			env.variables.forEach((name, ref) ->
			// Stocke le nom simple de la classe de l'objet référencé

			references.put(name, ref.getReceiver().getClass().getSimpleName()));
		}

		// Getter pour les références
		public Map<String, String> getReferences() {
			return references;
		}
	}

	/**
	 * Classe utilitaire pour simplifier les SNode pour le JSON
	 */
	static class SimpleSNode {
		// contenu textuel du noeud
		private String content;
		// liste des enfants du noeud
		private List<SimpleSNode> children;

		// Constructeur prenant un SNode complet
		public SimpleSNode(SNode node) {
			// Récupère le contenu textuel

			this.content = node.contents();
			this.children = new ArrayList<>();
			System.out.println("[SERVEUR] SNode content : " + this.content);
			// Pour chaque enfant, crée un SimpleSNode récursivement

			for (SNode child : node.children()) {
				this.children.add(new SimpleSNode(child));
			}
			// Cas particulier pour le premier enfant si pas de contenu

			if (this.content == null && !this.children.isEmpty()) {
				this.content = this.children.get(0).getContent();
				this.children.remove(0);
			}
		}

		// Getter pour le contenu
		public String getContent() {
			return content;
		}

		// Getter pour les enfants
		public List<SimpleSNode> getChildren() {
			return children;
		}
	}
}