package tp3Tests;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import database.Database;
import entityClasses.CoachingPrompt;
import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.LessonsLearned;
import entityClasses.User;

/*******
 * <p> Title: TestDatabase Class. </p>
 *
 * <p> Description: A fresh in-memory database for one TP3 test, so the real ~/FoundationDatabase
 * is never touched, plus the few helpers the story tests share.  A second raw connection lets a
 * test damage a stored row the way an edited database file would.</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3
 */
class TestDatabase {

	/** The Staff role name. */
	static final String STAFF = CoachingPrompt.ROLE_STAFF;
	/** The Contributor (student) role name. */
	static final String STUDENT = LessonsLearned.ROLE_CONTRIBUTOR;
	/** A lesson description long enough to pass validation. */
	static final String DESCRIPTION = "A description that is long enough to pass.";

	/** The test database, opened through the normal Database class. */
	final Database db;
	/** A second, raw connection used to damage stored rows and count them. */
	final Connection raw;
	/** JDBC URL of this in-memory test database. */
	private final String url;

	/**
	 * Opens a fresh in-memory database for one test.
	 *
	 * @param name is a short name that keeps this database apart from other tests
	 * @throws SQLException if the database cannot be opened
	 */
	TestDatabase(String name) throws SQLException {
		url = "jdbc:h2:mem:tp3_" + name + ";DB_CLOSE_DELAY=-1";
		db = new Database(url);
		db.connectToDatabase();
		raw = DriverManager.getConnection(url, "sa", "");
	}

	/**
	 * Deletes everything in the test database and closes both connections.
	 *
	 * @throws SQLException if the database cannot be cleared or closed
	 */
	void close() throws SQLException {
		try (Statement s = raw.createStatement()) {
			s.execute("DROP ALL OBJECTS");
		}
		raw.close();
		db.closeConnection();
	}

	/**
	 * Store a prompt through the normal path and return its id.
	 *
	 * @param text is the advice the student sees
	 * @param field is the lesson field the prompt is about
	 * @param trigger is when the prompt appears
	 * @param value is the trigger's setting ("" for EMPTY)
	 * @return the stored prompt's id
	 */
	int prompt(String text, LessonField field, Trigger trigger, String value) {
		CoachingPrompt p = new CoachingPrompt();
		p.setText(text);
		p.setRule(field, trigger, value);
		String error = db.createPrompt(p, "staff1", STAFF);
		if (!error.isEmpty()) throw new IllegalStateException("setup prompt failed: " + error);
		return p.getId();
	}

	/**
	 * Register a user who has only the Contributor role.
	 *
	 * @param userName is the new user's username
	 * @throws SQLException if the user cannot be stored
	 */
	void contributor(String userName) throws SQLException {
		db.register(new User(userName, "Passw0rd!", "Test", "", "User", "", userName + "@test.com",
				false, true, false));
	}

	/**
	 * Store a lesson through the normal path and return its id.
	 *
	 * @param title is the lesson title
	 * @param author is the username of the lesson's author
	 * @param module is the course module number
	 * @return the stored lesson's id
	 */
	int lesson(String title, String author, int module) {
		LessonsLearned l = new LessonsLearned();
		l.setTitle(title);
		l.setDescription(DESCRIPTION);
		l.setAuthor(author);
		l.setCategory(LessonsLearned.Category.HOMEWORK);
		l.setModule(module);
		String error = db.createLesson(l);
		if (!error.isEmpty()) throw new IllegalStateException("setup lesson failed: " + error);
		return l.getId();
	}

	/**
	 * Set a stored column with raw SQL, going around every check.
	 *
	 * @param table is the table to change
	 * @param column is the column to change
	 * @param value is the new value
	 * @param id is the id of the row to change
	 * @throws SQLException if the update fails
	 */
	void set(String table, String column, Object value, int id) throws SQLException {
		try (PreparedStatement p = raw.prepareStatement(
				"UPDATE " + table + " SET " + column + " = ? WHERE id = ?")) {
			p.setObject(1, value);
			p.setInt(2, id);
			p.executeUpdate();
		}
	}

	/**
	 * How many rows a table holds.
	 *
	 * @param table is the table to count
	 * @return the number of rows
	 * @throws SQLException if the count fails
	 */
	int count(String table) throws SQLException {
		try (Statement s = raw.createStatement()) {
			ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table);
			rs.next();
			return rs.getInt(1);
		}
	}
}
