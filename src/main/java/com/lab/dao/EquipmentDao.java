package com.lab.dao;

import com.lab.entity.Equipment;
import java.util.List;

/**
 * EquipmentDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface EquipmentDao {

    boolean add(Equipment eq);
    boolean update(Equipment eq);
    boolean delete(Integer eid);
    Equipment getById(Integer eid);
    List<Equipment> listAll();
    List<Equipment> listFree();

    // 接收外部连接，供 Service 在同一事务内联动设备状态
    boolean updateStatus(java.sql.Connection conn, Integer eid, Integer status);

}
