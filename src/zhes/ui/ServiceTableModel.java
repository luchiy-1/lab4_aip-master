package zhes.ui;

import zhes.model.Service;
import zhes.service.ServiceManager;
import zhes.service.ServiceException;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class ServiceTableModel extends AbstractTableModel {

    private final String[] columns = {"ID", "Название", "ФИО", "Тип", "Цена"};

    private final Class<?>[] columnClasses = {
            Integer.class,
            String.class,
            String.class,
            String.class,
            Double.class
    };

    private final ServiceManager manager;
    private List<Service> services;

    public ServiceTableModel(ServiceManager manager) {
        this.manager = manager;
        refresh();
    }

    public void refresh() {
        services = manager.getAllServices();
        fireTableDataChanged();
    }

    // ★★★★ ИСПРАВЛЕННЫЙ метод удаления ★★★★
    public boolean remove(int id) {
        try {
            // Удаляем через менеджер, который обновит репозиторий
            manager.deleteService(id);
            // Обновляем локальный список
            refresh();
            return true;
        } catch (ServiceException ex) {
            // Ошибка уже обработана в ServiceManager
            // Просто обновляем таблицу, чтобы показать актуальные данные
            refresh();
            return false;
        }
    }

    @Override
    public int getRowCount() {
        return services.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public Object getValueAt(int row, int col) {
        Service s = services.get(row);
        return switch (col) {
            case 0 -> s.getId();
            case 1 -> s.getName();
            case 2 -> s.getFullName();
            case 3 -> s.getType().toString();
            case 4 -> s.getPrice();
            default -> null;
        };
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnClasses[columnIndex];
    }
}