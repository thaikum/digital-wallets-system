package com.mfs.walletservice.wallet;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Builder.Default
    private Double balance = 0D;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    private WALLET_TYPE walletType = WALLET_TYPE.CUSTOMER;
    @Column(unique = true)
    @NotNull(message = "Wallet name cannot be null")
    private String walletName;
}
