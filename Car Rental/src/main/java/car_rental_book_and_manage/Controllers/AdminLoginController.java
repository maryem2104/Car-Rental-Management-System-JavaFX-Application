package car_rental_book_and_manage.Controllers;

import car_rental_book_and_manage.App;
import car_rental_book_and_manage.Objects.AdminDB;
import car_rental_book_and_manage.Utility.AlertManager;
import car_rental_book_and_manage.Utility.SceneManager;
import car_rental_book_and_manage.Utility.SceneManager.Scenes;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * Controller class for the admin login dialog.
 */
public class AdminLoginController extends Controller {

    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private Button loginBtn;
    @FXML private Button cancelBtn;
    
    private AdminDB adminDB;
    private Stage dialogStage;
    
    /**
     * Default constructor.
     */
    public AdminLoginController() {
        super();
        adminDB = new AdminDB();
    }
    
    /**
     * Initializes the controller.
     */
    public void initialize() {
        username.addEventFilter(KeyEvent.KEY_PRESSED, this::onEnter);
        password.addEventFilter(KeyEvent.KEY_PRESSED, this::onEnter);
    }
    
    /**
     * Sets the dialog stage.
     * 
     * @param dialogStage The stage of the dialog
     */
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    /**
     * Handles the login button click event.
     * 
     * @param event The mouse event
     */
    @FXML
    public void onLogin(MouseEvent event) {
        performLogin();
    }
    
    /**
     * Handles the cancel button click event.
     * 
     * @param event The mouse event
     */
    @FXML
    public void onCancel(MouseEvent event) {
        dialogStage.close();
    }
    
    /**
     * Handles the key pressed event.
     * 
     * @param event The key event
     */
    @FXML
    public void onEnter(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            performLogin();
        }
    }
    
    /**
     * Performs the login.
     */
    private void performLogin() {
        String enteredUsername = username.getText();
        String enteredPassword = password.getText();
        
        if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
            AlertManager.showAlert(
                AlertType.WARNING, 
                "Login Error", 
                "Username and password cannot be empty."
            );
            return;
        }
        
        if (adminDB.verifyAdminCredentials(enteredUsername, enteredPassword)) {
            dialogStage.close();
            App.setUi(Scenes.ADMIN);
        } else {
            AlertManager.showAlert(
                AlertType.WARNING, 
                "Login Failed", 
                "Invalid admin credentials."
            );
        }
    }
}
