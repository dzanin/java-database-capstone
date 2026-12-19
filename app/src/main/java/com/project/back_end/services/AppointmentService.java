package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;

import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

import jakarta.transaction.Transactional;

@org.springframework.stereotype.Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final Service service;
    private final TokenService tokenService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            Service service,
            TokenService tokenService,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.service = service;
        this.tokenService = tokenService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /*
     * Book Appointment
     */
    @Transactional
    public int bookAppointment(Appointment appointment) {

        try {

            appointmentRepository.save(appointment);

            return 1;

        } catch (Exception ex) {

            return 0;
        }
    }

    /*
     * Update Appointment
     */
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(
            Appointment appointment) {

        try {

            if (appointment.getId() == null ||
                    appointment.getPatient() == null ||
                    appointment.getPatient().getId() == null ||
                    appointment.getDoctor() == null ||
                    appointment.getDoctor().getId() == null ||
                    appointment.getAppointmentTime() == null) {

                return ResponseEntity.badRequest().body(
                        Map.of("message", "Invalid appointment data")
                );
            }

            Optional<Appointment> existingAppointment =
                    appointmentRepository.findById(
                            appointment.getId()
                    );

            if (existingAppointment.isEmpty()) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Appointment not found"
                        ));
            }

            Appointment existing = existingAppointment.get();

            if (!existing.getPatient().getId().equals(
                    appointment.getPatient().getId())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "Patient ID does not match"
                        ));
            }

            if (existing.getStatus() != 0) {

                return ResponseEntity.badRequest().body(
                        Map.of(
                                "message",
                                "Only scheduled appointments can be updated"
                        )
                );
            }

            if (appointment.getAppointmentTime().isBefore(
                    LocalDateTime.now())) {

                return ResponseEntity.badRequest().body(
                        Map.of(
                                "message",
                                "Appointment time must be in the future"
                        )
                );
            }

            Optional<Doctor> doctor =
                    doctorRepository.findById(
                            appointment.getDoctor().getId()
                    );

            if (doctor.isEmpty()) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Doctor not found"
                        ));
            }

            /*
             * Check doctor availability.
             * Exclude the current appointment from conflicts.
             */
            LocalDateTime requestedTime =
                    appointment.getAppointmentTime();

            LocalDateTime start =
                    requestedTime.toLocalDate().atStartOfDay();

            LocalDateTime end =
                    start.plusDays(1);

            List<Appointment> appointments =
                    appointmentRepository
                            .findByDoctorIdAndAppointmentTimeBetween(
                                    doctor.get().getId(),
                                    start,
                                    end
                            );

            boolean conflict = appointments.stream()
                    .filter(a -> !a.getId().equals(existing.getId()))
                    .filter(a -> a.getStatus() == 0)
                    .anyMatch(a ->
                            a.getAppointmentTime().isBefore(
                                    requestedTime.plusHours(1)
                            )
                                    &&
                                    a.getAppointmentTime()
                                            .plusHours(1)
                                            .isAfter(requestedTime)
                    );

            if (conflict) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of(
                                "message",
                                "Appointment slot unavailable"
                        ));
            }

            boolean available = doctor.get()
                    .getAvailableTimes()
                    .stream()
                    .anyMatch(slot ->
                            slot.startsWith(
                                    requestedTime.toLocalTime().toString()
                            )
                    );

            if (!available) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of(
                                "message",
                                "Doctor is not available at this time"
                        ));
            }

            existing.setDoctor(doctor.get());
            existing.setAppointmentTime(requestedTime);

            appointmentRepository.save(existing);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Appointment updated successfully"
                    )
            );

        } catch (Exception ex) {

            return ResponseEntity
                    .internalServerError()
                    .body(Map.of(
                            "message",
                            "Some internal error occurred"
                    ));
        }
    }

    /*
     * Cancel Appointment
     */
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(
            long id,
            String token) {

        try {

            String email =
                    tokenService.extractIdentifier(token);

            Patient patient =
                    patientRepository.findByEmail(email);

            if (patient == null) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid patient"
                        ));
            }

            Optional<Appointment> appointment =
                    appointmentRepository.findById(id);

            if (appointment.isEmpty()) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Appointment not found"
                        ));
            }

            Appointment existing = appointment.get();

            if (!existing.getPatient().getId().equals(
                    patient.getId())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "You cannot cancel another patient's appointment"
                        ));
            }

            if (existing.getStatus() != 0) {

                return ResponseEntity.badRequest().body(
                        Map.of(
                                "message",
                                "Only scheduled appointments can be cancelled"
                        )
                );
            }

            appointmentRepository.delete(existing);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Appointment cancelled successfully"
                    )
            );

        } catch (Exception ex) {

            return ResponseEntity
                    .internalServerError()
                    .body(Map.of(
                            "message",
                            "Some internal error occurred"
                    ));
        }
    }

    /*
     * Get Appointments
     */
    @Transactional
    public Map<String, Object> getAppointment(
            String patientName,
            LocalDate date,
            String token) {

        Map<String, Object> result = new HashMap<>();

        try {

            String email =
                    tokenService.extractIdentifier(token);

            Doctor doctor =
                    doctorRepository.findByEmail(email);

            if (doctor == null) {
                result.put("appointments", List.of());
                return result;
            }

            LocalDateTime start =
                    date.atStartOfDay();

            LocalDateTime end =
                    start.plusDays(1);

            List<Appointment> appointments;

            if (patientName == null ||
                    patientName.equals("null")) {

                appointments =
                        appointmentRepository
                                .findByDoctorIdAndAppointmentTimeBetween(
                                        doctor.getId(),
                                        start,
                                        end
                                );

            } else {

                appointments =
                        appointmentRepository
                                .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                                        doctor.getId(),
                                        patientName,
                                        start,
                                        end
                                );
            }

            result.put("appointments", appointments);

        } catch (Exception ex) {

            result.put("appointments", List.of());
        }

        return result;
    }

    /*
     * Change Appointment Status
     */
    @Transactional
    public void changeStatus(
            int status,
            long id) {

        appointmentRepository.updateStatus(
                status,
                id
        );
    }
}