package com.example.GestionCabinet.user.repository;

import com.example.GestionCabinet.user.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    long countByRendezVous(LocalDate rendezVous);  // Compte les rendez-vous pour une date donnée

    long countByEnAttenteTrue();  // Compte les patients en attente

    @Modifying
    @Transactional  // Nécessaire pour effectuer une modification
    @Query("UPDATE Patient p SET p.enAttente = true WHERE p.id = :patientId")
    void addPatientToWaitingRoom(@Param("patientId") Long patientId);  // Ajoute un patient à la salle d'attente

    // Recherche par ID exact
    Optional<Patient> findById(Long id);

    // Recherche par ID sous forme de chaîne (si vous voulez rechercher une partie de l'ID, assurez-vous que l'ID est un type compatible avec cette recherche)
    List<Patient> findByEnAttenteTrue();  // Récupère tous les patients en attente

}
