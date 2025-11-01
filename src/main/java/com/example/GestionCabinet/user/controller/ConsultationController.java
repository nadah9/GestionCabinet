package com.example.GestionCabinet.user.controller;

import com.example.GestionCabinet.user.model.Consultation;
import com.example.GestionCabinet.user.model.Patient;
import com.example.GestionCabinet.user.service.ConsultationService;
import com.example.GestionCabinet.user.service.PatientService;
import com.example.GestionCabinet.user.repository.PatientRepository;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;
    private final PatientService patientService;
    private final PatientRepository patientRepository;

    public ConsultationController(ConsultationService consultationService,
                                  PatientService patientService,
                                  PatientRepository patientRepository) {
        this.consultationService = consultationService;
        this.patientService = patientService;
        this.patientRepository = patientRepository;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Date.class,
                new CustomDateEditor(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm"), true));
    }

    @GetMapping
    public String getAllConsultations(Model model) {
        List<Consultation> consultations = consultationService.getAllConsultations();

        double totalMontant = 0;
        double totalVersement = 0;

        for (Consultation consultation : consultations) {
            if (consultation.getReste() == null) {
                consultation.setReste(consultation.getMontant() - consultation.getVersement());
            }
            totalMontant += consultation.getMontant() != null ? consultation.getMontant() : 0;
            totalVersement += consultation.getVersement() != null ? consultation.getVersement() : 0;
        }

        model.addAttribute("consultations", consultations);
        model.addAttribute("totalMontant", totalMontant);
        model.addAttribute("totalVersement", totalVersement);
        model.addAttribute("totalReste", totalMontant - totalVersement);

        return "consultPatient";
    }

    @GetMapping("/ajouter")
    public String showAddForm(Model model) {
        // Créer une nouvelle consultation avec date actuelle
        Consultation consultation = new Consultation();
        consultation.setDate(LocalDateTime.now());
        consultation.setMontant(0.0);  // Initialiser avec des valeurs par défaut
        consultation.setVersement(0.0);

        // Ajouter au modèle
        model.addAttribute("consultation", consultation);
        model.addAttribute("patients", patientService.findAll());

        return "AjouterConsultation";
    }

    @PostMapping("/enregistrer")
    public String saveConsultation(@ModelAttribute Consultation consultation) {
        if (consultation.getMontant() == null) consultation.setMontant(0.0);
        if (consultation.getVersement() == null) consultation.setVersement(0.0);

        // Récupérer le patient associé à cette consultation
        Patient patient = consultation.getPatient();
        if (patient != null && patient.getId() != null) {
            // Récupérer le patient complet depuis la base de données
            Optional<Patient> patientOpt = patientService.getPatientById(patient.getId());
            if (patientOpt.isPresent()) {
                Patient fullPatient = patientOpt.get();
                // Désactiver l'état "en attente" du patient
                if (fullPatient.isEnAttente()) {
                    fullPatient.setEnAttente(false);
                    patientRepository.save(fullPatient);
                }
            }
        }

        consultationService.save(consultation);
        return "redirect:/consultations";
    }

    @GetMapping("/supprimer/{id}")
    public String deleteConsultation(@PathVariable Long id) {
        consultationService.delete(id);
        return "redirect:/consultations";
    }

    // Conservez ces méthodes si vous voulez garder la fonctionnalité par patient
    @GetMapping("/patient/{patientId}")
    public String getConsultationsByPatient(@PathVariable Long patientId, Model model) {
        Optional<Patient> patient = patientService.getPatientById(patientId);
        if (patient.isEmpty()) {
            return "redirect:/consultations";
        }

        List<Consultation> consultations = consultationService.getByPatientId(patientId);

        double totalMontant = 0;
        double totalVersement = 0;

        for (Consultation consultation : consultations) {
            if (consultation.getReste() == null) {
                consultation.setReste(consultation.getMontant() - consultation.getVersement());
            }
            totalMontant += consultation.getMontant() != null ? consultation.getMontant() : 0;
            totalVersement += consultation.getVersement() != null ? consultation.getVersement() : 0;
        }

        model.addAttribute("consultations", consultations);
        model.addAttribute("patient", patient.get());
        model.addAttribute("totalMontant", totalMontant);
        model.addAttribute("totalVersement", totalVersement);
        model.addAttribute("totalReste", totalMontant - totalVersement);

        return "consultPatient";
    }
}