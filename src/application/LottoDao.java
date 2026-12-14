package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/*
 * Author: Vadim Gubin
 * Student ID: 301538942
 * Date: December 13, 2026
 * Description: JDBC for the lotto_results table. Insert with a PreparedStatement,
 * then read the row back by run_id to confirm it was stored.
 */

public class LottoDao {

	public int saveDraw(LottoDraw draw) throws SQLException {
		String query = "INSERT INTO lotto_results(minimum_number, maximum_number, quantity, generated_numbers) "
				+ "VALUES(?, ?, ?, ?)";
		try (Connection connection = Database.getDBConnection();
				PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
			int counter = 1;
			statement.setInt(counter++, draw.getMinimum());
			statement.setInt(counter++, draw.getMaximum());
			statement.setInt(counter++, draw.getQuantity());
			statement.setString(counter++, draw.getFormattedNumbers());
			int rows = statement.executeUpdate();
			if (rows != 1) {
				throw new SQLException("The draw was not inserted");
			}
			try (ResultSet keys = statement.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getInt(1);
				}
			}
			throw new SQLException("No run_id came back from lotto_results");
		}
	}

	public String findNumbers(int runId) throws SQLException {
		String query = "SELECT generated_numbers FROM lotto_results WHERE run_id = ?";
		try (Connection connection = Database.getDBConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			statement.setInt(1, runId);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return resultSet.getString(1);
				}
			}
		}
		return null;
	}
}
