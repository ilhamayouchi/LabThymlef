package ma.ens.clinique.repository;

import ma.ens.clinique.model.Medecin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedecinRepository extends JpaRepository<Medecin, Long> {}
