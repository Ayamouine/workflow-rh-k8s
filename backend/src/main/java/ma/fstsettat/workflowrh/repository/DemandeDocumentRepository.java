package ma.fstsettat.workflowrh.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DemandeDocumentRepository extends JpaRepository<DemandeDocument, Long> {
    List<DemandeDocument> findByDemandeurOrderByCreatedAtDesc(User demandeur);

    List<DemandeDocument> findByStatutOrderByCreatedAtDesc(StatutDemandeDocument statut);

    List<DemandeDocument> findAllByOrderByCreatedAtDesc();

    List<DemandeDocument> findByStatutIn(Collection<StatutDemandeDocument> statuts);

    long countByStatut(StatutDemandeDocument statut);

    long countByDemandeur(User demandeur);

    long countByDemandeurAndStatut(User demandeur, StatutDemandeDocument statut);

    @Query("""
            select d.typeDocument, count(d) from DemandeDocument d
            group by d.typeDocument
            """)
    List<Object[]> compteurParType();

    @Query("""
            select d.typeDocument, count(d) from DemandeDocument d
            where d.demandeur = :demandeur
            group by d.typeDocument
            """)
    List<Object[]> compteurParTypePourUtilisateur(@Param("demandeur") User demandeur);

    @Query("""
            select d from DemandeDocument d
            join d.demandeur u
            where (:recherche = ''
               or lower(d.objet) like lower(concat('%', :recherche, '%'))
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%'))
               or lower(u.email) like lower(concat('%', :recherche, '%')))
              and (:statut is null or d.statut = :statut)
              and (:type is null or d.typeDocument = :type)
            """)
    Page<DemandeDocument> rechercheDemandes(@Param("recherche") String recherche,
                                            @Param("statut") StatutDemandeDocument statut,
                                            @Param("type") TypeDocument type,
                                            Pageable pageable);

    @Query("""
            select d from DemandeDocument d
            join d.demandeur u
            where u = :demandeur
              and (:recherche = ''
               or lower(d.objet) like lower(concat('%', :recherche, '%'))
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%')))
              and (:statut is null or d.statut = :statut)
              and (:type is null or d.typeDocument = :type)
            """)
    Page<DemandeDocument> rechercheDemandesPourUtilisateur(@Param("demandeur") User demandeur,
                                                           @Param("recherche") String recherche,
                                                           @Param("statut") StatutDemandeDocument statut,
                                                           @Param("type") TypeDocument type,
                                                           Pageable pageable);

    /**
     * FN19 - Recherche combinée avec filtres étendus (demandeur + plage de dates).
     * Visible pour les rôles privilégiés (toutes les demandes).
     */
    @Query("""
            select d from DemandeDocument d
            join d.demandeur u
            where (:recherche = ''
               or lower(d.objet) like lower(concat('%', :recherche, '%'))
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%'))
               or lower(u.email) like lower(concat('%', :recherche, '%')))
              and (:statut is null or d.statut = :statut)
              and (:type is null or d.typeDocument = :type)
              and (:demandeurEmail is null or lower(u.email) = lower(:demandeurEmail))
              and (:dateDebut is null or d.createdAt >= :dateDebut)
              and (:dateFin is null or d.createdAt <= :dateFin)
            """)
    Page<DemandeDocument> rechercheFiltrees(@Param("recherche") String recherche,
                                            @Param("statut") StatutDemandeDocument statut,
                                            @Param("type") TypeDocument type,
                                            @Param("demandeurEmail") String demandeurEmail,
                                            @Param("dateDebut") LocalDateTime dateDebut,
                                            @Param("dateFin") LocalDateTime dateFin,
                                            Pageable pageable);

    /**
     * FN19 - Recherche filtrée pour un demandeur EMPLOYE (ne voit que ses demandes ;
     * la plage de dates s'applique, le filtre demandeur n'a pas de sens).
     */
    @Query("""
            select d from DemandeDocument d
            join d.demandeur u
            where u = :demandeur
              and (:recherche = ''
               or lower(d.objet) like lower(concat('%', :recherche, '%'))
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%')))
              and (:statut is null or d.statut = :statut)
              and (:type is null or d.typeDocument = :type)
              and (:dateDebut is null or d.createdAt >= :dateDebut)
              and (:dateFin is null or d.createdAt <= :dateFin)
            """)
    Page<DemandeDocument> rechercheFiltreesPourUtilisateur(@Param("demandeur") User demandeur,
                                                           @Param("recherche") String recherche,
                                                           @Param("statut") StatutDemandeDocument statut,
                                                           @Param("type") TypeDocument type,
                                                           @Param("dateDebut") LocalDateTime dateDebut,
                                                           @Param("dateFin") LocalDateTime dateFin,
                                                           Pageable pageable);

    /**
     * FN19 - Variante non paginée pour l'export CSV (rôles privilégiés).
     * Même jeu de filtres que {@link #rechercheFiltrees}.
     */
    @Query("""
            select d from DemandeDocument d
            join d.demandeur u
            where (:recherche = ''
               or lower(d.objet) like lower(concat('%', :recherche, '%'))
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%'))
               or lower(u.email) like lower(concat('%', :recherche, '%')))
              and (:statut is null or d.statut = :statut)
              and (:type is null or d.typeDocument = :type)
              and (:demandeurEmail is null or lower(u.email) = lower(:demandeurEmail))
              and (:dateDebut is null or d.createdAt >= :dateDebut)
              and (:dateFin is null or d.createdAt <= :dateFin)
            """)
    List<DemandeDocument> exporterDemandesFiltrees(@Param("recherche") String recherche,
                                                   @Param("statut") StatutDemandeDocument statut,
                                                   @Param("type") TypeDocument type,
                                                   @Param("demandeurEmail") String demandeurEmail,
                                                   @Param("dateDebut") LocalDateTime dateDebut,
                                                   @Param("dateFin") LocalDateTime dateFin);

    /**
     * FN19 - Variante non paginée pour un demandeur EMPLOYE (export CSV).
     */
    @Query("""
            select d from DemandeDocument d
            join d.demandeur u
            where u = :demandeur
              and (:recherche = ''
               or lower(d.objet) like lower(concat('%', :recherche, '%'))
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%')))
              and (:statut is null or d.statut = :statut)
              and (:type is null or d.typeDocument = :type)
              and (:dateDebut is null or d.createdAt >= :dateDebut)
              and (:dateFin is null or d.createdAt <= :dateFin)
            """)
    List<DemandeDocument> exporterDemandesFiltreesPourUtilisateur(@Param("demandeur") User demandeur,
                                                                  @Param("recherche") String recherche,
                                                                  @Param("statut") StatutDemandeDocument statut,
                                                                  @Param("type") TypeDocument type,
                                                                  @Param("dateDebut") LocalDateTime dateDebut,
                                                                  @Param("dateFin") LocalDateTime dateFin);
}
