-- ============================================================
-- 代驾出行系统数据库设计 v1.0
-- 数据库: MySQL 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS daijia_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE daijia_db;

-- ============================================================
-- 用户表 (乘客)
-- ============================================================
CREATE TABLE `passenger_info` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid`       VARCHAR(100) NOT NULL COMMENT '微信OpenID',
  `unionid`      VARCHAR(100) DEFAULT NULL COMMENT '微信UnionID',
  `nickname`     VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `avatar_url`   VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `phone`        VARCHAR(20)  DEFAULT NULL COMMENT '绑定手机号',
  `gender`       TINYINT      DEFAULT 0 COMMENT '性别:0未知,1男,2女',
  `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用,1正常',
  `is_deleted`   TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0否,1是',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  KEY `idx_phone` (`phone`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乘客信息表';

-- ============================================================
-- 司机信息表
-- ============================================================
CREATE TABLE `driver_info` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid`         VARCHAR(100) NOT NULL COMMENT '微信OpenID',
  `unionid`        VARCHAR(100) DEFAULT NULL COMMENT '微信UnionID',
  `nickname`       VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `avatar_url`     VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `name`           VARCHAR(32)  DEFAULT NULL COMMENT '真实姓名',
  `phone`          VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `id_card_no`     VARCHAR(18)  DEFAULT NULL COMMENT '身份证号',
  `driving_license` VARCHAR(50) DEFAULT NULL COMMENT '驾驶证号',
  `auth_status`    TINYINT      NOT NULL DEFAULT 0 COMMENT '认证状态:0待认证,1认证中,2已认证,3认证失败',
  `work_status`    TINYINT      NOT NULL DEFAULT 0 COMMENT '工作状态:0下线,1空闲,2接单中,3服务中',
  `status`         TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态:0禁用,1正常',
  `total_order`    INT          NOT NULL DEFAULT 0 COMMENT '总接单数',
  `total_score`    DECIMAL(3,1) NOT NULL DEFAULT 5.0 COMMENT '综合评分',
  `is_deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  KEY `idx_phone` (`phone`),
  KEY `idx_auth_status` (`auth_status`),
  KEY `idx_work_status` (`work_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机信息表';

-- ============================================================
-- 司机认证表
-- ============================================================
CREATE TABLE `driver_auth` (
  `id`                  BIGINT       NOT NULL AUTO_INCREMENT,
  `driver_id`           BIGINT       NOT NULL COMMENT '司机ID',
  `id_card_front_url`   VARCHAR(500) DEFAULT NULL COMMENT '身份证正面',
  `id_card_back_url`    VARCHAR(500) DEFAULT NULL COMMENT '身份证背面',
  `driver_license_url`  VARCHAR(500) DEFAULT NULL COMMENT '驾驶证',
  `vehicle_license_url` VARCHAR(500) DEFAULT NULL COMMENT '行驶证',
  `face_auth_url`       VARCHAR(500) DEFAULT NULL COMMENT '人脸认证照片',
  `id_card_no`          VARCHAR(18)  DEFAULT NULL COMMENT '身份证号',
  `driving_license_no`  VARCHAR(50)  DEFAULT NULL COMMENT '驾驶证号',
  `vehicle_plate`       VARCHAR(20)  DEFAULT NULL COMMENT '车牌号',
  `vehicle_brand`       VARCHAR(50)  DEFAULT NULL COMMENT '车辆品牌',
  `vehicle_model`       VARCHAR(50)  DEFAULT NULL COMMENT '车型',
  `vehicle_color`       VARCHAR(20)  DEFAULT NULL COMMENT '车辆颜色',
  `vehicle_year`        VARCHAR(10)  DEFAULT NULL COMMENT '出厂年份',
  `auth_status`         TINYINT      NOT NULL DEFAULT 0 COMMENT '认证状态',
  `reject_reason`       VARCHAR(200) DEFAULT NULL COMMENT '拒绝原因',
  `auditor_id`          BIGINT       DEFAULT NULL COMMENT '审核人ID',
  `audit_time`          DATETIME     DEFAULT NULL COMMENT '审核时间',
  `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_driver_id` (`driver_id`),
  KEY `idx_auth_status` (`auth_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机认证表';

-- ============================================================
-- 订单表 (核心)
-- ============================================================
CREATE TABLE `order_info` (
  `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no`            VARCHAR(32)  NOT NULL COMMENT '订单编号',
  `passenger_id`        BIGINT       NOT NULL COMMENT '乘客ID',
  `driver_id`           BIGINT       DEFAULT NULL COMMENT '司机ID',
  `start_location`      VARCHAR(200) NOT NULL COMMENT '起点地址',
  `start_point`         POINT        NOT NULL COMMENT '起点坐标',
  `end_location`        VARCHAR(200) NOT NULL COMMENT '终点地址',
  `end_point`           POINT        NOT NULL COMMENT '终点坐标',
  `estimate_distance`   DECIMAL(10,2) DEFAULT NULL COMMENT '预估里程(km)',
  `estimate_minute`     INT           DEFAULT NULL COMMENT '预估时间(分钟)',
  `estimate_amount`     DECIMAL(10,2) DEFAULT NULL COMMENT '预估费用(元)',
  `actual_distance`     DECIMAL(10,2) DEFAULT NULL COMMENT '实际里程(km)',
  `actual_amount`       DECIMAL(10,2) DEFAULT NULL COMMENT '实际费用(元)',
  `order_status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '订单状态:1待接单,2已接单,3司机到达,4代驾中,5已完成,6已取消,7超时取消',
  `pay_status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '支付状态:0未支付,1已支付,2已退款',
  `pay_type`            TINYINT      DEFAULT NULL COMMENT '支付方式:1微信,2余额',
  `pay_time`            DATETIME     DEFAULT NULL COMMENT '支付时间',
  `car_plate`           VARCHAR(20)  DEFAULT NULL COMMENT '实际车牌号',
  `car_brand`           VARCHAR(50)  DEFAULT NULL COMMENT '实际车辆品牌',
  `driver_arrive_time`  DATETIME     DEFAULT NULL COMMENT '司机到达时间',
  `service_start_time`  DATETIME     DEFAULT NULL COMMENT '代驾开始时间',
  `service_end_time`    DATETIME     DEFAULT NULL COMMENT '代驾结束时间',
  `passenger_remark`    VARCHAR(200) DEFAULT NULL COMMENT '乘客备注',
  `cancel_reason`       VARCHAR(200) DEFAULT NULL COMMENT '取消原因',
  `is_deleted`          TINYINT      NOT NULL DEFAULT 0,
  `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_passenger_id` (`passenger_id`),
  KEY `idx_driver_id` (`driver_id`),
  KEY `idx_order_status` (`order_status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_pay_status` (`pay_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单信息表';

-- ============================================================
-- 订单账单表
-- ============================================================
CREATE TABLE `order_bill` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT,
  `order_id`          BIGINT       NOT NULL COMMENT '订单ID',
  `order_no`          VARCHAR(32)  NOT NULL COMMENT '订单编号',
  `distance_fee`      DECIMAL(10,2) DEFAULT 0.00 COMMENT '里程费',
  `waiting_fee`       DECIMAL(10,2) DEFAULT 0.00 COMMENT '等候费',
  `long_distance_fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT '远途附加费',
  `night_fee`         DECIMAL(10,2) DEFAULT 0.00 COMMENT '夜间附加费',
  `base_fee`          DECIMAL(10,2) DEFAULT 0.00 COMMENT '起步费',
  `other_fee`         DECIMAL(10,2) DEFAULT 0.00 COMMENT '其他费用',
  `total_amount`      DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '应付总金额',
  `favour_amount`     DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `pay_amount`        DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  `actual_distance`   DECIMAL(10,2) DEFAULT NULL COMMENT '实际里程',
  `actual_minute`     INT           DEFAULT NULL COMMENT '实际时长(分钟)',
  `waiting_minute`    INT           DEFAULT 0 COMMENT '等候时间(分钟)',
  `rule_id`           BIGINT        DEFAULT NULL COMMENT '计费规则ID',
  `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单账单表';

-- ============================================================
-- 分账记录表
-- ============================================================
CREATE TABLE `order_profit_sharing` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT,
  `order_id`         BIGINT       NOT NULL COMMENT '订单ID',
  `order_no`         VARCHAR(32)  NOT NULL,
  `driver_id`        BIGINT       NOT NULL COMMENT '司机ID',
  `pay_amount`       DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `platform_fee`     DECIMAL(10,2) NOT NULL COMMENT '平台服务费',
  `driver_amount`    DECIMAL(10,2) NOT NULL COMMENT '司机分账金额',
  `driver_bonus`     DECIMAL(10,2) DEFAULT 0.00 COMMENT '司机奖励',
  `sharing_status`   TINYINT      NOT NULL DEFAULT 0 COMMENT '分账状态:0待分账,1分账中,2分账完成,3分账失败',
  `wx_transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '微信支付交易号',
  `wx_sharing_no`    VARCHAR(64)  DEFAULT NULL COMMENT '微信分账单号',
  `sharing_time`     DATETIME     DEFAULT NULL COMMENT '分账时间',
  `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_driver_id` (`driver_id`),
  KEY `idx_sharing_status` (`sharing_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单分账表';

-- ============================================================
-- 计费规则表
-- ============================================================
CREATE TABLE `fee_rule` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT,
  `rule_name`         VARCHAR(100) NOT NULL COMMENT '规则名称',
  `base_distance`     DECIMAL(5,2) NOT NULL DEFAULT 3.00 COMMENT '起步里程(km)',
  `base_fee`          DECIMAL(10,2) NOT NULL DEFAULT 30.00 COMMENT '起步价(元)',
  `per_km_fee`        DECIMAL(10,2) NOT NULL DEFAULT 3.00 COMMENT '每公里费用(元)',
  `per_minute_fee`    DECIMAL(10,2) NOT NULL DEFAULT 0.50 COMMENT '每分钟时长费(元)',
  `waiting_fee`       DECIMAL(10,2) NOT NULL DEFAULT 1.00 COMMENT '每分钟等候费(元)',
  `waiting_free_min`  INT          NOT NULL DEFAULT 5 COMMENT '免费等候分钟数',
  `long_dis_threshold` DECIMAL(5,2) NOT NULL DEFAULT 50.00 COMMENT '远途里程门槛(km)',
  `long_dis_fee`      DECIMAL(10,2) NOT NULL DEFAULT 0.50 COMMENT '远途附加费每公里(元)',
  `night_start`       TIME         DEFAULT '23:00:00' COMMENT '夜间开始时间',
  `night_end`         TIME         DEFAULT '06:00:00' COMMENT '夜间结束时间',
  `night_rate`        DECIMAL(4,2) DEFAULT 1.20 COMMENT '夜间费率',
  `platform_fee_rate` DECIMAL(4,2) NOT NULL DEFAULT 0.20 COMMENT '平台服务费率',
  `status`            TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用,1启用',
  `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则表';

-- ============================================================
-- 微信支付记录表
-- ============================================================
CREATE TABLE `payment_info` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT,
  `order_id`         BIGINT       NOT NULL COMMENT '订单ID',
  `order_no`         VARCHAR(32)  NOT NULL COMMENT '订单编号',
  `passenger_id`     BIGINT       NOT NULL COMMENT '乘客ID',
  `out_trade_no`     VARCHAR(64)  NOT NULL COMMENT '商户订单号',
  `wx_transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '微信支付交易号',
  `pay_amount`       DECIMAL(10,2) NOT NULL COMMENT '支付金额(元)',
  `pay_status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '支付状态:0待支付,1支付成功,2已退款',
  `pay_time`         DATETIME     DEFAULT NULL COMMENT '支付时间',
  `refund_amount`    DECIMAL(10,2) DEFAULT NULL COMMENT '退款金额',
  `refund_time`      DATETIME     DEFAULT NULL COMMENT '退款时间',
  `expire_time`      DATETIME     DEFAULT NULL COMMENT '过期时间',
  `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_out_trade_no` (`out_trade_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_passenger_id` (`passenger_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ============================================================
-- 司机钱包表
-- ============================================================
CREATE TABLE `driver_wallet` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `driver_id`     BIGINT       NOT NULL COMMENT '司机ID',
  `balance`       DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '可提现余额',
  `total_income`  DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '累计收入',
  `frozen_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_driver_id` (`driver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机钱包表';

-- ============================================================
-- 系统用户表 (后台管理)
-- ============================================================
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
  `password`    VARCHAR(256) NOT NULL COMMENT '密码(BCrypt)',
  `real_name`   VARCHAR(32)  DEFAULT NULL COMMENT '真实姓名',
  `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用,1启用',
  `is_deleted`  TINYINT      NOT NULL DEFAULT 0,
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================================
-- 角色表 (RBAC)
-- ============================================================
CREATE TABLE `sys_role` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `role_name`   VARCHAR(64) NOT NULL COMMENT '角色名称',
  `role_code`   VARCHAR(64) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `status`      TINYINT     NOT NULL DEFAULT 1,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 菜单/权限表
-- ============================================================
CREATE TABLE `sys_menu` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `parent_id`   BIGINT      NOT NULL DEFAULT 0 COMMENT '父菜单ID,0为根',
  `menu_name`   VARCHAR(64) NOT NULL COMMENT '菜单名称',
  `menu_type`   TINYINT     NOT NULL DEFAULT 1 COMMENT '类型:1目录,2菜单,3按钮',
  `path`        VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
  `component`   VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
  `icon`        VARCHAR(100) DEFAULT NULL COMMENT '图标',
  `permission`  VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
  `sort_order`  INT         NOT NULL DEFAULT 0 COMMENT '排序',
  `status`      TINYINT     NOT NULL DEFAULT 1,
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- ============================================================
-- 用户角色关联表
-- ============================================================
CREATE TABLE `sys_user_role` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================================
-- 角色菜单关联表
-- ============================================================
CREATE TABLE `sys_role_menu` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT,
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 操作日志表
-- ============================================================
CREATE TABLE `sys_operation_log` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`      BIGINT       DEFAULT NULL COMMENT '操作用户ID',
  `username`     VARCHAR(64)  DEFAULT NULL COMMENT '操作用户名',
  `module`       VARCHAR(50)  DEFAULT NULL COMMENT '操作模块',
  `operation`    VARCHAR(100) DEFAULT NULL COMMENT '操作名称',
  `method`       VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
  `request_url`  VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
  `request_ip`   VARCHAR(50)  DEFAULT NULL COMMENT '请求IP',
  `request_body` TEXT         DEFAULT NULL COMMENT '请求参数',
  `response`     TEXT         DEFAULT NULL COMMENT '响应结果',
  `status`       TINYINT      DEFAULT 1 COMMENT '操作状态:0失败,1成功',
  `cost_time`    BIGINT       DEFAULT NULL COMMENT '耗时(ms)',
  `error_msg`    TEXT         DEFAULT NULL COMMENT '异常信息',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 司机位置实时表 (Redis为主,DB备份)
-- ============================================================
CREATE TABLE `driver_location` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT,
  `driver_id`   BIGINT        NOT NULL COMMENT '司机ID',
  `longitude`   DECIMAL(11,7) NOT NULL COMMENT '经度',
  `latitude`    DECIMAL(10,7) NOT NULL COMMENT '纬度',
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_driver_id` (`driver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机实时位置表';

-- ============================================================
-- 订单评价表
-- ============================================================
CREATE TABLE `order_comment` (
  `id`               BIGINT    NOT NULL AUTO_INCREMENT,
  `order_id`         BIGINT    NOT NULL COMMENT '订单ID',
  `passenger_id`     BIGINT    NOT NULL COMMENT '乘客ID',
  `driver_id`        BIGINT    NOT NULL COMMENT '司机ID',
  `score`            TINYINT   NOT NULL DEFAULT 5 COMMENT '评分1-5',
  `content`          VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  `tags`             VARCHAR(200) DEFAULT NULL COMMENT '标签(逗号分隔)',
  `create_time`      DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_driver_id` (`driver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- ============================================================
-- 初始化数据
-- ============================================================
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`) VALUES
('超级管理员', 'ROLE_ADMIN', '系统超级管理员'),
('运营人员', 'ROLE_OPERATOR', '系统运营人员'),
('乘客', 'ROLE_PASSENGER', '普通乘客用户'),
('司机', 'ROLE_DRIVER', '代驾司机');

-- 默认管理员账号 (密码: admin123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `email`, `status`) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin@daijia.com', 1);

INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 默认计费规则
INSERT INTO `fee_rule` (`rule_name`, `base_distance`, `base_fee`, `per_km_fee`, `per_minute_fee`,
  `waiting_fee`, `waiting_free_min`, `long_dis_threshold`, `long_dis_fee`, `platform_fee_rate`) VALUES
('标准计费规则', 3.00, 30.00, 3.00, 0.50, 1.00, 5, 50.00, 0.50, 0.20);

-- 初始化菜单
INSERT INTO `sys_menu` (`parent_id`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `permission`, `sort_order`) VALUES
(0, '系统管理', 1, '/system', NULL, 'Setting', NULL, 1),
(0, '订单管理', 1, '/order', NULL, 'List', NULL, 2),
(0, '司机管理', 1, '/driver', NULL, 'User', NULL, 3),
(0, '乘客管理', 1, '/passenger', NULL, 'Avatar', NULL, 4),
(0, '统计报表', 1, '/report', NULL, 'DataAnalysis', NULL, 5),
(1, '用户管理', 2, '/system/user', 'system/user/index', 'UserFilled', 'sys:user:list', 1),
(1, '角色管理', 2, '/system/role', 'system/role/index', 'UserFilled', 'sys:role:list', 2),
(1, '菜单管理', 2, '/system/menu', 'system/menu/index', 'Menu', 'sys:menu:list', 3),
(1, '操作日志', 2, '/system/log', 'system/log/index', 'Document', 'sys:log:list', 4),
(2, '订单列表', 2, '/order/list', 'order/list/index', NULL, 'order:list', 1),
(3, '司机列表', 2, '/driver/list', 'driver/list/index', NULL, 'driver:list', 1),
(3, '司机认证', 2, '/driver/auth', 'driver/auth/index', NULL, 'driver:auth', 2),
(5, '订单统计', 2, '/report/order', 'report/order/index', NULL, 'report:order', 1);

-- ============================================================
-- Seata AT模式 undo_log 表（分布式事务回滚日志）
-- 参与 GlobalTransactional 的服务数据库均需要此表
-- ============================================================
CREATE TABLE IF NOT EXISTS `undo_log` (
  `branch_id`     BIGINT       NOT NULL COMMENT '分支事务ID',
  `xid`           VARCHAR(128) NOT NULL COMMENT '全局事务ID',
  `context`       VARCHAR(128) NOT NULL COMMENT '执行上下文（序列化类型）',
  `rollback_info` LONGBLOB     NOT NULL COMMENT '回滚信息',
  `log_status`    INT          NOT NULL COMMENT '0正常,1全局完成',
  `log_created`   DATETIME(6)  NOT NULL COMMENT '创建时间',
  `log_modified`  DATETIME(6)  NOT NULL COMMENT '修改时间',
  UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='Seata AT模式回滚日志表';

-- refund_amount/refund_time 已在 CREATE TABLE payment_info 中定义，无需 ALTER
