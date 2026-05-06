package com.surcar.main.service;

import com.surcar.main.dto.ClientDTO;
import com.surcar.main.entity.Client;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.ClientRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public ClientDTO createClient(ClientDTO clientDTO) {
        // Validate DNI and Email are unique
        if (clientRepository.findByDni(clientDTO.getDni()).isPresent()) {
            throw new ValidationException("Client with this DNI already exists");
        }
        if (clientRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
            throw new ValidationException("Client with this email already exists");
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
        return mapToDTO(savedClient);
    }

    @Transactional(readOnly = true)
    public Page<ClientDTO> getAllClients(Pageable pageable) {
        return clientRepository.findAllNotDeleted(pageable)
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

        // Validate DNI if changed
        if (!client.getDni().equals(clientDTO.getDni()) &&
                clientRepository.findByDni(clientDTO.getDni()).isPresent()) {
            throw new ValidationException("Client with this DNI already exists");
        }

        // Validate Email if changed
        if (!client.getEmail().equals(clientDTO.getEmail()) &&
                clientRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
            throw new ValidationException("Client with this email already exists");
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
        return mapToDTO(updatedClient);
    }

    @Transactional
    public void deleteClient(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        client.setDeleted(true);
        clientRepository.save(client);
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
