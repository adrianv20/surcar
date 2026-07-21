package com.surcar.main.service;

import com.surcar.main.dto.ClientDTO;
import com.surcar.main.entity.Client;
import com.surcar.main.entity.Traceability;
import com.surcar.main.entity.User;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.ClientRepository;
import com.surcar.main.repository.TraceabilityRepository;
import com.surcar.main.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final TraceabilityRepository traceabilityRepository;
    private final UserRepository userRepository;

    @Transactional
    public ClientDTO createClient(ClientDTO clientDTO) {
        // Validate DNI and Email are unique
        if (clientRepository.findByDni(clientDTO.getDni()).isPresent()) {
            System.out.println("Client with this DNI already exists, deleting existing client...");
            var deleteClient = clientRepository.findByDni(clientDTO.getDni()).get();
            clientRepository.deleteById(deleteClient.getId());
        }
        if (clientRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
            System.out.println("Client with this email already exists, deleting existing client...");
            var deleteClient = clientRepository.findByEmail(clientDTO.getEmail()).get();
            clientRepository.deleteById(deleteClient.getId());
        }

        Client client = Client.builder()
                .fullName(clientDTO.getFullName())
                .dni(clientDTO.getDni())
                .email(clientDTO.getEmail())
                .phone(clientDTO.getPhone())
                .address(clientDTO.getAddress())
                .city(clientDTO.getCity())
                .zipCode(clientDTO.getZipCode())
                .notes(clientDTO.getNotes())
                .build();
        client.setDeleted(false);

        Client savedClient = clientRepository.save(client);

        // Create traceability event
        String desc = String.format("Cliente registrado: %s (DNI: %s, Email: %s, Teléfono: %s)",
                savedClient.getFullName(), savedClient.getDni(), savedClient.getEmail(), savedClient.getPhone());
        createTraceabilityEvent(Traceability.EventType.CREATED, desc);

        return mapToDTO(savedClient);
    }

    @Transactional(readOnly = true)
    public Page<ClientDTO> getAllClients(Pageable pageable, String search) {
        return clientRepository.findAllNotDeleted(pageable, search)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public ClientDTO getClientById(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (client.getDeleted()) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }

        return mapToDTO(client);
    }

    @Transactional
    public ClientDTO updateClient(UUID id, ClientDTO clientDTO) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (client.getDeleted()) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }

        if (!client.getDni().equals(clientDTO.getDni()) &&
                clientRepository.findByDniAndDeletedFalse(clientDTO.getDni()).isPresent()) {
            throw new ValidationException("Client with this DNI already exists");
        }
        if (!client.getEmail().equals(clientDTO.getEmail()) &&
                clientRepository.findByEmailAndDeletedFalse(clientDTO.getEmail()).isPresent()) {
            throw new ValidationException("Client with this email already exists");
        }

        // Track changes for traceability
        List<String> changes = new ArrayList<>();
        if (client.getFullName() != null && !client.getFullName().equals(clientDTO.getFullName())) {
            changes.add("Nombre cambiado de '" + client.getFullName() + "' a '" + clientDTO.getFullName() + "'");
        }
        if (client.getEmail() != null && !client.getEmail().equals(clientDTO.getEmail())) {
            changes.add("Email cambiado de '" + client.getEmail() + "' a '" + clientDTO.getEmail() + "'");
        }
        if (client.getPhone() != null && !client.getPhone().equals(clientDTO.getPhone())) {
            changes.add("Teléfono cambiado de '" + client.getPhone() + "' a '" + clientDTO.getPhone() + "'");
        }
        if (client.getDni() != null && !client.getDni().equals(clientDTO.getDni())) {
            changes.add("DNI cambiado de '" + client.getDni() + "' a '" + clientDTO.getDni() + "'");
        }

        client.setFullName(clientDTO.getFullName());
        client.setDni(clientDTO.getDni());
        client.setEmail(clientDTO.getEmail());
        client.setPhone(clientDTO.getPhone());
        client.setAddress(clientDTO.getAddress());
        client.setCity(clientDTO.getCity());
        client.setZipCode(clientDTO.getZipCode());
        client.setNotes(clientDTO.getNotes());

        Client updatedClient = clientRepository.save(client);

        // Create traceability event
        String desc = "Cliente actualizado: " + updatedClient.getFullName() + ".";
        if (!changes.isEmpty()) {
            desc += " Cambios: " + String.join(", ", changes);
        } else {
            desc += " Sin cambios en los campos principales.";
        }
        createTraceabilityEvent(Traceability.EventType.OTHER, desc);

        return mapToDTO(updatedClient);
    }

    @Transactional
    public void deleteClient(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        client.setDeleted(true);
        clientRepository.save(client);

        // Create traceability event
        String desc = String.format("Cliente eliminado (soft delete): %s (DNI: %s)", client.getFullName(), client.getDni());
        createTraceabilityEvent(Traceability.EventType.OTHER, desc);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String email = auth.getName();
            return userRepository.findByEmail(email).orElse(null);
        }
        return null;
    }

    private void createTraceabilityEvent(Traceability.EventType eventType, String description) {
        User currentUser = getCurrentUser();
        Traceability traceability = Traceability.builder()
                .vehicle(null)
                .eventType(eventType)
                .description(description)
                .eventDate(LocalDateTime.now())
                .user(currentUser)
                .build();

        traceabilityRepository.save(traceability);
    }

    private ClientDTO mapToDTO(Client client) {
        return ClientDTO.builder()
                .id(client.getId())
                .fullName(client.getFullName())
                .dni(client.getDni())
                .email(client.getEmail())
                .phone(client.getPhone())
                .address(client.getAddress())
                .city(client.getCity())
                .zipCode(client.getZipCode())
                .notes(client.getNotes())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }
}
