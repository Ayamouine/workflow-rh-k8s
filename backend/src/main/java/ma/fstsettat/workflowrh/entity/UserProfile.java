package ma.fstsettat.workflowrh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Informations personnelles complémentaires d'un utilisateur.
 * Relation OneToOne avec {@link User} : un utilisateur possède au plus un profil.
 * Tous les champs sont facultatifs (non renseignés côté BDD → affichés « Non renseigné »).
 * <p>La colonne « Établissement » héritée (avec accent) a été renommée en
 * {@code etablissement} (canonique) par la migration idempotente
 * {@code profile_simplification_mysql.sql}.</p>
 */
@Entity
@Table(name = "user_profile")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 30)
    private String telephone;

    @Column(length = 20)
    private String cin;

    @Column(name = "etablissement", length = 255)
    private String etablissement;

    public UserProfile() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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