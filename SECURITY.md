# Politique de sécurité — AgriPartage

## Périmètre et versions supportées

Les correctifs de sécurité s'appliquent à la branche principale (`main`) et à la version courante du projet **AgriPartage** (CUMA du Haut-Limousin).

| Version / Branche | Supportée |
| :--- | :--- |
| `main` (v1.0) | Oui |
| Branches de développement / versions antérieures | Non |

## Signaler une vulnérabilité

**Merci de ne jamais ouvrir d'issue publique ni de pull request publique pour signaler une faille de sécurité**, afin d'éviter d'exposer le problème avant qu'un correctif ne soit disponible.

### Procédure de signalement privé (GitHub)

Le signalement privé des vulnérabilités (*Private Vulnerability Reporting*) est activé sur ce dépôt :

1. Rendez-vous dans l'onglet **Security** du dépôt GitHub (`https://github.com/jordantoulain/agripartage/security`).
2. Cliquez sur **Advisories**, puis sur le bouton **Report a vulnerability** (ou accédez directement à `https://github.com/jordantoulain/agripartage/security/advisories/new`).
3. Rédigez votre signalement de manière confidentielle à l'attention des mainteneurs du dépôt (`@jordantoulain` et `@bastien-borie`).

### Informations à fournir

Pour faciliter l'analyse et la reproduction du problème, merci d'indiquer dans votre message :

- Le composant, la classe ou le fichier concerné ;
- Une description claire de la vulnérabilité et de son impact potentiel ;
- Les étapes détaillées (ou preuve de concept) permettant de reproduire l'anomalie ;
- Toute piste de remédiation éventuelle.

## Traitement et divulgation responsable

- **Accusé de réception** : les mainteneurs s'engagent à accuser réception du signalement sous **72 heures** ouvrées.
- **Correction** : la faille est analysée en privé via un avis de sécurité temporaire (*Security Advisory*) avant fusion du correctif sur `main`.
- **Publication** : les détails techniques ne sont rendus publics qu'une fois le correctif déployé et validé.
