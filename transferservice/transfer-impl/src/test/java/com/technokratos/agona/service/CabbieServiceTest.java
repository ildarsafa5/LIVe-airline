package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.enums.CabbieStatus;
import com.technokratos.agona.enums.CarClass;
import com.technokratos.agona.exception.CabbieNotFoundException;
import com.technokratos.agona.mapper.CabbieMapper;
import com.technokratos.agona.mapper.CarMapper;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.repository.CabbieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CabbieServiceTest {

    @Mock private CabbieRepository cabbieRepository;
    @Mock private CabbieMapper cabbieMapper;
    @Mock private CarMapper carMapper;

    private CabbieService service;

    @BeforeEach
    void setUp() {
        service = new CabbieService(cabbieRepository, cabbieMapper, carMapper);
    }

    private CabbieRequest request(UUID id) {
        CabbieRequest r = new CabbieRequest();
        r.setAccountId(id.toString());
        r.setFirstName("A");
        r.setLastName("B");
        r.setPhone("+79990001122");
        r.setCity("Казань");
        r.setPrice(new BigDecimal("500.00"));
        return r;
    }

    private Cabbie entity(UUID id) {
        return Cabbie.builder().id(id).firstName("A").lastName("B")
                .phone("+79990001122").city("Казань")
                .price(new BigDecimal("500.00"))
                .status(CabbieStatus.ACTIVE).build();
    }

    @Test
    void save_rejectsNullAccountId() {
        CabbieRequest req = new CabbieRequest();
        assertThatThrownBy(() -> service.save(req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void save_rejectsExistingAccount() {
        UUID id = UUID.randomUUID();
        when(cabbieRepository.findById(id)).thenReturn(Optional.of(entity(id)));

        assertThatThrownBy(() -> service.save(request(id)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void save_persistsNewCabbie() {
        UUID id = UUID.randomUUID();
        Cabbie mapped = entity(id);
        when(cabbieRepository.findById(id)).thenReturn(Optional.empty());
        when(cabbieMapper.toCabbie(any())).thenReturn(mapped);
        when(cabbieRepository.save(mapped)).thenReturn(mapped);
        CabbieResponse resp = new CabbieResponse();
        when(cabbieMapper.toCabbieResponse(mapped)).thenReturn(resp);

        assertThat(service.save(request(id))).isSameAs(resp);
        assertThat(mapped.getCreatedAt()).isNotNull();
    }

    @Test
    void findById_throwsWhenAbsent() {
        UUID id = UUID.randomUUID();
        when(cabbieRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(CabbieNotFoundException.class);
    }

    @Test
    void findByIdWithHours_throwsWhenAbsent() {
        UUID id = UUID.randomUUID();
        when(cabbieRepository.findByIdWithHours(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByIdWithHours(id))
                .isInstanceOf(CabbieNotFoundException.class);
    }

    @Test
    void update_copiesFields() {
        UUID id = UUID.randomUUID();
        Cabbie existing = entity(id);
        when(cabbieRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cabbieRepository.save(existing)).thenReturn(existing);
        CabbieResponse resp = new CabbieResponse();
        when(cabbieMapper.toCabbieResponse(existing)).thenReturn(resp);

        CabbieRequest req = new CabbieRequest();
        req.setFirstName("Z");
        req.setLastName("Y");
        req.setMiddleName("X");
        req.setPhone("+79992223344");
        req.setPrice(new BigDecimal("700.00"));

        CabbieResponse result = service.update(id, req);

        assertThat(result).isSameAs(resp);
        assertThat(existing.getFirstName()).isEqualTo("Z");
        assertThat(existing.getLastName()).isEqualTo("Y");
        assertThat(existing.getMiddleName()).isEqualTo("X");
        assertThat(existing.getPhone()).isEqualTo("+79992223344");
        assertThat(existing.getPrice()).isEqualByComparingTo("700.00");
    }

    @Test
    void addCar_linksCarToCabbie() {
        UUID id = UUID.randomUUID();
        Cabbie existing = entity(id);
        when(cabbieRepository.findById(id)).thenReturn(Optional.of(existing));
        Car newCar = Car.builder().carClass(CarClass.COMFORT).model("Kia").plateNumber("A1").build();
        when(carMapper.toCar(any())).thenReturn(newCar);

        CarRequest req = new CarRequest();
        req.setCarClass(CarClass.COMFORT);
        req.setModel("Kia");
        req.setPlateNumber("A1");

        service.addCar(id, req);

        assertThat(existing.getCar()).isSameAs(newCar);
        assertThat(newCar.getCabbie()).isSameAs(existing);
        assertThat(newCar.getCreatedAt()).isNotNull();
    }

    @Test
    void deleteCar_clearsLink() {
        UUID id = UUID.randomUUID();
        Cabbie existing = entity(id);
        existing.setCar(Car.builder().build());
        when(cabbieRepository.findById(id)).thenReturn(Optional.of(existing));

        service.deleteCar(id);

        assertThat(existing.getCar()).isNull();
    }

    @Test
    void findByIdWithCar_mapsToResponse() {
        UUID id = UUID.randomUUID();
        Cabbie c = entity(id);
        when(cabbieRepository.findById(id)).thenReturn(Optional.of(c));
        CabbieResponse resp = new CabbieResponse();
        when(cabbieMapper.toCabbieResponse(c)).thenReturn(resp);

        assertThat(service.findByIdWithCar(id)).isSameAs(resp);
    }
}
