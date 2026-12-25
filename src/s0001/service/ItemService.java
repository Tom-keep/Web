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
    private List<String> insertCheck(Item item) {
        List<String> errList = new ArrayList<>();
        Item existItem = itemDao.getByName(item.getName());
        if (existItem != null){
            errList.add("商品名称已存在，不能重复");
        }
        return errList;
    }

    /**
     * 修改商品业务校验
     * 业务规则：商品名称不能重复
     * 编辑场景：排除自身id，允许名称不变
     */
    private List<String> updateCheck(Item item) {
        List<String> errList = new ArrayList<>();
        Item existItem = itemDao.getByName(item.getName());
        if (existItem != null && !existItem.getId().equals(item.getId())) {
            errList.add("商品名称已存在，不能重复");
        }
        return errList;
    }

    /**
     * 新增商品
     *
     * @return 新增自增ID
     */
    public int insert(Item item) {
        List<String> errList = insertCheck(item);
        if (!errList.isEmpty()) {
            String msg = String.join("；", errList);
            throw new BizRuntimeException(Code.DUPLICATE, msg);
        }
        return itemDao.insert(item);
    }

    /**
     * 修改商品完整字段
     *
     * @return 受影响行数
     */
    public int update(Item item) {
        List<String> errList = updateCheck(item);
        if (!errList.isEmpty()) {
            String msg = String.join("；", errList);
            throw new BizRuntimeException(Code.DUPLICATE, msg);
        }

        int rows = itemDao.update(item);
        if (rows <= 0) {
            throw new BizRuntimeException(Code.NOT_FOUND, "目标商品不存在，修改失败");
        }
        return rows;
    }


    /**
     * 查询全部商品
     *
     * @return PO集合
     */
    public List<Item> list() {
        return itemDao.list();
    }


    /**
     * 分页查询商品，组装分页对象
     *
     * @return 分页业务对象，内部存放PO
     */
    public Page<Item> listPage(int pageNo, int pageSize) {
        int totalCount = itemDao.count();
        Page<Item> page = new Page<>(pageNo, pageSize, totalCount);
        List<Item> dataList = itemDao.listPage(page.getPageNo(), page.getPageSize());
        page.setList(dataList);
        return page;
    }

    /**
     * 分页查询上架商品，组装分页对象
     *
     * @return 分页业务对象，内部存放PO
     */
    public Page<Item> listPageOnSale(int pageNo, int pageSize) {
        String status = "上架";
        int totalCount = itemDao.countByStatus(status);
        Page<Item> page = new Page<>(pageNo, pageSize, totalCount);
        List<Item> dataList = itemDao.listPageByStatus(status, page.getPageNo(), page.getPageSize());
        page.setList(dataList);
        return page;
    }

    /**
     * 根据id单条查询
     *
     * @return 商品PO，查不到直接抛异常
     */
    public Item getById(Integer id) {
        Item item = itemDao.getById(id);
        if (item == null){
            throw new BizRuntimeException(Code.NOT_FOUND, "不存在该商品数据");
        }
        return item;
    }

    /**
     * 根据id删除商品
     *
     * @return 受影响行数
     */
    public int delete(Integer id) {
        int rows = itemDao.delete(id);
        if (rows <= 0){
            throw new BizRuntimeException(Code.NOT_FOUND, "目标商品不存在，删除失败");
        }
        return rows;
    }
}