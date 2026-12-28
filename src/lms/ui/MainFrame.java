package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.service.LibraryController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class MainFrame extends JFrame {
    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JTextField idField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JTextField detailField = new JTextField();
    private final JButton addButton = new JButton("Add Item");

    private final JComboBox<String> memberCombo = new JComboBox<>();
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");

    public MainFrame(LibraryController controller) {
        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel headingLabel = new JLabel("Library Management System", SwingConstants.CENTER);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        headingLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        add(headingLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("New item"));
        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);
        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        westWrapper.add(formPanel, BorderLayout.NORTH);
        add(westWrapper, BorderLayout.WEST);

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));

        statusLabel = new JLabel("Ready");
        southPanel.add(statusLabel, BorderLayout.WEST);

        populateMembers();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.add(new JLabel("Member:"));
        buttonPanel.add(memberCombo);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        southPanel.add(buttonPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());

        refreshTable();
    }

    private void populateMembers() {
        memberCombo.removeAllItems();
        for (Member member : controller.getMembers()) {
            memberCombo.addItem(member.getMemberId() + " - " + member.getName());
        }
    }

    private int getSelectedModelRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a row in the table first.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return -1;
        }
        return table.convertRowIndexToModel(viewRow);
    }

    private String getSelectedMemberId() {
        String selected = (String) memberCombo.getSelectedItem();
        if (selected == null || !selected.contains(" - ")) {
            return "";
        }
        return selected.split(" - ", 2)[0].trim();
    }

    private void onAdd() {
        String type = (String) typeCombo.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String detail = detailField.getText();

        try {
            controller.addItem(type, id, title, detail);
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable();
            statusLabel.setText("Added item " + id.trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void onBorrow() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            return;
        }

        String itemId = tableModel.getValueAt(modelRow, 0).toString();
        String memberId = getSelectedMemberId();

        try {
            controller.borrow(itemId, memberId);
            refreshTable();
            statusLabel.setText(itemId + " borrowed by " + memberId);
        } catch (ItemNotAvailableException | MemberNotFoundException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Borrow Failed",
                    JOptionPane.WARNING_MESSAGE
            );
            statusLabel.setText("Cannot borrow: " + ex.getMessage());
        }
    }

    private void onReturn() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            return;
        }

        String itemId = tableModel.getValueAt(modelRow, 0).toString();

        try {
            controller.giveBack(itemId);
            refreshTable();
            statusLabel.setText("Returned " + itemId);
        } catch (ItemNotAvailableException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Return Failed",
                    JOptionPane.WARNING_MESSAGE
            );
            statusLabel.setText("Cannot return: " + ex.getMessage());
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : controller.getItems()) {
            String type;
            String detail;

            if (item instanceof Book book) {
                type = "Book";
                detail = book.getAuthor();
            } else if (item instanceof DVD dvd) {
                type = "DVD";
                detail = dvd.getDurationMinutes() + " min";
            } else if (item instanceof Magazine magazine) {
                type = "Magazine";
                detail = "Issue " + magazine.getIssueNumber();
            } else {
                type = item.getClass().getSimpleName();
                detail = "";
            }

            String status = item.isBorrowed() ? "On loan: " + item.getBorrower() : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }
}