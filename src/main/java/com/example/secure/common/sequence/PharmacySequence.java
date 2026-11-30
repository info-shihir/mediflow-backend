package com.example.secure.common.sequence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pharmacy_sequences")
@Getter
@NoArgsConstructor
public class PharmacySequence {

    @Id
    private String name;

    @Column(name = "next_value", nullable = false)
    private long nextValue;

    public long takeNext() {
        long value = nextValue;
        nextValue++;
        return value;
    }
}
