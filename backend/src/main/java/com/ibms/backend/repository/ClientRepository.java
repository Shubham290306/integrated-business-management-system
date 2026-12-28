package com.ibms.backend.repository;

import com.ibms.backend.model.Client;
import com.ibms.backend.model.enums.ClientStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findAllByOrderByCreatedAtDesc();

    long countByStatus(ClientStatus status);
}
