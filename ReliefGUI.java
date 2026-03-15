
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class Resource {
    String name;
    int urgency;
    int quantity;

    Resource(String name, int urgency, int quantity) {
        this.name = name;
        this.urgency = urgency;
        this.quantity = quantity;
    }
}

public class ReliefGUI extends JFrame {

    private JTextField nameField, urgencyField, quantityField;
    private DefaultTableModel tableModel;
    private java.util.List<Resource> resources = new ArrayList<>();

    public ReliefGUI() {
        setTitle("Relief Material Management System");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // main area
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(panel);

        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));

        nameField = new JTextField();
        urgencyField = new JTextField();
        quantityField = new JTextField();

        inputPanel.add(new JLabel("Resource Name"));
        inputPanel.add(new JLabel("Urgency (1-10)"));
        inputPanel.add(new JLabel("Quantity"));
        inputPanel.add(new JLabel(""));

        inputPanel.add(nameField);
        inputPanel.add(urgencyField);
        inputPanel.add(quantityField);

        JButton addButton = new JButton("Add Resource");
        inputPanel.add(addButton);

        panel.add(inputPanel, BorderLayout.NORTH);

        String[] columns = {"Name", "Urgency", "Quantity"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // buttons
        JPanel buttonPanel = new JPanel();

        JButton sortButton = new JButton("Sort by Urgency");
        JButton searchButton = new JButton("Search");
        JButton top3Button = new JButton("Show Top 3");

        buttonPanel.add(sortButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(top3Button);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // add new resource
        addButton.addActionListener(e -> {
            try {
                String name = nameField.getText();
                int urgency = Integer.parseInt(urgencyField.getText());
                int quantity = Integer.parseInt(quantityField.getText());

                if (urgency < 1 || urgency > 10) {
                    JOptionPane.showMessageDialog(this, "Urgency must be 1-10");
                    return;
                }

                Resource r = new Resource(name, urgency, quantity);
                resources.add(r);
                tableModel.addRow(new Object[]{name, urgency, quantity});

                nameField.setText("");
                urgencyField.setText("");
                quantityField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input!");
            }
        });

        //sort thru the urgency
        sortButton.addActionListener(e -> {
            resources.sort((a, b) -> b.urgency - a.urgency);
            refreshTable();
        });

        //binary search
        searchButton.addActionListener(e -> {
            String target = JOptionPane.showInputDialog(this, "Enter Resource Name:").trim();

            resources.sort(Comparator.comparing(r -> r.name.toLowerCase()));

            int index = binarySearch(target);

            if (index != -1) {
                Resource r = resources.get(index);
                JOptionPane.showMessageDialog(this,
                        "Found:\nName: " + r.name +
                        "\nUrgency: " + r.urgency +
                        "\nQuantity: " + r.quantity);
            } else {
                JOptionPane.showMessageDialog(this, "Resource Not Found!");
            }
        });

        //show Top 3
        top3Button.addActionListener(e -> {
            resources.sort((a, b) -> b.urgency - a.urgency);

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(3, resources.size()); i++) {
                Resource r = resources.get(i);
                sb.append(r.name).append(" (Urgency: ")
                  .append(r.urgency).append(")\n");
            }

            JOptionPane.showMessageDialog(this, sb.toString());
        });
    }

    private int binarySearch(String name) {
        int left = 0;
        int right = resources.size() - 1;

        while (left <= right) {
            int mid = (left + right) / 2;
            int cmp = resources.get(mid).name.compareToIgnoreCase(name);

            if (cmp == 0)
                return mid;
            else if (cmp < 0)
                left = mid + 1;
            else
                right = mid - 1;
        }
        return -1;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Resource r : resources) {
            tableModel.addRow(new Object[]{r.name, r.urgency, r.quantity});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ReliefGUI().setVisible(true);
        });
    }
}