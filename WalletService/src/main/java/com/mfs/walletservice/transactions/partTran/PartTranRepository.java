package com.mfs.walletservice.transactions.partTran;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartTranRepository extends JpaRepository<PartTran, Long> {
}
