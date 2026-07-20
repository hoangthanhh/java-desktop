package QLTV.Model;

import QLTV.Constant.AccountStatusEnum;
import QLTV.Constant.RoleEnum;

public class Account {

    private int accountId;          // idtk
    private String fullName;        // tennd
    private String username;        // tendn
    private String password;        // mk
    private String email;
    private int age;                // tuoi
    private String gender;          // gioitinh
    private String address;         // diachi
    private String phone;           // sdt
    private RoleEnum role;          // role
    private AccountStatusEnum status;

    public Account() {
    }

    public Account(int accountId, String fullName, String username, String password, String email, int age, String gender, String address, String phone, RoleEnum role, AccountStatusEnum status) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.email = email;
        this.age = age;
        this.gender = gender;
        this.address = address;
        this.phone = phone;
        this.role = role;
        this.status = status;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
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

    // SỬA GETTER/SETTER CHO ROLE
    public RoleEnum getRole() {
        return role;
    }

    public void setRole(RoleEnum role) {
        this.role = role;
    }

    public AccountStatusEnum getStatus() {
        return status;
    }

    public void setStatus(AccountStatusEnum status) {
        this.status = status;
    }
}
