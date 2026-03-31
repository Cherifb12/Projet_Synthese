package exercice5_IHM;

/**
 * Représente une commande graphique pour le système ROBI. Cette classe permet
 * de modéliser les éléments graphiques (formes, textes) avec leurs propriétés.
 */

class GraphicCommand {
	// type de l'élément graphique (rect, oval, label, etc.)
	String type;
	// position x,y de l'élément
	// dimensions de l'élément (pour les formes)
	int x, y, width, height;

	// couleur de l'élément au format String
	String color;
	// texte à afficher (pour les labels)
	String text;
	// Identifiant unique de l'élément dans la hiérarchie ROBI

	String name;

	/**
	 * Constructeur pour les formes géométriques (rectangles, ovales, etc.)
	 * 
	 * @param type   Type de la forme (rect, oval, etc.)
	 * @param x      Position x
	 * @param y      Position y
	 * @param width  Largeur
	 * @param height Hauteur
	 * @param color  Couleur
	 * @param name   Identifiant complet de l'élément
	 */

	public GraphicCommand(String type, int x, int y, int width, int height, String color, String name) {
		this.type = type;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.color = color;
		this.name = name;
	}

	/**
	 * Constructeur pour les éléments textuels (labels)
	 * 
	 * @param type  Doit être "label"
	 * @param x     Position x
	 * @param y     Position y
	 * @param text  Texte à afficher
	 * @param color Couleur du texte
	 * @param name  Identifiant complet de l'élément
	 */

	public GraphicCommand(String type, int x, int y, String text, String color, String name) {
		this.type = type;
		this.x = x;
		this.y = y;
		this.text = text;
		this.color = color;
		this.name = name;
	}

	/**
	 * Constructeur simplifié pour les formes géométriques (sans nom spécifique)
	 */

	public GraphicCommand(String type, int x, int y, int width, int height, String color) {
		this(type, x, y, width, height, color, "default"); // Constructeur par défaut pour compatibilité
	}

	/**
	 * Constructeur simplifié pour les textes (sans nom spécifique)
	 */
	public GraphicCommand(String type, int x, int y, String text, String color) {
		this(type, x, y, text, color, "default"); // Constructeur par défaut pour compatibilité
	}

	/**
	 * Met à jour la position de l'élément
	 * 
	 * @param newX Nouvelle coordonnée x
	 * @param newY Nouvelle coordonnée y
	 */
	public void updatePosition(int newX, int newY) {
		this.x = newX;
		this.y = newY;
	}

	/**
	 * Met à jour la couleur de l'élément
	 * 
	 * @param newColor Nouvelle couleur
	 */
	public void updateColor(String newColor) {
		this.color = newColor;
	}

	/**
	 * Met à jour la taille de l'élément
	 * 
	 * @param newWidth  Nouvelle largeur
	 * @param newHeight Nouvelle hauteur
	 */
	public void updateSize(int newWidth, int newHeight) {
		this.width = newWidth;
		this.height = newHeight;
	}

	/**
	 * Génère une représentation textuelle de la commande
	 * 
	 * @return String au format "type x y width height color" ou "type x y text
	 *         color"
	 */
	@Override
	public String toString() {
		if (type.equals("label")) {
			return String.format("%s %d %d %s %s", type, x, y, text, color);
		}
		return String.format("%s %d %d %d %d %s", type, x, y, width, height, color);
	}
}
