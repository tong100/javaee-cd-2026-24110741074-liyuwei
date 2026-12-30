package com.lab.servlet;

import com.lab.entity.User;
import com.lab.service.EquipmentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 设备管理控制层：只负责读取请求参数、调用业务层、决定转发或重定向。
 * 校验、实体组装、状态联动与日志由 EquipmentService 承担。
 */
@WebServlet("/equipment")
public class EquipmentServlet extends HttpServlet {
    private final EquipmentService eqService = new EquipmentService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String ctx = req.getContextPath();
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        // 过滤器已保证登录，这里再兜底一次
        if (loginUser == null) {
            resp.sendRedirect(ctx + "/login.jsp");
            return;
        }
        Integer uid = loginUser.getUid();
        String act = req.getParameter("act");

        String addMsg = null;
        if ("add".equals(act)) {
            addMsg = eqService.addEquipment(req.getParameter("eid"), req.getParameter("eqName"),
                    req.getParameter("eqModel"), req.getParameter("eqSpec"),
                    req.getParameter("eqLocation"), uid);
        } else if ("del".equals(act)) {
            eqService.deleteEquipment(req.getParameter("eid"), uid);
        }

        if (addMsg != null) {
            req.setAttribute("eqList", eqService.listAll());
            req.setAttribute("addMsg", addMsg);
            req.getRequestDispatcher("/pages/equipmentList.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(ctx + "/equipment");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        req.setAttribute("eqList", eqService.listAll());
        req.getRequestDispatcher("/pages/equipmentList.jsp").forward(req, resp);
    }
}
