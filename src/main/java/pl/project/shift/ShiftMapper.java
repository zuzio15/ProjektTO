package pl.project.shift;

import org.springframework.stereotype.Component;
import pl.project.doctor.DoctorMapper;
import pl.project.doctor.dto.DoctorShiftDto;
import pl.project.room.RoomMapper;
import pl.project.room.dto.RoomShiftDto;
import pl.project.shift.dto.ShiftDetailsDto;
import pl.project.shift.dto.ShiftListItemDto;

@Component
public class ShiftMapper {

    private final DoctorMapper doctorMapper;
    private final RoomMapper roomMapper;

    public ShiftMapper(DoctorMapper doctorMapper, RoomMapper roomMapper) {
        this.doctorMapper = doctorMapper;
        this.roomMapper = roomMapper;
    }

    public ShiftDetailsDto toDetailsDto(Shift shift) {
        return new ShiftDetailsDto(
                shift.getId(),
                doctorMapper.toListItemDto(shift.getDoctor()),
                roomMapper.toListItemDto(shift.getRoom()),
                shift.getDate(),
                shift.getStartTime(),
                shift.getEndTime()
        );
    }

    public ShiftListItemDto toListItemDto(Shift shift) {
        return new ShiftListItemDto(
                shift.getId(),
                doctorMapper.toListItemDto(shift.getDoctor()),
                roomMapper.toListItemDto(shift.getRoom()),
                shift.getDate(),
                shift.getStartTime(),
                shift.getEndTime()
        );
    }

    public DoctorShiftDto toDoctorShiftDto(Shift shift) {
        return new DoctorShiftDto(
                shift.getId(),
                roomMapper.toListItemDto(shift.getRoom()),
                shift.getDate(),
                shift.getStartTime(),
                shift.getEndTime()
        );
    }

    public RoomShiftDto toRoomShiftDto(Shift shift) {
        return new RoomShiftDto(
                shift.getId(),
                doctorMapper.toListItemDto(shift.getDoctor()),
                shift.getDate(),
                shift.getStartTime(),
                shift.getEndTime()
        );
    }
}
