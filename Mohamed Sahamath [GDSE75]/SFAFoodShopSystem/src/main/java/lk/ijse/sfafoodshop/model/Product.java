package lk.ijse.sfafoodshop.model;

import java.time.LocalDate;

public class Product {
    private int productId;
    private String productName;
    private int supplierId;
    private String supplierName;
    private double buyingPrice;
    private double sellingPrice;
    private int quantity;
    private LocalDate buyingDate;

    public Product() {}
    public Product(int productId, String productName, int supplierId, String supplierName, double buyingPrice, double sellingPrice, int quantity, LocalDate buyingDate) {
        this.productId = productId; this.productName = productName; this.supplierId = supplierId; this.supplierName = supplierName;
        this.buyingPrice = buyingPrice; this.sellingPrice = sellingPrice; this.quantity = quantity; this.buyingDate = buyingDate;
    }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public double getBuyingPrice() { return buyingPrice; }
    public void setBuyingPrice(double buyingPrice) { this.buyingPrice = buyingPrice; }
    public double getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public LocalDate getBuyingDate() { return buyingDate; }
    public void setBuyingDate(LocalDate buyingDate) { this.buyingDate = buyingDate; }
}
