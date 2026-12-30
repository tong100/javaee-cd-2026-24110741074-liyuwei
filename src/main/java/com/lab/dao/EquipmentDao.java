package com.lab.dao;

import com.lab.entity.Equipment;
import java.util.List;

/**
 * EquipmentDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface EquipmentDao {

    boolean add(Equipment eq);
    void update(Equipment eq);
    void delete(Integer eid);
    Equipment getById(Integer eid);
    List<Equipment> listAll();
    List<Equipment> listFree();

}
