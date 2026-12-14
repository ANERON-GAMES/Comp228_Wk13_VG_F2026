package application;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.application.Platform;

/*
 * Author: Vadim Gubin
 * Student ID: 301538942
 * Date: December 13, 2026
 * Description: Runnable for one lotto run. A worker Thread picks unique numbers
 * with SecureRandom, saves the draw with JDBC and reports back through Platform.runLater.
 */

public class LottoTask implements Runnable {

	private final LottoDraw draw;
	private final Main screen;
	private final LottoDao dao = new LottoDao();
	private final SecureRandom random = new SecureRandom();

	public LottoTask(LottoDraw draw, Main screen) {
		this.draw = draw;
		this.screen = screen;
	}

	@Override
	public void run() {
		try {
			List<Integer> numbers = pickNumbers(draw.getMinimum(), draw.getMaximum(), draw.getQuantity());
			draw.setNumbers(numbers);
			int runId = dao.saveDraw(draw);
			String stored = dao.findNumbers(runId);
			if (!draw.getFormattedNumbers().equals(stored)) {
				throw new SQLException("Row " + runId + " does not match the draw");
			}
			Platform.runLater(() -> screen.drawSaved(draw, runId));
		} catch (SQLException exception) {
			String message = "Database error. " + exception.getMessage();
			Platform.runLater(() -> screen.drawFailed(message));
		} catch (Exception exception) {
			String message = "Worker error. " + exception;
			Platform.runLater(() -> screen.drawFailed(message));
		}
	}

	// unique numbers inside the range, sorted ascending
	private List<Integer> pickNumbers(int minimum, int maximum, int quantity) {
		List<Integer> numbers = new ArrayList<Integer>();
		int span = maximum - minimum + 1;
		while (numbers.size() < quantity) {
			int candidate = minimum + random.nextInt(span);
			if (!numbers.contains(candidate)) {
				numbers.add(candidate);
			}
		}
		Collections.sort(numbers);
		return numbers;
	}
}
