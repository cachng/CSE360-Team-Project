package curatorAI;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*******
 * <p> Title: RefinementSuggestion Class. </p>
 *
 * <p> Description: What the AI tool suggests when a Curator asks it to edit and refine a
 * lesson: a suggested title and description, a list of the changes it made (so the Curator
 * can check each one), and advice about things it could not fix by itself, such as a
 * description that never says why the lesson matters. </p>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00	2026-11-28 Initial version for the TP4 Curator epics
 */
public class RefinementSuggestion {

	/** The suggested title. */
	private final String title;

	/** The suggested description. */
	private final String description;

	/** One line per change the AI made. */
	private final List<String> changes;

	/** One line per issue the Curator may want to fix by hand. */
	private final List<String> advice;

	/**
	 * <p> Constructor: RefinementSuggestion(...) </p>
	 *
	 * @param title			the suggested title
	 * @param description	the suggested description
	 * @param changes		the changes made
	 * @param advice		advice for the Curator
	 */
	public RefinementSuggestion(String title, String description, List<String> changes,
			List<String> advice) {
		this.title = title;
		this.description = description;
		this.changes = Collections.unmodifiableList(new ArrayList<>(changes));
		this.advice = Collections.unmodifiableList(new ArrayList<>(advice));
	}

	/**
	 * Returns the suggested title.
	 * 
	 * @return the suggested title
	 */
	public String getTitle() { return title; }

	/**
	 * Returns the suggested description.
	 * 
	 * @return the suggested description
	 */
	public String getDescription() { return description; }

	/**
	 * Returns the changes the AI made, one per line.
	 * 
	 * @return the changes the AI made, one per line
	 */
	public List<String> getChanges() { return changes; }

	/**
	 * Returns advice the Curator may want to act on.
	 * 
	 * @return advice the Curator may want to act on
	 */
	public List<String> getAdvice() { return advice; }

	/**
	 * <p> Method: hasChanges() </p>
	 * @return true if the AI changed the title or description
	 */
	public boolean hasChanges() { return !changes.isEmpty(); }
}
