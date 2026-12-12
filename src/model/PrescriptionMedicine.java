
package model;

public class PrescriptionMedicine extends Medicine {

    private String doctorName;

    public PrescriptionMedicine(int medicineId, String name,
            String category, double price, int quantity,
            String expiryDate, String doctorName) {

        super(medicineId, name, category, price, quantity, expiryDate);

        this.doctorName = doctorName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void displayPrescriptionDetails() {

        System.out.println("Medicine Name: " + getName());
        System.out.println("Doctor Name: " + doctorName);
        System.out.println("Price: " + getPrice());
    }
}
