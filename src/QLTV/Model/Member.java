package QLTV.Model;

import QLTV.Constant.MemberStatusEnum;

public class Member {

    private String memberId;        //mahv
    private String fullName;        // tenhv
    private String gender;          // gioitinh
    private int age;                // tuoi
    private String address;         // diachi
    private String phone;           // sdt
    private MemberStatusEnum status;             // trangthai

    public Member() {
    }

    public Member(String memberId, String fullName, String gender, int age, String address, String phone, MemberStatusEnum status) {
        this.memberId = memberId;
        this.fullName = fullName;
        this.gender = gender;
        this.age = age;
        this.address = address;
        this.phone = phone;
        this.status = status;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public MemberStatusEnum getStatus() {
        return status;
    }

    public void setStatus(MemberStatusEnum status) {
        this.status = status;
    }
}
