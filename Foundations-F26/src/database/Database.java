package database;

import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.time.LocalDateTime;

import java.util.Map;

import lessonsLearned.*;
import entityClasses.CoachingPrompt;
import entityClasses.CoachingPromptList;
import entityClasses.EffortStatistics;
import entityClasses.EngagementReport;
import entityClasses.ParticipationReport;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import entityClasses.User;


/*******
 * <p> Title: Database Class. </p>
 * 
 * <p> Description: This is an in-memory database built on H2.  Detailed documentation of H2 can
 * be found at https://www.h2database.com/html/main.html (Click on "PDF (2MB)" on the l3ft side
 * of the page under the heading "Reference" for a PDF of 438 pages.)  This class leverages H2
 * and provides numerous special supporting methods.
 * </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 2.00		2025-04-29 Updated and expanded from the version produce by Pravalika 
 * 							Mukkiri and Ishwarya Hidkimath Basavaraj
 * @version 2.01		2025-12-17 Minor updates for Spring 2026
 * 
 * @version 3 2026-10-26 Updated to include Contributors CRUD by Cardin
 * 
 * @version 4 2026-11-11 Invitation codes now have a deadline and expire (Cardin, TP3)
 */

/*
 * The Database class is responsible for establishing and managing the connection to the database,
 * and performing operations such as user registration, login validation, handling invitation 
 * codes, and numerous other database related functions.
 */

public class Database {

	// JDBC driver name and database URL 
	static final String JDBC_DRIVER = "org.h2.Driver";   
	static final String DB_URL = "jdbc:h2:~/FoundationDatabase";  

	//  Database credentials 
	static final String USER = "sa"; 
	static final String PASS = ""; 

	//  Shared variables used within this class
	private Connection connection = null;		// Singleton to access the database
	private Statement statement = null;			// The H2 Statement is used to construct queries
	private final String dbUrl;					// DB_URL, unless a test passes its own

	// These are the easily accessible attributes of the currently logged-in user
	// This is only useful for single user applications
	private String currentUsername;
	private String currentPassword;
	private String currentFirstName;
	private String currentMiddleName;
	private String currentLastName;
	private String currentPreferredFirstName;
	private String currentEmailAddress;
	private boolean currentAdminRole;
	private boolean currentContributor;
	private boolean currentNewRole2;
	private boolean currentCurator;
	// Variables for temporary password handling
		private boolean tempPassword;
		private String TemporaryPassword;

		/** Number of days an invitation stays valid when no deadline is given (used by the GUI). */
		public static final int DEFAULT_INVITATION_DAYS = 7;

	/*******
	 * <p> Method: Database </p>
	 * 
	 * <p> Description: The default constructor used to establish this singleton object.</p>
	 * 
	 */
	
	public Database () {
		this(DB_URL);
	}


	/*******
	 * <p> Method: Database(String url) </p>
	 *
	 * <p> Description: Used by the HW3 tests to open a separate H2 database, so the tests never
	 * 		change the real ~/FoundationDatabase file.</p>
	 *
	 * @param url is the JDBC URL of the database to open, e.g. jdbc:h2:mem:hw3test
	 */
	public Database (String url) {
		dbUrl = url;
	}

	
/*******
 * <p> Method: connectToDatabase </p>
 * 
 * <p> Description: Used to establish the in-memory instance of the H2 database from secondary
 *		storage.</p>
 *
 * @throws SQLException when the DriverManager is unable to establish a connection
 * 
 */
	public void connectToDatabase() throws SQLException {
		try {
			Class.forName(JDBC_DRIVER); // Load the JDBC driver
			connection = DriverManager.getConnection(dbUrl, USER, PASS);
			statement = connection.createStatement(); 
			// You can use this command to clear the database and restart from fresh.
			//statement.execute("DROP ALL OBJECTS");

			createTables();  // Create the necessary tables if they don't exist
		} catch (ClassNotFoundException e) {
			System.err.println("JDBC Driver not found: " + e.getMessage());
		}
	}

	
/*******
 * <p> Method: createTables </p>
 * 
 * <p> Description: Used to create new instances of the two database tables used by this class.</p>
 * 
 */
	private void createTables() throws SQLException {
		// Create the user database
		String userTable = "CREATE TABLE IF NOT EXISTS userDB ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "userName VARCHAR(255) UNIQUE, "
				+ "password VARCHAR(255), "
				+ "firstName VARCHAR(255), "
				+ "middleName VARCHAR(255), "
				+ "lastName VARCHAR (255), "
				+ "preferredFirstName VARCHAR(255), "
				+ "emailAddress VARCHAR(255), "
				+ "adminRole BOOL DEFAULT FALSE, "
				+ "contributorRole BOOL DEFAULT FALSE, "
				+ "newRole2 BOOL DEFAULT FALSE, "
				+ "tempPassword BOOL DEFAULT FALSE, "
				+ "TemporaryPassword VARCHAR(255) DEFAULT NULL)";
		statement.execute(userTable);

		// TP4: Curator role.  Added with ALTER so databases created before TP4 still work.
		statement.execute("ALTER TABLE userDB ADD COLUMN IF NOT EXISTS curatorRole BOOL DEFAULT FALSE");

		// Databases made before the Contributor rename call this column newRole1.
		statement.execute("ALTER TABLE userDB ALTER COLUMN IF EXISTS newRole1 RENAME TO contributorRole");
		
		// Create the invitation codes table
		String invitationCodesTable = "CREATE TABLE IF NOT EXISTS InvitationCodes ("
		        + "code VARCHAR(10) PRIMARY KEY, "
		        + "emailAddress VARCHAR(255), "
		        + "role VARCHAR(255))";
	    statement.execute(invitationCodesTable);
	    
	    // Add the deadline column.  "IF NOT EXISTS" lets this run safely on databases created
	    // before deadlines existed, because CREATE TABLE IF NOT EXISTS will not add new columns
	    // to a table that is already there.
	    statement.execute("ALTER TABLE InvitationCodes ADD COLUMN IF NOT EXISTS deadline TIMESTAMP");
	    
	    // Create the lessons learned table (core fields, locking, and experience information)
	    String lessonsTable = "CREATE TABLE IF NOT EXISTS lessonsDB ("
	            + "id INT AUTO_INCREMENT PRIMARY KEY, "
	            + "title VARCHAR(100), "
	            + "description VARCHAR(2000), "
	            + "author VARCHAR(255), "
	            + "category VARCHAR(20), "
	            + "moduleNumber INT, "
	            + "dateCreated VARCHAR(30), "
	            + "dateUpdated VARCHAR(30), "
	            + "lockedFields VARCHAR(200) DEFAULT '', "
	            + "whatWasDone VARCHAR(2000), "
	            + "howItWasDone VARCHAR(2000), "
	            + "hoursSpent DOUBLE DEFAULT 0, "
	            + "effortNotes VARCHAR(2000))";
	    statement.execute(lessonsTable);

	    // A database made before lessons had locking and experience has a lessonsDB without those
	    // columns, and CREATE TABLE IF NOT EXISTS leaves that old table as it is.  Add any missing
	    // column so the read path does not fail on every row (TP3 fix for HW3 defect D3).
	    // The first lessons table called the description "body".
	    statement.execute("ALTER TABLE lessonsDB ALTER COLUMN IF EXISTS body RENAME TO description");
	    String[] lessonUpgrades = {
	            "description VARCHAR(2000)",
	            "moduleNumber INT",
	            "dateCreated VARCHAR(30)",
	            "dateUpdated VARCHAR(30)",
	            "lockedFields VARCHAR(200) DEFAULT ''",
	            "whatWasDone VARCHAR(2000)",
	            "howItWasDone VARCHAR(2000)",
	            "hoursSpent DOUBLE DEFAULT 0",
	            "effortNotes VARCHAR(2000)" };
	    for (String column : lessonUpgrades)
	        statement.execute("ALTER TABLE lessonsDB ADD COLUMN IF NOT EXISTS " + column);

	    // TP4 Curator columns: search terms, whole-lesson lock, and merged time/effort
	    // statistics with their visibility.  Added with ALTER so existing databases still work.
	    String[] curatorColumns = {
	    		"searchTerms VARCHAR(1000) DEFAULT ''",
	    		"lessonLocked BOOL DEFAULT FALSE",
	    		"statCount INT DEFAULT 0",
	    		"statMeanHours DOUBLE DEFAULT 0",
	    		"statMedianHours DOUBLE DEFAULT 0",
	    		"statMinHours DOUBLE DEFAULT 0",
	    		"statMaxHours DOUBLE DEFAULT 0",
	    		"statStdDevHours DOUBLE DEFAULT 0",
	    		"statSourceIds VARCHAR(500) DEFAULT ''",
	    		"statEffortSummary VARCHAR(2000) DEFAULT ''",
	    		"statsVisible BOOL DEFAULT FALSE"
	    };
	    for (String column : curatorColumns)
	    	statement.execute("ALTER TABLE lessonsDB ADD COLUMN IF NOT EXISTS " + column);

	    // Create the coaching prompts table (TP3: Staff Automated Feedback & AI Coaching Prompts).
	    // "trigger" is an SQL keyword, so the columns carry a "prompt" prefix.
	    String promptsTable = "CREATE TABLE IF NOT EXISTS coachingPromptsDB ("
	            + "id INT AUTO_INCREMENT PRIMARY KEY, "
	            + "promptText VARCHAR(200), "
	            + "promptField VARCHAR(20), "
	            + "promptTrigger VARCHAR(20), "
	            + "triggerValue VARCHAR(20), "
	            + "enabled BOOL DEFAULT TRUE, "
	            + "updatedBy VARCHAR(255))";
	    statement.execute(promptsTable);

	    // TP3: modules and lessons that staff have looked at on the No Engagement page.
	    String reviewsTable = "CREATE TABLE IF NOT EXISTS engagementReviewsDB ("
	            + "itemKind VARCHAR(10), "
	            + "itemKey VARCHAR(20), "
	            + "reviewedBy VARCHAR(255), "
	            + "reviewedAt VARCHAR(30), "
	            + "PRIMARY KEY (itemKind, itemKey))";
	    statement.execute(reviewsTable);
	}


/*******
 * <p> Method: isDatabaseEmpty </p>
 * 
 * <p> Description: If the user database has no rows, true is returned, else false.</p>
 * 
 * @return true if the database is empty, else it returns false
 * 
 */
	public boolean isDatabaseEmpty() {
		String query = "SELECT COUNT(*) AS count FROM userDB";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count") == 0;
			}
		}  catch (SQLException e) {
	        return false;
	    }
		return true;
	}
	
	
/*******
 * <p> Method: getNumberOfUsers </p>
 * 
 * <p> Description: Returns an integer .of the number of users currently in the user database. </p>
 * 
 * @return the number of user records in the database.
 * 
 */
	public int getNumberOfUsers() {
		String query = "SELECT COUNT(*) AS count FROM userDB";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch (SQLException e) {
	        return 0;
	    }
		return 0;
	}

/*******
 * <p> Method: register(User user) </p>
 * 
 * <p> Description: Creates a new row in the database using the user parameter. </p>
 * 
 * @param user specifies a user object to be added to the database.
 * 
 * @throws SQLException when there is an issue creating the SQL command or executing it.
 */
	public void register(User user) throws SQLException {
		String insertUser = "INSERT INTO userDB (userName, password, firstName, middleName, "
				+ "lastName, preferredFirstName, emailAddress, adminRole, contributorRole, newRole2, "
				+ "curatorRole, tempPassword, TemporaryPassword) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			currentUsername = user.getUserName();
			pstmt.setString(1, currentUsername);
			
			currentPassword = user.getPassword();
			pstmt.setString(2, currentPassword);
			
			currentFirstName = user.getFirstName();
			pstmt.setString(3, currentFirstName);
			
			currentMiddleName = user.getMiddleName();			
			pstmt.setString(4, currentMiddleName);
			
			currentLastName = user.getLastName();
			pstmt.setString(5, currentLastName);
			
			currentPreferredFirstName = user.getPreferredFirstName();
			pstmt.setString(6, currentPreferredFirstName);
			
			currentEmailAddress = user.getEmailAddress();
			pstmt.setString(7, currentEmailAddress);
			
			currentAdminRole = user.getAdminRole();
			pstmt.setBoolean(8, currentAdminRole);
			
			currentContributor = user.getContributor();
			pstmt.setBoolean(9, currentContributor);
			
			currentNewRole2 = user.getNewRole2();
			pstmt.setBoolean(10, currentNewRole2);

			currentCurator = user.getCuratorRole();
			pstmt.setBoolean(11, currentCurator);

			tempPassword = user.hasTempPassword();
			pstmt.setBoolean(12, tempPassword);

			TemporaryPassword = user.getTempPassword();
			pstmt.setString(13, TemporaryPassword);

			pstmt.executeUpdate();
		}
		
	}
	
	public boolean deleteUser(String username) {
	    String query = "DELETE FROM userDB WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, username);
	        int affectedRows = pstmt.executeUpdate();
	        return affectedRows > 0;
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	
/*******
 *  <p> Method: List getUserList() </p>
 *  
 *  <P> Description: Generate an List of Strings, one for each user in the database,
 *  starting with "Select User" at the start of the list. </p>
 *  
 *  @return a list of userNames found in the database.
 */
	public List<String> getUserList () {
		List<String> userList = new ArrayList<String>();
		userList.add("<Select a User>");
		String query = "SELECT userName FROM userDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				userList.add(rs.getString("userName"));
			}
		} catch (SQLException e) {
	        return null;
	    }
//		System.out.println(userList);
		return userList;
	}

/*******
 * <p> Method: boolean loginAdmin(User user) </p>
 * 
 * <p> Description: Check to see that a user with the specified username, password, and role
 * 		is the same as a row in the table for the username, password, and role. </p>
 * 
 * @param user specifies the specific user that should be logged in playing the Admin role.
 * 
 * @return true if the specified user has been logged in as an Admin else false.
 * 
 */
	public boolean loginAdmin(User user){
		// Validates an admin user's login credentials so the user can login in as an Admin.
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "adminRole = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();	// If a row is returned, rs.next() will return true		
		} catch  (SQLException e) {
	        e.printStackTrace();
	    }
		return false;
	}
	
	
/*******
 * <p> Method: boolean loginContributor(User user) </p>
 * <p> Description: Check to see that a user with the specified username, password, and role is the same as a row in the table for the username, password, and role. </p>
 * @param user specifies the specific user that should be logged in playing the Contributor role.
 * @return true if the specified user has been logged in as a Contributor else false.
 */
public boolean loginContributor(User user) {
    String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND contributorRole = TRUE";
    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
        pstmt.setString(1, user.getUserName());
        pstmt.setString(2, user.getPassword());
        ResultSet rs = pstmt.executeQuery();
        return rs.next(); // If a row is returned, rs.next() will return true
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

	/*******
	 * <p> Method: boolean loginRole2(User user) </p>
	 * 
	 * <p> Description: Check to see that a user with the specified username, password, and role
	 * 		is the same as a row in the table for the username, password, and role. </p>
	 * 
	 * @param user specifies the specific user that should be logged in playing the Reviewer role.
	 * 
	 * @return true if the specified user has been logged in as an Student else false.
	 * 
	 */
	// Validates a reviewer user's login credentials.
	public boolean loginRole2(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "newRole2 = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch  (SQLException e) {
		       e.printStackTrace();
		}
		return false;
	}
	
	
	/*******
	 * <p> Method: boolean loginCurator(User user) </p>
	 *
	 * <p> Description: Check that a user with the specified username and password exists and
	 * 		plays the Curator role (TP4). </p>
	 *
	 * @param user specifies the user that should be logged in playing the Curator role.
	 *
	 * @return true if the specified user has been logged in as a Curator else false.
	 */
	public boolean loginCurator(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "curatorRole = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch  (SQLException e) {
		       e.printStackTrace();
		}
		return false;
	}


	/*******
	 * <p> Method: boolean doesUserExist(User user) </p>
	 * 
	 * <p> Description: Check to see that a user with the specified username is  in the table. </p>
	 * 
	 * @param userName specifies the specific user that we want to determine if it is in the table.
	 * 
	 * @return true if the specified user is in the table else false.
	 * 
	 */
	// Checks if a user already exists in the database based on their userName.
	public boolean doesUserExist(String userName) {
	    String query = "SELECT COUNT(*) FROM userDB WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            // If the count is greater than 0, the user exists
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume user doesn't exist
	}

	
	/*******
	 * <p> Method: int getNumberOfRoles(User user) </p>
	 * 
	 * <p> Description: Determine the number of roles a specified user plays. </p>
	 * 
	 * @param user specifies the specific user that we want to determine if it is in the table.
	 * 
	 * @return the number of roles this user plays (0 - 5).
	 * 
	 */	
	// Get the number of roles that this user plays
	public int getNumberOfRoles (User user) {
		int numberOfRoles = 0;
		if (user.getAdminRole()) numberOfRoles++;
		if (user.getContributor()) numberOfRoles++;
		if (user.getNewRole2()) numberOfRoles++;
		if (user.getCuratorRole()) numberOfRoles++;
		return numberOfRoles;
	}	

	
	/*******
	 * <p> Method: String generateInvitationCode(String emailAddress, String role) </p>
	 * 
	 * <p> Description: Given an email address and a role, this method creates an invitation code
	 * that expires DEFAULT_INVITATION_DAYS days from now.  It keeps the original signature so the
	 * existing invitation GUI does not need to change.</p>
	 * 
	 * @param emailAddress specifies the email address for this new user.
	 * 
	 * @param role specifies the role that this new user will play.
	 * 
	 * @return the six-character code the new user enters to set up an account.
	 * 
	 */
	public String generateInvitationCode(String emailAddress, String role) {
		LocalDateTime now = LocalDateTime.now();
		return generateInvitationCode(emailAddress, role, now.plusDays(DEFAULT_INVITATION_DAYS), now);
	}
	
	
	/*******
	 * <p> Method: String generateInvitationCode(String emailAddress, String role,
	 * 		LocalDateTime deadline, LocalDateTime now) </p>
	 * 
	 * <p> Description: Creates an invitation code with a deadline for joining the system and adds
	 * a record to the InvitationCodes table.  The code can be used until (but not at) the
	 * deadline.  The current time is passed in rather than read from the clock so the deadline
	 * rules can be tested exactly.</p>
	 * 
	 * @param emailAddress specifies the email address for this new user.
	 * 
	 * @param role specifies the role that this new user will play.
	 * 
	 * @param deadline is the date and time after which the code can no longer be used.
	 * 
	 * @param now is the current date and time.
	 * 
	 * @return the six-character code, or null if the database could not store it.
	 * 
	 * @throws IllegalArgumentException if the deadline is missing or is not in the future.
	 */
	public String generateInvitationCode(String emailAddress, String role,
			LocalDateTime deadline, LocalDateTime now) {
		
		// Every invitation must have a deadline (user story: "a deadline for joining the system")
		if (deadline == null)
			throw new IllegalArgumentException("An invitation must have a deadline.");
		
		// A deadline that is now or in the past would create a code that is already expired
		if (!deadline.isAfter(now))
			throw new IllegalArgumentException("The invitation deadline must be in the future.");
		
	    String code = UUID.randomUUID().toString().substring(0, 6); // Random 6-character code
	    String query = "INSERT INTO InvitationCodes (code, emailaddress, role, deadline) "
	    		+ "VALUES (?, ?, ?, ?)";

	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.setString(2, emailAddress);
	        pstmt.setString(3, role);
	        pstmt.setTimestamp(4, Timestamp.valueOf(deadline));
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return null;		// Do not hand out a code that was never saved
	    }
	    return code;
	}
	
	
	/*******
	 * <p> Method: String validateInvitationCode(String code, LocalDateTime now) </p>
	 * 
	 * <p> Description: Decides whether an invitation code can be used to create an account right
	 * now.  A code is valid only if it exists and the current time is before its deadline.  An
	 * expired code is removed from the table as soon as it is detected.  Codes created before
	 * deadlines existed have no deadline and are treated as expired, so old codes cannot be used
	 * forever (the safe choice for access control).</p>
	 * 
	 * @param code is the six-character invitation code entered by the new user.
	 * 
	 * @param now is the current date and time.
	 * 
	 * @return an empty string if the code may be used, else a message to show the user.
	 */
	public String validateInvitationCode(String code, LocalDateTime now) {
		
		// Empty input is rejected before touching the database
		if (code == null || code.trim().isEmpty())
			return "Please enter an invitation code.";
		
		String query = "SELECT deadline FROM InvitationCodes WHERE code = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, code.trim());
			ResultSet rs = pstmt.executeQuery();
			
			// No matching row: the code was never created, was already used, or was mistyped
			if (!rs.next())
				return "This invitation code is not valid.";
			
			Timestamp deadline = rs.getTimestamp("deadline");
			
			// Expired when there is no deadline, or when now is at or after the deadline
			if (deadline == null || !now.isBefore(deadline.toLocalDateTime())) {
				removeInvitationAfterUse(code.trim());
				return "This invitation code has expired. Please ask an Admin for a new invitation.";
			}
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while checking the invitation code.";
		}
	}
	
	
	/*******
	 * <p> Method: int removeExpiredInvitations(LocalDateTime now) </p>
	 * 
	 * <p> Description: Removes every invitation whose deadline has passed (or that has no
	 * deadline), so expired invitations no longer appear in the list.  The GUI should call this
	 * before showing the list of outstanding invitations.</p>
	 * 
	 * @param now is the current date and time.
	 * 
	 * @return the number of expired invitations removed, or -1 on a database error.
	 */
	public int removeExpiredInvitations(LocalDateTime now) {
		String query = "DELETE FROM InvitationCodes WHERE deadline IS NULL OR deadline <= ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setTimestamp(1, Timestamp.valueOf(now));
			return pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			return -1;
		}
	}

	
	/*******
	 * <p> Method: int getNumberOfInvitations() </p>
	 * 
	 * <p> Description: Determine the number of outstanding invitations in the table.</p>
	 *  
	 * @return the number of invitations in the table.
	 * 
	 */
	// Number of invitations in the database
	public int getNumberOfInvitations() {
		String query = "SELECT COUNT(*) AS count FROM InvitationCodes";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch  (SQLException e) {
	        e.printStackTrace();
	    }
		return 0;
	}
	
	
	/*******
	 * <p> Method: boolean emailaddressHasBeenUsed(String emailAddress) </p>
	 * 
	 * <p> Description: Determine if an email address has been user to establish a user.</p>
	 * 
	 * @param emailAddress is a string that identifies a user in the table
	 *  
	 * @return true if the email address is in the table, else return false.
	 * 
	 */
	// Check to see if an email address is already in the database
	public boolean emailaddressHasBeenUsed(String emailAddress) {
	    String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE emailAddress = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, emailAddress);
	        ResultSet rs = pstmt.executeQuery();
	 //     System.out.println(rs);
	        if (rs.next()) {
	            // Mark the code as used
	        	return rs.getInt("count")>0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return false;
	}
	
	
	/*******
	 * <p> Method: String getRoleGivenAnInvitationCode(String code) </p>
	 * 
	 * <p> Description: Get the role associated with an invitation code.</p>
	 * 
	 * @param code is the 6 character String invitation code
	 *  
	 * @return the role for the code or an empty string.
	 * 
	 */
	// Obtain the roles associated with an invitation code.
	public String getRoleGivenAnInvitationCode(String code) {
	    String query = "SELECT * FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code != null ? code.trim() : "");
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("role");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return "";
	}

	
	/*******
	 * <p> Method: String getEmailAddressUsingCode (String code ) </p>
	 * 
	 * <p> Description: Get the email addressed associated with an invitation code.</p>
	 * 
	 * @param code is the 6 character String invitation code
	 *  
	 * @return the email address for the code or an empty string.
	 * 
	 */
	// For a given invitation code, return the associated email address of an empty string
	public String getEmailAddressUsingCode (String code ) {
	    String query = "SELECT emailAddress FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("emailAddress");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return "";
	}
	
	
	/*******
	 * <p> Method: void removeInvitationAfterUse(String code) </p>
	 * 
	 * <p> Description: Remove an invitation record once it is used.</p>
	 * 
	 * @param code is the 6 character String invitation code
	 *  
	 */
	// Remove an invitation using an email address once the user account has been setup
	public void removeInvitationAfterUse(String code) {
	    String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	int counter = rs.getInt(1);
	            // Only do the remove if the code is still in the invitation table
	        	if (counter > 0) {
        			query = "DELETE FROM InvitationCodes WHERE code = ?";
	        		try (PreparedStatement pstmt2 = connection.prepareStatement(query)) {
	        			pstmt2.setString(1, code);
	        			pstmt2.executeUpdate();
	        		}catch (SQLException e) {
	        	        e.printStackTrace();
	        	    }
	        	}
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return;
	}
	
	/*******
	 * <p> Method: void updatePassword(String userName, String newPassword) </p>
	 * 
	 * <p> Description: Update the password of a user given that user's user name and the new
	 *		password.</p>
	 * 
	 * @param userName is the username of the user
	 * 
	 * @param newPassword is the new password for the user
	 *  
	 */
	public void updatePassword(String userName, String newPassword) {
	    String query = "UPDATE userDB SET password = ? WHERE userName = ?";
	    try (PreparedStatement ps = connection.prepareStatement(query)) {
	        ps.setString(1, newPassword);
	        ps.setString(2, userName);
	        ps.executeUpdate();
	        tempPassword = false;
	        TemporaryPassword = null;
	    } catch (SQLException e) {
	        System.err.println("*** ERROR *** Database error trying to update password: " + e.getMessage());
	        e.printStackTrace();
	    }
	}
	
	
	/*******.
	 * <p> Method: String getFirstName(String username) </p>
	 * 
	 * <p> Description: Get the first name of a user given that user's username.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @return the first name of a user given that user's username 
	 *  
	 */
	// Get the First Name
	public String getFirstName(String username) {
		String query = "SELECT firstName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("firstName"); // Return the first name if user exists
	        }
			
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	

	/*******
	 * <p> Method: void updateFirstName(String username, String firstName) </p>
	 * 
	 * <p> Description: Update the first name of a user given that user's username and the new
	 *		first name.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @param firstName is the new first name for the user
	 *  
	 */
	// update the first name
	public void updateFirstName(String username, String firstName) {
	    String query = "UPDATE userDB SET firstName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, firstName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentFirstName = firstName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

	
	/*******
	 * <p> Method: String getMiddleName(String username) </p>
	 * 
	 * <p> Description: Get the middle name of a user given that user's username.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @return the middle name of a user given that user's username 
	 *  
	 */
	// get the middle name
	public String getMiddleName(String username) {
		String query = "SELECT MiddleName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("middleName"); // Return the middle name if user exists
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}

	
	/*******
	 * <p> Method: void updateMiddleName(String username, String middleName) </p>
	 * 
	 * <p> Description: Update the middle name of a user given that user's username and the new
	 * 		middle name.</p>
	 * 
	 * @param username is the username of the user
	 *  
	 * @param middleName is the new middle name for the user
	 *  
	 */
	// update the middle name
	public void updateMiddleName(String username, String middleName) {
	    String query = "UPDATE userDB SET middleName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, middleName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentMiddleName = middleName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	
	/*******
	 * <p> Method: String getLastName(String username) </p>
	 * 
	 * <p> Description: Get the last name of a user given that user's username.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @return the last name of a user given that user's username 
	 *  
	 */
	// get he last name
	public String getLastName(String username) {
		String query = "SELECT LastName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("lastName"); // Return last name role if user exists
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	
	
	/*******
	 * <p> Method: void updateLastName(String username, String lastName) </p>
	 * 
	 * <p> Description: Update the middle name of a user given that user's username and the new
	 * 		middle name.</p>
	 * 
	 * @param username is the username of the user
	 *  
	 * @param lastName is the new last name for the user
	 *  
	 */
	// update the last name
	public void updateLastName(String username, String lastName) {
	    String query = "UPDATE userDB SET lastName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, lastName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentLastName = lastName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	
	/*******
	 * <p> Method: String getPreferredFirstName(String username) </p>
	 * 
	 * <p> Description: Get the preferred first name of a user given that user's username.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @return the preferred first name of a user given that user's username 
	 *  
	 */
	// get the preferred first name
	public String getPreferredFirstName(String username) {
		String query = "SELECT preferredFirstName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("firstName"); // Return the preferred first name if user exists
	        }
			
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	
	
	/*******
	 * <p> Method: void updatePreferredFirstName(String username, String preferredFirstName) </p>
	 * 
	 * <p> Description: Update the preferred first name of a user given that user's username and
	 * 		the new preferred first name.</p>
	 * 
	 * @param username is the username of the user
	 *  
	 * @param preferredFirstName is the new preferred first name for the user
	 *  
	 */
	// update the preferred first name of the user
	public void updatePreferredFirstName(String username, String preferredFirstName) {
	    String query = "UPDATE userDB SET preferredFirstName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, preferredFirstName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentPreferredFirstName = preferredFirstName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	
	/*******
	 * <p> Method: String getEmailAddress(String username) </p>
	 * 
	 * <p> Description: Get the email address of a user given that user's username.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @return the email address of a user given that user's username 
	 *  
	 */
	// get the email address
	public String getEmailAddress(String username) {
		String query = "SELECT emailAddress FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("emailAddress"); // Return the email address if user exists
	        }
			
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	
	
	/*******
	 * <p> Method: void updateEmailAddress(String username, String emailAddress) </p>
	 * 
	 * <p> Description: Update the email address name of a user given that user's username and
	 * 		the new email address.</p>
	 * 
	 * @param username is the username of the user
	 *  
	 * @param emailAddress is the new preferred first name for the user
	 *  
	 */
	// update the email address
	public void updateEmailAddress(String username, String emailAddress) {
	    String query = "UPDATE userDB SET emailAddress = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, emailAddress);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentEmailAddress = emailAddress;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	
	/*******
	 * <p> Method: boolean getUserAccountDetails(String username) </p>
	 * 
	 * <p> Description: Get all the attributes of a user given that user's username.</p>
	 * 
	 * @param username is the username of the user
	 * 
	 * @return true of the get is successful, else false
	 *  
	 */
	// get the attributes for a specified user
	public boolean getUserAccountDetails(String username) {
		String query = "SELECT * FROM userDB WHERE username = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();			
			rs.next();
	    	currentUsername = rs.getString(2);
	    	currentPassword = rs.getString(3);
	    	currentFirstName = rs.getString(4);
	    	currentMiddleName = rs.getString(5);
	    	currentLastName = rs.getString(6);
	    	currentPreferredFirstName = rs.getString(7);
	    	currentEmailAddress = rs.getString(8);
	    	currentAdminRole = rs.getBoolean(9);
	    	currentContributor = rs.getBoolean(10);
	    	currentNewRole2 = rs.getBoolean(11);
	    	currentCurator = rs.getBoolean("curatorRole");
			return true;
	    } catch (SQLException e) {
			return false;
	    }
	}
	
	
	/*******
	 * <p> Method: boolean updateUserRole(String username, String role, String value) </p>
	 * 
	 * <p> Description: Update a specified role for a specified user's and set and update all the
	 * 		current user attributes.</p>
	 * 
	 * @param username is the username of the user
	 *  
	 * @param role is string that specifies the role to update
	 * 
	 * @param value is the string that specified TRUE or FALSE for the role
	 * 
	 * @return true if the update was successful, else false
	 *  
	 */
	public boolean updateUserRole(String username, String role, String value) {
	    if (role.compareTo("Admin") == 0) {
	        String query = "UPDATE userDB SET adminRole = ? WHERE username = ?";
	        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	            pstmt.setString(1, value);
	            pstmt.setString(2, username);
	            pstmt.executeUpdate();
	            if (value.compareTo("true") == 0) currentAdminRole = true;
	            else currentAdminRole = false;
	            return true;
	        } catch (SQLException e) {
	            return false;
	        }
	    } 
	    else if (role.compareTo("Contributor") == 0 || role.compareTo("Role1") == 0) {
	        String query = "UPDATE userDB SET contributorRole = ? WHERE username = ?";
	        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	            pstmt.setString(1, value);
	            pstmt.setString(2, username);
	            pstmt.executeUpdate();
	            if (value.compareTo("true") == 0) currentContributor = true;
	            else currentContributor = false;
	            return true;
	        } catch (SQLException e) {
	            return false;
	        }
	    } 
	    else if (role.compareTo("Role2") == 0) {
	        String query = "UPDATE userDB SET newRole2 = ? WHERE username = ?";
	        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	            pstmt.setString(1, value);
	            pstmt.setString(2, username);
	            pstmt.executeUpdate();
	            if (value.compareTo("true") == 0) currentNewRole2 = true;
	            else currentNewRole2 = false;
	            return true;
	        } catch (SQLException e) {
	            return false;
	        }
	    }
	    else if (role.compareTo("Curator") == 0) {
	        String query = "UPDATE userDB SET curatorRole = ? WHERE username = ?";
	        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	            pstmt.setString(1, value);
	            pstmt.setString(2, username);
	            pstmt.executeUpdate();
	            currentCurator = value.compareTo("true") == 0;
	            return true;
	        } catch (SQLException e) {
	            return false;
	        }
	    }
	    return false;
	}
	
	
	// Attribute getters for the current user
	/*******
	 * <p> Method: String getCurrentUsername() </p>
	 * 
	 * <p> Description: Get the current user's username.</p>
	 * 
	 * @return the username value is returned
	 *  
	 */
	public String getCurrentUsername() { return currentUsername;};

	
	/*******
	 * <p> Method: String getCurrentPassword() </p>
	 * 
	 * <p> Description: Get the current user's password.</p>
	 * 
	 * @return the password value is returned
	 *  
	 */
	public String getCurrentPassword() { return currentPassword;};

	
	public boolean hasTempPassword() {return tempPassword;}
	
	public String getTempPassword() {return TemporaryPassword;}
	
	/*******
	 * <p> Method: boolean setTempPassword(String username, String otp) </p>
	 * 
	 * <p> Description: Updates the user's password to a one-time password and sets 
	 * the temporary password flags so they are forced to reset it upon login. </p>
	 */
	public boolean setTempPassword(String username, String otp) {
	    String query = "UPDATE userDB SET password = ?, tempPassword = TRUE, TemporaryPassword = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, otp);
	        pstmt.setString(2, otp);
	        pstmt.setString(3, username);
	        
	        int affectedRows = pstmt.executeUpdate();
	        
	        // If the updated user is the one currently logged in, update local variables
	        if (affectedRows > 0 && username.equals(currentUsername)) {
	            currentPassword = otp;
	            tempPassword = true;
	            TemporaryPassword = otp;
	        }
	        
	        return affectedRows > 0;
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	
	/*******
	 * <p> Method: String getCurrentFirstName() </p>
	 * 
	 * <p> Description: Get the current user's first name.</p>
	 * 
	 * @return the first name value is returned
	 *  
	 */
	public String getCurrentFirstName() { return currentFirstName;};

	
	/*******
	 * <p> Method: String getCurrentMiddleName() </p>
	 * 
	 * <p> Description: Get the current user's middle name.</p>
	 * 
	 * @return the middle name value is returned
	 *  
	 */
	public String getCurrentMiddleName() { return currentMiddleName;};

	
	/*******
	 * <p> Method: String getCurrentLastName() </p>
	 * 
	 * <p> Description: Get the current user's last name.</p>
	 * 
	 * @return the last name value is returned
	 *  
	 */
	public String getCurrentLastName() { return currentLastName;};

	
	/*******
	 * <p> Method: String getCurrentPreferredFirstName( </p>
	 * 
	 * <p> Description: Get the current user's preferred first name.</p>
	 * 
	 * @return the preferred first name value is returned
	 *  
	 */
	public String getCurrentPreferredFirstName() { return currentPreferredFirstName;};

	
	/*******
	 * <p> Method: String getCurrentEmailAddress() </p>
	 * 
	 * <p> Description: Get the current user's email address name.</p>
	 * 
	 * @return the email address value is returned
	 *  
	 */
	public String getCurrentEmailAddress() { return currentEmailAddress;};

	
	/*******
	 * <p> Method: boolean getCurrentAdminRole() </p>
	 * 
	 * <p> Description: Get the current user's Admin role attribute.</p>
	 * 
	 * @return true if this user plays an Admin role, else false
	 *  
	 */
	public boolean getCurrentAdminRole() { return currentAdminRole;};

	
	/*******
	 * <p> Method: boolean getCurrentNewRole1() </p>
	 * 
	 * <p> Description: Get the current user's Student role attribute.</p>
	 * 
	 * @return true if this user plays a Student role, else false
	 *  
	 */
	public boolean getCurrentNewContributor() { return currentContributor;};

	
	/*******
	 * <p> Method: boolean getCurrentNewRole2() </p>
	 * 
	 * <p> Description: Get the current user's Reviewer role attribute.</p>
	 * 
	 * @return true if this user plays a Reviewer role, else false
	 *  
	 */
	public boolean getCurrentNewRole2() { return currentNewRole2;};


	/*******
	 * <p> Method: boolean getCurrentCuratorRole() </p>
	 *
	 * <p> Description: Get the current user's Curator role attribute (TP4).</p>
	 *
	 * @return true if this user plays the Curator role, else false
	 */
	public boolean getCurrentCuratorRole() { return currentCurator;};

	/*******
	 * <p> Method: String createLesson(LessonsLearned lesson) </p>
	 * 
	 * <p> Description: Validates a lesson, confirms its author is an existing user, and inserts
	 * 		it into the lessonsDB table. On success the database-assigned id is stored in the
	 * 		lesson object.  An error message is returned instead of throwing so the caller can
	 * 		show it directly to the user.</p>
	 * 
	 * @param lesson specifies the lesson to be stored.
	 * 
	 * @return an empty string if the lesson was created, else a helpful error message.
	 */
	public String createLesson(LessonsLearned lesson) {
		String error = LessonsLearned.validateLesson(lesson);
		if (!error.isEmpty()) return error;
		
		// Only the database can see the user table, so this check lives here
		if (!doesUserExist(lesson.getAuthor()))
			return "Author '" + lesson.getAuthor() + "' is not an existing user.";
		
		String insert = "INSERT INTO lessonsDB (title, description, author, category, "
				+ "moduleNumber, dateCreated, dateUpdated) VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insert,
				Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setString(1, lesson.getTitle());
			pstmt.setString(2, lesson.getDescription());
			pstmt.setString(3, lesson.getAuthor());
			pstmt.setString(4, lesson.getCategory().name());
			pstmt.setInt(5, lesson.getModule());
			pstmt.setString(6, lesson.getDateCreated());
			pstmt.setString(7, lesson.getDateUpdated());
			pstmt.executeUpdate();
			
			try (ResultSet keys = pstmt.getGeneratedKeys()) {
				if (keys.next()) lesson.setId(keys.getInt(1));
			}
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while creating the lesson: " + e.getMessage();
		}
	}

	
	/*******
	 * <p> Method: LessonsLearned getLesson(int id) </p>
	 * 
	 * <p> Description: Read one lesson given its id.</p>
	 * 
	 * @param id is the unique id of the lesson
	 * 
	 * @return the lesson, or null if no lesson has that id.
	 */
	public LessonsLearned getLesson(int id) {
		String query = "SELECT * FROM lessonsDB WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) return buildLesson(rs);
		} catch (SQLException | RuntimeException e) {
			// A damaged row is reported as "not readable" instead of crashing the caller (D2).
			System.err.println("Lesson " + id + " could not be read: " + e.getMessage());
		}
		return null;
	}


	/*******
	 * <p> Method: boolean lessonRowExists(int id) </p>
	 *
	 * <p> Description: Whether a row with this id is stored, whatever is in it.  getLesson
	 * 		returns null for a damaged row, so this is how the access checks tell "no such lesson"
	 * 		apart from "the lesson is there but cannot be read".</p>
	 */
	private boolean lessonRowExists(int id) {
		try (PreparedStatement pstmt = connection.prepareStatement(
				"SELECT COUNT(*) FROM lessonsDB WHERE id = ?")) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			return rs.next() && rs.getInt(1) > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	
	/*******
	 * <p> Method: LessonCollection getAllLessons() </p>
	 * 
	 * <p> Description: Read every lesson in the database.  The collection is empty (never null)
	 * 		when there are no lessons.</p>
	 * 
	 * @return a LessonCollection holding all stored lessons.
	 */
	public LessonsLearnedList getAllLessons() {
		return runLessonQuery("SELECT * FROM lessonsDB ORDER BY id", null);
	}

	
	/*******
	 * <p> Method: LessonCollection getLessonsByCategory(LessonsLearned.Category category) </p>
	 * 
	 * <p> Description: Read the subset of lessons that have a given category.</p>
	 * 
	 * @param category is the category to match
	 * 
	 * @return a LessonCollection of matching lessons, possibly empty.
	 */
	public LessonsLearnedList getLessonsByCategory(LessonsLearned.Category category) {
		if (category == null) return new LessonsLearnedList();
		return runLessonQuery("SELECT * FROM lessonsDB WHERE category = ? ORDER BY id",
				category.name());
	}

	
	/*******
	 * <p> Method: LessonCollection getLessonsByAuthor(String author) </p>
	 * 
	 * <p> Description: Read the subset of lessons written by a given user.</p>
	 * 
	 * @param author is the username of the author
	 * 
	 * @return a LessonCollection of matching lessons, possibly empty.
	 */
	public LessonsLearnedList getLessonsByAuthor(String author) {
		if (author == null) return new LessonsLearnedList();
		return runLessonQuery("SELECT * FROM lessonsDB WHERE author = ? ORDER BY id", author);
	}

	
	/*******
	 * <p> Method: int getNumberOfLessons() </p>
	 * 
	 * <p> Description: Determine the number of lessons currently in the table.</p>
	 * 
	 * @return the number of lessons in the table.
	 */
	public int getNumberOfLessons() {
		String query = "SELECT COUNT(*) AS count FROM lessonsDB";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) return resultSet.getInt("count");
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return 0;
	}

	
	/*******
	 * <p> Method: String checkAccess(int id, String actingUser, String actingRole) </p>
	 * 
	 * <p> Description: Single place that decides whether a user may touch a lesson.  Admin may
	 * 		access any lesson; a Contributor (Role1) only the lessons they authored.  Every
	 * 		read-one, update, delete, and add-experience call goes through here so the rule
	 * 		cannot be forgotten in one operation.</p>
	 * @param id of the lesson
	 * @param actingUser the user acting on the lesson
	 * @param actingRole the role of the user acting on the lesson
	 * 
	 * @return an empty string if access is allowed, else a helpful error message.
	 */
	public String checkAccess(int id, String actingUser, String actingRole) {
		if (!LessonsLearned.ROLE_ADMIN.equals(actingRole)
				&& !LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole)
				&& !LessonsLearned.ROLE_CURATOR.equals(actingRole))
			return "Role '" + actingRole + "' cannot manage lessons. Use Admin, Contributor, or Curator.";
		LessonsLearned stored = getLesson(id);
		if (stored == null && lessonRowExists(id))
			return "Lesson " + id + " cannot be read because its stored data is damaged.";
		if (stored == null) return "No lesson exists with id " + id + ".";
		if (LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole)
				&& !stored.getAuthor().equals(actingUser))
			return "You can only access lessons you created.";
		return "";
	}

	
	/*******
	 * <p> Method: LessonsLearned getLessonForUser(int id, String actingUser, String actingRole) </p>
	 * 
	 * <p> Description: Read one lesson, enforcing the access rules.</p>
	 * @param id of the lesson
	 * @param actingUser is the user acting on the lesson
	 * @param actingRole is the role of the user acting on the lesson
	 * 
	 * @return the lesson, or null if it does not exist or the user may not see it.
	 */
	public LessonsLearned getLessonForUser(int id, String actingUser, String actingRole) {
		if (!checkAccess(id, actingUser, actingRole).isEmpty()) return null;
		return getLesson(id);
	}

	
	/*******
	 * <p> Method: LessonCollection getLessonsForUser(String actingUser, String actingRole) </p>
	 * 
	 * <p> Description: Admin sees every lesson; a Contributor sees only their own.  An
	 * 		unsupported role gets an empty collection.</p>
	 * 
	 * @param actingUser the user acting on the lesson
	 * @param actingRole the role of the user acting on the lesson
	 * @return the LessonsLists of the user
	 */
	public LessonsLearnedList getLessonsForUser(String actingUser, String actingRole) {
		if (LessonsLearned.ROLE_ADMIN.equals(actingRole)
				|| LessonsLearned.ROLE_CURATOR.equals(actingRole)) return getAllLessons();
		if (LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole)) return getLessonsByAuthor(actingUser);
		return new LessonsLearnedList();
	}

	
	/*******
	 * <p> Method: String updateLesson(LessonsLearned lesson, String actingUser, String actingRole) </p>
	 * 
	 * <p> Description: Save changes to a lesson's title, description, category, and module.
	 * 		A Contributor may edit only their own lesson and only unlocked fields, and can never
	 * 		change the locks.  Admin may edit anything and set or clear locks.  The id, author,
	 * 		and creation date never change.</p>
	 * @param lesson that is being updated
	 * @param actingUser is the user acting on the lesson
	 * @param actingRole is the role of the user acting on the lesson
	 * 
	 * @return an empty string on success, else a helpful error message.
	 */
	public String updateLesson(LessonsLearned lesson, String actingUser, String actingRole) {
		if (lesson == null) return "Lesson cannot be null.";
		String error = checkAccess(lesson.getId(), actingUser, actingRole);
		if (!error.isEmpty()) return error;
		error = LessonsLearned.validateLesson(lesson);
		if (!error.isEmpty()) return error;
		
		LessonsLearned stored = getLesson(lesson.getId());
		String locks = stored.getLockedFields();		// contributors keep the stored locks
		
		if (LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole)) {
			if (stored.isLessonLocked())
				return "This lesson has been locked by a Curator and cannot be edited.";
			if (stored.isFieldLocked("title") && !stored.getTitle().equals(lesson.getTitle()))
				return "The title is locked and cannot be edited.";
			if (stored.isFieldLocked("description")
					&& !stored.getDescription().equals(lesson.getDescription()))
				return "The description is locked and cannot be edited.";
			if (stored.isFieldLocked("category") && stored.getCategory() != lesson.getCategory())
				return "The category is locked and cannot be edited.";
			if (stored.isFieldLocked("module") && stored.getModule() != lesson.getModule())
				return "The module is locked and cannot be edited.";
		} else {
			locks = lesson.getLockedFields();			// only Admin or Curator can change locks
		}
		
		lesson.touch();
		String update = "UPDATE lessonsDB SET title = ?, description = ?, category = ?, "
				+ "moduleNumber = ?, lockedFields = ?, dateUpdated = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			pstmt.setString(1, lesson.getTitle());
			pstmt.setString(2, lesson.getDescription());
			pstmt.setString(3, lesson.getCategory().name());
			pstmt.setInt(4, lesson.getModule());
			pstmt.setString(5, locks);
			pstmt.setString(6, lesson.getDateUpdated());
			pstmt.setInt(7, lesson.getId());
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while updating the lesson: " + e.getMessage();
		}
	}

	
	/*******
	 * <p> Method: String deleteLesson(int id, String actingUser, String actingRole) </p>
	 * 
	 * <p> Description: Remove one lesson.  A Contributor may delete only their own lesson, and
	 * 		only if it has no locked fields.  Admin may delete any lesson.</p>
	 * @param id of the lesson
	 * @param actingUser the user changing the lesson
	 * @param actingRole the role of the user acting on the lesson
	 * 
	 * @return an empty string on success, else a helpful error message.
	 */
	public String deleteLesson(int id, String actingUser, String actingRole) {
		// Admin can still remove a damaged row, so the database can be cleaned up from the app.
		boolean adminRemovingDamagedRow = LessonsLearned.ROLE_ADMIN.equals(actingRole)
				&& lessonRowExists(id) && getLesson(id) == null;
		String error = adminRemovingDamagedRow ? "" : checkAccess(id, actingUser, actingRole);
		if (!error.isEmpty()) return error;
		LessonsLearned stored = getLesson(id);
		if (LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole) && stored.isLessonLocked())
			return "This lesson has been locked by a Curator and cannot be deleted.";
		if (LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole) && stored.isLocked())
			return "This lesson has locked fields (" + stored.getLockedFields()
					+ ") and cannot be deleted.";
		
		String delete = "DELETE FROM lessonsDB WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(delete)) {
			pstmt.setInt(1, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while deleting the lesson: " + e.getMessage();
		}
	}

	
	/*******
	 * <p> Method: String addExperience(int id, String actingUser, String actingRole,
	 * 		String what, String how, double hours, String effort) </p>
	 * 
	 * <p> Description: Record (or replace) the experience information for a lesson after a new
	 * 		attempt to use it: what was done, how, hours spent, and team effort.  Allowed even if
	 * 		core fields are locked, because locks protect the core information only.</p>
	 * @param id of the lesson
	 * @param actingUser on the lesson
	 * @param actingRole of the user acting on the lesson
	 * @param what was learned
	 * @param how the lesson was done
	 * @param hours of time spent on the lesson 
	 * @param effort spent on the lesson
	 * 
	 * @return an empty string on success, else a helpful error message.
	 */
	public String addExperience(int id, String actingUser, String actingRole,
			String what, String how, double hours, String effort) {
		String error = checkAccess(id, actingUser, actingRole);
		if (!error.isEmpty()) return error;
		if (LessonsLearned.ROLE_CONTRIBUTOR.equals(actingRole) && getLesson(id).isLessonLocked())
			return "This lesson has been locked by a Curator and cannot be changed.";
		error = LessonsLearned.validateExperience(what, how, hours, effort);
		if (!error.isEmpty()) return error;
		
		String update = "UPDATE lessonsDB SET whatWasDone = ?, howItWasDone = ?, hoursSpent = ?, "
				+ "effortNotes = ?, dateUpdated = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			pstmt.setString(1, what.trim());
			pstmt.setString(2, how.trim());
			pstmt.setDouble(3, hours);
			pstmt.setString(4, effort.trim());
			pstmt.setString(5, java.time.LocalDateTime.now().withNano(0).toString());
			pstmt.setInt(6, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while saving experience information: " + e.getMessage();
		}
	}

	
	/*******
	 * <p> Method: LessonCollection runLessonQuery(String query, String parameter) </p>
	 * 
	 * <p> Description: Shared helper so the "all" and "subset" reads do not repeat the same
	 * 		loop.  The parameter is optional (null means the query has no placeholder).</p>
	 */
	private LessonsLearnedList runLessonQuery(String query, String parameter) {
		LessonsLearnedList result = new LessonsLearnedList();
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			if (parameter != null) pstmt.setString(1, parameter);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// The catch is inside the loop so one bad row cannot hide every other lesson (D1).
				try {
					result.add(buildLesson(rs));
				} catch (RuntimeException e) {
					result.addSkipped(rs.getString("author"));
					System.err.println("Skipped damaged lesson " + rs.getInt("id") + ": "
							+ e.getMessage());
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return result;
	}

	
	/*******
	 * <p> Method: LessonsLearned buildLesson(ResultSet rs) </p>
	 * 
	 * <p> Description: Convert the current row of a result set into a lesson object.</p>
	 */
	private LessonsLearned buildLesson(ResultSet rs) throws SQLException {
		LessonsLearned lesson = new LessonsLearned();
		lesson.setId(rs.getInt("id"));
		lesson.setTitle(rs.getString("title"));
		lesson.setDescription(rs.getString("description"));
		lesson.setAuthor(rs.getString("author"));
		lesson.setCategory(parsePromptEnum(LessonsLearned.Category.class, rs.getString("category")));
		lesson.setModule(rs.getInt("moduleNumber"));
		lesson.setDateCreated(rs.getString("dateCreated"));
		lesson.setDateUpdated(rs.getString("dateUpdated"));
		String locked = rs.getString("lockedFields");
		if (locked != null) lesson.setLockedFields(locked);
		String what = rs.getString("whatWasDone");
		if (what != null)
			lesson.setExperience(what, rs.getString("howItWasDone"),
					rs.getDouble("hoursSpent"), rs.getString("effortNotes"));

		// TP4 Curator columns
		String terms = rs.getString("searchTerms");
		if (terms != null) lesson.setSearchTerms(terms);
		lesson.setLessonLocked(rs.getBoolean("lessonLocked"));
		if (rs.getInt("statCount") > 0)
			lesson.setEffortStatistics(new EffortStatistics(rs.getInt("statCount"),
					rs.getDouble("statMeanHours"), rs.getDouble("statMedianHours"),
					rs.getDouble("statMinHours"), rs.getDouble("statMaxHours"),
					rs.getDouble("statStdDevHours"), rs.getString("statSourceIds"),
					rs.getString("statEffortSummary")));
		lesson.setStatisticsVisible(rs.getBoolean("statsVisible"));
		return lesson;
	}

	/*-********************************************************************************************

	Curator operations (TP4 Curator epics).  Each one is allowed only for the Curator role (or
	Admin, who may do anything), and returns "" on success or a helpful error message.

	*/

	/*******
	 * <p> Method: String checkCurator(String actingRole) </p>
	 *
	 * <p> Description: The single rule for the Curator operations: only a Curator or an Admin
	 * 		may perform them.  A Contributor in particular can never change locks, search terms,
	 * 		or the visibility of statistics.</p>
	 *
	 * @param actingRole the role of the user acting on the lesson
	 *
	 * @return "" if allowed, else an error message.
	 */
	private String checkCurator(String actingRole) {
		if (LessonsLearned.ROLE_CURATOR.equals(actingRole)
				|| LessonsLearned.ROLE_ADMIN.equals(actingRole)) return "";
		return "Only a Curator can perform this action.";
	}


	/*******
	 * <p> Method: String updateSearchTerms(int id, String terms, String actingUser,
	 * 		String actingRole) </p>
	 *
	 * <p> Description: Save the search terms a Curator built (with AI help) for a lesson, so
	 * 		users can find it with words that are not in its title or description.  Allowed even
	 * 		when the lesson is locked, because locks protect the Contributor's content and the
	 * 		search terms belong to the Curator.</p>
	 *
	 * @param id of the lesson
	 * @param terms comma-separated search terms; "" removes them
	 * @param actingUser the user acting on the lesson
	 * @param actingRole the role of the user acting on the lesson
	 *
	 * @return "" on success, else a helpful error message.
	 */
	public String updateSearchTerms(int id, String terms, String actingUser, String actingRole) {
		String error = checkCurator(actingRole);
		if (error.isEmpty()) error = checkAccess(id, actingUser, actingRole);
		if (error.isEmpty()) error = LessonsLearned.validateSearchTerms(terms);
		if (!error.isEmpty()) return error;
		return runLessonUpdate("UPDATE lessonsDB SET searchTerms = ? WHERE id = ?",
				"saving the search terms", LessonsLearned.normalizeSearchTerms(terms), id);
	}


	/*******
	 * <p> Method: String setLessonLocks(int id, boolean lockEntireLesson, String lockedFields,
	 * 		String actingUser, String actingRole) </p>
	 *
	 * <p> Description: Lock the entire lesson and/or specific fields so the Contributor cannot
	 * 		change them or delete the lesson.  Passing false and "" unlocks everything.</p>
	 *
	 * @param id of the lesson
	 * @param lockEntireLesson true to lock the whole lesson
	 * @param lockedFields comma-separated names from LessonsLearned.LOCKABLE_FIELDS
	 * @param actingUser the user acting on the lesson
	 * @param actingRole the role of the user acting on the lesson
	 *
	 * @return "" on success, else a helpful error message.
	 */
	public String setLessonLocks(int id, boolean lockEntireLesson, String lockedFields,
			String actingUser, String actingRole) {
		String error = checkCurator(actingRole);
		if (error.isEmpty()) error = checkAccess(id, actingUser, actingRole);
		if (error.isEmpty()) error = LessonsLearned.validateLockedFields(lockedFields);
		if (!error.isEmpty()) return error;

		// Reuse the entity's normalization so the stored text matches isFieldLocked()
		LessonsLearned normalized = new LessonsLearned();
		normalized.setLockedFields(lockedFields);

		String update = "UPDATE lessonsDB SET lessonLocked = ?, lockedFields = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			pstmt.setBoolean(1, lockEntireLesson);
			pstmt.setString(2, normalized.getLockedFields());
			pstmt.setInt(3, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while saving the locks: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: String mergeEffortStatistics(List&lt;Integer&gt; ids, boolean visible,
	 * 		String actingUser, String actingRole) </p>
	 *
	 * <p> Description: Merge the time and effort data of two or more lessons into statistics
	 * 		(count, mean, median, range, standard deviation, combined effort notes) and store them
	 * 		on every one of those lessons, so whichever lesson a future user opens shows the
	 * 		combined picture.  The visible flag decides whether the Contributors can see them.</p>
	 *
	 * @param ids the ids of the lessons to merge
	 * @param visible true to make the statistics visible to the Contributors
	 * @param actingUser the user acting on the lessons
	 * @param actingRole the role of the user acting on the lessons
	 *
	 * @return "" on success, else a helpful error message.
	 */
	public String mergeEffortStatistics(List<Integer> ids, boolean visible,
			String actingUser, String actingRole) {
		String error = checkCurator(actingRole);
		if (!error.isEmpty()) return error;
		if (ids == null) return "Select at least " + EffortStatistics.MIN_LESSONS_TO_MERGE
				+ " lessons to merge.";

		List<LessonsLearned> lessons = new ArrayList<>();
		for (int id : ids) {
			error = checkAccess(id, actingUser, actingRole);
			if (!error.isEmpty()) return error;
			lessons.add(getLesson(id));
		}
		error = EffortStatistics.validateMerge(lessons);
		if (!error.isEmpty()) return error;
		EffortStatistics stats = EffortStatistics.merge(lessons);

		String update = "UPDATE lessonsDB SET statCount = ?, statMeanHours = ?, "
				+ "statMedianHours = ?, statMinHours = ?, statMaxHours = ?, statStdDevHours = ?, "
				+ "statSourceIds = ?, statEffortSummary = ?, statsVisible = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			for (int id : ids) {
				pstmt.setInt(1, stats.getCount());
				pstmt.setDouble(2, stats.getMeanHours());
				pstmt.setDouble(3, stats.getMedianHours());
				pstmt.setDouble(4, stats.getMinHours());
				pstmt.setDouble(5, stats.getMaxHours());
				pstmt.setDouble(6, stats.getStdDevHours());
				pstmt.setString(7, stats.getSourceIds());
				pstmt.setString(8, stats.getEffortSummary());
				pstmt.setBoolean(9, visible);
				pstmt.setInt(10, id);
				pstmt.addBatch();
			}
			pstmt.executeBatch();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while saving the merged statistics: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: String setStatisticsVisible(int id, boolean visible, String actingUser,
	 * 		String actingRole) </p>
	 *
	 * <p> Description: Show or hide a lesson's merged time and effort statistics from its
	 * 		Contributor.</p>
	 *
	 * @param id of the lesson
	 * @param visible true to show the statistics to the Contributor, false to hide them
	 * @param actingUser the user acting on the lesson
	 * @param actingRole the role of the user acting on the lesson
	 *
	 * @return "" on success, else a helpful error message.
	 */
	public String setStatisticsVisible(int id, boolean visible, String actingUser,
			String actingRole) {
		String error = checkCurator(actingRole);
		if (error.isEmpty()) error = checkAccess(id, actingUser, actingRole);
		if (!error.isEmpty()) return error;
		if (!getLesson(id).hasEffortStatistics())
			return "Lesson ID " + id + " has no merged statistics yet. Merge it with other "
					+ "lessons first.";
		String update = "UPDATE lessonsDB SET statsVisible = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			pstmt.setBoolean(1, visible);
			pstmt.setInt(2, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while changing the visibility: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: String runLessonUpdate(String sql, String what, String value, int id) </p>
	 *
	 * <p> Description: Shared helper for single-text-column updates of one lesson.</p>
	 */
	private String runLessonUpdate(String sql, String what, String value, int id) {
		try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, value);
			pstmt.setInt(2, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while " + what + ": " + e.getMessage();
		}
	}
	
	/*-********************************************************************************************

	Coaching prompts (TP3: Staff Automated Feedback & AI Coaching Prompts, HW3 Task 5 prototype)

	*/

	/*******
	 * <p> Method: String createPrompt(CoachingPrompt prompt, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: Store a new coaching prompt.  Only staff may do this, the prompt must be
	 * 		valid, and it must not duplicate a stored prompt.  On success the prompt's id is set.</p>
	 *
	 * @param prompt is the prompt to store
	 * @param actingUser is the username of the staff member, recorded as the prompt's editor
	 * @param actingRole is the role of the acting user
	 *
	 * @return an empty string if the prompt was stored, else a helpful error message.
	 */
	public String createPrompt(CoachingPrompt prompt, String actingUser, String actingRole) {
		String error = checkPromptChange(prompt, actingRole);
		if (!error.isEmpty()) return error;
		if (isDuplicatePrompt(prompt, 0))
			return "A prompt with the same rule and text already exists.";

		String insert = "INSERT INTO coachingPromptsDB (promptText, promptField, promptTrigger, "
				+ "triggerValue, enabled, updatedBy) VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insert,
				Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setString(1, prompt.getText());
			pstmt.setString(2, prompt.getField().name());
			pstmt.setString(3, prompt.getTrigger().name());
			pstmt.setString(4, prompt.getTriggerValue());
			pstmt.setBoolean(5, prompt.isEnabled());
			pstmt.setString(6, actingUser);
			pstmt.executeUpdate();
			try (ResultSet keys = pstmt.getGeneratedKeys()) {
				if (keys.next()) prompt.setId(keys.getInt(1));
			}
			prompt.setUpdatedBy(actingUser);
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while saving the prompt: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: String updatePrompt(CoachingPrompt prompt, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: Save staff changes to a prompt's text, rule and on/off state.  The same
	 * 		checks as createPrompt apply, and the prompt must still exist.</p>
	 *
	 * @param prompt is the changed prompt; its id says which stored prompt to replace
	 * @param actingUser is the username of the staff member, recorded as the prompt's editor
	 * @param actingRole is the role of the acting user
	 *
	 * @return an empty string on success, else a helpful error message.
	 */
	public String updatePrompt(CoachingPrompt prompt, String actingUser, String actingRole) {
		String error = checkPromptChange(prompt, actingRole);
		if (!error.isEmpty()) return error;
		if (!promptExists(prompt.getId())) return "No prompt exists with id " + prompt.getId() + ".";
		// Leave the prompt's own row out of the duplicate check, or saving a prompt without
		// changing its text would be refused as a duplicate of itself.
		if (isDuplicatePrompt(prompt, prompt.getId()))
			return "A prompt with the same rule and text already exists.";

		String update = "UPDATE coachingPromptsDB SET promptText = ?, promptField = ?, "
				+ "promptTrigger = ?, triggerValue = ?, enabled = ?, updatedBy = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			pstmt.setString(1, prompt.getText());
			pstmt.setString(2, prompt.getField().name());
			pstmt.setString(3, prompt.getTrigger().name());
			pstmt.setString(4, prompt.getTriggerValue());
			pstmt.setBoolean(5, prompt.isEnabled());
			pstmt.setString(6, actingUser);
			pstmt.setInt(7, prompt.getId());
			pstmt.executeUpdate();
			prompt.setUpdatedBy(actingUser);
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while updating the prompt: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: String setPromptEnabled(int id, boolean enabled, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: Turn a prompt on or off.  Students never see a prompt that is off.</p>
	 *
	 * @param id is the prompt's id
	 * @param enabled is true to turn the prompt on, false to turn it off
	 * @param actingUser is the username of the staff member
	 * @param actingRole is the role of the acting user
	 *
	 * @return an empty string on success, else a helpful error message.
	 */
	public String setPromptEnabled(int id, boolean enabled, String actingUser, String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole)) return STAFF_ONLY;
		if (!promptExists(id)) return "No prompt exists with id " + id + ".";
		String update = "UPDATE coachingPromptsDB SET enabled = ?, updatedBy = ? WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(update)) {
			pstmt.setBoolean(1, enabled);
			pstmt.setString(2, actingUser);
			pstmt.setInt(3, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while changing the prompt: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: String deletePrompt(int id, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: Remove a prompt.  Lessons already saved are not affected, because
	 * 		prompts are advice and are never stored with a lesson.</p>
	 *
	 * @param id is the prompt's id
	 * @param actingUser is the username of the staff member
	 * @param actingRole is the role of the acting user
	 *
	 * @return an empty string on success, else a helpful error message.
	 */
	public String deletePrompt(int id, String actingUser, String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole)) return STAFF_ONLY;
		if (!promptExists(id)) return "No prompt exists with id " + id + ".";
		try (PreparedStatement pstmt = connection.prepareStatement(
				"DELETE FROM coachingPromptsDB WHERE id = ?")) {
			pstmt.setInt(1, id);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while deleting the prompt: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: CoachingPrompt getPrompt(int id) </p>
	 *
	 * <p> Description: Read one prompt.</p>
	 *
	 * @param id is the prompt's id
	 *
	 * @return the prompt, or null if there is no such prompt or its stored row is damaged.
	 */
	public CoachingPrompt getPrompt(int id) {
		try (PreparedStatement pstmt = connection.prepareStatement(
				"SELECT * FROM coachingPromptsDB WHERE id = ?")) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) return buildPrompt(rs);
		} catch (SQLException | RuntimeException e) {
			// A damaged row must not crash the caller (HW3 A08 finding D2 for lessons).
			System.err.println("Coaching prompt " + id + " could not be read: " + e.getMessage());
		}
		return null;
	}


	/*******
	 * <p> Method: CoachingPromptList getAllPrompts() </p>
	 *
	 * <p> Description: Read every stored prompt, for the staff review page.  A damaged row is
	 * 		skipped and counted (getSkippedCount) instead of stopping the whole list.</p>
	 *
	 * @return the readable prompts, possibly empty, never null.
	 */
	public CoachingPromptList getAllPrompts() {
		CoachingPromptList result = new CoachingPromptList();
		try (PreparedStatement pstmt = connection.prepareStatement(
				"SELECT * FROM coachingPromptsDB ORDER BY id")) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// The catch is inside the loop on purpose: in the lesson read path one bad row
				// threw out of the loop and hid every lesson (HW3 A08 finding D1).
				try {
					result.add(buildPrompt(rs));
				} catch (RuntimeException e) {
					result.addSkipped();
					System.err.println("Skipped damaged coaching prompt " + rs.getInt("id")
							+ ": " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return result;
	}


	/*******
	 * <p> Method: CoachingPromptList getPromptsForDraft(Map&lt;LessonField, String&gt; draft) </p>
	 *
	 * <p> Description: The prompts a student sees while writing a lesson, and what a staff
	 * 		preview shows for a sample draft.</p>
	 *
	 * @param draft maps each lesson field to the text currently in its box
	 *
	 * @return the enabled prompts whose trigger matches the draft, possibly empty, never null.
	 */
	public CoachingPromptList getPromptsForDraft(Map<CoachingPrompt.LessonField, String> draft) {
		return getAllPrompts().promptsFor(draft);
	}


	/** The message every prompt change returns to a user who is not staff. */
	private static final String STAFF_ONLY = "Only staff can change coaching prompts.";


	/*******
	 * <p> Method: String checkPromptChange(CoachingPrompt prompt, String actingRole) </p>
	 *
	 * <p> Description: The checks shared by create and update: the user is staff and the
	 * 		prompt is valid.</p>
	 */
	private String checkPromptChange(CoachingPrompt prompt, String actingRole) {
		// Check the role first, so a non-staff user learns nothing about what a valid prompt is.
		if (!CoachingPrompt.isStaff(actingRole)) return STAFF_ONLY;
		return CoachingPrompt.validatePrompt(prompt);
	}


	/*******
	 * <p> Method: boolean promptExists(int id) </p>
	 *
	 * <p> Description: Whether a row with this id is stored, whatever is in it.</p>
	 */
	private boolean promptExists(int id) {
		// Count the row instead of calling getPrompt: getPrompt returns null for a damaged row,
		// and staff must still be able to turn off or delete a damaged prompt to clean it up.
		try (PreparedStatement pstmt = connection.prepareStatement(
				"SELECT COUNT(*) FROM coachingPromptsDB WHERE id = ?")) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			return rs.next() && rs.getInt(1) > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}


	/*******
	 * <p> Method: boolean isDuplicatePrompt(CoachingPrompt prompt, int ignoreId) </p>
	 *
	 * <p> Description: Whether a stored prompt other than ignoreId duplicates this one.</p>
	 */
	private boolean isDuplicatePrompt(CoachingPrompt prompt, int ignoreId) {
		for (CoachingPrompt stored : getAllPrompts().getAll())
			if (stored.getId() != ignoreId && stored.isDuplicateOf(prompt)) return true;
		return false;
	}


	/*******
	 * <p> Method: CoachingPrompt buildPrompt(ResultSet rs) </p>
	 *
	 * <p> Description: Convert the current row into a prompt.  Every value goes back through
	 * 		the CoachingPrompt setters, so a row that was damaged outside the app is rejected
	 * 		here instead of reaching a student (OWASP A08 / CWE-502).</p>
	 *
	 * @throws IllegalArgumentException if a stored value breaks a prompt rule
	 * @throws SQLException if the row cannot be read
	 */
	private CoachingPrompt buildPrompt(ResultSet rs) throws SQLException {
		CoachingPrompt prompt = new CoachingPrompt();
		prompt.setId(rs.getInt("id"));
		prompt.setText(rs.getString("promptText"));
		prompt.setRule(parsePromptEnum(CoachingPrompt.LessonField.class, rs.getString("promptField")),
				parsePromptEnum(CoachingPrompt.Trigger.class, rs.getString("promptTrigger")),
				rs.getString("triggerValue"));
		prompt.setEnabled(rs.getBoolean("enabled"));
		prompt.setUpdatedBy(rs.getString("updatedBy"));
		return prompt;
	}


	/*******
	 * <p> Method: E parsePromptEnum(Class&lt;E&gt; type, String text) </p>
	 *
	 * <p> Description: Turn stored text into an enum value.</p>
	 */
	private static <E extends Enum<E>> E parsePromptEnum(Class<E> type, String text) {
		// Enum.valueOf throws NullPointerException for NULL; turn it into the same
		// IllegalArgumentException as any other bad value so callers handle one kind of error.
		if (text == null) throw new IllegalArgumentException("Missing " + type.getSimpleName() + ".");
		return Enum.valueOf(type, text);
	}


	/*-********************************************************************************************

	Participation and engagement (TP3 user stories S8 and S9)

	*/

	/*******
	 * <p> Method: List&lt;String&gt; getContributorUsernames() </p>
	 *
	 * <p> Description: Every user who has the Contributor role, in username order.</p>
	 *
	 * @return the usernames, possibly empty, never null
	 */
	public List<String> getContributorUsernames() {
		List<String> names = new ArrayList<>();
		try (PreparedStatement pstmt = connection.prepareStatement(
				"SELECT userName FROM userDB WHERE contributorRole = TRUE ORDER BY userName")) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) names.add(rs.getString("userName"));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return names;
	}


	/*******
	 * <p> Method: ParticipationReport getParticipationReport(String actingRole) </p>
	 *
	 * <p> Description: S8.  One row per contributor, for staff only.  Anyone else gets an empty
	 * 		report carrying ParticipationReport.STAFF_ONLY, and nothing is read.</p>
	 *
	 * @param actingRole is the role of the user asking
	 *
	 * @return the report, never null
	 */
	public ParticipationReport getParticipationReport(String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole))
			return ParticipationReport.refused(ParticipationReport.STAFF_ONLY);
		return ParticipationReport.build(getContributorUsernames(), getAllLessons());
	}


	/*******
	 * <p> Method: EngagementReport getEngagementReport(String actingRole, LocalDateTime now) </p>
	 *
	 * <p> Description: S9.  The modules and lessons with no activity in the last
	 * 		EngagementReport.WINDOW_DAYS days, for staff only.</p>
	 *
	 * @param actingRole is the role of the user asking
	 * @param now is the current time (a parameter so tests can fix it)
	 *
	 * @return the report, never null
	 */
	public EngagementReport getEngagementReport(String actingRole, LocalDateTime now) {
		if (!CoachingPrompt.isStaff(actingRole))
			return EngagementReport.refused(EngagementReport.STAFF_ONLY);
		return EngagementReport.build(getAllLessons(), getReviewedKeys(), now);
	}


	/*******
	 * <p> Method: String markReviewed(EngagementReport.Kind kind, int number, String actingUser, String actingRole) </p>
	 *
	 * <p> Description: S9.  Record that staff have looked at a flagged module or lesson.  The
	 * 		item stays on the list, marked Reviewed.  Marking it twice is not an error.</p>
	 *
	 * @param kind is MODULE or LESSON
	 * @param number is the module number or lesson id
	 * @param actingUser is the staff member's username
	 * @param actingRole is the role of the acting user
	 *
	 * @return an empty string on success, else a helpful error message.
	 */
	public String markReviewed(EngagementReport.Kind kind, int number, String actingUser,
			String actingRole) {
		if (!CoachingPrompt.isStaff(actingRole)) return EngagementReport.STAFF_ONLY;
		if (kind == null) return "Choose a module or a lesson to mark reviewed.";
		if (kind == EngagementReport.Kind.MODULE
				&& !LessonsLearned.validateModule(number).isEmpty())
			return LessonsLearned.validateModule(number);
		if (kind == EngagementReport.Kind.LESSON && !lessonRowExists(number))
			return "No lesson exists with id " + number + ".";
		String merge = "MERGE INTO engagementReviewsDB (itemKind, itemKey, reviewedBy, reviewedAt) "
				+ "KEY (itemKind, itemKey) VALUES (?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(merge)) {
			pstmt.setString(1, kind.name());
			pstmt.setString(2, String.valueOf(number));
			pstmt.setString(3, actingUser);
			pstmt.setString(4, java.time.LocalDateTime.now().withNano(0).toString());
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error while marking the item reviewed: " + e.getMessage();
		}
	}


	/*******
	 * <p> Method: LessonsLearnedList getLessonsInModule(int module, String actingRole) </p>
	 *
	 * <p> Description: S9 "Open" on a flagged module: the lessons in it, for staff only.</p>
	 *
	 * @param module is the module number
	 * @param actingRole is the role of the user asking
	 *
	 * @return the lessons, possibly empty, never null
	 */
	public LessonsLearnedList getLessonsInModule(int module, String actingRole) {
		LessonsLearnedList result = new LessonsLearnedList();
		if (!CoachingPrompt.isStaff(actingRole)) return result;
		for (LessonsLearned l : getAllLessons().getAll())
			if (l.getModule() == module) result.add(l);
		return result;
	}


	/** The keys (EngagementReport.keyOf) of every item staff have marked reviewed. */
	private Set<String> getReviewedKeys() {
		Set<String> keys = new HashSet<>();
		try (PreparedStatement pstmt = connection.prepareStatement(
				"SELECT itemKind, itemKey FROM engagementReviewsDB")) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) keys.add(rs.getString("itemKind") + ":" + rs.getString("itemKey"));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return keys;
	}

	/*******
	 * <p> Debugging method</p>
	 * 
	 * <p> Description: Debugging method that dumps the database of the console.</p>
	 * 
	 * @throws SQLException if there is an issues accessing the database.
	 * 
	 */
	// Dumps the database.
	public void dump() throws SQLException {
		String query = "SELECT * FROM userDB";
		ResultSet resultSet = statement.executeQuery(query);
		ResultSetMetaData meta = resultSet.getMetaData();
		while (resultSet.next()) {
		for (int i = 0; i < meta.getColumnCount(); i++) {
		System.out.println(
		meta.getColumnLabel(i + 1) + ": " +
				resultSet.getString(i + 1));
		}
		System.out.println();
		}
		resultSet.close();
	}


	/*******
	 * <p> Method: void closeConnection()</p>
	 * 
	 * <p> Description: Closes the database statement and connection.</p>
	 * 
	 */
	// Closes the database statement and connection.
	public void closeConnection() {
		try{ 
			if(statement!=null) statement.close(); 
		} catch(SQLException se2) { 
			se2.printStackTrace();
		} 
		try { 
			if(connection!=null) connection.close(); 
		} catch(SQLException se){ 
			se.printStackTrace(); 
		} 
	}
}
