package exercice5.examples;

import exercice5.Exercice5;

public class Example1 {

	/*
	 * Ajoute un rectangle robi avec ses propriétés par défaut On doit voir un
	 * rectangle bleu en (0,0)
	 * 
	 */
	String script = "(space add robi (Rect new))\n" + "(space.robi setDim 50 50)\n"
			+ "(space.robi add robi (Rect new))\n" + "(space.robi.robi setColor red)\n" + "(space.robi setColor white)";

	public void launch() {
		Exercice5 exo = new Exercice5();

		exo.oneShot(script);

	}

	public static void main(String[] args) {
		new Example1().launch();

	}
}
