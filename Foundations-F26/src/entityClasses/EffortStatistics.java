package entityClasses;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*******
 * <p> Title: EffortStatistics Class. </p>
 *
 * <p> Description: Holds the statistically useful time and effort information that a Curator
 * produces by merging the experience data of two or more lessons learned (TP4 Curator epic:
 * "merge time and effort data from two or more lessons-learned instances into a statistically
 * useful form").  A single lesson only records one attempt (its hours spent and effort notes),
 * which says little about how long the lesson usually takes.  Merging several attempts gives
 * the count, mean, median, minimum, maximum, and standard deviation of the hours, plus the
 * combined effort notes, so future users can plan with a realistic range. </p>
 *
 * <p> The object is immutable: it is built once by {@link #merge(List)} (or, when loading from
 * the database, by the full constructor) and never changed, so stored statistics always match
 * the lessons they were computed from. </p>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00	2026-11-28 Initial version for the TP4 Curator epics
 */
public class EffortStatistics {

	/** The fewest lessons with experience information that may be merged. */
	public static final int MIN_LESSONS_TO_MERGE = 2;

	/** Longest combined effort summary kept, so it fits in its database column. */
	public static final int SUMMARY_MAX = 2000;

	/** Number of experience records (lessons) the statistics were computed from. */
	private final int count;

	/** Average hours spent. */
	private final double meanHours;

	/** Middle value of the hours spent; less affected by one unusually long attempt. */
	private final double medianHours;

	/** Fewest hours spent by any merged attempt. */
	private final double minHours;

	/** Most hours spent by any merged attempt. */
	private final double maxHours;

	/** Sample standard deviation of the hours (0 when every attempt took the same time). */
	private final double stdDevHours;

	/** Comma-separated ids of the lessons that were merged, e.g. "3,7,9". */
	private final String sourceIds;

	/** The merged effort notes, one line per source lesson. */
	private final String effortSummary;

	/**
	 * <p> Constructor: EffortStatistics(...) </p>
	 *
	 * <p> Description: Creates statistics from values that were already computed, for example
	 * when the Database class loads stored statistics.  New statistics should be made with
	 * {@link #merge(List)} instead. </p>
	 *
	 * @param count			number of merged attempts
	 * @param meanHours		average hours
	 * @param medianHours	median hours
	 * @param minHours		minimum hours
	 * @param maxHours		maximum hours
	 * @param stdDevHours	sample standard deviation of the hours
	 * @param sourceIds		comma-separated ids of the merged lessons
	 * @param effortSummary	the merged effort notes
	 */
	public EffortStatistics(int count, double meanHours, double medianHours, double minHours,
			double maxHours, double stdDevHours, String sourceIds, String effortSummary) {
		this.count = count;
		this.meanHours = meanHours;
		this.medianHours = medianHours;
		this.minHours = minHours;
		this.maxHours = maxHours;
		this.stdDevHours = stdDevHours;
		this.sourceIds = sourceIds == null ? "" : sourceIds;
		this.effortSummary = effortSummary == null ? "" : effortSummary;
	}

	/**
	 * <p> Method: validateMerge(List&lt;LessonsLearned&gt; lessons) </p>
	 *
	 * <p> Description: Checks that a set of lessons can be merged: there must be at least
	 * MIN_LESSONS_TO_MERGE distinct lessons and every one of them must have experience
	 * information (hours spent greater than 0), because a lesson with no recorded time would
	 * pull the average down and make the statistics misleading. </p>
	 *
	 * @param lessons	the lessons the Curator selected
	 *
	 * @return "" if they can be merged, otherwise a helpful error message
	 */
	public static String validateMerge(List<LessonsLearned> lessons) {
		if (lessons == null || lessons.size() < MIN_LESSONS_TO_MERGE) {
			return "Select at least " + MIN_LESSONS_TO_MERGE + " lessons to merge.";
		}
		List<Integer> seen = new ArrayList<>();
		for (LessonsLearned l : lessons) {
			if (l == null) {
				return "One of the selected lessons no longer exists.";
			}
			if (seen.contains(l.getId())) {
				return "Lesson ID " + l.getId() + " was selected more than once.";
			}
			seen.add(l.getId());
			if (!l.hasExperience()) {
				return "Lesson ID " + l.getId() + " has no time and effort information to merge. "
						+ "The Contributor must add experience information first.";
			}
		}
		return "";
	}

	/**
	 * <p> Method: merge(List&lt;LessonsLearned&gt; lessons) </p>
	 *
	 * <p> Description: Combines the hours spent and effort notes of the given lessons into one
	 * set of statistics.  The standard deviation is the sample standard deviation (dividing by
	 * n - 1), which is the usual choice when the attempts are a sample of all the times the
	 * lesson could be used. </p>
	 *
	 * @param lessons	two or more lessons, each with experience information
	 *
	 * @return the merged statistics
	 *
	 * @throws IllegalArgumentException	if {@link #validateMerge(List)} reports an error
	 */
	public static EffortStatistics merge(List<LessonsLearned> lessons) {
		String error = validateMerge(lessons);
		if (!error.isEmpty()) {
			throw new IllegalArgumentException(error);
		}

		List<Double> hours = new ArrayList<>();
		StringBuilder ids = new StringBuilder();
		StringBuilder summary = new StringBuilder();
		double sum = 0;
		for (LessonsLearned l : lessons) {
			hours.add(l.getHoursSpent());
			sum += l.getHoursSpent();
			if (ids.length() > 0) {
				ids.append(",");
			}
			ids.append(l.getId());
			if (summary.length() > 0) {
				summary.append("\n");
			}
			summary.append("Lesson ").append(l.getId()).append(" (").append(format(l.getHoursSpent()))
					.append(" h): ").append(l.getEffortNotes());
		}

		int n = hours.size();
		double mean = sum / n;
		Collections.sort(hours);
		double median = (n % 2 == 1) ? hours.get(n / 2)
				: (hours.get(n / 2 - 1) + hours.get(n / 2)) / 2.0;
		double squares = 0;
		for (double h : hours) {
			squares += (h - mean) * (h - mean);
		}
		double stdDev = Math.sqrt(squares / (n - 1));

		String text = summary.toString();
		if (text.length() > SUMMARY_MAX) {
			text = text.substring(0, SUMMARY_MAX - 3) + "...";
		}

		return new EffortStatistics(n, round(mean), round(median), hours.get(0), hours.get(n - 1),
				round(stdDev), ids.toString(), text);
	}

	/**
	 * Returns number of merged attempts.
	 *
	 * @return number of merged attempts
	 */
	public int getCount() { return count; }

	/**
	 * Returns average hours spent.
	 *
	 * @return average hours spent
	 */
	public double getMeanHours() { return meanHours; }

	/**
	 * Returns median hours spent.
	 *
	 * @return median hours spent
	 */
	public double getMedianHours() { return medianHours; }

	/**
	 * Returns fewest hours spent.
	 *
	 * @return fewest hours spent
	 */
	public double getMinHours() { return minHours; }

	/**
	 * Returns most hours spent.
	 *
	 * @return most hours spent
	 */
	public double getMaxHours() { return maxHours; }

	/**
	 * Returns sample standard deviation of the hours.
	 *
	 * @return sample standard deviation of the hours
	 */
	public double getStdDevHours() { return stdDevHours; }

	/**
	 * Returns comma-separated ids of the merged lessons.
	 *
	 * @return comma-separated ids of the merged lessons
	 */
	public String getSourceIds() { return sourceIds; }

	/**
	 * Returns the merged effort notes.
	 *
	 * @return the merged effort notes
	 */
	public String getEffortSummary() { return effortSummary; }

	/**
	 * <p> Method: toShortString() </p>
	 *
	 * <p> Description: One-line summary used in lesson lists, e.g.
	 * "n=3, mean 4.5 h, median 4 h, range 2-7.5 h, sd 2.78 h". </p>
	 *
	 * @return the one-line summary
	 */
	public String toShortString() {
		return "n=" + count + ", mean " + format(meanHours) + " h, median " + format(medianHours)
				+ " h, range " + format(minHours) + "-" + format(maxHours) + " h, sd "
				+ format(stdDevHours) + " h";
	}

	/**
	 * <p> Method: toDetailedString() </p>
	 *
	 * <p> Description: Multi-line summary used in the details panels, including which lessons
	 * were merged and their effort notes. </p>
	 *
	 * @return the detailed summary
	 */
	public String toDetailedString() {
		return "Merged from lessons: " + sourceIds + "\n"
				+ "Attempts: " + count + "\n"
				+ "Mean hours: " + format(meanHours) + "\n"
				+ "Median hours: " + format(medianHours) + "\n"
				+ "Range: " + format(minHours) + " - " + format(maxHours) + " h\n"
				+ "Standard deviation: " + format(stdDevHours) + " h\n"
				+ "Effort notes:\n" + effortSummary;
	}

	/**
	 * Rounds to two decimal places so stored and displayed values stay readable.
	 *
	 * @param v	the value to round
	 *
	 * @return the rounded value
	 */
	private static double round(double v) { return Math.round(v * 100.0) / 100.0; }

	/**
	 * Formats a number without a trailing ".0" for whole values.
	 *
	 * @param v	the value to format
	 *
	 * @return the formatted number
	 */
	private static String format(double v) {
		if (v == Math.rint(v)) {
			return String.valueOf((long) v);
		}
		return String.valueOf(round(v));
	}
}
