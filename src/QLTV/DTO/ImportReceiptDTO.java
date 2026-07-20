package QLTV.DTO;

import java.time.LocalDate;

public class ImportReceiptDTO {
    private String receiptId;
    private LocalDate importDate;
    private int accountId;
    private String creatorName;
    private int totalQuantity;

    public ImportReceiptDTO(String receiptId, LocalDate importDate, int accountId, String creatorName, int totalQuantity) {
        this.receiptId = receiptId;
        this.importDate = importDate;
        this.accountId = accountId;
        this.creatorName = creatorName;
        this.totalQuantity = totalQuantity;
    }

    public String getReceiptId() { return receiptId; }
    public LocalDate getImportDate() { return importDate; }
    public int getAccountId() { return accountId; }
    public String getCreatorName() { return creatorName; }
    public int getTotalQuantity() { return totalQuantity; }
}