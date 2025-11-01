package com.example.GestionCabinet.user.service;

import com.example.GestionCabinet.user.model.Consultation;
import com.example.GestionCabinet.user.model.Patient;
import com.example.GestionCabinet.user.repository.ConsultationRepository;
import com.example.GestionCabinet.user.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final PatientRepository patientRepository;

    public ConsultationService(ConsultationRepository consultationRepository,
                               PatientRepository patientRepository) {
        this.consultationRepository = consultationRepository;
        this.patientRepository = patientRepository;
    }

    public List<Consultation> getByPatientId(Long patientId) {
        return consultationRepository.findByPatientId(patientId);
    }

    public List<Consultation> getAllConsultations() {
        List<Consultation> consultations = consultationRepository.findAll();
        consultations.sort(Comparator.comparing(Consultation::getDate).reversed());
        return consultations;
    }

    @Transactional
    public Consultation save(Consultation consultation) {
        // Validation et initialisation des valeurs par défaut
        validateAndInitializeConsultation(consultation);

        // Si un patient est associé, vérifier qu'il existe
        if (consultation.getPatient() != null && consultation.getPatient().getId() != null) {
            Patient patient = patientRepository.findById(consultation.getPatient().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Patient associé introuvable"));
            consultation.setPatient(patient);
        }

        return consultationRepository.save(consultation);
    }

    @Transactional
    public Consultation saveForPatient(Long patientId, Consultation consultation) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable avec ID: " + patientId));

        validateAndInitializeConsultation(consultation);
        consultation.setPatient(patient);

        return consultationRepository.save(consultation);
    }

    @Transactional
    public void delete(Long id) {
        if (!consultationRepository.existsById(id)) {
            throw new IllegalArgumentException("Consultation introuvable avec ID: " + id);
        }
        consultationRepository.deleteById(id);
    }

    // Méthode privée pour factoriser le code commun
    private void validateAndInitializeConsultation(Consultation consultation) {
        if (consultation.getDate() == null) {
            consultation.setDate(LocalDateTime.now());
        }

        if (consultation.getMontant() == null) {
            consultation.setMontant(0.0);
        }

        if (consultation.getVersement() == null) {
            consultation.setVersement(0.0);
        }

        consultation.setReste(consultation.getMontant() - consultation.getVersement());
    }
}