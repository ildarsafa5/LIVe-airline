package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.dtos.response.CarResponse;
import com.technokratos.agona.dtos.response.TransferResponse;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import com.technokratos.agona.enums.*;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.model.TransferOrder;
import com.technokratos.agona.model.WorkingHours;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransferMappersTest {

    private final CabbieMapper cabbieMapper = new CabbieMapperImpl();
    private final CarMapper carMapper = new CarMapperImpl();
    private final WorkingHoursMapper workingHoursMapper = new WorkingHoursMapperImpl();
    private final TransferMapper transferMapper = new TransferMapper();

    @Test
    void cabbieMapper_roundTripWithIdAlias() {
        CabbieRequest req = new CabbieRequest();
        UUID id = UUID.randomUUID();
        req.setAccountId(id.toString());
        req.setFirstName("Иван");
        req.setLastName("Иванов");
        req.setPhone("+79991234567");
        req.setCity("Казань");
        req.setPrice(new BigDecimal("500.00"));

        Cabbie c = cabbieMapper.toCabbie(req);
        assertThat(c.getId()).isEqualTo(id);
        assertThat(c.getFirstName()).isEqualTo("Иван");
        assertThat(c.getPrice()).isEqualByComparingTo("500.00");

        Cabbie entity = Cabbie.builder()
                .id(UUID.randomUUID())
                .firstName("A").lastName("B").phone("+71111111111").city("Москва")
                .price(BigDecimal.TEN).status(CabbieStatus.ACTIVE).build();
        CabbieResponse resp = cabbieMapper.toCabbieResponse(entity);
        assertThat(resp.getAccountId()).isEqualTo(entity.getId());
        assertThat(resp.getFirstName()).isEqualTo("A");

        assertThat(cabbieMapper.toCabbie(null)).isNull();
        assertThat(cabbieMapper.toCabbieResponse(null)).isNull();
    }

    @Test
    void carMapper_roundTrip() {
        CarRequest req = new CarRequest();
        req.setCarClass(CarClass.COMFORT);
        req.setModel("Kia Rio");
        req.setPlateNumber("A123BC777");

        Car c = carMapper.toCar(req);
        assertThat(c.getCarClass()).isEqualTo(CarClass.COMFORT);
        assertThat(c.getModel()).isEqualTo("Kia Rio");
        assertThat(c.getPlateNumber()).isEqualTo("A123BC777");

        Car entity = Car.builder().id(UUID.randomUUID()).carClass(CarClass.BUSINESS)
                .model("BMW").plateNumber("X777").build();
        CarResponse resp = carMapper.toCarResponse(entity);
        assertThat(resp.getCarClass()).isEqualTo(CarClass.BUSINESS);
        assertThat(resp.getModel()).isEqualTo("BMW");

        assertThat(carMapper.toCar(null)).isNull();
        assertThat(carMapper.toCarResponse(null)).isNull();
    }

    @Test
    void workingHoursMapper_roundTrip() {
        WorkingHoursRequest req = new WorkingHoursRequest();
        req.setDayOfWeek(Day.MONDAY);
        req.setStartTime(LocalTime.of(8, 0));
        req.setEndTime(LocalTime.of(20, 0));

        WorkingHours wh = workingHoursMapper.toWorkingHours(req);
        assertThat(wh.getDayOfWeek()).isEqualTo(Day.MONDAY);
        assertThat(wh.getStartTime()).isEqualTo(LocalTime.of(8, 0));
        assertThat(wh.getEndTime()).isEqualTo(LocalTime.of(20, 0));

        WorkingHours entity = WorkingHours.builder().id(UUID.randomUUID())
                .dayOfWeek(Day.FRIDAY).startTime(LocalTime.NOON).endTime(LocalTime.of(18, 0)).build();
        WorkingHoursResponse resp = workingHoursMapper.toResponse(entity);
        assertThat(resp.getDayOfWeek()).isEqualTo(Day.FRIDAY);

        List<WorkingHoursResponse> list = workingHoursMapper.toResponseList(List.of(entity));
        assertThat(list).hasSize(1);

        assertThat(workingHoursMapper.toWorkingHours(null)).isNull();
        assertThat(workingHoursMapper.toResponse(null)).isNull();
        assertThat(workingHoursMapper.toResponseList(null)).isNull();
    }

    @Test
    void transferMapper_assemblesCabbieCarAndZonedTime() {
        Cabbie cabbie = Cabbie.builder()
                .id(UUID.randomUUID())
                .firstName("Иван").lastName("Иванов").phone("+79991234567")
                .city("Казань").price(BigDecimal.TEN).status(CabbieStatus.ACTIVE).build();
        Car car = Car.builder().id(UUID.randomUUID()).cabbie(cabbie).carClass(CarClass.COMFORT)
                .model("Kia").plateNumber("A123").build();

        TransferOrder order = TransferOrder.builder()
                .id(UUID.randomUUID())
                .clientAccountId(UUID.randomUUID())
                .userEmail("u@x.ru")
                .bookingId(UUID.randomUUID())
                .cabbie(cabbie)
                .car(car)
                .direction(TransferDirection.TO_AIRPORT)
                .address("Ул. Баумана, 1")
                .city("Казань")
                .airportCode("KZN")
                .scheduledOffset("+03:00")
                .carClass(CarClass.COMFORT)
                .scheduledAt(Instant.parse("2026-06-01T09:00:00Z"))
                .price(new BigDecimal("500.00"))
                .status(TransferStatus.CONFIRMED)
                .build();

        TransferResponse r = transferMapper.toResponse(order);
        assertThat(r.getCabbieFirstName()).isEqualTo("Иван");
        assertThat(r.getCarModel()).isEqualTo("Kia");
        assertThat(r.getPlateNumber()).isEqualTo("A123");
        assertThat(r.getAirportCode()).isEqualTo("KZN");
        assertThat(r.getDirection()).isEqualTo(TransferDirection.TO_AIRPORT);
        assertThat(r.getStatus()).isEqualTo(TransferStatus.CONFIRMED);
        assertThat(r.getScheduledAt().getOffset().getTotalSeconds()).isEqualTo(3 * 3600);
    }
}
