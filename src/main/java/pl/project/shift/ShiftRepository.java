package pl.project.shift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    List<Shift> findAllByOrderByDateAscStartTimeAsc();

    List<Shift> findByDoctorIdOrderByDateAscStartTimeAsc(Long doctorId);

    List<Shift> findByRoomIdOrderByDateAscStartTimeAsc(Long roomId);

    boolean existsByDoctorId(Long doctorId);

    boolean existsByRoomId(Long roomId);

    @Query("""
            SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
            FROM Shift s
            WHERE s.doctor.id = :doctorId
              AND s.date = :date
              AND s.startTime < :endTime
              AND s.endTime > :startTime
            """)
    boolean existsDoctorConflict(
            @Param("doctorId") Long doctorId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

    @Query("""
            SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
            FROM Shift s
            WHERE s.room.id = :roomId
              AND s.date = :date
              AND s.startTime < :endTime
              AND s.endTime > :startTime
            """)
    boolean existsRoomConflict(
            @Param("roomId") Long roomId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
}
