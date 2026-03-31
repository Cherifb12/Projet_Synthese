package exercice4;

import java.util.Map;
import java.util.HashMap;

/**
 * Gestionnaire central de l'environnement d'exécution. Maintient un registre de
 * toutes les références disponibles (variables) par leur nom.
 */
public class Environment {
	// Stockage des références accessibles dans l'environnement
	HashMap<String, Reference> variables;

	public Environment() {
		variables = new HashMap<String, Reference>();
	}

	// Accesseurs standards
	public HashMap<String, Reference> getVariables() {
		return variables;
	}

	public void setVariables(HashMap<String, Reference> variables) {
		this.variables = variables;
	}

	/**
	 * Ajoute une nouvelle référence nommée à l'environnement
	 * 
	 * @param name Le nom de la référence (clé d'accès)
	 * @param r    La référence à stocker
	 */
	public void addReference(String name, Reference r) {
		variables.put(name, r);
		r.setEnvironment(this); // Configuration bidirectionnelle
	}

	/**
	 * Récupère une référence par son nom
	 * 
	 * @param name Le nom de la référence recherchée
	 * @return La référence ou null si non trouvée
	 */
	public Reference getReferenceByName(String name) {
		return variables.get(name);
	}

	/**
	 * Trouve le nom associé à une référence (recherche inversée)
	 * 
	 * @param ref La référence à rechercher
	 * @return Le nom de la référence ou null si non trouvée
	 */
	public String getNameFromReference(Reference ref) {
		for (Map.Entry<String, Reference> entry : variables.entrySet()) {
			if (entry.getValue().equals(ref)) {
				return entry.getKey();
			}
		}
		return null;
	}

	/**
	 * Supprime une référence de l'environnement
	 * 
	 * @param name Le nom de la référence à supprimer
	 */
	public void removeReference(String name) {
		variables.remove(name);
	}
}
