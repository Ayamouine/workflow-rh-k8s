package ma.fstsettat.workflowrh.dto.user;

import jakarta.validation.constraints.Size;

/**
 * Informations personnelles complémentaires d'un utilisateur.
 * Correspond aux colonnes de la table « user_profile » :
 * cin, telephone, etablissement. {@code id} et {@code userId} sont
 * renvoyés en lecture pour suivre l'association User → Profile.
 * Tous les champs sont facultatifs : un champ null n'est pas affiché
 * (le frontend affiche « Non renseigné »).
 */
public class UserProfileDTO {

    private Long id;

    private Long userId;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères")
    private String telephone;

    @Size(max = 20, message = "Le CIN ne doit pas dépasser 20 caractères")
    private String cin;

    @Size(max = 200, message = "L'établissement ne doit pas dépasser 200 caractères")
    private String etablissement;

    public UserProfileDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(String etablissement) {
        this.etablissement = etablissement;
    }
}