package car_rental_book_and_manage.Controllers;

import car_rental_book_and_manage.Objects.Reservation;
import car_rental_book_and_manage.Utility.SceneManager;
import car_rental_book_and_manage.Utility.SceneManager.Scenes;
import car_rental_book_and_manage.Utility.AlertManager;
import java.util.function.Predicate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Alert.AlertType;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;

/**
 * Controller class for managing bookings. Handles the display, search, and filtering of
 * reservations in a table view.
 */
public class BookingsController extends Controller {

  @FXML private TableColumn<Reservation, Integer> colRentalId;
  @FXML private TableColumn<Reservation, Integer> colClientId;
  @FXML private TableColumn<Reservation, Integer> colVehicleId;
  @FXML private TableColumn<Reservation, String> colVehicleReg;
  @FXML private TableColumn<Reservation, String> colLicenseNum;
  @FXML private TableColumn<Reservation, Double> colTotalRate;
  @FXML private TableColumn<Reservation, String> colStartDate;
  @FXML private TableColumn<Reservation, String> colReturnDate;
  @FXML private TableColumn<Reservation, String> colInsuranceType;
  @FXML private TableColumn<Reservation, Void> colDelete;
  @FXML private TableView<Reservation> tableReservation;
  @FXML private TextField searchTxt;
  @FXML private ChoiceBox<String> searchChoiceBox;
  @FXML private Button cancelBtn;

  /** Initializes the controller and sets up the table columns, choice box, and search listener. */
  public void initialize() {
    System.out.println("Initializing BookingsController...");
    SceneManager.setController(Scenes.BOOKINGS, this);
    searchChoiceBox
        .getItems()
        .addAll("Rental ID", "Client License", "Vehicle Reg", "Vehicle ID", "Client ID");
    searchChoiceBox.setValue("Rental ID");
    setUpTableColumns();
    setUpDeleteButtonCol();
    addSearchListener();
    
    // Clear the reservations list to avoid duplicates
    dataModel.getReservationList().clear();
    
    // Make sure reservations are loaded
    System.out.println("Loading reservations...");
    try {
      loadReservations();
      System.out.println("Loaded " + dataModel.getReservationList().size() + " reservations");
    } catch (Exception e) {
      System.out.println("Error loading reservations: " + e.getMessage());
      e.printStackTrace();
    }
  }
  
  /**
   * Loads all reservations from the database into the data model.
   */
  public void loadReservations() {
    // Clear existing reservations to avoid duplicates
    dataModel.getReservationList().clear();
    
    // Load all reservations from the database
    reservationdb.retrieveAllReservations();
    
    // If the table is empty, show a message
    if (dataModel.getReservationList().isEmpty()) {
      tableReservation.setPlaceholder(new Label("No reservations found"));
    }
  }

  /** Adds a listener to the search text field to filter reservations based on user input. */
  private void addSearchListener() {
    searchTxt
        .textProperty()
        .addListener(
            (observable, oldValue, newValue) -> {
              if (newValue.isEmpty()) {
                tableReservation.getSelectionModel().clearSelection();
              } else {
                searchReservationBy(newValue);
              }
            });
  }

  /**
   * Searches for reservations based on the selected search option and user input value.
   *
   * @param value the search input value
   */
  private void searchReservationBy(String value) {
    String searchOption = searchChoiceBox.getValue();
    switch (searchOption) {
      case "Rental ID":
        searchReservation(
            reservation -> String.valueOf(reservation.getReservationId()).equals(value));
        break;
      case "Vehicle Reg":
        searchReservation(
            reservation -> {
              String vehicleReg = reservation.getLicensePlate();
              return vehicleReg != null && vehicleReg.equalsIgnoreCase(value);
            });
        break;
      case "Client License":
        searchReservation(
            reservation -> {
              String licenseNo = reservation.getLicenseNo();
              return licenseNo != null && licenseNo.equalsIgnoreCase(value);
            });
        break;
      case "Vehicle ID":
        searchReservation(reservation -> String.valueOf(reservation.getVehicleId()).equals(value));
        break;
      case "Client ID":
        searchReservation(reservation -> String.valueOf(reservation.getClientId()).equals(value));
        break;
      default:
        searchReservation(
            reservation -> String.valueOf(reservation.getReservationId()).equals(value));
        break;
    }
  }

  /**
   * Filters the reservation list based on the given predicate and selects the matching reservation.
   *
   * @param predicate the predicate to filter reservations
   */
  private void searchReservation(Predicate<Reservation> predicate) {
    for (int i = 0; i < tableReservation.getItems().size(); i++) {
      if (predicate.test(tableReservation.getItems().get(i))) {
        tableReservation.scrollTo(i);
        tableReservation.getSelectionModel().select(i);
        return;
      }
    }
  }

  /** Sets up the table columns with appropriate property value factories and configurations. */
  private void setUpTableColumns() {
    colRentalId.setCellValueFactory(new PropertyValueFactory<>("reservationId"));
    colClientId.setCellValueFactory(new PropertyValueFactory<>("clientId"));
    colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
    colVehicleReg.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
    colLicenseNum.setCellValueFactory(new PropertyValueFactory<>("licenseNo"));
    colTotalRate.setCellValueFactory(new PropertyValueFactory<>("totalRate"));
    colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
    colReturnDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
    colInsuranceType.setCellValueFactory(new PropertyValueFactory<>("insuranceType"));

    tableReservation.setPlaceholder(new Label(""));
    tableReservation.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    tableReservation.setFocusTraversable(false);

    setTableColumnsResizable(false);

    tableReservation.setItems(dataModel.getReservationList());
  }

  /**
   * Sets the resizable property of all table columns.
   *
   * @param resizable the resizable property value
   */
  private void setTableColumnsResizable(boolean resizable) {
    colRentalId.setResizable(resizable);
    colClientId.setResizable(resizable);
    colVehicleId.setResizable(resizable);
    colVehicleReg.setResizable(resizable);
    colLicenseNum.setResizable(resizable);
    colTotalRate.setResizable(resizable);
    colStartDate.setResizable(resizable);
    colReturnDate.setResizable(resizable);
    colInsuranceType.setResizable(resizable);
    colDelete.setResizable(resizable);
  }
  
  /** Sets up the delete button column with appropriate action handlers. */
  private void setUpDeleteButtonCol() {
    colDelete.setCellFactory(param -> new TableCell<>() {
      private final Button deleteButton = createDeleteButton();
      {
        deleteButton.setOnAction(event -> {
          Reservation reservation = getTableView().getItems().get(getIndex());
          handleDeleteButtonAction(reservation);
        });
      }

      @Override
      protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        if (empty) {
          setGraphic(null);
        } else {
          setGraphic(deleteButton);
        }
      }
    });
  }
  
  /**
   * Creates the delete button with appropriate styles and icon.
   *
   * @return the created delete button
   */
  private Button createDeleteButton() {
    Button deleteButton = new Button();
    deleteButton.getStyleClass().add("button-delete");

    FontAwesomeIconView icon = new FontAwesomeIconView();
    icon.setGlyphName("TRASH");
    icon.setFill(Color.WHITE);

    deleteButton.setGraphic(icon);
    deleteButton.setMaxWidth(Double.MAX_VALUE);
    deleteButton.setMaxHeight(Double.MAX_VALUE);
    deleteButton.setAlignment(Pos.CENTER);
    return deleteButton;
  }

  /**
   * Handles the delete button action to remove a reservation.
   *
   * @param reservation the reservation to be deleted
   */
  private void handleDeleteButtonAction(Reservation reservation) {
    AlertManager.confirmation(
        "Delete Reservation",
        "Are you sure you want to delete reservation with ID: " + reservation.getReservationId() + "?",
        () -> {
          reservationdb.deleteReservationAndPayment(reservation.getReservationId());
          AlertManager.showAlert(
              AlertType.INFORMATION, "Success", "Reservation deleted successfully.");
          loadReservations(); // Refresh the table after deletion
        });
  }
}
