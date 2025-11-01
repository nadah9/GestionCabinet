package com.example.GestionCabinet.user.repository;

import com.example.GestionCabinet.user.model.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    @Query("SELECT c FROM Consultation c WHERE c.patient.id = :patientId ORDER BY c.date DESC")
    List<Consultation> findByPatientId(@Param("patientId") Long patientId);
}