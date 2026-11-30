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

	static final String STAFF = CoachingPrompt.ROLE_STAFF;
	static final String STUDENT = LessonsLearned.ROLE_CONTRIBUTOR;
	static final String DESCRIPTION = "A description that is long enough to pass.";

	final Database db;
	final Connection raw;
	private final String url;

	TestDatabase(String name) throws SQLException {
		url = "jdbc:h2:mem:tp3_" + name + ";DB_CLOSE_DELAY=-1";
		db = new Database(url);
		db.connectToDatabase();
		raw = DriverManager.getConnection(url, "sa", "");
	}

	void close() throws SQLException {
		try (Statement s = raw.createStatement()) {
			s.execute("DROP ALL OBJECTS");
		}
		raw.close();
		db.closeConnection();
	}

	/** Store a prompt through the normal path and return its id. */
	int prompt(String text, LessonField field, Trigger trigger, String value) {
		CoachingPrompt p = new CoachingPrompt();
		p.setText(text);
		p.setRule(field, trigger, value);
		String error = db.createPrompt(p, "staff1", STAFF);
		if (!error.isEmpty()) throw new IllegalStateException("setup prompt failed: " + error);
		return p.getId();
	}

	/** Register a user who has only the Contributor role. */
	void contributor(String userName) throws SQLException {
		db.register(new User(userName, "Passw0rd!", "Test", "", "User", "", userName + "@test.com",
				false, true, false));
	}

	/** Store a lesson through the normal path and return its id. */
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

	/** Set a stored column with raw SQL, going around every check. */
	void set(String table, String column, Object value, int id) throws SQLException {
		try (PreparedStatement p = raw.prepareStatement(
				"UPDATE " + table + " SET " + column + " = ? WHERE id = ?")) {
			p.setObject(1, value);
			p.setInt(2, id);
			p.executeUpdate();
		}
	}

	/** How many rows a table holds. */
	int count(String table) throws SQLException {
		try (Statement s = raw.createStatement()) {
			ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table);
			rs.next();
			return rs.getInt(1);
		}
	}
}
