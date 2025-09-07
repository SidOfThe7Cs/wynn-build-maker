package sidly.build_maker.UI;

import sidly.build_maker.enums.Identification;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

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
                JSpinner percentSelector = getPercentSelector(100, 0, 100, 1);
                DynamicTooltip.attach(percentSelector, () -> ScreenCreator.extractBuildParameters(parent).getTooltipInfo());
                return percentSelector;
            } else if (parameterSubOption == ParameterSubOption.MINIMUM_VALUE) {
                return getIntSelector();   // JSpinner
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

    public static JSpinner getPercentSelector(double value, double min, double max, double step) {
        SpinnerNumberModel model = new SpinnerNumberModel(value, min, max, step);
        JSpinner percentSpinner = new JSpinner(model);

        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(percentSpinner, "#0.00'%'");
        percentSpinner.setEditor(editor);

        return percentSpinner;
    }

    public static JSpinner getIntSelector() {
        SpinnerNumberModel model = new SpinnerNumberModel(0.0, -1000000, 1000000, 1.0);
        return new JSpinner(model);
    }


    // width and height should be normalized 0-1 for frame width/height percentage
    static JScrollPane getjScrollPane(JFrame frame, double width, double height) {

        JTextPane outputArea = new JTextPane();
        outputArea.setContentType("text/html");
        outputArea.setEditable(false);
        outputArea.setBackground(Color.DARK_GRAY);
        outputArea.setForeground(Color.WHITE);

        // Make it scrollable
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        Dimension frameSize = frame.getSize();
        scrollPane.setPreferredSize(new Dimension((int) (frameSize.width * width), (int) (frameSize.height * height)));

        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Dimension size = frame.getSize();
                scrollPane.setPreferredSize(new Dimension(
                        (int) (size.width * width),
                        (int) (size.height * height)
                ));
                scrollPane.revalidate();
            }
        });


        return scrollPane;
    }

    public static JComboBox<String> getDropdownBox(List<String> options, String defaultText, int maxWidth) {
        // Make a copy of options and add defaultText at the top
        List<String> allItems = new ArrayList<>();
        allItems.add(defaultText);
        allItems.addAll(options);

        JComboBox<String> comboBox = new JComboBox<>(allItems.toArray(new String[0]));
        comboBox.setEditable(true);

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

    public static JComboBox<String> getDropdownBox(List<String> options, String defaultText) {
        List<String> allItems = new ArrayList<>();
        allItems.add(defaultText);
        allItems.addAll(options);
        JComboBox<String> comboBox = new JComboBox<>(allItems.toArray(new String[0]));
        // make it not become shorter as you search
        int maxWidth = 0;
        FontMetrics metrics = comboBox.getFontMetrics(comboBox.getFont());
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            String item = comboBox.getItemAt(i);
            int width = metrics.stringWidth(item);
            if (width > maxWidth) maxWidth = width;
        }
        maxWidth += 30; // padding

        return getDropdownBox(options, defaultText, maxWidth);
    }
}
