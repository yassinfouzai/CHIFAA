package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.tp.chifaa.entity.KBItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface KBItemRepository extends JpaRepository<KBItem, String> {

    @Query("""
        SELECT k FROM KBItem k
        WHERE k.approvalStatus = 'Clinically approved'
        AND (k.expiryDate IS NULL OR k.expiryDate >= :today)
        AND (:language IS NULL OR k.language = :language)
        AND (:topic IS NULL OR LOWER(k.topic) = LOWER(:topic))
        AND (
            :keyword IS NULL
            OR LOWER(k.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(k.contentText) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        ORDER BY k.title ASC
        """)
    List<KBItem> searchApprovedContent(
            @Param("today") LocalDate today,
            @Param("language") String language,
            @Param("topic") String topic,
            @Param("keyword") String keyword
    );

    @Query("""
        SELECT k FROM KBItem k
        WHERE k.contentId = :contentId
        AND k.approvalStatus = 'Clinically approved'
        AND (k.expiryDate IS NULL OR k.expiryDate >= :today)
        """)
    Optional<KBItem> findActiveApprovedContent(
            @Param("contentId") String contentId,
            @Param("today") LocalDate today
    );
}
