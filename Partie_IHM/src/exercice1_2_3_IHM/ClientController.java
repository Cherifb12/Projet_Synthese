package exercice1_2_3_IHM;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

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

	private RobiClient client;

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
		String script = programTextArea.getText().trim();
		if (!script.isEmpty()) {
			client.sendScriptBlock(script); // méthode que tu as ajoutée dans RobiClient
		}
	}

	/**
	 * Demande au serveur d’exécuter le script pas à pas.
	 */
	@FXML
	private void handleStepByStep() {
		client.send("EXEC_PAS_A_PAS");
	}

	@FXML
	private void handleExecute() {
		client.send("EXEC_TOUT");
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
	 * Met à jour l’image affichée dans l’interface graphique. Utilise
	 * Platform.runLater pour s’assurer que la mise à jour se fait dans le thread
	 * JavaFX.
	 * 
	 * @param image L’image à afficher dans l’ImageView
	 */
	public void setImage(Image image) {
		resultImage.setImage(image);

	}
}