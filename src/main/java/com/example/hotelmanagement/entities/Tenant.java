package com.example.hotelmanagement.entities;


import com.example.hotelmanagement.enums.Role;
import com.example.hotelmanagement.enums.TenantRole;
import com.example.hotelmanagement.enums.TenantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Table(name = "tenant")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Builder
public class Tenant {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    private UUID Id;

    @Column(name = "tenant_name")
    private String name;

    @Column(name = "tenant_email")
    private String email;


    @Enumerated(EnumType.STRING)
    private TenantStatus tenantStatus;

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL)
    private List<Users> users;



}
