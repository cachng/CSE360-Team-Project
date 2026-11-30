package guiCuratorHome;

import java.util.ArrayList;
import java.util.List;

import database.Database;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import entityClasses.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewCuratorHome Class. </p>
 *
 * <p> Description: The JavaFX View for the Curator home page (TP4).  Following the Foundations
 * MVC pattern, this View only builds the page and shows lesson data; every button calls
 * {@link ControllerCuratorHome}, which does the work through the Database. </p>
 *
 * <p> The page lists every lesson.  The Curator selects one lesson (or, to merge time and
 * effort data, several with Ctrl/Shift-click) and uses the buttons for the TP4 epics:</p>
 * <ul>
 *   <li> build a list of search terms with the AI tool; </li>
 *   <li> edit and refine the lesson details with the AI tool; </li>
 *   <li> merge time and effort data from two or more lessons into statistics; </li>
 *   <li> make those statistics visible or not to the Contributor; and </li>
 *   <li> lock the entire lesson or specific fields. </li>
 * </ul>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00		2026-11-27 Initial layout
 * @version 1.01		2026-11-28 Completed for the TP4 Curator epics
 */
public class ViewCuratorHome {

	/** Width of the window, taken from FoundationsMain so every page is the same size. */
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;

	/** Height of the window, taken from FoundationsMain so every page is the same size. */
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	// ----- GUI Area 1: page title, current user, and account update -----

	/** Title shown at the top of the page so the user knows which page they are on. */
	protected static Label label_PageTitle = new Label();

	/** Shows the username of the logged-in Curator. */
	protected static Label label_UserDetails = new Label();

	/** Opens the Foundations User Update page so the user can change their account. */
	protected static Button button_UpdateThisUser = new Button("Account Update");

	/** Separates Area 1 from Area 2. */
	protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

	// ----- GUI Area 2: curator AI tools, actions, the lesson list, and lesson details -----

	/** Use AI to build search terms that help users find the selected lesson. */
	protected static Button button_SearchTerms = new Button("AI: Build Search Terms");

	/** Use AI to edit and refine the selected lesson's details. */
	protected static Button button_EditLessons = new Button("AI: Edit and Refine Lesson");

	/** Merge the time and effort data of the selected lessons into statistics. */
	protected static Button button_MergeData = new Button("Merge Time and Effort");

	/** Make the selected lesson's merged statistics visible or not to its Contributor. */
	protected static Button button_ToggleStats = new Button("Show/Hide Statistics");

	/** Lock or unlock the selected lesson, or specific fields of it. */
	protected static Button button_LockLessons = new Button("Lock Lesson / Fields");

	/** Heading for the lesson list, telling the Curator how to select lessons. */
	protected static Label label_Lessons = new Label(
			"All lessons (Ctrl/Shift-click to select several for merging):");

	/**
	 * The list of every lesson.  Each entry starts with "ID: n |" so the Controller can read
	 * the id of each selected lesson.  Several lessons may be selected at once.
	 */
	protected static ListView<String> listView_Lessons = new ListView<>();

	/** Read-only details of the lesson selected first, including curator information. */
	protected static TextArea text_Details = new TextArea();

	// ----- GUI Area 3: logout and quit -----

	/** Separates Area 2 from Area 3. */
	protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);

	/** Logs the user out and returns to the login page. */
	protected static Button button_Logout = new Button("Logout");

	/** Ends the application. */
	protected static Button button_Quit = new Button("Quit");

	// ----- Other attributes -----

	/**
	 * The single instance of this View.  It is null until the page is first displayed; after
	 * that it shows the window has been built and does not need to be built again.
	 */
	private static ViewCuratorHome theView;

	/** The shared Database object created in FoundationsMain, used to read the lessons. */
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/** The application's main window, which this page is shown in. */
	protected static Stage theStage;

	/** The pane that holds every widget on this page. */
	protected static Pane theRootPane;

	/** The logged-in Curator. */
	protected static User theUser;

	/** The scene for this page. */
	private static Scene theCuratorHomeScene;

	/** The number FoundationsMain uses to record that the Curator home page is active. */
	protected static final int theRole = 4;

	/**********
	 * <p> Method: displayCuratorHome(Stage ps, User user) </p>
	 *
	 * <p> Description: The single entry point for showing the Curator home page, for example
	 * after a Curator logs in.  It builds the window the first time only, records that this
	 * page is active, and reloads the lesson list so it always shows the stored lessons. </p>
	 *
	 * @param ps	the JavaFX Stage (window) to show the page in
	 * @param user	the logged-in Curator
	 */
	public static void displayCuratorHome(Stage ps, User user) {
		theStage = ps;
		theUser = user;

		if (theView == null) {
			theView = new ViewCuratorHome();
		}

		theDatabase.getUserAccountDetails(user.getUserName());
		applicationMain.FoundationsMain.activeHomePage = theRole;

		label_UserDetails.setText("User: " + theUser.getUserName());
		refreshLessonList();

		theStage.setTitle("CSE 360 Foundations: Curator Home Page");
		theStage.setScene(theCuratorHomeScene);
		theStage.show();
	}

	/**********
	 * <p> Constructor: ViewCuratorHome() </p>
	 *
	 * <p> Description: Builds the page.  It is private so it can only be called by
	 * {@link #displayCuratorHome(Stage, User)}, which makes sure it runs only once. </p>
	 */
	private ViewCuratorHome() {
		theRootPane = new Pane();
		theCuratorHomeScene = new Scene(theRootPane, width, height);

		// GUI Area 1
		label_PageTitle.setText("Curator Home Page");
		setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

		setupButtonUI(button_UpdateThisUser, "Dialog", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> ControllerCuratorHome.performUpdate());

		// GUI Area 2: the AI tools on the first row, the other curator actions on the second
		setupButtonUI(button_SearchTerms, "Dialog", 15, 370, Pos.CENTER, 20, 105);
		button_SearchTerms.setOnAction((_) -> ControllerCuratorHome.doBuildSearchTerms());

		setupButtonUI(button_EditLessons, "Dialog", 15, 370, Pos.CENTER, 410, 105);
		button_EditLessons.setOnAction((_) -> ControllerCuratorHome.doRefineLesson());

		setupButtonUI(button_MergeData, "Dialog", 15, 240, Pos.CENTER, 20, 145);
		button_MergeData.setOnAction((_) -> ControllerCuratorHome.doMergeTimeAndEffort());

		setupButtonUI(button_ToggleStats, "Dialog", 15, 240, Pos.CENTER, 280, 145);
		button_ToggleStats.setOnAction((_) -> ControllerCuratorHome.doToggleStatisticsVisibility());

		setupButtonUI(button_LockLessons, "Dialog", 15, 240, Pos.CENTER, 540, 145);
		button_LockLessons.setOnAction((_) -> ControllerCuratorHome.doLockLesson());

		setupLabelUI(label_Lessons, "Arial", 15, 600, Pos.BASELINE_LEFT, 20, 187);

		listView_Lessons.setLayoutX(20);
		listView_Lessons.setLayoutY(210);
		listView_Lessons.setPrefWidth(width - 40);
		listView_Lessons.setPrefHeight(170);
		listView_Lessons.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		listView_Lessons.getSelectionModel().getSelectedItems().addListener(
				(javafx.collections.ListChangeListener<String>) (_) -> showSelectedDetails());

		text_Details.setLayoutX(20);
		text_Details.setLayoutY(390);
		text_Details.setPrefWidth(width - 40);
		text_Details.setPrefHeight(125);
		text_Details.setEditable(false);
		text_Details.setWrapText(true);
		text_Details.setPromptText("Select a lesson to see its details.");

		// GUI Area 3
		setupButtonUI(button_Logout, "Dialog", 18, 250, Pos.CENTER, 20, 540);
		button_Logout.setOnAction((_) -> ControllerCuratorHome.performLogout());

		setupButtonUI(button_Quit, "Dialog", 18, 250, Pos.CENTER, 300, 540);
		button_Quit.setOnAction((_) -> ControllerCuratorHome.performQuit());

		theRootPane.getChildren().addAll(
				label_PageTitle, label_UserDetails, button_UpdateThisUser, line_Separator1,
				button_SearchTerms, button_EditLessons, button_MergeData, button_ToggleStats,
				button_LockLessons, label_Lessons, listView_Lessons, text_Details,
				line_Separator4, button_Logout, button_Quit);
	}

	/**********
	 * <p> Method: refreshLessonList() </p>
	 *
	 * <p> Description: Reloads the list with every lesson, as the Curator sees them.  Each line
	 * is "ID: n | [CATEGORY - Mod m] Title (author) ..." followed by short flags for the curator
	 * information: [LOCKED] or [LOCKED: fields], [STATS shown] or [STATS hidden], and the number
	 * of search terms.  The Controller calls this after every change. </p>
	 */
	protected static void refreshLessonList() {
		ObservableList<String> items = FXCollections.observableArrayList();
		if (theUser != null) {
			LessonsLearnedList lessons = theDatabase.getLessonsForUser(
					theUser.getUserName(), LessonsLearned.ROLE_CURATOR);
			for (LessonsLearned l : lessons.getAll()) {
				items.add(formatLesson(l));
			}
		}
		if (items.isEmpty()) {
			items.add("No lessons have been created yet.");
		}
		listView_Lessons.setItems(items);
		text_Details.setText("");
	}

	/**********
	 * <p> Method: formatLesson(LessonsLearned l) </p>
	 *
	 * @param l	the lesson to show
	 *
	 * @return the one-line list entry for the lesson; it always starts with "ID: n |"
	 */
	protected static String formatLesson(LessonsLearned l) {
		StringBuilder sb = new StringBuilder();
		sb.append("ID: ").append(l.getId()).append(" | [").append(l.getCategory())
				.append(" - Mod ").append(l.getModule()).append("] ").append(l.getTitle())
				.append(" (by ").append(l.getAuthor()).append(", ").append(l.getHoursSpent())
				.append(" h)");
		if (l.isLessonLocked()) {
			sb.append(" [LOCKED]");
		} else if (l.isLocked()) {
			sb.append(" [LOCKED: ").append(l.describeLocks()).append("]");
		}
		if (l.hasEffortStatistics()) {
			sb.append(l.isStatisticsVisible() ? " [STATS shown]" : " [STATS hidden]");
		}
		int terms = l.getSearchTermList().size();
		if (terms > 0) {
			sb.append(" [").append(terms).append(" search terms]");
		}
		return sb.toString();
	}

	/**********
	 * <p> Method: showSelectedDetails() </p>
	 *
	 * <p> Description: Shows the full details of the first selected lesson, including its
	 * locks, search terms, and merged statistics, so the Curator can check them before acting. </p>
	 */
	protected static void showSelectedDetails() {
		List<Integer> ids = getSelectedIds();
		if (ids.isEmpty()) { text_Details.setText(""); return; }
		LessonsLearned l = theDatabase.getLesson(ids.get(0));
		if (l == null) { text_Details.setText(""); return; }

		StringBuilder sb = new StringBuilder();
		if (ids.size() > 1) {
			sb.append(ids.size()).append(" lessons selected; showing ID ")
					.append(l.getId()).append(".\n");
		}
		sb.append("Title: ").append(l.getTitle()).append("\n");
		sb.append("Description: ").append(l.getDescription()).append("\n");
		if (l.hasExperience()) {
			sb.append("Experience: ").append(l.getHoursSpent()).append(" h; ")
					.append(l.getEffortNotes()).append("\n");
		}
		sb.append("Locks: ").append(l.describeLocks()).append("\n");
		sb.append("Search terms: ")
				.append(l.getSearchTerms().isEmpty() ? "(none)" : l.getSearchTerms().replace(",", ", "))
				.append("\n");
		if (l.hasEffortStatistics()) {
			sb.append("Merged statistics (").append(l.isStatisticsVisible()
					? "visible to Contributor" : "hidden from Contributor").append("): ")
					.append(l.getEffortStatistics().toShortString());
		} else {
			sb.append("Merged statistics: (none)");
		}
		text_Details.setText(sb.toString());
	}

	/**********
	 * <p> Method: getSelectedIds() </p>
	 *
	 * <p> Description: Reads the ids of every selected lesson from the "ID: n |" part of each
	 * selected line.  Lines that are not lessons (such as the empty-list hint) are skipped. </p>
	 *
	 * @return the selected lesson ids, in list order; empty if none are selected
	 */
	protected static List<Integer> getSelectedIds() {
		List<Integer> ids = new ArrayList<>();
		for (String line : listView_Lessons.getSelectionModel().getSelectedItems()) {
			if (line == null || !line.startsWith("ID:")) {
				continue;
			}
			try {
				ids.add(Integer.parseInt(line.split("\\|")[0].replace("ID:", "").trim()));
			} catch (NumberFormatException e) {
				// Not a lesson line; ignore it
			}
		}
		return ids;
	}

	/**
	 * Sets the font, minimum width, alignment, and position of a label in one call.
	 *
	 * @param l	the label to set up
	 * @param ff	the font family name
	 * @param f	the font size
	 * @param w	the minimum width
	 * @param p	the alignment of the text within the label
	 * @param x	the distance from the left edge of the window
	 * @param y	the distance from the top edge of the window
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	/**
	 * Sets the font, minimum width, alignment, and position of a button in one call.
	 *
	 * @param b	the button to set up
	 * @param ff	the font family name
	 * @param f	the font size
	 * @param w	the minimum width
	 * @param p	the alignment of the text within the button
	 * @param x	the distance from the left edge of the window
	 * @param y	the distance from the top edge of the window
	 */
	private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}
}
