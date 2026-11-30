package guiParticipation;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.CoachingPrompt;
import entityClasses.EngagementReport;
import entityClasses.ParticipationReport.Column;
import entityClasses.User;

/*******
 * <p> Title: ViewParticipation Class. </p>
 *
 * <p> Description: The staff Participation page.  The top list is the participation report,
 * one line per contributor, sortable by any column (TP3 S8).  The bottom list is every module
 * and lesson with no activity in the last 30 days, which staff can open or mark reviewed
 * (TP3 S9).</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S8, S9
 */
public class ViewParticipation {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	protected static Label label_PageTitle = new Label("Participation");

	// S8: participation report
	protected static Label label_Report = new Label("Per contributor");
	protected static ComboBox<Column> combo_SortBy = new ComboBox<>();
	protected static Button button_SortUp = new Button("Ascending");
	protected static Button button_SortDown = new Button("Descending");
	protected static Label label_Headings = new Label(String.format("%-16s %8s %8s %8s   %-12s %s",
			"Contributor", "Activity", "Modules", "Hours", "Last active", "Note"));
	protected static ListView<String> list_Report = new ListView<>();
	protected static Label label_ReportNote = new Label();

	// S9: no engagement
	protected static Label label_Gaps = new Label(
			"No engagement (last " + EngagementReport.WINDOW_DAYS + " days)");
	protected static ListView<EngagementReport.Item> list_Gaps = new ListView<>();
	protected static Button button_Open = new Button("Open");
	protected static Button button_MarkReviewed = new Button("Mark reviewed");
	protected static Label label_GapsNote = new Label();

	// Footer
	protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);
	protected static Button button_Refresh = new Button("Refresh");
	protected static Button button_Return = new Button("Return");
	protected static Button button_Quit = new Button("Quit");

	protected static Alert alertInfo = new Alert(AlertType.INFORMATION);

	private static ViewParticipation theView;
	private static Scene theScene;

	protected static Stage theStage;
	protected static User theUser;

	/** Only staff reach this page, from the Viewer &amp; Reviewer (Role2) home page. */
	protected static String theRole = CoachingPrompt.ROLE_STAFF;

	/**********
	 * <p> Method: displayParticipation(Stage ps, User user) </p>
	 *
	 * <p> Description: Show the Participation page.</p>
	 *
	 * @param ps is the window to show the page in
	 * @param user is the staff member who is logged in
	 */
	public static void displayParticipation(Stage ps, User user) {
		theStage = ps;
		theUser = user;
		if (theView == null) theView = new ViewParticipation();

		ControllerParticipation.refresh();

		theStage.setTitle("CSE 360 Foundations: Participation");
		theStage.setScene(theScene);
		theStage.show();
	}

	private ViewParticipation() {
		Pane root = new Pane();
		theScene = new Scene(root, width, height);

		setupLabelUI(label_PageTitle, "Arial", 26, width, Pos.CENTER, 0, 5);

		setupLabelUI(label_Report, "Arial", 16, 200, Pos.BASELINE_LEFT, 20, 48);
		combo_SortBy.getItems().addAll(Column.values());
		combo_SortBy.setValue(Column.LAST_ACTIVE);
		combo_SortBy.setLayoutX(350);
		combo_SortBy.setLayoutY(45);
		combo_SortBy.setPrefWidth(150);
		setupButtonUI(button_SortUp, 510, 45, 130);
		button_SortUp.setOnAction((_) -> ControllerParticipation.performSort(true));
		setupButtonUI(button_SortDown, 650, 45, 130);
		button_SortDown.setOnAction((_) -> ControllerParticipation.performSort(false));

		label_Headings.setFont(Font.font("Monospaced", 13));
		label_Headings.setLayoutX(28);
		label_Headings.setLayoutY(82);
		list_Report.setStyle("-fx-font-family: Monospaced; -fx-font-size: 13;");
		list_Report.setLayoutX(20);
		list_Report.setLayoutY(102);
		list_Report.setPrefSize(width - 40, 140);
		setupLabelUI(label_ReportNote, "Arial", 13, width - 40, Pos.BASELINE_LEFT, 20, 247);

		setupLabelUI(label_Gaps, "Arial", 16, 400, Pos.BASELINE_LEFT, 20, 275);
		list_Gaps.setLayoutX(20);
		list_Gaps.setLayoutY(300);
		list_Gaps.setPrefSize(width - 40, 170);
		setupButtonUI(button_Open, 20, 480, 130);
		button_Open.setOnAction((_) -> ControllerParticipation.performOpen());
		setupButtonUI(button_MarkReviewed, 160, 480, 150);
		button_MarkReviewed.setOnAction((_) -> ControllerParticipation.performMarkReviewed());
		setupLabelUI(label_GapsNote, "Arial", 13, 450, Pos.BASELINE_LEFT, 325, 487);

		setupButtonUI(button_Refresh, 20, 540, 160);
		button_Refresh.setOnAction((_) -> ControllerParticipation.refresh());
		setupButtonUI(button_Return, 200, 540, 250);
		button_Return.setOnAction((_) -> ControllerParticipation.performReturn());
		setupButtonUI(button_Quit, 470, 540, 250);
		button_Quit.setOnAction((_) -> System.exit(0));

		alertInfo.setTitle("Participation");

		root.getChildren().addAll(label_PageTitle, label_Report, combo_SortBy, button_SortUp,
				button_SortDown, label_Headings, list_Report, label_ReportNote,
				label_Gaps, list_Gaps, button_Open, button_MarkReviewed, label_GapsNote,
				line_Separator4, button_Refresh, button_Return, button_Quit);
	}

	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	private static void setupButtonUI(Button b, double x, double y, double w) {
		b.setFont(Font.font("Dialog", 15));
		b.setMinWidth(w);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}
}
