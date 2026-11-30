package ru.fa.sportrental.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.sportrental.domain.Client;

import java.util.List;
import java.util.Optional;

/**
 * Запросы к карточкам клиентов.
 */
public interface ClientRepository extends JpaRepository<Client, Long> {

    @Override
    @EntityGraph(attributePaths = "user")
    List<Client> findAll(Sort sort);

    @EntityGraph(attributePaths = "user")
    @Query("""
            select c from Client c
            where lower(c.fullName) like lower(concat('%', :query, '%'))
               or lower(c.phone) like lower(concat('%', :query, '%'))
               or lower(c.email) like lower(concat('%', :query, '%'))
            """)
    List<Client> search(@Param("query") String query, Sort sort);

    Optional<Client> findByUserUsername(String username);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);
}
