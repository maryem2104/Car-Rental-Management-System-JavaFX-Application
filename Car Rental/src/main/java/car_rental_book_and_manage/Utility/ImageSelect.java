package car_rental_book_and_manage.Utility;

import java.io.File;

import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/** Utility class for selecting and validating image files. */
public class ImageSelect {

  /**
   * Opens a file chooser dialog to select an image file.
   *
   * @param ownerWindow the owner window of the file chooser dialog
   * @return the selected image file, or null if no file is selected
   */
  public static File selectImageFile(Window ownerWindow) {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select Image File");
    fileChooser
        .getExtensionFilters()
        .add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
    
    // Set initial directory to user's home directory (optional)
    fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
    
    return fileChooser.showOpenDialog(ownerWindow);
  }

  /**
   * Validates if the selected file is a valid image file.
   *
   * @param selectedFile the file to validate
   * @return true if the file is valid, false otherwise
   */
  public static boolean isValidImage(File selectedFile) {
    if (selectedFile != null) {
      String filename = selectedFile.getName().toLowerCase();
      if (!filename.endsWith(".png") && !filename.endsWith(".jpg") && 
          !filename.endsWith(".jpeg") && !filename.endsWith(".gif") && 
          !filename.endsWith(".bmp")) {
        AlertManager.showAlert(
            AlertType.ERROR,
            "Invalid Image",
            "Please select a valid image file (PNG, JPG, JPEG, GIF, or BMP).");
        return false;
      }
      
      // Check if file exists and is readable
      if (!selectedFile.exists() || !selectedFile.canRead()) {
        AlertManager.showAlert(
            AlertType.ERROR,
            "Invalid Image",
            "The selected image file cannot be accessed or read.");
        return false;
      }
    }
    return true;
  }
}