import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

// CLASS NAME: VehicleManager
public class VehicleManager extends JFrame {

    private static final Color BG_COLOR = new Color(18, 18, 18);
    private static final Color CARD_COLOR = new Color(30, 30, 30);
    private static final Color ACCENT_BLUE = new Color(0, 122, 255);
    private static final Color ACCENT_GREEN = new Color(46, 204, 113);
    private static final Color ACCENT_RED = new Color(231, 76, 60);
    private static final Color TEXT_PRIMARY = new Color(245, 245, 245);
    private static final Color TEXT_SECONDARY = new Color(150, 150, 150);

    static class Vehicle implements Serializable {
        int id;
        String name, type;
        double price;
        Vehicle(int id, String name, String type, double price) {
            this.id = id; this.name = name; this.type = type; this.price = price;
        }
    }

    private ArrayList<Vehicle> vehicleList = new ArrayList<>();
    private DefaultTableModel tableModel;
    private final String FILE_NAME = "advanced_vehicles.dat";
    private JTextField idField, nameField, typeField, priceField;

    // CONSTRUCTOR: Must match class name exactly
    public VehicleManager() {
        setTitle("Nexus Vehicle Intelligence");
        setSize(1200, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(10, 10));

        loadData();
        initUI();
    }

    private void initUI() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(320, 0));
        sidebar.setBackground(CARD_COLOR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel logo = new JLabel("NEXUS DRIVE");
        logo.setFont(new Font("Inter", Font.BOLD, 22));
        logo.setForeground(ACCENT_BLUE);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(30));

        idField = addInputGroup(sidebar, "VEHICLE ID");
        nameField = addInputGroup(sidebar, "MODEL NAME");
        typeField = addInputGroup(sidebar, "CATEGORY");
        priceField = addInputGroup(sidebar, "VALUATION ($)");

        sidebar.add(Box.createVerticalStrut(10));

        JPanel btnPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JButton addBtn = createModernButton("Register Vehicle", ACCENT_BLUE);
        addBtn.addActionListener(e -> handleAdd());

        JButton searchBtn = createModernButton("Search by ID", new Color(60, 60, 60));
        searchBtn.addActionListener(e -> handleSearch());

        JButton updateBtn = createModernButton("Update Existing", new Color(142, 68, 173));
        updateBtn.addActionListener(e -> handleUpdate());

        JButton clearBtn = createModernButton("Clear Fields", new Color(45, 45, 45));
        clearBtn.addActionListener(e -> clearFields());

        btnPanel.add(addBtn);
        btnPanel.add(searchBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(clearBtn);
        sidebar.add(btnPanel);

        sidebar.add(Box.createVerticalGlue());
        add(sidebar, BorderLayout.WEST);

        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setBackground(BG_COLOR);
        mainContent.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Fleet Management Dashboard");
        title.setFont(new Font("Inter", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        headerPanel.add(title, BorderLayout.WEST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toolbar.setOpaque(false);
        
        JButton sortBtn = createIconButton("⇅ Sort Price", new Color(60, 60, 60));
        sortBtn.addActionListener(e -> {
            vehicleList.sort(Comparator.comparingDouble(v -> v.price));
            refreshTable();
        });

        JButton saveBtn = createIconButton("💾 Sync Data", ACCENT_GREEN);
        saveBtn.addActionListener(e -> saveData());

        toolbar.add(sortBtn);
        toolbar.add(saveBtn);
        headerPanel.add(toolbar, BorderLayout.EAST);

        mainContent.add(headerPanel, BorderLayout.NORTH);
        initTable(mainContent);

        JPanel actionArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        actionArea.setOpaque(false);
        
        JButton deleteBtn = createIconButton("Remove Selected ID", ACCENT_RED);
        deleteBtn.addActionListener(e -> handleDelete());
        
        JButton reportBtn = createIconButton("Generate Fleet Report", new Color(80, 80, 80));
        reportBtn.addActionListener(e -> showReport());

        actionArea.add(deleteBtn);
        actionArea.add(reportBtn);
        mainContent.add(actionArea, BorderLayout.SOUTH);

        add(mainContent, BorderLayout.CENTER);
    }

    private void initTable(JPanel parent) {
        String[] cols = {"ID", "VEHICLE NAME", "TYPE", "MARKET PRICE"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setBackground(CARD_COLOR);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(45);
        table.setSelectionBackground(new Color(50, 50, 50));
        table.setSelectionForeground(ACCENT_BLUE);
        table.setShowGrid(false);
        table.setFont(new Font("Inter", Font.PLAIN, 14));

        JTableHeader header = table.getTableHeader();
        header.setBackground(CARD_COLOR);
        header.setForeground(TEXT_SECONDARY);
        header.setFont(new Font("Inter", Font.BOLD, 12));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 40)));
        sp.getViewport().setBackground(CARD_COLOR);
        parent.add(sp, BorderLayout.CENTER);
        refreshTable();
    }

    private void handleAdd() {
        try {
            int id = Integer.parseInt(idField.getText());
            for(Vehicle v : vehicleList) {
                if(v.id == id) {
                    JOptionPane.showMessageDialog(this, "ID already exists!");
                    return;
                }
            }
            vehicleList.add(new Vehicle(id, nameField.getText(), typeField.getText(), Double.parseDouble(priceField.getText())));
            refreshTable();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Check your inputs.");
        }
    }

    private void handleSearch() {
        try {
            int id = Integer.parseInt(idField.getText());
            for (Vehicle v : vehicleList) {
                if (v.id == id) {
                    nameField.setText(v.name);
                    typeField.setText(v.type);
                    priceField.setText(String.valueOf(v.price));
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Vehicle not found.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID.");
        }
    }

    private void handleUpdate() {
        try {
            int id = Integer.parseInt(idField.getText());
            for (Vehicle v : vehicleList) {
                if (v.id == id) {
                    v.name = nameField.getText();
                    v.type = typeField.getText();
                    v.price = Double.parseDouble(priceField.getText());
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Updated!");
                    return;
                }
            }
        } catch (Exception e) { }
    }

    private void handleDelete() {
        String input = JOptionPane.showInputDialog(this, "Enter ID to remove:");
        if(input != null) {
            try {
                int id = Integer.parseInt(input);
                if(vehicleList.removeIf(v -> v.id == id)) refreshTable();
            } catch (Exception e) { }
        }
    }

    private void showReport() {
        double total = 0;
        for(Vehicle v : vehicleList) total += v.price;
        JOptionPane.showMessageDialog(this, "Fleet: " + vehicleList.size() + "\nValue: $" + total);
    }

    private void clearFields() {
        idField.setText(""); nameField.setText(""); typeField.setText(""); priceField.setText("");
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Vehicle v : vehicleList) {
            tableModel.addRow(new Object[]{v.id, v.name, v.type, "$" + String.format("%.2f", v.price)});
        }
    }

    private JTextField addInputGroup(JPanel parent, String labelText) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Inter", Font.BOLD, 10));
        lbl.setForeground(TEXT_SECONDARY);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(5));
        JTextField tf = new JTextField();
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setBackground(new Color(45, 45, 45));
        tf.setForeground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)), BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        parent.add(tf);
        parent.add(Box.createVerticalStrut(15));
        return tf;
    }

    private JButton createModernButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createIconButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(vehicleList);
            JOptionPane.showMessageDialog(this, "Saved!");
        } catch (Exception e) { }
    }

    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            vehicleList = (ArrayList<Vehicle>) ois.readObject();
        } catch (Exception e) { vehicleList = new ArrayList<>(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VehicleManager().setVisible(true));
    }
}