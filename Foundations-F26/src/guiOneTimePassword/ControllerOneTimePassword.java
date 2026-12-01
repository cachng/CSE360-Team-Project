package guiOneTimePassword;

import java.util.UUID;
import database.Database;

/*******
 * <p> Title: ControllerOneTimePassword Class. </p>
 * 
 * <p> Description: The Java/FX-based Set One-Time Password Page controller. Allows an Admin
 * to select a user and assign (or auto-generate) a temporary one-time password for them.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * @author Team 37
 * 
 * @version 1.01		2026-11-29 Implemented One-Time Password controller logic
 * 
 */

public class ControllerOneTimePassword {
	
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
		setupSelectedUser();
	}
	
	
	/**********
	 * <p> Method: repaintTheWindow() </p>
	 * 
	 * <p> Description: Determines the current state of the window and populates the appropriate
	 * widgets in the Pane. </p>
	 */
	protected static void repaintTheWindow() {
		ViewOneTimePassword.theRootPane.getChildren().clear();
		
		if (ViewOneTimePassword.theSelectedUser == null ||
				ViewOneTimePassword.theSelectedUser.compareTo("<Select a User>") == 0) {
			ViewOneTimePassword.theRootPane.getChildren().addAll(
					ViewOneTimePassword.label_PageTitle, ViewOneTimePassword.label_UserDetails, 
					ViewOneTimePassword.button_UpdateThisUser, ViewOneTimePassword.line_Separator1,
					ViewOneTimePassword.label_SelectUser, ViewOneTimePassword.combobox_SelectUser, 
					ViewOneTimePassword.line_Separator4, ViewOneTimePassword.button_Return,
					ViewOneTimePassword.button_Logout, ViewOneTimePassword.button_Quit);
		}
		else {
			ViewOneTimePassword.theRootPane.getChildren().addAll(
					ViewOneTimePassword.label_PageTitle, ViewOneTimePassword.label_UserDetails,
					ViewOneTimePassword.button_UpdateThisUser, ViewOneTimePassword.line_Separator1,
					ViewOneTimePassword.label_SelectUser,
					ViewOneTimePassword.combobox_SelectUser, 
					ViewOneTimePassword.label_CurrentTempStatus,
					ViewOneTimePassword.label_EnterTempPassword,
					ViewOneTimePassword.text_TempPassword,
					ViewOneTimePassword.button_SetTempPassword,
					ViewOneTimePassword.line_Separator4, 
					ViewOneTimePassword.button_Return,
					ViewOneTimePassword.button_Logout,
					ViewOneTimePassword.button_Quit);
		}
		
		ViewOneTimePassword.theStage.setTitle("CSE 360 Foundation Code: Set One-Time Password Page");
		ViewOneTimePassword.theStage.setScene(ViewOneTimePassword.theOneTimePasswordScene);
		ViewOneTimePassword.theStage.show();
	}
	
	
	/**********
	 * <p> Method: setupSelectedUser() </p>
	 * 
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
	}
	
	
	/**********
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
		}
	}
	
	
	/**********
	 * <p> Method: performReturn() </p>
	 */
	protected static void performReturn() {
		guiAdminHome.ViewAdminHome.displayAdminHome(ViewOneTimePassword.theStage,
				ViewOneTimePassword.theUser);
	}
	
	
	/**********
	 * <p> Method: performLogout() </p>
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewOneTimePassword.theStage);
	}
	
	
	/**********
	 * <p> Method: performQuit() </p>
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}
