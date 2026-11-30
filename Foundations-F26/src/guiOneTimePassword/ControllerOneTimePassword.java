package guiOneTimePassword;

<<<<<<< Updated upstream
import database.Database;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
=======
import java.util.UUID;
import database.Database;
>>>>>>> Stashed changes

/*******
 * <p> Title: ControllerOneTimePassword Class. </p>
 * 
<<<<<<< Updated upstream
 * <p> Description: The Java/FX-based Create One Time Password Page. This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * This page has one of the more complex Controller Classes due to the fact that the changing the
 * values of widgets changes the layout of the page.  It is up to the Controller to determine what
 * to do and it involves the proper elements from View Class for this GUI page.
 * 
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
=======
 * <p> Description: The Java/FX-based Set One-Time Password Page controller. Allows an Admin
 * to select a user and assign (or auto-generate) a temporary one-time password for them.</p>
>>>>>>> Stashed changes
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * @author Team 37
 * 
<<<<<<< Updated upstream
 * @version 1.00		2026-11-24 Initial version, created using code reuse from AddRemoveRole as a base
=======
 * @version 1.01		2026-11-29 Implemented One-Time Password controller logic
>>>>>>> Stashed changes
 * 
 */

public class ControllerOneTimePassword {
	
<<<<<<< Updated upstream
	/*-********************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	 */

=======
>>>>>>> Stashed changes
	/**
	 * Default constructor is not used.
	 */
	public ControllerOneTimePassword() {
	}
	
	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;		

	/**********
	 * <p> Method: doSelectUser() </p>
	 * 
<<<<<<< Updated upstream
	 * <p> Description: This method uses the ComboBox widget, fetches which item in the ComboBox
	 * was selected (a user in this case), and establishes that user and the current user, setting
	 * easily accessible values without needing to do a query. </p>
	 * 
	 */
	protected static void doSelectUser() {
		ViewOneTimePassword.theSelectedUser = 
				(String) ViewOneTimePassword.combobox_SelectUser.getValue();
		theDatabase.getUserAccountDetails(ViewOneTimePassword.theSelectedUser);
=======
	 * <p> Description: Fetches the selected user from the ComboBox and loads their account details
	 * so the Admin can view or assign a one-time password. </p>
	 */
	protected static void doSelectUser() {
		String selected = (String) ViewOneTimePassword.combobox_SelectUser.getValue();
		if (selected == null) {
			selected = "<Select a User>";
		}
		ViewOneTimePassword.theSelectedUser = selected;
		if (selected.compareTo("<Select a User>") != 0) {
			theDatabase.getUserAccountDetails(ViewOneTimePassword.theSelectedUser);
		}
>>>>>>> Stashed changes
		setupSelectedUser();
	}
	
	
	/**********
	 * <p> Method: repaintTheWindow() </p>
	 * 
<<<<<<< Updated upstream
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 * 
	 */
	protected static void repaintTheWindow() {
		// Clear what had been displayed
		ViewOneTimePassword.theRootPane.getChildren().clear();
		
		// Determine which of the two views to show to the user
		if (ViewOneTimePassword.theSelectedUser.compareTo("<Select a User>") == 0) {
			// Only show the request to select a user to be updated and the ComboBox
=======
	 * <p> Description: Determines the current state of the window and populates the appropriate
	 * widgets in the Pane. </p>
	 */
	protected static void repaintTheWindow() {
		ViewOneTimePassword.theRootPane.getChildren().clear();
		
		if (ViewOneTimePassword.theSelectedUser == null ||
				ViewOneTimePassword.theSelectedUser.compareTo("<Select a User>") == 0) {
>>>>>>> Stashed changes
			ViewOneTimePassword.theRootPane.getChildren().addAll(
					ViewOneTimePassword.label_PageTitle, ViewOneTimePassword.label_UserDetails, 
					ViewOneTimePassword.button_UpdateThisUser, ViewOneTimePassword.line_Separator1,
					ViewOneTimePassword.label_SelectUser, ViewOneTimePassword.combobox_SelectUser, 
					ViewOneTimePassword.line_Separator4, ViewOneTimePassword.button_Return,
					ViewOneTimePassword.button_Logout, ViewOneTimePassword.button_Quit);
		}
		else {
<<<<<<< Updated upstream
			// Show all the fields as there is a selected user (as opposed to the prompt)
=======
>>>>>>> Stashed changes
			ViewOneTimePassword.theRootPane.getChildren().addAll(
					ViewOneTimePassword.label_PageTitle, ViewOneTimePassword.label_UserDetails,
					ViewOneTimePassword.button_UpdateThisUser, ViewOneTimePassword.line_Separator1,
					ViewOneTimePassword.label_SelectUser,
					ViewOneTimePassword.combobox_SelectUser, 
<<<<<<< Updated upstream
					ViewOneTimePassword.label_CurrentRoles,
					ViewOneTimePassword.label_SelectRoleToBeAdded,
					ViewOneTimePassword.combobox_SelectRoleToAdd,
					ViewOneTimePassword.button_AddRole,
					ViewOneTimePassword.label_SelectRoleToBeRemoved,
					ViewOneTimePassword.combobox_SelectRoleToRemove,
					ViewOneTimePassword.button_RemoveRole,
=======
					ViewOneTimePassword.label_CurrentTempStatus,
					ViewOneTimePassword.label_EnterTempPassword,
					ViewOneTimePassword.text_TempPassword,
					ViewOneTimePassword.button_SetTempPassword,
>>>>>>> Stashed changes
					ViewOneTimePassword.line_Separator4, 
					ViewOneTimePassword.button_Return,
					ViewOneTimePassword.button_Logout,
					ViewOneTimePassword.button_Quit);
		}
		
<<<<<<< Updated upstream
		// Add the list of widgets to the stage and show it
		
		// Set the title for the window
		ViewOneTimePassword.theStage.setTitle("CSE 360 Foundation Code: Admin Opertaions Page");
		ViewOneTimePassword.theStage.setScene(ViewOneTimePassword.theAddRemoveRolesScene);
=======
		ViewOneTimePassword.theStage.setTitle("CSE 360 Foundation Code: Set One-Time Password Page");
		ViewOneTimePassword.theStage.setScene(ViewOneTimePassword.theOneTimePasswordScene);
>>>>>>> Stashed changes
		ViewOneTimePassword.theStage.show();
	}
	
	
	/**********
	 * <p> Method: setupSelectedUser() </p>
	 * 
<<<<<<< Updated upstream
	 * <p> Description: This method fetches the current values for the widgets whose values change
	 * based on which user has been selected and any actions that the admin takes. </p>
	 * 
	 */
	private static void setupSelectedUser() {
		System.out.println("*** Entering setupSelectedUser");
		
		// Create the list of roles that could be added for the currently selected user (e.g., Do
		// not show a role to add that the user already has!)
		ViewOneTimePassword.addList.clear();
		ViewOneTimePassword.addList.add("<Select a role>");
		if (!theDatabase.getCurrentAdminRole())
			ViewOneTimePassword.addList.add("Admin");
		if (!theDatabase.getCurrentNewContributor())
			ViewOneTimePassword.addList.add("Contributor");
		if (!theDatabase.getCurrentNewRole2())
			ViewOneTimePassword.addList.add("Role2");
		if (!theDatabase.getCurrentCuratorRole())
			ViewOneTimePassword.addList.add("Curator");

		// Create the list of roles that could be removed for the currently selected user (e.g., Do
		// not show a role to remove that the user does not have!)
		ViewOneTimePassword.removeList.clear();
		ViewOneTimePassword.removeList.add("<Select a role>");
		if (theDatabase.getCurrentAdminRole())
			ViewOneTimePassword.removeList.add("Admin");
		if (theDatabase.getCurrentNewContributor())
			ViewOneTimePassword.removeList.add("Contributor");
		if (theDatabase.getCurrentNewRole2())
			ViewOneTimePassword.removeList.add("Role2");
		if (theDatabase.getCurrentCuratorRole())
			ViewOneTimePassword.removeList.add("Curator");
		
		// Create the list or roles that the user currently has with proper use of a comma between
		// items
		boolean notTheFirst = false;
		String theCurrentRoles = "";
		
		// Admin role - It can only be at the head of a list
		if (theDatabase.getCurrentAdminRole()) {
			theCurrentRoles += "Admin";
			notTheFirst = true;
		}
		
		// Contributor role - It could be at the head of the list or later in the list
		if (theDatabase.getCurrentNewContributor()) {
			if (notTheFirst)
				theCurrentRoles += ", Contributor"; 
			else {
				theCurrentRoles += "Contributor";
				notTheFirst = true;
			}
		}

		// Roles 2 - It could be at the head of the list or later in the list
		if (theDatabase.getCurrentNewRole2()) {
			if (notTheFirst)
				theCurrentRoles += ", Role2"; 
			else {
				theCurrentRoles += "Role2";
				notTheFirst = true;
			}
		}

		// Curator (TP3) - It could be at the head of the list or later in the list
		if (theDatabase.getCurrentCuratorRole()) {
			if (notTheFirst)
				theCurrentRoles += ", Curator";
			else {
				theCurrentRoles += "Curator";
				notTheFirst = true;
			}
		}

		// Given the above actions, populate the related widgets with the new values
		ViewOneTimePassword.label_CurrentRoles.setText("This user's current roles: " + 
				theCurrentRoles);		
		ViewOneTimePassword.setupComboBoxUI(ViewOneTimePassword.combobox_SelectRoleToAdd, "Dialog",
				16, 150, 280, 205);
		ViewOneTimePassword.combobox_SelectRoleToAdd.setItems(FXCollections.
				observableArrayList(ViewOneTimePassword.addList));
		ViewOneTimePassword.combobox_SelectRoleToAdd.getSelectionModel().clearAndSelect(0);		
		ViewOneTimePassword.setupButtonUI(ViewOneTimePassword.button_AddRole, "Dialog", 16, 150, 
				Pos.CENTER, 460, 205);
		ViewOneTimePassword.setupComboBoxUI(ViewOneTimePassword.combobox_SelectRoleToRemove, "Dialog",
				16, 150, 280, 275);
		ViewOneTimePassword.combobox_SelectRoleToRemove.setItems(FXCollections.
				observableArrayList(ViewOneTimePassword.removeList));
		ViewOneTimePassword.combobox_SelectRoleToRemove.getSelectionModel().select(0);

		// Repaint the window showing this new values
		repaintTheWindow();

=======
	 * <p> Description: Updates the status label for the currently selected user and repaints
	 * the window. </p>
	 */
	private static void setupSelectedUser() {
		if (ViewOneTimePassword.theSelectedUser != null &&
				ViewOneTimePassword.theSelectedUser.compareTo("<Select a User>") != 0) {
			if (theDatabase.hasTempPassword() && theDatabase.getTempPassword() != null) {
				ViewOneTimePassword.label_CurrentTempStatus.setText(
						"One-Time Password status for " + ViewOneTimePassword.theSelectedUser
						+ ": Active (Code: " + theDatabase.getTempPassword() + ")");
			} else {
				ViewOneTimePassword.label_CurrentTempStatus.setText(
						"One-Time Password status for " + ViewOneTimePassword.theSelectedUser
						+ ": None assigned");
			}
		}
		repaintTheWindow();
>>>>>>> Stashed changes
	}
	
	
	/**********
<<<<<<< Updated upstream
	 * <p> Method: performAddRole() </p>
	 * 
	 * <p> Description: This method adds a new role to the list of role in the ComboBox select
	 * list. </p>
	 * 
	 */
	protected static void performAddRole() {
		
		// Determine which item in the ComboBox list was selected
		ViewOneTimePassword.theAddRole =
				(String) ViewOneTimePassword.combobox_SelectRoleToAdd.getValue();
		
		// If the selection is the list header (e.g., "<Select a role>") don't do anything
		if (ViewOneTimePassword.theAddRole.compareTo("<Select a role>") != 0) {
			
			// If an actual role was selected, update the database entry for that user for the role
			if (theDatabase.updateUserRole(ViewOneTimePassword.theSelectedUser,
					ViewOneTimePassword.theAddRole, "true") ) {
				ViewOneTimePassword.combobox_SelectRoleToAdd = new ComboBox <String>();
				ViewOneTimePassword.combobox_SelectRoleToAdd.setItems(FXCollections.
					observableArrayList(ViewOneTimePassword.addList));
				ViewOneTimePassword.combobox_SelectRoleToAdd.getSelectionModel().clearAndSelect(0);		
				setupSelectedUser();
			}
		}
	}
	
	
	/**********
	 * <p> Method: performRemoveRole() </p>
	 * 
	 * <p> Description: This method removes an existing role to the list of role in the ComboBox
	 * select list. </p>
	 * 
	 */
	protected static void performRemoveRole() {
		
		// Determine which item in the ComboBox list was selected
		ViewOneTimePassword.theRemoveRole = (String) ViewOneTimePassword.
				combobox_SelectRoleToRemove.getValue();
		
		// If the selection is the list header (e.g., "<Select a role>") don't do anything
		if (ViewOneTimePassword.theRemoveRole.compareTo("<Select a role>") != 0) {
			
			// If an actual role was selected, update the database entry for that user for the role
			if (theDatabase.updateUserRole(ViewOneTimePassword.theSelectedUser, 
					ViewOneTimePassword.theRemoveRole, "false") ) {
				ViewOneTimePassword.combobox_SelectRoleToRemove = new ComboBox <String>();
				ViewOneTimePassword.combobox_SelectRoleToRemove.setItems(FXCollections.
					observableArrayList(ViewOneTimePassword.addList));
				ViewOneTimePassword.combobox_SelectRoleToRemove.getSelectionModel().
					clearAndSelect(0);		
				setupSelectedUser();
			}				
=======
	 * <p> Method: performSetOneTimePassword() </p>
	 * 
	 * <p> Description: Assigns the entered (or auto-generated) one-time password to the selected
	 * user in the database and displays a confirmation dialog with the code. </p>
	 */
	protected static void performSetOneTimePassword() {
		if (ViewOneTimePassword.theSelectedUser == null ||
				ViewOneTimePassword.theSelectedUser.compareTo("<Select a User>") == 0) {
			return;
		}
		
		String otp = ViewOneTimePassword.text_TempPassword.getText().trim();
		if (otp.isEmpty()) {
			otp = UUID.randomUUID().toString().substring(0, 6);
		}
		
		if (theDatabase.setTempPassword(ViewOneTimePassword.theSelectedUser, otp)) {
			theDatabase.getUserAccountDetails(ViewOneTimePassword.theSelectedUser);
			ViewOneTimePassword.text_TempPassword.setText("");
			setupSelectedUser();
			
			System.out.print(otp);
			ViewOneTimePassword.alertTempPasswordSet.setTitle("One-Time Password Assigned");
			ViewOneTimePassword.alertTempPasswordSet.setHeaderText("One-Time Password Set for "
					+ ViewOneTimePassword.theSelectedUser);
			ViewOneTimePassword.alertTempPasswordSet.setContentText(
					"Temporary one-time password: " + otp
					+ "\nThe user must log in with this code to set a new password.");
			ViewOneTimePassword.alertTempPasswordSet.showAndWait();
>>>>>>> Stashed changes
		}
	}
	
	
	/**********
	 * <p> Method: performReturn() </p>
<<<<<<< Updated upstream
	 * 
	 * <p> Description: This method returns the user (who must be an Admin as only admins are the
	 * only users who have access to this page) to the Admin Home page. </p>
	 * 
=======
>>>>>>> Stashed changes
	 */
	protected static void performReturn() {
		guiAdminHome.ViewAdminHome.displayAdminHome(ViewOneTimePassword.theStage,
				ViewOneTimePassword.theUser);
	}
	
	
	/**********
	 * <p> Method: performLogout() </p>
<<<<<<< Updated upstream
	 * 
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 * 
=======
>>>>>>> Stashed changes
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewOneTimePassword.theStage);
	}
	
	
	/**********
	 * <p> Method: performQuit() </p>
<<<<<<< Updated upstream
	 * 
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 * 
=======
>>>>>>> Stashed changes
	 */
	protected static void performQuit() {
		System.exit(0);
	}
<<<<<<< Updated upstream
}
=======
}
>>>>>>> Stashed changes
