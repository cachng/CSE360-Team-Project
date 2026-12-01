package entityClasses;

/*******
 * <p> Title: User Class </p>
 * 
 * <p> Description: This User class represents a user entity in the system.  It contains the user's
 *  details such as userName, password, and roles being played. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * 
 */ 

public class User {
	
	/*
	 * These are the private attributes for this entity object
	 */
    /** The account's username, used to log in. */
    private String userName;
    /** The account's password. */
    private String password;
    /** The user's first name. */
    private String firstName;
    /** The user's middle name. */
    private String middleName;
    /** The user's last name. */
    private String lastName;
    /** The first name the user prefers to be called. */
    private String preferredFirstName;
    /** The user's email address. */
    private String emailAddress;
    /** True if the user plays the Admin role. */
    private boolean adminRole;
    /** True if the user plays the Contributor role. */
    private boolean contributor;
    /** True if the user plays Role2 (Viewer / Staff reviewer). */
    private boolean role2;
    /** True if the user plays the Curator role (TP4). */
    private boolean curator;
    
    /** The temporary password for the user. */
    private String tempPassword;
    
    /*****
     * <p> Method: User() </p>
     * 
     * <p> Description: This default constructor is not used in this system. </p>
     */
    public User() {
    	
    }

    
    /*****
     * <p> Method: User(String userName, String password, boolean r1, boolean r2,
     * 		boolean r3, boolean r4, boolean r5) </p>
     * 
     * <p> Description: This constructor is used to establish user entity objects. </p>
     * 
     * @param userName specifies the account userName for this user
     * 
     * @param password specifies the account password for this user
     * 
     * @param fn specifies the first name for this user
     * 
     * @param mn specifies the middle name for this user
     * 
     * @param ln specifies the last name for this user
     * 
     * @param pfn specifies the perferred first name of this user
     * 
     * @param ea specifies the email address of the user
     * 
     * @param r1 specifies the Admin attribute (TRUE or FALSE) for this user
     * 
     * @param r2 specifies the Student attribute (TRUE or FALSE) for this user
     * 
     * @param r3 specifies the Reviewer attribute (TRUE or FALSE) for this user
     * 
     */
    // Constructor to initialize a new User object with userName, password, and role.
    public User(String userName, String password, String fn, String mn, String ln, String pfn, 
    		String ea, boolean r1, boolean r2, boolean r3) {
        this.userName = userName;
        this.password = password;
        this.firstName = fn;
        this.middleName = mn;
        this.lastName = ln;
        this.preferredFirstName = pfn;
        this.emailAddress = ea;
        this.adminRole = r1;
        this.contributor = r2;
        this.role2 = r3;
    }

    
    /*****
     * <p> Method: void setAdminRole(boolean role) </p>
     * 
     * <p> Description: This setter defines the Admin role attribute. </p>
     * 
     * @param role is a boolean that specifies if this user in playing the Admin role.
     * 
     */
    // Sets the role of the Admin user.
    public void setAdminRole(boolean role) {
    	this.adminRole=role;
    }

    
    /*****
     * <p> Method: void setRole1User(boolean role) </p>
     * 
     * <p> Description: This setter defines the role1 attribute. </p>
     * 
     * @param role is a boolean that specifies if this user in playing role1.
     * 
     */
    // Sets the role1 user.
    public void setRole1User(boolean role) {
    	this.contributor=role;
    }

    
    /*****
     * <p> Method: void setRole2User(boolean role) </p>
     * 
     * <p> Description: This setter defines the role2 attribute. </p>
     * 
     * @param role is a boolean that specifies if this user in playing role2.
     * 
     */
    // Sets the role2 user.
    public void setRole2User(boolean role) {
    	this.role2=role;
    }


    /*****
     * <p> Method: void setCuratorRole(boolean role) </p>
     *
     * <p> Description: This setter defines the Curator role attribute (TP4).  A setter is used
     * instead of another constructor parameter so the existing constructor calls do not change. </p>
     *
     * @param role is a boolean that specifies if this user is playing the Curator role.
     */
    public void setCuratorRole(boolean role) {
    	this.curator = role;
    }


    /*****
     * <p> Method: boolean getCuratorRole() </p>
     *
     * @return true if this user plays the Curator role
     */
    public boolean getCuratorRole() { return curator; }

    
    /*****
     * <p> Method: String getUserName() </p>
     * 
     * <p> Description: This getter returns the UserName. </p>
     * 
     * @return a String of the UserName
     * 
     */
    // Gets the current value of the UserName.
    public String getUserName() { return userName; }

    
    /*****
     * <p> Method: String getPassword() </p>
     * 
     * <p> Description: This getter returns the Password. </p>
     * 
     * @return a String of the password
	 *
     */
    // Gets the current value of the Password.
    public String getPassword() { return password; }

    
    /*****
     * <p> Method: String getFirstName() </p>
     * 
     * <p> Description: This getter returns the FirstName. </p>
     * 
     * @return a String of the FirstName
	 *
     */
    // Gets the current value of the FirstName.
    public String getFirstName() { return firstName; }

    
    /*****
     * <p> Method: String getMiddleName() </p>
     * 
     * <p> Description: This getter returns the MiddleName. </p>
     * 
     * @return a String of the MiddleName
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getMiddleName() { return middleName; }

    
    /*****
     * <p> Method: String getLasteName() </p>
     * 
     * <p> Description: This getter returns the LastName. </p>
     * 
     * @return a String of the LastName
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getLastName() { return lastName; }

    
    /*****
     * <p> Method: String getPreferredFirstName() </p>
     * 
     * <p> Description: This getter returns the PreferredFirstName. </p>
     * 
     * @return a String of the PreferredFirstName
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getPreferredFirstName() { return preferredFirstName; }

    
    /*****
     * <p> Method: String getEmailAddress() </p>
     * 
     * <p> Description: This getter returns the EmailAddress. </p>
     * 
     * @return a String of the EmailAddress
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getEmailAddress() { return emailAddress; }

    /**
     * <p> Method: void setUserName() </p>
     * 
     * <p> Description: This setter sets the value of userName </p>
     * 
     * @param s string for userName
     */	
    public void setUserName(String s) { userName = s; }
    
    /**
     * <p> Method: void setPassword() </p>
     * 
     * <p> Description: This setter sets the value of password </p>
     * 
     * @param s string for password
     */
    public void setPassword(String s) { password = s; }
    
    /**
     * <p> Method: void setFirstName() </p>
     * 
     * <p> Description: This setter sets the value of firstName </p>
     * 
     * @param s string for firstName
     */
    public void setFirstName(String s) { firstName = s; }
    
    /**
     * <p> Method: void setMiddleName() </p>
     * 
     * <p> Description: This setter sets the value of middleName </p>
     * 
     * @param s string for middleName
     */
    public void setMiddleName(String s) { middleName = s; }
    
    /**
     * <p> Method: void setLastName() </p>
     * 
     * <p> Description: This setter sets the value of lastName </p>
     * 
     * @param s string for lastName
     */
    public void setLastName(String s) { lastName = s; }
    
    /**
     * <p> Method: void setPreferredFirstName() </p>
     * 
     * <p> Description: This setter sets the value of the prefferedFirstName </p>
     * 
     * @param s strng for prefferedFirstName
     */
    public void setPreferredFirstName(String s) { preferredFirstName = s; }
    
    /**
     * <p> Method: void setEmailAddress() </p>
     * 
     * <p> Description: This setter sets the value of the emailAddress </p>
     * 
     * @param s string for emailAddress
     */
    public void setEmailAddress(String s) { emailAddress = s; }

    
    /*****
     * <p> Method: String getAdminRole() </p>
     * 
     * <p> Description: This getter returns the value of the Admin role attribute. </p>
     * 
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    // Gets the current value of the Admin role attribute.
    public boolean getAdminRole() { return adminRole; }

    
    /*****
     * <p> Method: String getRole1() </p>
     * 
     * <p> Description: This getter returns the value of the role1 attribute. </p>
     * 
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    // Gets the current value of the role1 attribute.
	public boolean getContributor() { return contributor; }

    
    /*****
     * <p> Method: String getRole2() </p>
     * 
     * <p> Description: This getter returns the value of the role2 attribute. </p>
     * 
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    // Gets the current value of the role2 attribute.
    public boolean getNewRole2() { return role2; }

        
    /*****
     * <p> Method: int getNumRoles() </p>
     * 
     * <p> Description: This getter returns the number of roles this user plays (0 - 5). </p>
     * 
     * @return a value 0 - 5 of the number of roles this user plays
	 *
     */
    // Gets the current value of the Staff role attribute.
    public int getNumRoles() {
    	int numRoles = 0;
    	if (adminRole) numRoles++;
    	if (contributor) numRoles++;
    	if (role2) numRoles++;
    	if (curator) numRoles++;
    	return numRoles;
    	
    	
    }
    
    /*****
     * <p> Method: boolean hasTempPassword() </p>
     */
    public boolean hasTempPassword() { 
    	return this.tempPassword != null && !this.tempPassword.isEmpty(); 
    }

    /*****
     * <p> Method: String getTempPassword() </p>
     */
    public String getTempPassword() { 
    	return tempPassword; 
    }
    
    /*****
     * <p> Method: void setTempPassword(String s) </p>
     */
    public void setTempPassword(String s) { 
    	this.tempPassword = s; 
    }
}
