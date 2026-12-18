package com.uem.Repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.uem.model.Article;
import com.uem.model.Order;

class OrderRepositoryTest {

    // Carpeta temporal que JUnit crea y borra solo: así no se toca tu orders.json real
    @TempDir
    Path tempDir;

    @Test
    void loadCopiaLosPedidosInicialesSiNoExisteElFichero() {
        Path file = tempDir.resolve("datos").resolve("orders.json");
        OrderRepository repository = new OrderRepository(file);

        List<Order> orders = repository.load();

        assertTrue(Files.exists(file));
        assertFalse(orders.isEmpty());
    }

    @Test
    void saveGuardaLosPedidosYLoadLosRecupera() throws IOException {
        Path file = tempDir.resolve("orders.json");
        OrderRepository repository = new OrderRepository(file);
        List<Order> orders = new ArrayList<>();
        orders.add(new Order("T-1", List.of(new Article("Lápiz", 2, 1.5, 0))));

        repository.save(orders);
        List<Order> loaded = repository.load();

        assertEquals(1, loaded.size());
        assertEquals("T-1", loaded.get(0).getId());
        assertEquals(2, loaded.get(0).getArticles().get(0).getQuantity());
    }

    @Test
    void loadLanzaExcepcionSiElJsonEstaMal() throws IOException {
        Path file = tempDir.resolve("orders.json");
        Files.writeString(file, "esto no es json");
        OrderRepository repository = new OrderRepository(file);

        assertThrows(IllegalStateException.class, repository::load);
    }
}