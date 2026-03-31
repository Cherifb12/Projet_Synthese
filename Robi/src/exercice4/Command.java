
package exercice4;

import stree.parser.SNode;

/**
 * Interface fondamentale définissant le contrat pour toutes les commandes
 * exécutables. Chaque commande doit implémenter la méthode run qui prend : -
 * receiver : la référence de l'objet cible - method : la S-expression
 * représentant la commande à exécuter
 */
public interface Command {
	abstract public Reference run(Reference receiver, SNode method);
}