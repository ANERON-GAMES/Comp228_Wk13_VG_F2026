/*
 * Author: Vadim Gubin
 * Student ID: 301538942
 * Date: December 13, 2026
 * Description: JavaFX module for the Lotto Number Generator.
 */
module Lab6_VadimGubin {
	requires javafx.controls;
	requires java.sql;
	requires javafx.graphics;
	requires mysql.connector.j;

	opens application to javafx.graphics, javafx.fxml;
}
