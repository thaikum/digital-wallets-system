package com.mfs.walletservice.wallet;

import com.mfs.walletservice.responses.GenericResponse;
import com.mfs.walletservice.wallet.DTO.TransferFundsDto;
import com.mfs.walletservice.wallet.DTO.UpdateBalanceDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletController {
  private final WalletService walletService;

  @PostMapping("{id}/deposit")
  public ResponseEntity<?> deposit(@PathVariable("id") long id, @RequestBody UpdateBalanceDto dto) {
    Wallet wallet = walletService.transact(id, dto.amount(), true);
    return ResponseEntity.ok(new GenericResponse(wallet, "Transaction successful"));
  }

  @PostMapping("{id}/withdraw")
  public ResponseEntity<?> withdraw(
      @PathVariable("id") long id, @RequestBody UpdateBalanceDto dto) {
    Wallet wallet = walletService.transact(id, dto.amount(), false);
    return ResponseEntity.ok(new GenericResponse(wallet, "Transaction successful"));
  }

  @GetMapping("{id}/balance")
  public ResponseEntity<?> getBalance(@PathVariable("id") long id) {
    return ResponseEntity.ok(new GenericResponse(walletService.getBalance(id)));
  }

  @PostMapping
  public ResponseEntity<?> createCashWallet(@Valid @RequestBody Wallet wallet) {
    wallet = walletService.createWallet(wallet);
    return ResponseEntity.ok(new GenericResponse(wallet, "Wallet created successfully"));
  }

  @PostMapping("transfer")
  public ResponseEntity<?> transferFunds(TransferFundsDto transferFundsDto) {
    walletService.transferFunds(transferFundsDto);
    return ResponseEntity.ok(new GenericResponse("Funds transferred successfully"));
  }

  @GetMapping
  public ResponseEntity<?> getAllWallets() {
    return ResponseEntity.ok(new GenericResponse(walletService.getAllWallets()));
  }
}
