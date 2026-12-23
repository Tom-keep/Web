package s0001.model;

import java.util.Date;

public class User {
    // 用户id
    private Integer id;

    // 账号名：非空、以英文字母开头，仅允许字母、数字;数据库中要求唯一
    private String username;

    // 密码：非空、至少6位，仅允许字母和数字
    private String password;

    // 角色：admin、user
    private String role;

    // 姓名
    private String name;

    // 电话：13-19打头11位数字
    private String phone;

    // 头像字段：存储图片访问路径/文件名
    private String avatar;

    // 账号创建时间：系统自动填入
    private Date createTime;

    // 无参构造
    public User() {
    }

    // getter & setter
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", avatar='" + avatar + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}