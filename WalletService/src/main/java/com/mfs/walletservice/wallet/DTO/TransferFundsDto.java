package com.mfs.walletservice.wallet.DTO;

public record TransferFundsDto(Long fromWalletId, Long toWalletId, double amount){}
