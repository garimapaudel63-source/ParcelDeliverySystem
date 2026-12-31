package view;

import controller.ParcelController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.DeliveryZone;
import model.Parcel;
import model.ParcelRepository;

public class ParcelFrame extends JFrame {
    private final ParcelController controller;
    private final String dispatcherEmail;

    private final JLabel totalValueLabel = new JLabel("0");
    private final JLabel pendingValueLabel = new JLabel("0");
    private final JLabel transitValueLabel = new JLabel("0");
    private final JLabel revenueValueLabel = new JLabel("Rs. 0");
    private final JLabel queueLabel = new JLabel("Queue: -");
    private final JLabel statusBarLabel = new JLabel("Ready");

    private final DefaultTableModel crudTableModel = new DefaultTableModel(
        new Object[]{"Tracking ID", "Title", "Zone", "Weight (kg)", "Fee (NPR)", "Date", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel searchTableModel = new DefaultTableModel(
        new Object[]{"Tracking ID", "Title", "Zone", "Date", "Fee (NPR)", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable crudTable = new JTable(crudTableModel);
    private final JTable searchTable = new JTable(searchTableModel);

    private final JTextField trackingField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JComboBox<DeliveryZone> zoneCombo = new JComboBox<>(DeliveryZone.values());
    private final JTextField weightField = new JTextField();
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Pending", "In Transit", "Delivered"});

    private final JTextField searchField = new JTextField(22);
    private final JComboBox<String> searchModeCombo = new JComboBox<>(new String[]{"All", "Tracking ID", "Zone", "Status"});
    private final JComboBox<String> sortFieldCombo = new JComboBox<>(new String[]{"Tracking ID", "Title", "Zone", "Fee", "Date", "Status"});
    private final JCheckBox ascendingCheck = new JCheckBox("Ascending", true);

    private String selectedOriginalId = null;

    public ParcelFrame(ParcelRepository repository, String dispatcherEmail) {
        this.controller = new ParcelController(repository);
        this.dispatcherEmail = dispatcherEmail;
        initUi();
        refreshAll();
    }

    private void initUi() {
        setTitle("Parcel & Delivery Management System — " + dispatcherEmail);
        setSize(1040, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(UiTheme.BG_LIGHT);

        add(buildDashboardHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("CRUD Workspace", buildCrudPanel());
        tabs.addTab("Search & Sort Hub", buildSearchSortPanel());
        add(tabs, BorderLayout.CENTER);

        statusBarLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(statusBarLabel, BorderLayout.SOUTH);
    }

    private JPanel buildDashboardHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        wrapper.setBackground(UiTheme.BG_LIGHT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 10, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createKpiCard("Total Parcels", totalValueLabel, UiTheme.ACCENT_BLUE));
        kpiGrid.add(createKpiCard("Pending", pendingValueLabel, UiTheme.ACCENT_ORANGE));
        kpiGrid.add(createKpiCard("In Transit", transitValueLabel, new Color(13, 148, 136)));
        kpiGrid.add(createKpiCard("Revenue", revenueValueLabel, UiTheme.NAVY));
        wrapper.add(kpiGrid, BorderLayout.CENTER);

        queueLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_GRAY),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        queueLabel.setBackground(UiTheme.CARD_BG);
        queueLabel.setOpaque(true);
        wrapper.add(queueLabel, BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UiTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel title = new JLabel(label);
        title.setForeground(Color.DARK_GRAY);
        valueLabel.setFont(UiTheme.TITLE_FONT);
        valueLabel.setForeground(UiTheme.NAVY);
        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCrudPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Parcel Intake Form"));
        form.setBackground(UiTheme.CARD_BG);
        form.add(new JLabel("Tracking ID:"));
        form.add(trackingField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Zone:"));
        form.add(zoneCombo);
        form.add(new JLabel("Weight (kg):"));
        form.add(weightField);
        form.add(new JLabel("Status:"));
        form.add(statusCombo);

        JButton addBtn = new JButton("+ Add Parcel");
        addBtn.setBackground(UiTheme.ACCENT_ORANGE);
        JButton updateBtn = new JButton("Update");
        updateBtn.setBackground(UiTheme.ACCENT_BLUE);
        updateBtn.setForeground(Color.WHITE);
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(UiTheme.DANGER_RED);
        deleteBtn.setForeground(Color.WHITE);
        JButton clearBtn = new JButton("Clear");

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(addBtn);
        buttonRow.add(updateBtn);
        buttonRow.add(deleteBtn);
        buttonRow.add(clearBtn);

        form.add(new JLabel("Actions:"));
        form.add(buttonRow);

        panel.add(form, BorderLayout.WEST);

        crudTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        crudTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRow();
            }
        });
        panel.add(new JScrollPane(crudTable), BorderLayout.CENTER);

        addBtn.addActionListener(e -> {
            String err = controller.addParcel(
                trackingField.getText(), titleField.getText(),
                (DeliveryZone) zoneCombo.getSelectedItem(), weightField.getText(),
                (String) statusCombo.getSelectedItem()
            );
            handleMutationResult(err, "Parcel added.");
        });

        updateBtn.addActionListener(e -> {
            if (selectedOriginalId == null) {
                setStatus("Select a parcel row first to update.", true);
                return;
            }
            String err = controller.updateParcel(
                selectedOriginalId, trackingField.getText(), titleField.getText(),
                (DeliveryZone) zoneCombo.getSelectedItem(), weightField.getText(),
                (String) statusCombo.getSelectedItem()
            );
            handleMutationResult(err, "Parcel updated.");
        });

        deleteBtn.addActionListener(e -> {
            if (selectedOriginalId == null) {
                setStatus("Select a parcel row first to delete.", true);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete parcel " + selectedOriginalId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean ok = controller.deleteParcel(selectedOriginalId);
                handleMutationResult(ok ? null : "Delete failed.", "Parcel deleted.");
            }
        });

        clearBtn.addActionListener(e -> clearForm());

        return panel;
    }

    private JPanel buildSearchSortPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setBackground(UiTheme.CARD_BG);
        controls.setBorder(BorderFactory.createTitledBorder("Search & Sort Controls"));

        JButton searchBtn = new JButton("Search");
        JButton applySortBtn = new JButton("Apply Sort");
        JButton resetBtn = new JButton("Reset");

        controls.add(new JLabel("Query:"));
        controls.add(searchField);
        controls.add(searchModeCombo);
        controls.add(searchBtn);
        controls.add(new JLabel("Sort By:"));
        controls.add(sortFieldCombo);
        controls.add(ascendingCheck);
        controls.add(applySortBtn);
        controls.add(resetBtn);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(searchTable), BorderLayout.CENTER);

        Runnable runSearchAndSort = () -> {
            List<Parcel> filtered = controller.search(searchField.getText(), (String) searchModeCombo.getSelectedItem());
            List<Parcel> sorted = controller.sort(filtered, (String) sortFieldCombo.getSelectedItem(), ascendingCheck.isSelected());
            populateSearchTable(sorted);
            setStatus("Found " + sorted.size() + " record(s).", false);
        };

        searchBtn.addActionListener(e -> runSearchAndSort.run());
        applySortBtn.addActionListener(e -> runSearchAndSort.run());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            searchModeCombo.setSelectedIndex(0);
            ascendingCheck.setSelected(true);
            populateSearchTable(controller.getAllParcels());
            setStatus("Showing all parcels.", false);
        });

        return panel;
    }

    private void loadSelectedRow() {
        int row = crudTable.getSelectedRow();
        if (row < 0) return;
        selectedOriginalId = crudTableModel.getValueAt(row, 0).toString();
        trackingField.setText(selectedOriginalId);
        titleField.setText(crudTableModel.getValueAt(row, 1).toString());
        String zoneLabel = crudTableModel.getValueAt(row, 2).toString();
        for (DeliveryZone z : DeliveryZone.values()) {
            if (z.getLabel().equals(zoneLabel)) {
                zoneCombo.setSelectedItem(z);
                break;
            }
        }
        weightField.setText(crudTableModel.getValueAt(row, 3).toString());
        statusCombo.setSelectedItem(crudTableModel.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        selectedOriginalId = null;
        crudTable.clearSelection();
        trackingField.setText("");
        titleField.setText("");
        zoneCombo.setSelectedIndex(0);
        weightField.setText("");
        statusCombo.setSelectedIndex(0);
    }

    private void handleMutationResult(String error, String successMessage) {
        if (error != null) {
            setStatus(error, true);
            JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        clearForm();
        refreshAll();
        setStatus(successMessage, false);
    }

    private void refreshAll() {
        List<Parcel> all = controller.getAllParcels();
        crudTableModel.setRowCount(0);
        for (Parcel p : all) {
            crudTableModel.addRow(new Object[]{
                p.getTrackingId(), p.getTitle(), p.getZone().getLabel(),
                p.getWeightKg(), String.format("%.2f", p.getFee()),
                p.getCreatedDate(), p.getStatus()
            });
        }
        populateSearchTable(all);

        totalValueLabel.setText(String.valueOf(controller.getTotalCount()));
        pendingValueLabel.setText(String.valueOf(controller.getPendingCount()));
        transitValueLabel.setText(String.valueOf(controller.getTransitCount()));
        revenueValueLabel.setText(String.format("Rs. %.0f", controller.getTotalRevenue()));

        List<String> queue = controller.getQueueItems();
        queueLabel.setText("FIFO Intake Queue: " + (queue.isEmpty() ? "Empty" : String.join(" -> ", queue)));
    }

    private void populateSearchTable(List<Parcel> list) {
        searchTableModel.setRowCount(0);
        for (Parcel p : list) {
            searchTableModel.addRow(new Object[]{
                p.getTrackingId(), p.getTitle(), p.getZone().getLabel(),
                p.getCreatedDate(), String.format("%.2f", p.getFee()), p.getStatus()
            });
        }
    }

    private void setStatus(String message, boolean isError) {
        statusBarLabel.setForeground(isError ? UiTheme.DANGER_RED : UiTheme.NAVY);
        statusBarLabel.setText(message);
    }
}
