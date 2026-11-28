package com.uem.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.uem.model.Article;
import com.uem.model.Order;


public class OrderFormDialog extends JDialog {

    private static final String[] COLUMNS = {"Name", "Quantity", "Unit price (€)", "Discount (%)"};
    private static final int QUANTITY_COLUMN = 1;
    private static final int DISCOUNT_COLUMN = 3;

    private final boolean editMode;
    private final Predicate<String> idExists;
    private final JTextField idField = new JTextField(10);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private Order result;

    public OrderFormDialog(JFrame owner, Order order, Predicate<String> idExists) {
        super(owner, order == null ? "New order" : "Edit order " + order.getId(), true);
        this.editMode = order != null;
        this.idExists = idExists;

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return !editMode || column == QUANTITY_COLUMN || column == DISCOUNT_COLUMN;
            }
        };
        table = new JTable(tableModel);

        if (editMode) {
            idField.setText(order.getId());
            idField.setEditable(false);
            for (Article a : order.getArticles()) {
                tableModel.addRow(new Object[] {a.getName(), a.getQuantity(), a.getPrice(), a.getDiscount()});
            }
        } else {
            tableModel.addRow(new Object[] {"", "", "", "0"});
        }

        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Order ID:"));
        topPanel.add(idField);
        add(topPanel, BorderLayout.NORTH);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(520, 160));
        add(tableScroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (!editMode) {
            JButton addButton = new JButton("Add article");
            JButton removeButton = new JButton("Remove article");
            addButton.addActionListener(e -> tableModel.addRow(new Object[] {"", "", "", "0"}));
            removeButton.addActionListener(e -> removeSelectedRow());
            bottomPanel.add(addButton);
            bottomPanel.add(removeButton);
        }
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> dispose());
        bottomPanel.add(saveButton);
        bottomPanel.add(cancelButton);
        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    /** Abre el formulario y espera a que se cierre. Devuelve el pedido, o null si se cancela. */
    public Order showDialog() {
        setVisible(true);
        return result;
    }

    private void removeSelectedRow() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            tableModel.removeRow(row);
        }
    }

    private void save() {
        // Si el usuario está escribiendo en una celda, se confirma ese valor antes de leer la tabla
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        try {
            Order order = buildOrder();
            if (!editMode && idExists.test(order.getId())) {
                throw new IllegalArgumentException("Order ID " + order.getId() + " already exists. IDs must be unique.");
            }
            result = order;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Order buildOrder() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Order ID is required.");
        }
        if (tableModel.getRowCount() == 0) {
            throw new IllegalArgumentException("Add at least one article.");
        }

        List<Article> articles = new ArrayList<>();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            int line = row + 1;
            String name = cellText(row, 0);
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Article " + line + ": name is required.");
            }
            int quantity = parseInt(cellText(row, 1), "Article " + line + ": quantity must be a whole number.");
            if (quantity <= 0) {
                throw new IllegalArgumentException("Article " + line + ": quantity must be greater than 0.");
            }
            double price = parseDouble(cellText(row, 2), "Article " + line + ": unit price must be a number.");
            if (price < 0) {
                throw new IllegalArgumentException("Article " + line + ": unit price cannot be negative.");
            }
            double discount = parseDouble(cellText(row, 3), "Article " + line + ": discount must be a number.");
            if (discount < 0 || discount > 100) {
                throw new IllegalArgumentException("Article " + line + ": discount must be between 0 and 100.");
            }
            articles.add(new Article(name, quantity, price, discount));
        }
        return new Order(id, articles);
    }

    private String cellText(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString().trim();
    }

    private int parseInt(String text, String errorMessage) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private double parseDouble(String text, String errorMessage) {
        try {
            return Double.parseDouble(text.replace(',', '.'));   // acepta 12,5 y 12.5
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}