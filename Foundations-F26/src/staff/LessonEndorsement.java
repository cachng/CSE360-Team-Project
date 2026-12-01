package staff;

/*******
 * <p> Title: LessonEndorsement Class. </p>
 *
 * <p> Description: A simple class that stores information when a staff member (TA or
 * Instructor) reviews and endorses a student's lesson.  It tracks which lesson was reviewed,
 * whether it is currently endorsed, who endorsed it, their feedback notes, and the date it
 * was endorsed.  {@link StaffEndorsementService} creates and updates these records. </p>
 *
 * @author Samuel Joseph (Team 37)
 *
 * @version 1.00	2026-11-17 Initial version for the TP3 Staff endorsement epic
 */
public class LessonEndorsement {

	/** The id of the lesson this endorsement belongs to. */
	private int lessonId;

	/** True while the lesson is endorsed; false before endorsement or after it is revoked. */
	private boolean isEndorsed;

	/** Username of the staff member who last endorsed (or revoked) the lesson. */
	private String endorsedBy;

	/** The reviewer's feedback notes; starts with "REVOKED: " after a revocation. */
	private String endorsementNotes;

	/** When the lesson was last endorsed or revoked, in ISO date-time format. */
	private String dateEndorsed;

	/**
	 * <p> Constructor: LessonEndorsement() </p>
	 *
	 * <p> Description: Creates an endorsement record that starts as not endorsed, with empty
	 * reviewer, notes, and date. </p>
	 */
	public LessonEndorsement() {
		this.isEndorsed = false;
		this.endorsedBy = "";
		this.endorsementNotes = "";
		this.dateEndorsed = "";
	}

	/**
	 * <p> Constructor: LessonEndorsement(int lessonId, boolean isEndorsed, String endorsedBy,
	 * String notes, String dateEndorsed) </p>
	 *
	 * <p> Description: Creates a record with every field set, used when a staff member
	 * endorses a lesson. </p>
	 *
	 * @param lessonId		the id of the endorsed lesson
	 * @param isEndorsed	true if the lesson is endorsed
	 * @param endorsedBy	username of the staff member who endorsed it
	 * @param notes			the reviewer's feedback notes
	 * @param dateEndorsed	when it was endorsed, in ISO date-time format
	 */
	public LessonEndorsement(int lessonId, boolean isEndorsed, String endorsedBy, String notes, String dateEndorsed) {
		this.lessonId = lessonId;
		this.isEndorsed = isEndorsed;
		this.endorsedBy = endorsedBy;
		this.endorsementNotes = notes;
		this.dateEndorsed = dateEndorsed;
	}

	// Standard getters and setters

	/**
	 * <p> Method: getLessonId() </p>
	 *
	 * @return the id of the lesson this endorsement belongs to
	 */
	public int getLessonId() { return lessonId; }

	/**
	 * <p> Method: setLessonId(int id) </p>
	 *
	 * @param id	the id of the lesson this endorsement belongs to
	 */
	public void setLessonId(int id) {this.lessonId = id; }

	/**
	 * <p> Method: isEndorsed() </p>
	 *
	 * @return true if the lesson is currently endorsed
	 */
	public boolean isEndorsed() {return isEndorsed; }

	/**
	 * <p> Method: setEndorsed(boolean endorsed) </p>
	 *
	 * @param endorsed	true to mark the lesson endorsed, false to mark it not endorsed
	 */
	public void setEndorsed(boolean endorsed) {this.isEndorsed = endorsed; }

	/**
	 * <p> Method: getEndorsedBy() </p>
	 *
	 * @return the username of the staff member who last endorsed or revoked the lesson
	 */
	public String getEndorsedBy() {return endorsedBy; }

	/**
	 * <p> Method: setEndorsedBy(String user) </p>
	 *
	 * @param user	the username of the staff member acting on the lesson
	 */
	public void setEndorsedBy(String user) {this.endorsedBy = user; }

	/**
	 * <p> Method: getEndorsementNotes() </p>
	 *
	 * @return the reviewer's feedback notes
	 */
	public String getEndorsementNotes() {return endorsementNotes; }

	/**
	 * <p> Method: setEndorsementNotes(String notes) </p>
	 *
	 * @param notes	the reviewer's feedback notes
	 */
	public void setEndorsementNotes(String notes) {this.endorsementNotes = notes; }

	/**
	 * <p> Method: getDateEndorsed() </p>
	 *
	 * @return when the lesson was last endorsed or revoked, in ISO date-time format
	 */
	public String getDateEndorsed() {return dateEndorsed; }

	/**
	 * <p> Method: setDateEndorsed(String date) </p>
	 *
	 * @param date	when the lesson was endorsed or revoked, in ISO date-time format
	 */
	public void setDateEndorsed(String date) {this.dateEndorsed = date; }

}
