package com.technokratos.agona.mapper;


import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.response.CarResponse;
import com.technokratos.agona.model.Car;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CarMapper {

    CarResponse toCarResponse(Car car);

    Car toCar(CarRequest carRequest);

}
