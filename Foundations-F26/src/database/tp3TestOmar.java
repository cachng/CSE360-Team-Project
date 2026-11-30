package database;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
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

public class tp3TestOmar {

    private Database db;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "Password!1";

    private static final String TEST_USER = "user1";
    private static final String TEST_PASS = "Password!1";

    //AI assisted Code Portion 
    @BeforeEach
    public void setUp() throws SQLException {
        db = new Database();
        db.connectToDatabase();

        //clean database before each test
        db.deleteUser(ADMIN_USER);
        db.deleteUser(TEST_USER);
  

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

        db.closeConnection();
    }
    
   
    /**
     * helper method that checks if console output matches expected regex string
     */
    private boolean consoleContainsRegex(String regex) {
        String output = outContent.toString();
        return Pattern.compile(regex, Pattern.MULTILINE).matcher(output).find();
    }

    /**
     * helper method to create a User 
     **/
    private User createTestUser(String username, String password, String email, boolean isAdmin, boolean isContributor, boolean isRole2) {
        return new User(username, password, "First", "Middle", "Last", "PrefFirst", email, isAdmin, isContributor, isRole2);
    }

    /**
     * helper method to create a LessonsLearned object
     */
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

    // deleteUser(String username)
    // Inputs: user1 (role: Contributor)
    // Expected Result:
    //   Success: User is deleted and “User Deletion: [Username], [Role(s)]” is logged
    //   Failure: User is not deleted or an SQL exception is printed to console
    @Test
    public void deleteUserTest() {
        // make sure "user1" (Contributor) exists before deleting
        assertTrue(db.doesUserExist(TEST_USER), "Precondition failed: 'user1' should exist before deletion.");

        outContent.reset();

        // 1) run deleteUser and input username of desired user
        boolean isDeleted = db.deleteUser(TEST_USER);

        // 2) check if the user is deleted
        assertTrue(isDeleted, "deleteUser('user1') should return true.");
        assertFalse(db.doesUserExist(TEST_USER), "'user1' should no longer exist in userDB after deletion.");

        //Expected Result: Verify console log 
        String expectedRegex = "User Deletion: " + Pattern.quote(TEST_USER) + ", .*";
        assertTrue(consoleContainsRegex(expectedRegex),
                "Expected log matching: 'User Deletion: [Username], [Role(s)]', but got: " + outContent.toString());
    }


    // deleteLesson(int id, String actingUser, String actingRole)
    // Expected Result:
    //   - Success: Contributor deletes an unlocked lesson (no system prompt)
    //   - Success: Contributor cannot delete a lesson with locked fields
    //              ("This lesson has locked fields (lockedFields) and cannot be deleted.")
    //   - Success: Admin deletes a lesson (no system prompt)
    @Test
    public void deleteLessonTest() throws SQLException {
        // Condition 1: Contributor deletes an unlocked lesson (Success - no system prompt)
        
        LessonsLearned unlockedLesson = createTestLesson("Unlocked Contributor Lesson", TEST_USER);
        assertEquals("", db.createLesson(unlockedLesson), "Unlocked lesson should be created.");
        int unlockedId = unlockedLesson.getId();

        String contributorDeleteUnlocked = db.deleteLesson(unlockedId, TEST_USER, "Contributor");
        assertEquals("", contributorDeleteUnlocked,
                "Contributor should be able to delete an unlocked lesson with no system error prompt.");
        assertNull(db.getLesson(unlockedId),
                "Unlocked lesson should be removed from lessonsDB after Contributor deletion.");

        // Condition 2: Contributor attempts to delete a locked lesson (Blocked with prompt)
        LessonsLearned lockedLesson = createTestLesson("Locked Lesson", TEST_USER);
        assertEquals("", db.createLesson(lockedLesson), "Locked lesson should be created.");
        int lockedId = lockedLesson.getId();

        // admin will lock the "title" field and persist it via updateLesson
        lockedLesson.setLockedFields("title");
        assertEquals("", db.updateLesson(lockedLesson, ADMIN_USER, "Admin"),
                "Admin should be able to lock fields on the lesson.");

        String contributorDeleteLocked = db.deleteLesson(lockedId, TEST_USER, "Contributor");
        assertEquals("This lesson has locked fields (title) and cannot be deleted.", contributorDeleteLocked,
                "Contributor should receive the locked fields prompt when attempting to delete a locked lesson.");
        assertNotNull(db.getLesson(lockedId),
                "Failure: Contributor was able to delete a lesson with locked fields.");

        // Condition 3: deletes the locked lesson (Success - no system prompt)
        String adminDeleteLocked = db.deleteLesson(lockedId, ADMIN_USER, "Admin");
        assertEquals("", adminDeleteLocked,
                "Admin should be able to delete a lesson (even with locked fields) with no system error prompt.");
        assertNull(db.getLesson(lockedId),
                "Lesson should be removed from lessonsDB after Admin deletion.");
    }
}