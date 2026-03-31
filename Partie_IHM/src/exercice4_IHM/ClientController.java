package exercice4_IHM;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Contrôleur JavaFX pour une interface client qui interagit avec un serveur via un RobiClient.
 * Gère l’envoi de scripts, l’exécution pas à pas ou complète, le chargement de fichiers,
 * et l’affichage des réponses du serveur (image, environnement, arbre SNode).
 * 
 * @author HAKEM Faiza
 * @version 1.0
 */

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur JavaFX pour une interface client qui interagit avec un serveur via
 * un RobiClient. Gère l’envoi de scripts, l’exécution pas à pas ou complète, le
 * chargement de fichiers, et l’affichage des réponses du serveur (image,
 * environnement, arbre SNode).
 */
public class ClientController {
	/** Zone de texte pour entrer ou afficher le script à envoyer au serveur. */
	@FXML
	private TextArea programTextArea;

	/** Bouton pour envoyer le script au serveur. */
	@FXML
	private Button sendButton;

	/** Bouton pour exécuter le script pas à pas. */
	@FXML
	private Button stepByStepButton;

	/** Bouton pour exécuter le script entièrement. */
	@FXML
	private Button execButton;

	/** Zone d’affichage pour l’image renvoyée par le serveur. */
	@FXML
	private ImageView resultImage;

	/** Zone de texte pour afficher l’environnement renvoyé par le serveur. */
	@FXML
	private TextArea environmentArea;

	/** Zone de texte pour afficher l’arbre SNode renvoyé par le serveur. */
	@FXML
	private TextArea snodeArea;

	private RobiClient client;

	/** Utilitaire Jackson pour parser les réponses JSON du serveur. */
	private ObjectMapper mapper = new ObjectMapper();

	/**
	 * Méthode d’initialisation appelée par JavaFX après le chargement du FXML.
	 * Initialise le client réseau et établit la connexion au serveur.
	 */
	@FXML
	public void initialize() {
		client = new RobiClient(this); // Crée une instance de RobiClient avec ce contrôleur
		client.connect(); // Établit la connexion au serveur
	}

	/**
	 * Gère l’envoi du script saisi dans la zone de texte au serveur. Envoie le
	 * script sous forme de bloc si le texte n’est pas vide.
	 */
	@FXML
	private void handleSendProgram() {
		String script = programTextArea.getText().trim(); // Récupère et nettoie le script
		if (!script.isEmpty()) {
			client.sendScriptBlock(script); // Envoie le script au serveur
		}
	}

	/**
	 * Demande au serveur d’exécuter le script pas à pas.
	 */
	@FXML
	private void handleStepByStep() {
		client.send("EXEC_PAS_A_PAS"); // Envoie la commande d’exécution pas à pas
	}

	/**
	 * Demande au serveur d’exécuter le script entièrement.
	 */
	@FXML
	private void handleExecute() {
		client.send("EXEC_TOUT"); // Envoie la commande d’exécution complète
	}

	/**
	 * Ouvre un sélecteur de fichier pour charger un script ROBI dans la zone de
	 * texte. Supporte les fichiers .robi et tous les fichiers.
	 */
	@FXML
	private void handleLoadFile() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Ouvrir un fichier ROBI");

		// Filtrer pour n'afficher que les fichiers .robi ou tous les fichiers
		FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Fichiers ROBI (*.robi)", "*.robi");
		fileChooser.getExtensionFilters().add(extFilter);
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));

		// Affiche la boîte de dialogue et récupère le fichier sélectionné
		File file = fileChooser.showOpenDialog(programTextArea.getScene().getWindow());

		if (file != null) {
			try {
				String content = new String(Files.readAllBytes(file.toPath())); // Lit le contenu du fichier
				programTextArea.setText(content); // Affiche le contenu dans la zone de texte
			} catch (IOException e) {
				showAlert("Erreur", "Impossible de charger le fichier",
						"Erreur lors de la lecture du fichier: " + e.getMessage());
			}
		}
	}

	/**
	 * Affiche une boîte de dialogue d’erreur avec un titre, un en-tête et un
	 * message.
	 * 
	 * @param title   Le titre de la boîte de dialogue
	 * @param header  L’en-tête du message
	 * @param content Le contenu détaillé du message
	 */
	private void showAlert(String title, String header, String content) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		alert.showAndWait(); // Affiche l’alerte et attend sa fermeture
	}

	/**
	 * Traite les réponses JSON reçues du serveur via RobiClient. Met à jour
	 * l’image, l’environnement et l’arbre SNode dans l’interface graphique.
	 * 
	 * @param response La réponse JSON reçue du serveur
	 */
	public void handleResponse(String response) {
		try {
			System.out.println("[CLIENT] Traitement de la réponse : " + response);
			Map<String, Object> data = mapper.readValue(response, Map.class); // Parse la réponse en map
			String status = (String) data.get("status");

			// Traitement de l’image
			if ("OK".equals(status)) {
				String base64Image = (String) data.get("image");
				if (base64Image != null && !base64Image.startsWith("ERROR")) {
					System.out.println("[CLIENT] Décodage de l'image Base64, taille : " + base64Image.length());
					byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Image); // Décode l’image Base64
					Image image = new Image(new ByteArrayInputStream(imageBytes)); // Crée une image JavaFX
					setImage(image); // Met à jour l’ImageView
				} else if (base64Image != null) {
					System.out.println("[CLIENT] Erreur image : " + base64Image);
				}

				// Traitement de l’environnement
				Object envObj = data.get("environment");
				if (envObj instanceof Map) {
					@SuppressWarnings("unchecked")
					Map<String, Object> envMap = (Map<String, Object>) envObj;
					Map<String, String> env = mapper.convertValue(envMap, Map.class); // Convertit en Map<String,
																						// String>
					StringBuilder envText = new StringBuilder("Environnement:\n");
					env.forEach((name, type) -> envText.append(name).append(": ").append(type).append("\n"));
					setEnvironmentText(envText.toString()); // Met à jour la zone de texte
				} else {
					setEnvironmentText("Environnement: Aucun");
				}

				// Traitement de l’arbre SNode
				Object snodeObj = data.get("snode");
				if (snodeObj instanceof Map) {
					@SuppressWarnings("unchecked")
					Map<String, Object> snode = (Map<String, Object>) snodeObj;
					setSNodeText(buildSNodeTree(snode, 0)); // Construit et affiche l’arbre
				} else {
					setSNodeText("");
				}
			} else {
				System.out.println("[CLIENT] Erreur serveur : " + data.get("message"));
			}
		} catch (Exception e) {
			System.err.println("[CLIENT] Erreur traitement réponse : " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Construit une représentation textuelle hiérarchique de l’arbre SNode.
	 * 
	 * @param snode  Le nœud SNode sous forme de Map contenant "content" et
	 *               "children"
	 * @param indent Le niveau d’indentation pour la hiérarchie
	 * @return Une chaîne représentant l’arbre avec indentation
	 */
	private String buildSNodeTree(Map<String, Object> snode, int indent) {
		StringBuilder sb = new StringBuilder();
		String content = (String) snode.get("content");
		if (content != null && !content.isEmpty()) {
			sb.append("  ".repeat(indent)).append(content).append("\n"); // Ajoute le contenu avec indentation
		}
		Object childrenObj = snode.get("children");
		if (childrenObj instanceof List) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> children = (List<Map<String, Object>>) childrenObj;
			for (Map<String, Object> child : children) {
				sb.append(buildSNodeTree(child, indent + 1)); // Récursion pour les enfants
			}
		}
		return sb.toString();
	}

	/**
	 * Met à jour l’image affichée dans l’interface graphique. Utilise
	 * Platform.runLater pour s’assurer que la mise à jour se fait dans le thread
	 * JavaFX.
	 * 
	 * @param image L’image à afficher dans l’ImageView
	 */
	public void setImage(Image image) {
		Platform.runLater(() -> resultImage.setImage(image));
	}

	/**
	 * Met à jour le texte de la zone d’environnement. Utilise Platform.runLater
	 * pour s’assurer que la mise à jour se fait dans le thread JavaFX.
	 * 
	 * @param text Le texte à afficher dans la zone d’environnement
	 */
	public void setEnvironmentText(String text) {
		Platform.runLater(() -> environmentArea.setText(text));
	}

	/**
	 * Met à jour le texte de la zone SNode. Utilise Platform.runLater pour
	 * s’assurer que la mise à jour se fait dans le thread JavaFX.
	 * 
	 * @param text Le texte à afficher dans la zone SNode
	 */
	public void setSNodeText(String text) {
		Platform.runLater(() -> snodeArea.setText(text));
	}
}