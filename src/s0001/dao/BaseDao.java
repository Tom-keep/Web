package s0001.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import s0001.utils.JDBCUtils;

import java.sql.SQLException;
import java.util.List;

//封装数据库操作(自己手动写了大部分代码)
public abstract class BaseDao<T> {

    private final QueryRunner runner = new QueryRunner(JDBCUtils.getDataSource());
    private final Class<T> type;
    protected BaseDao(Class<T> type) {
        this.type = type;
    }
    protected T queryOne(String sql, Object... params) {
        return query(sql, new BeanHandler<>(type), params);
    }


    protected List<T> queryList(String sql, Object... params) {
        return query(sql, new BeanListHandler<>(type), params);
    }

    protected int queryCount(String sql, Object... params) {
        Number count = query(sql, new ScalarHandler<Number>(), params);
        return count == null ? 0 : count.intValue();
    }

    //上面三种的异常处理(此处借助AI完成异常处理封装)
    private <R> R query(String sql, ResultSetHandler<R> handler, Object... params) {
        try {
            return runner.query(sql, handler, params);
        } catch (SQLException e) {
            throw new RuntimeException(type.getSimpleName() + " 查询失败", e);
        }
    }
    protected int executeUpdate(String sql, Object... params) {
        try {
            return runner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(type.getSimpleName() + " 修改或删除失败", e);
        }
    }

    protected int insertAndGetId(String sql, Object... params) {
        try {
            Number id = runner.insert(sql, new ScalarHandler<Number>(), params);
            if (id == null) {
                throw new IllegalStateException("数据库没有返回自增 ID");
            }
            return id.intValue();
        } catch (SQLException e) {
            throw new RuntimeException(type.getSimpleName() + " 新增失败", e);
        }
    }
}
