
package labinventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final String DATA_FILE = "inventory.dat";

    private final InventoryManager mgr = new InventoryManager();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Category", "Qty",
                    "Location", "Status", "Assigned To", "Details"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(18);

    private interface Action {
        void run() throws Exception;
    }

    public MainFrame() {
        super("Laboratory Equipment Inventory Management System");

        try {
            mgr.load(DATA_FILE);
        } catch (Exception ex) {
            showError("Could not load saved data: " + ex.getMessage());
        }

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAndExit();
            }
        });

        // Top: search bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton searchBtn = new JButton("Search");
        JButton showAll = new JButton("Show All");

        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(searchBtn);
        top.add(showAll);

        searchBtn.addActionListener(
                e -> refresh(mgr.search(searchField.getText())));

        searchField.addActionListener(
                e -> refresh(mgr.search(searchField.getText())));

        showAll.addActionListener(e -> {
            searchField.setText("");
            refresh(mgr.getAll());
        });

        // Bottom: action buttons (2 rows so all 12 buttons fit without clipping)
        JPanel bottom = new JPanel(new GridLayout(2, 6, 4, 4));
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        addButton(bottom, "Add", this::addDialog);
        addButton(bottom, "Edit", this::edit);
        addButton(bottom, "Assign", this::assign);
        addButton(bottom, "Return", this::giveBack);

        // New History button
        addButton(bottom, "History", this::history);

        addButton(bottom, "Move", this::move);
        addButton(bottom, "Change Status", this::changeStatus);
        addButton(bottom, "Log Maintenance", this::logMaintenance);
        addButton(bottom, "Maint. Records", this::viewMaintenance);
        addButton(bottom, "Retire", this::retire);
        addButton(bottom, "Summary", this::summary);
        addButton(bottom, "Export CSV", this::export);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setSize(1100, 520);
        setLocationRelativeTo(null);

        refresh(mgr.getAll());
    }

    private void addButton(JPanel p, String text, Action a) {
        JButton b = new JButton(text);

        b.addActionListener(e -> {
            try {
                a.run();
                refresh(mgr.search(searchField.getText()));
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        p.add(b);
    }

    private void refresh(List<Equipment> list) {
        model.setRowCount(0);

        for (Equipment e : list) {
            model.addRow(new Object[]{
                    e.getId(),
                    e.getName(),
                    e.getType(),
                    e.getCategory(),
                    e.getQuantity(),
                    e.getLocation(),
                    e.getStatus(),
                    e.getAssignedTo() == null ? "" : e.getAssignedTo(),
                    e.getDetails()
            });
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(
                this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String selectedId() {
        int row = table.getSelectedRow();

        if (row < 0) {
            throw new IllegalStateException(
                    "Please select an equipment row first.");
        }

        // Convert the selected view row to the correct model row.
        row = table.convertRowIndexToModel(row);

        return model.getValueAt(row, 0).toString();
    }

    private void addDialog() throws Exception {
        JComboBox<String> type = new JComboBox<>(
                new String[]{"Electrical", "Measuring", "Computer", "Network"});

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField cat = new JTextField();
        JTextField qty = new JTextField("1");
        JTextField loc = new JTextField();
        JTextField extra = new JTextField();

        JPanel p = new JPanel(new GridLayout(0, 2, 4, 4));

        p.add(new JLabel("Type:"));
        p.add(type);

        p.add(new JLabel("ID:"));
        p.add(id);

        p.add(new JLabel("Name:"));
        p.add(name);

        p.add(new JLabel("Category:"));
        p.add(cat);

        p.add(new JLabel("Quantity:"));
        p.add(qty);

        p.add(new JLabel("Location:"));
        p.add(loc);

        JLabel extraLabel = new JLabel("Voltage rating:");
        type.addActionListener(ev -> {
            String sel = (String) type.getSelectedItem();
            if ("Electrical".equals(sel)) {
                extraLabel.setText("Voltage rating:");
            } else if ("Measuring".equals(sel)) {
                extraLabel.setText("Last calibration:");
            } else if ("Network".equals(sel)) {
                extraLabel.setText("Model:");
            } else {
                extraLabel.setText("Specs:");
            }
        });

        p.add(extraLabel);
        p.add(extra);

        if (JOptionPane.showConfirmDialog(
                this, p, "Add Equipment",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        int q;

        try {
            q = Integer.parseInt(qty.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Quantity must be a whole number.");
        }

        String t = (String) type.getSelectedItem();

        Equipment e;

        if ("Electrical".equals(t)) {
            e = new ElectricalEquipment(
                    id.getText(), name.getText(), cat.getText(),
                    q, loc.getText(), extra.getText());

        } else if ("Measuring".equals(t)) {
            e = new MeasuringInstrument(
                    id.getText(), name.getText(), cat.getText(),
                    q, loc.getText(), extra.getText());

        } else if ("Network".equals(t)) {
            e = new NetworkEquipment(
                    id.getText(), name.getText(), cat.getText(),
                    q, loc.getText(), extra.getText());

        } else {
            e = new ComputerEquipment(
                    id.getText(), name.getText(), cat.getText(),
                    q, loc.getText(), extra.getText());
        }

        mgr.addEquipment(e);
    }
    
private void edit() throws Exception {
        String id = selectedId();
        Equipment e = mgr.find(id);
        if (e.getStatus() == Status.RETIRED) {
            throw new IllegalStateException("Retired equipment cannot be edited.");
        }
        JTextField name = new JTextField(e.getName());
        JTextField cat = new JTextField(e.getCategory());
        JTextField qty = new JTextField(String.valueOf(e.getQuantity()));
        JTextField loc = new JTextField(e.getLocation());
        JTextField detail = new JTextField(e.getDetailValue());
        JPanel p = new JPanel(new GridLayout(0, 2, 4, 4));
        p.add(new JLabel("Type:"));
        p.add(new JLabel(e.getType()));
        p.add(new JLabel("Name:"));
        p.add(name);
        p.add(new JLabel("Category:"));
        p.add(cat);
        p.add(new JLabel("Quantity:"));
        p.add(qty);
        p.add(new JLabel("Location:"));
        p.add(loc);
        p.add(new JLabel(e.getDetailLabel()));
        p.add(detail);
        if (JOptionPane.showConfirmDialog(this, p, "Edit " + id,
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        int q;
        try {
            q = Integer.parseInt(qty.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Quantity must be a whole number.");
        }
        mgr.editEquipment(id, name.getText(), cat.getText(), q, loc.getText(), detail.getText());
    }


    private void assign() throws Exception {
        String id = selectedId();

        String who = JOptionPane.showInputDialog(
                this, "Assign to (person's name):");

        if (who != null) {
            mgr.assign(id, who);
        }
    }

    private void giveBack() throws Exception {
        mgr.returnEquipment(selectedId());
    }

    // New method: display assignment history
    private void history() throws Exception {
        String id = selectedId();

        mgr.find(id);

        StringBuilder sb = new StringBuilder();

        for (Assignment a : mgr.getAssignmentsFor(id)) {
            sb.append(a).append('\n');
        }

        if (sb.length() == 0) {
            sb.append("No assignments recorded.");
        }

        JOptionPane.showMessageDialog(
                this,
                sb.toString(),
                "Assignment history of " + id,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void move() throws Exception {
        String id = selectedId();

        String loc = JOptionPane.showInputDialog(
                this, "New location:");

        if (loc != null) {
            mgr.transfer(id, loc);
        }
    }

    private void changeStatus() throws Exception {
        String id = selectedId();

        Status[] allowed = java.util.Arrays.stream(Status.values())
                .filter(st -> st != Status.IN_USE)
                .toArray(Status[]::new);

        Status s = (Status) JOptionPane.showInputDialog(
                this,
                "New status (use Assign to set In Use):",
                "Change Status",
                JOptionPane.PLAIN_MESSAGE, null,
                allowed, Status.AVAILABLE);

        if (s != null) {
            mgr.setStatus(id, s);
        }
    }

    private void logMaintenance() throws Exception {
        String id = selectedId();

        String d = JOptionPane.showInputDialog(
                this, "Describe the fault / maintenance:");

        if (d != null) {
            mgr.logMaintenance(id, d);
        }
    }
private void viewMaintenance() throws Exception {
    String id = selectedId();
    mgr.find(id);

    StringBuilder sb = new StringBuilder();

    for (MaintenanceRecord r : mgr.getMaintenanceFor(id)) {
        sb.append(r).append('\n');
    }

    if (sb.length() == 0) {
        sb.append("No maintenance records.");
    }

    JOptionPane.showMessageDialog(
        this,
        sb.toString(),
        "Maintenance records of " + id,
        JOptionPane.INFORMATION_MESSAGE
    );
}
    private void retire() throws Exception {
        String id = selectedId();

        if (JOptionPane.showConfirmDialog(
                this, "Retire " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            mgr.retire(id);
        }
    }

    private void export() throws Exception {
    JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new java.io.File("inventory_report.csv"));
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    ReportGenerator.exportCsv(mgr, fc.getSelectedFile().getPath());
    JOptionPane.showMessageDialog(this, "Report saved.");
}
    private void summary() {
        StringBuilder sb = new StringBuilder("Inventory Summary\n\n");

        for (Map.Entry<Status, Integer> en :
                mgr.summary().entrySet()) {
            sb.append(en.getKey())
                    .append(": ")
                    .append(en.getValue())
                    .append('\n');
        }

        sb.append("\nMaintenance records: ")
                .append(mgr.getMaintenanceCount());

        JOptionPane.showMessageDialog(
                this, sb.toString(), "Summary",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveAndExit() {
        try {
            mgr.save(DATA_FILE);
        } catch (Exception ex) {
            showError("Could not save data: " + ex.getMessage());
        }

        dispose();
        System.exit(0);
    }
}
