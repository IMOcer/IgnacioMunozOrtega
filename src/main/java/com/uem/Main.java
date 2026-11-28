package com.uem;

import java.util.List;

import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.controller.OrderController;
import com.uem.model.Order;
import com.uem.Repository.OrderRepository;
import com.uem.view.OrderView;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        OrderRepository repository = new OrderRepository();
        List<Order> orders = repository.load();
        log.debug("Total orders loaded: {}", orders.size());
        for (Order order : orders) {
            log.debug("Loaded order: {}", order.getId());
        }

        // Initialize MVC
        SwingUtilities.invokeLater(() -> {
            OrderView view = new OrderView();
            new OrderController(view, orders, repository);
        });
    }
}