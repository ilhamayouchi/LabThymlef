package ma.ens.clinique.controller;

import ma.ens.clinique.model.Patient;
import ma.ens.clinique.repository.PatientRepository;
import ma.ens.clinique.repository.RendezVousRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/patients")
public class PatientController {
    private final PatientRepository repository;
    private final RendezVousRepository rendezVousRepository;

    public PatientController(PatientRepository repository, RendezVousRepository rendezVousRepository) {
        this.repository = repository;
        this.rendezVousRepository = rendezVousRepository;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("patients", repository.findAll());
        return "patients";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("patient", new Patient());
        return "patient-form";
    }

    @GetMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("patient", repository.findById(id).orElseThrow());
        return "patient-form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@ModelAttribute Patient patient) {
        if (patient.getId() != null) {
            Patient existant = repository.findById(patient.getId()).orElseThrow();
            existant.setNom(patient.getNom());
            existant.setCin(patient.getCin());
            existant.setDateNaissance(patient.getDateNaissance());
            existant.setAssurance(patient.getAssurance());
            repository.save(existant);
        } else {
            repository.save(patient);
        }
        return "redirect:/patients";
    }

    @PostMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        if (rendezVousRepository.existsByPatientId(id)) {
            redirect.addFlashAttribute("erreur", "Impossible de supprimer : des rendez-vous sont associés.");
        } else {
            repository.deleteById(id);
        }
        return "redirect:/patients";
    }
}
