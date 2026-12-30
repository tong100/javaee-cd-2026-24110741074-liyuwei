package com.lab.dao;

import com.lab.entity.Repair;
import java.util.List;

/**
 * RepairDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface RepairDao {

    void addRepair(Repair repair);
    void finishRepair(Integer rid, Integer eid);
    List<Repair> listAll();

}
