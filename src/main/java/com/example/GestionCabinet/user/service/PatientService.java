package com.example.GestionCabinet.user.service;

import com.example.GestionCabinet.user.model.Patient;
import com.example.GestionCabinet.user.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional; // Ajoutez cet import

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    // Compte le nombre total de patients
    public long countPatients() {
        return patientRepository.count();
    }

    // Récupère tous les patients
    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    // ✅ Récupère tous les patients en attente
    public List<Patient> findPatientsEnAttente() {
        return patientRepository.findByEnAttenteTrue();
    }

    // Ajoute un patient à la salle d'attente (métamorphose l'état du patient)
    public void ajouterPatientEnAttente(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient non trouvé avec l'ID : " + id));

        patient.setEnAttente(true);
        patientRepository.save(patient);
    }

    // Récupère un patient par son ID
    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }
}