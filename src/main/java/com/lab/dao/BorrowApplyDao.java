package com.lab.dao;

import com.lab.entity.BorrowApply;
import java.util.List;

/**
 * BorrowApplyDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface BorrowApplyDao {

    void addApply(BorrowApply apply);
    void auditReject(Integer bid, Integer adminUid, String msg);
    List<BorrowApply> listWaitAudit();
    boolean checkOverlap(Integer eid, java.util.Date borrowDate, java.util.Date returnDate);
    List<BorrowApply> listByUid(Integer uid);

    // 以下方法接收外部连接，由 Service 统一控制事务边界，DAO 只执行单表 SQL
    boolean updateAuditResult(java.sql.Connection conn, Integer bid, Integer status, Integer adminUid, String msg);
    boolean markReturned(java.sql.Connection conn, Integer bid);

}
