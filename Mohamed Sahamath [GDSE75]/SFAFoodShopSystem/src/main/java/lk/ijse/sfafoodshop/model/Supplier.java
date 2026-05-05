package lk.ijse.sfafoodshop.model;

public class Supplier {
    private int supplierId;
    private String supplierName;
    private String address;
    private String phoneNumber;

    public Supplier() {}
    public Supplier(int supplierId, String supplierName, String address, String phoneNumber) {
        this.supplierId = supplierId; this.supplierName = supplierName; this.address = address; this.phoneNumber = phoneNumber;
    }
    @Override
    public String toString() { return supplierName + " (ID: " + supplierId + ")"; }
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
