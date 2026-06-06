package QLTV.Controller;

import QLTV.Model.Book;
import QLTV.Service.BookService;
import QLTV.view.FrmSelectBook;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class SelectBookController {

    private FrmSelectBook view;
    private BookService bookService;

    private int currentPage = 1;
    private final int rowsPerPage = 10;
    private int totalPages = 1;
    private String currentKeyword = "";

    public SelectBookController(FrmSelectBook view) {
        this.view = view;
        this.bookService = new BookService();
        initEvents();
        loadData();
    }

    private void initEvents() {
        view.getBtnTim().addActionListener(e -> {
            currentKeyword = view.getKeyword();
            currentPage = 1;
            loadData();
        });

        view.getBtnTruoc().addActionListener(e -> {
            if (currentPage > 1) { currentPage--; loadData(); }
        });

        view.getBtnSau().addActionListener(e -> {
            if (currentPage < totalPages) { currentPage++; loadData(); }
        });

        view.getBtnChon().addActionListener(e -> view.confirmSelection());
        view.getBtnHuy().addActionListener(e -> view.dispose());

        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) view.confirmSelection();
            }
        });
    }

    private void loadData() {
        try {
            totalPages = bookService.getTotalActivePages(currentKeyword, rowsPerPage);
            if (totalPages == 0) totalPages = 1;
            if (currentPage > totalPages) currentPage = totalPages;
            
            view.updatePaginationLabel(currentPage, totalPages);

            List<Book> list = bookService.getActiveBooksByPage(currentKeyword, currentPage, rowsPerPage);
            view.showTableData(list);
            
        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }
}