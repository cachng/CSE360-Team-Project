package guiManageInvitations;

import database.Database;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;

/*******
 * <p> Title: ControllerManageInvitations Class. </p>
 *
 * <p> Description: The Java/FX-based Add Remove Roles Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 *
 * This page has one of the more complex Controller Classes due to the fact that the changing the
 * values of widgets changes the layout of the page.  It is up to the Controller to determine what
 * to do and it involves the proper elements from View Class for this GUI page.
 *
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 * @version 1.00		2025-08-17 Initial version
 * @version 1.01		2025-09-16 Update Javadoc documentation *
 */

public class ControllerManageInvitations {

	/*-************************z********************************************************************

	User Interface Actions for this page

	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and
	the Model is often just a stub, or will be a singleton instantiated object.

	 */

	/**
	 * Default constructor is not used.
	 */
	public ControllerManageInvitations() {
	}

	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/**********
	 * <p> Method: doSelectUser() </p>
	 *
	 * <p> Description: This method uses the ComboBox widget, fetches which item in the ComboBox
	 * was selected (a user in this case), and establishes that user and the current user, setting
	 * easily accessible values without needing to do a query. </p>
	 *
	 */

	protected static void doSelectUser() {
	    String username = ViewManageInvitations.combobox_SelectUser.getValue();
	    ViewManageInvitations.theSelectedUser = username;
	    
	    ViewManageInvitations.button_DeleteUser.setDisable(
	            noUserSelected(username) || isCurrentUser(username));

	    if (!noUserSelected(username)) {
	        theDatabase.getUserAccountDetails(username);
	        setupSelectedUser();
	    }

	    repaintTheWindow();
	}

	private static boolean isCurrentUser(String username) {
	    return username != null
	            && username.equals(ViewManageInvitations.theUser.getUserName());
	}
	
	/**********
	 * <p> Method: repaintTheWindow() </p>
	 *
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 *
	 */
	protected static void repaintTheWindow() {
		// Clear what had been displayed
		ViewManageInvitations .theRootPane.getChildren().clear();

		// Determine which of the two views to show to the user
		if (noUserSelected(ViewManageInvitations.theSelectedUser)) {
			// Only show the request to select a user to be updated and the ComboBox
			ViewManageInvitations.theRootPane.getChildren().addAll(
					ViewManageInvitations.label_PageTitle, ViewManageInvitations.label_UserDetails,
					ViewManageInvitations.button_UpdateThisUser, ViewManageInvitations.line_Separator1,
					ViewManageInvitations.label_SelectUser, ViewManageInvitations.combobox_SelectUser,
					ViewManageInvitations.line_Separator4, ViewManageInvitations.button_Return,
					ViewManageInvitations.button_Logout, ViewManageInvitations.button_Quit);
		}
		else {
			// Show all the fields as there is a selected user (as opposed to the prompt)
			ViewManageInvitations.theRootPane.getChildren().addAll(
					ViewManageInvitations.label_PageTitle, ViewManageInvitations.label_UserDetails,
					ViewManageInvitations.button_UpdateThisUser, ViewManageInvitations.line_Separator1,
					ViewManageInvitations.label_SelectUser,
					ViewManageInvitations.combobox_SelectUser,
					ViewManageInvitations.label_CurrentRoles,
					ViewManageInvitations.button_DeleteUser,
	

					ViewManageInvitations.line_Separator4,
					ViewManageInvitations.button_Return,
					ViewManageInvitations.button_Logout,
					ViewManageInvitations.button_Quit);
		}

		// Add the list of widgets to the stage and show it

		// Set the title for the window
		ViewManageInvitations.theStage.setTitle("CSE 360 Foundation Code: Admin Opertaions Page");
		ViewManageInvitations.theStage.setScene(ViewManageInvitations.theRemoveUserScene);
		ViewManageInvitations.theStage.show();
	}


	/**********
	 * <p> Method: setupSelectedUser() </p>
	 *
	 * <p> Description: This method fetches the current values for the widgets whose values change
	 * based on which user has been selected and any actions that the admin takes. </p>
	 *
	 */
	private static void setupSelectedUser() {
	    java.util.StringJoiner roles = new java.util.StringJoiner(", ");
	    roles.setEmptyValue("None");

	    if (theDatabase.getCurrentAdminRole()) {
	        roles.add("Admin");
	    }
	    if (theDatabase.getCurrentNewContributor()) {
	        roles.add("Contributor");
	    }
	    if (theDatabase.getCurrentNewRole2()) {
	        roles.add("Role2");
	    }
	    if (theDatabase.getCurrentCuratorRole()) {
	        roles.add("Curator");
	    }

	    ViewManageInvitations.label_CurrentRoles.setText(
	            "This user's current roles: " + roles);
	}


	/**********
	 * <p> Method: performDeleteUser() </p>
	 *
	 * <p> Description: This method deletes a User
	 *
	 */
	protected static void performDeleteUser() {
	    String username = ViewManageInvitations.combobox_SelectUser.getValue();
	    if (noUserSelected(username)) {
	    	if (isCurrentUser(username)) {
	    	    return;
	    	}
	    	return;
	    }

	    if (!theDatabase.deleteUser(username)) {
	        new javafx.scene.control.Alert(
	                javafx.scene.control.Alert.AlertType.ERROR,
	                "Could not delete user: " + username
	        ).showAndWait();
	        return;
	    }

	    ViewManageInvitations.combobox_SelectUser.getSelectionModel().clearSelection();
	    ViewManageInvitations.combobox_SelectUser.setValue(null);
	    ViewManageInvitations.combobox_SelectUser.getItems().setAll(theDatabase.getUserList());
	    doSelectUser();

	    int remainingUsers = theDatabase.getNumberOfUsers();
	    System.out.println("\nUsers remaining: " + remainingUsers);
	    
	    System.out.print("\n" + username + "'s account has been deleted");
	    
	}

	private static boolean noUserSelected(String username) {
	    return username == null || username.isBlank()
	            || "<Select a User>".equals(username);
	}




	/**********
	 * <p> Method: performReturn() </p>
	 *
	 * <p> Description: This method returns the user (who must be an Admin as only admins are the
	 * only users who have access to this page) to the Admin Home page. </p>
	 *
	 */
	protected static void performReturn() {
		guiAdminHome.ViewAdminHome.displayAdminHome(ViewManageInvitations.theStage,
				ViewManageInvitations.theUser);
	}


	/**********
	 * <p> Method: performLogout() </p>
	 *
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 *
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewManageInvitations.theStage);
	}


	/**********
	 * <p> Method: performQuit() </p>
	 *
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 *
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}