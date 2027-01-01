package s0001.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import s0001.model.User;
import s0001.utils.JDBCUtils;

import java.math.BigInteger;
import java.sql.SQLException;
import java.util.List;

public class UserDao extends BaseDao<User> {
    //private final QueryRunner queryRunner = new QueryRunner(JDBCUtils.getDataSource());

    public UserDao() {
        super(User.class);
    }
    /**
     * 根据用户名查询用户,注册时使用，防止重名
     */
    public User getByUsername(String username) {
        String sql = "select id, username, role, name, phone, avatar, createTime from user where username=?";
        return queryOne(sql, username);
    }

    /**
     * 查询全部用户
     */
    public List<User> list() {

        String sql = "select id, username, role, name, phone, avatar, createTime from user order by id";
        return queryList(sql);
    }

    /**
     * 根据id查询
     */
    public User getById(Integer id) {
        String sql = "select id, username, role, name, phone, avatar, createTime from user where id=?";
        return queryOne(sql, id);
    }

    /**
     * 查询用户总记录数
     */
    public int count() {
        String sql = "select count(*) from user";
        return queryCount(sql);
    }

    /**
     * 分页查询全部用户
     * @param pageNo 当前页码
     * @param pageSize 每页条数
     * @return 分页数据集合
     */
    public List<User> listPage(int pageNo, int pageSize) {
        int offset = (pageNo - 1) * pageSize;
        String sql = "select id, username, role, name, phone, avatar, createTime from user order by id limit ?, ?";
        return queryList(sql, offset, pageSize);
    }

    /**
     * 根据账号+密码联合查询
     */
    public User getByUsernameAndPassword(String username) {
        String sql = "select id, username, password, role, name, avatar from user where username=?";
        return queryOne(sql, username);
    }

    /**
     * 新增用户
     */
    public int insert(User user) {
        String sql = "insert into user(username, password, name, phone, avatar, createTime) values(?, ?, ?, ?, ?, ?)";
        int id = insertAndGetId(sql, user.getUsername(), user.getPassword(), user.getName(),
                user.getPhone(), user.getAvatar(), user.getCreateTime());
        user.setId(id);
        return id;
    }

    /**
     * 修改基础信息：账号、姓名、手机号，不处理密码
     */
    public int update(User user) {
        String sql = "update user set username=?, name=?, phone=? where id=?";
        return executeUpdate(sql, user.getUsername(), user.getName(), user.getPhone(), user.getId());
    }

    /**
     * 仅更新密码
     */
    public int updatePassword(Integer id, String newPwd) {
        String sql = "update user set password=? where id=?";
        return executeUpdate(sql, newPwd, id);
    }

    /**
     * 仅更新密码，要求提供旧密码
     */
    public int updatePassword(Integer id, String newPwd, String oldPwd) {
        String sql = "update user set password=? where id=? and cast(password as binary)=cast(? as binary)";
        return executeUpdate(sql, newPwd, id, oldPwd);
    }

    /**
     * 删除用户
     */
    public int delete(Integer id) {
        return executeUpdate("delete from user where id=?", id);
    }
}