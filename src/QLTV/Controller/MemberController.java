package QLTV.Controller;

import QLTV.Model.Member;
import QLTV.Service.MemberService;
import QLTV.Util.DataValidator;
import QLTV.Constant.MemberStatusEnum; // Thêm import Enum
import QLTV.view.FrmMember;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MemberController {

    private FrmMember view;
    private MemberService memberService;

    private int currentPage = 1;
    private final int rowsPerPage = 10;
    private int totalPages = 1;
    private String currentKeyword = "";

    public MemberController(FrmMember view) {
        this.view = view;
        this.memberService = new MemberService();

        initEvents();
        loadTableData();
    }

    private void initEvents() {
        view.getBtnThem().addActionListener(e -> handleAdd());
        view.getBtnSua().addActionListener(e -> handleUpdate());
        view.getBtnXoa().addActionListener(e -> handleDelete());
        view.getBtnReset().addActionListener(e -> handleReset());

        view.getBtnTim().addActionListener(e -> handleSearch());
        view.getBtnTrangTruoc().addActionListener(e -> handlePrevPage());
        view.getBtnTrangSau().addActionListener(e -> handleNextPage());

        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int row = view.getSelectedRow();
                    if (row >= 0) {
                        view.fillForm(row);
                    }
                }
            }
        });
    }

    private void loadTableData() {
        try {
            totalPages = memberService.getTotalPages(currentKeyword, rowsPerPage);
            if (totalPages == 0) {
                totalPages = 1;
            }
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            view.updatePaginationLabel(currentPage, totalPages);

            List<Member> listMember = memberService.getMembersByPage(currentKeyword, currentPage, rowsPerPage);
            view.showTableData(listMember, currentPage, rowsPerPage);
        } catch (Exception ex) {
            view.showErrorMessage("Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private Member getMemberFromForm() throws Exception {
        Member member = new Member();
        member.setMemberId(view.getMaHV());
        member.setFullName(view.getTenHV());
        member.setGender(view.getGioiTinh());
        member.setAddress(view.getDiaChi());
        member.setPhone(view.getSDT());
        
        // Chuyển đổi số nguyên từ View thành Enum
        member.setStatus(MemberStatusEnum.fromValue(view.getTrangThai()));

        String ageStr = view.getTuoiStr();
        if (!DataValidator.isEmpty(ageStr)) {
            if (!DataValidator.isInteger(ageStr)) {
                throw new Exception("Tuổi phải là số nguyên!");
            }
            member.setAge(Integer.parseInt(ageStr));
        } else {
            member.setAge(0);
        }
        return member;
    }

    private void handleAdd() {
        try {
            Member member = getMemberFromForm();
            memberService.addMember(member);
            view.showMessage("Thêm Hội viên thành công!");
            handleReset();
            loadTableData();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleUpdate() {
        String selectedMemberId = view.getSelectedMemberId();
        if (selectedMemberId == null) {
            view.showErrorMessage("Vui lòng chọn một Hội viên trên bảng để cập nhật!");
            return;
        }
        try {
            Member member = getMemberFromForm();
            member.setMemberId(selectedMemberId);
            memberService.updateMember(member);
            view.showMessage("Cập nhật Hội viên thành công!");
            handleReset();
            loadTableData();
        } catch (Exception ex) {
            view.showErrorMessage(ex.getMessage());
        }
    }

    private void handleDelete() {
        String selectedMemberId = view.getSelectedMemberId();
        if (selectedMemberId == null) {
            view.showErrorMessage("Vui lòng chọn Hội viên để khóa thao tác!");
            return;
        }
        if (view.showConfirmDialog("Xác nhận khóa Hội viên này?", "Khóa hội viên") == 0) {
            try {
                memberService.deleteMember(selectedMemberId);
                view.showMessage("Khóa Hội viên thành công!");
                handleReset();
                loadTableData();
            } catch (Exception ex) {
                view.showErrorMessage(ex.getMessage());
            }
        }
    }

    private void handleReset() {
        view.clearForm();
    }

    private void handleSearch() {
        currentKeyword = view.getKeyword();
        currentPage = 1;
        loadTableData();
    }

    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            loadTableData();
        }
    }

    private void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            loadTableData();
        }
    }
}