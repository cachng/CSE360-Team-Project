package guiRole2;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import database.Database;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import entityClasses.User;
import staff.LessonEndorsement;
import staff.StaffEndorsementService;

/*******
* <p> Title: ViewRole2Home Class (Viewer / Staff Reviewer View). </p>
*
* <p> Description: The JavaFX View for the Viewer / Reviewer role (Role 2 / Role 3). 
* Following the Foundations MVC pattern, this View only builds the screen layout, 
* sets up the widgets, and shows the lesson data. When a button is clicked,
* it notifies ControllerRole2Home to perform the action.</p>
*
* @author Samuel Joseph (Project Team 37)
*
*/

public class ViewRole2Home {
	
	// Screen dimensions
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
	
	// Database and service references
	private static Database theDatabase = applicationMain.FoundationsMain.database;
	private static StaffEndorsementService endorsementService = new StaffEndorsementService();
	
	// Stage and User tracking
	protected static Stage theStage;
	protected static Pane theRootPane;
	protected static User theUser;
	private static Scene theRole2HomeScene;
	private static ViewRole2Home theView;
	protected static final int theRole = 3;
	
	// ----- GUI Area 1: Header -----
	protected static Label label_PageTitle = new Label("Viewer & Reviewer Home Page");
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");
	// TP3 staff pages: Coaching Prompts (S1-S6) and Participation (S8, S9)
	protected static Button button_CoachingPrompts = new Button("Coaching Prompts");
	protected static Button button_Participation = new Button("Participation");
	protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);
	
	// ----- GUI Area 2: Action Buttons & Lesson Displays -----
	protected static Button button_ViewDetails = new Button("View Lesson Details");
	protected static Button button_EndorseLesson = new Button("Endorse Lesson");
	protected static Button button_RevokeEndorsement = new Button("Revoke Endorsement");
	protected static Button button_RefreshList = new Button("Refresh Lessons");
	// Search filer controls
	protected static TextField text_Search = new TextField();
	protected static Button button_Search = new Button("Search");
	
	protected static Label label_LessonsList = new Label("All Lessons Learned (Select one to view):");
	protected static ListView<String> listView_Lessons = new ListView<String>();
	protected static Label label_DetailsHeader = new Label("Selected Lesson Details & Review Notes:");
	protected static TextArea textArea_Details = new TextArea();
	
	// ----- GUI Area 3: Footer -----
	protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");
	
	/***********
	 * Displays the Viewer / Reviewer Home Page.
	 */
	
	public static void displayRole2Home(Stage ps, User user) {
		theStage = ps;
		theUser = user;
		
		if (theView == null) {
			theView = new ViewRole2Home();
		}
		
		theDatabase.getUserAccountDetails(user.getUserName());
		applicationMain.FoundationsMain.activeHomePage = theRole;
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		textArea_Details.setText("Select a lesson from a list on the left to see its full details.");
		
		refreshLessonList();
		
		theStage.setTitle("CSE 360 Foundations: Viewer & Reviewer Home Page");
		theStage.setScene(theRole2HomeScene);
		theStage.show();
	}
	
	/*********
	 * Sets up the GUI widgets and adds them to the window.
	 */
	private ViewRole2Home() {
		theRootPane = new Pane();
		theRole2HomeScene = new Scene(theRootPane, width, height);
		
		// Area 1: Top header
		setupLabelUI(label_PageTitle, "Arial", 26, width, Pos.CENTER, 0, 10);
		setupLabelUI(label_UserDetails, "Arial", 18, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(button_UpdateThisUser, "Dialog", 16, 170, Pos.CENTER, width - 190, 48);
		button_UpdateThisUser.setOnAction((_) -> { ControllerRole2Home.performUpdate(); });

		setupButtonUI(button_CoachingPrompts, "Dialog", 16, 170, Pos.CENTER, width - 550, 48);
		button_CoachingPrompts.setOnAction((_) -> { ControllerRole2Home.performCoachingPrompts(); });

		setupButtonUI(button_Participation, "Dialog", 16, 170, Pos.CENTER, width - 370, 48);
		button_Participation.setOnAction((_) -> { ControllerRole2Home.performParticipation(); });
		
		// Area 2: Action buttons across the top of Area 2
		setupButtonUI(button_ViewDetails, "Dialog", 14, 170, Pos.CENTER, 20, 110);
		button_ViewDetails.setOnAction((_) -> { updateSelectedDetails(); });
		
		setupButtonUI(button_EndorseLesson, "Dialog", 14, 170, Pos.CENTER, 205, 110);
		button_EndorseLesson.setOnAction((_) -> { System.out.println("Endorse clicked for lesson ID: " + getSelectedLessonId()); });
		
		setupButtonUI(button_RevokeEndorsement, "Dialog", 14, 180, Pos.CENTER, 390, 110);
		button_RevokeEndorsement.setOnAction((_) -> { System.out.println("Revoke clicked for lesson ID: " + getSelectedLessonId()); });
		
		setupButtonUI(button_RefreshList, "Dialog", 14, 160, Pos.CENTER, 585, 110);
		button_RefreshList.setOnAction((_) -> { refreshLessonList(); });
		
		
		// Area 2: Search text field and button
		setupTextUI(text_Search, "Arial", 14, 255, Pos.BASELINE_LEFT, 20, 145, true);
		text_Search.setPromptText("Search title or keyword...");
		text_Search.setOnAction((_) -> { ControllerRole2Home.performSearch(text_Search.getText().trim()); });
		
		setupButtonUI(button_Search, "Dialog", 13, 85, Pos.CENTER, 285, 144);
		button_Search.setOnAction((_) -> { ControllerRole2Home.performSearch(text_Search.getText().trim()); });
		
		// Area 2: Left side list of lessons
		setupLabelUI(label_LessonsList, "Arial", 15, 360, Pos.BASELINE_LEFT, 20, 155);
		listView_Lessons.setLayoutX(20);
		listView_Lessons.setLayoutY(180);
		listView_Lessons.setPrefWidth(350);
		listView_Lessons.setPrefHeight(330);
		
		// When student clicks a lesson in the list, auto-show details on the right
		listView_Lessons.getSelectionModel().selectedItemProperty().addListener((_, _, _) -> { updateSelectedDetails(); });
		
		// Area 2: Right side text box for details
		setupLabelUI(label_DetailsHeader, "Arial", 15, 380, Pos.BASELINE_LEFT, 390, 155);
		textArea_Details.setLayoutX(390);
		textArea_Details.setLayoutY(180);
		textArea_Details.setPrefWidth(370);
		textArea_Details.setPrefHeight(330);
		textArea_Details.setEditable(false);
		textArea_Details.setWrapText(true);
		
		// Area 3: Footer buttons
		setupButtonUI(button_Logout, "Dialog", 18, 250, Pos.CENTER, 20, 540);
		button_Logout.setOnAction((_) -> { ControllerRole2Home.performLogout(); });
		
		setupButtonUI(button_Quit, "Dialog", 18, 250, Pos.CENTER, 300, 540);
		button_Quit.setOnAction((_) -> { ControllerRole2Home.performQuit(); });
		
		// Adding all widgets to the window pane
		theRootPane.getChildren().addAll(
				label_PageTitle, label_UserDetails, button_UpdateThisUser,
				button_CoachingPrompts, button_Participation, line_Separator1,
				button_ViewDetails, button_EndorseLesson, button_RevokeEndorsement, button_RefreshList,
				text_Search, button_Search, 
				label_LessonsList, listView_Lessons,
				label_DetailsHeader, textArea_Details,
				line_Separator4, button_Logout, button_Quit
				);
	}
	
	/***********
	 * Loads all student lessons from the database into the list view.
	 */
	public static void refreshLessonList() {
		ObservableList<String> items = FXCollections.observableArrayList();
		LessonsLearnedList list = theDatabase.getAllLessons();
		
		if (list != null && list.getAll() != null) {
			for (LessonsLearned l : list.getAll()) {
				int id = l.getId();
				LessonEndorsement endorsement = endorsementService.getEndorsement(id);
				String status = (endorsement != null && endorsement.isEndorsed()) ? "[ENDORSED]" : "";
				items.add("ID: " + id + " | [" + l.getCategory() + " - Mod " + l.getModule() + "] " + l.getTitle() + status);
			}
		}
		
		if (items.isEmpty()) {
			items.add("No lessons found in the system.");
		}
		listView_Lessons.setItems(items);
	}
	
	/***********
	 * Loads all student lessons from the database into the list view.
	 */
	public static void refreshLessonSearch(String query) {
		ObservableList<String> items = FXCollections.observableArrayList();
		LessonsLearnedList list = theDatabase.getAllLessons();
		
		if (list != null && list.getAll() != null) {
			for (LessonsLearned l : list.getAll()) {
				// TP4: matchesSearch also looks at the Curator's search terms and ignores case
				if(l.matchesSearch(query)){
					int id = l.getId();
					LessonEndorsement endorsement = endorsementService.getEndorsement(id);
					String status = (endorsement != null && endorsement.isEndorsed()) ? "[ENDORSED]" : "";
					items.add("ID: " + id + " | [" + l.getCategory() + " - Mod " + l.getModule() + "] " + l.getTitle() + status);
				}
			}
		}
		
		if (items.isEmpty()) {
			items.add("No lessons found in the system.");
		}
		listView_Lessons.setItems(items);
	}
	
	/**********
	 * Gets the ID of the lesson currently selected in the list.
	 */
	public static int getSelectedLessonId() {
		String selected = listView_Lessons.getSelectionModel().getSelectedItem();
		if (selected == null || !selected.startsWith("ID: ")) {
			return -1;
		}
		try {
			int pipeIdx = selected.indexOf(" |");
			if (pipeIdx > 4) {
				return Integer.parseInt(selected.substring(4, pipeIdx).trim());
			}
		} catch (NumberFormatException e) {
			return -1;
		}
		return -1;
	}
	
	/************
	 * Displays the full details of the selected lesson in the right-side text box. 
	 */
	public static void updateSelectedDetails() {
		int id = getSelectedLessonId();
		if (id <= 0) {
			textArea_Details.setText("Select a lesson from the list on the left to see its full details.");
			return;
		}
		
		LessonsLearned lesson = theDatabase.getLesson(id);
		if (lesson == null) {
			textArea_Details.setText("Could not find lesson ID " + id + " in database.");
			return;
		}
		
		LessonEndorsement endorsement = endorsementService.getEndorsement(id);
		boolean isEndorsed = (endorsement != null && endorsement.isEndorsed());
		
		StringBuilder sb = new StringBuilder();
		sb.append("===== LESSON #").append(lesson.getId()).append(" =====\n");
		sb.append("Title: ").append(lesson.getTitle()).append("\n");
		sb.append("Author: ").append(lesson.getAuthor()).append("\n");
		sb.append("Category: ").append(lesson.getCategory()).append(" (Module ").append(lesson.getModule()).append(")\n\n");
		
		sb.append("--- DESCRIPTION ---\n");
		sb.append(lesson.getDescription()).append("\n\n");
		
		if (lesson.hasExperience()) {
			sb.append("--- EXPERIENCE ---\n");
			sb.append("Hours Spent: ").append(lesson.getHoursSpent()).append("\n");
			sb.append("What Was Done: ").append(lesson.getWhatWasDone()).append("\n");
			sb.append("How It Was Done: ").append(lesson.getHowItWasDone()).append("\n\n");
		}
		
		sb.append("--- STAFF ENDORSEMENT ---\n");
		if (isEndorsed) {
			sb.append("Status: [ENDORSED]\n");
			sb.append("Endorsed By: ").append(endorsement.getEndorsedBy()).append("\n");
			sb.append("Date: ").append(endorsement.getDateEndorsed()).append("\n");
			sb.append("Staff Notes: ").append(endorsement.getEndorsementNotes()).append("\n");
		} else {
			sb.append("Status: Not Endorsed\n");
		}
		
		textArea_Details.setText(sb.toString());
		
	}
	
	/*********
	 * Helper for label setup
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}
	
	/********
	 * Helper for text field setup
	 */
	private static void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x, double y, boolean e) {
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);
		t.setEditable(e);
	}
	
	/********
	 * Helper for button setup
	 */
	private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}
	 
}
