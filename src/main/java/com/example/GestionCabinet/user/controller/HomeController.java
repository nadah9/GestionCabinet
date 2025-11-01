package com.example.GestionCabinet.user.controller;
import com.example.GestionCabinet.user.service.ConsultationService;
import com.example.GestionCabinet.user.model.Patient;
import com.example.GestionCabinet.user.repository.PatientRepository;
import com.example.GestionCabinet.user.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.GestionCabinet.user.service.PatientService;
import java.util.List;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.Optional;  // Importer la classe Optional
import com.example.GestionCabinet.user.model.Consultation;

@Controller
public class HomeController {

    private final PatientRepository patientRepository;
    private final DashboardService dashboardService;
    private final PatientService patientService;
    private ConsultationService consultationService;

    @Autowired
    public HomeController(PatientRepository patientRepository, DashboardService dashboardService, PatientService patientService, ConsultationService consultationService) {
        this.patientRepository = patientRepository;
        this.dashboardService = dashboardService;
        this.patientService = patientService;
        this.consultationService = consultationService;
    }

    // Affichage du tableau de bord
    @GetMapping("/H")
    public String showDashboard(Model model) {
        long patientCount = dashboardService.getPatientCount();
        long rdvCount = dashboardService.getRdvCount();  // Nombre de rendez-vous pour aujourd'hui
        long salleAttenteCount = dashboardService.getSalleAttenteCount();  // Nombre de patients en attente
        model.addAttribute("patientCount", patientCount);
        model.addAttribute("rdvCount", rdvCount);
        model.addAttribute("salleAttenteCount", salleAttenteCount);
        model.addAttribute("patients", dashboardService.getAllPatients());
        return "aa";  // Le template "index.html" doit exister dans le dossier "templates"
    }

    // Formulaire d'ajout de patient
    @GetMapping("/patients/ajouter")
    public String showFormAjoutPatient(Model model) {
        model.addAttribute("patient", new Patient());
        return "ajouter-patient";  // Le template "ajouter-patient.html" doit exister
    }

    // Enregistrement du patient ajouté
    @PostMapping("/patients/ajouter")
    public String enregistrerPatient(@ModelAttribute("patient") Patient patient) {
        patientRepository.save(patient);
        return "redirect:/patients";  // Redirige vers la liste des patients après ajout
    }

    // Liste des patients
    @GetMapping("/patients")
    public String listePatients(Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        return "liste-patients";  // Le template "liste-patients.html" doit exister
    }

    // Formulaire de modification du patient
    @GetMapping("/patients/modifier/{id}")
    public String showFormModification(@PathVariable("id") Long id, Model model) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient invalide : " + id));
        model.addAttribute("patient", patient);
        model.addAttribute("modification", true);  // Ajouter un attribut pour indiquer que c'est une modification
        return "modifier-patient";  // Utilise le même formulaire pour ajouter et modifier les patients
    }

    // Sauvegarde des modifications du patient
    @PostMapping("/patients/modifier/{id}")
    public String modifierPatient(@PathVariable("id") Long id, @ModelAttribute("patient") Patient patient) {
        patient.setId(id);
        patientRepository.save(patient);
        return "redirect:/patients";  // Redirige vers la liste des patients après modification
    }

    // Supprimer un patient
    @GetMapping("/patients/supprimer/{id}")
    public String supprimerPatient(@PathVariable("id") Long id) {
        patientRepository.deleteById(id);
        return "redirect:/patients";  // Redirige vers la liste des patients après suppression
    }



    // Ajouter un patient à la salle d'attente
    @PostMapping("/patients/ajouterSalleAttente/{id}")
    public String ajouterPatientSalleAttente(@PathVariable("id") Long id) {
        patientService.ajouterPatientEnAttente(id);  // Appel à la méthode du service pour ajouter un patient en attente
        return "redirect:/H";  // Redirige vers le tableau de bord
    }




    @GetMapping("/patients/rechercher")
    public String rechercherPatientParId(@RequestParam("id") Long id, Model model) {
        Optional<Patient> patient = patientRepository.findById(id);  // Recherche par ID exact
        if (patient.isPresent()) {
            model.addAttribute("patients", List.of(patient.get()));  // Si le patient existe, l'ajouter à la liste
        } else {
            model.addAttribute("patients", List.of());  // Si le patient n'est pas trouvé, liste vide
        }
        return "liste-patients";  // Affiche la vue avec les patients trouvés
    }
    @GetMapping("/salle-d-attente")
    public String afficherSalleAttente(Model model) {
        List<Patient> patients = patientService.findPatientsEnAttente();  // ✅ Correct
        model.addAttribute("patients", patients);
        return "salleAttente";
    }


}
