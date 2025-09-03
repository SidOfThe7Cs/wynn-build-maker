package sidly.build_maker.UI;

import sidly.build_maker.Build;
import sidly.build_maker.Main;
import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScreenCreator {
    public static void createMainScreen() {
        SwingUtilities.invokeLater(() -> {
            // main frame (the entire screen that is rendered)
            JFrame frame = new JFrame("Wynn Build Maker");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setLayout(new BorderLayout());
            frame.getContentPane().setBackground(Color.BLACK);
            frame.setMinimumSize(new Dimension(800, 600));


            // box in the top left
            JPanel topLeftBox = new JPanel();
            topLeftBox.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10)); // align left with some padding
            topLeftBox.setBackground(Color.BLACK);
            frame.add(topLeftBox, BorderLayout.NORTH);

            // box in center
            JPanel mainBox = new JPanel();
            mainBox.setLayout(new BoxLayout(mainBox, BoxLayout.Y_AXIS));
            mainBox.setBackground(Color.BLACK);

            // box attacked to main box for parameters
            JPanel paramBox = new JPanel();
            paramBox.setLayout(new GridBagLayout());
            GridBagConstraints paramGbc = new GridBagConstraints();
            paramGbc.gridx = 0; // column
            paramGbc.gridy = 0; // row
            paramGbc.insets = new Insets(5, 5, 5, 5); // spacing
            paramBox.setBackground(Color.BLACK);

            // wrap the center box so it doesn't explode to fit all available space
            JPanel centerWrapper = new JPanel();
            centerWrapper.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 100));
            centerWrapper.setBackground(Color.BLACK);
            centerWrapper.add(mainBox);
            frame.add(centerWrapper, BorderLayout.CENTER);

            ToolTipManager.sharedInstance().setInitialDelay(200); // set tooltip to have less delay
            ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE); // only go away when you stop hovering

            // Right-side output area
            JScrollPane outputArea = Elements.getjScrollPane(frame);
            frame.add(outputArea, BorderLayout.EAST);


            List<String> weapons = Main.itemsByType.get(ItemType.WEAPON).stream().map(wynnItem -> wynnItem.internalName).toList();
            JComboBox<String> weaponSelector = Elements.getDropdownBox(weapons, "Select a weapon...");

            JButton refreshFromApi = new JButton("Refresh From Api");
            refreshFromApi.addActionListener(e -> Main.populateDatabases());
            topLeftBox.add(refreshFromApi);

            JSpinner quantityPerIterationSelector = new JSpinner(new SpinnerNumberModel(200, 20, 1000, 25));
            Dimension spinnerSize = new Dimension(60, quantityPerIterationSelector.getPreferredSize().height);
            quantityPerIterationSelector.setPreferredSize(spinnerSize);
            quantityPerIterationSelector.setMaximumSize(spinnerSize);
            JSpinner quantityToOutputSelector = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
            quantityToOutputSelector.setPreferredSize(spinnerSize);
            quantityToOutputSelector.setMaximumSize(spinnerSize);

            JButton generateButton = new JButton("Generate Build!");
            generateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            generateButton.addActionListener(e -> {
                Object selected = weaponSelector.getSelectedItem();
                WynnItem weapon = null;

                if (selected != "Select a weapon...") {
                    weapon = Main.itemDatabase.get(selected.toString());
                }

                // Cancel if weapon is null
                if (weapon == null) {
                    JOptionPane.showMessageDialog(
                            frame,                          // parent component
                            "Please select a valid weapon!", // message
                            "Error",                         // title
                            JOptionPane.ERROR_MESSAGE         // icon type
                    );
                    return; // stop further execution
                }

                List<BuildParameter> buildParameters = extractBuildParameters(paramBox);
                for (BuildParameter param : buildParameters) {
                    System.out.println(param);
                }


                /*
                // Call your generateBuild function
                List<Build> builds = Main.generateBuild(
                        Main::getEhpValue,
                        (int) quantityPerIterationSelector.getValue(),
                        (int) quantityToOutputSelector.getValue(),
                        weapon
                );

                for (Build build : builds.reversed()) {
                    JTextArea textArea = (JTextArea) outputArea.getViewport().getView();
                    textArea.append("\n");
                    textArea.append(build.toString());

                    //  auto-scroll to bottom
                    textArea.setCaretPosition(textArea.getDocument().getLength());
                }

                 */
            });


            mainBox.add(weaponSelector);
            mainBox.add(Box.createVerticalStrut(8));

            JLabel iterationQuantityLabel = new JLabel("Quantity per iteration");
            iterationQuantityLabel.setForeground(Color.WHITE);
            iterationQuantityLabel.setToolTipText("increasing this will increase the time for the build to generate and also the chance of getting the best possible build");
            iterationQuantityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainBox.add(iterationQuantityLabel);
            mainBox.add(quantityPerIterationSelector);
            mainBox.add(Box.createVerticalStrut(8));

            JLabel buildQuantityLabel = new JLabel("Top x builds to output");
            buildQuantityLabel.setForeground(Color.WHITE);
            buildQuantityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainBox.add(buildQuantityLabel);
            mainBox.add(quantityToOutputSelector);
            mainBox.add(Box.createVerticalStrut(8));

            JLabel paramLabel = new JLabel("Select Build Parameters");
            paramLabel.setForeground(Color.WHITE);
            paramLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainBox.add(paramLabel);
            mainBox.add(paramBox);
            paramBox.add(Elements.getParameterSelector(paramBox, 0));

            mainBox.add(Box.createVerticalStrut(50));
            mainBox.add(generateButton);


            frame.setVisible(true);
            frame.getContentPane().requestFocusInWindow();
        });
    }

    public static List<BuildParameter> extractBuildParameters(JPanel paramBox) {
        // Group components by row
        Map<Integer, Map<Integer, JComponent>> grid = new HashMap<>();

        for (Component c : paramBox.getComponents()) {
            if (!(c instanceof JComponent jComp)) continue;

            Integer row = (Integer) jComp.getClientProperty("row");
            Integer col = (Integer) jComp.getClientProperty("col");
            if (row == null || col == null) continue;

            grid.computeIfAbsent(row, r -> new HashMap<>()).put(col, jComp);
        }

        List<BuildParameter> result = new ArrayList<>();

        // for each row of the grid container
        for (var entry : grid.entrySet()) {
            int row = entry.getKey();
            Map<Integer, JComponent> cols = entry.getValue();

            // We only care about rows with 3 or 4 columns
            if (cols.size() == 3 || cols.size() == 4) {
                try {
                    // Extract column 0: Parameter
                    JComboBox<?> paramBoxComp = (JComboBox<?>) cols.get(0);
                    Parameter parameter = Parameter.valueOf(paramBoxComp.getSelectedItem().toString());

                    Identification identification = null;
                    int colOffset = 1;

                    // If Identification column is present
                    if (cols.size() == 4) {
                        JComboBox<?> idBoxComp = (JComboBox<?>) cols.get(1);
                        identification = Identification.valueOf(idBoxComp.getSelectedItem().toString());
                        colOffset = 2;
                    }

                    // SubOption
                    JComboBox<?> subOptComp = (JComboBox<?>) cols.get(colOffset);
                    ParameterSubOption subOption = ParameterSubOption.valueOf(subOptComp.getSelectedItem().toString());

                    // Value (spinner or combo)
                    JComponent valueComp = cols.get(colOffset + 1);
                    int value;
                    if (valueComp instanceof JSpinner spinner) {
                        value = (Integer) spinner.getValue();
                    } else {
                        continue; // skip invalid
                    }

                    BuildParameter param;
                    if (identification != null) {
                        param = new BuildParameter(parameter, identification, subOption, value);
                    } else {
                        param = new BuildParameter(parameter, subOption, value);
                    }

                    result.add(param);
                } catch (Exception ex) {
                    // skip invalid rows
                    System.err.println("Skipping row " + row + " due to error: " + ex.getMessage());
                }
            }
        }

        return result;
    }

}
