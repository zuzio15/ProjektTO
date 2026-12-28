package pl.project.shift;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.project.shift.dto.CreateShiftDto;
import pl.project.shift.dto.ShiftDetailsDto;
import pl.project.shift.dto.ShiftListItemDto;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
public class ShiftController {

    private final ShiftService shiftService;
    private final ShiftMapper shiftMapper;

    public ShiftController(ShiftService shiftService, ShiftMapper shiftMapper) {
        this.shiftService = shiftService;
        this.shiftMapper = shiftMapper;
    }

    @GetMapping
    public List<ShiftListItemDto> getAll() {
        return shiftService.getAllShifts().stream()
                .map(shiftMapper::toListItemDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ShiftDetailsDto getById(@PathVariable Long id) {
        return shiftMapper.toDetailsDto(shiftService.getShiftById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftDetailsDto create(@Valid @RequestBody CreateShiftDto createShiftDto) {
        Shift created = shiftService.addShift(
                createShiftDto.doctorId(),
                createShiftDto.roomId(),
                createShiftDto.date(),
                createShiftDto.startTime(),
                createShiftDto.endTime()
        );
        return shiftMapper.toDetailsDto(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        shiftService.deleteShift(id);
    }
}
