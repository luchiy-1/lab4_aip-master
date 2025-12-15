package zhes.ui;

import zhes.io.CsvIO;
import zhes.model.Service;
import zhes.model.ServiceType;
import zhes.repository.inmemory.InMemoryServiceRepository;
import zhes.service.ServiceException;
import zhes.service.ServiceManager;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;

public class MainFrame extends JFrame {

    private final ServiceManager serviceManager;
    private final ServiceTableModel tableModel;
    private JTable table;

    // ★★★★ КОМПОНЕНТЫ ДЛЯ РАСЧЁТОВ ★★★★
    private JLabel totalPriceLabel;
    private JLabel averagePriceLabel;
    private JLabel serviceCountLabel;

    public MainFrame() {
        super("ЖЭС — управление услугами");

        serviceManager = new ServiceManager(new InMemoryServiceRepository());
        tableModel = new ServiceTableModel(serviceManager);

        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        JScrollPane scrollPane = new JScrollPane(table);

        // Кнопки операций
        JButton addButton = new JButton("Добавить");
        JButton editButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");

        // Кнопки импорта/экспорта
        JButton importButton = new JButton("Импорт CSV");
        JButton exportButton = new JButton("Экспорт CSV");

        addButton.addActionListener(e -> openAddDialog());
        editButton.addActionListener(e -> openEditDialog());
        deleteButton.addActionListener(e -> deleteSelected());
        importButton.addActionListener(e -> importFromCsv());
        exportButton.addActionListener(e -> exportToCsv());

        // Панель для основных операций
        JPanel operationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        operationPanel.add(addButton);
        operationPanel.add(editButton);
        operationPanel.add(deleteButton);

        // Панель для файловых операций
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filePanel.add(importButton);
        filePanel.add(exportButton);

        // Объединяем панели кнопок
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.add(operationPanel, BorderLayout.WEST);
        buttonPanel.add(filePanel, BorderLayout.EAST);

        // ★★★★ ПАНЕЛЬ ДЛЯ РАСЧЁТОВ ★★★★
        JPanel calculationsPanel = createCalculationsPanel();

        // Общая панель для кнопок и расчётов
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(buttonPanel, BorderLayout.NORTH);
        southPanel.add(calculationsPanel, BorderLayout.SOUTH);

        add(scrollPane, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 550); // Увеличили высоту для панели расчётов
        setLocationRelativeTo(null);

        // ★★★★ ОБНОВЛЯЕМ РАСЧЁТЫ ПРИ ЗАПУСКЕ ★★★★
        updateCalculations();
    }

    // ★★★★ МЕТОД ДЛЯ СОЗДАНИЯ ПАНЕЛИ РАСЧЁТОВ ★★★★
    private JPanel createCalculationsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Расчёты"),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        panel.setBackground(new Color(240, 240, 255));

        // Создаем форматтер для чисел
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
        currencyFormat.setMaximumFractionDigits(2);

        // Метка для количества услуг
        serviceCountLabel = new JLabel("Услуг: 0");
        panel.add(serviceCountLabel);

        // Метка для общей суммы
        totalPriceLabel = new JLabel("Общая сумма: 0.00 руб.");
        totalPriceLabel.setFont(totalPriceLabel.getFont().deriveFont(Font.BOLD));
        panel.add(totalPriceLabel);

        // Метка для средней стоимости
        averagePriceLabel = new JLabel("Средняя стоимость: 0.00 руб.");
        panel.add(averagePriceLabel);

        return panel;
    }

    // ★★★★ МЕТОД ДЛЯ ОБНОВЛЕНИЯ РАСЧЁТОВ ★★★★
    private void updateCalculations() {
        // Получаем данные из ServiceManager
        int count = serviceManager.getServiceCount();
        double total = serviceManager.calculateTotalPrice();
        double average = serviceManager.calculateAveragePrice();

        // Форматируем числа
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
        currencyFormat.setMaximumFractionDigits(2);

        // Обновляем метки
        serviceCountLabel.setText(String.format("Услуг: %d", count));
        totalPriceLabel.setText(String.format("Общая сумма: %.2f руб.", total));
        averagePriceLabel.setText(String.format("Средняя стоимость: %.2f руб.", average));

        // Изменяем цвет в зависимости от значений (опционально)
        if (total > 10000) {
            totalPriceLabel.setForeground(new Color(0, 100, 0)); // Темно-зеленый
        } else if (total > 5000) {
            totalPriceLabel.setForeground(new Color(0, 150, 0)); // Зеленый
        } else {
            totalPriceLabel.setForeground(Color.BLACK);
        }
    }

    private void openAddDialog() {
        ServiceFormDialog dialog = new ServiceFormDialog(this);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                serviceManager.addService(dialog.getService());
                tableModel.refresh();
                JOptionPane.showMessageDialog(this, "Услуга успешно добавлена!");
                // ★★★★ ОБНОВЛЯЕМ РАСЧЁТЫ ★★★★
                updateCalculations();
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openEditDialog() {
        int viewRow = table.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = table.convertRowIndexToModel(viewRow);
            int id = (int) tableModel.getValueAt(modelRow, 0);

            Service serviceToEdit = serviceManager.getServiceById(id);

            if (serviceToEdit != null) {
                ServiceFormDialog dialog = new ServiceFormDialog(this, serviceToEdit);
                dialog.setVisible(true);

                if (dialog.isConfirmed()) {
                    try {
                        serviceManager.updateService(dialog.getService());
                        tableModel.refresh();
                        JOptionPane.showMessageDialog(this, "Услуга успешно обновлена!");
                        // ★★★★ ОБНОВЛЯЕМ РАСЧЁТЫ ★★★★
                        updateCalculations();
                    } catch (ServiceException ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите услугу для редактирования!",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = table.convertRowIndexToModel(viewRow);
            int id = (int) tableModel.getValueAt(modelRow, 0);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Вы уверены, что хотите удалить эту услугу?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    serviceManager.deleteService(id);
                    tableModel.refresh();
                    JOptionPane.showMessageDialog(this, "Услуга успешно удалена!");
                    // ★★★★ ОБНОВЛЯЕМ РАСЧЁТЫ ★★★★
                    updateCalculations();
                } catch (ServiceException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите услугу для удаления!",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void exportToCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт услуг в CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV файлы (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("услуги_жэс.csv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            // Добавляем расширение .csv, если его нет
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }

            // Проверяем существование файла
            if (file.exists()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Файл уже существует. Перезаписать?",
                        "Подтверждение",
                        JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                List<Service> services = serviceManager.getAllServices();
                if (services.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Нет данных для экспорта",
                            "Внимание",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                CsvIO.writeServices(file, services);
                JOptionPane.showMessageDialog(this,
                        String.format("Экспортировано %d услуг в файл:\n%s",
                                services.size(),
                                file.getAbsolutePath()),
                        "Экспорт завершен",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при экспорте: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importFromCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Импорт услуг из CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV файлы (*.csv)", "csv"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            try {
                List<Service> importedServices = CsvIO.readServices(file);

                if (importedServices.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Файл не содержит данных или имеет неверный формат",
                            "Внимание",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Подтверждение импорта
                int confirm = JOptionPane.showConfirmDialog(this,
                        String.format("Найдено %d услуг для импорта. Продолжить?",
                                importedServices.size()),
                        "Подтверждение импорта",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // Импортируем услуги
                int successCount = 0;
                int errorCount = 0;
                StringBuilder errors = new StringBuilder();

                for (Service service : importedServices) {
                    try {
                        serviceManager.addService(service);
                        successCount++;
                    } catch (ServiceException e) {
                        errorCount++;
                        errors.append(String.format("ID %d: %s%n",
                                service.getId(), e.getMessage()));
                    }
                }

                // Обновляем таблицу
                tableModel.refresh();

                // ★★★★ ОБНОВЛЯЕМ РАСЧЁТЫ ★★★★
                updateCalculations();

                // Показываем результат
                String message = String.format("Импорт завершен:%n" +
                        "Успешно: %d услуг%n" +
                        "Ошибок: %d", successCount, errorCount);

                if (errorCount > 0) {
                    message += "\n\nОшибки:\n" + errors.toString();
                    JOptionPane.showMessageDialog(this, message,
                            "Импорт с ошибками",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, message,
                            "Импорт успешен",
                            JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (IOException | ServiceException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при импорте: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}