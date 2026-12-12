package model;

public class Medicine {

    private int medicineId;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private String expiryDate;

    public Medicine(int medicineId, String name, String category,
                    double price, int quantity, String expiryDate) {
        this.medicineId = medicineId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getExpiryDate() {
        return expiryDate;
    }
}
