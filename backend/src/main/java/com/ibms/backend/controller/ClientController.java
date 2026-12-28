package com.ibms.backend.controller;

import com.ibms.backend.dto.ClientRequest;
import com.ibms.backend.dto.ClientResponse;
import com.ibms.backend.dto.ClientStatusRequest;
import com.ibms.backend.dto.LeadResponse;
import com.ibms.backend.model.enums.ClientStatus;
import com.ibms.backend.service.ClientService;
import com.ibms.backend.service.LeadService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final LeadService leadService;

    public ClientController(ClientService clientService, LeadService leadService) {
        this.clientService = clientService;
        this.leadService = leadService;
    }

    @GetMapping
    public List<ClientResponse> listClients(
            @RequestParam(required = false) ClientStatus status,
            @RequestParam(required = false) String keyword) {
        return clientService.listClients(status, keyword);
    }

    @GetMapping("/{id}")
    public ClientResponse getClient(@PathVariable Long id) {
        return clientService.getClient(id);
    }

    @GetMapping("/{id}/leads")
    public List<LeadResponse> getClientLeads(@PathVariable Long id) {
        clientService.findClientOrThrow(id);
        return leadService.listLeadsByClient(id);
    }

    @PostMapping
    public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody ClientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.createClient(request));
    }

    @PutMapping("/{id}")
    public ClientResponse updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request) {
        return clientService.updateClient(id, request);
    }

    @PatchMapping("/{id}/status")
    public ClientResponse updateClientStatus(
            @PathVariable Long id,
            @Valid @RequestBody ClientStatusRequest request) {
        return clientService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }
}
