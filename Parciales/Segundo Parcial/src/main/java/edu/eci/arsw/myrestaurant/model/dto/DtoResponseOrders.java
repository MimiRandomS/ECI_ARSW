package edu.eci.arsw.myrestaurant.model.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DtoResponseOrders {
    private List<DtoResponseOrderPerTable> dtoResponseOrderPerTables = new ArrayList<>();

    public DtoResponseOrders(Map<Integer, DtoResponseOrderPerTable> ordersPerTable) {
        this.dtoResponseOrderPerTables.addAll(ordersPerTable.values());
    }

    public DtoResponseOrders(List<DtoResponseOrderPerTable> ordersPerTableList) {
        this.dtoResponseOrderPerTables.addAll(ordersPerTableList);
    }

    public List<DtoResponseOrderPerTable> getDtoResponseOrderPerTables() {
        return dtoResponseOrderPerTables;
    }

    public void setDtoResponseOrderPerTables(List<DtoResponseOrderPerTable> dtoResponseOrderPerTables) {
        this.dtoResponseOrderPerTables = dtoResponseOrderPerTables;
    }
}