package com.ibms.backend.service;

import com.ibms.backend.dto.ClientRequest;
import com.ibms.backend.dto.ClientResponse;
import com.ibms.backend.exception.ResourceNotFoundException;
import com.ibms.backend.model.Client;
import com.ibms.backend.model.enums.ClientStatus;
import com.ibms.backend.repository.ClientRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> listClients(ClientStatus status, String keyword) {
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        return clientRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(client -> status == null || client.getStatus() == status)
                .filter(client -> search.isEmpty()
                        || client.getCompanyName().toLowerCase().contains(search)
                        || client.getContactPerson().toLowerCase().contains(search)
                        || (client.getBusinessType() != null && client.getBusinessType().toLowerCase().contains(search)))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse getClient(Long id) {
        return toResponse(findClientOrThrow(id));
    }

    @Transactional
    public ClientResponse createClient(ClientRequest request) {
        Client client = new Client();
        applyRequest(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse updateClient(Long id, ClientRequest request) {
        Client client = findClientOrThrow(id);
        applyRequest(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse updateStatus(Long id, ClientStatus status) {
        Client client = findClientOrThrow(id);
        client.setStatus(status);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public void deleteClient(Long id) {
        Client client = findClientOrThrow(id);
        clientRepository.delete(client);
    }

    public Client findClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
    }

    private void applyRequest(Client client, ClientRequest request) {
        client.setCompanyName(request.companyName().trim());
        client.setBusinessType(trimToNull(request.businessType()));
        client.setAddress(trimToNull(request.address()));
        client.setContactPerson(request.contactPerson().trim());
        client.setContactPhone(trimToNull(request.contactPhone()));
        client.setContactEmail(trimToNull(request.contactEmail()));
        client.setBusinessRequirements(trimToNull(request.businessRequirements()));
        client.setStatus(request.status() != null ? request.status() : ClientStatus.ACTIVE);
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getCompanyName(),
                client.getBusinessType(),
                client.getAddress(),
                client.getContactPerson(),
                client.getContactPhone(),
                client.getContactEmail(),
                client.getBusinessRequirements(),
                client.getStatus(),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
