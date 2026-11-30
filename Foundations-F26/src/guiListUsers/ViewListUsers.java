/**
 * 
 */
package guiListUsers;

import guiListUsers.ModelListUsers.UserRow;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;


/**
 * Separate window exclusive to admins
 */
public class ViewListUsers {
	
	private final Stage stage;
    private final TableView<UserRow> userTable;
    private final Button refreshButton;
    private final Button closeButton;
    private final Label statusLabel;
    
    public ViewListUsers(Stage ownerStage, ModelListUsers model) {
        this.stage = new Stage();
        this.stage.setTitle("All Users (Admin View)");
        if (ownerStage != null) {
            this.stage.initOwner(ownerStage);
            this.stage.initModality(Modality.WINDOW_MODAL);
        }
        
        Label headerLabel = new Label("Registered Users");
        headerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        this.userTable = new TableView<>(model.getUsers());
        this.userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        this.userTable.setPlaceholder(new Label("No users found."));

        TableColumn<UserRow, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<UserRow, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<UserRow, String> emailCol = new TableColumn<>("Email Address");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<UserRow, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

        this.userTable.getColumns().addAll(nameCol, usernameCol, emailCol, roleCol);

        this.statusLabel = new Label();
        this.refreshButton = new Button("Refresh");
        this.closeButton = new Button("Close");

        HBox buttonBar = new HBox(10, statusLabel, refreshButton, closeButton);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setTop(headerLabel);
        BorderPane.setMargin(headerLabel, new Insets(0, 0, 12, 0));
        root.setCenter(userTable);
        root.setBottom(buttonBar);
        BorderPane.setMargin(buttonBar, new Insets(12, 0, 0, 0));

        Scene scene = new Scene(root, 720, 420);
        this.stage.setScene(scene);
    }
    
    public Stage getStage() {
    	return stage;
    }

    public Button getRefreshButton() {
    	return refreshButton;
    }

    public Button getCloseButton() {
        return closeButton;
    }

    public void setStatusText(String text) {
        statusLabel.setText(text != null ? text : "");
    }
    
    public void show() {
        stage.show();
    }

    public void close() {
        stage.close();
    }
    
}
