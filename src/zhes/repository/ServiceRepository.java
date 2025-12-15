package zhes.repository;

import zhes.model.Service;
import java.util.List;

public interface ServiceRepository {
    void add(Service service);
    void remove(int id);
    List<Service> findAll();

    // НОВЫЕ методы для поддержки редактирования
    void update(Service service);
    Service findById(int id);
}