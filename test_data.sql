-- ============================================================
-- test_data.sql — 演示/测试数据脚本（可重复执行）
-- 用途：一键重置实验室设备借用系统的演示数据，供功能演示与验收测试
-- 注意：会清空 5 张业务表的现有数据（含运行中产生的借用/日志），
--       仅用于演示环境，请勿在存有真实数据的库上执行。
-- 执行：mysql> source D:/project/endlab/test_data.sql;
--   或 CMD> mysql -u root -p < D://project//endlab//test_data.sql
-- 依赖：需先执行 lab_equipment.sql 建库建表
-- 说明：日期用 CURDATE()/NOW() 相对生成，任何时候执行都有效
-- ============================================================

USE lab_equipment;

-- 按外键依赖顺序清空，TRUNCATE 同时重置自增主键，保证 uid/eid 从 1 开始
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE sys_log;
TRUNCATE TABLE repair;
TRUNCATE TABLE borrow_apply;
TRUNCATE TABLE equipment;
TRUNCATE TABLE user;
SET FOREIGN_KEY_CHECKS = 1;

-- ====================== 插入测试用户数据 ======================
-- 向user表插入2个账号：管理员admin、学生stu01
INSERT INTO user(username,password,role,name) VALUES
-- 第一条：管理员账号，密码以加盐SHA-256摘要存储（登录明文见README测试账号表），角色1
('admin','e9197e44263d321b32ec0b98277f9f',1,'实验室管理员'),
-- 第二条：学生账号（密码同为加盐SHA-256摘要，登录明文见README测试账号表），角色0
('stu01','e9197e44263d321b32ec0b98277f9f',0,'学生张三');

-- ====================== 插入测试设备数据 ======================
-- 设备状态：0空闲 1借出中 2维修中（状态与下方借用单/报修单保持一致）
INSERT INTO equipment(eq_name,eq_model,eq_spec,eq_location,eq_status) VALUES
-- 1：数字示波器，已被学生借出中
('数字示波器','DS1054Z','50MHz四通道','物理实验室101',1),
-- 2：电子分析天平，空闲（有一条已完成的报修记录）
('电子分析天平','FA2004','精度0.1mg','化学实验室202',0),
-- 3：函数信号发生器，空闲（有一条待审批申请）
('函数信号发生器','DG1022Z','25MHz双通道','物理实验室101',0),
-- 4：离心机，空闲（有一条被驳回的申请）
('离心机','TG16-WS','最高16000rpm','生物实验室303',0),
-- 5：紫外分光光度计，维修中
('紫外分光光度计','UV-1800','波长190-1100nm','化学实验室202',2),
-- 6：数字万用表，空闲
('数字万用表','Fluke 17B+','真有效值','电子实验室105',0);

-- ====================== 插入测试借用申请数据 ======================
-- 申请状态：0待审批 1借出 2驳回 3已归还；日期用CURDATE()相对生成，任何时候执行都有效
INSERT INTO borrow_apply(uid,eid,borrow_date,return_date,actual_return_date,apply_status,approve_uid,approve_msg) VALUES
-- 1：借出中（设备1）
(2,1,CURDATE() - INTERVAL 5 DAY,CURDATE() + INTERVAL 2 DAY,NULL,1,1,'设备状态良好，同意借用'),
-- 2：已归还（设备2，历史记录）
(2,2,CURDATE() - INTERVAL 12 DAY,CURDATE() - INTERVAL 6 DAY,CURDATE() - INTERVAL 7 DAY,3,1,'已按时归还'),
-- 3：待审批（设备3）
(2,3,CURDATE() + INTERVAL 1 DAY,CURDATE() + INTERVAL 5 DAY,NULL,0,NULL,NULL),
-- 4：已驳回（设备4）
(2,4,CURDATE() - INTERVAL 10 DAY,CURDATE() - INTERVAL 8 DAY,NULL,2,1,'该设备本周已排满，请改约下周');

-- ====================== 插入测试报修数据 ======================
-- 报修状态：0待维修 1维修完成
INSERT INTO repair(eid,report_uid,repair_desc,report_time,repair_status) VALUES
-- 1：待维修（设备5，与设备状态「维修中」对应）
(5,2,'开机后读数漂移严重，无法完成校准',NOW() - INTERVAL 1 DAY,0),
-- 2：已维修完成（设备2，历史记录）
(2,2,'称量时显示Err-02，疑似传感器故障',NOW() - INTERVAL 8 DAY,1);

-- ====================== 插入测试操作日志数据 ======================
INSERT INTO sys_log(operate_uid,operate_type,operate_content,operate_time) VALUES
(1,'新增设备','管理员新增设备：函数信号发生器 DG1022Z',NOW() - INTERVAL 15 DAY),
(2,'提交借用','学生张三提交借用申请：数字示波器',NOW() - INTERVAL 5 DAY),
(1,'审批通过','管理员审批通过借用申请 #1',NOW() - INTERVAL 5 DAY),
(2,'提交报修','学生张三提交报修：紫外分光光度计',NOW() - INTERVAL 1 DAY);

-- ====================== 数据核对 ======================
SELECT 'user' AS 表名, COUNT(*) AS 行数 FROM user
UNION ALL SELECT 'equipment', COUNT(*) FROM equipment
UNION ALL SELECT 'borrow_apply', COUNT(*) FROM borrow_apply
UNION ALL SELECT 'repair', COUNT(*) FROM repair
UNION ALL SELECT 'sys_log', COUNT(*) FROM sys_log;
