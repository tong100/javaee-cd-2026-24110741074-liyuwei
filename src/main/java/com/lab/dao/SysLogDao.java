package com.lab.dao;

import com.lab.entity.SysLog;
import java.util.List;

/**
 * SysLogDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface SysLogDao {

    void addLog(SysLog log);
    List<SysLog> listAllLog();

}
