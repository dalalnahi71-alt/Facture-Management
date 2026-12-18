
package com.dalal.client_service.repository;

import com.dalal.client_service.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByICE(Long ice);

    boolean existsByEmail(String email);

    boolean existsByRaisonSocial(String raisonSocial);

    Optional<Client> findByICE(Long ice);
}
