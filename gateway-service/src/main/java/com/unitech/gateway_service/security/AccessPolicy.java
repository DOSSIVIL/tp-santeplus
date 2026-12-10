package com.unitech.gateway_service.security;

/**
 * Règles d'autorisation appliquées par la passerelle.
 *
 * <ul>
 *   <li>SECRETARIAT : accès à toutes les routes.</li>
 *   <li>PATIENT : uniquement ses propres données. Le contrôle fin des rendez-vous (propriétaire) est
 *       complété dans le service Rendez-vous grâce aux en-têtes X-User-Role / X-Patient-Id.</li>
 * </ul>
 */
public final class AccessPolicy {

    private AccessPolicy() {
    }

    public static boolean autorise(AuthenticatedUser user, String method, String path) {
        return autorise(user, method, path, null);
    }

    public static boolean autorise(AuthenticatedUser user, String method, String path, String praticienFiltre) {
        if (user.isSecretariat()) {
            return true;
        }
        if (user.isPraticien()) {
            return autorisePraticien(user, method, path, praticienFiltre);
        }
        if (!user.isPatient() || user.patientId() == null) {
            return false;
        }
        String[] seg = path.replaceAll("^/+", "").split("/");
        String ressource = seg[0];
        String monId = String.valueOf(user.patientId());
        boolean lecture = "GET".equalsIgnoreCase(method);
        boolean ecriture = "POST".equalsIgnoreCase(method);

        return switch (ressource) {
            // Sa propre fiche uniquement (pas de liste, pas de modification)
            case "patients" -> lecture && seg.length == 2 && seg[1].equals(monId);
            // Catalogue en lecture seule
            case "praticiens", "creneaux", "disponibilites" -> lecture;
            // Réserver, annuler, consulter : le service Rendez-vous vérifie le propriétaire
            case "rendez-vous" -> lecture
                    || (ecriture && seg.length == 1)
                    || (ecriture && seg.length == 3 && "annulation".equals(seg[2]));
            // Tableau de bord et historique : le sien uniquement
            case "dashboard" -> lecture && seg.length >= 2 && seg[1].equals(monId);
            default -> false;
        };
    }

    private static boolean autorisePraticien(AuthenticatedUser user, String method, String path,
            String praticienFiltre) {
        if (user.praticienId() == null) {
            return false;
        }
        String[] seg = path.replaceAll("^/+", "").split("/");
        String id = String.valueOf(user.praticienId());
        boolean lecture = "GET".equalsIgnoreCase(method);
        boolean ecriture = "POST".equalsIgnoreCase(method);

        return switch (seg[0]) {
            case "praticiens" -> (seg.length == 2 && seg[1].equals(id) && lecture)
                    || (seg.length == 3 && seg[1].equals(id) && "creneaux".equals(seg[2])
                            && (lecture || ecriture));
            case "rendez-vous" -> lecture && seg.length == 3 && "praticien".equals(seg[1])
                    && seg[2].equals(id);
            case "disponibilites" -> lecture && seg.length == 1 && id.equals(praticienFiltre);
            default -> false;
        };
    }
}
