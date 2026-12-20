# TP — Rendez-vous Clinique
Spring Boot 3, Java 17, Spring Data JPA, H2 et Thymeleaf (pages HTML simples).

Lancer depuis le dossier du projet :
```bash
mvn spring-boot:run
```
Ouvrir http://localhost:8080/

Créer un patient, créer un médecin, puis créer un rendez-vous. Valider, annuler ou marquer absent.
Tester les filtres et la page Statistiques.
La base H2 est en mémoire ; les données disparaissent à l'arrêt.
Le taux de no-show utilise les rendez-vous passés non annulés : absents / total éligible × 100.
