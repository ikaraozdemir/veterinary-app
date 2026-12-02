package com.patika.cohort3.veterinaryapp;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import com.patika.cohort3.veterinaryapp.repository.AppointmentRepository;
import com.patika.cohort3.veterinaryapp.repository.DoctorRepository;
import com.patika.cohort3.veterinaryapp.service.validation.AppointmentValidator;
import org.mockito.InjectMocks;
import com.patika.cohort3.veterinaryapp.exception.DateValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class AppointmentValidatorTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private DoctorRepository doctorRepository;
    @InjectMocks private AppointmentValidator appointmentValidator;

    private static final Long DOCTOR_ID = 10L;
private static final Long ANIMAL_ID = 20L;
private static final LocalDateTime VALID_DATE = LocalDateTime.of(2030, 1, 15, 10, 0);


    @Test
    void validate_WhenMinuteIsNotZero_ShouldThrowDateValidationException() {
        
        LocalDateTime invalidDate = LocalDateTime.of(2030, 1, 15, 10, 15); 

        DateValidationException ex = assertThrows(DateValidationException.class, () -> appointmentValidator.validate(invalidDate, DOCTOR_ID, ANIMAL_ID, null));
        assertEquals("Appointment cannot be scheduled. The time must be at the start of the hour.", ex.getMessage());

        verifyNoInteractions(appointmentRepository,doctorRepository);

    }


    

}
