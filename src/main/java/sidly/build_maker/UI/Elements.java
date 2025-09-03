package sidly.build_maker.UI;

import sidly.build_maker.enums.Identification;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class Elements {
    // Helper method to create a combo box with common setup
    private static JComboBox<String> createComboBox(List<String> options, String defaultText) {
        JComboBox<String> combo = getDropdownBox(options, defaultText);
        combo.putClientProperty("row", 0);
        combo.putClientProperty("col", 0);
        return combo;
    }

    // Helper method to add a combo box to a parent panel at a specific row/col
    private static void addComboBoxToPanel(JPanel parent, JComponent combo, int row, int col) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        combo.putClientProperty("row", row);
        combo.putClientProperty("col", col);
        combo.putClientProperty("gbc", gbc);

        parent.add(combo, gbc);
        parent.revalidate();
        parent.repaint();
    }

    private static <C extends JComponent> void setupDynamicAction(
            JPanel parent,
            JComboBox<String> combo,
            Function<String, C> subSelectorSupplier
    ) {
        combo.addActionListener(e -> {
            String selected = (String) combo.getSelectedItem();
            if (selected == null || selected.isEmpty()) return;

            int row = (int) combo.getClientProperty("row");
            int col = (int) combo.getClientProperty("col");

            // Remove all components in the same row, later columns
            List<Component> toRemove = new ArrayList<>();
            for (Component c : parent.getComponents()) {
                GridBagConstraints gbc = (GridBagConstraints) ((JComponent)c).getClientProperty("gbc");
                if (gbc != null && gbc.gridy == row && gbc.gridx > col) {
                    toRemove.add(c);
                }
            }
            toRemove.forEach(parent::remove);

            // Always regenerate the next column
            C subSelector = subSelectorSupplier.apply(selected);
            if (subSelector != null) {
                addComboBoxToPanel(parent, subSelector, row, col + 1);
            }


            // Add next-row selector if needed
            boolean nextRowExists = false;
            for (Component c : parent.getComponents()) {
                GridBagConstraints gbc = (GridBagConstraints) ((JComponent)c).getClientProperty("gbc");
                if (gbc != null && gbc.gridy == row + 1 && gbc.gridx == 0) {
                    nextRowExists = true;
                    break;
                }
            }
            if (!nextRowExists) {
                JComboBox<String> newRowSelector = getParameterSelector(parent, row + 1);
                addComboBoxToPanel(parent, newRowSelector, row + 1, 0);
            }
        });
    }




    public static JComboBox<String> getParameterSelector(JPanel parent, int row) {
        List<String> options = Arrays.stream(Parameter.values()).map(Enum::name).toList();
        JComboBox<String> combo = createComboBox(options, "Add a Parameter");
        combo.putClientProperty("row", row);
        combo.putClientProperty("col", 0);

        setupDynamicAction(parent, combo, selected -> {
            Parameter parameter = Parameter.valueOf(selected);
            if (parameter == Parameter.IDENTIFICATION) {
                return getIdentificationSelector(parent, row, 1);
            } else {
                return getParameterSubSelector(parent, row, 1);
            }
        });

        return combo;
    }

    public static JComboBox<String> getParameterSubSelector(JPanel parent, int row, int col) {
        List<String> options = Arrays.stream(ParameterSubOption.values()).map(Enum::name).toList();
        JComboBox<String> combo = createComboBox(options, "What to do with this parameter");
        combo.putClientProperty("row", row);
        combo.putClientProperty("col", col);

        setupDynamicAction(parent, combo, selected -> {
            ParameterSubOption parameterSubOption = ParameterSubOption.valueOf(selected);
            if (parameterSubOption == ParameterSubOption.MAXIMIZE_PERCENT) {
                return getPercentSelector(); // JSpinner
            } else if (parameterSubOption == ParameterSubOption.MINIMUM_VALUE) {
                return getValueSelector();   // JSpinner
            }
            return null;
        });


        return combo;
    }

    public static JComboBox<String> getIdentificationSelector(JPanel parent, int row, int col) {
        List<String> options = Arrays.stream(Identification.values()).map(Enum::name).toList();
        JComboBox<String> combo = createComboBox(options, "Select an Identification");
        combo.putClientProperty("row", row);

        setupDynamicAction(parent, combo, selected -> getParameterSubSelector(parent, row, col));

        return combo;
    }

    public static JSpinner getPercentSelector() {
        SpinnerNumberModel model = new SpinnerNumberModel(100, 0, 100, 1);
        JSpinner percentSpinner = new JSpinner(model);

        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(percentSpinner, "#'%'");
        percentSpinner.setEditor(editor);

        return percentSpinner;
    }

    public static JSpinner getValueSelector() {
        SpinnerNumberModel model = new SpinnerNumberModel(0, Integer.MIN_VALUE, Integer.MAX_VALUE, 1);
        return new JSpinner(model);
    }


    static JScrollPane getjScrollPane(JFrame frame) {
        JTextArea outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(false);
        outputArea.setBackground(Color.DARK_GRAY);
        outputArea.setForeground(Color.WHITE);
        //outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        // Make it scrollable
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        Dimension frameSize = frame.getSize();
        scrollPane.setPreferredSize(new Dimension(frameSize.width / 3, frameSize.height));

        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Dimension size = frame.getSize();
                scrollPane.setPreferredSize(new Dimension(size.width / 3, size.height));
                scrollPane.revalidate(); // update layout
            }
        });

        return scrollPane;
    }

    public static JComboBox<String> getDropdownBox(List<String> options, String defaultText) {
        // Make a copy of options and add defaultText at the top
        List<String> allItems = new ArrayList<>();
        allItems.add(defaultText);
        allItems.addAll(options);

        JComboBox<String> comboBox = new JComboBox<>(allItems.toArray(new String[0]));
        comboBox.setEditable(true);

        // make it not become shorter as you search
        int maxWidth = 0;
        FontMetrics metrics = comboBox.getFontMetrics(comboBox.getFont());
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            String item = comboBox.getItemAt(i);
            int width = metrics.stringWidth(item);
            if (width > maxWidth) maxWidth = width;
        }
        maxWidth += 30; // padding
        Dimension fixedSize = new Dimension(maxWidth, comboBox.getPreferredSize().height);
        comboBox.setPreferredSize(fixedSize);
        comboBox.setMaximumSize(fixedSize);
        comboBox.setMinimumSize(fixedSize);

        JTextComponent editor = (JTextComponent) comboBox.getEditor().getEditorComponent();
        comboBox.getEditor().setItem(defaultText);

        // Focus behavior: clear placeholder when focused
        editor.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (editor.getText().equals(defaultText)) {
                    editor.setText("");
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (editor.getText().isEmpty()) {
                    editor.setText(defaultText);
                }
            }
        });

        // Dynamic filtering as user types
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = editor.getText();
                comboBox.removeAllItems();
                for (String item : allItems) {
                    if (item.toLowerCase().contains(text.toLowerCase())) {
                        comboBox.addItem(item);
                    }
                }
                editor.setText(text);
                comboBox.setPopupVisible(true);
            }
        });

        return comboBox;
    }
}
