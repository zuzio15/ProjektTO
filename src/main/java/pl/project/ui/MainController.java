package pl.project.ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.util.StringConverter;
import org.springframework.stereotype.Component;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorService;
import pl.project.doctor.Specialization;
import pl.project.exception.ConflictException;
import pl.project.exception.InvalidDataException;
import pl.project.exception.ResourceNotFoundException;
import pl.project.patient.Patient;
import pl.project.patient.PatientService;
import pl.project.room.Room;
import pl.project.room.RoomService;
import pl.project.shift.Shift;
import pl.project.shift.ShiftService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

@Component
public class MainController {

    private final DoctorService doctorService;
    private final PatientService patientService;
    private final RoomService roomService;
    private final ShiftService shiftService;

    @FXML
    private Label statusLabel;

    @FXML
    private TableView<Shift> shiftsTable;

    @FXML
    private ComboBox<Doctor> shiftDoctorCombo;

    @FXML
    private ComboBox<Room> shiftRoomCombo;

    @FXML
    private DatePicker shiftDatePicker;

    @FXML
    private TextField shiftStartTimeField;

    @FXML
    private TextField shiftEndTimeField;

    @FXML
    private TableView<Doctor> doctorsTable;

    @FXML
    private TextField doctorFirstNameField;

    @FXML
    private TextField doctorLastNameField;

    @FXML
    private TextField doctorPwzField;

    @FXML
    private ComboBox<Specialization> doctorSpecializationCombo;

    @FXML
    private TableView<Room> roomsTable;

    @FXML
    private TextField roomNumberField;

    @FXML
    private TableView<Patient> patientsTable;

    @FXML
    private TextField patientFirstNameField;

    @FXML
    private TextField patientLastNameField;

    @FXML
    private TextField patientPeselField;

    public MainController(
            DoctorService doctorService,
            PatientService patientService,
            RoomService roomService,
            ShiftService shiftService
    ) {
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.roomService = roomService;
        this.shiftService = shiftService;
    }

    @FXML
    private void initialize() {
        configureTables();
        configureCombos();

        shiftDatePicker.setValue(LocalDate.now());
        shiftStartTimeField.setText("08:00");
        shiftEndTimeField.setText("16:00");

        refreshAll();
    }

    private void configureTables() {
        shiftsTable.getColumns().setAll(
                column("ID", 55, shift ->
                        String.valueOf(shift.getId())),
                column("Lekarz", 190, shift ->
                        doctorName(shift.getDoctor())),
                column("Gabinet", 110, shift ->
                        roomName(shift.getRoom())),
                column("Data", 110, shift ->
                        formatDate(shift.getDate())),
                column("Od", 90, shift ->
                        formatTime(shift.getStartTime())),
                column("Do", 90, shift ->
                        formatTime(shift.getEndTime()))
        );

        doctorsTable.getColumns().setAll(
                column("ID", 60, doctor ->
                        String.valueOf(doctor.getId())),
                column("Imię", 130, Doctor::getFirstName),
                column("Nazwisko", 160, Doctor::getLastName),
                column("Numer PWZ", 120, Doctor::getPwzNumber),
                column("Specjalizacja", 160, doctor ->
                        specializationName(doctor.getSpecialization()))
        );

        roomsTable.getColumns().setAll(
                column("ID", 60, room ->
                        String.valueOf(room.getId())),
                column("Numer gabinetu", 200, Room::getRoomNumber)
        );

        patientsTable.getColumns().setAll(
                column("ID", 60, patient ->
                        String.valueOf(patient.getId())),
                column("Imię", 150, Patient::getFirstName),
                column("Nazwisko", 180, Patient::getLastName),
                column("PESEL", 140, Patient::getPesel)
        );

        shiftsTable.setPlaceholder(new Label("Brak dyżurów."));
        doctorsTable.setPlaceholder(new Label("Brak lekarzy."));
        roomsTable.setPlaceholder(new Label("Brak gabinetów."));
        patientsTable.setPlaceholder(new Label("Brak pacjentów."));
    }

    private <T> TableColumn<T, String> column(
            String title,
            double width,
            Function<T, String> valueProvider
    ) {
        TableColumn<T, String> column = new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        valueProvider.apply(data.getValue())
                )
        );

        return column;
    }

    private void configureCombos() {
        doctorSpecializationCombo.getItems().setAll(
                Specialization.values()
        );

        doctorSpecializationCombo.setConverter(
                new StringConverter<>() {
                    @Override
                    public String toString(Specialization specialization) {
                        return specialization == null
                                ? ""
                                : specializationName(specialization);
                    }

                    @Override
                    public Specialization fromString(String value) {
                        return null;
                    }
                }
        );

        doctorSpecializationCombo.setCellFactory(list ->
                displayCell(MainController::specializationName));

        doctorSpecializationCombo.setButtonCell(
                displayCell(MainController::specializationName));

        shiftDoctorCombo.setConverter(
                new StringConverter<>() {
                    @Override
                    public String toString(Doctor doctor) {
                        return doctor == null ? "" : doctorLabel(doctor);
                    }

                    @Override
                    public Doctor fromString(String value) {
                        return null;
                    }
                }
        );

        shiftDoctorCombo.setCellFactory(list ->
                displayCell(MainController::doctorLabel));

        shiftDoctorCombo.setButtonCell(
                displayCell(MainController::doctorLabel));

        shiftRoomCombo.setConverter(
                new StringConverter<>() {
                    @Override
                    public String toString(Room room) {
                        return room == null ? "" : roomName(room);
                    }

                    @Override
                    public Room fromString(String value) {
                        return null;
                    }
                }
        );

        shiftRoomCombo.setCellFactory(list ->
                displayCell(MainController::roomName));

        shiftRoomCombo.setButtonCell(
                displayCell(MainController::roomName));
    }

    private <T> ListCell<T> displayCell(
            Function<T, String> formatter
    ) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                setText(
                        empty || item == null
                                ? null
                                : formatter.apply(item)
                );
            }
        };
    }

    @FXML
    private void refreshAll() {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            List<Patient> patients = patientService.getAllPatients();
            List<Room> rooms = roomService.getAllRooms();
            List<Shift> shifts = shiftService.getAllShifts();

            doctorsTable.setItems(
                    FXCollections.observableArrayList(doctors)
            );

            patientsTable.setItems(
                    FXCollections.observableArrayList(patients)
            );

            roomsTable.setItems(
                    FXCollections.observableArrayList(rooms)
            );

            shiftsTable.setItems(
                    FXCollections.observableArrayList(shifts)
            );

            shiftDoctorCombo.getItems().setAll(doctors);
            shiftRoomCombo.getItems().setAll(rooms);

            statusLabel.setText(
                    "Dane załadowane. Lekarze: " + doctors.size()
                            + " | Pacjenci: " + patients.size()
                            + " | Gabinety: " + rooms.size()
                            + " | Dyżury: " + shifts.size()
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się odświeżyć danych",
                    exception
            );
        }
    }

    @FXML
    private void addDoctor() {
        String firstName = doctorFirstNameField.getText().trim();
        String lastName = doctorLastNameField.getText().trim();
        String pwz = doctorPwzField.getText().trim();

        Specialization specialization =
                doctorSpecializationCombo.getValue();

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || pwz.isEmpty()
                || specialization == null) {

            showWarning("Uzupełnij wszystkie pola lekarza.");
            return;
        }

        try {
            Doctor doctor = new Doctor(
                    firstName,
                    lastName,
                    pwz,
                    specialization
            );

            doctorService.addDoctor(doctor);

            doctorFirstNameField.clear();
            doctorLastNameField.clear();
            doctorPwzField.clear();
            doctorSpecializationCombo.setValue(null);

            refreshAll();

            statusLabel.setText("Dodano lekarza.");

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się dodać lekarza",
                    exception
            );
        }
    }

    @FXML
    private void deleteSelectedDoctor() {
        Doctor doctor = doctorsTable.getSelectionModel()
                .getSelectedItem();

        if (doctor == null) {
            showWarning("Najpierw wybierz lekarza z tabeli.");
            return;
        }

        if (!confirmDelete(
                "lekarza " + doctorName(doctor)
        )) {
            return;
        }

        try {
            doctorService.deleteDoctor(doctor.getId());

            refreshAll();

            statusLabel.setText("Usunięto lekarza.");

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się usunąć lekarza",
                    exception
            );
        }
    }

    @FXML
    private void showSelectedDoctorDetails() {
        Doctor selected = doctorsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showWarning("Najpierw wybierz lekarza z tabeli.");
            return;
        }

        try {
            Doctor doctor = doctorService.getDoctorById(
                    selected.getId()
            );

            List<Shift> shifts = doctorService.getDoctorShifts(
                    doctor.getId()
            );

            StringBuilder details = new StringBuilder();

            details.append("ID: ")
                    .append(doctor.getId())
                    .append("\n");

            details.append("Imię: ")
                    .append(doctor.getFirstName())
                    .append("\n");

            details.append("Nazwisko: ")
                    .append(doctor.getLastName())
                    .append("\n");

            details.append("Numer PWZ: ")
                    .append(doctor.getPwzNumber())
                    .append("\n");

            details.append("Specjalizacja: ")
                    .append(specializationName(
                            doctor.getSpecialization()
                    ))
                    .append("\n\n");

            details.append("DYŻURY LEKARZA:\n");

            if (shifts.isEmpty()) {
                details.append("Brak przypisanych dyżurów.");
            } else {
                for (Shift shift : shifts) {
                    details.append("\nID dyżuru: ")
                            .append(shift.getId());

                    details.append("\nGabinet: ")
                            .append(roomName(shift.getRoom()));

                    details.append("\nData: ")
                            .append(formatDate(shift.getDate()));

                    details.append("\nGodziny: ")
                            .append(formatTime(shift.getStartTime()))
                            .append(" - ")
                            .append(formatTime(shift.getEndTime()));

                    details.append("\n");
                }
            }

            showInformation(
                    "Szczegóły lekarza",
                    doctorName(doctor),
                    details.toString()
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się pobrać szczegółów lekarza",
                    exception
            );
        }
    }

    @FXML
    private void addRoom() {
        String roomNumber = roomNumberField.getText().trim();

        if (roomNumber.isEmpty()) {
            showWarning("Podaj numer lub oznaczenie gabinetu.");
            return;
        }

        try {
            Room room = new Room(roomNumber);

            roomService.addRoom(room);

            roomNumberField.clear();

            refreshAll();

            statusLabel.setText("Dodano gabinet.");

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się dodać gabinetu",
                    exception
            );
        }
    }

    @FXML
    private void deleteSelectedRoom() {
        Room room = roomsTable.getSelectionModel()
                .getSelectedItem();

        if (room == null) {
            showWarning("Najpierw wybierz gabinet z tabeli.");
            return;
        }

        if (!confirmDelete("gabinet " + roomName(room))) {
            return;
        }

        try {
            roomService.deleteRoom(room.getId());

            refreshAll();

            statusLabel.setText("Usunięto gabinet.");

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się usunąć gabinetu",
                    exception
            );
        }
    }

    @FXML
    private void showSelectedRoomDetails() {
        Room selected = roomsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showWarning("Najpierw wybierz gabinet z tabeli.");
            return;
        }

        try {
            Room room = roomService.getRoomById(selected.getId());

            List<Shift> shifts = roomService.getRoomShifts(
                    room.getId()
            );

            StringBuilder details = new StringBuilder();

            details.append("ID: ")
                    .append(room.getId())
                    .append("\n");

            details.append("Numer gabinetu: ")
                    .append(room.getRoomNumber())
                    .append("\n\n");

            details.append("DYŻURY W GABINECIE:\n");

            if (shifts.isEmpty()) {
                details.append("Brak przypisanych dyżurów.");
            } else {
                for (Shift shift : shifts) {
                    details.append("\nID dyżuru: ")
                            .append(shift.getId());

                    details.append("\nLekarz: ")
                            .append(doctorName(shift.getDoctor()));

                    details.append("\nData: ")
                            .append(formatDate(shift.getDate()));

                    details.append("\nGodziny: ")
                            .append(formatTime(shift.getStartTime()))
                            .append(" - ")
                            .append(formatTime(shift.getEndTime()));

                    details.append("\n");
                }
            }

            showInformation(
                    "Szczegóły gabinetu",
                    roomName(room),
                    details.toString()
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się pobrać szczegółów gabinetu",
                    exception
            );
        }
    }

    @FXML
    private void addPatient() {
        String firstName = patientFirstNameField.getText().trim();
        String lastName = patientLastNameField.getText().trim();
        String pesel = patientPeselField.getText().trim();

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || pesel.isEmpty()) {

            showWarning("Uzupełnij wszystkie pola pacjenta.");
            return;
        }

        try {
            Patient patient = new Patient(
                    firstName,
                    lastName,
                    pesel
            );

            patientService.addPatient(patient);

            patientFirstNameField.clear();
            patientLastNameField.clear();
            patientPeselField.clear();

            refreshAll();

            statusLabel.setText("Dodano pacjenta.");

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się dodać pacjenta",
                    exception
            );
        }
    }

    @FXML
    private void deleteSelectedPatient() {
        Patient patient = patientsTable.getSelectionModel()
                .getSelectedItem();

        if (patient == null) {
            showWarning("Najpierw wybierz pacjenta z tabeli.");
            return;
        }

        if (!confirmDelete(
                "pacjenta " + patient.getFirstName()
                        + " " + patient.getLastName()
        )) {
            return;
        }

        try {
            patientService.deletePatient(patient.getId());

            refreshAll();

            statusLabel.setText("Usunięto pacjenta.");

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się usunąć pacjenta",
                    exception
            );
        }
    }

    @FXML
    private void showSelectedPatientDetails() {
        Patient selected = patientsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showWarning("Najpierw wybierz pacjenta z tabeli.");
            return;
        }

        try {
            Patient patient = patientService.getPatientById(
                    selected.getId()
            );

            String details =
                    "ID: " + patient.getId()
                            + "\nImię: " + patient.getFirstName()
                            + "\nNazwisko: " + patient.getLastName()
                            + "\nPESEL: " + patient.getPesel();

            showInformation(
                    "Szczegóły pacjenta",
                    patient.getFirstName() + " " + patient.getLastName(),
                    details
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się pobrać szczegółów pacjenta",
                    exception
            );
        }
    }

    @FXML
    private void addShift() {
        Doctor doctor = shiftDoctorCombo.getValue();
        Room room = shiftRoomCombo.getValue();
        LocalDate date = shiftDatePicker.getValue();

        String startText = shiftStartTimeField.getText().trim();
        String endText = shiftEndTimeField.getText().trim();

        if (doctor == null || room == null || date == null
                || startText.isEmpty() || endText.isEmpty()) {

            showWarning("Uzupełnij wszystkie pola dyżuru.");
            return;
        }

        try {
            DateTimeFormatter timeFormatter =
                    DateTimeFormatter.ofPattern("H:mm");

            LocalTime startTime = LocalTime.parse(
                    startText,
                    timeFormatter
            );

            LocalTime endTime = LocalTime.parse(
                    endText,
                    timeFormatter
            );

            shiftService.addShift(
                    doctor.getId(),
                    room.getId(),
                    date,
                    startTime,
                    endTime
            );

            refreshAll();

            statusLabel.setText("Dodano dyżur do harmonogramu.");

        } catch (DateTimeParseException exception) {
            showWarning(
                    "Niepoprawny format godziny. Użyj formatu HH:mm, np. 08:00."
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się dodać dyżuru",
                    exception
            );
        }
    }

    @FXML
    private void deleteSelectedShift() {
        Shift shift = shiftsTable.getSelectionModel()
                .getSelectedItem();

        if (shift == null) {
            showWarning("Najpierw wybierz dyżur z tabeli.");
            return;
        }

        if (!confirmDelete("dyżur o ID " + shift.getId())) {
            return;
        }

        try {
            shiftService.deleteShift(shift.getId());

            refreshAll();

            statusLabel.setText(
                    "Usunięto dyżur i zwolniono termin lekarza oraz gabinetu."
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się usunąć dyżuru",
                    exception
            );
        }
    }

    @FXML
    private void showSelectedShiftDetails() {
        Shift selected = shiftsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showWarning("Najpierw wybierz dyżur z tabeli.");
            return;
        }

        try {
            Shift shift = shiftService.getShiftById(
                    selected.getId()
            );

            String details =
                    "ID dyżuru: " + shift.getId()
                            + "\nLekarz: " + doctorName(shift.getDoctor())
                            + "\nNumer PWZ: " + shift.getDoctor().getPwzNumber()
                            + "\nSpecjalizacja: "
                            + specializationName(shift.getDoctor().getSpecialization())
                            + "\nGabinet: " + roomName(shift.getRoom())
                            + "\nData: " + formatDate(shift.getDate())
                            + "\nGodzina rozpoczęcia: "
                            + formatTime(shift.getStartTime())
                            + "\nGodzina zakończenia: "
                            + formatTime(shift.getEndTime());

            showInformation(
                    "Szczegóły dyżuru",
                    "Dyżur #" + shift.getId(),
                    details
            );

        } catch (RuntimeException exception) {
            showServiceError(
                    "Nie udało się pobrać szczegółów dyżuru",
                    exception
            );
        }
    }

    private boolean confirmDelete(String subject) {
        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Czy na pewno chcesz usunąć " + subject + "?",
                ButtonType.OK,
                ButtonType.CANCEL
        );

        alert.setTitle("Potwierdzenie usunięcia");
        alert.setHeaderText(null);

        return alert.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Nie można wykonać operacji");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInformation(
            String title,
            String header,
            String message
    ) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.showAndWait();
    }

    private void showServiceError(
            String title,
            RuntimeException exception
    ) {
        String message = null;

        Throwable current = exception;

        while (current != null) {
            if ((current instanceof ResourceNotFoundException
                    || current instanceof InvalidDataException
                    || current instanceof ConflictException)
                    && current.getMessage() != null) {

                message = current.getMessage();
                break;
            }

            current = current.getCause();
        }

        if (message == null || message.isBlank()) {
            message = "Operacja nie powiodła się. "
                    + "Sprawdź dane i spróbuj ponownie.";
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();

        statusLabel.setText("Błąd: " + message);
    }

    private static String doctorName(Doctor doctor) {
        if (doctor == null) {
            return "";
        }

        return doctor.getFirstName() + " " + doctor.getLastName();
    }

    private static String doctorLabel(Doctor doctor) {
        if (doctor == null) {
            return "";
        }

        return doctorName(doctor)
                + " (PWZ: " + doctor.getPwzNumber() + ")";
    }

    private static String roomName(Room room) {
        if (room == null) {
            return "";
        }

        return "Gabinet " + room.getRoomNumber();
    }

    private static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }

        return date.format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy")
        );
    }

    private static String formatTime(LocalTime time) {
        if (time == null) {
            return "";
        }

        return time.format(
                DateTimeFormatter.ofPattern("HH:mm")
        );
    }

    private static String specializationName(
            Specialization specialization
    ) {
        if (specialization == null) {
            return "";
        }

        return switch (specialization) {
            case CARDIOLOGY -> "Kardiologia";
            case DERMATOLOGY -> "Dermatologia";
            case NEUROLOGY -> "Neurologia";
            case ORTHOPEDICS -> "Ortopedia";
            case PEDIATRICS -> "Pediatria";
        };
    }
}