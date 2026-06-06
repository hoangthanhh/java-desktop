package QLTV.Model;

import java.time.LocalDate;

public class ImportReceipt {

    private String receiptId;           //ma_pn
    private LocalDate importDate;       // tgnhap
    private int accountId;              // idtk

    public ImportReceipt() {
    }

    public ImportReceipt(String receiptId, LocalDate importDate, int accountId) {
        this.receiptId = receiptId;
        this.importDate = importDate;
        this.accountId = accountId;
    }

    public String getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(String receiptId) {
        this.receiptId = receiptId;
    }

    public LocalDate getImportDate() {
        return importDate;
    }

    public void setImportDate(LocalDate importDate) {
        this.importDate = importDate;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }
}
