package main.java.com.example;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.List;
import java.util.Locale;

public class ExcelLikeApp extends JFrame {
    private final DatabaseManager dbManager;
    private final JTable table;
    private final RecordTableModel tableModel;
    private final JTextField fieldNumberN;
    private final JTextField fieldTimeSec;
    private final JTextField fieldResultNumber;
    private final JButton btnAdd;
    private final JButton btnDelete;
    private final JButton btnClear;

    // Для обработки чисел с учётом локали (запятая как разделитель)
    private final NumberFormat numberFormat;

    public ExcelLikeApp() {
        dbManager = new DatabaseManager();
        numberFormat = NumberFormat.getInstance(Locale.getDefault());

        setTitle("Упрощённый Excel - Фиксация производительности");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        tableModel = new RecordTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(table);

        // Панель ввода данных
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Данные записи"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Число N:"), gbc);
        fieldNumberN = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 0;
        inputPanel.add(fieldNumberN, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Время (сек):"), gbc);
        fieldTimeSec = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        inputPanel.add(fieldTimeSec, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Получившееся число:"), gbc);
        fieldResultNumber = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 2;
        inputPanel.add(fieldResultNumber, gbc);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnAdd = new JButton("Добавить");
        btnDelete = new JButton("Удалить");
        btnClear = new JButton("Очистить");

        Font buttonFont = new Font("SansSerif", Font.BOLD, 14);
        btnAdd.setFont(buttonFont);
        btnDelete.setFont(buttonFont);
        btnClear.setFont(buttonFont);
        btnAdd.setPreferredSize(new Dimension(120, 35));
        btnDelete.setPreferredSize(new Dimension(120, 35));
        btnClear.setPreferredSize(new Dimension(120, 35));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshTable();
        setupListeners();
        setupKeyBindings();
    }

    private void setupListeners() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    PerformanceRecord record = tableModel.getRecordAt(selectedRow);
                    fieldNumberN.setText(String.valueOf(record.getNumberN()));
                    // Заменяем точку на локальный разделитель для красивого отображения
                    String timeStr = numberFormat.format(record.getTimeSec());
                    fieldTimeSec.setText(timeStr);
                    fieldResultNumber.setText(String.valueOf(record.getResultNumber()));
                }
            }
        });

        btnAdd.addActionListener(this::addOrUpdateRecord);
        btnDelete.addActionListener(e -> deleteSelectedRecord());
        btnClear.addActionListener(e -> clearInputFields());
    }

    private void setupKeyBindings() {
        JRootPane rootPane = getRootPane();
        rootPane.registerKeyboardAction(e -> addOrUpdateRecord(null),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        rootPane.registerKeyboardAction(e -> deleteSelectedRecord(),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        rootPane.registerKeyboardAction(e -> clearInputFields(),
                KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void addOrUpdateRecord(ActionEvent e) {
        // Проверка на пустые поля
        if (fieldNumberN.getText().trim().isEmpty() ||
                fieldTimeSec.getText().trim().isEmpty() ||
                fieldResultNumber.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Все поля должны быть заполнены!",
                    "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Парсинг с учётом локального разделителя
            int n = Integer.parseInt(fieldNumberN.getText().trim());
            Number timeNumber = numberFormat.parse(fieldTimeSec.getText().trim());
            double time = timeNumber.doubleValue();
            long result = Long.parseLong(fieldResultNumber.getText().trim());

            if (time < 0) {
                JOptionPane.showMessageDialog(this,
                        "Время не может быть отрицательным!",
                        "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                // Обновление существующей записи
                PerformanceRecord record = tableModel.getRecordAt(selectedRow);
                record.setNumberN(n);
                record.setTimeSec(time);
                record.setResultNumber(result);
                dbManager.updateRecord(record);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Запись обновлена.");
            } else {
                // Добавление новой записи
                PerformanceRecord record = new PerformanceRecord(0, n, time, result);
                dbManager.addRecord(record);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Запись добавлена.");
            }
            clearInputFields();
        } catch (NumberFormatException | ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Некорректный формат чисел.\n\n" +
                            "• Число N — целое число.\n" +
                            "• Время — число с плавающей точкой (можно через запятую).\n" +
                            "• Результат — целое число.",
                    "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedRecord() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            PerformanceRecord record = tableModel.getRecordAt(selectedRow);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Удалить запись с ID " + record.getId() + "?",
                    "Подтверждение удаления", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dbManager.deleteRecord(record.getId());
                refreshTable();
                clearInputFields();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите строку для удаления.",
                    "Нет выбора", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearInputFields() {
        fieldNumberN.setText("");
        fieldTimeSec.setText("");
        fieldResultNumber.setText("");
        table.clearSelection();
    }

    private void refreshTable() {
        List<PerformanceRecord> records = dbManager.getAllRecords();
        tableModel.setRecords(records);
    }

    // Модель таблицы (без изменений)
    private static class RecordTableModel extends AbstractTableModel {
        private final String[] columnNames = {"ID", "Число N", "Время (сек)", "Результат"};
        private List<PerformanceRecord> records;

        public void setRecords(List<PerformanceRecord> records) {
            this.records = records;
            fireTableDataChanged();
        }

        public PerformanceRecord getRecordAt(int rowIndex) {
            return records.get(rowIndex);
        }

        @Override
        public int getRowCount() {
            return records == null ? 0 : records.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            PerformanceRecord r = records.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.getId();
                case 1 -> r.getNumberN();
                case 2 -> r.getTimeSec();
                case 3 -> r.getResultNumber();
                default -> null;
            };
        }
    }
}