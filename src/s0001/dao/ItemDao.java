package s0001.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import s0001.model.Item;
import s0001.utils.JDBCUtils;

import java.math.BigInteger;
import java.sql.SQLException;
import java.util.List;

/**
 * 商品数据访问DAO层
 * 改造说明：捕获SQLException并包装为RuntimeException运行时异常抛出
 * 1. QueryRunner构造注入全局C3P0数据源，底层自动管理连接获取与归还，无需手动操作Connection
 * 2. 直接传入java.util.Date实体日期，新版MySQL驱动自动兼容转换，无需手动转java.sql.Date
 * 3. insert新增使用ScalarHandler<BigInteger>获取数据库自增主键ID
 * 4. 支持全量查询、单条查询、新增、修改、删除、分页列表、总条数统计
 * 5. 所有方法添加完整JavaDoc注释
 * 6. 不再抛出受检SQLException，统一捕获封装运行时异常，上层Service无需声明throws
 */
public class ItemDao {
    // 全局QueryRunner，传入C3P0数据源，自动管理连接资源
    private final QueryRunner queryRunner = new QueryRunner(JDBCUtils.getDataSource());

    /**
     * 查询全部商品数据
     *
     * @return List<Item> 商品实体集合，无数据返回空集合
     */
    public List<Item> list() {
        try {
            String sql = "select * from item";
            return queryRunner.query(sql, new BeanListHandler<>(Item.class));
        } catch (SQLException e) {
            throw new RuntimeException("查询全部商品列表数据库异常", e);
        }
    }

    /**
     * 分页查询商品列表
     * @param pageNo 当前页码，从1开始
     * @param pageSize 每页展示条数
     * @return 当前页商品数据集合
     */
    public List<Item> listPage(int pageNo, int pageSize) {
        try {
            int offset = (pageNo - 1) * pageSize;
            String sql = "select * from item order by id limit ?, ?";

            return queryRunner.query(sql, new BeanListHandler<>(Item.class), offset, pageSize);
        } catch (SQLException e) {
            throw new RuntimeException("分页查询商品失败", e);
        }
    }


    /**
     * 分页查询上架/下架商品列表
     * @param pageNo 当前页码，从1开始
     * @param pageSize 每页展示条数
     * @return 当前页商品数据集合
     */
    public List<Item> listPageByStatus(String status, int pageNo, int pageSize) {
        try {
            int offset = (pageNo - 1) * pageSize;
            // 先筛选状态，再分页。三个问号依次对应 status、offset 和 pageSize。
            String sql = "select * from item where status=? order by id limit ?, ?";
            return queryRunner.query(sql, new BeanListHandler<>(Item.class),
                    status, offset, pageSize);
        } catch (SQLException e) {
            throw new RuntimeException("按状态分页查询商品失败", e);
        }
    }

    /**
     * 查询上架/下架商品总记录条数（分页配套，用于计算总页数）
     * @return 数据表总数据行数
     */
    public int count() {
        try {
            String sql = "select count(*) from item";
            Long total = queryRunner.query(sql, new ScalarHandler<Long>());
            return total == null ? 0 : total.intValue();
        } catch (SQLException e) {
            throw new RuntimeException("统计商品总数失败", e);
        }
    }

    /**
     * 查询商品总记录条数（分页配套，用于计算总页数）
     * @return 数据表总数据行数
     */
    public int countByStatus(String status) {
        try {
            String sql = "select count(*) from item where status=?";
            Long total = queryRunner.query(sql, new ScalarHandler<Long>(), status);
            return total == null ? 0 : total.intValue();
        } catch (SQLException e) {
            throw new RuntimeException("按状态统计商品数失败", e);
        }
    }

    /**
     * 根据主键ID查询单条商品信息
     *
     * @param id 商品自增主键
     * @return Item 匹配ID的商品实体；无匹配数据返回null
     */
    public Item getById(Integer id) {
        try {
            String sql = "select * from item where id=?";
            return queryRunner.query(sql, new BeanHandler<>(Item.class), id);
        } catch (SQLException e) {
            throw new RuntimeException("按编号查询商品失败", e);
        }
    }

    /**
     * 根据商品名称查询商品
     * @param name 商品名称
     * @return 匹配名称的商品，不存在返回null
     */
    public Item getByName(String name) {
        try {
            String sql = "select * from item where name=?";
            return queryRunner.query(sql, new BeanHandler<>(Item.class), name);
        } catch (SQLException e) {
            throw new RuntimeException("按名称查询商品失败", e);
        }
    }

    /**
     * 新增商品，返回数据库自增主键ID
     *
     * @param item 待新增商品实体（id属性传null，数据库自动生成主键）
     * @return int 数据库自动生成的自增主键ID
     */
    public int insert(Item item) {
        try {
            String sql = "insert into item(name, price, stock, prodate, category, status) "
                    + "values(?, ?, ?, ?, ?, ?)";
            BigInteger autoId = queryRunner.insert(sql, new ScalarHandler<BigInteger>(),
                    item.getName(), item.getPrice(), item.getStock(),
                    item.getProdate(), item.getCategory(), item.getStatus());
            int id = autoId.intValue();
            item.setId(id);
            return id;
        } catch (SQLException e) {
            throw new RuntimeException("新增商品失败", e);
        }
    }

    /**
     * 根据主键修改商品完整字段信息
     *
     * @param item 携带主键id与完整表单参数的商品实体
     * @return int SQL执行受影响行数，匹配到数据修改成功返回1
     */
    public int update(Item item) {
        try {
            String sql = "update item set name=?, price=?, stock=?, prodate=?, "
                    + "category=?, status=? where id=?";
            return queryRunner.update(sql, item.getName(), item.getPrice(), item.getStock(),
                    item.getProdate(), item.getCategory(), item.getStatus(), item.getId());
        } catch (SQLException e) {
            throw new RuntimeException("修改商品失败", e);
        }
    }

    /**
     * 修改商品状态（上架/下架）
     * @param id 商品编号
     * @param status 状态
     * @return 受影响行数
     */
    public int updateStatus(Integer id, String status) {
        try {
            String sql = "update item set status=? where id=?";
            return queryRunner.update(sql, status, id);
        } catch (SQLException e) {
            throw new RuntimeException("修改商品状态失败", e);
        }
    }

    /**
     * 根据主键ID删除商品记录
     *
     * @param id 需要删除的商品自增主键
     * @return int SQL执行受影响行数，删除成功返回1
     */
    public int delete(Integer id) {
        try {
            String sql = "delete from item where id=?";
            return queryRunner.update(sql, id);
        } catch (SQLException e) {
            throw new RuntimeException("删除商品失败", e);
        }
    }
}