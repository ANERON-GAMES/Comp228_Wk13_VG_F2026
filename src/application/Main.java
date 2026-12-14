package application;

import java.util.Hashtable;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/*
 * Author: Vadim Gubin
 * Student ID: 301538942
 * Date: December 13, 2026
 * Description: Lotto Number Generator screen. The button checks the input and the
 * five-run limit, then a Thread with LottoTask does the draw and the database work.
 */

public class Main extends Application {

	public static final int MAX_RUNS = 5;
	public static final int LOWEST = 0;
	public static final int HIGHEST = 100;

	private final Hashtable<Integer, String> runResults = new Hashtable<Integer, String>();
	private int completedRuns = 0;

	private TextField minimumField;
	private TextField maximumField;
	private TextField quantityField;
	private Button generateButton;
	private TextField latestField;
	private TextArea historyArea;
	private Label statusLabel;

	@Override
	public void start(Stage primaryStage) {
		try {
			primaryStage.setTitle("Lotto Number Generator");

			GridPane grid = new GridPane();
			grid.setAlignment(Pos.TOP_LEFT);
			grid.setHgap(10);
			grid.setVgap(10);
			grid.setPadding(new Insets(25, 25, 25, 25));
			ColumnConstraints labelColumn = new ColumnConstraints();
			labelColumn.setMinWidth(130);
			ColumnConstraints fieldColumn = new ColumnConstraints();
			fieldColumn.setHgrow(Priority.ALWAYS);
			grid.getColumnConstraints().addAll(labelColumn, fieldColumn);

			Text sceneTitle = new Text("Quick Pick Lotto");
			sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
			grid.add(sceneTitle, 0, 0, 2, 1);

			minimumField = new TextField();
			minimumField.setPromptText("0 to 100");
			grid.add(new Label("Minimum Number:"), 0, 1);
			grid.add(minimumField, 1, 1);

			maximumField = new TextField();
			maximumField.setPromptText("0 to 100");
			grid.add(new Label("Maximum Number:"), 0, 2);
			grid.add(maximumField, 1, 2);

			quantityField = new TextField();
			quantityField.setPromptText("how many balls");
			grid.add(new Label("Quantity of Balls:"), 0, 3);
			grid.add(quantityField, 1, 3);

			generateButton = new Button("Generate Lotto Numbers");
			HBox buttonBox = new HBox(10);
			buttonBox.setAlignment(Pos.BOTTOM_RIGHT);
			buttonBox.getChildren().add(generateButton);
			grid.add(buttonBox, 1, 4);

			latestField = new TextField();
			latestField.setEditable(false);
			latestField.setPromptText("no draw yet");
			grid.add(new Label("Latest Result:"), 0, 5);
			grid.add(latestField, 1, 5);

			historyArea = new TextArea();
			historyArea.setEditable(false);
			historyArea.setPrefRowCount(6);
			grid.add(new Label("Run History:"), 0, 6);
			grid.add(historyArea, 1, 6);

			statusLabel = new Label("Enter a range from 0 to 100 and the quantity of balls.");
			statusLabel.setWrapText(true);
			statusLabel.setMaxWidth(380);
			grid.add(new Label("Status Message:"), 0, 7);
			grid.add(statusLabel, 1, 7);

			generateButton.setOnAction(actionEvent -> startDraw());

			Scene scene = new Scene(grid, 600, 440);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// runs on the JavaFX thread: validation and the five-run check, then hand over to a Thread
	private void startDraw() {
		if (completedRuns >= MAX_RUNS) {
			statusLabel.setText("Limit reached. " + MAX_RUNS + " runs were completed in this session. "
					+ "Restart the application to start a new session.");
			return;
		}

		Integer minimum = readWholeNumber(minimumField.getText(), "Minimum Number");
		if (minimum == null) {
			return;
		}
		Integer maximum = readWholeNumber(maximumField.getText(), "Maximum Number");
		if (maximum == null) {
			return;
		}
		Integer quantity = readWholeNumber(quantityField.getText(), "Quantity of Balls");
		if (quantity == null) {
			return;
		}

		if (minimum < LOWEST || minimum > HIGHEST || maximum < LOWEST || maximum > HIGHEST) {
			statusLabel.setText("Minimum and Maximum must be from " + LOWEST + " to " + HIGHEST + ".");
			return;
		}
		if (minimum > maximum) {
			statusLabel.setText("Minimum must be less than or equal to Maximum.");
			return;
		}
		if (quantity <= 0) {
			statusLabel.setText("Quantity of Balls must be a positive whole number.");
			return;
		}
		int available = maximum - minimum + 1;
		if (quantity > available) {
			statusLabel.setText("Quantity of Balls cannot exceed " + available + ". That is how many unique values "
					+ "exist from " + minimum + " to " + maximum + ".");
			return;
		}

		int runNumber = completedRuns + 1;
		generateButton.setDisable(true);
		statusLabel.setText("Run " + runNumber + " in progress. Generating " + quantity
				+ " numbers and saving to lotto_db.");

		LottoDraw draw = new LottoDraw(minimum, maximum, quantity);
		Thread worker = new Thread(new LottoTask(draw, this), "lotto-run-" + runNumber);
		worker.setDaemon(true);
		worker.start();
	}

	private Integer readWholeNumber(String text, String fieldName) {
		String value = text.trim();
		if (value.equals("")) {
			statusLabel.setText(fieldName + " is blank.");
			return null;
		}
		try {
			return Integer.valueOf(value);
		} catch (NumberFormatException exception) {
			statusLabel.setText(fieldName + " must be a whole number. \"" + value + "\" is not.");
			return null;
		}
	}

	// LottoTask calls this with Platform.runLater after the row is in the database
	public void drawSaved(LottoDraw draw, int runId) {
		completedRuns++;
		runResults.put(completedRuns, draw.getFormattedNumbers());
		latestField.setText(draw.getFormattedNumbers());
		showHistory();
		int left = MAX_RUNS - completedRuns;
		String note = "Run " + completedRuns + " saved in lotto_results as run_id " + runId + ".";
		if (left > 0) {
			statusLabel.setText(note + " " + left + " runs left in this session.");
		} else {
			statusLabel.setText(note + " That was the last of " + MAX_RUNS + " runs for this session.");
		}
		generateButton.setDisable(false);
	}

	public void drawFailed(String message) {
		statusLabel.setText("Failed. " + message + " The run was not counted.");
		generateButton.setDisable(false);
	}

	// the Hashtable keeps run number -> numbers, history is read back from it in run order
	private void showHistory() {
		StringBuilder text = new StringBuilder();
		for (int run = 1; run <= completedRuns; run++) {
			text.append("Run ").append(run).append(": ").append(runResults.get(run)).append("\n");
		}
		historyArea.setText(text.toString());
	}

	public static void main(String[] args) {
		launch(args);
	}
}
