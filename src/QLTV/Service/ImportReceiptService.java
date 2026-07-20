package QLTV.Service;

import QLTV.DAO.BookDAO;
import QLTV.DAO.ImportReceiptDAO;
import QLTV.DTO.ImportDetailDTO;
import QLTV.DTO.ImportReceiptDTO;
import QLTV.Model.Book;
import QLTV.Model.ImportDetail;
import QLTV.Model.ImportReceipt;
import QLTV.Util.DataValidator;
import QLTV.Util.ImageUtil;

import java.io.File;
import java.util.List;

public class ImportReceiptService {

    private ImportReceiptDAO importDAO;

    public ImportReceiptService() {
        this.importDAO = new ImportReceiptDAO();
    }

    public List<ImportReceiptDTO> getImportReceiptsByPage(String keyword, int pageNumber, int rowsPerPage) {
        return importDAO.selectByPage(keyword, pageNumber, rowsPerPage);
    }

    public List<ImportDetailDTO> getImportDetails(String receiptId) {
        return importDAO.getDetailsByReceiptId(receiptId);
    }

    public int getTotalPages(String keyword, int rowsPerPage) {
        int totalRows = importDAO.getTotalRows(keyword);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }

    public String generateReceiptId() throws Exception {
        int nextId = importDAO.getNextReceiptNumber();
        if (nextId <= 0) {
            throw new Exception("Không thể tạo mã phiếu nhập!");
        }
        return "IR" + nextId;
    }

    public void validateNewBookForImport(String bookId, String title, String author, String publishYearStr, int quantity) throws Exception {
        if (!DataValidator.isValidImportQuantity(quantity)) {
            throw new Exception("Số lượng nhập phải lớn hơn 0!");
        }
        if (DataValidator.isEmpty(bookId) || DataValidator.isEmpty(title) || DataValidator.isEmpty(author)) {
            throw new Exception("Vui lòng nhập đầy đủ thông tin bắt buộc!");
        }
        if (!DataValidator.isValidCode(bookId)) {
            throw new Exception("Mã sách chỉ được chứa chữ và số!");
        }
        if (!DataValidator.isValidName(title)) {
            throw new Exception("Định dạng tên sách không hợp lệ!");
        }
        
        if (!DataValidator.isValidName(author)) {
            throw new Exception("Định dạng tên tác giả không hợp lệ!");
        }
        if (!DataValidator.isEmpty(publishYearStr)) {
            if (!DataValidator.isValidPublicationYear(publishYearStr)) {
                throw new Exception("Năm xuất bản phải từ năm 1900 đến hiện tại!");
            }
        }
        BookDAO bookDAO = new BookDAO();
        if (bookDAO.isDuplicateId(bookId)) {
            throw new Exception("Mã sách đã tồn tại! Vui lòng chọn chế độ sách sẵn có.");
        }
    }

    public void createImportReceipt(ImportReceipt receipt, List<ImportDetail> details, List<Book> newBooks) throws Exception {
        if (DataValidator.isEmpty(receipt.getReceiptId())) {
            throw new Exception("Mã phiếu nhập không được để trống!");
        }
        if (!DataValidator.isValidCode(receipt.getReceiptId())) {
            throw new Exception("Mã phiếu nhập không được chứa ký tự đặc biệt hoặc khoảng trắng!");
        }
        if (importDAO.isDuplicateId(receipt.getReceiptId())) {
            throw new Exception("Mã phiếu nhập đã tồn tại!");
        }
        if (details == null || details.isEmpty()) {
            throw new Exception("Phiếu nhập phải có ít nhất 1 mặt hàng sách!");
        }

        if (newBooks != null && !newBooks.isEmpty()) {
            for (Book b : newBooks) {
                String path = b.getBookImage();
                if (path != null && !path.isEmpty()) {
                    String newPath = ImageUtil.saveImage(new File(path));
                    b.setBookImage(newPath != null ? newPath : "");
                }
            }
        }

        if (!importDAO.createImportTransaction(receipt, details, newBooks)) {
            throw new Exception("Có lỗi cơ sở dữ liệu khi lưu phiếu nhập!");
        }
    }

    public void validateExistingBookForImport(int quantity) throws Exception {
        if (!DataValidator.isValidImportQuantity(quantity)) {
            throw new Exception("Số lượng nhập phải lớn hơn 0!");
        }
    }
}