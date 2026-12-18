package com.uem.view;

import javax.swing.*;
import com.uem.model.Article;
import com.uem.model.Order;
import java.awt.*;
import java.net.URL;
import java.util.List;
import java.util.function.Predicate;

public class OrderView extends JFrame {
    private JTextField searchField = new JTextField(10);
    private JButton searchButton = new JButton("Search");
    private JButton newButton = new JButton("New order");
    private JButton editButton = new JButton("Edit order");
    private JButton deleteButton = new JButton("Delete order");
    private DefaultListModel<String> idListModel = new DefaultListModel<>();
    private JList<String> idList = new JList<>(idListModel);
    private JTextArea resultArea = new JTextArea(15, 40);

    public OrderView() {
        setTitle("Order Management");

        URL iconUrl = getClass().getResource("/app.png");
        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Arriba: buscador y botón de nuevo pedido
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Order ID:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(newButton);
        add(topPanel, BorderLayout.NORTH);

        // Izquierda: lista con los ids de todos los pedidos
        idList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(idList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Orders"));
        listScroll.setPreferredSize(new Dimension(130, 0));
        add(listScroll, BorderLayout.WEST);

        // Centro: detalle del pedido
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultArea.setText("Select an order from the list or search by ID.");
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // Abajo: acciones sobre el pedido mostrado
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);
        setOrderActionsEnabled(false);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public String getSearchId() {
        return searchField.getText().trim();
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JButton getNewButton() {
        return newButton;
    }

    public JButton getEditButton() {
        return editButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JList<String> getIdList() {
        return idList;
    }

    public String getSelectedListId() {
        return idList.getSelectedValue();
    }

    public void clearListSelection() {
        idList.clearSelection();
    }

    public void showOrderIds(List<String> ids) {
        idListModel.clear();
        idListModel.addAll(ids);
    }

    // Editar y borrar solo tienen sentido cuando hay un pedido en pantalla
    public void setOrderActionsEnabled(boolean enabled) {
        editButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    public void displayOrder(Order order, Double rate) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(order.getId()).append("\n\n");
        for (Article a : order.getArticles()) {
            sb.append(String.format("%s  x%d  %.2f €  (-%.0f%%)%n",
                    a.getName(), a.getQuantity(), a.getPrice(), a.getDiscount()));
        }

        sb.append(String.format("%nGross total: %.2f €", order.getGrossTotal()));
        sb.append(String.format("%nDiscounted total: %.2f €", order.getDiscountedTotal()));

        if (rate != null) {
            sb.append(String.format("%n%nGross total: %.2f $", order.getGrossTotal() * rate));
            sb.append(String.format("%nDiscounted total: %.2f $", order.getDiscountedTotal() * rate));
            sb.append(String.format("%n(1 € = %.4f $)", rate));
        } else {
            sb.append("\n\nUSD: tipo de cambio no disponible");
        }

        resultArea.setText(sb.toString());
    }

    public void displayMessage(String message) {
        resultArea.setText(message);
    }

    public String getResultText() {
        return resultArea.getText();
    }


    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public Order showOrderForm(Predicate<String> idExists) {
        return new OrderFormDialog(this, null, idExists).showDialog();
    }
    public boolean confirmDelete(String id) {
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete order " + id + "? This cannot be undone.",
                "Delete order", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }
    public Order showEditForm(Order order) {
        return new OrderFormDialog(this, order, id -> false).showDialog();
    }

}