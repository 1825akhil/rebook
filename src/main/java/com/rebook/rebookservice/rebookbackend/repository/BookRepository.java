package com.rebook.rebookservice.rebookbackend.repository;

import com.rebook.rebookservice.rebookbackend.domain.entity.Book;
import com.rebook.rebookservice.rebookbackend.domain.enums.BookMode;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByOwner_IdOrderByCreatedAtDesc(Long ownerId);

    List<Book> findByModeAndAvailableTrueOrderByCreatedAtDesc(BookMode mode);

    @Query("""
            SELECT b
            FROM Book b
            WHERE b.mode = :mode
                AND b.available = true
                AND b.owner.id <> :currentUserId
                AND (
                    :keyword IS NULL
                    OR LOWER(b.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(b.author, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(b.publisher, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(b.keywords, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                AND (
                    :city IS NULL
                    OR LOWER(COALESCE(b.owner.city, '')) LIKE LOWER(CONCAT('%', :city, '%'))
                )
            ORDER BY b.createdAt DESC
            """)
    List<Book> searchAvailableBooksForUser(
            @Param("mode") BookMode mode,
            @Param("currentUserId") Long currentUserId,
            @Param("keyword") String keyword,
            @Param("city") String city);
}
