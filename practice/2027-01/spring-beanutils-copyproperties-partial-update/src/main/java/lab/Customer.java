package lab;

public class Customer {
    private String displayName;
    private String contact;
    private String customerNumber;

    public Customer(String displayName, String contact, String customerNumber) {
        this.displayName = displayName;
        this.contact = contact;
        this.customerNumber = customerNumber;
    }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String value) { displayName = value; }
    public String getContact() { return contact; }
    public void setContact(String value) { contact = value; }
    public String getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(String value) { customerNumber = value; }
}
