package com.mfs.walletservice.transactions.partTran;

import com.mfs.walletservice.transactions.tranHeader.TranHeader;
import com.mfs.walletservice.wallet.Wallet;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartTran {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double amount;
    private Character tranType;
    @ManyToOne
    private Wallet wallet;
    @ManyToOne
    @JoinColumn(name = "tran_id")
    private TranHeader tranHeader;
}
