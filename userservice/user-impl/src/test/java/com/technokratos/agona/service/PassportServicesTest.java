package com.technokratos.agona.service;

import com.technokratos.agona.model.Passport;
import com.technokratos.agona.model.TravelPassport;
import com.technokratos.agona.repository.PassportRepository;
import com.technokratos.agona.repository.TravelPassportRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PassportServicesTest {

    @Nested
    class PassportServiceTest {
        @Mock private PassportRepository repo;
        @InjectMocks private PassportService service;

        @Test
        void saveSetsCreatedAt() {
            Passport p = new Passport();
            when(repo.save(p)).thenReturn(p);

            Passport saved = service.save(p);

            assertThat(saved.getCreatedAt()).isNotNull();
            verify(repo).save(p);
        }

        @Test
        void deleteCallsRepo() {
            UUID id = UUID.randomUUID();
            service.delete(id);
            verify(repo).deleteById(id);
        }

        @Test
        void updateCopiesFieldsAndSetsUpdatedAt() {
            Passport target = new Passport();
            target.setSeries("1111");
            Passport source = new Passport();
            source.setSeries("2222");
            source.setNumber("999999");
            source.setDateOfIssue(LocalDate.of(2020, 1, 1));

            Passport result = service.update(target, source);

            assertThat(result.getSeries()).isEqualTo("2222");
            assertThat(result.getNumber()).isEqualTo("999999");
            assertThat(result.getDateOfIssue()).isEqualTo(LocalDate.of(2020, 1, 1));
            assertThat(result.getUpdatedAt()).isNotNull();
        }
    }

    @Nested
    class TravelPassportServiceTest {
        @Mock private TravelPassportRepository repo;
        @InjectMocks private TravelPassportService service;

        @Test
        void saveSetsCreatedAt() {
            TravelPassport tp = new TravelPassport();
            when(repo.save(tp)).thenReturn(tp);

            TravelPassport saved = service.save(tp);

            assertThat(saved.getCreatedAt()).isNotNull();
            verify(repo).save(tp);
        }

        @Test
        void deleteCallsRepo() {
            UUID id = UUID.randomUUID();
            service.delete(id);
            verify(repo).deleteById(id);
        }

        @Test
        void updateCopiesAllFields() {
            TravelPassport target = new TravelPassport();
            TravelPassport source = new TravelPassport();
            source.setSeries("11");
            source.setNumber("1234567");
            source.setDateOfIssue(LocalDate.of(2020, 1, 1));
            source.setDateOfExpiry(LocalDate.of(2030, 1, 1));

            TravelPassport result = service.update(target, source);

            assertThat(result.getSeries()).isEqualTo("11");
            assertThat(result.getNumber()).isEqualTo("1234567");
            assertThat(result.getDateOfIssue()).isEqualTo(LocalDate.of(2020, 1, 1));
            assertThat(result.getDateOfExpiry()).isEqualTo(LocalDate.of(2030, 1, 1));
            assertThat(result.getUpdatedAt()).isNotNull();
        }
    }
}
