package com.mfs.walletservice.transactions.tranHeader;

import com.mfs.walletservice.exceptions.InvalidTransactionException;
import com.mfs.walletservice.transactions.partTran.PartTran;
import com.mfs.walletservice.transactions.partTran.PartTranRepository;
import com.mfs.walletservice.wallet.WALLET_TYPE;
import com.mfs.walletservice.wallet.Wallet;
import com.mfs.walletservice.wallet.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranHeaderService {
  private final TranHeaderRepository tranHeaderRepository;
  private final WalletRepository walletRepository;
  private final PartTranRepository partTranRepository;

  public void verifyTransaction(TranHeader tranHeader) {
    for (PartTran partTran : tranHeader.getPartTrans()) {
      Wallet wallet = partTran.getWallet();

      if (partTran.getTranType() == 'C'
          && wallet.getBalance() < partTran.getAmount()
          && wallet.getWalletType() == WALLET_TYPE.CUSTOMER) {
        throw new InvalidTransactionException("Insufficient funds");
      }
      wallet.setBalance(
          wallet.getBalance()
              + (partTran.getTranType() == 'C' ? -partTran.getAmount() : partTran.getAmount()));
    }

    walletRepository.saveAll(tranHeader.getPartTrans().stream().map(PartTran::getWallet).toList());
    tranHeader.setIsVerified(true);
    tranHeader.setVerifiedDate(new Date());
    tranHeaderRepository.save(tranHeader);
  }

  public TranHeader createTransaction(TranHeader tranHeader) {
    double total = 0;
    for (PartTran partTran : tranHeader.getPartTrans()) {
      total += partTran.getTranType() == 'C' ? -partTran.getAmount() : partTran.getAmount();
    }

    if (total != 0) {
      throw new InvalidTransactionException("Transaction did not balance");
    }
    tranHeader.setIsVerified(false);
    tranHeader.setPostedDate(new Date());

    return tranHeaderRepository.save(tranHeader);
  }

  @Transactional
  public void createAndVerifyTransaction(TranHeader tranHeader) {
    tranHeader = createTransaction(tranHeader);
    verifyTransaction(tranHeader);
  }
}
