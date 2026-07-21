package com.surcar.main.service;

import com.surcar.main.dto.SaleDTO;
import com.surcar.main.entity.*;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.exception.ValidationException;
import com.surcar.main.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final TraceabilityRepository traceabilityRepository;

    @Transactional
    public SaleDTO createSale(SaleDTO saleDTO) {
        // Validate vehicle exists and is not sold
        Vehicle vehicle = vehicleRepository.findById(saleDTO.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (vehicle.getStatus() == Vehicle.VehicleStatus.SOLD) {
            throw new ValidationException("Cannot sell an already sold vehicle");
        }

        // Validate client exists
        Client client = clientRepository.findById(saleDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

        // Validate seller exists
        User seller = userRepository.findById(saleDTO.getSellerId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));

        Sale sale = Sale.builder()
                .vehicle(vehicle)
                .client(client)
                .seller(seller)
                .saleDate(LocalDateTime.now())
                .amount(saleDTO.getAmount())
                .paymentMethod(saleDTO.getPaymentMethod())
                .notes(saleDTO.getNotes())
                .build();
        sale.setDeleted(false);

        Sale savedSale = saleRepository.save(sale);

        // Update vehicle status to SOLD
        vehicle.setStatus(Vehicle.VehicleStatus.SOLD);
        vehicleRepository.save(vehicle);

        // Create traceability event
        String noteStr = sale.getNotes() != null && !sale.getNotes().isEmpty()
                ? " (Notas: " + sale.getNotes() + ")"
                : "";
        String desc = String.format("Vehículo vendido al cliente: %s (DNI: %s) por un monto de %,.2f COP%s. Método de pago: %s. Asesor comercial: %s.",
                client.getFullName(), client.getDni(), sale.getAmount(), noteStr,
                sale.getPaymentMethod().name(), seller.getFullName());
        createTraceabilityEvent(vehicle, Traceability.EventType.SOLD, desc);

        return mapToDTO(savedSale);
    }

    @Transactional(readOnly = true)
    public Page<SaleDTO> getAllSales(Pageable pageable) {
        return saleRepository.findAllNotDeleted(pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<SaleDTO> getSalesByVehicle(UUID vehicleId, Pageable pageable) {
        return saleRepository.findByVehicleId(vehicleId, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<SaleDTO> getSalesBySeller(UUID sellerId, Pageable pageable) {
        return saleRepository.findBySellerId(sellerId, pageable)
                .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public SaleDTO getSaleById(UUID id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));

        if (sale.getDeleted()) {
            throw new ResourceNotFoundException("Sale not found with id: " + id);
        }

        return mapToDTO(sale);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String email = auth.getName();
            return userRepository.findByEmail(email).orElse(null);
        }
        return null;
    }

    private void createTraceabilityEvent(Vehicle vehicle, Traceability.EventType eventType, String description) {
        User currentUser = getCurrentUser();
        Traceability traceability = Traceability.builder()
                .vehicle(vehicle)
                .eventType(eventType)
                .description(description)
                .eventDate(LocalDateTime.now())
                .user(currentUser)
                .build();

        traceabilityRepository.save(traceability);
    }

    @Transactional
    public void deleteSale(UUID id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));
        sale.setDeleted(true);
        saleRepository.save(sale);

        // Revert vehicle status back to AVAILABLE
        Vehicle vehicle = sale.getVehicle();
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        vehicleRepository.save(vehicle);

        // Create traceability event
        String desc = String.format("Venta eliminada (anulada). Venta original para el cliente %s (DNI: %s) por un monto de %,.2f COP fue cancelada. El vehículo vuelve a estar disponible.",
                sale.getClient().getFullName(), sale.getClient().getDni(), sale.getAmount());
        createTraceabilityEvent(vehicle, Traceability.EventType.CANCELLED, desc);
    }

    private SaleDTO mapToDTO(Sale sale) {
        return SaleDTO.builder()
                .id(sale.getId())
                .vehicleId(sale.getVehicle().getId())
                .clientId(sale.getClient().getId())
                .sellerId(sale.getSeller().getId())
                .saleDate(sale.getSaleDate())
                .amount(sale.getAmount())
                .paymentMethod(sale.getPaymentMethod())
                .notes(sale.getNotes())
                .createdAt(sale.getCreatedAt())
                .updatedAt(sale.getUpdatedAt())
                .build();
    }
}
