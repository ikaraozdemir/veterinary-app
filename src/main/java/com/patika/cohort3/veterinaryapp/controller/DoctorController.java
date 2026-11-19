package com.patika.cohort3.veterinaryapp.controller;

import com.patika.cohort3.veterinaryapp.dto.request.doctor.DoctorSaveRequest;
import com.patika.cohort3.veterinaryapp.dto.request.doctor.DoctorUpdateRequest;
import com.patika.cohort3.veterinaryapp.dto.response.doctor.DoctorResponse;
import com.patika.cohort3.veterinaryapp.dto.response.doctor.DoctorSaveResponse;
import com.patika.cohort3.veterinaryapp.entity.Doctor;
import com.patika.cohort3.veterinaryapp.mapper.DoctorMapper;
import com.patika.cohort3.veterinaryapp.result.Result;
import com.patika.cohort3.veterinaryapp.result.ResultData;
import com.patika.cohort3.veterinaryapp.service.abstracts.DoctorService;
import com.patika.cohort3.veterinaryapp.utilities.ResultHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final DoctorMapper doctorMapper;


    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ResultData<DoctorSaveResponse> save(@Valid @RequestBody DoctorSaveRequest request) {
        Doctor saveDoctor = this.doctorMapper.asEntity(request);
        this.doctorService.save(saveDoctor);
        DoctorSaveResponse doctorSaveResponse = this.doctorMapper.mapToSaveResponse(saveDoctor);
        return ResultHelper.created(doctorSaveResponse);
    }

    @PutMapping()
    @ResponseStatus(HttpStatus.OK)
    public ResultData<DoctorResponse> update(@Valid @RequestBody DoctorUpdateRequest request) {
        Doctor updateDoctor = this.doctorMapper.asEntity(request);
        this.doctorService.update(updateDoctor);
        DoctorResponse doctorResponse = this.doctorMapper.mapToResponse(updateDoctor);
        return ResultHelper.success(doctorResponse);
    }

    @GetMapping()
    @ResponseStatus(HttpStatus.OK)
    public ResultData<List<DoctorResponse>> findAll() {
        List<Doctor> doctors = this.doctorService.findAll();
        List<DoctorResponse> responses = this.doctorMapper.mapToResponse(doctors);
        return ResultHelper.success(responses);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResultData<DoctorResponse> findById(@PathVariable Long id) {
        Doctor doctor = this.doctorService.getById(id);
        DoctorResponse response = this.doctorMapper.mapToResponse(doctor);
        return ResultHelper.success(response);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Result delete (@PathVariable("id") Long id) {
        this.doctorService.delete(id);
        return ResultHelper.ok();
    }

}
