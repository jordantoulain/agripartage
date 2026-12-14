package fr.agripartage.api.common.config;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Piece;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.atelier.repository.PieceRepository;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.auth.model.Role;
import fr.agripartage.api.features.auth.model.Utilisateur;
import fr.agripartage.api.features.auth.repository.UtilisateurRepository;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.features.facturation.repository.FactureRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.model.OutilAttele;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import fr.agripartage.api.model.enums.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Jeu de données initial pour l'environnement de développement local ({@code spring.profiles.active=dev}).
 * Ne s'exécute que si la base ne contient encore ni utilisateurs ni exploitations.
 */
@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final ExploitationRepository exploitationRepository;
    private final CategorieRepository categorieRepository;
    private final MaterielRepository materielRepository;
    private final SalarieRepository salarieRepository;
    private final PieceRepository pieceRepository;
    private final ReservationRepository reservationRepository;
    private final BonDeTravailRepository bonRepository;
    private final InterventionRepository interventionRepository;
    private final FactureRepository factureRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(
            UtilisateurRepository utilisateurRepository,
            ExploitationRepository exploitationRepository,
            CategorieRepository categorieRepository,
            MaterielRepository materielRepository,
            SalarieRepository salarieRepository,
            PieceRepository pieceRepository,
            ReservationRepository reservationRepository,
            BonDeTravailRepository bonRepository,
            InterventionRepository interventionRepository,
            FactureRepository factureRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.exploitationRepository = exploitationRepository;
        this.categorieRepository = categorieRepository;
        this.materielRepository = materielRepository;
        this.salarieRepository = salarieRepository;
        this.pieceRepository = pieceRepository;
        this.reservationRepository = reservationRepository;
        this.bonRepository = bonRepository;
        this.interventionRepository = interventionRepository;
        this.factureRepository = factureRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.count() > 0 || exploitationRepository.count() > 0) {
            return;
        }

        // 1. Comptes utilisateurs de démonstration (profil dev uniquement)
        utilisateurRepository.saveAll(List.of(
                new Utilisateur("admin@agripartage.fr", passwordEncoder.encode("AgriAdmin2026!"), Role.ADMIN),
                new Utilisateur("salarie@agripartage.fr", passwordEncoder.encode("AgriSalarie2026!"), Role.SALARIE),
                new Utilisateur("agriculteur@agripartage.fr", passwordEncoder.encode("AgriUser2026!"), Role.AGRICULTEUR)
        ));

        // 2. Exploitations adhérentes et agriculteurs
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Lieu-dit Les Trois Chênes, 87500 Saint-Yrieix-la-Perche",
                LocalDate.of(2018, 3, 14), 18);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "06 84 12 45 78", "j.peyrat@troischenes.fr", gaec);
        Agriculteur antoine = new Agriculteur("Peyrat", "Antoine", "06 71 39 20 11", "a.peyrat@troischenes.fr", gaec);
        gaec.definirRepresentant(jean);
        gaec = exploitationRepository.saveAndFlush(gaec);

        Exploitation earl = new Exploitation("83456789100024", "EARL Mazaud",
                FormeJuridique.EARL, "La Faye, 87500 Coussac-Bonneval",
                LocalDate.of(2020, 2, 1), 14);
        Agriculteur pierre = new Agriculteur("Mazaud", "Pierre", "06 52 98 14 33", "p.mazaud@earlmazaud.fr", earl);
        earl.definirRepresentant(pierre);
        earl = exploitationRepository.saveAndFlush(earl);

        Exploitation scea = new Exploitation("84567891200031", "SCEA du Puy Moëlle",
                FormeJuridique.SCEA, "Puy Moëlle, 87500 Glandon",
                LocalDate.of(2016, 11, 10), 22);
        Agriculteur claire = new Agriculteur("Vergne", "Claire", "06 44 63 77 20", "c.vergne@puymoelle.fr", scea);
        scea.definirRepresentant(claire);
        scea = exploitationRepository.saveAndFlush(scea);

        // 3. Catégories et tarifs 2025/2026
        Categorie catTracteur = new Categorie("Tracteur forte puissance", UniteFacturation.HEURE, true);
        catTracteur.ajouterTarif(2025, new BigDecimal("26.50"));
        catTracteur.ajouterTarif(2026, new BigDecimal("28.00"));
        catTracteur = categorieRepository.saveAndFlush(catTracteur);

        Categorie catTelesco = new Categorie("Télescopique", UniteFacturation.HEURE, false);
        catTelesco.ajouterTarif(2025, new BigDecimal("22.00"));
        catTelesco.ajouterTarif(2026, new BigDecimal("23.00"));
        catTelesco = categorieRepository.saveAndFlush(catTelesco);

        Categorie catMoiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        catMoiss.ajouterTarif(2025, new BigDecimal("132.00"));
        catMoiss.ajouterTarif(2026, new BigDecimal("138.00"));
        catMoiss = categorieRepository.saveAndFlush(catMoiss);

        Categorie catCharrue = new Categorie("Charrue", UniteFacturation.HECTARE, false);
        catCharrue.ajouterTarif(2025, new BigDecimal("17.00"));
        catCharrue.ajouterTarif(2026, new BigDecimal("18.50"));
        catCharrue = categorieRepository.saveAndFlush(catCharrue);

        // 4. Parc matériel
        Automoteur tra01 = materielRepository.saveAndFlush(new Automoteur(
                "TRA-01", "Tracteur Fendt 720 Vario", "Fendt", "720 Vario Gen6",
                LocalDate.of(2022, 3, 10), new BigDecimal("142000.00"), catTracteur, jean,
                201, new BigDecimal("1840.5"), "GH-412-LP"));
        Automoteur tel02 = materielRepository.saveAndFlush(new Automoteur(
                "TEL-02", "Télescopique Manitou MLT 635", "Manitou", "MLT 635-130 PS+",
                LocalDate.of(2021, 5, 18), new BigDecimal("68000.00"), catTelesco, antoine,
                130, new BigDecimal("1206.0"), "FV-893-KL"));
        Automoteur moi01 = materielRepository.saveAndFlush(new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2020, 6, 12), new BigDecimal("195000.00"), catMoiss, pierre,
                258, new BigDecimal("2323.0"), "FR-204-LM"));
        OutilAttele cha03 = materielRepository.saveAndFlush(new OutilAttele(
                "CHA-03", "Charrue Kverneland 5 corps", "Kverneland", "ES 85-200",
                LocalDate.of(2023, 1, 20), new BigDecimal("24500.00"), catCharrue, claire,
                new BigDecimal("2.50"), 140));

        // Matériel en panne pour illustrer les alertes atelier / réservations
        moi01.changerEtat(EtatMateriel.EN_PANNE);
        materielRepository.saveAndFlush(moi01);

        // 5. Salariés & Pièces détachées
        Salarie brousse = salarieRepository.saveAndFlush(new Salarie(
                "S01", "Brousse", "Thomas", LocalDate.of(2019, 4, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00")));
        Salarie faure = salarieRepository.saveAndFlush(new Salarie(
                "S02", "Faure", "Kévin", LocalDate.of(2020, 9, 15),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00")));

        Piece courroie = pieceRepository.saveAndFlush(new Piece(
                "NH-CR-841", "Courroie de batteur CX5.80", new BigDecimal("185.00"), 6));
        Piece filtre = pieceRepository.saveAndFlush(new Piece(
                "FENDT-FH-201", "Filtre hydraulique Vario", new BigDecimal("64.50"), 14));
        pieceRepository.saveAndFlush(new Piece(
                "KVER-SOC-05", "Pointe carbure soc charrue", new BigDecimal("32.00"), 24));

        // 6. Réservations
        Reservation res1 = new Reservation(
                "R-2026-01",
                LocalDateTime.of(2026, 9, 10, 8, 0),
                LocalDateTime.of(2026, 9, 10, 18, 0),
                LocalDateTime.of(2026, 9, 2, 14, 20),
                tra01, jean);
        res1.confirmer(List.of());
        reservationRepository.saveAndFlush(res1);

        Reservation res2 = new Reservation(
                "R-2026-02",
                LocalDateTime.of(2026, 9, 14, 7, 30),
                LocalDateTime.of(2026, 9, 14, 19, 0),
                LocalDateTime.of(2026, 9, 4, 9, 15),
                moi01, pierre);
        reservationRepository.saveAndFlush(res2);

        Reservation res3 = new Reservation(
                "R-2026-03",
                LocalDateTime.of(2026, 9, 18, 8, 0),
                LocalDateTime.of(2026, 9, 18, 17, 0),
                LocalDateTime.of(2026, 9, 5, 11, 0),
                cha03, claire);
        res3.confirmer(List.of());
        reservationRepository.saveAndFlush(res3);

        // 7. Bons de travail (juillet facturé + août à facturer)
        BonDeTravail b0401 = bonRepository.saveAndFlush(new BonDeTravail(
                "0401", LocalDate.of(2026, 7, 18), new BigDecimal("7.50"), "Saint-Yrieix",
                "Transport fourrage", new BigDecimal("1833.0"), new BigDecimal("1840.5"),
                tra01, jean, null, brousse, new BigDecimal("7.50")));

        BonDeTravail b0405 = bonRepository.saveAndFlush(new BonDeTravail(
                "0405", LocalDate.of(2026, 8, 12), new BigDecimal("6.00"), "Saint-Yrieix",
                "Manutention paille", new BigDecimal("1200.0"), new BigDecimal("1206.0"),
                tel02, antoine, null, null, null));

        BonDeTravail b0412 = bonRepository.saveAndFlush(new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), new BigDecimal("18.50"), "Coussac-Bonneval",
                "Courroie batteur abîmée en fin de parcelle", new BigDecimal("2314.5"), new BigDecimal("2323.0"),
                moi01, pierre, null, brousse, new BigDecimal("8.50")));

        // 8. Interventions atelier
        Intervention entretien = new Intervention(
                "A-2026-085", LocalDate.of(2026, 8, 5), TypeIntervention.ENTRETIEN_PREVENTIF,
                new BigDecimal("2.00"), "Vidange et contrôle circuit hydraulique",
                tra01, faure, null, null);
        entretien.ajouterPiece(filtre, 2);
        interventionRepository.saveAndFlush(entretien);

        Intervention casse = new Intervention(
                "A-2026-087", LocalDate.of(2026, 8, 16), TypeIntervention.REPARATION_CASSE,
                new BigDecimal("3.50"), "Remplacement courroie de batteur",
                moi01, faure, b0412, new BigDecimal("150.00"));
        casse.ajouterPiece(courroie, 1);
        interventionRepository.saveAndFlush(casse);

        // 9. Facture de juillet déjà réglée (laisse les bons d'août disponibles pour générer les factures d'août)
        Facture fJul = new Facture("2026-0001", 2026, 7, LocalDate.of(2026, 8, 2), gaec);
        fJul.ajouterBon(b0401);
        fJul.marquerPayee(LocalDate.of(2026, 8, 19));
        factureRepository.saveAndFlush(fJul);
    }
}
