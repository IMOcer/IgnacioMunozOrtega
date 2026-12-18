package com.uem.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.uem.model.Article;
import com.uem.model.Order;

class OrderViewTest {

    private OrderView view;

    @BeforeEach
    void setUp() {
        view = new OrderView();
    }

    // Cierra la ventana que abre cada test
    @AfterEach
    void tearDown() {
        view.dispose();
    }

    @Test
    void displayOrderSinTipoDeCambioLoIndica() {
        Order order = new Order("O1", List.of(new Article("Ratón", 1, 30.0, 0.0)));

        view.displayOrder(order, null);

        assertTrue(view.getResultText().contains("tipo de cambio no disponible"));
    }

    @Test
    void displayOrderConTipoDeCambioMuestraDolares() {
        Order order = new Order("O1", List.of(new Article("Ratón", 1, 30.0, 0.0)));

        view.displayOrder(order, 1.10);

        assertTrue(view.getResultText().contains("$"));
    }

    @Test
    void showOrderIdsRellenaLaLista() {
        view.showOrderIds(List.of("A", "B"));

        assertEquals(2, view.getIdList().getModel().getSize());
    }

    @Test
    void setOrderActionsEnabledActivaEditarYBorrar() {
        view.setOrderActionsEnabled(true);

        assertTrue(view.getEditButton().isEnabled());
        assertTrue(view.getDeleteButton().isEnabled());
    }
}