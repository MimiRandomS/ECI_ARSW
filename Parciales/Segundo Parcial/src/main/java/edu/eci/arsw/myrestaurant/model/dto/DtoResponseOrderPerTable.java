package edu.eci.arsw.myrestaurant.model.dto;

import java.util.List;

public class DtoResponseOrderPerTable {
    public int tableNumber;

    public DtoResponseOrderPerTable(int tableNumber, List<OrderProduct> orderProduct, int totalOrder) {
        this.tableNumber = tableNumber;
        this.orderProduct = orderProduct;
        this.totalOrder = totalOrder;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public List<OrderProduct> getOrderProduct() {
        return orderProduct;
    }

    public void setOrderProduct(List<OrderProduct> orderProduct) {
        this.orderProduct = orderProduct;
    }

    public int getTotalOrder() {
        return totalOrder;
    }

    public void setTotalOrder(int totalOrder) {
        this.totalOrder = totalOrder;
    }

    public List<OrderProduct> orderProduct;
    public int totalOrder;
}
