package exercice5_IHM;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

/**
 * Contrôleur principal pour l'interface client ROBI. Gère les interactions
 * utilisateur et l'affichage des résultats.
 */

public class ClientController {
	@FXML
	private TextArea programTextArea;
	@FXML
	private Button sendButton;
	@FXML
	private Button stepByStepButton;
	@FXML
	private Button execButton;
	@FXML
	private Canvas resultCanvas;
	// imageView pour afficher les résultats graphiques
	@FXML
	private ImageView resultImageView;

	private RobiClient client;

	/**
	 * Initialise le contrôleur après chargement du FXML. Configure les listeners
	 * des boutons et connecte le client.
	 */
	@FXML
	public void initialize() {
		// crée et connecte le client en passant cette instance de contrôleur

		client = new RobiClient(this);
		client.connect();
		// configure les handlers d'événements pour les boutons
		sendButton.setOnAction(e -> handleSendProgram());
		stepByStepButton.setOnAction(e -> handleStepByStep());
		execButton.setOnAction(e -> handleExecute());
	}

	/**
	 * Gère l'envoi du programme au serveur. Récupère le texte de la zone d'édition
	 * et l'envoie via le client.
	 */

	@FXML
	public void handleSendProgram() {
		String script = programTextArea.getText();
		client.sendScriptBlock(script);
	}

	/**
	 * Gère l'exécution pas à pas du programme. Envoie la commande correspondante au
	 * serveur.
	 */

	@FXML
	public void handleStepByStep() {
		client.send("EXEC_PAS_A_PAS");
	}

	/**
	 * Gère l'exécution complète du programme. Envoie la commande correspondante au
	 * serveur.
	 */

	@FXML
	public void handleExecute() {
		client.send("EXEC_TOUT");
	}

	/**
	 * Ouvre un sélecteur de fichier pour charger un programme ROBI. Affiche le
	 * contenu dans la zone de texte.
	 */
	@FXML
	private void handleLoadFile() {
		// configure le sélecteur de fichier
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Ouvrir un fichier ROBI");

		// Filtrer pour n'afficher que les fichiers .robi ou tous les fichiers
		FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Fichiers ROBI (*.robi)", "*.robi");
		fileChooser.getExtensionFilters().add(extFilter);
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));
		// ouvre la boîte de dialogue et attend la sélection
		File file = fileChooser.showOpenDialog(programTextArea.getScene().getWindow());
		// si un fichier a été sélectionné
		if (file != null) {
			try {
				// lit le contenu du fichier et l'affiche dans la zone de texte
				String content = new String(Files.readAllBytes(file.toPath()));
				programTextArea.setText(content);
			} catch (IOException e) {
				// affiche une alerte en cas d'erreur
				showAlert("Erreur", "Impossible de charger le fichier",
						"Erreur lors de la lecture du fichier: " + e.getMessage());
			}
		}
	}

	/**
	 * Affiche une boîte de dialogue d'alerte.
	 * 
	 * @param title   Le titre de l'alerte
	 * @param header  Le texte d'en-tête
	 * @param content Le contenu détaillé
	 */
	private void showAlert(String title, String header, String content) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		alert.showAndWait();
	}

	/**
	 * Affiche une image encodée en base64 dans l'ImageView.
	 * 
	 * @param base64Image La chaîne base64 représentant l'image
	 */

	public void setImage(String base64Image) {
		try {
			// décode l'image base64
			byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Image);
			Image image = new Image(new ByteArrayInputStream(imageBytes));
			// crée une image JavaFX
			resultImageView.setImage(image);
			System.out.println("[CLIENT] Image affichée");
		} catch (IllegalArgumentException e) {
			System.err.println("[CLIENT] Erreur décodage Base64 : " + e.getMessage());
		}
	}

	/**
	 * Dessine une série de commandes graphiques sur le Canvas.
	 * 
	 * @param commandLines La liste des commandes à dessiner
	 */
	public void drawCommands(List<String> commandLines) {
		// récupère le contexte graphique et efface le canvas
		GraphicsContext gc = resultCanvas.getGraphicsContext2D();
		gc.clearRect(0, 0, resultCanvas.getWidth(), resultCanvas.getHeight());
		// traite chaque commande
		for (String cmd : commandLines) {
			try {
				// découpe la commande en parties
				String[] parts = cmd.split(" ");
				String type = parts[0];
				int x = Integer.parseInt(parts[1]);
				int y = Integer.parseInt(parts[2]);
				// gestion des labels/textes
				if (type.equals("label")) {
					String text = parts[3];
					String color = parts[4];
					gc.setFill(Color.valueOf(color));
					gc.fillText(text, x, y);
				} else {
					// gestion des formes géométriques
					int width = Integer.parseInt(parts[3]);
					int height = Integer.parseInt(parts[4]);
					String color = parts[5];
					gc.setFill(Color.valueOf(color));
					// dessin selon le type de forme
					if (type.equals("rect")) {
						gc.fillRect(x, y, width, height);
					} else if (type.equals("oval")) {
						gc.fillOval(x, y, width, height);
					} else if (type.equals("image")) {
						gc.fillRect(x, y, width, height); // Simplifié
					}
				}
			} catch (Exception e) {
				System.err.println("[CLIENT] Erreur dessin commande '" + cmd + "' : " + e.getMessage());
			}
		}
		System.out.println("[CLIENT] Commandes dessinées : " + commandLines.size());
	}
}
