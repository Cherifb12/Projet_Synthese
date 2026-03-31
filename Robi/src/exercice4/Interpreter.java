package exercice4;

import stree.parser.SNode;

/**
 * Moteur d'exécution des commandes. Responsable de l'interprétation des
 * S-expressions et de leur exécution.
 */
class Interpreter {

	/**
	 * Exécute une S-expression dans un environnement donné
	 * 
	 * @param env  L'environnement de référence
	 * @param expr La S-expression à exécuter
	 * @return Le résultat de l'exécution (une Reference)
	 */
	public Reference compute(Environment env, SNode expr) {
		// 1. Extraction du nom du receveur
		String receiverName = expr.get(0).contents();

		// 2. Récupération de la référence correspondante
		Reference receiver = env.getReferenceByName(receiverName);

		// 3. Exécution de la commande
		return receiver.run(expr);
	}
}