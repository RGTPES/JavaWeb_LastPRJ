package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.dto.AdminDashboardStats;
import org.example.javaweb_lastprj.dto.DoctorDashboardItem;
import org.example.javaweb_lastprj.dto.PatientDashboardStats;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;

import java.util.List;

public interface IDashboardService {

    AdminDashboardStats getAdminStats();

    List<DoctorDashboardItem> getTopDoctors();

    PatientDashboardStats getPatientStats(User patient);

    List<Appointment> getRecentPatientAppointments(User patient);

    List<MedicalRecord> getRecentPatientMedicalRecords(User patient);
}
