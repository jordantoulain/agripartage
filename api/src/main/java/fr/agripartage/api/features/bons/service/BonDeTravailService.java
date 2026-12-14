package fr.agripartage.api.features.bons.service;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.bons.dto.BonDeTravailRequest;
import fr.agripartage.api.features.bons.dto.BonDeTravailResponse;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Service applicatif gérant les bons de travail et leur facturation unitaire (RG15-RG19).
 */
@Service
@Transactional
public class BonDeTravailService {

    private final BonDeTravailRepository bonRepository;
    private final MaterielRepository materielRepository;
    private final AgriculteurRepository agriculteurRepository;
    private final ReservationRepository reservationRepository;
    private final SalarieRepository salarieRepository;

    public BonDeTravailService(
            BonDeTravailRepository bonRepository,
            MaterielRepository materielRepository,
            AgriculteurRepository agriculteurRepository,
            ReservationRepository reservationRepository,
            SalarieRepository salarieRepository
    ) {
        this.bonRepository = bonRepository;
        this.materielRepository = materielRepository;
        this.agriculteurRepository = agriculteurRepository;
        this.reservationRepository = reservationRepository;
        this.salarieRepository = salarieRepository;
    }

    /**
     * Enregistre un bon de travail et met à jour le compteur de l'automoteur si le relevé retour progresse.
     *
     * @param req données du bon de travail
     * @return bon de travail créé
     */
    public BonDeTravailResponse creer(BonDeTravailRequest req) {
        String numero = req.numero().trim();
        if (bonRepository.existsByNumero(numero)) {
            throw new IllegalArgumentException("Numéro de bon déjà utilisé : " + numero);
        }
        Materiel materiel = chargerMateriel(req.materielId());
        Agriculteur utilisateur = chargerUtilisateur(req.utilisateurId());
        Reservation reservation = chargerReservationOptionnelle(req.reservationId());
        Salarie chauffeur = chargerChauffeurOptionnel(req.chauffeurId());

        BonDeTravail bon = new BonDeTravail(
                numero, req.dateUtilisation(), req.quantiteRealisee(), req.commune(), req.observations(),
                req.compteurDepart(), req.compteurRetour(), materiel, utilisateur, reservation,
                chauffeur, req.heuresChauffeur()
        );
        synchroniserCompteurAutomoteur(materiel, bon);
        return BonDeTravailResponse.from(bonRepository.save(bon));
    }

    /**
     * Met à jour un bon de travail existant.
     *
     * @param id  identifiant du bon
     * @param req nouvelles informations
     * @return bon mis à jour
     */
    public BonDeTravailResponse modifier(Long id, BonDeTravailRequest req) {
        BonDeTravail bon = chargerBon(id);
        String numero = req.numero().trim();
        if (bonRepository.existsByNumeroAndIdNot(numero, id)) {
            throw new IllegalArgumentException("Numéro de bon déjà utilisé : " + numero);
        }
        Materiel materiel = chargerMateriel(req.materielId());
        Agriculteur utilisateur = chargerUtilisateur(req.utilisateurId());
        Reservation reservation = chargerReservationOptionnelle(req.reservationId());
        Salarie chauffeur = chargerChauffeurOptionnel(req.chauffeurId());

        bon.mettreAJour(
                numero, req.dateUtilisation(), req.quantiteRealisee(), req.commune(), req.observations(),
                req.compteurDepart(), req.compteurRetour(), materiel, utilisateur, reservation,
                chauffeur, req.heuresChauffeur()
        );
        synchroniserCompteurAutomoteur(materiel, bon);
        return BonDeTravailResponse.from(bonRepository.save(bon));
    }

    /**
     * Supprime un bon de travail.
     *
     * @param id identifiant du bon
     */
    public void supprimer(Long id) {
        BonDeTravail bon = chargerBon(id);
        if (bon.getFacture() != null) {
            throw new IllegalStateException("Impossible de supprimer un bon de travail déjà facturé.");
        }
        bonRepository.delete(bon);
    }

    /**
     * Liste les bons de travail avec filtres optionnels par exploitation, période (année/mois) ou matériel.
     *
     * @param exploitationId filtre optionnel sur l'exploitation
     * @param annee          année civile (à fournir avec {@code mois} pour filtrer un mois)
     * @param mois           mois (1 à 12)
     * @param materielId     filtre optionnel sur un matériel
     * @return liste des bons correspondants
     */
    @Transactional(readOnly = true)
    public List<BonDeTravailResponse> lister(
            Long exploitationId,
            Integer annee,
            Integer mois,
            Long materielId
    ) {
        if ((annee != null && mois == null) || (annee == null && mois != null)) {
            throw new IllegalArgumentException("L'année et le mois doivent être fournis ensemble.");
        }
        List<BonDeTravail> bons;
        if (annee != null) {
            if (mois < 1 || mois > 12) {
                throw new IllegalArgumentException("Le mois doit être compris entre 1 et 12.");
            }
            YearMonth periode = YearMonth.of(annee, mois);
            LocalDate debut = periode.atDay(1);
            LocalDate fin = periode.atEndOfMonth();
            bons = (exploitationId != null)
                    ? bonRepository.findByUtilisateurExploitationIdAndDateUtilisationBetweenOrderByDateUtilisationDesc(
                    exploitationId, debut, fin)
                    : bonRepository.findByDateUtilisationBetweenOrderByDateUtilisationDesc(debut, fin);
        } else if (exploitationId != null) {
            bons = bonRepository.findByUtilisateurExploitationIdOrderByDateUtilisationDesc(exploitationId);
        } else if (materielId != null) {
            bons = bonRepository.findByMaterielIdOrderByDateUtilisationDesc(materielId);
        } else {
            bons = bonRepository.findAll(Sort.by(Sort.Direction.DESC, "dateUtilisation"));
        }

        if (materielId != null && (annee != null || exploitationId != null)) {
            bons = bons.stream()
                    .filter(b -> b.getMateriel().getId().equals(materielId))
                    .toList();
        }
        return bons.stream()
                .map(BonDeTravailResponse::from)
                .toList();
    }

    /**
     * Consulte un bon de travail par son identifiant.
     *
     * @param id identifiant du bon
     * @return bon correspondant
     */
    @Transactional(readOnly = true)
    public BonDeTravailResponse trouver(Long id) {
        return BonDeTravailResponse.from(chargerBon(id));
    }

    private void synchroniserCompteurAutomoteur(Materiel materiel, BonDeTravail bon) {
        if (materiel instanceof Automoteur automoteur
                && bon.getCompteurRetour() != null
                && bon.getCompteurRetour().compareTo(automoteur.getCompteurHoraire()) > 0) {
            automoteur.mettreAJourCompteur(bon.getCompteurRetour());
            materielRepository.save(automoteur);
        }
    }

    private BonDeTravail chargerBon(Long id) {
        return bonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Bon de travail introuvable : " + id));
    }

    private Materiel chargerMateriel(Long id) {
        return materielRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matériel introuvable : " + id));
    }

    private Agriculteur chargerUtilisateur(Long id) {
        return agriculteurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agriculteur introuvable : " + id));
    }

    private Reservation chargerReservationOptionnelle(Long reservationId) {
        if (reservationId == null) {
            return null;
        }
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("Réservation introuvable : " + reservationId));
    }

    private Salarie chargerChauffeurOptionnel(Long chauffeurId) {
        if (chauffeurId == null) {
            return null;
        }
        return salarieRepository.findById(chauffeurId)
                .orElseThrow(() -> new EntityNotFoundException("Salarié introuvable : " + chauffeurId));
    }
}
