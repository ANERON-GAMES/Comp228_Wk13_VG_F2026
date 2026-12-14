package application;

import java.util.ArrayList;
import java.util.List;

/*
 * Author: Vadim Gubin
 * Student ID: 301538942
 * Date: December 13, 2026
 * Description: One lotto draw. Holds the input settings and the numbers that came out.
 */

public class LottoDraw {

	private final int minimum;
	private final int maximum;
	private final int quantity;
	private List<Integer> numbers = new ArrayList<Integer>();

	public LottoDraw(int minimum, int maximum, int quantity) {
		this.minimum = minimum;
		this.maximum = maximum;
		this.quantity = quantity;
	}

	public int getMinimum() {
		return minimum;
	}

	public int getMaximum() {
		return maximum;
	}

	public int getQuantity() {
		return quantity;
	}

	public List<Integer> getNumbers() {
		return numbers;
	}

	public void setNumbers(List<Integer> numbers) {
		this.numbers = numbers;
	}

	// "12, 20, 22, 23, 28, 42" is what goes to the screen, the Hashtable and the table
	public String getFormattedNumbers() {
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < numbers.size(); i++) {
			if (i > 0) {
				text.append(", ");
			}
			text.append(numbers.get(i));
		}
		return text.toString();
	}
}
