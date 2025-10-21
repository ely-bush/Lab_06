import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PizzaGUIFrame extends JFrame {
    private final JComboBox<String> sizeBox;
    private final JRadioButton thinCrust, regularCrust, deepDishCrust;
    private final JCheckBox[] toppings;
    private final JTextArea outputArea;

    private final double TAX_RATE = 0.07;

    public PizzaGUIFrame() {
        setTitle("Pizza Order Form");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- Crust Panel ---
        JPanel crustPanel = new JPanel(new GridLayout(3, 1));
        crustPanel.setBorder(new TitledBorder("Crust Type"));
        ButtonGroup crustGroup = new ButtonGroup();
        thinCrust = new JRadioButton("Thin");
        regularCrust = new JRadioButton("Regular");
        deepDishCrust = new JRadioButton("Deep-Dish");
        crustGroup.add(thinCrust);
        crustGroup.add(regularCrust);
        crustGroup.add(deepDishCrust);
        crustPanel.add(thinCrust);
        crustPanel.add(regularCrust);
        crustPanel.add(deepDishCrust);

        // --- Size Panel ---
        JPanel sizePanel = new JPanel();
        sizePanel.setBorder(new TitledBorder("Pizza Size"));
        String[] sizes = {"Small - $8.00", "Medium - $12.00", "Large - $16.00", "Super - $20.00"};
        sizeBox = new JComboBox<>(sizes);
        sizePanel.add(sizeBox);

        // --- Toppings Panel ---
        JPanel toppingPanel = new JPanel(new GridLayout(3, 2));
        toppingPanel.setBorder(new TitledBorder("Toppings ($1 each)"));
        String[] toppingNames = {"Eyeballs", "Pineapple", "Pig's Feet", "Butter", "Zombie Brains", "Dragon Scales"};
        toppings = new JCheckBox[toppingNames.length];
        for (int i = 0; i < toppingNames.length; i++) {
            toppings[i] = new JCheckBox(toppingNames[i]);
            toppingPanel.add(toppings[i]);
        }

        // --- Output Area Panel ---
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(new TitledBorder("Order Receipt"));
        outputArea = new JTextArea(12, 40);
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        outputPanel.add(scrollPane);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel();
        JButton orderBtn = new JButton("Order");
        JButton clearBtn = new JButton("Clear");
        JButton quitBtn = new JButton("Quit");

        buttonPanel.add(orderBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(quitBtn);

        // --- Add Panels to Frame ---
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        topPanel.add(crustPanel);
        topPanel.add(sizePanel);
        topPanel.add(toppingPanel);

        add(topPanel, BorderLayout.NORTH);
        add(outputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Button Logic ---
        orderBtn.addActionListener(new OrderHandler());
        clearBtn.addActionListener(e -> clearForm());
        quitBtn.addActionListener(e -> quitProgram());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private class OrderHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String crust = getSelectedCrust();
            if (crust == null) {
                JOptionPane.showMessageDialog(PizzaGUIFrame.this, "Please select a crust type.");
                return;
            }

            int sizeIndex = sizeBox.getSelectedIndex();
            double basePrice = switch (sizeIndex) {
                case 0 -> 8.00;
                case 1 -> 12.00;
                case 2 -> 16.00;
                case 3 -> 20.00;
                default -> 0.00;
            };
            String size = (String) sizeBox.getSelectedItem();

            StringBuilder toppingList = new StringBuilder();
            int toppingCount = 0;
            for (JCheckBox cb : toppings) {
                if (cb.isSelected()) {
                    toppingList.append(String.format("%-25s $1.00%n", cb.getText()));
                    toppingCount++;
                }
            }

            if (toppingCount == 0) {
                JOptionPane.showMessageDialog(PizzaGUIFrame.this, "Please select at least one topping.");
                return;
            }

            double subTotal = basePrice + toppingCount;
            double tax = subTotal * TAX_RATE;
            double total = subTotal + tax;

            // Format the receipt
            String receipt = String.format("""
                    =========================================
                    Type of Crust & Size             Price
                    %-25s %s
                    -----------------------------------------
                    Ingredients                     Price
                    %s
                    -----------------------------------------
                    Sub-total:                      $%.2f
                    Tax (7%%):                      $%.2f
                    -----------------------------------------
                    Total:                          $%.2f
                    =========================================
                    """, crust + " / " + size, String.format("$%.2f", basePrice),
                    toppingList, subTotal, tax, total);

            outputArea.setText(receipt);
        }
    }

    private String getSelectedCrust() {
        if (thinCrust.isSelected()) return "Thin Crust";
        if (regularCrust.isSelected()) return "Regular Crust";
        if (deepDishCrust.isSelected()) return "Deep-Dish Crust";
        return null;
    }

    private void clearForm() {
        thinCrust.setSelected(false);
        regularCrust.setSelected(false);
        deepDishCrust.setSelected(false);
        sizeBox.setSelectedIndex(0);
        for (JCheckBox cb : toppings) cb.setSelected(false);
        outputArea.setText("");
    }

    private void quitProgram() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to quit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
