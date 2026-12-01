package entityClasses;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*******
 * <p> Title: ParticipationReport Class. </p>
 *
 * <p> Description: TP3 user story S8, "Assess per-contributor participation".  One row per
 * contributor showing their activity count (lessons written plus experiences recorded), how
 * many different modules their lessons are in, the hours they logged, and the last time one of
 * their lessons changed.</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S8
 */
public class ParticipationReport {

	/** Creates an empty report; build() and refused() make the reports the page uses. */
	public ParticipationReport() {
	}

	/** The message a user who is not staff gets instead of the report. */
	public static final String STAFF_ONLY = "Only staff can view the participation report.";

	/** The columns the report can be sorted by. */
	public enum Column {
		/** The contributor's username. */
		CONTRIBUTOR,
		/** Lessons written plus experiences recorded. */
		ACTIVITY,
		/** The number of different modules the contributor's lessons are in. */
		MODULES,
		/** The hours logged. */
		HOURS,
		/** When one of the contributor's lessons last changed. */
		LAST_ACTIVE
	}

	/*******
	 * <p> Title: Row Class. </p>
	 *
	 * <p> Description: One contributor's line in the report.</p>
	 */
	public static class Row {
		/** The contributor's username. */
		private String contributor;
		/** Lessons written plus experiences recorded. */
		private int activityCount = 0;
		/** The different modules the contributor's lessons are in. */
		private List<Integer> modules = new ArrayList<>();
		/** The total hours logged in the contributor's experiences. */
		private double hoursLogged = 0;
		/** When one of the contributor's lessons last changed, or null if never. */
		private LocalDateTime lastActive = null;
		/** How many of the contributor's lessons the database could not read. */
		private int unreadableRecords = 0;

		/**
		 * Creates an empty row for one contributor.
		 *
		 * @param contributor is the contributor's username
		 */
		Row(String contributor) {
			this.contributor = contributor;
		}

		/**
		 * Returns the contributor's username.
		 *
		 * @return the contributor's username
		 */
		public String getContributor() { return contributor; }

		/**
		 * Returns lessons written plus experiences recorded.
		 *
		 * @return lessons written plus experiences recorded
		 */
		public int getActivityCount() { return activityCount; }

		/**
		 * Returns the number of different modules the contributor's lessons are in.
		 *
		 * @return the number of different modules the contributor's lessons are in
		 */
		public int getModulesTouched() { return modules.size(); }

		/**
		 * Returns the hours logged, rounded to one decimal.
		 *
		 * @return the hours logged, rounded to one decimal
		 */
		public double getHoursLogged() { return Math.round(hoursLogged * 10) / 10.0; }

		/**
		 * Returns when one of the contributor's lessons last changed, or null if never.
		 *
		 * @return when one of the contributor's lessons last changed, or null if never
		 */
		public LocalDateTime getLastActive() { return lastActive; }

		/**
		 * Returns the hours as shown on the page, for example "3.5".
		 *
		 * @return the hours as shown on the page, for example "3.5"
		 */
		public String hoursText() { return String.format("%.1f", getHoursLogged()); }

		/**
		 * Returns the last active date as shown on the page, or "Never".
		 *
		 * @return the last active date as shown on the page, or "Never"
		 */
		public String lastActiveText() {
			if (lastActive == null) return "Never";
			return lastActive.toLocalDate().toString();
		}

		/**
		 * Returns "" or a note such as "1 record unavailable".
		 *
		 * @return "" or a note such as "1 record unavailable"
		 */
		public String noteText() {
			if (unreadableRecords == 0) return "";
			if (unreadableRecords == 1) return "1 record unavailable";
			return unreadableRecords + " records unavailable";
		}

		/**
		 * Returns the row as one line of the page.
		 *
		 * @return the row as one line of the page
		 */
		@Override
		public String toString() {
			return String.format("%-16s %8d %8d %8s   %-12s %s", contributor, activityCount,
					getModulesTouched(), hoursText(), lastActiveText(), noteText());
		}
	}

	/** The rows, one per contributor, in their current order. */
	private List<Row> rows = new ArrayList<>();

	/** "" when the report could be built, else the message to show. */
	private String error = "";

	/**
	 * The report a user who may not see it gets: no rows and an error message.
	 *
	 * @param error is the message to show
	 * @return an empty report carrying the error
	 */
	public static ParticipationReport refused(String error) {
		ParticipationReport report = new ParticipationReport();
		report.error = error;
		return report;
	}

	/*******
	 * <p> Method: ParticipationReport build(List&lt;String&gt; contributors, LessonsLearnedList lessons) </p>
	 *
	 * <p> Description: Build the report.  Every contributor gets one row, even with no lessons.
	 * Lessons the database could not read are not counted, but the author's row says how many
	 * there were.</p>
	 *
	 * @param contributors is every user with the Contributor role
	 * @param lessons is every lesson that could be read
	 *
	 * @return the report, sorted by last active, newest first
	 */
	public static ParticipationReport build(List<String> contributors, LessonsLearnedList lessons) {
		ParticipationReport report = new ParticipationReport();

		for (String name : contributors) {
			report.findOrAdd(name);
		}

		for (LessonsLearned lesson : lessons.getAll()) {
			Row row = report.findOrAdd(lesson.getAuthor());
			row.activityCount++;
			if (lesson.hasExperience()) {
				row.activityCount++;
				row.hoursLogged += lesson.getHoursSpent();
			}
			if (!row.modules.contains(lesson.getModule())) {
				row.modules.add(lesson.getModule());
			}
			LocalDateTime changed = parseDate(lesson.getDateUpdated());
			if (changed != null && (row.lastActive == null || changed.isAfter(row.lastActive))) {
				row.lastActive = changed;
			}
		}

		for (String author : lessons.getSkippedAuthors()) {
			if (!author.isEmpty()) {
				report.findOrAdd(author).unreadableRecords++;
			}
		}

		report.rows = report.sortedBy(Column.LAST_ACTIVE, false);
		return report;
	}

	/**
	 * Returns "" when the report could be built, else the message to show.
	 *
	 * @return "" when the report could be built, else the message to show
	 */
	public String getError() { return error; }

	/**
	 * Returns the rows in their current order.
	 *
	 * @return the rows in their current order
	 */
	public List<Row> getRows() { return rows; }

	/**
	 * Finds one contributor's row.
	 *
	 * @param contributor is a username
	 * @return that contributor's row, or null if there is none
	 */
	public Row rowFor(String contributor) {
		for (Row row : rows) {
			if (row.contributor.equals(contributor)) return row;
		}
		return null;
	}

	/**
	 * Finds a contributor's row, adding an empty one if there is none yet.
	 *
	 * @param contributor is a username
	 * @return that contributor's row
	 */
	private Row findOrAdd(String contributor) {
		Row row = rowFor(contributor);
		if (row == null) {
			row = new Row(contributor);
			rows.add(row);
		}
		return row;
	}

	/*******
	 * <p> Method: List&lt;Row&gt; sortedBy(Column column, boolean ascending) </p>
	 *
	 * <p> Description: A copy of the rows in a new order.  Sorting never adds or removes a row.
	 * Ties are put in name order so the result is the same every time.</p>
	 *
	 * @param column is the column to sort by
	 * @param ascending is true for smallest first, false for largest first
	 *
	 * @return a new list of the same rows
	 */
	public List<Row> sortedBy(Column column, boolean ascending) {
		List<Row> sorted = new ArrayList<>(rows);
		// Insertion sort: each row moves left past every row that should come after it.
		for (int i = 1; i < sorted.size(); i++) {
			Row current = sorted.get(i);
			int j = i - 1;
			while (j >= 0 && comesBefore(current, sorted.get(j), column, ascending)) {
				sorted.set(j + 1, sorted.get(j));
				j--;
			}
			sorted.set(j + 1, current);
		}
		return sorted;
	}

	/**
	 * Decides whether row a goes before row b when sorting.  Ties are put in name order.
	 *
	 * @param a is the first row
	 * @param b is the second row
	 * @param column is the column to sort by
	 * @param ascending is true for smallest first
	 * @return true if a goes before b
	 */
	private static boolean comesBefore(Row a, Row b, Column column, boolean ascending) {
		int result = compare(a, b, column);
		if (!ascending) result = -result;
		if (result == 0) result = a.contributor.compareToIgnoreCase(b.contributor);
		return result < 0;
	}

	/**
	 * Compare two rows by one column, smallest first.  "Never active" counts as the oldest.
	 *
	 * @param a is the first row
	 * @param b is the second row
	 * @param column is the column to compare
	 * @return a negative number if a comes first, 0 if they are equal, else a positive number
	 */
	public static int compare(Row a, Row b, Column column) {
		if (column == Column.ACTIVITY) return Integer.compare(a.activityCount, b.activityCount);
		if (column == Column.MODULES) return Integer.compare(a.getModulesTouched(), b.getModulesTouched());
		if (column == Column.HOURS) return Double.compare(a.getHoursLogged(), b.getHoursLogged());
		if (column == Column.LAST_ACTIVE) {
			if (a.lastActive == null && b.lastActive == null) return 0;
			if (a.lastActive == null) return -1;
			if (b.lastActive == null) return 1;
			return a.lastActive.compareTo(b.lastActive);
		}
		return a.contributor.compareToIgnoreCase(b.contributor);
	}

	/**
	 * Reads a stored date, treating a missing or damaged date as no date.
	 *
	 * @param date is the stored date in ISO format
	 * @return the date, or null if it cannot be read
	 */
	private static LocalDateTime parseDate(String date) {
		try {
			return LocalDateTime.parse(date);
		} catch (Exception e) {
			return null;
		}
	}
}
