package exercice5_IHM;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale de l'application client ROBI. Cette classe lance
 * l'interface utilisateur JavaFX et configure la fenêtre principale.
 *
 * <p>
 * L'application utilise un fichier FXML (client.fxml) pour définir la structure
 * de l'interface et la classe {@link ClientController} pour gérer les
 * interactions utilisateur.
 * </p>
 *
 */
public class Main extends Application {
	/**
	 * Méthode principale de démarrage de l'application JavaFX. Charge l'interface
	 * depuis le fichier FXML et configure la fenêtre principale.
	 *
	 * @param primaryStage La fenêtre principale de l'application
	 * @throws Exception Si une erreur survient lors du chargement du FXML
	 */
	@Override
	public void start(Stage primaryStage) throws Exception {
		// charge la hiérarchie d'éléments depuis le fichier FXML
		FXMLLoader loader = new FXMLLoader(getClass().getResource("client.fxml"));
		// crée le nœud racine de la scène
		Parent root = loader.load();
		Scene scene = new Scene(root, 400, 600);
		// configure la fenêtre principale
		primaryStage.setTitle("ClientController");
		primaryStage.setScene(scene);
		primaryStage.show();
	}

	/**
	 * Point d'entrée de l'application. Lance l'application JavaFX.
	 *
	 * @param args Arguments de ligne de commande (non utilisés dans cette
	 *             application)
	 */

	public static void main(String[] args) {
		launch(args);
	}
}