package com.lab.service;

import com.lab.dao.BorrowApplyDao;
import com.lab.dao.EquipmentDao;
import com.lab.dao.impl.BorrowApplyDaoImpl;
import com.lab.dao.impl.EquipmentDaoImpl;
import com.lab.util.DBUtil;
import com.lab.util.StateConstant;

import java.sql.Connection;

/**
 * 借用业务层：唯一的事务边界。
 * 审批通过与归还都需要「借用单 + 设备状态」两张表同时成功，
 * 事务编排放在 Service，DAO 只执行传入连接上的单表 SQL（单一职责）。
 */
public class BorrowApplyService {

    private final BorrowApplyDao borrowDao = new BorrowApplyDaoImpl();
    private final EquipmentDao eqDao = new EquipmentDaoImpl();

    /** 审批通过：更新申请单 + 设备转「借出中」，同一事务内完成。 */
    public boolean auditPass(Integer bid, Integer adminUid, String msg, Integer eid) {
        try (Connection conn = DBUtil.getConn()) {
            DBUtil.beginTrans(conn);
            try {
                if (!borrowDao.updateAuditResult(conn, bid, StateConstant.APPLY_PASS_BORROW, adminUid, msg)) {
                    DBUtil.rollback(conn);
                    return false;
                }
                eqDao.updateStatus(conn, eid, StateConstant.EQ_BORROW);
                DBUtil.commit(conn);
                return true;
            } catch (Exception e) {
                DBUtil.rollback(conn);
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** 归还登记：申请单标记已归还 + 设备恢复空闲，同一事务内完成。 */
    public boolean returnEquip(Integer bid, Integer eid) {
        try (Connection conn = DBUtil.getConn()) {
            DBUtil.beginTrans(conn);
            try {
                // markReturned 的 WHERE 带状态条件，非「已借出」直接回滚，防重复归还
                if (!borrowDao.markReturned(conn, bid)) {
                    DBUtil.rollback(conn);
                    return false;
                }
                eqDao.updateStatus(conn, eid, StateConstant.EQ_FREE);
                DBUtil.commit(conn);
                return true;
            } catch (Exception e) {
                DBUtil.rollback(conn);
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
