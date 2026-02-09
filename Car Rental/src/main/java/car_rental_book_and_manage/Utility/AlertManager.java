package car_rental_book_and_manage.Utility;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

/** Utility class for displaying alerts in the application. */
public class AlertManager {

  /**
   * Displays an alert with the specified type, title, and message.
   *
   * @param alertType the type of the alert (e.g., ERROR, INFORMATION, WARNING)
   * @param title the title of the alert dialog
   * @param message the message content of the alert dialog
   */
  public static void showAlert(AlertType alertType, String title, String message) {
    Alert alert = new Alert(alertType);
    alert.setTitle(title);
    alert.setContentText(message);
    alert.showAndWait();
  }
  
  /**
   * Displays a confirmation dialog and executes the provided action if confirmed.
   *
   * @param title the title of the confirmation dialog
   * @param message the message content of the confirmation dialog
   * @param action the action to execute if confirmed
   */
  public static void confirmation(String title, String message, Runnable action) {
    Alert alert = new Alert(AlertType.CONFIRMATION);
    alert.setTitle(title);
    alert.setHeaderText("Confirmation");
    alert.setContentText(message);
    
    Optional<ButtonType> result = alert.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
      action.run();
    }
  }
}
