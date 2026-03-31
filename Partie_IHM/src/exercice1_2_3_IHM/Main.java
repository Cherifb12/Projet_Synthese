package exercice1_2_3_IHM;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * Classe principale pour lancer l’application client JavaFX dans le cadre de
 * l’exercice 1_2_3_IHM. Charge une interface graphique à partir d’un fichier
 * FXML et l’affiche dans une fenêtre.
 * 
 */
public class Main extends Application {

	/**
	 * Méthode de démarrage de l’application JavaFX. Charge le fichier FXML,
	 * configure la fenêtre principale et l’affiche.
	 * 
	 * @param primaryStage La fenêtre principale (stage) de l’application
	 * @throws Exception Si une erreur survient lors du chargement du FXML ou de la
	 *                   configuration
	 */
	@Override
	public void start(Stage primaryStage) throws Exception {
		// Charge le fichier FXML qui définit l’interface graphique
		Parent root = FXMLLoader.load(getClass().getResource("client.fxml")); // assure-toi que le chemin est correct
		primaryStage.setTitle("Client Robi");
		primaryStage.setScene(new Scene(root, 600, 400));
		primaryStage.show();
	}

	/**
	 * Point d’entrée principal du programme. Lance l’application JavaFX avec les
	 * arguments fournis.
	 * 
	 * @param args Arguments de la ligne de commande (non utilisés ici)
	 */
	public static void main(String[] args) {
		launch(args);
	}
}