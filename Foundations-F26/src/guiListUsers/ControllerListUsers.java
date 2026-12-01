package guiListUsers;

import database.Database;
import entityClasses.User;
import guiListUsers.ModelListUsers.UserRow;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * admin authentication, load users, and gui featuers to listing users
 */
public class ControllerListUsers {

    private final Database database;
    private final User currentUser;
    private final ModelListUsers model;
    private final ViewListUsers view;

    /**
     * display list users
     */
    public static void displayListUsers(Database database, User currentUser, Stage ownerStage) {
        ControllerListUsers controller = new ControllerListUsers(database, currentUser, ownerStage);
        controller.openIfAuthorized();
    }

    /**
     * prevents overload if ControllerListUsers already running.
     */
    public void displayListUsers() {
        openIfAuthorized();
    }
    
    
    public ControllerListUsers(Database database, User currentUser, Stage ownerStage) {
        this.database = database;
        this.currentUser = currentUser;
        this.model = new ModelListUsers();
        this.view = new ViewListUsers(ownerStage, this.model);

        view.getRefreshButton().setOnAction(e -> refreshUsers());
        view.getCloseButton().setOnAction(e -> view.close());
    }

    /**
     * check if the acting user is an admin.
     */
    public boolean isAdmin() {
        if (currentUser != null && currentUser.getAdminRole()) {
            return true;
        }
        return database != null && database.getCurrentAdminRole();
    }

    /**
     * open the window only if the user is an admin.
     */
    public void openIfAuthorized() {
        if (!isAdmin()) {
            showAccessDeniedAlert();
            return;
        }
        refreshUsers();
        view.show();
    }

    public void refreshUsers() {
        if (!isAdmin()) {
            view.close();
            showAccessDeniedAlert();
            return;
        }

        List<UserRow> rows = new ArrayList<>();
        if (database != null) {
            List<String> userNames = database.getUserList();
            if (userNames != null) {
                for (String userName : userNames) {
                    if (userName == null || userName.isEmpty() || userName.equals("<Select a User>")) {
                        continue;
                    }

                    String displayName = buildNameForUser(userName);
                    String email = database.getEmailAddress(userName);
                    String roles = buildRolesForUser(userName);

                    rows.add(new UserRow(
                            displayName,
                            userName,
                            email != null ? email : "",
                            roles
                    ));
                }
            }
        }

        model.setUsers(rows);
        view.setStatusText("Total users: " + rows.size());
    }

    private String buildNameForUser(String userName) {
        String preferred = database.getPreferredFirstName(userName);
        String first = database.getFirstName(userName);
        String middle = database.getMiddleName(userName);
        String last = database.getLastName(userName);

        String given = (preferred != null && !preferred.trim().isEmpty())
                ? preferred.trim()
                : (first != null ? first.trim() : "");
        String mid = (middle != null) ? middle.trim() : "";
        String fam = (last != null) ? last.trim() : "";

        StringBuilder sb = new StringBuilder();
        if (!given.isEmpty()) sb.append(given);
        if (!mid.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(mid);
        }
        if (!fam.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(fam);
        }
        return sb.length() > 0 ? sb.toString() : "(No Name)";
    }

    private String buildRolesForUser(String userName) {
        if (!database.getUserAccountDetails(userName)) {
            return "Unknown";
        }
        List<String> roleList = new ArrayList<>();
        if (database.getCurrentAdminRole()) roleList.add("Admin");
        if (database.getCurrentNewContributor()) roleList.add("Contributor");
        if (database.getCurrentNewRole2()) roleList.add("Role2");
        if (database.getCurrentCuratorRole()) roleList.add("Curator");

        return roleList.isEmpty() ? "None" : String.join(", ", roleList);
    }

    private void showAccessDeniedAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Access Denied");
        alert.setHeaderText("Administrator Access Required");
        alert.setContentText("Only administrators can view the list of all users.");
        alert.showAndWait();
    }
}