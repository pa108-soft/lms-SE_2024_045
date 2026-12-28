package lms.ui;

import lms.service.Library;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.service.LibraryController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
    private final Library library;
    private LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JTextField idField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JTextField detailField = new JTextField();
    private final JButton addButton = new JButton("Add Item");


    public MainFrame(LibraryController controller) {
        this.controller = controller;
        this.library = null;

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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        southPanel.add(buttonPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : controller.getItems())  {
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

            String status = item.isBorrowed() ? "Borrowed" : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }
}
