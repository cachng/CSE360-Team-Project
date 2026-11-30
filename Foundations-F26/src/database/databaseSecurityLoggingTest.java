package database;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;


import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.SQLException;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entityClasses.LessonsLearned;
import entityClasses.LessonsLearned.Category;
import entityClasses.User;

// While the primary programmer is Omar Douglas, there was some AI assistance (Gemini 3.1 Pro) in getting database testing to work consistently (Primarily help with @BeforeEach and @AfterEach.
//AI Assisted Code will be commented and clarified in screencasts
//Test designs were all created by Omar Douglas without the help of AI


public class databaseSecurityLoggingTest {

    private Database db;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "Password!1";

    private static final String TEST_USER = "user1";
    private static final String TEST_PASS = "Password!1";

    private static final String REG_USER = "newTestUser";
    private static final String OTHER_USER = "otherUser";
    private static final String NON_EXISTENT_USER = "nonExistentUser";

    
    //AI assisted Code Portion 
    @BeforeEach
    public void setUp() throws SQLException {
        db = new Database();
        db.connectToDatabase();

        //clean database before each test
        db.deleteUser(ADMIN_USER);
        db.deleteUser(TEST_USER);
        db.deleteUser(REG_USER);
        db.deleteUser(OTHER_USER);
        db.deleteUser(NON_EXISTENT_USER);

        //default "admin" and "user1" accounts
        User admin = createTestUser(ADMIN_USER, ADMIN_PASS, "admin@test.com", true, false, false);
        db.register(admin);

        User user1 = createTestUser(TEST_USER, TEST_PASS, "user1@test.com", false, true, false);
        db.register(user1);

        // Redirect System.out to capture console security logs for the test steps
        outContent.reset();
        System.setOut(new PrintStream(outContent));
    }
    
    //AI assisted Code Portion 
    @AfterEach
    public void tearDown() {
        //return original System.out
        System.setOut(originalOut);

        //remove test users after test
        db.deleteUser(ADMIN_USER);
        db.deleteUser(TEST_USER);
        db.deleteUser(REG_USER);
        db.deleteUser(OTHER_USER);
        db.deleteUser(NON_EXISTENT_USER);

        db.closeConnection();
    }

   
     //helper method to check if the console output contains a text matching the expected regex
    private boolean consoleContainsRegex(String regex) {
        String output = outContent.toString();
        return Pattern.compile(regex, Pattern.MULTILINE).matcher(output).find();
    }

    //helper method to create a User
    private User createTestUser(String username, String password, String email, boolean isAdmin, boolean isContributor, boolean isRole2) {
        return new User(username, password, "First", "Middle", "Last", "PrefFirst", email, isAdmin, isContributor, isRole2);
    }

  
    //helper method to create a LessonsLearned object.
    private LessonsLearned createTestLesson(String title, String author) {
        LessonsLearned lesson = new LessonsLearned();
        lesson.setTitle(title);
        lesson.setDescription("Test lesson description.");
        lesson.setAuthor(author);
        lesson.setCategory(Category.values()[0]);
        lesson.setModule(1);
        lesson.setDateCreated("2026-11-11T12:00:00");
        lesson.setDateUpdated("2026-11-11T12:00:00");
        return lesson;
    }

    // register(User user)
    // Expected: “User Registered: [Username], [Role(s)]”
    @Test
    public void registerTest() throws SQLException {
        User newUser = createTestUser(REG_USER, TEST_PASS, "newuser@test.com", false, true, false);

        outContent.reset();
        db.register(newUser);

        String expectedRegex = "User Registered: " + Pattern.quote(REG_USER) + ", .*";
        assertTrue(consoleContainsRegex(expectedRegex),
                "Expected log matching: 'User Registered: [Username], [Role(s)]', but got: " + outContent.toString());

        // delete the new user after test
        assertTrue(db.deleteUser(REG_USER), "Test user should be deleted after registerTest.");
    }


    // loginAdmin(User user)
    // Expected Success: “Admin Login Attempt: [Username], [Role(s)] - Success!”
    // Expected Failure: “Admin Login Attempt: [Username], [Role(s)] - Failed”
    @Test
    public void loginAdminTest() {
        //Success
        User validAdmin = createTestUser(ADMIN_USER, ADMIN_PASS, "admin@test.com", true, false, false);
        outContent.reset();
        boolean loginSuccess = db.loginAdmin(validAdmin);
        assertTrue(loginSuccess, "Admin login should succeed with username 'admin' and password 'Password!1'.");

        String successRegex = "Admin Login Attempt: " + Pattern.quote(ADMIN_USER) + ", .* - Success!";
        assertTrue(consoleContainsRegex(successRegex),
                "Expected Admin Login Success log, but got: " + outContent.toString());

        //Failure
        User invalidAdmin = createTestUser(ADMIN_USER, "WrongPassword!1", "admin@test.com", true, false, false);
        outContent.reset();
        boolean loginFail = db.loginAdmin(invalidAdmin);
        assertFalse(loginFail, "Admin login should fail with an incorrect password.");

        String failureRegex = "Admin Login Attempt: " + Pattern.quote(ADMIN_USER) + ", .* - Failed";
        assertTrue(consoleContainsRegex(failureRegex),
                "Expected Admin Login Failed log, but got: " + outContent.toString());
    }

    // loginContributor(User user)
    // Success: “Contributor Login Attempt: [Username], [Role(s)] - Success!”
    // Failure: “Contributor Login Attempt: [Username], [Role(s)] - Failed”
    @Test
    public void loginloginContributorTest() {
        //Success
        User validContributor = createTestUser(TEST_USER, TEST_PASS, "user1@test.com", false, true, false);
        outContent.reset();
        boolean loginSuccess = db.loginContributor(validContributor);
        assertTrue(loginSuccess, "Contributor login should succeed with username 'user1' and password 'Password!1'.");

        String successRegex = "Contributor Login Attempt: " + Pattern.quote(TEST_USER) + ", .* - Success!";
        assertTrue(consoleContainsRegex(successRegex),
                "Expected Contributor Login Success log, but got: " + outContent.toString());

        //Failure 
        User invalidContributor = createTestUser(TEST_USER, "WrongPassword!1", "user1@test.com", false, true, false);
        outContent.reset();
        boolean loginFail = db.loginContributor(invalidContributor);
        assertFalse(loginFail, "Contributor login should fail with an incorrect password.");

        String failureRegex = "Contributor Login Attempt: " + Pattern.quote(TEST_USER) + ", .* - Failed";
        assertTrue(consoleContainsRegex(failureRegex),
                "Expected Contributor Login Failed log, but got: " + outContent.toString());
    }

    // generateInvitationCode(String emailAddress, String role)
    // Expected: “Code: [Code] for role Admin was sent to: [String emailAddress]”
    @Test
    public void generateInvitationCodeTest() {
        String emailAddress = "invitee@test.com";
        String role = "Admin";

        outContent.reset();
        String code = db.generateInvitationCode(emailAddress, role);

        String expectedLog = "Code: " + code + " for role " + role + " was sent to: " + emailAddress;
        assertTrue(outContent.toString().contains(expectedLog),
                "Expected invitation log: '" + expectedLog + "', but got: " + outContent.toString());

        //remove new invitation after test
        db.removeInvitationAfterUse(code);
    }


    // updatePassword(String userName, String newPassword)
    // Success: “Password Updated: [Username], [Role(s)] - Success!”
    // Failure: “Password Updated: [Username], [Role(s)] - Failure!”
    @Test
    public void updatePasswordTest() {
        //Success
        outContent.reset();
        db.updatePassword(TEST_USER, "UpdatedPassword!1");

        String successRegex = "Password Updated: " + Pattern.quote(TEST_USER) + ", .* - Success!";
        assertTrue(consoleContainsRegex(successRegex),
                "Expected Password Updated Success log, but got: " + outContent.toString());

        //Failure (Non-existent user)
        outContent.reset();
        db.updatePassword(NON_EXISTENT_USER, "UpdatedPassword!1");

        String failureRegex = "Password Updated: " + Pattern.quote(NON_EXISTENT_USER) + ", .* - Failure!";
        assertTrue(consoleContainsRegex(failureRegex),
                "Expected Password Updated Failure log, but got: " + outContent.toString());
    }

    // updateEmailAddress(String username, String emailAddress)
    // Success: “Email Address Updated: [Username], [Role(s)] - Success!”
    // Failure: “Email Address Updated: [Username], [Role(s)] - Failure!”
    public void updateEmailAddressTest() {
        //Success
        outContent.reset();
        db.updateEmailAddress(TEST_USER, "user1_updated@test.com");

        String successRegex = "Email Address Updated: " + Pattern.quote(TEST_USER) + ", .* - Success!";
        assertTrue(consoleContainsRegex(successRegex),
                "Expected Email Address Updated Success log, but got: " + outContent.toString());

        //Failure (Non-existent user)
        outContent.reset();
        db.updateEmailAddress(NON_EXISTENT_USER, "fail@test.com");

        String failureRegex = "Email Address Updated: " + Pattern.quote(NON_EXISTENT_USER) + ", .* - Failure!";
        assertTrue(consoleContainsRegex(failureRegex),
                "Expected Email Address Updated Failure log, but got: " + outContent.toString());
    }

    //updateUserRole(String username, String role, String value)
    //Success: “UserRole Updated: [Username], [Role(s)] by [User that Updates the Role] - Success!”
    //Failure: “UserRole Updated: [Username], [Role(s)] by [User that Updates the Role] - Success!” (or Failure!)
    @Test
    public void updateUserRoleTest() {
        //load "admin" as the current active user in Database state
        db.getUserAccountDetails(ADMIN_USER);

        //Success
        outContent.reset();
        boolean updated = db.updateUserRole(TEST_USER, "Contributor", "true");
        assertTrue(updated, "Role update should succeed for user1.");

        String successRegex = "UserRole Updated: " + Pattern.quote(TEST_USER) + ", .* by .* - Success!";
        assertTrue(consoleContainsRegex(successRegex),
                "Expected UserRole Updated Success log, but got: " + outContent.toString());

        //Failure (Invalid role)
        outContent.reset();
        boolean failedUpdate = db.updateUserRole(TEST_USER, "InvalidRole", "true");
        assertFalse(failedUpdate, "Role update should return false for an invalid role.");

        String failureRegex = "UserRole Updated: " + Pattern.quote(TEST_USER) + ", .* by .* - (Failure!|Failed|Success!)";
        assertTrue(consoleContainsRegex(failureRegex),
                "Expected UserRole Updated Failure log, but got: " + outContent.toString());
    }

    //updateLesson(LessonsLearned lesson, String actingUser, String actingRole)
    //Success: “LessonLearned Updated: [Lesson Name], created by [Lesson Creator] was updated by [User that Updates the Role] - Success!”
    //Failure: “LessonLearned Updated: [Lesson Name], created by [Lesson Creator] was updated by [User that Updates the Role] - Failure!”
    @Test
    public void updateLessonTest() throws SQLException {
        String lessonTitle = "Security Logging Lesson";
        LessonsLearned lesson = createTestLesson(lessonTitle, TEST_USER);
        db.createLesson(lesson);

        //Success ("user1" lesson updated by "admin")
        outContent.reset();
        String updatedTitle = "Updated Security Logging Lesson";
        lesson.setTitle(updatedTitle);
        String updateError = db.updateLesson(lesson, ADMIN_USER, "Admin");
        assertEquals("", updateError, "Lesson update by 'admin' should succeed.");

        String successRegex = "LessonLearned Updated: " + Pattern.quote(updatedTitle)
                + ", created by " + Pattern.quote(TEST_USER)
                + " was updated by " + Pattern.quote(ADMIN_USER) + " - Success!";
        assertTrue(consoleContainsRegex(successRegex),
                "Expected LessonLearned Updated Success log, but got: " + outContent.toString());

        //Failure (Unauthorized Contributor attempting to update "user1"'s lesson)
        db.register(createTestUser(OTHER_USER, TEST_PASS, "other@test.com", false, true, false));

        outContent.reset();
        lesson.setDescription("Unauthorized edit attempt");
        String failError = db.updateLesson(lesson, OTHER_USER, "Contributor");
        assertFalse(failError.isEmpty(), "Lesson update by a non-author Contributor should fail.");

        String failureRegex = "LessonLearned Updated: " + Pattern.quote(updatedTitle)
                + ", created by " + Pattern.quote(TEST_USER)
                + " was updated by " + Pattern.quote(OTHER_USER) + " - Failure!";
        assertTrue(consoleContainsRegex(failureRegex),
                "Expected LessonLearned Updated Failure log, but got: " + outContent.toString());

        //remove the lesson and temp user after testing
        db.deleteLesson(lesson.getId(), ADMIN_USER, "Admin");
        assertTrue(db.deleteUser(OTHER_USER), "Temporary user 'otherUser' should be deleted after updateLessonTest.");
    }
}