package com.patika.cohort3.veterinaryapp.service.validation;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

import com.patika.cohort3.veterinaryapp.entity.Appointment;
import com.patika.cohort3.veterinaryapp.exception.AlreadyExistsException;
import com.patika.cohort3.veterinaryapp.exception.DateValidationException;
import com.patika.cohort3.veterinaryapp.exception.DoctorNotAvailableException;
import com.patika.cohort3.veterinaryapp.repository.AppointmentRepository;
import com.patika.cohort3.veterinaryapp.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AppointmentValidator {

    /** Appointments start on the hour, from OPENING_HOUR:00 until the last slot before CLOSING_HOUR:00. */
    private static final int OPENING_HOUR = 9;
    private static final int CLOSING_HOUR = 19;

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public void validate(LocalDateTime date, Long doctorId, Long animalId, Long excludeAppointmentId) {

        if (date.getMinute() != 0) {
            throw new DateValidationException(
                    "Appointment cannot be scheduled. The time must be at the start of the hour.");
        }

        if (date.getHour() < OPENING_HOUR || date.getHour() >= CLOSING_HOUR) {
            throw new DateValidationException(
                    "Appointment cannot be scheduled. " +
                            "The requested appointment time falls outside of our working hours for this doctor.");
        }

        this.doctorRepository.findByIdAndAvailableDatesDate(doctorId, date.toLocalDate())
                .orElseThrow(() -> new DoctorNotAvailableException("The doctor is not working on the specified day."));

        if (isConflict(appointmentRepository.findAppointmentByAppointmentDateAndDoctorId(date, doctorId),
                excludeAppointmentId)) {
            throw new AlreadyExistsException(
                    "An appointment has already been scheduled for this date and time for this doctor.");
        }

        if (isConflict(appointmentRepository.findAppointmentByAppointmentDateAndAnimalId(date, animalId),
                excludeAppointmentId)) {
            throw new AlreadyExistsException(
                    "An appointment has already been scheduled for this date and time for this animal.");
        }
    }

    private boolean isConflict(Optional<Appointment> found, Long excludeId) {
        return found.isPresent() && (excludeId == null || !found.get().getId().equals(excludeId));
    }
}
