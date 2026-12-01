package com.patika.cohort3.veterinaryapp.service.concretes;

import com.patika.cohort3.veterinaryapp.entity.Animal;
import com.patika.cohort3.veterinaryapp.entity.Appointment;
import com.patika.cohort3.veterinaryapp.entity.Doctor;
import com.patika.cohort3.veterinaryapp.exception.*;
import com.patika.cohort3.veterinaryapp.repository.AppointmentRepository;
import com.patika.cohort3.veterinaryapp.service.abstracts.AnimalService;
import com.patika.cohort3.veterinaryapp.service.abstracts.AppointmentService;
import com.patika.cohort3.veterinaryapp.service.abstracts.DoctorService;
import lombok.RequiredArgsConstructor;
import com.patika.cohort3.veterinaryapp.service.validation.AppointmentValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImp implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;
    private final AnimalService animalService;
    private final AppointmentValidator appointmentValidator;

    @Override
    public Appointment save(Appointment appointment) {
        Doctor doctor = this.doctorService.getById(appointment.getDoctor().getId());
        Animal animal = this.animalService.getById(appointment.getAnimal().getId());
        this.appointmentValidator.validate(appointment.getAppointmentDate(), doctor.getId(), animal.getId(), null);

        appointment.setDoctor(doctor);
        appointment.setAnimal(animal);
        return appointmentRepository.save(appointment);
    }

    @Override
    public Appointment update(Appointment appointment) {
        this.getById(appointment.getId());

        Doctor doctor = this.doctorService.getById(appointment.getDoctor().getId());
        Animal animal = this.animalService.getById(appointment.getAnimal().getId());

        this.appointmentValidator.validate(appointment.getAppointmentDate(), doctor.getId(), animal.getId(), appointment.getId());

        appointment.setDoctor(doctor);
        appointment.setAnimal(animal);
        return this.appointmentRepository.save(appointment);
    }

    @Override
    public boolean delete(Long id) {
        Appointment appointment = this.getById(id);
        this.appointmentRepository.delete(appointment);
        return true;
    }

    @Override
    public Appointment getById(Long id) {
        return this.appointmentRepository.findById(id).orElseThrow(() -> new NotFoundException("No appointment found with ID " + id));
    }

    @Override
    public List<Appointment> findAll() {
        return this.appointmentRepository.findAll();
    }

    @Override
    public List<Appointment> getAppointmentsByAppointmentDateBetweenAndDoctorId(Long id, LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findAppointmentsByAppointmentDateBetweenAndDoctorId(startDate, endDate, id);
    }

    @Override
    public List<Appointment> getAppointmentsByAppointmentDateBetweenAndAnimalId(Long id, LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findAppointmentsByAppointmentDateBetweenAndAnimalId(startDate, endDate, id);
    }

    @Override
    public List<Appointment> getByDoctorId(Long id) {
        return appointmentRepository.findByDoctorId(id);
    }
}
