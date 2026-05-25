package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import com.technokratos.agona.enums.Day;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.mapper.WorkingHoursMapper;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.WorkingHours;
import com.technokratos.agona.repository.WorkingHoursRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkingHoursService {

    private final WorkingHoursRepository workingHoursRepository;
    private final WorkingHoursMapper workingHoursMapper;
    private final CabbieService cabbieService;

    public WorkingHoursService(CabbieService cabbieService,WorkingHoursRepository workingHoursRepository,WorkingHoursMapper workingHoursMapper) {
        this.workingHoursRepository = workingHoursRepository;
        this.workingHoursMapper = workingHoursMapper;
        this.cabbieService = cabbieService;
    }

    @Transactional(readOnly = true)
    public List<WorkingHoursResponse> getWorkingHoursByCabbieId(UUID accountId) {
        return workingHoursMapper.toResponseList(workingHoursRepository.getWorkingHoursByCabbieId(accountId));
    }

    public void addWorkingHours(UUID accountId, WorkingHoursRequest workingHoursRequest) {
        Cabbie cabbie = cabbieService.findByIdWithHours(accountId);
        List<WorkingHours> workingHours = cabbie.getWorkingHours();
        List<Day> days = workingHours
                .stream()
                .map(s -> s.getDayOfWeek())
                .collect(Collectors.toList());
        if (days.contains(workingHoursRequest.getDayOfWeek())) throw new ValidationException("Day already exists");
        if (workingHoursRequest.getStartTime().isAfter(workingHoursRequest.getEndTime())) {
            throw new ValidationException("Start time is after end time");
        }
        WorkingHours workingHours1 = workingHoursMapper.toWorkingHours(workingHoursRequest);
        workingHours1.setCabbie(cabbie);
        workingHours1.setCreatedAt(Instant.now());
        workingHours.add(workingHours1);
        cabbie.setWorkingHours(workingHours);
    }

    public void deleteById(UUID id) {
        workingHoursRepository.deleteById(id);
    }
}
