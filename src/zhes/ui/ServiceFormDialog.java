package zhes.ui;

import zhes.model.Service;
import zhes.model.ServiceType;

import javax.swing.*;
import java.awt.*;

public class ServiceFormDialog extends JDialog {
    private JTextField idField, nameField, fullNameField, priceField;
    private JComboBox<ServiceType> typeCombo;
    private JButton okButton, cancelButton;

    private Service serviceToEdit; // Для хранения редактируемой услуги
    private boolean confirmed = false;
    private boolean isEditMode = false; // Флаг режима редактирования

    // Конструктор для ДОБАВЛЕНИЯ (старый)
    public ServiceFormDialog(Frame parent) {
        super(parent, "Добавить новую услугу", true);
        this.isEditMode = false;
        initComponents();
        setupForAdd();
    }

    // НОВЫЙ конструктор для РЕДАКТИРОВАНИЯ
    public ServiceFormDialog(Frame parent, Service serviceToEdit) {
        super(parent, "Редактировать услугу: " + serviceToEdit.getName(), true);
        this.isEditMode = true;
        this.serviceToEdit = serviceToEdit;
        initComponents();
        setupForEdit();
    }

    private void initComponents() {
        // ... ваша существующая инициализация компонентов ...
        // (поля ввода, комбобокс, кнопки)

        // Пример структуры:
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));

        panel.add(new JLabel("ID:"));
        idField = new JTextField();
        idField.setEditable(false); // ID нельзя редактировать
        panel.add(idField);

        panel.add(new JLabel("Название:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("ФИО:"));
        fullNameField = new JTextField();
        panel.add(fullNameField);

        panel.add(new JLabel("Тип:"));
        typeCombo = new JComboBox<>(ServiceType.values());
        panel.add(typeCombo);

        panel.add(new JLabel("Цена:"));
        priceField = new JTextField();
        panel.add(priceField);

        // Кнопки
        okButton = new JButton();
        cancelButton = new JButton("Отмена");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        okButton.addActionListener(e -> handleOk());

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getParent());
    }

    private void setupForAdd() {
        // Режим ДОБАВЛЕНИЯ
        setTitle("Добавить новую услугу");
        okButton.setText("Добавить");
        okButton.setBackground(new Color(100, 255, 100)); // Зеленый

        // Поля пустые
        idField.setText("(авто)");
        nameField.setText("");
        fullNameField.setText("");
        priceField.setText("");
        typeCombo.setSelectedIndex(0);
    }

    private void setupForEdit() {
        // Режим РЕДАКТИРОВАНИЯ
        setTitle("Редактировать услугу: " + serviceToEdit.getName());
        okButton.setText("Сохранить изменения");
        okButton.setBackground(new Color(255, 200, 100)); // Оранжевый

        // Заполняем поля данными услуги
        idField.setText(String.valueOf(serviceToEdit.getId()));
        nameField.setText(serviceToEdit.getName());
        fullNameField.setText(serviceToEdit.getFullName());
        priceField.setText(String.valueOf(serviceToEdit.getPrice()));
        typeCombo.setSelectedItem(serviceToEdit.getType());
    }

    private void handleOk() {
        try {
            // Валидация полей
            String name = nameField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String priceText = priceField.getText().trim();
            ServiceType type = (ServiceType) typeCombo.getSelectedItem();

            if (name.isEmpty() || fullName.isEmpty() || priceText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Все поля должны быть заполнены!");
                return;
            }

            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Цена должна быть положительным числом!");
                return;
            }

            // Создаем или обновляем услугу
            if (isEditMode) {
                // Обновляем существующую услугу
                serviceToEdit.setName(name);
                serviceToEdit.setFullName(fullName);
                serviceToEdit.setType(type);
                serviceToEdit.setPrice(price);
            } else {
                // Создаем новую услугу (ID будет сгенерирован в ServiceManager)
                serviceToEdit = new Service(0, name, fullName, type, price);
            }

            confirmed = true;
            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Цена должна быть числом!");
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Service getService() {
        return serviceToEdit;
    }

    // Новый метод для получения ID редактируемой услуги
    public int getEditingServiceId() {
        return isEditMode ? serviceToEdit.getId() : -1;
    }
}