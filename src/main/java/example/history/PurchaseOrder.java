package example.history;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_order")
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
    private LocalDate orderDate;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    private List<PurchaseItem> items = new ArrayList<>();

    public PurchaseOrder() {
    }

    public PurchaseOrder(String customerName, LocalDate orderDate) {
        this.customerName = customerName;
        this.orderDate = orderDate;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public List<PurchaseItem> getItems() {
        return items;
    }
}
