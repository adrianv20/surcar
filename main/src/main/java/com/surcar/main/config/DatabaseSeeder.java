package com.surcar.main.config;

import com.surcar.main.entity.*;
import com.surcar.main.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
            SystemSettingRepository systemSettingRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate) {

        return args -> {
            logger.info("Checking database entity counts for comprehensive seeding...");

            // Alter traceability table to make vehicle_id nullable if it's not
            try {
                jdbcTemplate.execute("ALTER TABLE traceability ALTER COLUMN vehicle_id DROP NOT NULL");
                logger.info("Successfully dropped NOT NULL constraint on traceability.vehicle_id");
            } catch (Exception e) {
                logger.info("Could not drop NOT NULL constraint on traceability.vehicle_id (maybe it is already optional or not PostgreSQL/H2): " + e.getMessage());
            }

            // Seed default settings
            if (systemSettingRepository.count() == 0) {
                logger.info("Seeding default system settings...");
                SystemSetting nameSetting = SystemSetting.builder().settingKey("dealership_name").settingValue("AutoTrace Pro").build();
                nameSetting.setDeleted(false);
                systemSettingRepository.save(nameSetting);

                SystemSetting addressSetting = SystemSetting.builder().settingKey("dealership_address").settingValue("Calle 100 # 15-20, Bogotá").build();
                addressSetting.setDeleted(false);
                systemSettingRepository.save(addressSetting);

                SystemSetting phoneSetting = SystemSetting.builder().settingKey("dealership_phone").settingValue("+57 300 123 4567").build();
                phoneSetting.setDeleted(false);
                systemSettingRepository.save(phoneSetting);

                SystemSetting emailSetting = SystemSetting.builder().settingKey("dealership_email").settingValue("contacto@autotracepro.com").build();
                emailSetting.setDeleted(false);
                systemSettingRepository.save(emailSetting);

                SystemSetting feeSetting = SystemSetting.builder().settingKey("reservation_fee_percentage").settingValue("5").build();
                feeSetting.setDeleted(false);
                systemSettingRepository.save(feeSetting);
            }


            long usersCount = userRepository.count();
            long clientsCount = clientRepository.count();
            long vehiclesCount = vehicleRepository.count();
            long salesCount = saleRepository.count();
            long reservationsCount = reservationRepository.count();

            // If we already have at least 50 records in each main entity, skip seeding
            if (usersCount > 0 && clientsCount >= 50 && vehiclesCount >= 50 && salesCount >= 50 && reservationsCount >= 50) {
                logger.info("Database already contains sufficient records (users: {}, clients: {}, vehicles: {}, sales: {}, reservations: {}). Skipping seeding.",
                        usersCount, clientsCount, vehiclesCount, salesCount, reservationsCount);
                return;
            }

            logger.info("Existing counts are insufficient. Cleaning database to perform a clean comprehensive seeding...");

            // Clean database in dependency order
            traceabilityRepository.deleteAll();
            saleRepository.deleteAll();
            reservationRepository.deleteAll();
            vehicleRepository.deleteAll();
            clientRepository.deleteAll();
            userRepository.deleteAll();

            logger.info("Database cleaned. Starting seeding...");

            // --- 1. SEED USERS ---
            List<User> users = new ArrayList<>();
            users.add(createUser("admin@surcar.com", "Admin Boss", User.UserRole.ADMIN, passwordEncoder));
            users.add(createUser("seller1@surcar.com", "John Seller", User.UserRole.SELLER, passwordEncoder));
            users.add(createUser("seller2@surcar.com", "Maria Seller", User.UserRole.SELLER, passwordEncoder));
            users.add(createUser("manager1@surcar.com", "Robert Manager", User.UserRole.MANAGER, passwordEncoder));
            users.add(createUser("seller3@surcar.com", "Luis Seller", User.UserRole.SELLER, passwordEncoder));
            userRepository.saveAll(users);

            List<User> sellers = users.stream().filter(u -> u.getRole() == User.UserRole.SELLER).toList();
            User systemAdmin = users.get(0);

            // --- 2. SEED CLIENTS (At least 60 clients) ---
            List<Client> clients = new ArrayList<>();
            String[] firstNames = { 
                "Ana", "Pedro", "Juan", "Marta", "Luis", "Carlos", "Elena", "Sofia", "Miguel", "Lucia", 
                "Laura", "Javier", "David", "Sara", "Daniel", "Andres", "Camila", "Mateo", "Valentina", 
                "Alejandro", "Isabella", "Nicolas", "Gabriela", "Santiago", "Mariana", "Sebastian", "Paula" 
            };
            String[] lastNames = { 
                "Garcia", "Rodriguez", "Martinez", "Lopez", "Sanchez", "Perez", "Gomez", "Martin", "Jimenez", 
                "Ruiz", "Hernandez", "Diaz", "Moreno", "Muñoz", "Alvarez", "Castro", "Romero", "Herrera", 
                "Fernandez", "Torres", "Ramirez", "Flores", "Vargas", "Guzman", "Ortiz", "Silva", "Ramos" 
            };
            String[] cities = { 
                "Bogota", "Medellin", "Cali", "Barranquilla", "Cartagena", "Bucaramanga", 
                "Pereira", "Santa Marta", "Ibague", "Manizales", "Cucuta", "Villavicencio" 
            };

            for (int i = 0; i < 65; i++) {
                String fn = firstNames[random.nextInt(firstNames.length)];
                String ln = lastNames[random.nextInt(lastNames.length)];
                String dni = String.format("%08d%c", 10000000 + i * 17493 + random.nextInt(9000),
                        (char) ('A' + random.nextInt(26)));

                clients.add(Client.builder()
                        .fullName(fn + " " + ln)
                        .dni(dni)
                        .email(fn.toLowerCase() + "." + ln.toLowerCase() + i + "@example.com")
                        .phone("+57 " + (3000000000L + random.nextInt(100000000)))
                        .address("Calle " + ln + " #" + (random.nextInt(100) + 1) + "-" + (random.nextInt(90) + 10))
                        .city(cities[random.nextInt(cities.length)])
                        .zipCode(String.format("%06d", 110000 + random.nextInt(10000)))
                        .notes(random.nextBoolean() ? "Good client" : "Interested in sports cars / SUVs")
                        .build());
            }
            clientRepository.saveAll(clients);

            // --- 3. SEED VEHICLES (150 vehicles) ---
            List<Vehicle> vehicles = new ArrayList<>();
            String[][] models = {
                    { "Toyota", "Corolla", "Camry", "RAV4", "Yaris", "Fortuner", "Hilux", "Land Cruiser" },
                    { "Ford", "Mustang", "Focus", "Explorer", "F-150", "Ranger", "Bronco", "Edge" },
                    { "Honda", "Civic", "Accord", "CR-V", "HR-V", "Pilot", "Fit", "City" },
                    { "BMW", "X5", "Serie 3", "Serie 5", "X3", "X1", "X6", "M3" },
                    { "Audi", "A3", "A4", "A6", "Q5", "Q3", "Q7", "e-tron" },
                    { "Mercedes-Benz", "Clase A", "Clase C", "Clase E", "GLC", "GLE", "GLA", "CLA" },
                    { "Volkswagen", "Golf", "Polo", "Passat", "Tiguan", "Jetta", "Taos", "Amarok" },
                    { "Chevrolet", "Onix", "Tracker", "Cruze", "Equinox", "Colorado", "Silverado", "Camaro" },
                    { "Nissan", "Versa", "Sentra", "Kicks", "Frontier", "Qashqai", "X-Trail", "Patrol" },
                    { "Mazda", "Mazda 3", "CX-30", "CX-5", "CX-9", "Mazda 2", "MX-5", "CX-50" },
                    { "Hyundai", "Accent", "Elantra", "Tucson", "Santa Fe", "Creta", "Kona", "HB20" },
                    { "Kia", "Picanto", "Rio", "Cerato", "Sportage", "Sorento", "Sonet", "Niro" }
            };
            String[] colors = { "Rojo", "Negro", "Blanco", "Plateado", "Azul", "Gris", "Verde", "Dorado" };

            for (int i = 0; i < 150; i++) {
                String[] brandGroup = models[random.nextInt(models.length)];
                String brand = brandGroup[0];
                String model = brandGroup[random.nextInt(brandGroup.length - 1) + 1];
                int year = 2016 + random.nextInt(10);
                long kms = random.nextInt(160000);
                
                // Price in standard range (to fit numeric(10,2) DB constraint)
                BigDecimal price = new BigDecimal(15_000 + random.nextInt(80_000) + ".00");

                // Assign status deterministically to guarantee targets
                Vehicle.VehicleStatus statusEnum;
                if (i < 60) {
                    statusEnum = Vehicle.VehicleStatus.SOLD; // First 60 are sold
                } else if (i < 95) {
                    statusEnum = Vehicle.VehicleStatus.RESERVED; // Next 35 are reserved
                } else {
                    statusEnum = Vehicle.VehicleStatus.AVAILABLE; // Remaining 55 are available
                }

                Vehicle.VehicleCondition conditionEnum = Vehicle.VehicleCondition.NEW;
                if (kms > 70000) {
                    conditionEnum = Vehicle.VehicleCondition.USED;
                } else if (kms > 15000) {
                    conditionEnum = Vehicle.VehicleCondition.SEMINEW;
                }

                vehicles.add(Vehicle.builder()
                        .brand(brand)
                        .model(model)
                        .year(year)
                        .vin(UUID.randomUUID().toString().substring(0, 17).toUpperCase())
                        .plate(String.format("%c%c%c%03d", 
                                (char) ('A' + random.nextInt(26)),
                                (char) ('A' + random.nextInt(26)),
                                (char) ('A' + random.nextInt(26)),
                                random.nextInt(1000)))
                        .price(price)
                        .color(colors[random.nextInt(colors.length)])
                        .kilometers(kms)
                        .status(statusEnum)
                        .condition(conditionEnum)
                        .engine(1.2 + (double)random.nextInt(30)/10 + "L")
                        .transmission(random.nextBoolean() ? "Automatica" : "Mecanica")
                        .version("Full Equipment")
                        .sheetTechnicalData("Ficha técnica del vehículo. Motor potente y rendimiento optimizado.")
                        .description("Vehículo naturalmente generado en perfectas condiciones de funcionamiento.")
                        .build());
            }
            vehicleRepository.saveAll(vehicles);

            // --- 4. SEED TRACEABILITY, RESERVATIONS AND SALES (Minimum 60 sales, 75 reservations) ---
            List<Reservation> reservations = new ArrayList<>();
            List<Sale> sales = new ArrayList<>();
            List<Traceability> traces = new ArrayList<>();

            for (int i = 0; i < vehicles.size(); i++) {
                Vehicle v = vehicles.get(i);

                // Creation trace for every vehicle
                traces.add(Traceability.builder()
                        .vehicle(v)
                        .eventType(Traceability.EventType.CREATED)
                        .description("Vehículo registrado en el inventario de Surcar")
                        .eventDate(LocalDateTime.now().minusDays(random.nextInt(120) + 40))
                        .user(systemAdmin)
                        .build());

                if (v.getStatus() == Vehicle.VehicleStatus.RESERVED) {
                    // 35 active reservations
                    Client c = clients.get(random.nextInt(clients.size()));
                    LocalDateTime resDate = LocalDateTime.now().minusDays(random.nextInt(5) + 1);

                    reservations.add(Reservation.builder()
                            .vehicle(v)
                            .client(c)
                            .reservationDate(resDate)
                            .expirationDate(resDate.plusDays(7))
                            .amount(v.getPrice().multiply(new BigDecimal("0.05"))) // 5% of price
                            .status(Reservation.ReservationStatus.ACTIVE)
                            .notes("Reserva activa creada desde el portal")
                            .build());

                    traces.add(Traceability.builder()
                            .vehicle(v)
                            .eventType(Traceability.EventType.RESERVED)
                            .description("Vehículo reservado por " + c.getFullName())
                            .eventDate(resDate)
                            .user(sellers.get(random.nextInt(sellers.size())))
                            .build());

                } else if (v.getStatus() == Vehicle.VehicleStatus.SOLD) {
                    // 60 sales
                    Client c = clients.get(random.nextInt(clients.size()));
                    User s = sellers.get(random.nextInt(sellers.size()));
                    
                    // Spread sales over the last 6 months for chart variety
                    LocalDateTime saleDate = LocalDateTime.now().minusDays(random.nextInt(180));

                    // Generate a completed reservation before the sale for the first 35 sold vehicles
                    if (i < 35) {
                        reservations.add(Reservation.builder()
                                .vehicle(v)
                                .client(c)
                                .reservationDate(saleDate.minusDays(5))
                                .expirationDate(saleDate.plusDays(2))
                                .amount(v.getPrice().multiply(new BigDecimal("0.05")))
                                .status(Reservation.ReservationStatus.COMPLETED)
                                .notes("Reserva completada y convertida en venta final")
                                .build());

                        traces.add(Traceability.builder()
                                .vehicle(v)
                                .eventType(Traceability.EventType.RESERVED)
                                .description("Vehículo pre-reservado por " + c.getFullName())
                                .eventDate(saleDate.minusDays(5))
                                .user(s)
                                .build());
                    }

                    sales.add(Sale.builder()
                            .vehicle(v)
                            .client(c)
                            .seller(s)
                            .saleDate(saleDate)
                            .amount(v.getPrice().subtract(new BigDecimal(random.nextInt(3_000)))) // slight discount
                            .paymentMethod(Sale.PaymentMethod.values()[random.nextInt(Sale.PaymentMethod.values().length)])
                            .notes("Venta liquidada satisfactoriamente")
                            .build());

                    traces.add(Traceability.builder()
                            .vehicle(v)
                            .eventType(Traceability.EventType.SOLD)
                            .description("Vehículo vendido a " + c.getFullName() + " por " + s.getFullName())
                            .eventDate(saleDate)
                            .user(s)
                            .build());

                } else {
                    // AVAILABLE vehicles: Randomly add some cancelled/expired reservations (e.g., 15 records)
                    if (i > 135) {
                        Client c = clients.get(random.nextInt(clients.size()));
                        LocalDateTime failDate = LocalDateTime.now().minusDays(random.nextInt(60) + 15);
                        
                        Reservation.ReservationStatus failStatus = random.nextBoolean() 
                                ? Reservation.ReservationStatus.CANCELLED 
                                : Reservation.ReservationStatus.EXPIRED;

                        reservations.add(Reservation.builder()
                                .vehicle(v)
                                .client(c)
                                .reservationDate(failDate)
                                .expirationDate(failDate.plusDays(7))
                                .amount(v.getPrice().multiply(new BigDecimal("0.05")))
                                .status(failStatus)
                                .notes("Reserva fallida: " + (failStatus == Reservation.ReservationStatus.CANCELLED ? "Cancelada por cliente" : "Expirada sin pago"))
                                .build());

                        traces.add(Traceability.builder()
                                .vehicle(v)
                                .eventType(Traceability.EventType.CREATED) // Re-available trace
                                .description("Reserva " + failStatus.name().toLowerCase() + ". El vehículo vuelve a estar disponible.")
                                .eventDate(failDate.plusDays(7))
                                .user(systemAdmin)
                                .build());
                    }
                }

                // Add random Maintenance/Inspection traces
                if (random.nextInt(10) > 7) {
                    traces.add(Traceability.builder()
                            .vehicle(v)
                            .eventType(Traceability.EventType.MAINTENANCE)
                            .description("Mantenimiento preventivo de concesionario (cambio de aceite y filtros)")
                            .eventDate(LocalDateTime.now().minusDays(random.nextInt(30) + 5))
                            .user(systemAdmin)
                            .build());
                }
            }

            reservationRepository.saveAll(reservations);
            saleRepository.saveAll(sales);
            traceabilityRepository.saveAll(traces);

            logger.info("Database seeding completed successfully.");
            long activeResCount = reservations.stream().filter(r -> r.getStatus() == Reservation.ReservationStatus.ACTIVE).count();
            logger.info("Generated: {} Users, {} Clients, {} Vehicles, {} Reservations ({} active), {} Sales, {} Traces.",
                    userRepository.count(), clientRepository.count(), vehicleRepository.count(),
                    reservationRepository.count(), activeResCount, saleRepository.count(),
                    traceabilityRepository.count());
        };
    }

    private User createUser(String email, String name, User.UserRole role, PasswordEncoder encoder) {
        return User.builder()
                .email(email)
                .password(encoder.encode("password123"))
                .fullName(name)
                .phone("+57 311 " + (1000000 + random.nextInt(8999999)))
                .role(role)
                .active(true)
                .build();
    }
}