package pl.project.shift;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    List<Shift> findAllByOrderByDateAscStartTimeAsc();

    List<Shift> findByDoctorIdOrderByDateAscStartTimeAsc(Long doctorId);

    List<Shift> findByRoomIdOrderByDateAscStartTimeAsc(Long roomId);

    List<Shift> findByDoctorIdAndDate(Long doctorId, LocalDate date);

    List<Shift> findByRoomIdAndDate(Long roomId, LocalDate date);

    boolean existsByDoctorId(Long doctorId);

    boolean existsByRoomId(Long roomId);
}
