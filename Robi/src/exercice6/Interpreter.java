package exercice6;

import stree.parser.SNode;

public class Interpreter {
	// Environnement dans lequel l'interpréteur va chercher les références
	private Environment env;

	// Constructeur de l'interpréteur qui reçoit un environnement
	public Interpreter(Environment env) {
		this.env = env;
	}

	// Méthode principale qui interprète une expression SNode
	public Reference compute(SNode expr) {
		// On récupère le nom de la référence cible (le "receiver")
		String receiverName = expr.get(0).contents();

		// On récupère la référence associée dans l'environnement
		Reference receive = env.getReferenceByName(receiverName);

		// Si la référence n'existe pas, on lève une exception
		if (receive == null) {
			throw new RuntimeException("Référence inconnue : " + receiverName);
		}

		// On exécute la commande ou le script associé à la référence
		return receive.run(expr);
	}

	// Méthode alternative pour résoudre une référence complexe de type a.b.c (non
	// utilisée ici)
	private Reference resolveReference(String name) {
		// Si le nom contient des points, on explore les enfants de manière hiérarchique
		if (name.contains(".")) {
			String[] parts = name.split("\\.");
			Reference base = env.getReferenceByName(parts[0]);
			if (base == null) {
				return null;
			}
			Reference current = base;
			for (int i = 1; i < parts.length; i++) {
				current = current.getChild(parts[i]);
				if (current == null) {
					return null;
				}
			}
			return current;
		} else {
			// Si le nom ne contient pas de points, on fait une recherche simple
			return env.getReferenceByName(name);
		}
	}
}