package staffAnalyticsTestbed;

/***
 * <p> Title: staffAnalytics Class </p>
 *
 * <p> Description: This is a basic, un-integrated class that shows an example
 *  of the logic behind how a proposed staff analytics page is supposed to work. </p>
 *
 * @author TomatoT1 (Team 37)
 *
 * @version 1.00	2026-11-17 Initial version for the TP3 Staff analytics epic
 */

public class staffAnalytics{

	/** How many lessons learned were added in each of the six categories (index 0 to 5). */
	private int[] counts;
	
	/***
	 * <p> Title: staffAnalytics Constructor </p>
	 *
	 * <p> Description: This starts the basic memory that
	 * remembers how many of each of category of lessonsLearned
	 * were put onto the system. </p>
	 * 
	 */
	
	public staffAnalytics(){
		// used for tracking how many lessonsLearned there are among 6 enumerated categories
		counts = new int[6];
		// assures that the list starts at a known state
		for(int i = 0; i < 6; i++) {
			counts[i] = 0;
		}
	}
	
	/***
	 * <p> Title: learnLessonInCat Method </p>
	 *
	 * <p> Description: This increments the counter associated with
	 * the integer inputed. For any number not within the range of 0 to 5
	 * will be interpreted as its divide-ability by 6. </p>
	 *
	 * <p> Note: this works for any number 0 or greater (for example, 7 counts as category
	 * 1).  A negative number causes an ArrayIndexOutOfBoundsException, because in Java the
	 * remainder of a negative number is negative (for example, -1 % 6 is -1). </p>
	 *
	 * @param c	the category index, 0 to 5 (larger numbers wrap around)
	 */
	
	public void learnLessonInCat(int c){
		// % 6 is there to make sure the method can handle any integer in accordance with its remainder /6
		counts[(c % 6)]++;
	}
	
	/***
	 * <p> Title: currentAnalysis Method </p>
	 *
	 * <p> Description: Sends a string to explain the state of
	 * the counts in each category. </p>
	 *
	 * @return one line per category, numbered 1 to 6, for example
	 * "Category 1 has 0 lessonsLearned"
	 */
	
	public String currentAnalysis() {
		String out = "";
		for(int i = 0; i < 6; i++){
			out += "Category " + (i+1) + " has " + counts[i] + " lessonsLearned\n";
		}
		return out;
	}
	
}