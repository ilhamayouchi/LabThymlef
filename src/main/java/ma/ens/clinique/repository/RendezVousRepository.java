package ma.ens.clinique.repository;

import ma.ens.clinique.model.RendezVous;
    import org.springframework.data.jpa.repository.JpaRepository;

    public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    boolean existsByPatientId(Long id);
    boolean existsByMedecinId(Long id);
}
