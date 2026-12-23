package s0001.model;

import java.util.List;

/**
 * 通用分页模型
 * 约束：分页参数初始化后不可修改，仅列表数据list允许后续设置
 * @param <T> 分页实体泛型
 */
public class Page<T> {
    // 每页最多允许记录数
    private static final int MAX_PAGE_SIZE = 5;
    // 当前页码
    private final int pageNo;
    // 每页记录数
    private final int pageSize;
    // 总记录数
    private final int totalCount;
    // 存放分页数据
    private List<T> list;

    public Page(int pageNo, int pageSize, int totalCount) {
        this.pageSize = (pageSize <= 0 || pageSize > 5) ? 5 : pageSize;
        this.totalCount = Math.max(totalCount, 0);
        int totalPage = getTotalPage();
        pageNo = pageNo <= 0 ? 1 : pageNo;
        this.pageNo = (totalPage > 0 && pageNo > totalPage)? totalPage: pageNo;
    }

    // 获取总页码数
    public int getTotalPage() {
        return (int) Math.ceil((double) totalCount / pageSize);
    }

    // 获取下一页页码
    public int getNextPage() {
        int totalPage = getTotalPage();
        return pageNo < totalPage ? pageNo + 1 : totalPage;
    }

    // 获取上一页页码
    public int getPrevPage() {
        return pageNo > 1 ? pageNo - 1 : 1;
    }

    public int getPageNo() {
        return pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}