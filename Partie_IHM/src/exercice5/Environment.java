package exercice5;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe représentant l'environnement d'exécution dans lequel les références à
 * des éléments graphiques sont stockées. Elle permet d'ajouter, récupérer et
 * supprimer des références à partir de noms de variables.
 *
 * @author Cherif Bouberraga
 */
public class Environment {
	public HashMap<String, Reference> variables = new HashMap<>();// Déclare une HashMap pour stocker les variables
																	// (références) avec leur nom sous forme de String

	/**
	 * Ajoute une référence à l'environnement avec un nom donné.
	 *
	 * @param name Le nom de la référence (chaîne de caractères).
	 * @param ref  La référence à ajouter.
	 */
	public void addReference(String name, Reference ref) {// Prend un nom (String) et une référence (Reference)
		variables.put(name, ref);// Ajoute la référence dans la map en utilisant le nom comme clé
	}

	/**
	 * Récupère une référence par son nom. Le nom peut être composé de plusieurs
	 * parties séparées par des points, ce qui permet d'accéder aux enfants de la
	 * référence dans une structure hiérarchique.
	 *
	 * @param name Le nom de la référence à récupérer (chaîne de caractères).
	 * @return La référence correspondant au nom, ou null si elle n'existe pas.
	 */
	public Reference getReferenceByName(String name) {
		String[] parts = name.split("\\.");// Sépare le nom en plusieurs parties en fonction du séparateur '.' (pour
											// gérer les références hiérarchiques)
		Reference current = variables.get(parts[0]);// Récupère la première partie du nom depuis la map (la première
													// référence)
		// Parcourt les autres parties du nom pour accéder aux enfants de la référence
		for (int i = 1; i < parts.length && current != null; i++) {
			current = current.getChild(parts[i]); // Accède à l'enfant de la référence courante
		}
		return current;// Retourne la référence trouvée
	}

	/**
	 * Supprime une référence de l'environnement en fonction de son nom.
	 *
	 * @param name Le nom de la référence à supprimer.
	 */
	public void removeReference(String name) {
		variables.remove(name);// Supprime la référence correspondante du HashMap
	}
}
