package entityClasses;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/*******
 * <p> Title: EngagementReport Class. </p>
 *
 * <p> Description: TP3 user story S9, "Spot modules/lessons with no engagement".  A module is
 * flagged when none of its lessons changed in the last WINDOW_DAYS days, and a lesson is
 * flagged when it has not changed in that time.  Staff can mark a flagged item reviewed; it
 * stays on the list with "[Reviewed]" after it.</p>
 *
 * <p> Copyright: Sean Anderson © 2026 </p>
 *
 * @author Sean Anderson (Team 37)
 *
 * @version 1.00		2026-11-29 TP3 S9
 */
public class EngagementReport {

	/** Creates an empty report; build() and refused() make the reports the page uses. */
	public EngagementReport() {
	}

	/** How far back activity counts, in days. */
	public static final int WINDOW_DAYS = 30;

	/** What the page shows when nothing is flagged. */
	public static final String ALL_ACTIVE = "Every module has activity.";

	/** The message a user who is not staff gets instead of the report. */
	public static final String STAFF_ONLY = "Only staff can view modules and lessons with no engagement.";

	/** What a flagged item is. */
	public enum Kind {
		/** A course module with no recent activity in any of its lessons. */
		MODULE,
		/** A lesson that has not changed recently. */
		LESSON
	}

	/*******
	 * <p> Title: Item Class. </p>
	 *
	 * <p> Description: One flagged module or lesson.</p>
	 */
	public static class Item {
		/** MODULE or LESSON. */
		private Kind kind;
		/** The module number, or the lesson id. */
		private int number;
		/** The name shown for the item, for example "Module 4". */
		private String label;
		/** The newest activity, or null if there never was any. */
		private LocalDateTime lastActivity;
		/** True if staff have marked this item reviewed. */
		private boolean reviewed;

		/**
		 * Creates one flagged item.
		 *
		 * @param kind is MODULE or LESSON
		 * @param number is the module number or lesson id
		 * @param label is the name shown for the item
		 * @param lastActivity is the newest activity, or null if there never was any
		 * @param reviewed is true if staff have marked the item reviewed
		 */
		Item(Kind kind, int number, String label, LocalDateTime lastActivity, boolean reviewed) {
			this.kind = kind;
			this.number = number;
			this.label = label;
			this.lastActivity = lastActivity;
			this.reviewed = reviewed;
		}

		/**
		 * Returns MODULE or LESSON.
		 *
		 * @return MODULE or LESSON
		 */
		public Kind getKind() { return kind; }

		/**
		 * Returns the module number, or the lesson id.
		 *
		 * @return the module number, or the lesson id
		 */
		public int getNumber() { return number; }

		/**
		 * Returns the name shown for the item, for example "Module 4".
		 *
		 * @return the name shown for the item, for example "Module 4"
		 */
		public String getLabel() { return label; }

		/**
		 * Returns the newest activity, or null if there never was any.
		 *
		 * @return the newest activity, or null if there never was any
		 */
		public LocalDateTime getLastActivity() { return lastActivity; }

		/**
		 * Returns true if staff have marked this item reviewed.
		 *
		 * @return true if staff have marked this item reviewed
		 */
		public boolean isReviewed() { return reviewed; }

		/**
		 * Returns one line for the page.
		 *
		 * @return one line for the page
		 */
		@Override
		public String toString() {
			String line = label + " - ";
			if (lastActivity == null) line += "no activity ever";
			else line += "last activity " + lastActivity.toLocalDate();
			if (reviewed) line += "  [Reviewed]";
			return line;
		}
	}

	/** The flagged items: modules first, then lessons. */
	private List<Item> items = new ArrayList<>();

	/** "" when the report could be built, else the message to show. */
	private String error = "";

	/**
	 * The report a user who may not see it gets.
	 *
	 * @param error is the message to show
	 * @return an empty report carrying the error
	 */
	public static EngagementReport refused(String error) {
		EngagementReport report = new EngagementReport();
		report.error = error;
		return report;
	}

	/**
	 * Builds the key a reviewed mark is stored under.
	 *
	 * @param kind is MODULE or LESSON
	 * @param number is the module number or lesson id
	 * @return the key a reviewed mark is stored under, for example "MODULE:4"
	 */
	public static String keyOf(Kind kind, int number) {
		return kind + ":" + number;
	}

	/*******
	 * <p> Method: EngagementReport build(LessonsLearnedList lessons, Set&lt;String&gt; reviewed, LocalDateTime now) </p>
	 *
	 * <p> Description: Flag every module from MODULE_MIN to MODULE_MAX with no activity in the
	 * window, then every lesson with none.</p>
	 *
	 * @param lessons is every lesson that could be read
	 * @param reviewed is the keys (see keyOf) of the items staff marked reviewed
	 * @param now is the current time (a parameter so the tests can choose it)
	 *
	 * @return the flagged items
	 */
	public static EngagementReport build(LessonsLearnedList lessons, Set<String> reviewed,
			LocalDateTime now) {
		EngagementReport report = new EngagementReport();
		LocalDateTime cutoff = now.minusDays(WINDOW_DAYS);

		for (int m = LessonsLearned.MODULE_MIN; m <= LessonsLearned.MODULE_MAX; m++) {
			LocalDateTime newest = null;
			for (LessonsLearned lesson : lessons.getAll()) {
				if (lesson.getModule() == m) {
					LocalDateTime changed = parseDate(lesson.getDateUpdated());
					if (changed != null && (newest == null || changed.isAfter(newest))) {
						newest = changed;
					}
				}
			}
			if (!isActive(newest, cutoff, now)) {
				boolean done = reviewed.contains(keyOf(Kind.MODULE, m));
				report.items.add(new Item(Kind.MODULE, m, "Module " + m, newest, done));
			}
		}

		for (LessonsLearned lesson : lessons.getAll()) {
			LocalDateTime changed = parseDate(lesson.getDateUpdated());
			if (!isActive(changed, cutoff, now)) {
				String label = "Lesson " + lesson.getId() + " \"" + lesson.getTitle() + "\" (module "
						+ lesson.getModule() + ", by " + lesson.getAuthor() + ")";
				boolean done = reviewed.contains(keyOf(Kind.LESSON, lesson.getId()));
				report.items.add(new Item(Kind.LESSON, lesson.getId(), label, changed, done));
			}
		}
		return report;
	}

	/**
	 * Decides whether a time is inside the activity window.  Activity exactly WINDOW_DAYS ago
	 * still counts; a time in the future does not.
	 *
	 * @param when is the time to check, or null for no activity
	 * @param cutoff is the start of the window
	 * @param now is the current time
	 * @return true if the time is inside the window
	 */
	private static boolean isActive(LocalDateTime when, LocalDateTime cutoff, LocalDateTime now) {
		return when != null && !when.isBefore(cutoff) && !when.isAfter(now);
	}

	/**
	 * Returns "" when the report could be built, else the message to show.
	 *
	 * @return "" when the report could be built, else the message to show
	 */
	public String getError() { return error; }

	/**
	 * Returns every flagged item.
	 *
	 * @return every flagged item
	 */
	public List<Item> getItems() { return items; }

	/**
	 * Returns true if nothing is flagged.
	 *
	 * @return true if nothing is flagged
	 */
	public boolean isEmpty() { return items.isEmpty(); }

	/**
	 * Finds one flagged item.
	 *
	 * @param kind is MODULE or LESSON
	 * @param number is the module number or lesson id
	 * @return the flagged item, or null if that module or lesson is not flagged
	 */
	public Item find(Kind kind, int number) {
		for (Item item : items) {
			if (item.kind == kind && item.number == number) return item;
		}
		return null;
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
