package com.example.GestionCabinet.user.service;

import com.example.GestionCabinet.user.model.Patient;
import com.example.GestionCabinet.user.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final PatientRepository patientRepository;

    @Autowired
    public DashboardService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public long getPatientCount() {
        return patientRepository.count();
    }

    public long getRdvCount() {
        return patientRepository.countByRendezVous(LocalDate.now());  // Compte les rendez-vous aujourd'hui
    }

    public long getSalleAttenteCount() {
        return patientRepository.countByEnAttenteTrue();  // Compte les patients en attente
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // Méthode pour ajouter un patient à la salle d'attente
    public void ajouterPatientSalleAttente(Long patientId) {
        patientRepository.addPatientToWaitingRoom(patientId);  // Appelle la méthode du repository pour mettre à jour le champ 'enAttente'
    }
}
