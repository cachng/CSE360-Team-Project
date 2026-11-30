/**
 * 
 */
package guiListUsers;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * 
 */
public class ModelListUsers {

	public static class UserRow {
        private final StringProperty name;
        private final StringProperty username;
        private final StringProperty email;
        private final StringProperty role;

        public UserRow(String name, String username, String email, String role) {
            this.name = new SimpleStringProperty(name != null ? name : "");
            this.username = new SimpleStringProperty(username != null ? username : "");
            this.email = new SimpleStringProperty(email != null ? email : "");
            this.role = new SimpleStringProperty(role != null ? role : "");
        }
        
        public String getName() { return name.get(); }
        public StringProperty nameProperty() { return name; }

        public String getUsername() { return username.get(); }
        public StringProperty usernameProperty() { return username; }

        public String getEmail() { return email.get(); }
        public StringProperty emailProperty() { return email; }

        public String getRole() { return role.get(); }
        public StringProperty roleProperty() { return role; }
	}
	
	private final ObservableList<UserRow> users = FXCollections.observableArrayList();
	
	public ObservableList<UserRow> getUsers() {
        return users;
    }
	
	public void setUsers(java.util.List<UserRow> rows) {
        users.setAll(rows);
    }
	
}
