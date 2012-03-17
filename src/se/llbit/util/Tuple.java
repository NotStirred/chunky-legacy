package se.llbit.util;

/**
 * Java doesn't have a Pair class.
 * 
 * @author Jesper &Ouml;qvist (jesper.oqvist@cs.lth.se)
 *
 * @param <U>
 * @param <V>
 */
public class Tuple<U, V> {
	public U thing1;
	public V thing2;
	public Tuple(U one, V two) {
		thing1 = one;
		thing2 = two;
	}
}
