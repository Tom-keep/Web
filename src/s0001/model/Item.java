package s0001.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品信息实体
 */
public class Item {

    // 商品编号
    private Integer id;

     // 商品名称
    private String name;

     // 销售单价
    private BigDecimal price;

     // 库存数量
    private Integer stock;

    // 生产日期
    private Date prodate;

    // 商品分类：日用、食品、文具
    private String category;

    // 架状态：上架、下架
    private String status;

    // 无参构造
    public Item() {
    }

    // getter & setter
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Date getProdate() {
        return prodate;
    }

    public void setProdate(Date prodate) {
        this.prodate = prodate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", itemName='" + name + '\'' +
                ", sellingPrice=" + price +
                ", stockNum=" + stock +
                ", produceDate=" + prodate +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}