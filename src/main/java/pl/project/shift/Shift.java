package pl.project.shift;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import pl.project.doctor.Doctor;
import pl.project.room.Room;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "shifts")
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Lekarz jest wymagany")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @NotNull(message = "Gabinet jest wymagany")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @NotNull(message = "Dzień dyżuru jest wymagany")
    @Column(name = "shift_date", nullable = false)
    private LocalDate date;

    @NotNull(message = "Godzina rozpoczęcia dyżuru jest wymagana")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "Godzina zakończenia dyżuru jest wymagana")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    public Shift() {
    }

    public Shift(Doctor doctor, Room room, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.doctor = doctor;
        this.room = room;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public boolean overlapsWith(LocalDate otherDate, LocalTime otherStartTime, LocalTime otherEndTime) {
        return this.date.equals(otherDate)
                && this.startTime.isBefore(otherEndTime)
                && this.endTime.isAfter(otherStartTime);
    }
}
