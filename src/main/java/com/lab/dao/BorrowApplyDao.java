package com.lab.dao;

import com.lab.entity.BorrowApply;
import java.util.List;

/**
 * BorrowApplyDao 数据访问接口（面向接口编程，便于替换实现与单元测试）
 */
public interface BorrowApplyDao {

    void addApply(BorrowApply apply);
    boolean auditPass(Integer bid, Integer adminUid, String msg, Integer eid);
    void auditReject(Integer bid, Integer adminUid, String msg);
    boolean returnEquip(Integer bid, Integer eid);
    List<BorrowApply> listWaitAudit();
    boolean checkOverlap(Integer eid, java.util.Date borrowDate, java.util.Date returnDate);
    List<BorrowApply> listByUid(Integer uid);

}
