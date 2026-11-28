package com.uem.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.Searcher;
import com.uem.Service.ExchangeRateService;
import com.uem.model.Order;
import com.uem.Repository.OrderRepository;
import com.uem.view.OrderView;
import java.io.IOException;
import com.uem.model.Article;

public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    OrderView view;

    List<Order> orders;

    Searcher searcher;

    ExchangeRateService exchangeRateService;

    OrderRepository repository;

    
    Order currentOrder;

    public OrderController(OrderView view, List<Order> orders, OrderRepository repository) {
        
        this.view = view;
        this.orders = orders;
        this.repository = repository;
        this.searcher = new Searcher();
        this.exchangeRateService = new ExchangeRateService();

        view.getSearchButton().addActionListener(e -> searchOrder());
        view.getNewButton().addActionListener(e -> createOrder());
        view.getDeleteButton().addActionListener(e -> deleteOrder());
        view.getEditButton().addActionListener(e -> editOrder());
        view.getIdList().addListSelectionListener(e -> {
            
            String id = view.getSelectedListId();
            if (!e.getValueIsAdjusting() && id != null) {
                showOrder(id);
            }
        });

        refreshIdList();
    }

    private void searchOrder() {
        view.clearListSelection();
        showOrder(view.getSearchId());
    }

    private void showOrder(String id) {
        Order order = searcher.findOrderById(id, orders);

        if (order != null) {
            log.info("Order found: {}", id);
            currentOrder = order;
            Double rate = exchangeRateService.getEurToUsdRate();
            view.displayOrder(order, rate);
            view.setOrderActionsEnabled(true);
        } else {
            log.info("Order not found: {}", id);
            currentOrder = null;
            view.displayMessage("Order not found.");
            view.setOrderActionsEnabled(false);
        }
    }

    private void refreshIdList() {
        view.showOrderIds(orders.stream().map(Order::getId).toList());
    }
        
    private boolean saveOrders() {
        try {
            repository.save(orders);
            return true;
        } catch (IOException e) {
            log.error("No se pudieron guardar los pedidos", e);
            view.showError("Could not save orders: " + e.getMessage());
            return false;
        }
    }

    private void createOrder() {
       
        Order newOrder = view.showOrderForm(id -> searcher.findOrderById(id, orders) != null);
        if (newOrder == null) {
            return; 
        }

        orders.add(newOrder);
        if (!saveOrders()) {
            orders.remove(newOrder);
            return;
        }

        log.info("Order created: {}", newOrder.getId());
        refreshIdList();
        showOrder(newOrder.getId());
    }
        private void deleteOrder() {
        if (currentOrder == null || !view.confirmDelete(currentOrder.getId())) {
            return;
        }

        Order deleted = currentOrder;
        int index = orders.indexOf(deleted);
        orders.remove(index);
        if (!saveOrders()) {
            orders.add(index, deleted);
            return;
        }

        log.info("Order deleted: {}", deleted.getId());
        currentOrder = null;
        refreshIdList();
        view.setOrderActionsEnabled(false);
        view.displayMessage("Order " + deleted.getId() + " deleted.");
    }
        private void editOrder() {
        if (currentOrder == null) {
            return;
        }

        Order edited = view.showEditForm(currentOrder);
        if (edited == null) {
            return; // cancelado
        }

        List<Article> previousArticles = currentOrder.getArticles();
        currentOrder.setArticles(edited.getArticles());
        if (!saveOrders()) {
            currentOrder.setArticles(previousArticles);
            return;
        }

        log.info("Order edited: {}", currentOrder.getId());
        showOrder(currentOrder.getId());
    }
}