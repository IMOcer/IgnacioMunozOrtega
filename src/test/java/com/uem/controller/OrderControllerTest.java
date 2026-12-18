package com.uem.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.uem.Repository.OrderRepository;
import com.uem.model.Article;
import com.uem.model.Order;
import com.uem.view.OrderView;

class OrderControllerTest {

    @TempDir
    Path tempDir;

    private OrderView view;

    // Monta la app con un único pedido de prueba, sin tocar tus datos reales
    @BeforeEach
    void setUp() {
        OrderRepository repository = new OrderRepository(tempDir.resolve("orders.json"));
        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", List.of(new Article("Teclado", 2, 50.0, 10.0))));
        view = new OrderView();
        new OrderController(view, orders, repository);
    }

    @AfterEach
    void tearDown() {
        view.dispose();
    }

    @Test
    void alArrancarLaListaMuestraLosIds() {
        assertEquals(1, view.getIdList().getModel().getSize());
    }

    // Simula que el usuario hace clic en el primer pedido de la lista
    @Test
    void alSeleccionarUnPedidoSeMuestraSuDetalle() {
        view.getIdList().setSelectedIndex(0);

        assertTrue(view.getResultText().contains("Order ID: O1"));
        assertTrue(view.getEditButton().isEnabled());
    }

    // Simula pulsar "Search" con el buscador vacío
    @Test
    void buscarUnIdQueNoExisteMuestraMensaje() {
        view.getSearchButton().doClick();

        assertEquals("Order not found.", view.getResultText());
        assertFalse(view.getDeleteButton().isEnabled());
    }
}