package guiCoachingPrompts;

import java.util.ArrayList;
import java.util.List;

import database.Database;
import entityClasses.CoachingPrompt;
import entityClasses.CoachingPromptList;
import javafx.scene.control.ButtonType;

/*******
 * <p> Title: ControllerCoachingPrompts Class. </p>
 *
 * <p> Description: The Controller for the staff Coaching Prompts page.  Each action reads the
 * form, asks ModelCoachingPrompts to do the work, and shows the result.</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S1-S6
 */
public class ControllerCoachingPrompts {

	/** The shared Database object created in FoundationsMain. */
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/** The prompts in the same order as the lines in the list, so a line number finds its prompt. */
	private static List<CoachingPrompt> shownPrompts = new ArrayList<>();

	/**
	 * Default constructor is not used.
	 */
	public ControllerCoachingPrompts() {
	}

	/**
	 * Gets the logged-in staff member's username, passed to the Model as the acting user.
	 *
	 * @return the username, or "" if no one is logged in
	 */
	private static String userName() {
		if (ViewCoachingPrompts.theUser == null) return "";
		return ViewCoachingPrompts.theUser.getUserName();
	}

	/**
	 * Finds the prompt for the line selected in the list.
	 *
	 * @return the selected prompt, or null if no line is selected
	 */
	private static CoachingPrompt selectedPrompt() {
		int index = ViewCoachingPrompts.list_Prompts.getSelectionModel().getSelectedIndex();
		if (index < 0 || index >= shownPrompts.size()) return null;
		return shownPrompts.get(index);
	}

	/** S6: reload the list and its notices from the database. */
	protected static void refreshList() {
		CoachingPromptList all = theDatabase.getAllPrompts();
		shownPrompts = all.getAll();
		ViewCoachingPrompts.list_Prompts.getItems().clear();
		for (CoachingPrompt p : shownPrompts) {
			ViewCoachingPrompts.list_Prompts.getItems().add(ModelCoachingPrompts.describe(p));
		}
		ViewCoachingPrompts.label_Notices.setText(String.join("   ", ModelCoachingPrompts.notices(all)));
	}

	/** S2: put the chosen prompt's stored values in the form. */
	protected static void loadIntoForm() {
		CoachingPrompt p = selectedPrompt();
		if (p == null) return;
		ViewCoachingPrompts.text_PromptText.setText(p.getText());
		ViewCoachingPrompts.combo_Field.setValue(p.getField());
		ViewCoachingPrompts.combo_Trigger.setValue(p.getTrigger());
		ViewCoachingPrompts.text_TriggerValue.setText(p.getTriggerValue());
	}

	/** Empty the form and the selection. */
	protected static void clearForm() {
		ViewCoachingPrompts.list_Prompts.getSelectionModel().clearSelection();
		ViewCoachingPrompts.text_PromptText.setText("");
		ViewCoachingPrompts.combo_Field.setValue(null);
		ViewCoachingPrompts.combo_Trigger.setValue(null);
		ViewCoachingPrompts.text_TriggerValue.setText("");
	}

	/** S1: create a prompt from the form. */
	protected static void performCreate() {
		String result = ModelCoachingPrompts.create(theDatabase,
				ViewCoachingPrompts.text_PromptText.getText(),
				ViewCoachingPrompts.combo_Field.getValue(),
				ViewCoachingPrompts.combo_Trigger.getValue(),
				ViewCoachingPrompts.text_TriggerValue.getText(), userName(), ViewCoachingPrompts.theRole);
		finish(result, "The prompt was created and is enabled.");
	}

	/** S2: save the form over the chosen prompt. */
	protected static void performSave() {
		CoachingPrompt p = selectedPrompt();
		if (p == null) {
			showError("Choose a prompt in the list to edit first.");
			return;
		}
		String result = ModelCoachingPrompts.edit(theDatabase, p.getId(),
				ViewCoachingPrompts.text_PromptText.getText(),
				ViewCoachingPrompts.combo_Field.getValue(),
				ViewCoachingPrompts.combo_Trigger.getValue(),
				ViewCoachingPrompts.text_TriggerValue.getText(), userName(), ViewCoachingPrompts.theRole);
		finish(result, "The prompt was saved.");
	}

	/** S3: turn the chosen prompt on or off. */
	protected static void performToggle() {
		CoachingPrompt p = selectedPrompt();
		if (p == null) {
			showError("Choose a prompt in the list first.");
			return;
		}
		String result = ModelCoachingPrompts.toggle(theDatabase, p.getId(), userName(),
				ViewCoachingPrompts.theRole);
		if (p.isEnabled()) finish(result, "The prompt is now disabled. Students will not see it.");
		else finish(result, "The prompt is now enabled.");
	}

	/** S4: delete the chosen prompt after staff confirm. */
	protected static void performDelete() {
		CoachingPrompt p = selectedPrompt();
		if (p == null) {
			showError("Choose a prompt in the list first.");
			return;
		}
		ViewCoachingPrompts.alertConfirmDelete.setContentText(p.getText());
		ViewCoachingPrompts.alertConfirmDelete.showAndWait();
		boolean confirmed = ViewCoachingPrompts.alertConfirmDelete.getResult() == ButtonType.OK;
		String result = ModelCoachingPrompts.delete(theDatabase, p.getId(), confirmed, userName(),
				ViewCoachingPrompts.theRole);
		if (result.equals(ModelCoachingPrompts.DELETE_CANCELLED)) return;
		finish(result, "The prompt was deleted.");
	}

	/** S5: show which prompts the sample draft would show. */
	protected static void performPreview() {
		List<String> lines = ModelCoachingPrompts.preview(theDatabase,
				ViewCoachingPrompts.text_SampleTitle.getText(),
				ViewCoachingPrompts.text_SampleDescription.getText(),
				ViewCoachingPrompts.text_SampleCategory.getText(),
				ViewCoachingPrompts.text_SampleModule.getText(), ViewCoachingPrompts.theRole);
		ViewCoachingPrompts.list_PreviewResult.getItems().clear();
		ViewCoachingPrompts.list_PreviewResult.getItems().addAll(lines);
	}

	/** Go back to the Viewer &amp; Reviewer home page. */
	protected static void performReturn() {
		guiRole2.ViewRole2Home.displayRole2Home(ViewCoachingPrompts.theStage,
				ViewCoachingPrompts.theUser);
	}

	/**
	 * Shows the Model's error, or refreshes the page and shows the success message.
	 *
	 * @param result is the Model's result; "" means success
	 * @param success is the message shown on success
	 */
	private static void finish(String result, String success) {
		if (!result.isEmpty()) {
			showError(result);
			return;
		}
		refreshList();
		clearForm();
		ViewCoachingPrompts.alertDone.setContentText(success);
		ViewCoachingPrompts.alertDone.showAndWait();
	}

	/**
	 * Shows an error message and waits for staff to close it.
	 *
	 * @param message is the message to show
	 */
	private static void showError(String message) {
		ViewCoachingPrompts.alertError.setContentText(message);
		ViewCoachingPrompts.alertError.showAndWait();
	}
}
