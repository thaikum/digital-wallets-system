package com.mfs.walletservice.wallet.wallet;

import com.mfs.walletservice.data.TestData;
import com.mfs.walletservice.exceptions.NotFoundException;
import com.mfs.walletservice.transactions.tranHeader.TranHeader;
import com.mfs.walletservice.transactions.tranHeader.TranHeaderService;
import com.mfs.walletservice.wallet.DTO.TransferFundsDto;
import com.mfs.walletservice.wallet.WALLET_TYPE;
import com.mfs.walletservice.wallet.Wallet;
import com.mfs.walletservice.wallet.WalletRepository;
import com.mfs.walletservice.wallet.WalletService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    @InjectMocks
    private WalletService walletService;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private TranHeaderService tranHeaderService;

    @Test
    void testTransact_HappyPath_ShouldReturnCustomerWallet() {
        Wallet cashWallet = TestData.getWallet();
        Wallet customerWallet = TestData.getWallet();
        customerWallet.setWalletType(WALLET_TYPE.CUSTOMER);
        cashWallet.setWalletType(WALLET_TYPE.OFFICE);

        when(walletRepository.findById(1L)).thenReturn(Optional.of(customerWallet));
        when(walletRepository.findByWalletName("CASH")).thenReturn(Optional.of(cashWallet));
        doNothing().when(tranHeaderService).createAndVerifyTransaction(any(TranHeader.class));

        Wallet returned = walletService.transact(1, 100, false);
        assertEquals(WALLET_TYPE.CUSTOMER, returned.getWalletType());
    }

    @Test
    void testGetBalance_WhenAccountDoesNotExist_ShouldThrowException() {
        when(walletRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrowsExactly(NotFoundException.class, () -> walletService.getBalance(1L));
    }

    @Test
    void testGetBalance_HappyPath_ShouldReturnBalance() {
        Wallet wallet = TestData.getWallet();
        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        double returnedBalance = walletService.getBalance(1L);
        assertEquals(wallet.getBalance(), returnedBalance);
    }

    @Test
    void testCreateCashWallet_whenCashAccountExist_ShouldNotCallSave() {
        when(walletRepository.findByWalletName("CASH")).thenReturn(Optional.of(TestData.getWallet()));
        walletService.createCashWallet(walletRepository);
        verify(walletRepository, never()).save(any());
    }

    @Test
    void testCreateCashWallet_whenCashAccountExist_ShouldCallSave() {
        when(walletRepository.findByWalletName("CASH")).thenReturn(Optional.empty());
        when(walletRepository.save(argThat(arg -> arg.getWalletName().equals("CASH")))).thenReturn(TestData.getWallet());
        walletService.createCashWallet(walletRepository);
        verify(walletRepository).save(any());
    }

    @Test
    void testCreateWallet_happyPath_shouldCallSave() {
        Wallet wallet = TestData.getWallet();
        walletService.createWallet(wallet);
        verify(walletRepository).save(wallet);
    }

    @Test
    void testTransferFunds_whenFromWalletIsNotFound_shouldThrowException(){
        TransferFundsDto transferFundsDto = TestData.getTransferFundDto();
        when(walletRepository.findById(transferFundsDto.fromWalletId())).thenReturn(Optional.empty());
        assertThrowsExactly(NotFoundException.class, () -> walletService.transferFunds(transferFundsDto));
    }

    @Test
    void testTransferFunds_whenToWalletIsNotFound_shouldThrowException(){
        TransferFundsDto transferFundsDto = TestData.getTransferFundDto();
        when(walletRepository.findById(transferFundsDto.fromWalletId())).thenReturn(Optional.of(TestData.getWallet()));
        when(walletRepository.findById(transferFundsDto.toWalletId())).thenReturn(Optional.empty());
        assertThrowsExactly(NotFoundException.class, () -> walletService.transferFunds(transferFundsDto));
    }

    @Test
    void testTransferFunds_happyPath_shouldCallCreateAndVerifyTransaction(){
        TransferFundsDto transferFundsDto = TestData.getTransferFundDto();
        when(walletRepository.findById(transferFundsDto.fromWalletId())).thenReturn(Optional.of(TestData.getWallet()));
        when(walletRepository.findById(transferFundsDto.toWalletId())).thenReturn(Optional.of(TestData.getWallet()));
        walletService.transferFunds(transferFundsDto);
        verify(tranHeaderService).createAndVerifyTransaction(any(TranHeader.class));
    }
}
