package guiParticipation;

import java.time.LocalDateTime;
import java.util.List;

import database.Database;
import entityClasses.EngagementReport;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import entityClasses.ParticipationReport;
import entityClasses.ParticipationReport.Row;

/*******
 * <p> Title: ControllerParticipation Class. </p>
 *
 * <p> Description: The Controller for the staff Participation page (TP3 S8, S9).</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S8, S9
 */
public class ControllerParticipation {

	private static Database theDatabase = applicationMain.FoundationsMain.database;

	// The report on screen, kept so it can be sorted without reading the database again.
	private static ParticipationReport theReport;

	/**
	 * Default constructor is not used.
	 */
	public ControllerParticipation() {
	}

	/** Read both reports from the database and show them. */
	protected static void refresh() {
		theReport = theDatabase.getParticipationReport(ViewParticipation.theRole);
		showRows(theReport.getRows());
		if (theReport.getError().isEmpty()) {
			ViewParticipation.label_ReportNote.setText("Activity = lessons written + experiences "
					+ "recorded.  Hours = hours logged in experience information.");
		} else {
			ViewParticipation.label_ReportNote.setText(theReport.getError());
		}
		ViewParticipation.combo_SortBy.setValue(ParticipationReport.Column.LAST_ACTIVE);

		EngagementReport gaps = theDatabase.getEngagementReport(ViewParticipation.theRole,
				LocalDateTime.now());
		ViewParticipation.list_Gaps.getItems().clear();
		ViewParticipation.list_Gaps.getItems().addAll(gaps.getItems());
		if (!gaps.getError().isEmpty()) {
			ViewParticipation.label_GapsNote.setText(gaps.getError());
		} else if (gaps.isEmpty()) {
			ViewParticipation.label_GapsNote.setText(EngagementReport.ALL_ACTIVE);
		} else {
			ViewParticipation.label_GapsNote.setText(gaps.getItems().size() + " flagged.");
		}
	}

	private static void showRows(List<Row> rows) {
		ViewParticipation.list_Report.getItems().clear();
		for (Row row : rows) {
			ViewParticipation.list_Report.getItems().add(row.toString());
		}
	}

	/**
	 * S8: sort the report by the column chosen in the Sort by box.
	 *
	 * @param ascending is true for smallest first, false for largest first
	 */
	protected static void performSort(boolean ascending) {
		ParticipationReport.Column column = ViewParticipation.combo_SortBy.getValue();
		if (theReport == null || column == null) return;
		showRows(theReport.sortedBy(column, ascending));
	}

	/** S9: show what is in the chosen module, or the chosen lesson. */
	protected static void performOpen() {
		EngagementReport.Item item = ViewParticipation.list_Gaps.getSelectionModel().getSelectedItem();
		if (item == null) {
			show("Choose a module or lesson in the list first.");
			return;
		}
		String text = "";
		if (item.getKind() == EngagementReport.Kind.MODULE) {
			LessonsLearnedList lessons = theDatabase.getLessonsInModule(item.getNumber(),
					ViewParticipation.theRole);
			if (lessons.isEmpty()) text = "No lessons have been written for this module yet.";
			for (LessonsLearned l : lessons.getAll()) {
				text += "Lesson " + l.getId() + ": " + l.getTitle() + " (by " + l.getAuthor()
						+ ", last changed " + l.getDateUpdated() + ")\n";
			}
		} else {
			LessonsLearned l = theDatabase.getLesson(item.getNumber());
			if (l == null) {
				text = "This lesson can no longer be read.";
			} else {
				text = l.getTitle() + "\n\n" + l.getDescription() + "\n\nModule " + l.getModule()
						+ ", " + l.getCategory() + ", by " + l.getAuthor()
						+ "\nLast changed " + l.getDateUpdated();
			}
		}
		ViewParticipation.alertInfo.setHeaderText(item.getLabel());
		ViewParticipation.alertInfo.setContentText(text);
		ViewParticipation.alertInfo.showAndWait();
	}

	/** S9: mark the chosen module or lesson reviewed.  It stays on the list. */
	protected static void performMarkReviewed() {
		EngagementReport.Item item = ViewParticipation.list_Gaps.getSelectionModel().getSelectedItem();
		if (item == null) {
			show("Choose a module or lesson in the list first.");
			return;
		}
		String user = "";
		if (ViewParticipation.theUser != null) user = ViewParticipation.theUser.getUserName();
		String result = theDatabase.markReviewed(item.getKind(), item.getNumber(), user,
				ViewParticipation.theRole);
		if (!result.isEmpty()) {
			show(result);
			return;
		}
		refresh();
	}

	/** Go back to the Viewer &amp; Reviewer home page. */
	protected static void performReturn() {
		guiRole2.ViewRole2Home.displayRole2Home(ViewParticipation.theStage, ViewParticipation.theUser);
	}

	private static void show(String message) {
		ViewParticipation.alertInfo.setHeaderText(null);
		ViewParticipation.alertInfo.setContentText(message);
		ViewParticipation.alertInfo.showAndWait();
	}
}
