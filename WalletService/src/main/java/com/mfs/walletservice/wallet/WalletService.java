package com.mfs.walletservice.wallet;

import com.mfs.walletservice.exceptions.InvalidTransactionException;
import com.mfs.walletservice.exceptions.NotFoundException;
import com.mfs.walletservice.transactions.partTran.PartTran;
import com.mfs.walletservice.transactions.tranHeader.TranHeader;
import com.mfs.walletservice.transactions.tranHeader.TranHeaderService;
import com.mfs.walletservice.wallet.DTO.TransferFundsDto;
import java.util.List;
import java.util.Objects;
import javax.lang.model.type.NullType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletService {
  private final WalletRepository walletRepository;
  private final TranHeaderService tranHeaderService;
  
  public List<Wallet> getAllWallets() {
      return walletRepository.findAll();
  }

  public Wallet transact(long walletId, double amount, boolean isATopUp) throws NotFoundException {
    Wallet customerWallet =
        walletRepository
            .findById(walletId)
            .orElseThrow(() -> new NotFoundException("Wallet not found"));
    Wallet cashWallet =
        walletRepository
            .findByWalletName("CASH")
            .orElseThrow(() -> new NotFoundException("Cash wallet not found"));

    if (!isATopUp && customerWallet.getBalance() < amount) {
      throw new InvalidTransactionException("Not enough balance to perform the withdrawal!");
    }

    PartTran partTran1 =
        PartTran.builder()
            .amount(amount)
            .tranType(isATopUp ? 'D' : 'C')
            .wallet(customerWallet)
            .build();
    PartTran partTran2 =
        PartTran.builder().amount(amount).tranType(isATopUp ? 'C' : 'D').wallet(cashWallet).build();
    TranHeader tranHeader = TranHeader.builder().partTrans(List.of(partTran1, partTran2)).build();
    tranHeaderService.createAndVerifyTransaction(tranHeader);
    return customerWallet;
  }

  public double getBalance(long walletId) throws NotFoundException {
    return walletRepository
        .findById(walletId)
        .orElseThrow(() -> new NotFoundException("Wallet not found"))
        .getBalance();
  }

  @Bean
  public NullType createCashWallet(WalletRepository walletRepository) {
    if (walletRepository.findByWalletName("CASH").isEmpty()) {
      Wallet wallet =
          Wallet.builder().balance(0.0).walletType(WALLET_TYPE.OFFICE).walletName("CASH").build();
      walletRepository.save(wallet);
      return null;
    }
    return null;
  }

  public Wallet createWallet(Wallet wallet) {
    wallet.setBalance(Objects.requireNonNullElse(wallet.getBalance(), 0D));
    wallet.setWalletType(Objects.requireNonNullElse(wallet.getWalletType(), WALLET_TYPE.CUSTOMER));
    return walletRepository.save(wallet);
  }

  public void transferFunds(TransferFundsDto fundsDto) {
    Wallet fromWallet =
        walletRepository
            .findById(fundsDto.fromWalletId())
            .orElseThrow(() -> new NotFoundException("From wallet not found"));

    Wallet toWallet =
        walletRepository
            .findById(fundsDto.toWalletId())
            .orElseThrow(() -> new NotFoundException("To wallet not found"));

    PartTran partTran1 =
        PartTran.builder().amount(fundsDto.amount()).tranType('C').wallet(fromWallet).build();

    PartTran partTran2 =
        PartTran.builder().amount(fundsDto.amount()).tranType('D').wallet(toWallet).build();

    TranHeader tranHeader = TranHeader.builder().partTrans(List.of(partTran1, partTran2)).build();
    tranHeaderService.createAndVerifyTransaction(tranHeader);
  }
}
