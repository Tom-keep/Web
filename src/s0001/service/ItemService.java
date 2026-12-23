package s0001.service;

import s0001.dao.ItemDao;
import s0001.exception.BizRuntimeException;
import s0001.model.Item;
import s0001.model.Page;
import s0001.utils.Code;

import java.util.ArrayList;
import java.util.List;

/** 
  * 1. 仅处理依赖数据库数据的业务规则校验 
  * 2. 数据格式校验统一由控制器负责（调FormCheckUtil）
  * 3. 无复杂业务时校验方法仅占位 
  * 4. 检测到违背业务规则，外抛业务运行时异常
  * 5. 不捕获DAO抛出的运行时异常，统一冒泡到控制器处理 
  */
public class ItemService {
    private final ItemDao itemDao = new ItemDao();

    /**
     * 新增商品业务校验
     * 所有表单范围、枚举校验已上移至Controller
     * 业务规则：商品名称不能重复
     */
//    private List<String> insertCheck(Item item) {
//
//    }

    /**
     * 修改商品业务校验
     * 业务规则：商品名称不能重复
     * 编辑场景：排除自身id，允许名称不变
     */
//    private List<String> updateCheck(Item item) {
//
//    }

    /**
     * 新增商品
     *
     * @return 新增自增ID
     */
//    public int insert(Item item) {
//
//    }

    /**
     * 修改商品完整字段
     *
     * @return 受影响行数
     */
//    public int update(Item item) {
//
//    }


    /**
     * 查询全部商品
     *
     * @return PO集合
     */
//    public List<Item> list() {
//
//    }


    /**
     * 分页查询商品，组装分页对象
     *
     * @return 分页业务对象，内部存放PO
     */
//    public Page<Item> listPage(int pageNo, int pageSize) {
//
//    }

    /**
     * 分页查询上架商品，组装分页对象
     *
     * @return 分页业务对象，内部存放PO
     */
//    public Page<Item> listPageOnSale(int pageNo, int pageSize) {
//
//    }

    /**
     * 根据id单条查询
     *
     * @return 商品PO，查不到直接抛异常
     */
//    public Item getById(Integer id) {
//
//    }

    /**
     * 根据id删除商品
     *
     * @return 受影响行数
     */
//    public int delete(Integer id) {
//
//    }
}