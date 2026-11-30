package guiOneTimePassword;

import java.util.List;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import database.Database;
import entityClasses.User;

/*******
 * <p> Title: ViewOneTimePassword Class. </p>
 * 
 * <p> Description: The Java/FX-based page for an Admin to set a temporary one-time password
 * for a user who forgot their password.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * @author Team 37
 * 
 * @version 1.01		2026-11-29 Implemented One-Time Password assignment GUI
 *  
 */

public class ViewOneTimePassword {
	
	/*-*******************************************************************************************

	Attributes
	
	*/
	
	// These are the application values required by the user interface
	
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	
	// These are the widget attributes for the GUI. There are 3 areas for this GUI.
	
	// GUI Area 1: It informs the user about the purpose of this page, whose account is being used,
	// and a button to allow this user to update the account settings.
	protected static Label label_PageTitle = new Label();
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");
	
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator1 = new Line(20, 95, width-20, 95);
	
	// Area 2a: This allows the admin to select a user of the system as the first step in setting
	// a one-time password.
	protected static Label label_SelectUser = new Label("Select a user:");
	protected static ComboBox <String> combobox_SelectUser = new ComboBox <String>();
	
	// Area 2b: When a user has been selected these widgets are shown and can be used
	protected static Label label_CurrentTempStatus = new Label("One-Time Password status:");
	protected static Label label_EnterTempPassword = new Label("One-Time Password (blank = auto-generate):");
	protected static TextField text_TempPassword = new TextField();
	protected static Button button_SetTempPassword = new Button("Set One-Time Password");
	protected static Alert alertTempPasswordSet = new Alert(AlertType.INFORMATION);
		
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator4 = new Line(20, 525, width-20,525);
	
	// GUI Area 3: Bottom navigation buttons
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	// This is the end of the GUI objects for the page.
	
	// These attributes are used to configure the page and populate it with this user's information
	private static ViewOneTimePassword theView;	// Used to determine if instantiation of the class
												// is needed
	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;		

	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets 
	protected static User theUser;				// The current user of the application
	
	/**
	 * The Scene each invocation populates
	 */
	public static Scene theOneTimePasswordScene = null;
	protected static String theSelectedUser = "";	// The user whose one-time password is being set


	/*-*******************************************************************************************

	Constructors
	
	*/

	/**********
	 * <p> Method: displayOneTimePassword(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the One-Time Password page to be displayed. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and its methods
	 * 
	 * @param user specifies the Admin user currently logged in
	 *
	 */
	public static void displayOneTimePassword(Stage ps, User user) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewOneTimePassword();
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		
		// Refresh the user list and default to no user selected
		List<String> userList = theDatabase.getUserList();
		combobox_SelectUser.setItems(FXCollections.observableArrayList(userList));
		combobox_SelectUser.getSelectionModel().select(0);
		System.out.print("\n" + theUser.getUserName() + "'s New Password is: ");
		ControllerOneTimePassword.repaintTheWindow();
		ControllerOneTimePassword.doSelectUser();
	}

	/**********
	 * <p> Method: displayAddRemoveRoles(Stage ps, User user) </p>
	 * 
	 * <p> Description: Backwards-compatible alias for displayOneTimePassword. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and its methods
	 * @param user specifies the Admin user currently logged in
	 */
	public static void displayAddRemoveRoles(Stage ps, User user) {
		displayOneTimePassword(ps, user);
	}

	
	/**********
	 * <p> Method: ViewOneTimePassword() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object. </p>
	 * 
	 */
	public ViewOneTimePassword() {
		
		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theOneTimePasswordScene = new Scene(theRootPane, width, height);
		
		// GUI Area 1
		label_PageTitle.setText("Set One-Time Password Page");
		setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(button_UpdateThisUser, "Dialog", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> 
			{guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser); });
		
		// GUI Area 2a
		setupLabelUI(label_SelectUser, "Arial", 20, 300, Pos.BASELINE_LEFT, 20, 130);
		
		setupComboBoxUI(combobox_SelectUser, "Dialog", 16, 250, 280, 125);
		List<String> userList = theDatabase.getUserList();
		combobox_SelectUser.setItems(FXCollections.observableArrayList(userList));
		combobox_SelectUser.getSelectionModel().select(0);
		combobox_SelectUser.getSelectionModel().selectedItemProperty()
    	.addListener((@SuppressWarnings("unused") ObservableValue<? extends String> observable, 
    		@SuppressWarnings("unused") String oldvalue, 
    		@SuppressWarnings("unused") String newValue) -> {ControllerOneTimePassword.doSelectUser();});
		
		// GUI Area 2b
		setupLabelUI(label_CurrentTempStatus, "Arial", 16, 700, Pos.BASELINE_LEFT, 50, 175);
		setupLabelUI(label_EnterTempPassword, "Arial", 18, 380, Pos.BASELINE_LEFT, 20, 220);
		setupTextUI(text_TempPassword, "Arial", 16, 260, Pos.BASELINE_LEFT, 410, 215, true);
		text_TempPassword.setPromptText("Enter or leave blank to generate");
		
		setupButtonUI(button_SetTempPassword, "Dialog", 16, 240, Pos.CENTER, 280, 275);
		button_SetTempPassword.setOnAction((_) -> 
			{ControllerOneTimePassword.performSetOneTimePassword(); });
		
		// GUI Area 3
		setupButtonUI(button_Return, "Dialog", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {ControllerOneTimePassword.performReturn(); });

		setupButtonUI(button_Logout, "Dialog", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {ControllerOneTimePassword.performLogout(); });
    
		setupButtonUI(button_Quit, "Dialog", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {ControllerOneTimePassword.performQuit(); });
	}

	/*-*******************************************************************************************

	Helper methods used to minimize the number of lines of code needed above
	
	*/

	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x,
			double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);		
	}
	
	protected static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x,
			double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}

	protected static void setupComboBoxUI(ComboBox <String> c, String ff, double f, double w,
			double x, double y){
		c.setStyle("-fx-font: " + f + " " + ff + ";");
		c.setMinWidth(w);
		c.setLayoutX(x);
		c.setLayoutY(y);
	}

	private static void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x,
			double y, boolean e){
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);
		t.setEditable(e);
	}
}
