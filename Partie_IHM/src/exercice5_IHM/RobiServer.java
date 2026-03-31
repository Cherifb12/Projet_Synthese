package exercice5_IHM;

import exercice5.Exercice5;
import graphicLayer.GSpace;
import stree.parser.SNode;
import stree.parser.SParser;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Serveur principal pour l'application ROBI. Gère les connexions clients,
 * l'exécution des scripts et le rendu graphique.
 *
 * <p>
 * Ce serveur fournit :
 * </p>
 * <ul>
 * <li>Un socket serveur sur le port 8000</li>
 * <li>L'interprétation des commandes ROBI</li>
 * <li>La génération d'images et de commandes graphiques</li>
 * <li>La communication avec les clients via un protocole texte</li>
 * </ul>
 */
public class RobiServer {
	private static Exercice5 exo5;
	// script courant en cours d'exécution
	private static String currentScript;
	// liste des commandes graphiques générées
	private static List<GraphicCommand> graphicCommands = new ArrayList<>();

	/**
	 * Point d'entrée du serveur.
	 * 
	 * @param args Arguments de ligne de commande
	 * @throws IOException En cas d'erreur de création du socket
	 */

	public static void main(String[] args) throws IOException {
		// création du socket serveur sur le port 8000
		ServerSocket serverSocket = new ServerSocket(8000);
		System.out.println("[SERVEUR] Démarré sur le port 8000...");
		// boucle principale d'acceptation des connexions
		while (true) {
			try (Socket socket = serverSocket.accept()) {
				System.out.println("[SERVEUR] Client connecté : " + socket.getInetAddress());
				// initialisation pour chaque nouvelle connexion
				exo5 = new Exercice5();
				graphicCommands.clear(); // Réinitialiser pour chaque nouvelle connexion
				// flux de communication avec le client
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

				String input; // variable qui va contenir les lignes lues du client
				// lecture des commandes client
				while ((input = in.readLine()) != null) { // tant qu’on reçoit des lignes (et que le client ne ferme pas
															// la connexion)
					System.out.println("[SERVEUR] Reçu : " + input);

					if (input.equals("SEND_BLOCK")) {
						// traitement des scripts multi-lignes
						StringBuilder scriptBuilder = new StringBuilder(); // pour construire le script complet ligne
																			// par ligne
						String line; // variable temporaire pour lire chaque ligne
						// lecture du script ligne par ligne jusqu’à recevoir "END_SCRIPT"

						while ((line = in.readLine()) != null && !line.equals("END_SCRIPT")) {
							scriptBuilder.append(line).append("\n"); // Ajoute chaque ligne au script
						}
						currentScript = scriptBuilder.toString(); // stocke le script complet dans une variable
						System.out.println("[SERVEUR] Script multi-ligne reçu :\n" + currentScript); // affiche le
																										// script
																										// complet côté
																										// serveur
						exo5.parseScript(currentScript); // analyse le script (le découpe en commandes exécutables)
						// vérifie si l’itérateur du script est vide ou invalide après parsing
						if (exo5.itor == null || !exo5.itor.hasNext()) {
							System.out.println("[SERVEUR] Itérateur vide ou null après parsing");
							out.println("ERROR:Script invalide");
						} else {
							out.println("OK");
						}
					} else {
						// c’est une commande simple à traiter
						String response = processCommand(input);
						out.println(response);
						out.flush(); // force l’envoi immédiat
						System.out.println("[SERVEUR] Réponse envoyée : "
								+ response.substring(0, Math.min(response.length(), 50)) + "...");
					}
				}
			} catch (IOException e) {
				System.err.println("[SERVEUR] Erreur client : " + e.getMessage());
			}
		}
	}

	/**
	 * Traite une commande client et génère la réponse appropriée.
	 * 
	 * @param command La commande à traiter
	 * @return La réponse à envoyer au client
	 */
	private static String processCommand(String command) {
		// vérifie si c'est une commande d'envoi de script (commence par "SEND:")
		if (command.startsWith("SEND:")) {
			// extrait le script après "SEND:"
			currentScript = command.substring(5);
			System.out.println("[SERVEUR] Envoi du script à Exercice5 : " + currentScript);
			// parse le script dans l'interpréteur
			exo5.parseScript(currentScript);
			// vérifie si le script est valide
			if (exo5.itor == null || !exo5.itor.hasNext()) {
				return "ERROR:Script invalide"; // erreur si script vide ou invalide
			}
			return "OK";
			// commande d'exécution complète du script
		} else if (command.equals("EXEC_TOUT")) {
			System.out.println("[SERVEUR] Exécution complète demandée");
			// réinitialise les commandes graphiques
			graphicCommands.clear();
			// exécute tout le script
			exo5.exec();
			// parse le script pour extraire les commandes graphiques
			parseScriptForCommands(currentScript);
			// retourne le résultat combiné (image et commandes)
			return getCombinedResult();
		} else if (command.equals("EXEC_PAS_A_PAS")) {
			// vérifie s'il reste des instructions à exécuter
			System.out.println("[SERVEUR] Exécution pas-à-pas demandée");
			if (exo5.itor != null && exo5.itor.hasNext()) {
				// récupère la prochaine instructions
				SNode next = exo5.itor.next();
				System.out.println("[SERVEUR] Exécution de : " + next);
				// exécute l'instruction
				new exercice5.Interpreter(exo5.environment).compute(next);
				// met à jour les commandes graphiques
				updateCommandsFromNode(next);
				// retourne le résultat
				return getCombinedResult();
			}
			System.out.println("[SERVEUR] Aucune instruction restante");
			return "ERROR:Pas d'instruction suivante";
		}
		System.out.println("[SERVEUR] Commande inconnue : " + command);
		return "ERROR:Commande inconnue";
	}

	/**
	 * Génère une réponse combinant image et commandes graphiques
	 * 
	 * @return La réponse formatée pour le client
	 */

	private static String getCombinedResult() {
		// capture l'image courante en base64
		String base64Image = getImageBase64();
		// construit la réponse
		StringBuilder response = new StringBuilder();
		// ajoute l'image encodée
		response.append("IMAGE:").append(base64Image).append("\n");
		response.append("COMMANDS_START\n");
		// ajoute toutes les commandes graphiques
		for (GraphicCommand cmd : graphicCommands) {
			String cmdString = cmd.toString();
			System.out.println("[SERVEUR] Envoi commande : " + cmdString);
			response.append(cmdString).append("\n");
		}
		// marqueur de fin des commandes
		response.append("COMMANDS_END");
		return response.toString();
	}

	/**
	 * Capture l'écran courant en image base64
	 * 
	 * @return L'image encodée ou un message d'erreur
	 */
	private static String getImageBase64() {
		try {
			System.out.println("[SERVEUR] Capture de l'image");
			// récupère l'espace graphique
			GSpace space = exo5.getSpace();
			// force le rafraîchissement
			space.repaint();
			// petite pause pour le rendu
			Thread.sleep(100);
			// crée une image tampon
			BufferedImage image = new BufferedImage(space.getWidth(), space.getHeight(), BufferedImage.TYPE_INT_RGB);
			// dessine l'espace dans l'image
			space.paint(image.getGraphics());
			// flux de sortie en mémoire
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			// encode en PNG

			ImageIO.write(image, "png", baos);
			// convertit en base64
			String base64 = java.util.Base64.getEncoder().encodeToString(baos.toByteArray());
			System.out.println("[SERVEUR] Image capturée, taille : " + base64.length());
			return base64;
		} catch (Exception e) {
			System.err.println("[SERVEUR] Erreur image : " + e.getMessage());
			e.printStackTrace();
			return "ERROR:Image non générée";
		}
	}

	/**
	 * Analyse un script pour générer les commandes graphiques
	 * 
	 * @param script Le script ROBI à analyser
	 */
	private static void parseScriptForCommands(String script) {
		graphicCommands.clear();
		// parse le script en nœuds AST
		SParser<SNode> parser = new SParser<>();
		try {
			List<SNode> nodes = parser.parse(script);
			// traite chaque nœud
			for (SNode node : nodes) {
				updateCommandsFromNode(node); // Appelle la même logique que EXEC_PAS_A_PAS
			}
		} catch (Exception e) {
			System.err.println("[SERVEUR] Erreur parsing script : " + e.getMessage());
			e.printStackTrace();
		}
		System.out.println("[SERVEUR] Commandes générées (EXEC_TOUT) : " + graphicCommands.size());
	}

	/**
	 * Met à jour les commandes graphiques à partir d'un nœud AST
	 * 
	 * @param node Le nœud de l'AST à traiter
	 */
	private static void updateCommandsFromNode(SNode node) {
		// récupère le récepteur et la méthode
		String receiver = node.get(0).contents();
		String method = node.get(1).contents();
		// commande 'add' pour ajouter un élément
		if (method.equals("add")) {
			String name = node.get(2).contents();
			String type = node.get(3).get(0).contents();
			int x = 0, y = 0;
			String currentColor = "blue"; // Couleur par défaut
			String fullName = receiver.equals("space") ? name : receiver + "." + name;

			// Hériter uniquement de la position du parent pas de la couleur
			if (!receiver.equals("space")) {
				GraphicCommand parent = findCommandByReceiver(receiver);
				if (parent != null) {
					x = parent.x;
					y = parent.y;
				}
			}

			GraphicCommand newCmd;
			// crée la commande selon le type
			if (type.equals("Rect")) {
				newCmd = new GraphicCommand("rect", x, y, 10, 10, currentColor, fullName);
			} else if (type.equals("Oval")) {
				newCmd = new GraphicCommand("oval", x, y, 10, 10, currentColor, fullName);
			} else if (type.equals("Label")) {
				String text = node.get(3).get(2).contents();
				newCmd = new GraphicCommand("label", x, y, text, currentColor, fullName);
			} else if (type.equals("Image")) {
				newCmd = new GraphicCommand("image", x, y, 20, 20, "default", fullName);
			} else {
				return;
			}
			graphicCommands.add(newCmd);
			System.out.println("[SERVEUR] Ajouté : " + newCmd);
			// commande de translation
		} else if (method.equals("translate") && !receiver.equals("space")) {
			int dx = Integer.parseInt(node.get(2).contents());
			int dy = Integer.parseInt(node.get(3).contents());
			GraphicCommand target = findCommandByReceiver(receiver);
			if (target != null) {
				target.updatePosition(target.x + dx, target.y + dy);
				System.out.println("[SERVEUR] Déplacé : " + target);
			}
			// commande de changement de couleur
		} else if (method.equals("setColor") && !receiver.equals("space")) {
			String newColor = node.get(2).contents();
			GraphicCommand target = findCommandByReceiver(receiver);
			if (target != null) {
				target.updateColor(newColor);
				System.out.println("[SERVEUR] Mis à jour couleur : " + target);
			} else {
				System.out.println("[SERVEUR] Aucun cible trouvée pour setColor : " + receiver);
			}
			// commande de redimensionnement
		} else if (method.equals("setDim") && !receiver.equals("space")) {
			int width = Integer.parseInt(node.get(2).contents());
			int height = Integer.parseInt(node.get(3).contents());
			GraphicCommand target = findCommandByReceiver(receiver);
			if (target != null && !target.type.equals("label")) {
				target.updateSize(width, height);
				System.out.println("[SERVEUR] Mis à jour taille : " + target);
			} else {
				System.out.println("[SERVEUR] Aucun cible trouvée pour setDim : " + receiver);
			}
		}
		System.out.println("[SERVEUR] Commandes après mise à jour : " + graphicCommands);
	}

	/**
	 * Recherche une commande graphique par son nom
	 * 
	 * @param receiver Le nom de l'élément à trouver
	 * @return La commande trouvée ou null
	 */
	private static GraphicCommand findCommandByReceiver(String receiver) {
		// nettoie le nom si c'est un enfant de l'espace
		String targetName = receiver.startsWith("space.") ? receiver.substring(6) : receiver; // "space.robi" -> "robi"
		for (int i = graphicCommands.size() - 1; i >= 0; i--) {
			// parcourt les commandes de la fin au début
			GraphicCommand cmd = graphicCommands.get(i);
			// compare avec le nom court ou complet
			if (cmd.name.equals(targetName) || cmd.name.equals(receiver)) { // Accepte "robi" ou "space.robi"
				System.out.println("[SERVEUR] Cible trouvée : " + cmd.name + " pour receiver : " + receiver);
				return cmd;
			}
		}
		System.out.println("[SERVEUR] Aucun élément trouvé pour receiver : " + receiver);
		return null;
	}
}