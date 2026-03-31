//package exercice5;
//
//
//import java.util.HashMap;
//import java.util.Iterator;
//import java.util.Map;
//
//import stree.parser.SNode;
//
//
//
//
//
//
//
//public class Interpreter {
//public void recupEnvironment(Environment env) {
//         Iterator it = env.variables.entrySet().iterator();
//   System.out.println("Debut env") ;
//     while(it.hasNext())
//     {
//         Map.Entry me = (Map.Entry)it.next();
//         System.out.println("Key: [" + me.getKey() + "], Value: [" + me.getValue() + "]");
//     }
//    }
//
//    public Reference compute(Environment env, SNode expr) {
//        String receiverName = expr.get(0).contents();
//        String[] parts = receiverName.split("\\.");
//        Environment env1 = env;
//        Reference current =null ;
//    recupEnvironment(env1);
//    
//        for(String s : parts) {
//                current  = env.getReferenceByName(s) ;
//                env1 = current.getEnvironment() ;
//        }
//        return current.run(expr) ;
////        Reference current = env.getReferenceByName(parts[0]);
////        if (current == null) {
////            throw new RuntimeException("Unknown receiver: " + parts[0]);
////        }
////
////        for (int i = 1; i < parts.length && current != null; i++) {
////            Environment currentEnv = current.getEnvironment();
////            if (currentEnv != null) {
////                current = currentEnv.getReferenceByName(parts[i]);
////            } else {
////                current = null;
////            }
////        }
////
////        if (current == null) {
////            throw new RuntimeException("Invalid path in reference: " + receiverName);
////        }
////
////        return current.run(expr);
//    }
//}
package exercice5;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import stree.parser.SNode;

/**
 * Classe qui représente un interpréteur pour exécuter des expressions dans un
 * environnement donné.
 *
 * @author Cherif Bouberraga
 */
public class Interpreter {
	private Environment env; // Déclaration d'une variable d'instance 'env' qui va contenir l'environnement
								// d'exécution (les références des variables).

	/**
	 * Constructeur de la classe Interpreter.
	 * 
	 * @param env L'environnement contenant les variables et références.
	 */
	public Interpreter(Environment env) {
		this.env = env;
	}

	/**
	 * Fonction pour afficher l'état actuel de l'environnement. Utilisée
	 * principalement pour des fins de débogage afin de visualiser les variables et
	 * leurs valeurs.
	 *
	 * @param env L'environnement à afficher.
	 */
	public void recupEnvironment(Environment env) {
		Iterator it = env.variables.entrySet().iterator();// Crée un itérateur pour parcourir les entrées de la map
															// 'variables' de l'environnement.
		System.out.println("Début env");// Affiche un message de début d'affichage.
		while (it.hasNext()) {// Tant qu'il y a des éléments dans l'itérateur.
			Map.Entry me = (Map.Entry) it.next();// Récupère l'élément courant de l'itérateur (une paire clé-valeur).
			System.out.println("Key: [" + me.getKey() + "], Value: [" + me.getValue() + "]");// Affiche la clé (nom de
																								// la variable) et la
																								// valeur (la référence
																								// de la variable).
		}
	}

	/**
	 * Fonction qui exécute une expression en récupérant la référence correspondante
	 * dans l'environnement et en appelant sa méthode 'run'.
	 *
	 * @param expr L'expression à exécuter, représentée par un nœud d'expression.
	 * @return La valeur calculée en exécutant la référence trouvée dans
	 *         l'environnement.
	 * @throws RuntimeException Si la référence n'est pas trouvée dans
	 *                          l'environnement.
	 */
	public Reference compute(SNode expr) {// Prend un nœud d'expression (SNode) en entrée, qui contient la référence à
											// calculer.
		String receiverName = expr.get(0).contents(); // Exemple : "space.robi.robi"
		// Découpe en ["space", "robi", "robi"]
		Reference receive = env.getReferenceByName(receiverName);// Recherche la référence dans l'environnement à l'aide
																	// du nom.
		// Si la référence n'est pas trouvée, une exception est lancée pour signaler
		// l'erreur.
		if (receive == null) {
			throw new RuntimeException("reference inconnue" + receiverName);
		}

		return receive.run(expr);// Appelle la méthode 'run' de la référence et retourne son résultat.
	}
}
