package com.technokratos.agona.repository;

import com.technokratos.agona.model.WorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, UUID> {

    List<WorkingHours> getWorkingHoursByCabbieId(UUID accountId);
}
