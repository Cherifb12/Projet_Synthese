package exercice6;

import java.util.HashMap;
import java.util.Map;

import graphicLayer.GSpace;
import stree.parser.SNode;
import stree.parser.SDefaultNode;

/**
 * La classe Reference représente un objet manipulable dans l’environnement
 * d’exécution. Elle peut contenir des commandes primitives, des scripts, des
 * références enfants, et elle peut exécuter des scripts ou des commandes.
 */
public class Reference {
	// Objet représenté par cette référence
	private Object receiver;

	// Commandes primitives associées à cette référence (nom → commande)
	private Map<String, Command> primitives = new HashMap<>();

	// Scripts associés à cette référence (nom → script SNode)
	private Map<String, SNode> scripts = new HashMap<>();

	// Références enfants accessibles par nom
	Map<String, Reference> children = new HashMap<>();

	// Environnement global dans lequel cette référence évolue
	private Environment globalEnv;

	/**
	 * Constructeur minimal, sans environnement.
	 * 
	 * @param receiver l’objet associé à cette référence
	 */
	public Reference(Object receiver) {
		this(receiver, null);
	}

	/**
	 * Constructeur avec environnement global.
	 * 
	 * @param receiver  l’objet associé
	 * @param globalEnv l’environnement global
	 */
	public Reference(Object receiver, Environment globalEnv) {
		this.receiver = receiver;
		this.globalEnv = globalEnv;
	}

	/**
	 * Récupère l’objet associé à cette référence.
	 * 
	 * @return l’objet receiver
	 */
	public Object getReceiver() {
		return receiver;
	}

	/**
	 * Ajoute une commande primitive à cette référence.
	 * 
	 * @param name le nom de la commande
	 * @param cmd  la commande à ajouter
	 */
	public void addCommand(String name, Command cmd) {
		primitives.put(name, cmd);
	}

	/**
	 * Ajoute une référence enfant.
	 * 
	 * @param name le nom de l’enfant
	 * @param ref  la référence associée
	 */
	public void addChild(String name, Reference ref) {
		children.put(name, ref);
	}

	/**
	 * Récupère une référence enfant par son nom.
	 * 
	 * @param name le nom de l’enfant
	 * @return la référence associée, ou null si non trouvée
	 */
	public Reference getChild(String name) {
		return children.get(name);
	}

	/**
	 * Ajoute un script nommé à cette référence.
	 * 
	 * @param name   le nom du script
	 * @param script l’arbre syntaxique représentant le script
	 */
	public void addScript(String name, SNode script) {
		System.out.println("Ajout du script '" + name + "' : " + script.toString());
		scripts.put(name, script);
	}

	/**
	 * Exécute une commande ou un script à partir d’un SNode (instruction).
	 * 
	 * @param method le nœud représentant la commande ou le script
	 * @return la référence résultante de l’exécution
	 */
	public Reference run(SNode method) {
		String cmdName = method.get(1).contents(); // Nom de la commande ou du script
		Command cmd = primitives.get(cmdName); // Recherche parmi les commandes

		if (cmd != null) {
			return cmd.run(this, method);
		}

		SNode script = scripts.get(cmdName); // Recherche parmi les scripts
		if (script != null) {
			System.out.println("Exécution du script '" + cmdName + "' : " + script.toString());
			return executeScript(script, method);
		}

		throw new RuntimeException("Unknown command or script: " + cmdName);
	}

	/**
	 * Exécute un script, en construisant un environnement local.
	 * 
	 * @param script le script à exécuter
	 * @param method les arguments passés à l’appel
	 * @return la dernière référence retournée par les instructions du script
	 */
	private Reference executeScript(SNode script, SNode method) {
		SNode params = script.get(0); // Paramètres déclarés dans le script
		Environment localEnv = new Environment(globalEnv); // Environnement local pour le script
		localEnv.addReference("self", this); // Ajout de "self"

		// Association des paramètres formels aux valeurs passées
		for (int i = 1; i < params.size(); i++) {
			String paramName = params.get(i).contents();
			if (i + 1 < method.size()) {
				String paramValue = method.get(i + 1).contents();
				System.out.println("Ajout paramètre : " + paramName + " = " + paramValue);
				localEnv.addReference(paramName, new Reference(paramValue));
			}
		}

		Interpreter interpreter = new Interpreter(localEnv);
		Reference lastResult = this;

		// Exécution de chaque instruction du corps du script
		for (int i = 1; i < script.size(); i++) {
			SNode instr = script.get(i);
			SNode substituted = substituteParams(instr, localEnv); // Substitution des paramètres
			System.out.println("Exécution de : " + substituted.toString());
			Reference result = interpreter.compute(substituted); // Exécution de l’instruction

			if (result != null) {
				lastResult = result;
				// Si la commande est "add", on ajoute le résultat aux enfants
				if (instr.get(1).contents().equals("add") && result != null) {
					String name = instr.get(2).contents();
					this.addChild(name, result);
					localEnv.addReference(name, result);
				}
			}
		}
		return lastResult;
	}

	/**
	 * Substitue les paramètres dans une expression par leur valeur dans
	 * l’environnement.
	 * 
	 * @param expr l’expression à substituer
	 * @param env  l’environnement contenant les paramètres
	 * @return une nouvelle expression avec les valeurs substituées
	 */
	private SNode substituteParams(SNode expr, Environment env) {
		SDefaultNode substituted = new SDefaultNode();

		for (int i = 0; i < expr.size(); i++) {
			SNode node = expr.get(i);
			if (node.isLeaf()) {
				String content = node.contents();
				Reference ref = env.getReferenceByName(content);

				if (ref != null && ref.getReceiver() instanceof String) {
					// Substitution par une chaîne de caractères
					SDefaultNode newNode = new SDefaultNode();
					newNode.setContents((String) ref.getReceiver());
					substituted.addChild(newNode);
				} else if (content.equals("self")) {
					// Substitution spéciale pour "self"
					SDefaultNode newNode = new SDefaultNode();
					newNode.setContents(getSelfName());
					substituted.addChild(newNode);
				} else {
					substituted.addChild(node); // Pas de substitution nécessaire
				}
			} else {
				substituted.addChild(substituteParams(node, env)); // Substitution récursive
			}
		}
		return substituted;
	}

	/**
	 * Tente d’obtenir un nom symbolique pour "self" à partir de l’environnement.
	 * 
	 * @return le nom sous forme de chaîne
	 */
	private String getSelfName() {
		if (receiver instanceof GSpace) {
			return "space";
		}
		if (globalEnv == null) {
			return receiver.toString();
		}
		for (String name : globalEnv.variables.keySet()) {
			Reference ref = globalEnv.variables.get(name);
			if (ref == this) {
				return name;
			}
			for (String childName : ref.children.keySet()) {
				if (ref.children.get(childName) == this) {
					return name + "." + childName;
				}
			}
		}
		return receiver.toString(); // Nom par défaut
	}

	/**
	 * Retourne l’environnement global associé à cette référence.
	 * 
	 * @return l’environnement global
	 */
	public Environment getEnvironment() {
		return globalEnv;
	}
}