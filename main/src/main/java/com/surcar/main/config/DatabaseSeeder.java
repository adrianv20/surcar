package com.surcar.main.config;

import com.surcar.main.entity.*;
import com.surcar.main.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Configuration
public class DatabaseSeeder {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);
    private final Random random = new Random();

    @Bean
    @Transactional
    public CommandLineRunner initDatabase(
            UserRepository userRepository,
            VehicleRepository vehicleRepository,
            ClientRepository clientRepository,
            ReservationRepository reservationRepository,
            SaleRepository saleRepository,
            TraceabilityRepository traceabilityRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            logger.info("Initializing comprehensive database seeding...");

            if (userRepository.count() > 0) {
                logger.info("Database is not empty. Skipping seeding.");
                return;
            }

            // --- SEED USERS ---
            List<User> users = new ArrayList<>();
            users.add(createUser("admin@surcar.com", "Admin Boss", User.UserRole.ADMIN, passwordEncoder));
            users.add(createUser("seller1@surcar.com", "John Seller", User.UserRole.SELLER, passwordEncoder));
            users.add(createUser("seller2@surcar.com", "Maria Seller", User.UserRole.SELLER, passwordEncoder));
            users.add(createUser("manager1@surcar.com", "Robert Manager", User.UserRole.MANAGER, passwordEncoder));
            users.add(createUser("seller3@surcar.com", "Luis Seller", User.UserRole.SELLER, passwordEncoder));
            userRepository.saveAll(users);

            List<User> sellers = users.stream().filter(u -> u.getRole() == User.UserRole.SELLER).toList();
            User systemAdmin = users.get(0);

            // --- SEED CLIENTS ---
            List<Client> clients = new ArrayList<>();
            String[] firstNames = { "Ana", "Pedro", "Juan", "Marta", "Luis", "Carlos", "Elena", "Sofia", "Miguel",
                    "Lucia", "Laura", "Javier", "David", "Sara", "Daniel" };
            String[] lastNames = { "Garcia", "Rodriguez", "Martinez", "Lopez", "Sanchez", "Perez", "Gomez", "Martin",
                    "Jimenez", "Ruiz", "Hernandez", "Diaz", "Moreno", "Muñoz", "Alvarez" };
            String[] cities = { "Madrid", "Barcelona", "Valencia", "Sevilla", "Zaragoza", "Malaga", "Murcia", "Palma",
                    "Bilbao", "Alicante" };

            for (int i = 0; i < 30; i++) {
                String fn = firstNames[random.nextInt(firstNames.length)];
                String ln = lastNames[random.nextInt(lastNames.length)];
                String dni = String.format("%08d%c", 10000000 + i * 13579, (char) ('A' + random.nextInt(26)));

                clients.add(Client.builder()
                        .fullName(fn + " " + ln)
                        .dni(dni)
                        .email(fn.toLowerCase() + "." + ln.toLowerCase() + i + "@example.com")
                        .phone("+34 " + (600000000 + random.nextInt(99999999)))
                        .address("Calle " + ln + " " + (random.nextInt(100) + 1))
                        .city(cities[random.nextInt(cities.length)])
                        .zipCode(String.format("%05d", 28000 + random.nextInt(1000)))
                        .notes(random.nextBoolean() ? "Good client" : "Interested in sports cars")
                        .build());
            }
            clientRepository.saveAll(clients);

            // --- SEED VEHICLES ---
            List<Vehicle> vehicles = new ArrayList<>();
            String[][] models = {
                    { "Toyota", "Corolla", "Camry", "RAV4", "Yaris" },
                    { "Ford", "Mustang", "Focus", "Fiesta", "Explorer" },
                    { "Honda", "Civic", "Accord", "CR-V", "Fit" },
                    { "BMW", "X5", "Serie 3", "Serie 5", "X3" },
                    { "Audi", "A3", "A4", "A6", "Q5" },
                    { "Mercedes-Benz", "Clase A", "Clase C", "Clase E", "GLC" },
                    { "Volkswagen", "Golf", "Polo", "Passat", "Tiguan" }
            };
            String[] colors = { "Red", "Black", "White", "Silver", "Blue", "Grey", "Green" };

            for (int i = 0; i < 50; i++) {
                String[] brandGroup = models[random.nextInt(models.length)];
                String brand = brandGroup[0];
                String model = brandGroup[random.nextInt(brandGroup.length - 1) + 1];
                int year = 2015 + random.nextInt(10);
                long kms = random.nextInt(150000);
                BigDecimal price = new BigDecimal(10000 + random.nextInt(40000) + ".00");

                Vehicle.VehicleStatus statusEnum = Vehicle.VehicleStatus.AVAILABLE;
                int r = random.nextInt(10);
                if (r < 2)
                    statusEnum = Vehicle.VehicleStatus.RESERVED;
                else if (r < 5)
                    statusEnum = Vehicle.VehicleStatus.SOLD;

                vehicles.add(Vehicle.builder()
                        .brand(brand)
                        .model(model)
                        .year(year)
                        .vin(UUID.randomUUID().toString().substring(0, 17).toUpperCase())
                        .plate(String.format("%04d %c%c%c", random.nextInt(10000),
                                (char) ('B' + random.nextInt(20)), (char) ('B' + random.nextInt(20)),
                                (char) ('B' + random.nextInt(20))))
                        .price(price)
                        .color(colors[random.nextInt(colors.length)])
                        .kilometers(kms)
                        .status(statusEnum)
                        .description("Vehicle naturally generated. Condition: " + (kms < 50000 ? "Excellent" : "Good"))
                        .build());
            }
            vehicleRepository.saveAll(vehicles);

            // --- SEED TRACEABILITY, RESERVATIONS AND SALES ---
            List<Reservation> reservations = new ArrayList<>();
            List<Sale> sales = new ArrayList<>();
            List<Traceability> traces = new ArrayList<>();

            for (Vehicle v : vehicles) {
                // Creation trace
                traces.add(Traceability.builder()
                        .vehicle(v)
                        .eventType(Traceability.EventType.CREATED)
                        .description("Vehicle registered in the system")
                        .eventDate(LocalDateTime.now().minusDays(random.nextInt(100) + 30))
                        .user(systemAdmin)
                        .build());

                if (v.getStatus() == Vehicle.VehicleStatus.RESERVED) {
                    Client c = clients.get(random.nextInt(clients.size()));
                    LocalDateTime resDate = LocalDateTime.now().minusDays(random.nextInt(5));

                    reservations.add(Reservation.builder()
                            .vehicle(v)
                            .client(c)
                            .reservationDate(resDate)
                            .expirationDate(resDate.plusDays(7))
                            .amount(new BigDecimal("500.00"))
                            .status(Reservation.ReservationStatus.ACTIVE)
                            .notes("Reserved by web")
                            .build());

                    traces.add(Traceability.builder()
                            .vehicle(v)
                            .eventType(Traceability.EventType.RESERVED)
                            .description("Vehicle reserved by " + c.getFullName())
                            .eventDate(resDate)
                            .user(sellers.get(random.nextInt(sellers.size())))
                            .build());
                } else if (v.getStatus() == Vehicle.VehicleStatus.SOLD) {
                    Client c = clients.get(random.nextInt(clients.size()));
                    User s = sellers.get(random.nextInt(sellers.size()));
                    LocalDateTime saleDate = LocalDateTime.now().minusDays(random.nextInt(30));

                    // Optional completed reservation before sale
                    if (random.nextBoolean()) {
                        reservations.add(Reservation.builder()
                                .vehicle(v)
                                .client(c)
                                .reservationDate(saleDate.minusDays(3))
                                .expirationDate(saleDate.plusDays(4))
                                .amount(new BigDecimal("500.00"))
                                .status(Reservation.ReservationStatus.COMPLETED)
                                .notes("Converted to sale")
                                .build());
                    }

                    sales.add(Sale.builder()
                            .vehicle(v)
                            .client(c)
                            .seller(s)
                            .saleDate(saleDate)
                            .amount(v.getPrice().subtract(new BigDecimal(random.nextInt(1000))))
                            .paymentMethod(
                                    Sale.PaymentMethod.values()[random.nextInt(Sale.PaymentMethod.values().length)])
                            .notes("Sale completed successfully")
                            .build());

                    traces.add(Traceability.builder()
                            .vehicle(v)
                            .eventType(Traceability.EventType.SOLD)
                            .description("Vehicle sold to " + c.getFullName() + " by " + s.getFullName())
                            .eventDate(saleDate)
                            .user(s)
                            .build());
                }

                // Random Maintenance or Inspection
                if (random.nextInt(10) > 7) {
                    traces.add(Traceability.builder()
                            .vehicle(v)
                            .eventType(Traceability.EventType.MAINTENANCE)
                            .description("Routine oil and filter change")
                            .eventDate(LocalDateTime.now().minusDays(random.nextInt(20) + 10))
                            .user(systemAdmin)
                            .build());
                }
            }

            reservationRepository.saveAll(reservations);
            saleRepository.saveAll(sales);
            traceabilityRepository.saveAll(traces);

            logger.info("Database seeding completed successfully. Generated " + users.size() + " Users, " +
                    clients.size() + " Clients, " + vehicles.size() + " Vehicles, " +
                    reservations.size() + " Reservations, " + sales.size() + " Sales, and " + traces.size()
                    + " Traces.");
        };
    }

    private User createUser(String email, String name, User.UserRole role, PasswordEncoder encoder) {
        return User.builder()
                .email(email)
                .password(encoder.encode("password123")) // Todas las contraseñas son password123
                .fullName(name)
                .phone("+34 600 " + (100000 + random.nextInt(899999)))
                .role(role)
                .active(true)
                .build();
    }
}