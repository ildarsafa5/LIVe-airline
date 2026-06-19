package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import com.technokratos.agona.enums.CabbieStatus;
import com.technokratos.agona.enums.Day;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.mapper.WorkingHoursMapper;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.WorkingHours;
import com.technokratos.agona.repository.WorkingHoursRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkingHoursServiceTest {

    @Mock private WorkingHoursRepository workingHoursRepository;
    @Mock private WorkingHoursMapper workingHoursMapper;
    @Mock private CabbieService cabbieService;

    private WorkingHoursService service;

    @BeforeEach
    void setUp() {
        service = new WorkingHoursService(cabbieService, workingHoursRepository, workingHoursMapper);
    }

    private Cabbie cabbie() {
        return Cabbie.builder()
                .id(UUID.randomUUID())
                .firstName("A").lastName("B").phone("+79990001122").city("Казань")
                .price(BigDecimal.TEN).status(CabbieStatus.ACTIVE)
                .workingHours(new ArrayList<>())
                .build();
    }

    @Test
    void getByCabbieId_delegatesAndMaps() {
        UUID id = UUID.randomUUID();
        List<WorkingHours> entities = List.of(WorkingHours.builder().dayOfWeek(Day.MONDAY).build());
        List<WorkingHoursResponse> responses = List.of(new WorkingHoursResponse());
        when(workingHoursRepository.getWorkingHoursByCabbieId(id)).thenReturn(entities);
        when(workingHoursMapper.toResponseList(entities)).thenReturn(responses);

        assertThat(service.getWorkingHoursByCabbieId(id)).isSameAs(responses);
    }

    @Test
    void addWorkingHours_rejectsDuplicateDay() {
        UUID id = UUID.randomUUID();
        Cabbie c = cabbie();
        c.getWorkingHours().add(WorkingHours.builder().dayOfWeek(Day.MONDAY).build());
        when(cabbieService.findByIdWithHours(id)).thenReturn(c);

        WorkingHoursRequest req = new WorkingHoursRequest();
        req.setDayOfWeek(Day.MONDAY);
        req.setStartTime(LocalTime.of(8, 0));
        req.setEndTime(LocalTime.of(20, 0));

        assertThatThrownBy(() -> service.addWorkingHours(id, req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void addWorkingHours_rejectsStartAfterEnd() {
        UUID id = UUID.randomUUID();
        when(cabbieService.findByIdWithHours(id)).thenReturn(cabbie());

        WorkingHoursRequest req = new WorkingHoursRequest();
        req.setDayOfWeek(Day.TUESDAY);
        req.setStartTime(LocalTime.of(20, 0));
        req.setEndTime(LocalTime.of(8, 0));

        assertThatThrownBy(() -> service.addWorkingHours(id, req))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void addWorkingHours_appendsToCabbie() {
        UUID id = UUID.randomUUID();
        Cabbie c = cabbie();
        when(cabbieService.findByIdWithHours(id)).thenReturn(c);

        WorkingHoursRequest req = new WorkingHoursRequest();
        req.setDayOfWeek(Day.WEDNESDAY);
        req.setStartTime(LocalTime.of(9, 0));
        req.setEndTime(LocalTime.of(18, 0));
        WorkingHours mapped = WorkingHours.builder().dayOfWeek(Day.WEDNESDAY)
                .startTime(LocalTime.of(9, 0)).endTime(LocalTime.of(18, 0)).build();
        when(workingHoursMapper.toWorkingHours(req)).thenReturn(mapped);

        service.addWorkingHours(id, req);

        assertThat(c.getWorkingHours()).contains(mapped);
        assertThat(mapped.getCabbie()).isSameAs(c);
        assertThat(mapped.getCreatedAt()).isNotNull();
    }

    @Test
    void deleteById_callsRepo() {
        UUID id = UUID.randomUUID();
        service.deleteById(id);
        verify(workingHoursRepository).deleteById(id);
    }
}
