package com.example.secure.employee.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_code", nullable = false, unique = true, length = 32)
    private String employeeCode;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(length = 150)
    private String email;

    @Column(length = 40)
    private String phone;

    @Column(nullable = false, length = 80)
    private String designation;

    @Column(length = 80)
    private String department;

    @Column(nullable = false, length = 100)
    private String branch;

    @Column(name = "join_date")
    private LocalDate joinDate;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "linked_username", length = 100)
    private String linkedUsername;

    @Column(length = 500)
    private String notes;
}
