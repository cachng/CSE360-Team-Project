package guiCoachingPrompts;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.CoachingPrompt;
import entityClasses.CoachingPrompt.LessonField;
import entityClasses.CoachingPrompt.Trigger;
import entityClasses.User;

/*******
 * <p> Title: ViewCoachingPrompts Class. </p>
 *
 * <p> Description: The staff Coaching Prompts page (TP3 user stories S1-S6).  The top half
 * lists every prompt and has a form to create, edit, turn on or off, and delete one.  The
 * bottom half previews which prompts a sample draft would show.  Like the other Foundations
 * pages, the View is built once and the widgets are static.</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S1-S6
 */
public class ViewCoachingPrompts {

	/** Width of the window, taken from FoundationsMain so every page is the same size. */
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	/** Height of the window, taken from FoundationsMain so every page is the same size. */
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	// Prompt list
	/** Title shown at the top of the page. */
	protected static Label label_PageTitle = new Label("Coaching Prompts");
	/** Every stored prompt, one per line; selecting one loads it into the form. */
	protected static ListView<String> list_Prompts = new ListView<>();
	/** Notices about the prompts, such as damaged prompts that were skipped (S6). */
	protected static Label label_Notices = new Label();

	// Form for one prompt
	/** The advice the student will see. */
	protected static TextField text_PromptText = new TextField();
	/** Which lesson field the prompt is about. */
	protected static ComboBox<LessonField> combo_Field = new ComboBox<>();
	/** When the prompt appears. */
	protected static ComboBox<Trigger> combo_Trigger = new ComboBox<>();
	/** The trigger's setting: a number, a category name, or blank for EMPTY. */
	protected static TextField text_TriggerValue = new TextField();
	/** Creates a new prompt from the form (S1). */
	protected static Button button_Create = new Button("Create new");
	/** Saves the form over the selected prompt (S2). */
	protected static Button button_Save = new Button("Save changes");
	/** Turns the selected prompt on or off (S3). */
	protected static Button button_Toggle = new Button("Enable/Disable");
	/** Deletes the selected prompt after confirmation (S4). */
	protected static Button button_Delete = new Button("Delete");
	/** Empties the form and clears the selection. */
	protected static Button button_Clear = new Button("Clear form");

	// Preview
	/** Separates the prompt form from the preview area. */
	protected static Line line_Separator2 = new Line(20, 380, width - 20, 380);
	/** Heading for the preview area. */
	protected static Label label_Preview = new Label("Preview on a sample draft (nothing is saved)");
	/** Sample lesson title for the preview. */
	protected static TextField text_SampleTitle = new TextField();
	/** Sample lesson description for the preview. */
	protected static TextField text_SampleDescription = new TextField();
	/** Sample lesson category for the preview. */
	protected static TextField text_SampleCategory = new TextField();
	/** Sample lesson module for the preview. */
	protected static TextField text_SampleModule = new TextField();
	/** Shows which prompts the sample draft would show (S5). */
	protected static Button button_Preview = new Button("Preview");
	/** The prompts the sample draft would show. */
	protected static ListView<String> list_PreviewResult = new ListView<>();

	// Footer
	/** Separates the preview area from the footer. */
	protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);
	/** Returns to the Viewer &amp; Reviewer home page. */
	protected static Button button_Return = new Button("Return");
	/** Ends the application. */
	protected static Button button_Quit = new Button("Quit");

	/** Shows why an action could not be done. */
	protected static Alert alertError = new Alert(AlertType.INFORMATION);
	/** Confirms that an action was done. */
	protected static Alert alertDone = new Alert(AlertType.INFORMATION);
	/** Asks staff to confirm before a prompt is deleted. */
	protected static Alert alertConfirmDelete = new Alert(AlertType.CONFIRMATION);

	/** The single instance of this View; null until the page is first displayed. */
	private static ViewCoachingPrompts theView;
	/** The scene for this page. */
	private static Scene theScene;
	/** The pane that holds every widget on this page. */
	private static Pane theRootPane;

	/** The application's main window, which this page is shown in. */
	protected static Stage theStage;
	/** The staff member who is logged in. */
	protected static User theUser;

	/** Only staff reach this page, from the Viewer &amp; Reviewer (Role2) home page. */
	protected static String theRole = CoachingPrompt.ROLE_STAFF;

	/**********
	 * <p> Method: displayCoachingPrompts(Stage ps, User user) </p>
	 *
	 * <p> Description: Show the Coaching Prompts page.</p>
	 *
	 * @param ps is the window to show the page in
	 * @param user is the staff member who is logged in
	 */
	public static void displayCoachingPrompts(Stage ps, User user) {
		theStage = ps;
		theUser = user;
		if (theView == null) theView = new ViewCoachingPrompts();

		ControllerCoachingPrompts.clearForm();
		ControllerCoachingPrompts.refreshList();
		list_PreviewResult.getItems().clear();

		theStage.setTitle("CSE 360 Foundations: Coaching Prompts");
		theStage.setScene(theScene);
		theStage.show();
	}

	/**********
	 * <p> Method: ViewCoachingPrompts() </p>
	 *
	 * <p> Description: Builds the page: sets the position and size of every widget, connects
	 * each button to its Controller method, and adds the widgets to the window.  It is private
	 * so it runs only once, from displayCoachingPrompts.</p>
	 */
	private ViewCoachingPrompts() {
		theRootPane = new Pane();
		theScene = new Scene(theRootPane, width, height);

		setupLabelUI(label_PageTitle, "Arial", 26, width, Pos.CENTER, 0, 5);

		list_Prompts.setLayoutX(20);
		list_Prompts.setLayoutY(45);
		list_Prompts.setPrefSize(width - 40, 170);
		list_Prompts.getSelectionModel().selectedIndexProperty().addListener(
				(_, _, _) -> ControllerCoachingPrompts.loadIntoForm());

		setupLabelUI(label_Notices, "Arial", 14, width - 40, Pos.BASELINE_LEFT, 20, 220);

		setupTextUI(text_PromptText, 20, 250, width - 40);
		text_PromptText.setPromptText("Prompt text (1 - " + CoachingPrompt.TEXT_MAX + " characters)");

		combo_Field.getItems().addAll(LessonField.values());
		combo_Field.setPromptText("Field");
		combo_Field.setLayoutX(20);
		combo_Field.setLayoutY(290);
		combo_Field.setPrefWidth(200);

		combo_Trigger.getItems().addAll(Trigger.values());
		combo_Trigger.setPromptText("Trigger");
		combo_Trigger.setLayoutX(235);
		combo_Trigger.setLayoutY(290);
		combo_Trigger.setPrefWidth(200);

		setupTextUI(text_TriggerValue, 450, 290, width - 470);
		text_TriggerValue.setPromptText("Setting: a number, a category, or blank for EMPTY");

		setupButtonUI(button_Create, 20, 330, 140);
		button_Create.setOnAction((_) -> ControllerCoachingPrompts.performCreate());
		setupButtonUI(button_Save, 175, 330, 140);
		button_Save.setOnAction((_) -> ControllerCoachingPrompts.performSave());
		setupButtonUI(button_Toggle, 330, 330, 140);
		button_Toggle.setOnAction((_) -> ControllerCoachingPrompts.performToggle());
		setupButtonUI(button_Delete, 485, 330, 140);
		button_Delete.setOnAction((_) -> ControllerCoachingPrompts.performDelete());
		setupButtonUI(button_Clear, 640, 330, 140);
		button_Clear.setOnAction((_) -> ControllerCoachingPrompts.clearForm());

		setupLabelUI(label_Preview, "Arial", 16, width - 40, Pos.BASELINE_LEFT, 20, 388);
		setupTextUI(text_SampleTitle, 20, 412, 177);
		text_SampleTitle.setPromptText("Sample title");
		setupTextUI(text_SampleDescription, 207, 412, 177);
		text_SampleDescription.setPromptText("Sample description");
		setupTextUI(text_SampleCategory, 394, 412, 177);
		text_SampleCategory.setPromptText("Sample category");
		setupTextUI(text_SampleModule, 581, 412, 177);
		text_SampleModule.setPromptText("Sample module");

		setupButtonUI(button_Preview, 20, 450, 140);
		button_Preview.setOnAction((_) -> ControllerCoachingPrompts.performPreview());
		list_PreviewResult.setLayoutX(175);
		list_PreviewResult.setLayoutY(450);
		list_PreviewResult.setPrefSize(width - 195, 68);

		setupButtonUI(button_Return, 20, 540, 250);
		button_Return.setOnAction((_) -> ControllerCoachingPrompts.performReturn());
		setupButtonUI(button_Quit, 300, 540, 250);
		button_Quit.setOnAction((_) -> System.exit(0));

		alertError.setTitle("Coaching Prompts");
		alertError.setHeaderText("That could not be done.");
		alertDone.setTitle("Coaching Prompts");
		alertDone.setHeaderText(null);
		alertConfirmDelete.setTitle("Delete prompt");
		alertConfirmDelete.setHeaderText("Delete this prompt for good?");

		theRootPane.getChildren().addAll(label_PageTitle, list_Prompts, label_Notices,
				text_PromptText, combo_Field, combo_Trigger, text_TriggerValue,
				button_Create, button_Save, button_Toggle, button_Delete, button_Clear,
				line_Separator2, label_Preview, text_SampleTitle, text_SampleDescription,
				text_SampleCategory, text_SampleModule, button_Preview, list_PreviewResult,
				line_Separator4, button_Return, button_Quit);
	}

	/**
	 * Sets the font, minimum width, alignment, and position of a label.
	 *
	 * @param l is the label to set up
	 * @param ff is the font family name
	 * @param f is the font size
	 * @param w is the minimum width
	 * @param p is the alignment of the text
	 * @param x is the distance from the left edge of the window
	 * @param y is the distance from the top edge of the window
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	/**
	 * Sets the font, minimum width, and position of a button.
	 *
	 * @param b is the button to set up
	 * @param x is the distance from the left edge of the window
	 * @param y is the distance from the top edge of the window
	 * @param w is the minimum width
	 */
	private static void setupButtonUI(Button b, double x, double y, double w) {
		b.setFont(Font.font("Dialog", 16));
		b.setMinWidth(w);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}

	/**
	 * Sets the font, width, and position of a text field.
	 *
	 * @param t is the text field to set up
	 * @param x is the distance from the left edge of the window
	 * @param y is the distance from the top edge of the window
	 * @param w is the preferred width
	 */
	private static void setupTextUI(TextField t, double x, double y, double w) {
		t.setFont(Font.font("Arial", 15));
		t.setPrefWidth(w);
		t.setLayoutX(x);
		t.setLayoutY(y);
	}
}
