package com.patika.cohort3.veterinaryapp;

import com.patika.cohort3.veterinaryapp.entity.Animal;
import com.patika.cohort3.veterinaryapp.entity.Appointment;
import com.patika.cohort3.veterinaryapp.entity.Doctor;
import com.patika.cohort3.veterinaryapp.exception.AlreadyExistsException;
import com.patika.cohort3.veterinaryapp.repository.AppointmentRepository;
import com.patika.cohort3.veterinaryapp.service.abstracts.AnimalService;
import com.patika.cohort3.veterinaryapp.service.abstracts.DoctorService;
import com.patika.cohort3.veterinaryapp.service.concretes.AppointmentServiceImp;
import com.patika.cohort3.veterinaryapp.service.validation.AppointmentValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The appointment rules themselves are tested in AppointmentValidatorTest (#9).
 * Here we only check that the service hands the right values to the validator.
 */
@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private DoctorService doctorService;
    @Mock private AnimalService animalService;
    @Mock private AppointmentValidator appointmentValidator;

    @InjectMocks
    private AppointmentServiceImp appointmentService;

    private Doctor doctor;
    private Animal animal;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        doctor = new Doctor();
        doctor.setId(10L);

        animal = new Animal();
        animal.setId(20L);

        appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setAnimal(animal);
        appointment.setAppointmentDate(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0));

        when(doctorService.getById(10L)).thenReturn(doctor);
        when(animalService.getById(20L)).thenReturn(animal);
    }

    @Test
    void save_ShouldValidateWithoutExcludedId() {
        appointmentService.save(appointment);

        verify(appointmentValidator).validate(appointment.getAppointmentDate(), 10L, 20L, null);
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void update_ShouldValidateWithItsOwnId() {
        appointment.setId(1L);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        appointmentService.update(appointment);

        verify(appointmentValidator).validate(appointment.getAppointmentDate(), 10L, 20L, 1L);
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void save_WhenValidatorRejects_ShouldNotSave() {
        doThrow(new AlreadyExistsException("conflict"))
                .when(appointmentValidator).validate(any(), any(), any(), any());

        assertThrows(AlreadyExistsException.class, () -> appointmentService.save(appointment));

        verify(appointmentRepository, never()).save(any());
    }
}
