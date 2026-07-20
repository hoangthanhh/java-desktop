package QLTV.Service;

import QLTV.DAO.MemberDAO;
import QLTV.Model.Member;
import QLTV.Constant.MemberStatusEnum;
import QLTV.Util.DataValidator;
import java.util.List;

public class MemberService {

    private MemberDAO memberDAO;

    public MemberService() {
        this.memberDAO = new MemberDAO();
    }

    public List<Member> getMembersByPage(String keyword, int pageNumber, int rowsPerPage) {
        return memberDAO.selectByPage(keyword, pageNumber, rowsPerPage);
    }

    public List<Member> getAllForCombo() {
        return memberDAO.getAllForCombo();
    }

    public int getTotalPages(String keyword, int rowsPerPage) {
        int totalRows = memberDAO.getTotalRows(keyword);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }
    
    public List<Member> getActiveMembersByPage(String keyword, int pageNumber, int rowsPerPage) {
        return memberDAO.selectActiveByPage(keyword, pageNumber, rowsPerPage);
    }

    public int getTotalActivePages(String keyword, int rowsPerPage) {
        int totalRows = memberDAO.getTotalActiveRows(keyword);
        return (int) Math.ceil((double) totalRows / rowsPerPage);
    }

    public void addMember(Member member) throws Exception {
        validateMemberData(member);

        if (memberDAO.isDuplicateId(member.getMemberId())) {
            throw new Exception("Mã hội viên này đã tồn tại trong hệ thống!");
        }
        
        if (member.getStatus() == MemberStatusEnum.INACTIVE) {
            throw new Exception("Chỉ được phép thêm mới hội viên ở trạng thái Active!");
        }

        if (!memberDAO.insert(member)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi thêm hội viên!");
        }
    }

    public void updateMember(Member member) throws Exception {
        validateMemberData(member);
        
        if (member.getStatus() == MemberStatusEnum.INACTIVE) {
            if (memberDAO.isMemberCurrentlyBorrowed(member.getMemberId())) {
                throw new Exception("Không thể khóa hội viên này vì đang mượn sách chưa trả!");
            }
        }

        if (!memberDAO.update(member)) {
            throw new Exception("Lỗi cơ sở dữ liệu khi cập nhật hội viên!");
        }
    }

    public void deleteMember(String memberId) throws Exception {
        Member targetMember = memberDAO.selectById(memberId);
        
        if (targetMember != null) {
            if (targetMember.getStatus() == MemberStatusEnum.INACTIVE) {
                throw new Exception("Hội viên này đã bị khóa từ trước!");
            }
        }
        
        if (memberDAO.isMemberCurrentlyBorrowed(memberId)) {
            throw new Exception("Không thể khóa hội viên này vì đang mượn sách chưa trả!");
        }
        
        if (!memberDAO.delete(memberId)) {
            throw new Exception("Lỗi khi khóa hội viên!");
        }
    }

    private void validateMemberData(Member member) throws Exception {
        if (DataValidator.isEmpty(member.getMemberId()) || DataValidator.isEmpty(member.getFullName()) || DataValidator.isEmpty(member.getPhone())) {
            throw new Exception("Vui lòng nhập đầy đủ thông tin bắt buộc!");
        }

        if (!DataValidator.isValidCode(member.getMemberId())) {
            throw new Exception("Mã hội viên chỉ được chứa chữ và số, không có khoảng trắng!");
        }
        
        if (!DataValidator.isValidName(member.getFullName())) {
            throw new Exception("Định dạng tên hội viên không hợp lệ!");
        }
        

        if (member.getAge() != 0) {
            if (!DataValidator.isValidAge(String.valueOf(member.getAge()))) {
                throw new Exception("Tuổi hội viên phải nằm trong khoảng từ 10 đến 65!");
            }
        }

        if (!DataValidator.isEmpty(member.getPhone())) {
            if (!DataValidator.isValidPhone(member.getPhone())) {
                throw new Exception("Định dạng số điện thoại không hợp lệ!");
            }

            if (memberDAO.isDuplicateSdt(member.getPhone(), member.getMemberId())) {
                throw new Exception("Số điện thoại này đã được đăng ký cho hội viên khác!");
            }
        }
    }
}