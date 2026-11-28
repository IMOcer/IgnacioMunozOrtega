package com.uem.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uem.model.Order;


public class OrderRepository {

    private static final Logger log = LoggerFactory.getLogger(OrderRepository.class);

    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper();

    public OrderRepository() {
        this(Paths.get(System.getProperty("user.home"), "order-management", "orders.json"));
    }

    public OrderRepository(Path file) {
        this.file = file;
    }

    public List<Order> load() {
        try {
            if (Files.notExists(file)) {
                copyInitialOrders();
            }
            List<Order> orders = mapper.readValue(file.toFile(), new TypeReference<List<Order>>() {});
            log.info("Pedidos cargados desde {}", file);
            return orders;
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo " + file, e);
        }
    }

    public void save(List<Order> orders) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), orders);
        log.info("Guardados {} pedidos en {}", orders.size(), file);
    }

    private void copyInitialOrders() throws IOException {
        Files.createDirectories(file.getParent());
        try (InputStream input = OrderRepository.class.getResourceAsStream("/orders.json")) {
            if (input == null) {
                throw new IllegalStateException("No se encuentra orders.json en resources");
            }
            Files.copy(input, file);
            log.info("Creado {} con los pedidos iniciales", file);
        }
    }
}