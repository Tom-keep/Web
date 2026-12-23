package s0001.service;

import s0001.dao.UserDao;
import s0001.exception.BizRuntimeException;
import s0001.model.Page;
import s0001.model.User;
import s0001.utils.Code;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 1. 仅处理依赖数据库数据的业务规则校验
 * 2. 数据格式校验统一由控制器负责（调FormCheckUtil）
 * 3. 无复杂业务时校验方法仅占位
 * 4. 检测到违背业务规则，外抛业务运行时异常
 * 5. 不捕获DAO抛出的运行时异常，统一冒泡到控制器处理
 */
public class UserService {
    private final UserDao userDao = new UserDao();

    /**
     * 登录专用：认证逻辑
     */
//    public User login(String username, String password) {
//
//    }

    // ==================== 新增用户校验 ====================
//    private List<String> insertCheck(User user) {
//
//    }


    /**
     * 新增用户（前台注册/后台新增账号共用底层）
     * @return 新增自增主键id
     */
//    public int insert(User user) {
//
//    }

    // ==================== 修改用户基础信息校验 ====================
//    private List<String> updateCheck(User user) {
//
//    }

    /**
     * 修改用户基础信息（不含密码）
     * @return 数据库受影响行数
     */
//    public int update(User user) {
//
//    }

    // ==================== 修改密码 ====================
    /**
     * 重置/修改密码公共底层
     * @param targetUserId 要修改密码的用户id
     * @param newPwd 加密后的新密码（加密逻辑建议放Service统一处理）
     * @return 受影响行数
     */
//    public int updatePassword(Integer targetUserId, String newPwd) {
//
//    }

    // ==================== 删除 ====================
//    public int delete(Integer id) {
//
//    }

    // ==================== 查询列表 ====================
//    public List<User> list() {
//
//    }

    // ==================== 根据id单查 ====================
//    public User getById(Integer id) {
//
//    }

    // ==================== 分页查询用户 ====================
//    public Page<User> listPage(int pageNo, int pageSize){
//
//    }
}