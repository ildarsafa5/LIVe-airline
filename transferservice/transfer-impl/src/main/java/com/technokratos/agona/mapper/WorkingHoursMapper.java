package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import com.technokratos.agona.model.WorkingHours;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WorkingHoursMapper {

    WorkingHoursResponse toResponse(WorkingHours workingHours);

    List<WorkingHoursResponse> toResponseList(List<WorkingHours> workingHoursList);

    WorkingHours toWorkingHours(WorkingHoursRequest workingHoursRequest);

}
