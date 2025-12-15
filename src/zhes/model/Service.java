package zhes.model;

public class Service {
    private int id;
    private String name;
    private String fullName; // ФИО
    private ServiceType type;
    private double price;

    public Service(int id, String name, String fullName, ServiceType type, double price) {
        this.id = id;
        this.name = name;
        this.fullName = fullName;
        this.type = type;
        this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getFullName() { return fullName; }
    public ServiceType getType() { return type; }
    public double getPrice() { return price; }

    public void setName(String name) { this.name = name; }
    public void setFullName(String fullName) { this.fullName = fullName; } // НОВЫЙ сеттер
    public void setType(ServiceType type) { this.type = type; }
    public void setPrice(double price) { this.price = price; }
}