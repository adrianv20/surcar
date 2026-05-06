package com.surcar.main.repository;

import com.surcar.main.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByDni(String dni);

    Optional<Client> findByEmail(String email);

    @Query("SELECT c FROM Client c WHERE c.deleted = false")
    Page<Client> findAllNotDeleted(Pageable pageable);
}
