package guiCuratorHome;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import curatorAI.GroqCuratorAI;
import curatorAI.RefinementSuggestion;
import database.Database;
import entityClasses.EffortStatistics;
import entityClasses.LessonsLearned;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/*******
 * <p> Title: ControllerCuratorHome Class. </p>
 *
 * <p> Description: The Controller for the Curator home page (TP4).  Each public-to-the-View
 * method handles one button.  Every change is made through the Database with the Curator
 * role, so the Database enforces the rules in one place; this class only gathers the
 * Curator's choices and shows the results. </p>
 *
 * <p> For the AI tools, the AI only <b>suggests</b>: the Curator sees the suggestion in an
 * editable dialog and nothing is saved unless they press Save. </p>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00	2026-11-28 Initial version for the TP4 Curator epics
 */
public class ControllerCuratorHome {

	/** The shared Database object created in FoundationsMain. */
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/** The Groq AI tool used for search terms and for refining lessons. */
	private static final GroqCuratorAI ai = new GroqCuratorAI();

	/** The Save button used by the curator dialogs. */
	private static final ButtonType SAVE = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);

	/** Not used: this class only has static methods. */
	public ControllerCuratorHome() {}

	// ----- Epic: AI-built search terms -----

	/**********
	 * <p> Method: doBuildSearchTerms() </p>
	 *
	 * <p> Description: Asks the AI tool for search terms for the selected lesson and shows them,
	 * together with the terms already saved, in an editable box.  The Curator can add, remove,
	 * or change terms before saving.  Saved terms let users find the lesson with words that do
	 * not appear in it. </p>
	 */
	protected static void doBuildSearchTerms() {
		LessonsLearned lesson = getSingleSelectedLesson();
		if (lesson == null) {
			return;
		}

		List<String> suggested;
		try {
			suggested = ai.suggestSearchTerms(lesson);
		} catch (IllegalStateException e) {
			showAlert("AI Unavailable", e.getMessage());
			return;
		}

		// Start with the saved terms, then the new suggestions, without duplicates
		Set<String> all = new LinkedHashSet<>(lesson.getSearchTermList());
		all.addAll(suggested);

		TextArea termsArea = new TextArea(String.join(", ", all));
		termsArea.setWrapText(true);
		termsArea.setPrefRowCount(6);

		VBox content = new VBox(8,
				new Label("Lesson: " + lesson.getTitle()),
				new Label("Suggested by " + ai.getName() + ": " + suggested.size() + " new term(s)."),
				new Label("Edit the comma-separated search terms, then press Save:"),
				termsArea);
		content.setPrefWidth(560);

		Dialog<ButtonType> dialog = newDialog("AI: Build Search Terms",
				"Search terms for lesson ID " + lesson.getId());
		dialog.getDialogPane().setContent(content);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isEmpty() || result.get() != SAVE) {
			return;
		}

		String error = theDatabase.updateSearchTerms(lesson.getId(), termsArea.getText(),
				curatorName(), LessonsLearned.ROLE_CURATOR);
		finish(error, "Search terms saved.");
	}

	// ----- Epic: AI-assisted editing and refining -----

	/**********
	 * <p> Method: doRefineLesson() </p>
	 *
	 * <p> Description: Asks the AI tool to refine the selected lesson's title and description.
	 * The dialog shows the original text, the editable suggestion, the list of changes the AI
	 * made, and its advice.  Saving updates the lesson as the Curator (locks protect the lesson
	 * from its Contributor, not from the Curator who owns them). </p>
	 */
	protected static void doRefineLesson() {
		LessonsLearned lesson = getSingleSelectedLesson();
		if (lesson == null) {
			return;
		}

		RefinementSuggestion s;
		try {
			s = ai.refineLesson(lesson);
		} catch (IllegalStateException e) {
			showAlert("AI Unavailable", e.getMessage());
			return;
		}

		TextField titleField = new TextField(s.getTitle());
		TextArea descriptionArea = new TextArea(s.getDescription());
		descriptionArea.setWrapText(true);
		descriptionArea.setPrefRowCount(5);

		TextArea original = new TextArea("Title: " + lesson.getTitle() + "\n\nDescription: "
				+ lesson.getDescription());
		original.setEditable(false);
		original.setWrapText(true);
		original.setPrefRowCount(4);

		StringBuilder notes = new StringBuilder();
		notes.append(s.hasChanges() ? "Changes made:\n" : "No automatic changes were needed.\n");
		for (String c : s.getChanges()) {
			notes.append(" - ").append(c).append("\n");
		}
		if (!s.getAdvice().isEmpty()) {
			notes.append("Advice:\n");
			for (String a : s.getAdvice()) {
				notes.append(" - ").append(a).append("\n");
			}
		}
		TextArea notesArea = new TextArea(notes.toString().trim());
		notesArea.setEditable(false);
		notesArea.setWrapText(true);
		notesArea.setPrefRowCount(5);

		VBox content = new VBox(6,
				new Label("Original:"), original,
				new Label("Suggested by " + ai.getName() + " (you can edit it):"),
				new Label("Title"), titleField,
				new Label("Description"), descriptionArea,
				notesArea);
		content.setPrefWidth(600);

		Dialog<ButtonType> dialog = newDialog("AI: Edit and Refine Lesson",
				"Refine lesson ID " + lesson.getId());
		dialog.getDialogPane().setContent(content);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isEmpty() || result.get() != SAVE) {
			return;
		}

		String error = LessonsLearned.validateTitle(titleField.getText());
		if (error.isEmpty()) {
			error = LessonsLearned.validateDescription(descriptionArea.getText());
		}
		if (error.isEmpty()) {
			lesson.setTitle(titleField.getText());
			lesson.setDescription(descriptionArea.getText());
			error = theDatabase.updateLesson(lesson, curatorName(), LessonsLearned.ROLE_CURATOR);
		}
		finish(error, "Lesson details saved.");
	}

	// ----- Epic: merge time and effort data into statistics -----

	/**********
	 * <p> Method: doMergeTimeAndEffort() </p>
	 *
	 * <p> Description: Merges the time and effort data of the two or more selected lessons.
	 * The Curator first sees a preview of the statistics and chooses whether the Contributors
	 * may see them, then saves.  The statistics are stored on every merged lesson. </p>
	 */
	protected static void doMergeTimeAndEffort() {
		List<Integer> ids = ViewCuratorHome.getSelectedIds();
		if (ids.size() < EffortStatistics.MIN_LESSONS_TO_MERGE) {
			showAlert("Selection Error", "Select at least " + EffortStatistics.MIN_LESSONS_TO_MERGE
					+ " lessons to merge (hold Ctrl or Shift while clicking).");
			return;
		}

		List<LessonsLearned> lessons = new ArrayList<>();
		for (int id : ids) {
			lessons.add(theDatabase.getLesson(id));
		}
		String error = EffortStatistics.validateMerge(lessons);
		if (!error.isEmpty()) { showAlert("Merge Error", error); return; }

		EffortStatistics preview = EffortStatistics.merge(lessons);
		TextArea previewArea = new TextArea(preview.toDetailedString());
		previewArea.setEditable(false);
		previewArea.setWrapText(true);
		previewArea.setPrefRowCount(9);

		CheckBox visible = new CheckBox("Make these statistics visible to the Contributors");

		VBox content = new VBox(8, previewArea, visible);
		content.setPrefWidth(560);

		Dialog<ButtonType> dialog = newDialog("Merge Time and Effort",
				"Merge " + ids.size() + " lessons into statistics");
		dialog.getDialogPane().setContent(content);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isEmpty() || result.get() != SAVE) {
			return;
		}

		error = theDatabase.mergeEffortStatistics(ids, visible.isSelected(), curatorName(),
				LessonsLearned.ROLE_CURATOR);
		finish(error, "Merged statistics saved on lessons " + preview.getSourceIds() + " ("
				+ (visible.isSelected() ? "visible to" : "hidden from") + " the Contributors).");
	}

	// ----- Epic: statistics visible or not to the Contributor -----

	/**********
	 * <p> Method: doToggleStatisticsVisibility() </p>
	 *
	 * <p> Description: For each selected lesson that has merged statistics, asks whether its
	 * Contributor may see them, and saves the choice. </p>
	 */
	protected static void doToggleStatisticsVisibility() {
		List<Integer> ids = ViewCuratorHome.getSelectedIds();
		if (ids.isEmpty()) { showAlert("Selection Error", "Please select a lesson first."); return; }

		List<LessonsLearned> withStats = new ArrayList<>();
		for (int id : ids) {
			LessonsLearned l = theDatabase.getLesson(id);
			if (l != null && l.hasEffortStatistics()) {
				withStats.add(l);
			}
		}
		if (withStats.isEmpty()) {
			showAlert("No Statistics", "None of the selected lessons has merged statistics yet. "
					+ "Use \"Merge Time and Effort\" first.");
			return;
		}

		// Start the box in the opposite state of the first lesson, since that is the usual change
		CheckBox visible = new CheckBox("Visible to the Contributor");
		visible.setSelected(!withStats.get(0).isStatisticsVisible());

		StringBuilder list = new StringBuilder();
		for (LessonsLearned l : withStats) {
			list.append("ID ").append(l.getId()).append(": ").append(l.getTitle()).append(" (now ")
					.append(l.isStatisticsVisible() ? "visible" : "hidden").append(")\n");
		}

		VBox content = new VBox(8, new Label(list.toString().trim()), visible);
		Dialog<ButtonType> dialog = newDialog("Show/Hide Statistics",
				"Statistics visibility for " + withStats.size() + " lesson(s)");
		dialog.getDialogPane().setContent(content);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isEmpty() || result.get() != SAVE) {
			return;
		}

		String error = "";
		for (LessonsLearned l : withStats) {
			error = theDatabase.setStatisticsVisible(l.getId(), visible.isSelected(), curatorName(),
					LessonsLearned.ROLE_CURATOR);
			if (!error.isEmpty()) {
				break;
			}
		}
		finish(error, "Statistics are now " + (visible.isSelected() ? "visible to" : "hidden from")
				+ " the Contributor.");
	}

	// ----- Epic: lock entire lessons or specific fields -----

	/**********
	 * <p> Method: doLockLesson() </p>
	 *
	 * <p> Description: Shows the current locks of the selected lesson and lets the Curator lock
	 * the entire lesson or choose specific fields.  A locked field cannot be changed by the
	 * Contributor, and a lesson with any lock cannot be deleted by the Contributor.  Clearing
	 * every box unlocks the lesson. </p>
	 */
	protected static void doLockLesson() {
		LessonsLearned lesson = getSingleSelectedLesson();
		if (lesson == null) {
			return;
		}

		CheckBox entire = new CheckBox("Lock the entire lesson (no edits, no new experience, no delete)");
		entire.setSelected(lesson.isLessonLocked());

		GridPane fields = new GridPane();
		fields.setHgap(16);
		fields.setVgap(6);
		List<CheckBox> fieldBoxes = new ArrayList<>();
		int column = 0;
		for (String f : LessonsLearned.LOCKABLE_FIELDS) {
			CheckBox box = new CheckBox(f);
			box.setSelected(lesson.getLockedFields().isEmpty() ? false
					: java.util.Arrays.asList(lesson.getLockedFields().split(",")).contains(f));
			fieldBoxes.add(box);
			fields.add(box, column++, 0);
		}
		// Field boxes do not matter while the whole lesson is locked, so grey them out
		fields.disableProperty().bind(entire.selectedProperty());

		VBox content = new VBox(10,
				new Label("Lesson: " + lesson.getTitle()),
				new Label("Current locks: " + lesson.describeLocks()),
				entire,
				new Label("Or lock only these fields (any lock also prevents deletion):"),
				fields);
		content.setPrefWidth(560);

		Dialog<ButtonType> dialog = newDialog("Lock Lesson / Fields",
				"Locks for lesson ID " + lesson.getId());
		dialog.getDialogPane().setContent(content);

		Optional<ButtonType> result = dialog.showAndWait();
		if (result.isEmpty() || result.get() != SAVE) {
			return;
		}

		List<String> chosen = new ArrayList<>();
		for (CheckBox box : fieldBoxes) {
			if (box.isSelected()) {
				chosen.add(box.getText());
			}
		}

		String error = theDatabase.setLessonLocks(lesson.getId(), entire.isSelected(),
				String.join(",", chosen), curatorName(), LessonsLearned.ROLE_CURATOR);
		String state = entire.isSelected() ? "The entire lesson is locked."
				: chosen.isEmpty() ? "The lesson is unlocked." : "Locked fields: " + String.join(", ", chosen) + ".";
		finish(error, state);
	}

	// ----- Account, logout, quit -----

	/** Opens the User Update page for the Curator's own account. */
	protected static void performUpdate() {
		guiUserUpdate.ViewUserUpdate.displayUserUpdate(ViewCuratorHome.theStage, ViewCuratorHome.theUser);
	}

	/** Logs out and returns to the login page. */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewCuratorHome.theStage);
	}

	/** Ends the application. */
	protected static void performQuit() {
		System.exit(0);
	}

	// ----- Helpers -----

	/**
	 * Returns the one selected lesson, or tells the Curator why there is none.  Actions that
	 * work on a single lesson use this, so selecting several lessons does not apply a change to
	 * the wrong one.
	 *
	 * @return the selected lesson, or null if not exactly one lesson is selected
	 */
	private static LessonsLearned getSingleSelectedLesson() {
		List<Integer> ids = ViewCuratorHome.getSelectedIds();
		if (ids.isEmpty()) {
			showAlert("Selection Error", "Please select a lesson from the list first.");
			return null;
		}
		if (ids.size() > 1) {
			showAlert("Selection Error", "This action works on one lesson at a time. "
					+ "Please select only one lesson.");
			return null;
		}
		LessonsLearned lesson = theDatabase.getLesson(ids.get(0));
		if (lesson == null) {
			showAlert("Error", "That lesson no longer exists.");
		}
		return lesson;
	}

	/**
	 * Gets the logged-in Curator's username, passed to the Database as the acting user.
	 *
	 * @return the Curator's username
	 */
	private static String curatorName() { return ViewCuratorHome.theUser.getUserName(); }

	/**
	 * Creates a dialog with Save and Cancel buttons.
	 *
	 * @param title		the window title
	 * @param header	the heading shown at the top of the dialog
	 *
	 * @return the dialog, ready for its content to be added
	 */
	private static Dialog<ButtonType> newDialog(String title, String header) {
		Dialog<ButtonType> dialog = new Dialog<>();
		dialog.setTitle(title);
		dialog.setHeaderText(header);
		dialog.getDialogPane().getButtonTypes().addAll(SAVE, ButtonType.CANCEL);
		if (ViewCuratorHome.theStage != null) {
			dialog.initOwner(ViewCuratorHome.theStage);
		}
		return dialog;
	}

	/**
	 * Shows the Database's error, or the success message and refreshes the list.
	 *
	 * @param error		the Database's result; "" means success
	 * @param success	the message shown on success
	 */
	private static void finish(String error, String success) {
		if (!error.isEmpty()) {
			showAlert("Error", error);
		} else {
			showAlert("Success", success);
			ViewCuratorHome.refreshLessonList();
		}
	}

	/**
	 * Shows an information alert and waits for the Curator to close it.
	 *
	 * @param title		the window title
	 * @param message	the message to show
	 */
	private static void showAlert(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}
}
