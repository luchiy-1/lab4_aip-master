package zhes.service;

import zhes.model.Service;
import zhes.repository.ServiceRepository;

import java.util.List;

public class ServiceManager {
    private final ServiceRepository repository;

    public ServiceManager(ServiceRepository repository) {
        this.repository = repository;
    }

    // ★★★★ МЕТОД ДЛЯ ДОБАВЛЕНИЯ УСЛУГИ ★★★★
    public void addService(Service service) throws ServiceException {
        // Проверка на уникальность имени услуги
        boolean nameExists = repository.findAll().stream()
                .anyMatch(s -> s.getName().equalsIgnoreCase(service.getName()));

        if (nameExists) {
            throw new ServiceException("Услуга с таким названием уже существует");
        }

        // Валидация цены
        if (service.getPrice() < 0) {
            throw new ServiceException("Цена услуги не может быть отрицательной");
        }

        // Валидация ФИО
        if (service.getFullName() == null || service.getFullName().isBlank()) {
            throw new ServiceException("Поле ФИО обязательно для заполнения");
        }

        // Определяем ID для новой услуги
        int finalId;
        if (service.getId() == 0) {
            // Генерация нового ID (максимальный существующий + 1)
            int maxId = repository.findAll().stream()
                    .mapToInt(Service::getId)
                    .max()
                    .orElse(0);
            finalId = maxId + 1;
        } else {
            finalId = service.getId();
            // Проверяем уникальность ID, если он задан вручную
            boolean idExists = repository.findAll().stream()
                    .anyMatch(s -> s.getId() == finalId);

            if (idExists) {
                throw new ServiceException("Услуга с таким ID уже существует");
            }
        }

        // Создаем новый объект с правильным ID
        Service serviceToAdd = new Service(finalId, service.getName(),
                service.getFullName(), service.getType(), service.getPrice());

        repository.add(serviceToAdd);
    }

    // ★★★★ МЕТОД ДЛЯ ОБНОВЛЕНИЯ УСЛУГИ ★★★★
    public void updateService(Service updatedService) throws ServiceException {
        // Проверяем существование услуги
        Service existing = repository.findById(updatedService.getId());
        if (existing == null) {
            throw new ServiceException("Услуга с ID " + updatedService.getId() + " не найдена");
        }

        // Проверка уникальности имени (исключая текущую услугу)
        final int currentId = updatedService.getId();
        boolean nameExists = repository.findAll().stream()
                .anyMatch(s -> s.getId() != currentId &&
                        s.getName().equalsIgnoreCase(updatedService.getName()));

        if (nameExists) {
            throw new ServiceException("Услуга с названием '" +
                    updatedService.getName() + "' уже существует");
        }

        // Валидация цены
        if (updatedService.getPrice() < 0) {
            throw new ServiceException("Цена услуги не может быть отрицательной");
        }

        // Валидация ФИО
        if (updatedService.getFullName() == null || updatedService.getFullName().isBlank()) {
            throw new ServiceException("Поле ФИО обязательно для заполнения");
        }

        repository.update(updatedService);
    }

    // ★★★★ МЕТОД ДЛЯ УДАЛЕНИЯ УСЛУГИ ★★★★
    public void deleteService(int id) throws ServiceException {
        // Проверяем существование услуги
        Service existing = repository.findById(id);
        if (existing == null) {
            throw new ServiceException("Услуга с ID " + id + " не найдена");
        }

        repository.remove(id);
    }

    // ★★★★ МЕТОДЫ ДЛЯ РАСЧЁТОВ ★★★★

    /**
     * Вычисляет общую сумму всех услуг
     * @return общая сумма услуг
     */
    public double calculateTotalPrice() {
        List<Service> services = repository.findAll();
        return services.stream()
                .mapToDouble(Service::getPrice)
                .sum();
    }

    /**
     * Вычисляет среднюю стоимость услуг
     * @return средняя стоимость или 0, если услуг нет
     */
    public double calculateAveragePrice() {
        List<Service> services = repository.findAll();
        if (services.isEmpty()) {
            return 0.0;
        }
        return calculateTotalPrice() / services.size();
    }

    /**
     * Получает количество услуг
     * @return количество услуг
     */
    public int getServiceCount() {
        return repository.findAll().size();
    }

    // ★★★★ МЕТОДЫ ДЛЯ ПОЛУЧЕНИЯ ДАННЫХ ★★★★

    public List<Service> getAllServices() {
        return repository.findAll();
    }

    public Service getServiceById(int id) {
        return repository.findById(id);
    }

    /**
     * Поиск услуги по имени (регистронезависимый)
     * @param name имя услуги для поиска
     * @return найденная услуга или null
     */
    public Service findServiceByName(String name) {
        return repository.findAll().stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}