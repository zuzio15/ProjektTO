package pl.project.doctor;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "doctors")
public class Doctor {
    //TODO
    // zdecydować czy id i pwz osobne (podobnie pesel i id w pacjencie) czy zrobić z tego jedno id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Imie jest wymagane")
    @Column(nullable = false)
    private String firstName;

    @NotBlank(message =  "Nazwisko jest wymagane")
    @Column(nullable = false)
    private String lastName;

    @NotBlank(message = "Numer PWZ jest wymagany")
    @Column(nullable = false, unique = true)
    private String pwzNumber;

    @NotNull(message = "Specjalizacja jest wymagana")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Specialization specialization;

    public Doctor() {
    }

    public Doctor(String firstName, String lastName, String pwzNumber, Specialization specialization) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.pwzNumber = pwzNumber;
        this.specialization = specialization;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPwzNumber() { return pwzNumber; }
    public void setPwzNumber(String pwzNumber) { this.pwzNumber = pwzNumber; }

    public Specialization getSpecialization() { return specialization; }
    public void setSpecialization(Specialization specialization) { this.specialization = specialization; }
}
