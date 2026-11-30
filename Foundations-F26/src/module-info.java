/**
 * The FoundationsF26 Module for the CSE360 Team-Project
 *
 * This module provides the core application, including the JavaFX-based
 * user interface and database connectivity used by the application.
 *
 * @since 1.0
 */

module FoundationsF26 {
	requires javafx.controls;
	requires java.sql;
	requires javafx.graphics;
<<<<<<< Updated upstream
	requires jdk.incubator.vector;
	requires org.junit.jupiter.api;
	
=======

>>>>>>> Stashed changes
	opens applicationMain to javafx.graphics, javafx.fxml;
}
