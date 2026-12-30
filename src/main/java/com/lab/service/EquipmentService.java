package com.lab.service;

import com.lab.dao.EquipmentDao;
import com.lab.dao.SysLogDao;
import com.lab.dao.impl.EquipmentDaoImpl;
import com.lab.dao.impl.SysLogDaoImpl;
import com.lab.entity.Equipment;
import com.lab.entity.SysLog;

import java.util.List;

/**
 * 设备管理业务层：负责参数校验、实体组装、设备状态与操作日志。
 * Servlet 仅处理 HTTP 请求与响应，业务规则集中在此，符合单一职责。
 */
public class EquipmentService {

    private final EquipmentDao eqDao = new EquipmentDaoImpl();
    private final SysLogDao logDao = new SysLogDaoImpl();

    /**
     * 新增设备。返回 null 表示成功，否则返回给页面展示的错误提示。
     */
    public String addEquipment(String eidStr, String eqName, String eqModel,
                               String eqSpec, String eqLocation, Integer uid) {
        if (eidStr == null || eqName == null || eqName.trim().isEmpty()) {
            return "设备ID和设备名称为必填项";
        }
        Integer eid;
        try {
            eid = Integer.parseInt(eidStr);
        } catch (NumberFormatException e) {
            return "设备ID必须为数字";
        }

        Equipment eq = new Equipment();
        eq.setEid(eid);
        eq.setEqName(eqName.trim());
        eq.setEqModel(eqModel);
        eq.setEqSpec(eqSpec);
        eq.setEqLocation(eqLocation);
        eq.setEqStatus(0); // 新增默认空闲

        if (!eqDao.add(eq)) {
            return "新增失败：设备ID " + eid + " 可能已存在";
        }

        SysLog log = new SysLog();
        log.setOperateUid(uid);
        log.setOperateType("新增设备");
        log.setOperateContent("设备ID：" + eid + "，设备名称：" + eqName);
        logDao.addLog(log);
        return null;
    }

    /** 删除设备并记日志；eid 非法时静默忽略（与原行为一致）。 */
    public void deleteEquipment(String eidStr, Integer uid) {
        if (eidStr == null) {
            return;
        }
        try {
            Integer eid = Integer.parseInt(eidStr);
            // 删除未命中（设备不存在）时不记日志
            if (!eqDao.delete(eid)) {
                return;
            }
            SysLog log = new SysLog();
            log.setOperateUid(uid);
            log.setOperateType("删除设备");
            log.setOperateContent("设备ID：" + eid);
            logDao.addLog(log);
        } catch (NumberFormatException ignored) {
        }
    }

    public List<Equipment> listAll() {
        return eqDao.listAll();
    }
}
