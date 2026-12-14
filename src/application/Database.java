package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Author: Vadim Gubin
 * Student ID: 301538942
 * Date: December 13, 2026
 * Description: Opens the MySQL connection for lotto_db.
 * Login is root / comp228. Change it if your server uses another password.
 */

public class Database {

	private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
	private static final String DB_CONNECTION = "jdbc:mysql://localhost:3306/lotto_db"
			+ "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Toronto";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "comp228";

	private Database() {
	}

	public static Connection getDBConnection() throws SQLException {
		try {
			Class.forName(DB_DRIVER);
		} catch (ClassNotFoundException exception) {
			throw new SQLException("MySQL driver was not found on the build path");
		}
		return DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
	}
}
