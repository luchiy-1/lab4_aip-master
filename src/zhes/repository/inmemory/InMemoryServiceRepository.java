package zhes.repository.inmemory;

import zhes.model.Service;
import zhes.repository.ServiceRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryServiceRepository implements ServiceRepository {
    private final List<Service> services = new ArrayList<>();

    @Override
    public void add(Service service) {
        services.add(service);
    }

    @Override
    public void remove(int id) {
        services.removeIf(s -> s.getId() == id);
    }

    @Override
    public List<Service> findAll() {
        return new ArrayList<>(services); // Возвращаем копию, чтобы избежать изменений извне
    }

    // НОВЫЙ метод для обновления услуги
    @Override
    public void update(Service updatedService) {
        for (int i = 0; i < services.size(); i++) {
            if (services.get(i).getId() == updatedService.getId()) {
                services.set(i, updatedService);
                return;
            }
        }
        throw new IllegalArgumentException("Услуга с ID " + updatedService.getId() + " не найдена");
    }

    // НОВЫЙ метод для поиска услуги по ID
    @Override
    public Service findById(int id) {
        return services.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }
}