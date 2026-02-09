package car_rental_book_and_manage.Controllers;

import car_rental_book_and_manage.App;
import car_rental_book_and_manage.Objects.Admin;
import car_rental_book_and_manage.Objects.AdminDB;
import car_rental_book_and_manage.Objects.Vehicle;
import car_rental_book_and_manage.Utility.AlertManager;
import car_rental_book_and_manage.Utility.SceneManager;
import car_rental_book_and_manage.Utility.SceneManager.Scenes;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

/**
 * Controller class for the Admin scene. Manages the admin dashboard, including displaying
 * statistics and managing vehicles.
 */
public class AdminController extends Controller {

  @FXML private Label customerLbl;
  @FXML private Label vehicleLbl;
  @FXML private Label earningsLbl;
  @FXML private Button dashBoardBtn;
  @FXML private Button manageVehiclesButton;
  @FXML private Button viewBookingsBtn;
  @FXML private Button viewCustomersBtn;
  @FXML private PieChart piechart;
  
  // Admin creation components
  @FXML private VBox adminCreationPanel;
  @FXML private TextField newAdminUsername;
  @FXML private PasswordField newAdminPassword;
  @FXML private PasswordField confirmAdminPassword;
  @FXML private Button createAdminBtn;
  @FXML private Button toggleAdminPanelBtn;

  private AdminDB adminDB;

  /** Initializes the controller and sets up bindings and listeners. */
  public void initialize() {
    SceneManager.setController(Scenes.ADMIN, this);
    setupBindings();
    updateDataModel();
    initializePieChart();
    addVehicleListChangeListener();
    
    // Initialize admin creation components
    adminDB = new AdminDB();
    
    // Hide admin creation panel by default
    if (adminCreationPanel != null) {
      adminCreationPanel.setVisible(false);
      adminCreationPanel.setManaged(false);
    }
  }

  /** Sets up the bindings for the labels. */
  private void setupBindings() {
    vehicleLbl.textProperty().bind(dataModel.numOfVehiclesProperty());
    customerLbl.textProperty().bind(dataModel.numOfClientsProperty());
    
    // Format the earnings with MAD symbol
    dataModel.totalEarningsProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null && !newVal.isEmpty()) {
        // Format with MAD currency symbol and add thousand separators
        try {
          double amount = Double.parseDouble(newVal);
          String formatted = String.format("%,.2f MAD", amount);
          earningsLbl.setText(formatted);
        } catch (NumberFormatException e) {
          earningsLbl.setText(newVal + " MAD");
        }
      } else {
        earningsLbl.setText("0.00 MAD");
      }
    });
    
    // Initial update with proper formatting
    String currentEarnings = dataModel.totalEarningsProperty().get();
    if (currentEarnings != null && !currentEarnings.isEmpty()) {
      try {
        double amount = Double.parseDouble(currentEarnings);
        String formatted = String.format("%,.2f MAD", amount);
        earningsLbl.setText(formatted);
      } catch (NumberFormatException e) {
        earningsLbl.setText(currentEarnings + " MAD");
      }
    } else {
      earningsLbl.setText("0.00 MAD");
    }
  }

  /** Updates the data model with the latest counts from the database. */
  private void updateDataModel() {
    dataModel.setNumOfVehicles(String.valueOf(vehicledb.getNumOfVehicles()));
    dataModel.setNumOfClients(String.valueOf(clientdb.getNumOfClients()));
  }

  /** Initializes the PieChart with the current data. */
  private void initializePieChart() {
    updatePieChart();
  }

  /** Adds a listener to update the PieChart when the vehicle list changes. */
  private void addVehicleListChangeListener() {
    dataModel
        .getVehicleList()
        .addListener((ListChangeListener<? super Vehicle>) change -> updatePieChart());
  }

  /** Updates the PieChart with the latest available and booked cars data. */
  private void updatePieChart() {
    int availableCars = dataModel.getNumOfAvailableCars();
    int bookedCars = dataModel.getNumOfBookedCars();

    PieChart.Data availableCarsData = new PieChart.Data("Available Cars", availableCars);
    PieChart.Data bookedCarsData = new PieChart.Data("Booked Cars", bookedCars);

    piechart.getData().clear();
    piechart.getData().addAll(availableCarsData, bookedCarsData);
  }
  
  /**
   * Toggles the visibility of the admin creation panel.
   * 
   * @param event The mouse event
   */
  /**
   * Handles the view bookings button click.
   * 
   * @param event the mouse event
   */
  @FXML
  public void onViewBookings(MouseEvent event) {
    System.out.println("Admin requesting to view all bookings...");
    
    // Make sure the bookings view is loaded
    if (SceneManager.getController(Scenes.BOOKINGS) != null) {
      BookingsController bookingsController = (BookingsController) SceneManager.getController(Scenes.BOOKINGS);
      
      // Clear existing reservations to avoid duplicates and ensure fresh data
      if (dataModel != null && dataModel.getReservationList() != null) {
        dataModel.getReservationList().clear();
      }
      
      // Load reservations from the database
      System.out.println("Requesting reservation data refresh from database...");
      bookingsController.loadReservations();
      
      int reservationCount = dataModel.getReservationList().size();
      System.out.println("Found " + reservationCount + " reservations to display");
      
      // Show an alert if no reservations were found
      if (reservationCount == 0) {
        AlertManager.showAlert(
            AlertType.INFORMATION,
            "No Reservations",
            "There are currently no reservations in the system.");
      }
    }
    
    // Switch to the bookings view
    App.setUi(Scenes.BOOKINGS);
  }
  
  @FXML
  public void onToggleAdminPanel(MouseEvent event) {
    if (adminCreationPanel != null) {
      boolean isVisible = adminCreationPanel.isVisible();
      adminCreationPanel.setVisible(!isVisible);
      adminCreationPanel.setManaged(!isVisible);
      
      // Clear fields when hiding the panel
      if (isVisible) {
        clearAdminFields();
      }
    }
  }
  
  /**
   * Handles the view customers button click.
   * 
   * @param event the mouse event
   */
  @FXML
  public void onViewCustomers(MouseEvent event) {
    System.out.println("Admin requesting to view all customers...");
    
    // Make sure the customers view is loaded
    if (SceneManager.getController(Scenes.CUSTOMERS) != null) {
      CustomersController customersController = (CustomersController) SceneManager.getController(Scenes.CUSTOMERS);
      
      // Clear the current table selection
      if (customersController.getClientTable() != null) {
        customersController.getClientTable().getSelectionModel().clearSelection();
      }
      
      int customerCount = dataModel.getClientList().size();
      System.out.println("Found " + customerCount + " customers to display");
      
      // Show an alert if no customers were found
      if (customerCount == 0) {
        AlertManager.showAlert(
            AlertType.INFORMATION,
            "No Customers",
            "There are currently no customers in the system.");
      }
    }
    
    // Switch to the customers view
    App.setUi(Scenes.CUSTOMERS);
  }
  
  /**
   * Clears the admin creation form fields.
   */
  private void clearAdminFields() {
    if (newAdminUsername != null) newAdminUsername.clear();
    if (newAdminPassword != null) newAdminPassword.clear();
    if (confirmAdminPassword != null) confirmAdminPassword.clear();
  }
  
  /**
   * Creates a new admin account.
   * 
   * @param event The mouse event
   */
  @FXML
  public void onCreateAdmin(MouseEvent event) {
    String username = newAdminUsername.getText().trim();
    String password = newAdminPassword.getText();
    String confirmPassword = confirmAdminPassword.getText();
    
    // Validate inputs
    if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
      AlertManager.showAlert(
          AlertType.WARNING, 
          "Missing Information", 
          "Please fill in all fields."
      );
      return;
    }
    
    if (!password.equals(confirmPassword)) {
      AlertManager.showAlert(
          AlertType.WARNING, 
          "Password Mismatch", 
          "Passwords do not match."
      );
      return;
    }
    
    // Create new admin
    Admin newAdmin = new Admin();
    newAdmin.setUsername(username);
    newAdmin.setHashedPassword(Admin.hashPassword(password));
    
    boolean success = adminDB.insertAdmin(newAdmin);
    
    if (success) {
      AlertManager.showAlert(
          AlertType.INFORMATION, 
          "Admin Created", 
          "New admin account created successfully."
      );
      clearAdminFields();
    } else {
      AlertManager.showAlert(
          AlertType.ERROR, 
          "Creation Failed", 
          "Failed to create admin account. Username may already exist."
      );
    }
  }
}
