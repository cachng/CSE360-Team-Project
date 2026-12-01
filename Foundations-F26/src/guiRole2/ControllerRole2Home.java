package guiRole2;


/*******
 * <p> Title: ControllerRole2Home Class. (Viewer / Staff Reviewer Controller) </p>
 * 
 * <p> Description: The JavaFX Controller for the Viewer / Reviewer role (Role 2 / Role 3). 
 * Following the Foundations MVC pattern, this Controller just supplies methods like the account update methods
 * including performUpdate, performLogout and performQuit. In addition, it also includes the performSearch
 * method to enable a more specific overview of the lessons learned. </p>
 * 
 * @author Thomas Dunham (Project Team 37)
 *
 * @version 1.00	2026-11-18 Initial version for the TP3 Viewer role
 */

public class ControllerRole2Home {
	
	/*-*******************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	 */

	/**
	 * Default constructor is not used.
	 */
	public ControllerRole2Home() {
	}

	/**********
	 * <p> Method: performUpdate() </p>
	 * 
	 * <p> Description: This method directs the user to the User Update Page so the user can change
	 * the user account attributes. </p>
	 * 
	 */
	protected static void performUpdate () {
		guiUserUpdate.ViewUserUpdate.displayUserUpdate(ViewRole2Home.theStage, ViewRole2Home.theUser);
	}
	
	/**********
	 * <p> Method: performSearch() </p>
	 * 
	 * <p> Description: This method brings up a more specific subgroup of the lessons
	 * learned in accordance with a given keyword.  An empty query shows every lesson
	 * again. </p>
	 *
	 * @param query	the text typed into the search box
	 */
	protected static void performSearch(String query) {
		if(query.equals("")){
			ViewRole2Home.refreshLessonList();
		}
		else {
			ViewRole2Home.refreshLessonSearch(query);
		}
	}

	/**********
	 * <p> Method: performCoachingPrompts() </p>
	 *
	 * <p> Description: TP3 S1-S6.  Open the staff Coaching Prompts page.  Return comes back
	 * here.</p>
	 */
	protected static void performCoachingPrompts() {
		guiCoachingPrompts.ViewCoachingPrompts.displayCoachingPrompts(ViewRole2Home.theStage,
				ViewRole2Home.theUser);
	}

	/**********
	 * <p> Method: performParticipation() </p>
	 *
	 * <p> Description: TP3 S8, S9.  Open the staff Participation page.  Return comes back
	 * here.</p>
	 */
	protected static void performParticipation() {
		guiParticipation.ViewParticipation.displayParticipation(ViewRole2Home.theStage,
				ViewRole2Home.theUser);
	}

	/**********
	 * <p> Method: performLogout() </p>
	 * 
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 * 
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewRole2Home.theStage);
	}
	
	/**********
	 * <p> Method: performQuit() </p>
	 * 
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 * 
	 */	
	protected static void performQuit() {
		System.exit(0);
	}
}
