package ma.ens.clinique.controller;

import ma.ens.clinique.model.*;
import ma.ens.clinique.repository.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RendezVousController {
    private final RendezVousRepository repository;
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;

    public RendezVousController(RendezVousRepository repository, PatientRepository patientRepository,
                                MedecinRepository medecinRepository) {
        this.repository = repository;
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
    }

    @GetMapping("/")
    public String accueil() {
        return "redirect:/rendez-vous";
    }

    @GetMapping("/rendez-vous")
    public String liste(Model model,
                        @RequestParam(required = false) Long medecinId,
                        @RequestParam(required = false) String specialite,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        @RequestParam(required = false) Statut statut) {
        List<RendezVous> rendezVous = repository.findAll().stream()
                .filter(r -> medecinId == null || r.getMedecin().getId().equals(medecinId))
                .filter(r -> specialite == null || specialite.isBlank() || r.getMedecin().getSpecialite().equals(specialite))
                .filter(r -> date == null || r.getDateHeure().toLocalDate().equals(date))
                .filter(r -> statut == null || r.getStatut() == statut)
                .sorted(Comparator.comparing(RendezVous::getDateHeure))
                .toList();
        List<Medecin> medecins = medecinRepository.findAll();
        model.addAttribute("rendezVous", rendezVous);
        model.addAttribute("medecins", medecins);
        model.addAttribute("specialites", medecins.stream().map(Medecin::getSpecialite).distinct().sorted().toList());
        model.addAttribute("statuts", Statut.values());
        model.addAttribute("medecinId", medecinId);
        model.addAttribute("specialite", specialite);
        model.addAttribute("date", date);
        model.addAttribute("statut", statut);
        return "rendez-vous";
    }

    @GetMapping("/rendez-vous/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("medecins", medecinRepository.findAll());
        return "rendez-vous-form";
    }

    @PostMapping("/rendez-vous/enregistrer")
    public String enregistrer(@RequestParam Long patientId, @RequestParam Long medecinId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateHeure,
                              @RequestParam String motif) {
        RendezVous r = new RendezVous();
        r.setPatient(patientRepository.findById(patientId).orElseThrow());
        r.setMedecin(medecinRepository.findById(medecinId).orElseThrow());
        r.setDateHeure(dateHeure);
        r.setMotif(motif);
        r.setStatut(Statut.CONFIRME);
        repository.save(r);
        return "redirect:/rendez-vous";
    }

    @PostMapping("/rendez-vous/statut/{id}")
    public String changerStatut(@PathVariable Long id, @RequestParam Statut statut) {
        RendezVous r = repository.findById(id).orElseThrow();
        r.setStatut(statut);
        repository.save(r);
        return "redirect:/rendez-vous";
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        List<RendezVous> liste = repository.findAll();
        Map<String, Map<YearMonth, Long>> statistiques = liste.stream().collect(
                Collectors.groupingBy(r -> r.getMedecin().getSpecialite(), TreeMap::new,
                        Collectors.groupingBy(r -> YearMonth.from(r.getDateHeure()), TreeMap::new, Collectors.counting())));
        long absents = liste.stream().filter(r -> r.getStatut() == Statut.ABSENT
                && !r.getDateHeure().isAfter(LocalDateTime.now())).count();
        long eligibles = liste.stream().filter(r -> r.getStatut() != Statut.ANNULE
                && !r.getDateHeure().isAfter(LocalDateTime.now())).count();
        double taux = eligibles == 0 ? 0 : 100.0 * absents / eligibles;
        model.addAttribute("statistiques", statistiques);
        model.addAttribute("absents", absents);
        model.addAttribute("eligibles", eligibles);
        model.addAttribute("taux", taux);
        return "statistiques";
    }
}
