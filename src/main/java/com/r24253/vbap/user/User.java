package com.r24253.vbap.user;

import com.r24253.vbap.address.Address;
import com.r24253.vbap.invoice.Invoice;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    private Integer age;
    private String phone;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id", unique = true)
    private Address address;

    @ManyToMany
    @JoinTable(
            name = "user_invoices",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "invoice_id")
    )
    private Set<Invoice> invoices = new HashSet<>();

    public void assignInvoice(Invoice invoice) {
        invoices.add(invoice);
        invoice.getUsers().add(this);
    }

    public void unassignInvoice(Invoice invoice) {
        invoices.remove(invoice);
        invoice.getUsers().remove(this);
    }
}
