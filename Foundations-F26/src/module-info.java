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
	requires java.net.http;		// TP4: Groq AI assistant for the Curator
	requires javafx.graphics;
	
	opens applicationMain to javafx.graphics, javafx.fxml;
	requires org.junit.jupiter.api;
	requires org.junit.jupiter.params;	// hw3Tests.CoachingPromptTest uses parameterized tests
	opens roleTests to org.junit.platform.commons;
	opens tp3Tests to org.junit.platform.commons;	// TP3 coaching prompts and participation tests
}
