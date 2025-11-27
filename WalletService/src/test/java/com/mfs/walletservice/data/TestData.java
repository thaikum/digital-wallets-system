package com.mfs.walletservice.data;

import com.mfs.walletservice.transactions.partTran.PartTran;
import com.mfs.walletservice.transactions.tranHeader.TranHeader;
import com.mfs.walletservice.wallet.DTO.TransferFundsDto;
import com.mfs.walletservice.wallet.WALLET_TYPE;
import com.mfs.walletservice.wallet.Wallet;

import java.util.List;

public class TestData {

    public static Wallet getWallet() {
        return Wallet.builder()
                .walletName("customer")
                .walletType(WALLET_TYPE.CUSTOMER)
                .balance(100.0)
                .build();
    }

    public static PartTran getPartTran() {
        return PartTran.builder()
                .tranType('C')
                .amount(100.0)
                .wallet(getWallet())
                .build();
    }

    public static TranHeader getTranHeader(){
        TranHeader tranHeader = TranHeader.builder().build();
        PartTran partTran1 = getPartTran();
        PartTran partTran2 = getPartTran();
        Wallet wallet = getWallet();
        wallet.setWalletType(WALLET_TYPE.OFFICE);
        wallet.setWalletName("CASH");
        partTran2.setWallet(wallet);
        partTran2.setTranType('D');
        tranHeader.setPartTrans(List.of(partTran1, partTran2));
        return tranHeader;
    }

    public static TransferFundsDto getTransferFundDto(){
        return new TransferFundsDto(1L, 2L, 100.0);
    }
}
