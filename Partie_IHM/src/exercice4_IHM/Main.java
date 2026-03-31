package exercice4_IHM;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * Classe principale pour lancer l’application client JavaFX. Charge une
 * interface graphique à partir d’un fichier FXML et l’affiche dans une fenêtre.
 */

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) throws Exception {

		// Charge le fichier FXML qui définit l’interface graphique
		Parent root = FXMLLoader.load(getClass().getResource("client.fxml"));
		primaryStage.setTitle("Client Robi"); // Définit le titre de la fenêtre
		primaryStage.setScene(new Scene(root, 700, 400)); // Crée une scène de 700x400 pixels avec le contenu FXML
		primaryStage.show(); // Affiche la fenêtre
	}

	/**
	 * Point d’entrée principal du programme. Lance l’application JavaFX avec les
	 * arguments fournis.
	 * 
	 * @param args Arguments de la ligne de commande (non utilisés ici)
	 */
	public static void main(String[] args) {
		launch(args); // Démarre l’application JavaFX
	}
}