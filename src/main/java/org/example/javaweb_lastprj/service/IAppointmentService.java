package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.dto.AppointmentBookingRequest;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.Specialty;
import org.example.javaweb_lastprj.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IAppointmentService {

    List<Specialty> findAllSpecialties();

    List<Doctor> findDoctors(Long specialtyId);

    Appointment bookAppointment(AppointmentBookingRequest request, User patient);

    List<Appointment> findPatientAppointments(User patient);

    Page<Appointment> findPatientAppointments(User patient, Pageable pageable);

    List<Appointment> findPendingAppointmentsForDoctor(User doctorUser);

    Page<Appointment> findPendingAppointmentsForDoctor(User doctorUser, Pageable pageable);

    void cancelAppointment(Long appointmentId, User patient);
}
