package com.pydych.jan.gusdbw;

import com.pydych.jan.gusdbw.api.ApiClient;
import com.pydych.jan.gusdbw.model.Area;
import com.pydych.jan.gusdbw.model.Variable;
import com.pydych.jan.gusdbw.ui.DataExplorerDialog;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class App extends JFrame {
    private final ApiClient apiClient;
    private JTree areaTree;
    private JList<Variable> variableList;
    private DefaultListModel<Variable> variableListModel;
    private JTextField apiKeyField;

    public App() {
        this.apiClient = new ApiClient();
        initUI();
    }

    private void initUI() {
        setTitle("GUS DBW Explorer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Top panel for API Key
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("API Key (X-ClientId):"));
        apiKeyField = new JTextField(30);
        topPanel.add(apiKeyField);
        JButton setKeyButton = new JButton("Set Key");
        topPanel.add(setKeyButton);

        // Language switch
        topPanel.add(new JLabel("Language:"));
        String[] languages = {"English", "Polski"};
        JComboBox<String> langCombo = new JComboBox<>(languages);
        topPanel.add(langCombo);

        add(topPanel, BorderLayout.NORTH);

        // Main content
        JSplitPane splitPane = new JSplitPane();
        
        // Left: Areas tree
        areaTree = new JTree(new DefaultMutableTreeNode("Areas"));
        splitPane.setLeftComponent(new JScrollPane(areaTree));

        // Right: Variables list
        variableListModel = new DefaultListModel<>();
        variableList = new JList<>(variableListModel);
        splitPane.setRightComponent(new JScrollPane(variableList));

        splitPane.setDividerLocation(400);
        add(splitPane, BorderLayout.CENTER);

        // Actions
        setKeyButton.addActionListener(e -> {
            String key = apiKeyField.getText().trim();
            apiClient.setApiKey(key);
            saveApiKey(key);
            loadAreas();
        });

        langCombo.addActionListener(e -> {
            String selected = (String) langCombo.getSelectedItem();
            if ("Polski".equals(selected)) {
                apiClient.setLang("pl");
            } else {
                apiClient.setLang("en");
            }
            loadAreas();
        });

        areaTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) areaTree.getLastSelectedPathComponent();
            if (node == null || !(node.getUserObject() instanceof Area)) return;
            Area area = (Area) node.getUserObject();
            if (area.isHasVariables()) {
                loadVariables(area.getId());
            } else {
                variableListModel.clear();
            }
        });

        variableList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Variable selected = variableList.getSelectedValue();
                    if (selected != null) {
                        new DataExplorerDialog(App.this, apiClient, selected).setVisible(true);
                    }
                }
            }
        });

        loadApiKey();

        // Initial load
        SwingUtilities.invokeLater(this::loadAreas);
    }

    private void loadApiKey() {
        try {
            java.util.Properties props = new java.util.Properties();
            java.io.File f = new java.io.File(System.getProperty("user.home"), ".gusdbw.properties");
            if (f.exists()) {
                try (java.io.FileInputStream fis = new java.io.FileInputStream(f)) {
                    props.load(fis);
                    String key = props.getProperty("api.key");
                    if (key != null && !key.isEmpty()) {
                        apiKeyField.setText(key);
                        apiClient.setApiKey(key);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveApiKey(String key) {
        try {
            java.util.Properties props = new java.util.Properties();
            props.setProperty("api.key", key);
            java.io.File f = new java.io.File(System.getProperty("user.home"), ".gusdbw.properties");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(f)) {
                props.store(fos, "GUS DBW Explorer Config");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to save API Key: " + e.getMessage());
        }
    }

    private void loadAreas() {
        new Thread(() -> {
            try {
                List<Area> areas = apiClient.fetchAreas();
                SwingUtilities.invokeLater(() -> buildTree(areas));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error fetching areas: " + e.getMessage()));
            }
        }).start();
    }

    private void buildTree(List<Area> areas) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Dziedzinowe Bazy Wiedzy");
        Map<Integer, DefaultMutableTreeNode> nodes = new HashMap<>();
        
        // First pass: create all nodes
        for (Area area : areas) {
            nodes.put(area.getId(), new DefaultMutableTreeNode(area));
        }

        // Second pass: build hierarchy
        for (Area area : areas) {
            DefaultMutableTreeNode node = nodes.get(area.getId());
            if (area.getParentId() == null || area.getParentId() == 0) {
                root.add(node);
            } else {
                DefaultMutableTreeNode parentNode = nodes.get(area.getParentId());
                if (parentNode != null) {
                    parentNode.add(node);
                } else {
                    root.add(node);
                }
            }
        }

        areaTree.setModel(new DefaultTreeModel(root));
    }

    private void loadVariables(int areaId) {
        new Thread(() -> {
            try {
                List<Variable> variables = apiClient.fetchVariables(areaId);
                SwingUtilities.invokeLater(() -> {
                    variableListModel.clear();
                    for (Variable v : variables) {
                        variableListModel.addElement(v);
                    }
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error fetching variables: " + e.getMessage()));
            }
        }).start();
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            App app = new App();
            app.setVisible(true);
        });
    }
}
