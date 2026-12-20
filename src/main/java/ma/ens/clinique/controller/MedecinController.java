package ma.ens.clinique.controller;

import ma.ens.clinique.model.Medecin;
import ma.ens.clinique.repository.MedecinRepository;
import ma.ens.clinique.repository.RendezVousRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/medecins")
public class MedecinController {
    private final MedecinRepository repository;
    private final RendezVousRepository rendezVousRepository;

    public MedecinController(MedecinRepository repository, RendezVousRepository rendezVousRepository) {
        this.repository = repository;
        this.rendezVousRepository = rendezVousRepository;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("medecins", repository.findAll());
        return "medecins";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("medecin", new Medecin());
        return "medecin-form";
    }

    @GetMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("medecin", repository.findById(id).orElseThrow());
        return "medecin-form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@ModelAttribute Medecin medecin) {
        if (medecin.getId() != null) {
            Medecin existant = repository.findById(medecin.getId()).orElseThrow();
            existant.setNom(medecin.getNom());
            existant.setSpecialite(medecin.getSpecialite());
            repository.save(existant);
        } else {
            repository.save(medecin);
        }
        return "redirect:/medecins";
    }

    @PostMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        if (rendezVousRepository.existsByMedecinId(id)) {
            redirect.addFlashAttribute("erreur", "Impossible de supprimer : des rendez-vous sont associés.");
        } else {
            repository.deleteById(id);
        }
        return "redirect:/medecins";
    }
}
