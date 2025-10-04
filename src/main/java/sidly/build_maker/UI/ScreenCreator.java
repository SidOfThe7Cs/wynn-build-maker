package sidly.build_maker.UI;

import sidly.build_maker.*;
import sidly.build_maker.build.*;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.sub_types.AccessoryType;
import sidly.build_maker.enums.sub_types.ArmourType;

import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.JTextComponent;
import javax.swing.text.html.HTMLDocument;
import java.awt.*;
import java.net.URI;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

public class ScreenCreator {

    private static final Map<String, Runnable> linkActions = new HashMap<>();
    private static int linkCounter = 0;
    private static Map<Integer, BuildList> allGeneratedBuilds = new HashMap<>();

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
            centerWrapper.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 50));
            centerWrapper.setBackground(Color.BLACK);
            centerWrapper.add(mainBox);
            frame.add(centerWrapper, BorderLayout.CENTER);

            ToolTipManager.sharedInstance().setInitialDelay(200); // set tooltip to have less delay
            ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE); // only go away when you stop hovering

            // bottom left output area
            JScrollPane bottomLeftOutputArea = Elements.getjScrollPane(frame, 0.5, 0.15);
            frame.add(bottomLeftOutputArea, BorderLayout.SOUTH);
            JTextPane bottomLeftTextPane = (JTextPane) bottomLeftOutputArea.getViewport().getView();
            // Add the hyperlink listener ONCE
            bottomLeftTextPane.addHyperlinkListener(e -> {
                if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                    Runnable action = linkActions.get(e.getDescription());
                    if (action != null) action.run();
                }
            });

            // Right-side output area
            JScrollPane outputArea = Elements.getjScrollPane(frame, 0.3, 1);
            frame.add(outputArea, BorderLayout.EAST);
            JTextPane rightSideTextPane = (JTextPane) outputArea.getViewport().getView();
            rightSideTextPane.addHyperlinkListener(e -> {
                if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                    Runnable action = linkActions.get(e.getDescription());
                    if (action != null) action.run();
                }
            });

            // interactable on screen
            List<String> rings = Main.accessoriesBySubType.get(AccessoryType.RING).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> ring1Selector = Elements.getDropdownBox(rings, "Select ring1...");
            JComboBox<String> ring2Selector = Elements.getDropdownBox(rings, "Select ring2...");
            List<String> bracelets = Main.accessoriesBySubType.get(AccessoryType.BRACELET).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> braceletSelector = Elements.getDropdownBox(bracelets, "Select a bracelet...");
            List<String> necklaces = Main.accessoriesBySubType.get(AccessoryType.NECKLACE).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> necklaceSelector = Elements.getDropdownBox(necklaces, "Select a necklace...");
            List<String> helmets = Main.armourBySubType.get(ArmourType.HELMET).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> helmetSelector = Elements.getDropdownBox(helmets, "Select a helmet...");
            List<String> chestplates = Main.armourBySubType.get(ArmourType.CHESTPLATE).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> chestplateSelector = Elements.getDropdownBox(chestplates, "Select a chestplate...");
            List<String> leggings = Main.armourBySubType.get(ArmourType.LEGGINGS).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> leggingsSelector = Elements.getDropdownBox(leggings, "Select leggings...");
            List<String> boots = Main.armourBySubType.get(ArmourType.BOOTS).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> bootsSelector = Elements.getDropdownBox(boots, "Select boots...");
            List<String> weapons = Main.itemsByType.get(ItemType.WEAPON).stream().map(wynnItem -> wynnItem.name).toList();
            JComboBox<String> weaponSelector = Elements.getDropdownBox(weapons, "Select a weapon...");

            JPanel armorAndAccessoryPanel = new JPanel();
            armorAndAccessoryPanel.setLayout(new GridLayout(4, 2, 5, 5)); // 4 rows, 2 columns, 5px gaps
            armorAndAccessoryPanel.setBackground(Color.BLACK);
            armorAndAccessoryPanel.add(helmetSelector);
            armorAndAccessoryPanel.add(ring1Selector);
            armorAndAccessoryPanel.add(chestplateSelector);
            armorAndAccessoryPanel.add(ring2Selector);
            armorAndAccessoryPanel.add(leggingsSelector);
            armorAndAccessoryPanel.add(braceletSelector);
            armorAndAccessoryPanel.add(bootsSelector);
            armorAndAccessoryPanel.add(necklaceSelector);

            JButton refreshFromApi = new JButton("Refresh From Api");
            refreshFromApi.addActionListener(e -> Main.populateDatabases());
            topLeftBox.add(refreshFromApi);

            JLabel consumablesLabel = new JLabel("Select Consumables used");
            consumablesLabel.setForeground(Color.WHITE);
            consumablesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            List<String> idList = Arrays.stream(Identification.values()).map(Enum::name).toList();
            JComboBox<String> idSelector = Elements.getDropdownBox(idList, "Select an Id", 100);
            List<Pair<JComponent, JComponent>> consumablesSelected = new ArrayList<>();
            consumablesSelected.add(new Pair<>(idSelector, Elements.getIntSelector()));
            JPanel consumableSelectorPanel = getVerticalStackedPairComponentsPanel(consumablesSelected, 100);
            attachIdSelectorListener(idSelector, idList, consumablesSelected, consumableSelectorPanel);


            JSpinner quantityPerIterationSelector = new JSpinner(new SpinnerNumberModel(200, 20, 1000, 25));
            JLabel iterationQuantityLabel = new JLabel("Quantity per iteration");
            iterationQuantityLabel.setForeground(Color.WHITE);
            iterationQuantityLabel.setToolTipText("increasing this will increase the time for the build to generate and also the chance of getting the best possible build");
            iterationQuantityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JSpinner quantityToOutputSelector = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
            JLabel buildQuantityLabel = new JLabel("Top x builds to output");
            buildQuantityLabel.setForeground(Color.WHITE);
            buildQuantityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JSpinner levelSelector = new JSpinner(new SpinnerNumberModel(106, 1, 106, 1));
            JLabel levelSelectorLabel = new JLabel("Select max level");
            levelSelectorLabel.setForeground(Color.WHITE);
            levelSelectorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            List<Pair<JComponent, JComponent>> settings = Arrays.asList(
                    new Pair<>(iterationQuantityLabel, quantityPerIterationSelector),
                    new Pair<>(buildQuantityLabel, quantityToOutputSelector),
                    new Pair<>(levelSelectorLabel, levelSelector)
            );
            JPanel buildSettingsPanel = getLabeledComponentsPanel(settings);


            JSpinner abilityBaseManaCostSelector = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
            abilityBaseManaCostSelector.setForeground(Color.WHITE);
            abilityBaseManaCostSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel abilityBaseManaCostLabel = new JLabel("Ability mana cost");
            abilityBaseManaCostLabel.setForeground(Color.WHITE);
            abilityBaseManaCostLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            abilityBaseManaCostLabel.setToolTipText("the base mana cost of the ability whose damages you input");

            JSpinner manaStealEffectivenessSelector = new JSpinner(new SpinnerNumberModel(80, 0, 100, 5));
            manaStealEffectivenessSelector.setForeground(Color.WHITE);
            manaStealEffectivenessSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel manaStealEffectivenessLabel = new JLabel("Mana Steal Eff");
            manaStealEffectivenessLabel.setForeground(Color.WHITE);
            manaStealEffectivenessLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            manaStealEffectivenessLabel.setToolTipText("a multiplier to mana steal eg: if you select 80 and have 9/3ms the that's 9/3*(80/100) = 2.4 mana per second");

            JSpinner msBetweenCastsSelector = new JSpinner(new SpinnerNumberModel(1500, 100, 100000, 250));
            msBetweenCastsSelector.setForeground(Color.WHITE);
            msBetweenCastsSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel msBetweenCastsLabel = new JLabel("Ms between casts");
            msBetweenCastsLabel.setForeground(Color.WHITE);
            msBetweenCastsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            msBetweenCastsLabel.setToolTipText("Milliseconds");

            JSpinner spellNumberSelector = new JSpinner(new SpinnerNumberModel(0, 0, 4, 1));
            spellNumberSelector.setForeground(Color.WHITE);
            spellNumberSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel spellNumberLabel = new JLabel("Spell number");
            spellNumberLabel.setForeground(Color.WHITE);
            spellNumberLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            spellNumberLabel.setToolTipText("<html>" +
                    "1 = Arrow-Storm, Totem, Bash, Spin-Attack, Heal<br>" +
                    "2 = Escape, Haul, Charge, Dash, Teleport<br>" +
                    "3 = Arrow-Bomb, Aura, Uppercut, Multihit, Meteor<br>" +
                    "4 = Arrow-Shield, Uproot, War-Scream, Smoke-Bomb, Ice-Snake" +
                    "</html>");
 //TODO this above
            JCheckBox fluidHealingSelector = new JCheckBox();
            List<Pair<JComponent, JComponent>> sustainSettings = Arrays.asList(
                    new Pair<>(abilityBaseManaCostLabel, abilityBaseManaCostSelector),
                    new Pair<>(manaStealEffectivenessLabel, manaStealEffectivenessSelector),
                    new Pair<>(msBetweenCastsLabel, msBetweenCastsSelector),
                    new Pair<>(spellNumberLabel, spellNumberSelector),
                    new Pair<>(new JLabel("Fluid healing node?"), fluidHealingSelector)
            );
            JPanel sustainPanel = getLabeledComponentsPanel(sustainSettings);


            List<Pair<JComponent, JComponent>> checkBoxes = Arrays.asList(
                    new Pair<>(new JLabel("Allow Crafteds?"), new JCheckBox("")),
                    new Pair<>(new JLabel("Allow Guild Tome?"), new JCheckBox(""){{setSelected(true);}}),
                    new Pair<>(new JLabel("Allow Mythics?"), new JCheckBox(""){{setSelected(true);}})
            );
            JPanel checkBoxPanel = getLabeledComponentsPanel(checkBoxes);

            JLabel paramLabel = new JLabel("Select Build Parameters");
            JButton resetParams = new JButton("Reset");
            resetParams.setAlignmentX(Component.CENTER_ALIGNMENT);
            resetParams.addActionListener(e -> {
                paramBox.removeAll();
                paramBox.add(Elements.getParameterSelector(paramBox, 0));
                paramBox.revalidate();
                paramBox.repaint();
            });
            paramLabel.setForeground(Color.WHITE);
            paramLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel abilityDamageLabel = new JLabel("Select Ability Damage Types");
            abilityDamageLabel.setForeground(Color.WHITE);
            abilityDamageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            List<Pair<JComponent, JComponent>> elements = Arrays.asList(
                    new Pair<>(new JLabel("Neutral"), Elements.getPercentSelector(0, 0, 100000, 1)),
                    new Pair<>(new JLabel("Earth"), Elements.getPercentSelector(0, 0, 100000, 1)),
                    new Pair<>(new JLabel("Thunder"), Elements.getPercentSelector(0, 0, 100000, 1)),
                    new Pair<>(new JLabel("Water"), Elements.getPercentSelector(0, 0, 100000, 1)),
                    new Pair<>(new JLabel("Fire"), Elements.getPercentSelector(0, 0, 100000, 1)),
                    new Pair<>(new JLabel("Air"), Elements.getPercentSelector(0, 0, 100000, 1))
            );
            JPanel elementPanel = getLabeledComponentsPanel(elements);


            JButton generateButton = new JButton("Generate Build!");
            generateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            generateButton.addActionListener(e -> {
                BuildParameterList buildParameters = extractBuildParameters(paramBox);

                Build buildStart = new Build();
                buildStart.setWeapon(getSelectedItem(weaponSelector));
                buildStart.setRing1(getSelectedItem(ring1Selector));
                buildStart.setRing2(getSelectedItem(ring2Selector));
                buildStart.setBracelet(getSelectedItem(braceletSelector));
                buildStart.setNecklace(getSelectedItem(necklaceSelector));
                buildStart.setHelmet(getSelectedItem(helmetSelector));
                buildStart.setChestplate(getSelectedItem(chestplateSelector));
                buildStart.setLeggings(getSelectedItem(leggingsSelector));
                buildStart.setBoots(getSelectedItem(bootsSelector));

                BuildInfo bI = new BuildInfo.Builder()
                        .outputQuantity((int) quantityToOutputSelector.getValue())
                        .perItem((int) quantityPerIterationSelector.getValue())
                        .allowCrafteds((boolean) getValueFromColumn(checkBoxPanel, 0))
                        .guildTome((boolean) getValueFromColumn(checkBoxPanel, 1))
                        .allowMythics((boolean) getValueFromColumn(checkBoxPanel, 2))
                        .paramList(buildParameters)
                        .addBuild(buildStart)
                        .consumables(extractConsumables(consumableSelectorPanel))
                        .abilityDamageTypes(new DamageTypes(
                                (double) getValueFromColumn(elementPanel, 0),
                                (double) getValueFromColumn(elementPanel, 1),
                                (double) getValueFromColumn(elementPanel, 2),
                                (double) getValueFromColumn(elementPanel, 3),
                                (double) getValueFromColumn(elementPanel, 4),
                                (double) getValueFromColumn(elementPanel, 5)
                        ))
                        .level((int) levelSelector.getValue())
                        .fluidHealingNode(fluidHealingSelector.isSelected())
                        .manaSustainInfo(new ManaSustainInfo((int) abilityBaseManaCostSelector.getValue(),
                                (int) manaStealEffectivenessSelector.getValue(),
                                (int) msBetweenCastsSelector.getValue(),
                                (int) spellNumberSelector.getValue()))
                        .build();


                StringBuilder errorPopup = new StringBuilder();

                if (buildParameters.getMax() == null) errorPopup.append("Please select at least one parameter to maximize\n");
                if (buildParameters.multipleMax()) errorPopup.append("Please only select one parameter to maximize\n");

                if (buildParameters.contains(Parameter.SPELL_DAMAGE)) {
                    if (buildStart.getWeapon() == null) errorPopup.append("Please select a weapon\n");
                    if (bI.getAbilityDamageTypes().isEmpty()) errorPopup.append("Please select ability damage types\n");
                }
                if (buildParameters.contains(Parameter.MAIN_ATTACK_DAMAGE)) {
                    if (buildStart.getWeapon() == null) errorPopup.append("Please select a weapon\n");
                }

                if (buildParameters.contains(Parameter.MANA_SUSTAIN)) {
                    if ((int)abilityBaseManaCostSelector.getValue() == 0) errorPopup.append("please select ability base mana cost\n");
                    if ((int)spellNumberSelector.getValue() == 0) errorPopup.append("please select spell number \n");
                }

                if (!errorPopup.toString().isEmpty()) {
                    JOptionPane.showMessageDialog(
                            frame,
                            errorPopup.toString(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                bI.setProgressCallback(progress -> SwingUtilities.invokeLater(() -> {
                    bottomLeftTextPane.setText(BuildProgressInfo.getAll());
                }));

                BuildProgressInfo.allBuilds.put(bI.getId(), new BuildProgressInfo(
                        buildParameters,
                        bI,
                        () -> {
                            //BuildList buildList = ScreenCreator.allGeneratedBuilds.get(bI.getId());
                            if (bI.bestBuilds != null) {
                                rightSideTextPane.setText("");
                                appendBuildList(rightSideTextPane, bI);
                            } else JOptionPane.showMessageDialog(
                                    frame,
                                    "Build not found!",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }));

                // Run the build asynchronously
                CompletableFuture<BuildList> buildListFuture = AsyncUtils.runAsync(() -> Main.generateBuild(bI));

                // When the build finishes
                buildListFuture.thenAccept(buildList -> SwingUtilities.invokeLater(() -> {
                    bI.end();
                    buildList.timeToBuild = FormatUtils.formatMillisAsHms(bI.getTimePassed());
                    allGeneratedBuilds.put(bI.getId(), buildList); //TODO
                    appendBuildList(rightSideTextPane, bI);
                })).exceptionally(ex -> {
                    // this is called if generateBuild OR thenAccept throws
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() ->
                            appendText(rightSideTextPane, "ERROR: " + ex.getMessage() + "\n")
                    );
                    return null;
                });
            });


            // add buttons to boxes
            mainBox.add(weaponSelector);
            mainBox.add(Box.createVerticalStrut(5));
            mainBox.add(armorAndAccessoryPanel);
            mainBox.add(Box.createVerticalStrut(8));

            mainBox.add(abilityDamageLabel);
            mainBox.add(elementPanel);
            mainBox.add(Box.createVerticalStrut(8));

            mainBox.add(sustainPanel);
            mainBox.add(Box.createVerticalStrut(8));
            //mainBox.add(consumablesLabel);
            //mainBox.add(consumableSelectorPanel);
            //mainBox.add(Box.createVerticalStrut(8));

            mainBox.add(buildSettingsPanel);
            mainBox.add(Box.createVerticalStrut(8));

            mainBox.add(checkBoxPanel);
            mainBox.add(Box.createVerticalStrut(8));

            mainBox.add(paramLabel);
            mainBox.add(resetParams);
            mainBox.add(paramBox);
            paramBox.add(Elements.getParameterSelector(paramBox, 0));


            mainBox.add(Box.createVerticalStrut(50));
            mainBox.add(generateButton);


            frame.setVisible(true);
            frame.getContentPane().requestFocusInWindow();
        });
    }

    public static void appendText(JTextPane pane, String text) {
        text = text.replace("\n", "<br>");
        try {
            HTMLDocument doc = (HTMLDocument) pane.getDocument();
            String html = "<span style='color:white;'>" + text + "</span>";
            doc.insertAfterEnd(doc.getCharacterElement(doc.getLength()), html);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String appendClickable(JTextPane pane, String text, Color color, Runnable onClick) {
        text = text.replace("\n", "<br>");
        String id = "link-" + (linkCounter++);
        linkActions.put(id, onClick);

        // Convert Color -> hex string (#RRGGBB)
        String hex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());

        String htmlLink = "<a href='" + id + "' style='color:" + hex + ";'>"
                + text + "</a>";
        try {
            if (pane == null) return htmlLink;
            HTMLDocument doc = (HTMLDocument) pane.getDocument();
            doc.insertAfterEnd(doc.getCharacterElement(doc.getLength()), htmlLink);
            return htmlLink;
        } catch (Exception e) {
            e.printStackTrace();
            return htmlLink;
        }
    }

    private static void appendBuildList(JTextPane textPane, BuildInfo bI) {
        BuildList buildList = bI.bestBuilds;

        List<Build> list = buildList.getBuilds();
        for (int i = 0; i < list.size(); i++) {
            Build build = list.get(i);
            build.setLevel(bI.getLevel());
            appendText(textPane, (list.size() - i) + ".\n");
            appendText(textPane, build.toString());

            double maximizedValue = bI.getParamList().getMax().getValue(build, bI);
            appendText(textPane, bI.getParamList().getMax().getName() + " " + maximizedValue + "\n");
            for (BuildParameter param : bI.getParamList().getMins()) {
                double value = param.getValue(build, bI);
                appendText(textPane, param.getName() + " " + value + "\n");
            }

            appendClickable(textPane, "open in wynnbuilder", Color.BLUE, () -> openWebpage(build.getWynnbuilderLink()));
            appendText(textPane, "\n\n");
        }
        appendText(textPane,"^^^ Build Finished in " + buildList.timeToBuild + " ^^^\n");
    }

    // Function to open a URL in the default browser
    public static void openWebpage(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static WynnItem getSelectedItem(JComboBox<String> comboBox) {
        Set<String> placeholders = Set.of(
                "Select ring1...",
                "Select ring2...",
                "Select a bracelet...",
                "Select a necklace...",
                "Select a helmet...",
                "Select a chestplate...",
                "Select leggings...",
                "Select boots...",
                "Select a weapon..."
        );

        String selected = (String) comboBox.getSelectedItem();

        // If it's the first entry or null, return null
        if (selected == null || placeholders.contains(selected)) {
            return null;
        }
        return Main.itemDatabase.get(selected);
    }

    private static void attachIdSelectorListener(
            JComboBox<String> selector,
            List<String> idList,
            List<Pair<JComponent, JComponent>> consumablesSelected,
            JPanel consumableSelectorPanel
    ) {
        selector.addActionListener(e -> {
            if (selector.getClientProperty("used") == null) {
                if (selector.getSelectedIndex() > 0) {
                    selector.putClientProperty("used", true);
                    JComboBox<String> newIdSelector = Elements.getDropdownBox(idList, "Select an Id", 100);
                    JSpinner newValueSelector = Elements.getIntSelector();

                    // Add new pair
                    consumablesSelected.add(new Pair<>(newIdSelector, newValueSelector));

                    // Attach the same behavior to the new selector
                    attachIdSelectorListener(newIdSelector, idList, consumablesSelected, consumableSelectorPanel);

                    // Rebuild panel
                    consumableSelectorPanel.removeAll();
                    consumableSelectorPanel.add(
                            getVerticalStackedPairComponentsPanel(consumablesSelected, 100)
                    );
                    consumableSelectorPanel.revalidate();
                    consumableSelectorPanel.repaint();
                }
            }
        });
    }


    private static JPanel getLabeledComponentsPanel(List<Pair<JComponent, JComponent>> items) {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panel.setBackground(Color.BLACK);

        // First, calculate the maximum label width
        int maxLabelWidth = 0;
        for (Pair<JComponent, JComponent> item : items) {
            int width = getMaxTextWidth(item.first(), getText(item.first()));
            maxLabelWidth = Math.max(maxLabelWidth, width);
        }
        maxLabelWidth += 10; // add padding


        for (Pair<JComponent, JComponent> item : items) {
            JComponent component = item.second();

            JPanel singleElement = new JPanel();
            singleElement.setLayout(new BoxLayout(singleElement, BoxLayout.Y_AXIS));
            singleElement.setAlignmentX(Component.CENTER_ALIGNMENT);
            singleElement.setBackground(Color.BLACK);

            JComponent label = item.first();
            label.setForeground(Color.WHITE);
            label.setAlignmentX(Component.CENTER_ALIGNMENT);

            component.setAlignmentX(Component.CENTER_ALIGNMENT);

            // make spinner width match label
            if (component instanceof JSpinner) {
                Dimension spinnerSize = new Dimension(maxLabelWidth, component.getPreferredSize().height);
                component.setMinimumSize(spinnerSize);
                component.setPreferredSize(spinnerSize);
                component.setMaximumSize(spinnerSize);
            }

            singleElement.add(label);
            singleElement.add(component);

            panel.add(singleElement);
        }

        return panel;
    }

    private static JPanel getVerticalStackedPairComponentsPanel(List<Pair<JComponent, JComponent>> items, int maxLabelWidth) {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panel.setBackground(Color.BLACK);

        for (Pair<JComponent, JComponent> item : items) {
            JComponent component = item.second();

            JPanel singleElement = new JPanel();
            singleElement.setLayout(new BoxLayout(singleElement, BoxLayout.Y_AXIS));
            singleElement.setAlignmentX(Component.CENTER_ALIGNMENT);

            JComponent label = item.first();
            label.setAlignmentX(Component.CENTER_ALIGNMENT);

            component.setAlignmentX(Component.CENTER_ALIGNMENT);

            Dimension size2 = new Dimension(maxLabelWidth, component.getPreferredSize().height);
            component.setMinimumSize(size2);
            component.setPreferredSize(size2);
            component.setMaximumSize(size2);

            Dimension size1 = new Dimension(maxLabelWidth, label.getPreferredSize().height);
            component.setMinimumSize(size1);
            component.setPreferredSize(size1);
            component.setMaximumSize(size1);

            singleElement.add(label);
            singleElement.add(component);

            panel.add(singleElement);
        }

        return panel;
    }

    private static String getText(JComponent comp) {
        if (comp == null) return "";
        switch (comp) {
            case JLabel label -> {
                return label.getText() != null ? label.getText() : "";
            }
            case AbstractButton button -> {  // JButton, JCheckBox, JRadioButton
                return button.getText() != null ? button.getText() : "";
            }
            case JTextComponent textComp -> {  // JTextField, JTextArea
                return textComp.getText() != null ? textComp.getText() : "";
            }
            case JComboBox<?> combo -> {
                StringBuilder wholeText = new StringBuilder();
                for (int i = 0; i < combo.getItemCount(); i++) {
                    Object item = combo.getItemAt(i);
                    if (item != null) {
                        wholeText.append(item).append("\n");
                    }
                }
                return wholeText.toString();
            }
            case JSpinner spinner -> {
                Object val = spinner.getValue();
                if (val != null) {
                    return val.toString();
                }
            }
            default -> {
            }
        }
        return "";
    }

    public static int getMaxTextWidth(JComponent comp, String text) {
        if (comp == null || text == null) return 0;
        FontMetrics fm = comp.getFontMetrics(comp.getFont());
        String[] parts = text.split("\n");
        int maxWidth = 0;
        for (String part : parts) {
            int width = fm.stringWidth(part);
            if (width > maxWidth) maxWidth = width;
        }
        return maxWidth;
    }

    //takes in the result from getLabeledComponentsPanel
    private static Object getValueFromColumn(JPanel panel, int columnIndex) {
        if (columnIndex < 0 || columnIndex >= panel.getComponentCount()) {
            throw new IllegalArgumentException("Invalid column index: " + columnIndex);
        }

        Component colComp = panel.getComponent(columnIndex);
        if (!(colComp instanceof JPanel singleElement)) return null;
        if (singleElement.getComponentCount() < 2) return null;

        Component inner = singleElement.getComponent(1); // second component is the interactive component

        return switch (inner) {
            case JSpinner spinner -> spinner.getValue();
            case JTextField textField -> textField.getText();
            case JComboBox<?> comboBox -> comboBox.getSelectedItem();
            case JCheckBox checkBox -> checkBox.isSelected();
            case null, default -> null; // unknown component type
        };
    }

    public static BuildParameterList extractBuildParameters(JPanel paramBox) {
        Map<Integer, Map<Integer, JComponent>> grid = new HashMap<>();

        for (Component c : paramBox.getComponents()) {
            if (!(c instanceof JComponent jComp)) continue;
            Integer row = (Integer) jComp.getClientProperty("row");
            Integer col = (Integer) jComp.getClientProperty("col");
            if (row == null || col == null) continue;
            grid.computeIfAbsent(row, r -> new HashMap<>()).put(col, jComp);
        }

        List<BuildParameter> result = new ArrayList<>();

        for (var entry : grid.entrySet()) {
            int row = entry.getKey();
            Map<Integer, JComponent> cols = entry.getValue();

            try {
                // === Column 0: Parameter ===
                JComboBox<?> paramBoxComp = (JComboBox<?>) cols.get(0);
                if (paramBoxComp == null) continue;
                String paramString = String.valueOf(paramBoxComp.getSelectedItem());
                if (paramString.equals("Add a Parameter")) continue;
                Parameter parameter = Parameter.valueOf(paramString);

                Identification identification = null;
                ParameterSubOption subOption = null;
                double value = -1;

                int nextCol = 1;

                // === If parameter is IDENTIFICATION, column 1 is Identification ===
                if (parameter == Parameter.IDENTIFICATION) {
                    JComboBox<?> idBoxComp = (JComboBox<?>) cols.get(nextCol++);
                    if (idBoxComp == null) continue;
                    identification = Identification.valueOf(String.valueOf(idBoxComp.getSelectedItem()));
                }

                // === Next column (if present): SubOption ===
                JComboBox<?> subOptComp = (JComboBox<?>) cols.get(nextCol);
                if (subOptComp != null) {
                    subOption = ParameterSubOption.valueOf(String.valueOf(subOptComp.getSelectedItem()));
                    nextCol++;
                }

                // === Value column (optional) ===
                // Only present if MINIMUM_VALUE
                if (subOption == ParameterSubOption.MINIMUM_VALUE) {
                    JComponent valueComp = cols.get(nextCol);
                    if (valueComp instanceof JSpinner spinner) {
                        value = (Double) spinner.getValue();
                    }
                } else if (subOption == ParameterSubOption.MAXIMIZE) {
                    value = 0;
                }

                // === Create BuildParameter ===
                BuildParameter param;
                if (identification != null) {
                    param = new BuildParameter(parameter, identification, subOption, value);
                } else {
                    param = new BuildParameter(parameter, subOption, value);
                }

                result.add(param);

            } catch (Exception ex) {
                System.err.println("Skipping row " + row + " due to error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        return new BuildParameterList(result);
    }

    public static List<Pair<Identification, Double>> extractConsumables(JPanel panel) {
        List<Pair<Identification, Double>> result = new ArrayList<>();

        JPanel innerPanel = (JPanel) panel.getComponent(0);
        for (Component comp : innerPanel.getComponents()) {
            if (comp instanceof JPanel rowPanel) {
                JComboBox<?> combo = null;
                JSpinner spinner = null;

                // Look for the dropdown + spinner in the row
                for (Component rowComp : rowPanel.getComponents()) {
                    if (rowComp instanceof JComboBox<?>) {
                        combo = (JComboBox<?>) rowComp;
                    } else if (rowComp instanceof JSpinner) {
                        spinner = (JSpinner) rowComp;
                    } else System.out.println("rowPanel was not a JSpinner or comboBox " + rowComp.getName());
                }

                if (combo != null && spinner != null && combo.getSelectedIndex() > 0 && (Double) spinner.getValue() > 0) {
                    Object selected = combo.getSelectedItem();
                    if (selected instanceof String str) {
                        try {
                            Identification id = Identification.valueOf(str);
                            double value = (Double) spinner.getValue();
                            result.add(new Pair<>(id, value));
                        } catch (IllegalArgumentException ex) {
                            System.err.println("not a valid identification name");
                            ex.printStackTrace();
                        }
                    }
                }
            }
        }

        return result;
    }
    public static void printComponentTree(Component comp) {
        printComponentTree(comp, 0);
    }

    private static void printComponentTree(Component comp, int indent) {
        // Indentation
        String prefix = "    ".repeat(indent);

        // Print current component type
        System.out.println(prefix + comp.getClass().getSimpleName());

        // If it's a container, recurse into children
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                printComponentTree(child, indent + 1);
            }
        }
    }

}
