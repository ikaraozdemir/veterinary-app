package com.patika.cohort3.veterinaryapp;

import java.time.LocalDateTime;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import com.patika.cohort3.veterinaryapp.repository.AppointmentRepository;
import com.patika.cohort3.veterinaryapp.repository.DoctorRepository;
import com.patika.cohort3.veterinaryapp.service.validation.AppointmentValidator;
import org.mockito.InjectMocks;

import com.patika.cohort3.veterinaryapp.entity.Doctor;
import com.patika.cohort3.veterinaryapp.exception.DateValidationException;
import com.patika.cohort3.veterinaryapp.exception.DoctorNotAvailableException;
import com.patika.cohort3.veterinaryapp.exception.AlreadyExistsException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Optional;
import com.patika.cohort3.veterinaryapp.entity.Appointment;

@ExtendWith(MockitoExtension.class)
public class AppointmentValidatorTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @InjectMocks
    private AppointmentValidator appointmentValidator;

    private static final Long DOCTOR_ID = 10L;
    private static final Long ANIMAL_ID = 20L;
    private static final LocalDateTime VALID_DATE = LocalDateTime.of(2030, 1, 15, 10, 0);

    @Test
    void validate_WhenMinuteIsNotZero_ShouldThrowDateValidationException() {

        LocalDateTime invalidDate = LocalDateTime.of(2030, 1, 15, 10, 15);

        DateValidationException ex = assertThrows(DateValidationException.class,
                () -> appointmentValidator.validate(invalidDate, DOCTOR_ID, ANIMAL_ID, null));
        assertEquals("Appointment cannot be scheduled. The time must be at the start of the hour.", ex.getMessage());

        verifyNoInteractions(appointmentRepository, doctorRepository);
    }

    @ParameterizedTest
    @ValueSource(ints = { 8, 19 })
    void validate_WhenHourIsOutsideWorkingHours_ShouldThrowDateValidationException(int hour) {
        LocalDateTime invalidDate = LocalDateTime.of(2030, 1, 15, hour, 0);
        DateValidationException ex = assertThrows(DateValidationException.class,
                () -> appointmentValidator.validate(invalidDate, DOCTOR_ID, ANIMAL_ID, null));
        assertEquals("Appointment cannot be scheduled. " +
                "The requested appointment time falls outside of our working hours for this doctor.", ex.getMessage());

        verifyNoInteractions(appointmentRepository, doctorRepository);
    }

    @ParameterizedTest
    @ValueSource(ints = { 9, 18 })
    void validate_WhenHourIsWithinWorkingHours_ShouldNotThrow(int hour) {
        LocalDateTime validDate = LocalDateTime.of(2030, 1, 15, hour, 0);

        when(doctorRepository.findByIdAndAvailableDatesDate(DOCTOR_ID, validDate.toLocalDate()))
                .thenReturn(Optional.of(new Doctor()));

        assertDoesNotThrow(() -> appointmentValidator.validate(validDate, DOCTOR_ID, ANIMAL_ID, null));
    }

    @Test
    void validate_WhenDoctorIsNotAvailable_ShouldThrowDoctorNotAvailableException() {
        when(doctorRepository.findByIdAndAvailableDatesDate(DOCTOR_ID, VALID_DATE.toLocalDate()))
                .thenReturn(Optional.empty());

        DoctorNotAvailableException ex = assertThrows(DoctorNotAvailableException.class,
                () -> appointmentValidator.validate(VALID_DATE, DOCTOR_ID, ANIMAL_ID, null));
        assertEquals("The doctor is not working on the specified day.", ex.getMessage());

        verifyNoInteractions(appointmentRepository);
    }

    @Test 
    void validate_WhenDoctorHasConflict_ShouldThrowAlreadyExistsException() {
        when(doctorRepository.findByIdAndAvailableDatesDate(DOCTOR_ID, VALID_DATE.toLocalDate()))
                .thenReturn(Optional.of(new Doctor()));
        when(appointmentRepository.findAppointmentByAppointmentDateAndDoctorId(VALID_DATE, DOCTOR_ID))
                .thenReturn(Optional.of(new Appointment()));

        AlreadyExistsException ex = assertThrows(
                AlreadyExistsException.class,
                () -> appointmentValidator.validate(VALID_DATE, DOCTOR_ID, ANIMAL_ID, null));
        assertEquals("An appointment has already been scheduled for this date and time for this doctor.",
                ex.getMessage());

        verify(appointmentRepository, never()).findAppointmentByAppointmentDateAndAnimalId(any(), any());
    }

    @Test
    void validate_WhenAppointmentIsSameAsExcluded_ShouldNotThrow() {
        when(doctorRepository.findByIdAndAvailableDatesDate(DOCTOR_ID, VALID_DATE.toLocalDate()))
                .thenReturn(Optional.of(new Doctor()));
        Appointment existingAppointment = new Appointment();
        existingAppointment.setId(1L);
        when(appointmentRepository.findAppointmentByAppointmentDateAndDoctorId(VALID_DATE, DOCTOR_ID))
                .thenReturn(Optional.of(existingAppointment));

        assertDoesNotThrow(() -> appointmentValidator.validate(VALID_DATE, DOCTOR_ID, ANIMAL_ID, 1L));
    }

    @Test 
    void validate_WhenOnlyAnimalHasConflict_ShouldThrowAlreadyExistsException() {
        when(doctorRepository.findByIdAndAvailableDatesDate(DOCTOR_ID, VALID_DATE.toLocalDate()))
                .thenReturn(Optional.of(new Doctor()));
        when(appointmentRepository.findAppointmentByAppointmentDateAndDoctorId(VALID_DATE, DOCTOR_ID))
                .thenReturn(Optional.empty());
        when(appointmentRepository.findAppointmentByAppointmentDateAndAnimalId(VALID_DATE, ANIMAL_ID))
                .thenReturn(Optional.of(new Appointment()));

        AlreadyExistsException ex = assertThrows(
                AlreadyExistsException.class,
                () -> appointmentValidator.validate(VALID_DATE, DOCTOR_ID, ANIMAL_ID, null));
        assertEquals("An appointment has already been scheduled for this date and time for this animal.",
                ex.getMessage());
    }

    @Test 
    void validate_WhenAllRulesPass_ShouldNotThrow() {
        when(doctorRepository.findByIdAndAvailableDatesDate(DOCTOR_ID, VALID_DATE.toLocalDate()))
                .thenReturn(Optional.of(new Doctor()));

        assertDoesNotThrow(() -> appointmentValidator.validate(VALID_DATE, DOCTOR_ID, ANIMAL_ID, null));
    }
}
