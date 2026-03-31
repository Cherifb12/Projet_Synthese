package exercice5;

import stree.parser.SNode;

/**
 * Interface représentant une commande qui peut être exécutée sur une référence.
 * Chaque commande prend une référence cible (receiver) et un nœud d'instruction
 * (method) et retourne une nouvelle référence.
 *
 * @author Cherif Bouberraga
 */
public interface Command {
	/**
	 * Exécute la commande sur une référence cible en utilisant un nœud
	 * d'instruction donné.
	 *
	 * @param receiver La référence sur laquelle la commande est exécutée.
	 * @param method   Le nœud représentant la méthode ou les paramètres associés à
	 *                 l'exécution de la commande.
	 * @return La référence résultante après l'exécution de la commande.
	 */
	Reference run(Reference receiver, SNode method);

}