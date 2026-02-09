package car_rental_book_and_manage.Controllers;

import car_rental_book_and_manage.App;
import car_rental_book_and_manage.Objects.Client;
import car_rental_book_and_manage.Objects.Admin;
import car_rental_book_and_manage.Objects.AdminDB;
import car_rental_book_and_manage.Objects.ClientDB;
import car_rental_book_and_manage.Utility.AlertManager;
import car_rental_book_and_manage.Utility.SceneManager;
import car_rental_book_and_manage.Utility.SceneManager.Scenes;
import car_rental_book_and_manage.Utility.ValidationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.net.URL;
import java.io.IOException;

/** Controller class for handling login operations. */
public class LoginController extends Controller {

  @FXML private Button loginBtn;
  @FXML private PasswordField password;
  @FXML private Button adminBtn;
  @FXML private Button signUpBtn;
  @FXML private Button createAdminBtn;
  @FXML private TextField username;
  @FXML private Label authenticationLbl;

  /** Constructor for initializing the controller. */
  public LoginController() {
    super();
  }

  /**
   * Initializes the view and sets the current scene.
   */
  public void initialize() {
    SceneManager.setController(Scenes.LOGIN, this);

    // Create a default admin account if it doesn't exist
    createDefaultAdminAccount();

    username.addEventFilter(KeyEvent.KEY_PRESSED, this::onEnter);
    password.addEventFilter(KeyEvent.KEY_PRESSED, this::onEnter);
  }

  /**
   * Creates a default admin account (admin/admin123) if it doesn't exist.
   * This ensures there's always an admin account available.
   */
  private void createDefaultAdminAccount() {
    AdminDB adminDB = new AdminDB();
    
    // Check if there are any admin accounts already
    if (adminDB.getAdminCount() == 0) {
      // Create the default admin account
      Admin admin = new Admin();
      admin.setUsername("admin");
      admin.setHashedPassword(Admin.hashPassword("admin123"));
      
      boolean success = adminDB.insertAdmin(admin);
      if (success) {
        System.out.println("Default admin account created successfully.");
        System.out.println("Username: admin");
        System.out.println("Password: admin123");
      }
    }
  }

  /**
   * Handles the event to navigate to the sign-up page.
   *
   * @param event the mouse event
   */
  @FXML
  public void onSignUp(MouseEvent event) {
    App.setUi(Scenes.SIGNUP);
  }

  /**
   * Handles the event to show the admin login dialog.
   *
   * @param event the mouse event
   */
  @FXML
  public void onAdmin(MouseEvent event) {
    try {
      // Use a direct path to the FXML file using class loader
      URL fxmlUrl = App.class.getResource("/fxml/adminlogin.fxml");
      if (fxmlUrl == null) {
        // Try alternate casing if first attempt fails
        fxmlUrl = App.class.getResource("/fxml/adminLogin.fxml");
      }
      
      if (fxmlUrl == null) {
        throw new IOException("Could not find admin login FXML file");
      }
      
      FXMLLoader loader = new FXMLLoader(fxmlUrl);
      Parent root = loader.load();
      
      AdminLoginController controller = loader.getController();
      
      Stage dialogStage = new Stage();
      dialogStage.setTitle("Admin Login");
      dialogStage.initModality(Modality.WINDOW_MODAL);
      dialogStage.initOwner(adminBtn.getScene().getWindow());
      dialogStage.setResizable(false);
      
      Scene scene = new Scene(root);
      dialogStage.setScene(scene);
      
      controller.setDialogStage(dialogStage);
      
      dialogStage.showAndWait();
    } catch (IOException e) {
      e.printStackTrace();
      AlertManager.showAlert(
          AlertType.ERROR, 
          "Error", 
          "Could not load admin login dialog: " + e.getMessage());
    }
  }

  /**
   * Handles the login process when the login button is clicked.
   *
   * @param event the mouse event
   */
  @FXML
  public void onLogIn(MouseEvent event) {
    performLogin();
  }

  /** Handles the key pressed event to perform login when Enter is pressed. */
  @FXML
  private void onEnter(KeyEvent event) {
    if (event.getCode() == KeyCode.ENTER) {
      performLogin();
    }
  }

  /** Performs the login logic. */
  private void performLogin() {
    String enteredUsername = username.getText();
    String enteredPassword = password.getText();

    if (isLoginInputValid(enteredUsername, enteredPassword)) {
      if (authenticateUser(enteredUsername, enteredPassword)) {
        handleSuccessfulLogin(enteredUsername, enteredPassword);
      } else {
        AlertManager.showAlert(
            AlertType.WARNING, "Login Unsuccessful", "Wrong Username or Password");
      }
    }
  }

  /**
   * Validates the login input.
   *
   * @param username the entered username
   * @param password the entered password
   * @return true if the input is valid, false otherwise
   */
  private boolean isLoginInputValid(String username, String password) {
    return ValidationManager.isLoginInputValid(username, password);
  }

  /**
   * Authenticates the user with the given credentials.
   *
   * @param username the entered username
   * @param password the entered password
   * @return true if the credentials are valid, false otherwise
   */
  private boolean authenticateUser(String username, String password) {
    return clientdb.isLoginCredentialsValid(username, password);
  }

  /**
   * Handles the successful login process.
   *
   * @param username the entered username
   * @param password the entered password
   */
  private void handleSuccessfulLogin(String username, String password) {
    Client loggedInClient = clientdb.getClient(username);
    reservationManager.setLoggedInClient(loggedInClient);
    dataModel.setLoggedClientName(loggedInClient.getFirstName());
    clearLoginFields();
    AlertManager.showAlert(AlertType.CONFIRMATION, "Login Successful", "You Are Now Logging In");
    App.setUi(Scenes.FINDVEHICLES);
  }

  /** Clears the login input fields. */
  private void clearLoginFields() {
    username.clear();
    password.clear();
  }
}
