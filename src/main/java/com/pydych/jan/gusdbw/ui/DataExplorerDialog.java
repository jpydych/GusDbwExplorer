package com.pydych.jan.gusdbw.ui;

import com.pydych.jan.gusdbw.api.ApiClient;
import com.pydych.jan.gusdbw.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class DataExplorerDialog extends JFrame {
    private final ApiClient apiClient;
    private final Variable variable;
    
    private JComboBox<Section> sectionCombo;
    private JSpinner yearSpinner;
    private JComboBox<Period> periodCombo;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JButton fetchButton;

    private Map<Integer, String> dimensionNames = new HashMap<>();
    private Map<Long, String> positionNames = new HashMap<>();
    private Map<Integer, String> unitMap = new HashMap<>();

    public DataExplorerDialog(Frame owner, ApiClient apiClient, Variable variable) {
        super("Explore Data: " + variable.getVariableName());
        this.apiClient = apiClient;
        this.variable = variable;
        
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        setLocationRelativeTo(owner);
        loadMetadata();
        loadUnits();
    }

    private void initUI() {
        setSize(900, 600);
        setLayout(new BorderLayout());

        JPanel mainControlPanel = new JPanel();
        mainControlPanel.setLayout(new BoxLayout(mainControlPanel, BoxLayout.Y_AXIS));

        // Row 1: Section and Year
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Section:"));
        sectionCombo = new JComboBox<>();
        sectionCombo.setPreferredSize(new Dimension(500, 25));
        row1.add(sectionCombo);

        row1.add(new JLabel("Year:"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(2023, 1990, 2100, 1));
        yearSpinner.setEditor(new JSpinner.NumberEditor(yearSpinner, "#"));
        row1.add(yearSpinner);
        
        mainControlPanel.add(row1);

        // Row 2: Period and Fetch Button
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Period:"));
        periodCombo = new JComboBox<>();
        periodCombo.setPreferredSize(new Dimension(400, 25));
        row2.add(periodCombo);

        fetchButton = new JButton("Fetch Data");
        fetchButton.addActionListener(e -> fetchData());
        row2.add(fetchButton);

        mainControlPanel.add(row2);

        add(mainControlPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class; // Year
                if (columnIndex == 2) return Double.class; // Value
                return String.class; // Others
            }
        };
        resultTable = new JTable(tableModel);
        resultTable.setAutoCreateRowSorter(true);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // Allow scrolling if columns are wide
        add(new JScrollPane(resultTable), BorderLayout.CENTER);
        
        sectionCombo.addActionListener(e -> {
             Section s = (Section) sectionCombo.getSelectedItem();
             if(s != null) {
                 loadSectionPositions(s.getId());
                 loadPeriods(s.getFrequencyId());
             }
        });
    }

    private void loadMetadata() {
        new Thread(() -> {
            try {
                VariableMeta meta = apiClient.fetchVariableMeta(variable.getVariableId());
                SwingUtilities.invokeLater(() -> {
                    sectionCombo.removeAllItems();
                    if (meta.getSections() != null) {
                        for (Section s : meta.getSections()) {
                            sectionCombo.addItem(s);
                        }
                    }
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error loading metadata: " + e.getMessage()));
            }
        }).start();
    }
    
    private void loadSectionPositions(int sectionId) {
        new Thread(() -> {
            try {
                List<SectionPosition> positions = apiClient.fetchSectionPositions(sectionId);
                SwingUtilities.invokeLater(() -> {
                    dimensionNames.clear();
                    positionNames.clear();
                    for (SectionPosition p : positions) {
                        dimensionNames.put(p.getDimensionId(), p.getDimensionName());
                        positionNames.put(p.getPositionId(), p.getPositionName());
                    }
                });
            } catch (IOException e) {
                e.printStackTrace(); // Non-fatal, just mapping will fail
            }
        }).start();
    }

    private void loadPeriods(int frequencyId) {
        new Thread(() -> {
            try {
                List<Period> periods = apiClient.fetchPeriods(frequencyId);
                SwingUtilities.invokeLater(() -> {
                    periodCombo.removeAllItems();
                    for (Period p : periods) {
                        periodCombo.addItem(p);
                    }
                    if (periodCombo.getItemCount() > 0) {
                        periodCombo.setSelectedIndex(0);
                    }
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error loading periods: " + e.getMessage()));
            }
        }).start();
    }

    private void loadUnits() {
        new Thread(() -> {
            try {
                List<Unit> units = apiClient.fetchUnits();
                SwingUtilities.invokeLater(() -> {
                    unitMap.clear();
                    for (Unit u : units) {
                        String label = u.getUnitSymbol();
                        if (label == null || label.isEmpty()) label = u.getUnitName();
                        if (label == null || label.isEmpty()) label = u.getName();
                        
                        if (label != null) {
                            label = label.replaceAll("<[^>]*>", "").trim();
                        }
                        
                        unitMap.put(u.getId(), label);
                    }
                });
            } catch (IOException e) {
                System.err.println("Failed to load units: " + e.getMessage());
            }
        }).start();
    }

    private void fetchData() {
        Section section = (Section) sectionCombo.getSelectedItem();
        Period period = (Period) periodCombo.getSelectedItem();
        
        if (section == null || period == null) {
            JOptionPane.showMessageDialog(this, "Please select section and period.");
            return;
        }
        
        int year = (Integer) yearSpinner.getValue();

        fetchButton.setEnabled(false);
        new Thread(() -> {
            try {
                List<DataPoint> data = apiClient.fetchData(variable.getVariableId(), section.getId(), year, period.getId());
                SwingUtilities.invokeLater(() -> displayData(data));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error fetching data: " + e.getMessage()));
            } finally {
                SwingUtilities.invokeLater(() -> fetchButton.setEnabled(true));
            }
        }).start();
    }

    private void displayData(List<DataPoint> data) {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No data found.");
            return;
        }

        // Determine columns and check if all values are integers
        Set<Integer> foundDimensionIds = new TreeSet<>();
        boolean allIntegers = true;
        boolean hasValues = false;
        
        for (DataPoint dp : data) {
             if (dp.getValue() != null) {
                 hasValues = true;
                 if (dp.getValue() % 1 != 0) {
                     allIntegers = false;
                 }
             }
             for (String key : dp.getDimensions().keySet()) {
                 if (key.startsWith("id-wymiar-")) {
                     try {
                         int val = ((Number) dp.getDimensions().get(key)).intValue();
                         foundDimensionIds.add(val);
                     } catch (Exception ignored) {}
                 }
             }
        }
        
        final boolean effectivelyIntegers = hasValues && allIntegers;
        
        // Setup columns
        tableModel.addColumn("Year");
        tableModel.addColumn("Unit");
        tableModel.addColumn("Value");
        
        List<Integer> dimIdList = new ArrayList<>(foundDimensionIds);
        for (Integer dimId : dimIdList) {
            String name = dimensionNames.getOrDefault(dimId, "Dim " + dimId);
            tableModel.addColumn(name);
        }

        // Add rows
        for (DataPoint dp : data) {
            Object[] row = new Object[3 + dimIdList.size()];
            row[0] = dp.getYear();
            
            String unit = unitMap.getOrDefault(dp.getMeasureUnitId(), String.valueOf(dp.getMeasureUnitId()));
            row[1] = unit;
            
            row[2] = dp.getValue(); // Store as Double for sorting
            
            Map<Integer, Long> pointDimMap = new HashMap<>(); 
            
            for (int i = 1; i <= 20; i++) {
                String dimKey = "id-wymiar-" + i;
                String posKey = "id-pozycja-" + i;
                if (dp.getDimensions().containsKey(dimKey) && dp.getDimensions().containsKey(posKey)) {
                    int dId = ((Number) dp.getDimensions().get(dimKey)).intValue();
                    long pId = ((Number) dp.getDimensions().get(posKey)).longValue();
                    pointDimMap.put(dId, pId);
                }
            }
            
            for (int i = 0; i < dimIdList.size(); i++) {
                int targetDimId = dimIdList.get(i);
                Long posId = pointDimMap.get(targetDimId);
                if (posId != null) {
                    row[3 + i] = positionNames.getOrDefault(posId, String.valueOf(posId));
                } else {
                    row[3 + i] = "";
                }
            }
            
            tableModel.addRow(row);
        }
        
        resultTable.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Object displayValue = value;
                if (effectivelyIntegers && value instanceof Double) {
                    displayValue = String.valueOf(((Double) value).longValue());
                }
                return super.getTableCellRendererComponent(table, displayValue, isSelected, hasFocus, row, column);
            }
        });
        
        resizeColumnWidth(resultTable);
    }

    private void resizeColumnWidth(JTable table) {
        final javax.swing.table.TableColumnModel columnModel = table.getColumnModel();
        for (int column = 0; column < table.getColumnCount(); column++) {
            int width = 15; // Min width
            for (int row = 0; row < table.getRowCount(); row++) {
                java.awt.Component renderer = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
                width = Math.max(renderer.getPreferredSize().width + 1, width);
            }
            Object value = columnModel.getColumn(column).getHeaderValue();
            java.awt.Component renderer = table.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(table, value, false, false, -1, column);
            width = Math.max(width, renderer.getPreferredSize().width + 1);
            
            columnModel.getColumn(column).setPreferredWidth(width + 5);
        }
    }
}