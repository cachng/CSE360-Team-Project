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

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	// Prompt list
	protected static Label label_PageTitle = new Label("Coaching Prompts");
	protected static ListView<String> list_Prompts = new ListView<>();
	protected static Label label_Notices = new Label();

	// Form for one prompt
	protected static TextField text_PromptText = new TextField();
	protected static ComboBox<LessonField> combo_Field = new ComboBox<>();
	protected static ComboBox<Trigger> combo_Trigger = new ComboBox<>();
	protected static TextField text_TriggerValue = new TextField();
	protected static Button button_Create = new Button("Create new");
	protected static Button button_Save = new Button("Save changes");
	protected static Button button_Toggle = new Button("Enable/Disable");
	protected static Button button_Delete = new Button("Delete");
	protected static Button button_Clear = new Button("Clear form");

	// Preview
	protected static Line line_Separator2 = new Line(20, 380, width - 20, 380);
	protected static Label label_Preview = new Label("Preview on a sample draft (nothing is saved)");
	protected static TextField text_SampleTitle = new TextField();
	protected static TextField text_SampleDescription = new TextField();
	protected static TextField text_SampleCategory = new TextField();
	protected static TextField text_SampleModule = new TextField();
	protected static Button button_Preview = new Button("Preview");
	protected static ListView<String> list_PreviewResult = new ListView<>();

	// Footer
	protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);
	protected static Button button_Return = new Button("Return");
	protected static Button button_Quit = new Button("Quit");

	protected static Alert alertError = new Alert(AlertType.INFORMATION);
	protected static Alert alertDone = new Alert(AlertType.INFORMATION);
	protected static Alert alertConfirmDelete = new Alert(AlertType.CONFIRMATION);

	private static ViewCoachingPrompts theView;
	private static Scene theScene;
	private static Pane theRootPane;

	protected static Stage theStage;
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

	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	private static void setupButtonUI(Button b, double x, double y, double w) {
		b.setFont(Font.font("Dialog", 16));
		b.setMinWidth(w);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}

	private static void setupTextUI(TextField t, double x, double y, double w) {
		t.setFont(Font.font("Arial", 15));
		t.setPrefWidth(w);
		t.setLayoutX(x);
		t.setLayoutY(y);
	}
}
