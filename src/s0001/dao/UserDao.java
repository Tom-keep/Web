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

public class UserDao {
    private final QueryRunner queryRunner = new QueryRunner(JDBCUtils.getDataSource());

    /**
     * 根据用户名查询用户,注册时使用，防止重名
     */
    public User getByUsername(String username) {
        try {
            String sql = "select id, username, role, name, phone, avatar, createTime from user where username=?";
            return queryRunner.query(sql, new BeanHandler<>(User.class), username);
        } catch (SQLException e) {
            throw new RuntimeException("按账号查询用户失败", e);
        }
    }

    /**
     * 查询全部用户
     */
    public List<User> list() {
        try {
            String sql = "select id, username, role, name, phone, avatar, createTime from user order by id";
            return queryRunner.query(sql, new BeanListHandler<>(User.class));
        } catch (SQLException e) {
            throw new RuntimeException("查询用户列表失败", e);
        }
    }

    /**
     * 根据id查询
     */
    public User getById(Integer id) {
        try {
            String sql = "select id, username, role, name, phone, avatar, createTime from user where id=?";
            return queryRunner.query(sql, new BeanHandler<>(User.class), id);
        } catch (SQLException e) {
            throw new RuntimeException("按编号查询用户失败", e);
        }
    }

    /**
     * 查询用户总记录数
     */
    public int count() {
        try {
            String sql = "select count(*) from user";
            Long total = queryRunner.query(sql, new ScalarHandler<Long>());
            return total == null ? 0 : total.intValue();
        } catch (SQLException e) {
            throw new RuntimeException("统计用户总数失败", e);
        }
    }

    /**
     * 分页查询全部用户
     * @param pageNo 当前页码
     * @param pageSize 每页条数
     * @return 分页数据集合
     */
    public List<User> listPage(int pageNo, int pageSize) {
        try {
            int offset = (pageNo - 1) * pageSize;
            String sql = "select id, username, role, name, phone, avatar, createTime from user order by id limit ?, ?";
            return queryRunner.query(sql, new BeanListHandler<>(User.class), offset, pageSize);
        } catch (SQLException e) {
            throw new RuntimeException("分页查询用户失败", e);
        }
    }

    /**
     * 根据账号+密码联合查询
     */
    public User getByUsernameAndPassword(String username, String password) {
        try {
            String sql = "select * from user where username=? and password=?";
            return queryRunner.query(sql, new BeanHandler<>(User.class),
                    username, password);
        } catch (SQLException e) {
            throw new RuntimeException("账号密码查询异常", e);
        }
    }

    /**
     * 新增用户
     */
    public int insert(User user) {
        try {
            String sql = "insert into user(username,password,name,phone,avatar,createTime) "
                    + "values(?,?,?,?,?,?)";

            BigInteger autoId = queryRunner.insert(
                    sql, new ScalarHandler<BigInteger>(),
                    user.getUsername(),
                    user.getPassword(),
                    user.getName(),
                    user.getPhone(),
                    user.getAvatar(),
                    user.getCreateTime()
            );

            int id = autoId.intValue();
            user.setId(id);
            return id;
        } catch (SQLException e) {
            throw new RuntimeException("新增用户失败", e);
        }
    }

    /**
     * 修改基础信息：账号、姓名、手机号，不处理密码
     */
    public int update(User user) {
        try {
            String sql = "update user set username=?,name=?,phone=? where id=?";

            return queryRunner.update(sql,
                    user.getUsername(),
                    user.getName(),
                    user.getPhone(),
                    user.getId());
        } catch (SQLException e) {
            throw new RuntimeException("修改用户信息失败", e);
        }
    }

    /**
     * 仅更新密码
     */
    public int updatePassword(Integer id, String newPwd) {
        try {
            String sql = "update user set password=? where id=?";

            return queryRunner.update(sql, newPwd, id);
        } catch (SQLException e) {
            throw new RuntimeException("重置密码失败", e);
        }
    }

    /**
     * 仅更新密码，要求提供旧密码
     */
    public int updatePassword(Integer id, String newPwd, String oldPwd) {
        try {
            String sql = "update user set password=? where id=? "
                    + "and cast(password as binary)=cast(? as binary)";

            return queryRunner.update(sql, newPwd, id, oldPwd);
        } catch (SQLException e) {
            throw new RuntimeException("修改密码失败", e);
        }
    }

    /**
     * 删除用户
     */
    public int delete(Integer id) {
        try {
            String sql = "delete from user where id=?";

            return queryRunner.update(sql, id);
        } catch (SQLException e) {
            throw new RuntimeException("删除用户失败", e);
        }
    }
}