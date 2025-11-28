/*
 * 智慧园区资产管理系统数据库脚本（合并版）
 * 合并自 smart_park_asset.sql 与 smart_park_assetV1.0.sql，去除重复定义并保留完整结构及示例数据。
 */
CREATE DATABASE IF NOT EXISTS `smart_park_asset` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `smart_park_asset`;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for biz_asset_borrow
-- ----------------------------
DROP TABLE IF EXISTS `biz_asset_borrow`;
CREATE TABLE `biz_asset_borrow`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `borrow_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '领用单号',
  `asset_id` bigint NOT NULL COMMENT '资产ID',
  `borrower_id` bigint NOT NULL COMMENT '领用人ID',
  `dept_id` bigint NOT NULL COMMENT '领用部门ID',
  `purpose` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '领用用途',
  `borrow_date` date NOT NULL COMMENT '领用日期',
  `expected_return_date` date NULL DEFAULT NULL COMMENT '预计归还日期',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审批，1-已领用，2-已归还，3-已拒绝',
  `approver_id` bigint NULL DEFAULT NULL COMMENT '审批人ID',
  `approve_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `return_date` date NULL DEFAULT NULL COMMENT '实际归还日期',
  `return_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '归还备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `borrow_no`(`borrow_no`) USING BTREE,
  UNIQUE INDEX `uk_borrow_no`(`borrow_no`) USING BTREE,
  INDEX `idx_asset_id`(`asset_id`) USING BTREE,
  INDEX `idx_borrower_id`(`borrower_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '资产领用表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of biz_asset_borrow
-- ----------------------------
INSERT INTO `biz_asset_borrow` (`id`, `borrow_no`, `asset_id`, `borrower_id`, `dept_id`, `purpose`, `borrow_date`, `expected_return_date`, `status`, `approver_id`, `approve_time`, `return_date`, `return_remark`, `create_time`, `update_time`) VALUES
(1, 'BR20251108001', 1, 3, 2, '季度分享会演示', '2025-11-08', '2025-11-09', 1, 2, '2025-11-07 15:20:00', NULL, NULL, '2025-11-07 14:58:00', '2025-11-07 15:20:00'),
(2, 'BR20251025001', 2, 4, 3, '临时文件输出', '2025-10-25', '2025-10-26', 2, 2, '2025-10-24 09:00:00', '2025-10-26', '打印任务完成，设备完好', '2025-10-24 08:30:00', '2025-10-26 10:05:00'),
(3, 'BR20251102001', 6, 7, 4, '共享打印体验宣传', '2025-11-02', '2025-11-03', 2, 2, '2025-11-01 15:20:00', '2025-11-03', '按时归还并完成活动', '2025-11-01 12:00:00', '2025-11-03 10:10:00'),
(4, 'BR20251015001', 5, 8, 7, '园区夜间巡逻测试', '2025-10-15', '2025-10-16', 1, 1, '2025-10-14 16:30:00', NULL, NULL, '2025-10-14 15:40:00', '2025-10-15 09:00:00'),
(5, 'BR20251103001', 6, 7, 6, '员工培训材料打印', '2025-11-03', '2025-11-05', 0, NULL, NULL, NULL, NULL, '2025-11-02 09:40:00', '2025-11-02 09:40:00'),
(6, 'BR20251005001', 9, 3, 8, '图形渲染演示用机', '2025-10-05', '2025-10-12', 3, 2, '2025-10-04 15:00:00', NULL, '审批未通过，建议使用共享算力', '2025-10-04 14:30:00', '2025-10-05 10:20:00'),
(7, 'BR20250920001', 5, 8, 7, '巡逻路线优化试点', '2025-09-20', '2025-09-21', 2, 1, '2025-09-19 17:00:00', '2025-09-21', '按计划巡逻完成', '2025-09-19 14:15:00', '2025-09-21 13:45:00'),
(8, 'BR20251111001', 12, 10, 9, '客户演示备用机', '2025-11-11', '2025-11-12', 1, 2, '2025-11-10 16:10:00', NULL, NULL, '2025-11-10 14:05:00', '2025-11-11 09:00:00');

-- ----------------------------
-- Table structure for biz_asset_repair
-- ----------------------------
DROP TABLE IF EXISTS `biz_asset_repair`;
CREATE TABLE `biz_asset_repair`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `repair_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '维修单号',
  `asset_id` bigint NOT NULL COMMENT '资产ID',
  `reporter_id` bigint NOT NULL COMMENT '报修人ID',
  `dept_id` bigint NOT NULL COMMENT '报修部门ID',
  `fault_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '故障描述',
  `fault_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '故障图片',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审批，1-已通过，2-已拒绝，3-已派单，4-维修中，5-已完成，6-已确认',
  `approver_id` bigint NULL DEFAULT NULL COMMENT '审批人ID',
  `approve_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `approve_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审批意见',
  `assignee_id` bigint NULL DEFAULT NULL COMMENT '维修人员ID',
  `assign_time` datetime(0) NULL DEFAULT NULL COMMENT '派单时间',
  `repair_cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '维修费用',
  `repair_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '维修结果',
  `complete_time` datetime(0) NULL DEFAULT NULL COMMENT '完成时间',
  `confirm_time` datetime(0) NULL DEFAULT NULL COMMENT '确认时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `repair_no`(`repair_no`) USING BTREE,
  UNIQUE INDEX `uk_repair_no`(`repair_no`) USING BTREE,
  INDEX `idx_asset_id`(`asset_id`) USING BTREE,
  INDEX `idx_reporter_id`(`reporter_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '资产维修表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of biz_asset_repair
-- ----------------------------
INSERT INTO `biz_asset_repair` (`id`, `repair_no`, `asset_id`, `reporter_id`, `dept_id`, `fault_description`, `fault_image`, `status`, `approver_id`, `approve_time`, `approve_remark`, `assignee_id`, `assign_time`, `repair_cost`, `repair_result`, `complete_time`, `confirm_time`, `create_time`, `update_time`) VALUES
(1, 'RP20251107001', 1, 3, 2, '投影仪无法开机，指示灯闪烁', NULL, 5, 2, '2025-11-07 09:30:00', '允许维修，注意备件成本', 4, '2025-11-07 10:00:00', 320.00, '更换电源模块后恢复正常', '2025-11-08 16:30:00', NULL, '2025-11-07 09:05:00', '2025-11-08 16:30:00'),
(2, 'RP20251101001', 7, 10, 2, '叉车电池续航明显下降，需要检修', NULL, 4, 2, '2025-11-01 11:20:00', '安排维修人员现场检查', 4, '2025-11-01 14:00:00', 2800.00, NULL, NULL, NULL, '2025-11-01 10:30:00', '2025-11-01 14:00:00'),
(3, 'RP20251020001', 6, 7, 4, '打印机频繁卡纸影响培训资料输出', NULL, 6, 5, '2025-10-20 09:10:00', '已完成更换易损件', 4, '2025-10-20 11:00:00', 650.00, '更换搓纸轮后运行稳定', '2025-10-20 17:20:00', '2025-10-21 09:00:00', '2025-10-20 08:40:00', '2025-10-21 09:00:00'),
(4, 'RP20250912001', 5, 8, 7, '无人车左前轮传感器偶发故障', NULL, 3, 1, '2025-09-12 10:00:00', '批准派单，优先级高', 4, '2025-09-12 11:10:00', 5200.00, '更换传感器组件并升级固件', '2025-09-13 17:45:00', '2025-09-14 09:30:00', '2025-09-12 09:20:00', '2025-09-14 09:30:00'),
(5, 'RP20251105001', 4, 6, 3, '数据库服务器风扇噪音过大', NULL, 4, 3, '2025-11-05 13:30:00', '允许停机维护，注意数据备份', 4, '2025-11-05 15:00:00', 1800.00, NULL, NULL, NULL, '2025-11-05 12:40:00', '2025-11-05 15:00:00');

-- ----------------------------
-- Table structure for biz_asset_scrap
-- ----------------------------
DROP TABLE IF EXISTS `biz_asset_scrap`;
CREATE TABLE `biz_asset_scrap`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `scrap_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '报废单号',
  `asset_id` bigint NOT NULL COMMENT '资产ID',
  `applicant_id` bigint NOT NULL COMMENT '申请人ID',
  `dept_id` bigint NOT NULL COMMENT '申请部门ID',
  `scrap_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '报废原因',
  `estimated_value` decimal(10, 2) NULL DEFAULT NULL COMMENT '资产残值',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审批，1-已通过，2-已拒绝，3-已报废',
  `approver_id` bigint NULL DEFAULT NULL COMMENT '审批人ID',
  `approve_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `approve_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审批意见',
  `scrap_date` date NULL DEFAULT NULL COMMENT '报废日期',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `scrap_no`(`scrap_no`) USING BTREE,
  UNIQUE INDEX `uk_scrap_no`(`scrap_no`) USING BTREE,
  INDEX `idx_asset_id`(`asset_id`) USING BTREE,
  INDEX `idx_applicant_id`(`applicant_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '资产报废表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of biz_asset_scrap
-- ----------------------------
INSERT INTO `biz_asset_scrap` (`id`, `scrap_no`, `asset_id`, `applicant_id`, `dept_id`, `scrap_reason`, `estimated_value`, `status`, `approver_id`, `approve_time`, `approve_remark`, `scrap_date`, `create_time`, `update_time`) VALUES
(1, 'SC20251106001', 2, 2, 3, '打印机使用年限超过6年，故障频发，维修成本过高', 300.00, 3, 1, '2025-11-06 13:00:00', '同意报废，安排资产处置', '2025-11-07', '2025-11-06 11:20:00', '2025-11-07 09:15:00'),
(2, 'SC20251030001', 8, 6, 3, '硬件老化且能耗高，计划替换为云资源', 0.00, 1, 1, '2025-10-30 10:00:00', '批准退役并安排数据迁移', NULL, '2025-10-28 09:00:00', '2025-10-30 10:00:00'),
(3, 'SC20250915001', 7, 10, 2, '频繁故障影响仓库安全，需要集中报废', 500.00, 0, NULL, NULL, NULL, NULL, '2025-09-15 08:30:00', '2025-09-15 08:30:00'),
(4, 'SC20250801001', 12, 8, 9, '型号较旧，维护成本高，计划统一换新', 800.00, 0, NULL, NULL, NULL, NULL, '2025-08-01 14:00:00', '2025-08-01 14:00:00'),
(5, 'SC20250722001', 1, 3, 2, '投影仪亮度下降严重，多次维修无果', 200.00, 0, NULL, NULL, NULL, NULL, '2025-07-22 09:15:00', '2025-07-22 09:15:00');

-- ----------------------------
-- Table structure for biz_booking
-- ----------------------------
DROP TABLE IF EXISTS `biz_booking`;
CREATE TABLE `biz_booking`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `booking_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '预约单号',
  `asset_id` bigint NOT NULL COMMENT '资源ID',
  `user_id` bigint NOT NULL COMMENT '预约人ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '预约事项',
  `start_time` datetime(0) NOT NULL COMMENT '开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '结束时间',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待确认，1-已预约，2-已取消，3-已完成',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `booking_no`(`booking_no`) USING BTREE,
  UNIQUE INDEX `uk_booking_no`(`booking_no`) USING BTREE,
  INDEX `idx_asset_id`(`asset_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_asset_time`(`asset_id`, `start_time`, `end_time`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预约表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of biz_booking
-- ----------------------------
INSERT INTO `biz_booking` (`id`, `booking_no`, `asset_id`, `user_id`, `title`, `start_time`, `end_time`, `status`, `remark`, `create_time`, `update_time`) VALUES
(1, 'BK20251110001', 3, 2, '部门预算汇报会', '2025-11-10 09:00:00', '2025-11-10 11:00:00', 1, '技术部季度预算讨论', '2025-11-06 10:30:00', '2025-11-06 10:30:00'),
(2, 'BK20251112001', 3, 1, '招商推介会', '2025-11-12 14:00:00', '2025-11-12 17:00:00', 1, '邀请外部企业参观交流', '2025-11-06 11:15:00', '2025-11-06 11:15:00'),
(3, 'BK20251115001', 3, 6, '财务年终结算会', '2025-11-15 09:00:00', '2025-11-15 12:00:00', 1, '涉及敏感数据需加密网络', '2025-11-07 08:20:00', '2025-11-07 08:20:00'),
(4, 'BK20251118001', 6, 7, '新员工入职培训打印档', '2025-11-18 10:00:00', '2025-11-18 12:00:00', 0, '准备培训资料与胸卡', '2025-11-09 09:10:00', '2025-11-09 09:10:00'),
(5, 'BK20251106001', 11, 1, '智慧园区招商洽谈', '2025-11-06 15:00:00', '2025-11-06 17:30:00', 1, '多部门联合接待', '2025-11-04 09:00:00', '2025-11-04 09:00:00'),
(6, 'BK20251109001', 15, 4, '员工健康巡检日', '2025-11-09 08:30:00', '2025-11-09 11:30:00', 3, '为行政部员工集中体检', '2025-11-05 13:40:00', '2025-11-09 12:10:00'),
(7, 'BK20251030001', 5, 8, '巡逻路线模拟演练', '2025-10-30 19:00:00', '2025-10-30 22:00:00', 1, '测试夜间巡逻方案', '2025-10-28 16:00:00', '2025-10-28 16:00:00'),
(8, 'BK20250925001', 3, 7, '跨部门协作研讨会', '2025-09-25 13:30:00', '2025-09-25 16:00:00', 2, '因故改期，待重新安排', '2025-09-20 10:05:00', '2025-09-24 18:30:00');

-- ----------------------------
-- Table structure for biz_complaint
-- ----------------------------
DROP TABLE IF EXISTS `biz_complaint`;
CREATE TABLE `biz_complaint`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `complaint_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '投诉单号',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '投诉标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '投诉内容',
  `attachments` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '附件JSON',
  `priority` tinyint NULL DEFAULT 1 COMMENT '优先级：1-普通 2-紧急 3-严重',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已完成 3-已驳回',
  `applicant_user_id` bigint NOT NULL COMMENT '投诉人用户ID',
  `applicant_dept_id` bigint NULL DEFAULT NULL COMMENT '投诉人部门ID',
  `handler_user_id` bigint NULL DEFAULT NULL COMMENT '处理人用户ID',
  `handle_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '处理结果/批复',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `handle_time` datetime(0) NULL DEFAULT NULL COMMENT '处理完成时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_complaint_no`(`complaint_no`) USING BTREE,
  INDEX `idx_applicant`(`applicant_user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '员工投诉与建议表' ROW_FORMAT = Dynamic;

INSERT INTO `biz_complaint` (`id`, `complaint_no`, `title`, `content`, `attachments`, `priority`, `status`, `applicant_user_id`, `applicant_dept_id`, `handler_user_id`, `handle_result`, `remark`, `create_time`, `update_time`, `handle_time`) VALUES
(1, 'CP20251108001', '会议室空调故障', '行政楼三层会议室空调长时间不制冷，影响会议体验。', NULL, 2, 1, 3, 2, 5, NULL, '已安排稽查部跟进', '2025-11-06 11:30:00', '2025-11-06 12:10:00', NULL),
(2, 'CP20251109001', '共享打印排队过长', '培训季打资料的人太多，希望优化预约体验。', NULL, 1, 0, 7, 4, NULL, NULL, NULL, '2025-11-08 09:50:00', '2025-11-08 09:50:00', NULL),
(3, 'CP20251105001', '仓库叉车存在安全隐患', '叉车电池偶发断电，需要尽快安排检修或更换。', NULL, 3, 0, 10, 2, NULL, NULL, '请稽查部协助安全评估', '2025-11-05 14:10:00', '2025-11-05 14:10:00', NULL),
(4, 'CP20251028002', '宿舍区路灯晚上熄灭', '近期多次出现路灯提前熄灭的情况，存在安全隐患。', NULL, 2, 1, 8, 7, 9, '已安排电气维护组检查线路', NULL, '2025-10-28 22:15:00', '2025-10-29 09:30:00', '2025-10-29 09:30:00'),
(5, 'CP20251015001', '健康检测设备说明不足', '新上线的健康一体机缺少引导提示，员工不会使用。', NULL, 1, 0, 7, 4, NULL, NULL, '建议张贴操作流程', '2025-10-15 08:40:00', '2025-10-15 08:40:00', NULL),
(6, 'CP20250918001', '会议室预约冲突', '某日会议室出现双重预约，建议系统增加冲突提醒。', NULL, 2, 2, 6, 3, 5, '系统已调整为强校验并推送提醒', NULL, '2025-09-18 11:20:00', '2025-09-21 15:05:00', '2025-09-21 15:05:00');

-- ----------------------------
-- Table structure for biz_promotion_request
-- ----------------------------
DROP TABLE IF EXISTS `biz_promotion_request`;
CREATE TABLE `biz_promotion_request`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '晋升单号',
  `applicant_user_id` bigint NOT NULL COMMENT '申请人用户ID',
  `current_grade` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '当前职级',
  `target_grade` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '目标职级',
  `reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '晋升理由',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待投票 1-投票中 2-已通过 3-已驳回 4-已取消',
  `approve_votes` int NULL DEFAULT 0 COMMENT '赞成票',
  `reject_votes` int NULL DEFAULT 0 COMMENT '反对票',
  `required_votes` int NULL DEFAULT 7 COMMENT '需要票数（普通晋升固定7，高管晋升为实际人数）',
  `submit_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `decide_time` datetime(0) NULL DEFAULT NULL COMMENT '决议时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_request_no`(`request_no`) USING BTREE,
  INDEX `idx_applicant`(`applicant_user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '员工晋升申请表' ROW_FORMAT = Dynamic;

INSERT INTO `biz_promotion_request` (`id`, `request_no`, `applicant_user_id`, `current_grade`, `target_grade`, `reason`, `status`, `approve_votes`, `reject_votes`, `required_votes`, `submit_time`, `decide_time`) VALUES
(1, 'PRM20251108001', 3, 'A2', 'A3', '过去两个季度负责的项目均提前交付，希望晋升为技术工。', 0, 2, 1, 7, '2025-11-06 12:00:00', NULL),
(2, 'PRM20251109001', 6, 'A4', 'A5', '主持财务风控专项取得显著成果，提出晋升部门经理。', 1, 2, 0, 7, '2025-11-08 18:00:00', NULL),
(3, 'PRM20251028001', 7, 'A4', 'A5', '搭建全员培训平台，提升新人转正效率。', 0, 0, 0, 7, '2025-10-28 09:00:00', NULL),
(4, 'PRM20251104001', 7, 'A4', 'A5', '完成新员工训练营，建议晋升为部门副经理。', 0, 1, 0, 7, '2025-11-04 09:30:00', NULL),
(5, 'PRM20250920001', 8, 'A5', 'A6', '统筹运营调度中心，推动园区数字化升级。', 2, 6, 1, 9, '2025-09-20 10:00:00', '2025-10-05 15:20:00');

-- ----------------------------
-- Table structure for biz_promotion_vote
-- ----------------------------
DROP TABLE IF EXISTS `biz_promotion_vote`;
CREATE TABLE `biz_promotion_vote`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `promotion_id` bigint NOT NULL COMMENT '晋升申请ID',
  `voter_user_id` bigint NOT NULL COMMENT '投票人用户ID',
  `decision` tinyint NOT NULL COMMENT '投票结果：1-同意 0-拒绝',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '投票意见',
  `vote_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_promotion_voter`(`promotion_id`, `voter_user_id`) USING BTREE,
  INDEX `idx_promotion`(`promotion_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '晋升投票记录表' ROW_FORMAT = Dynamic;

INSERT INTO `biz_promotion_vote` (`id`, `promotion_id`, `voter_user_id`, `decision`, `remark`, `vote_time`) VALUES
(1, 1, 2, 1, '项目交付表现良好，建议晋升。', '2025-11-08 13:00:00'),
(2, 1, 5, 1, '综合能力达标，可以承担更多责任。', '2025-11-08 13:10:00'),
(3, 1, 6, 0, '尚需积累跨部门协作经验。', '2025-11-08 13:20:00'),
(4, 2, 1, 1, '推动财务内控升级，贡献明显。', '2025-11-09 09:00:00'),
(5, 2, 8, 1, '跨部门协同顺畅，支持晋升。', '2025-11-09 09:05:00'),
(6, 2, 5, 1, '对风控专项有直接贡献，同意晋升。', '2025-11-09 09:10:00'),
(7, 2, 7, 0, '建议再观察一个季度的团队管理效果。', '2025-11-09 09:15:00'),
(8, 4, 6, 1, '训练营反馈优秀，支持其承担更多管理职责。', '2025-11-05 14:20:00'),
(9, 5, 1, 1, '整体运营指标大幅改善，同意晋升。', '2025-10-01 09:30:00'),
(10, 5, 2, 1, '跨部门协同表现佳，赞成晋升。', '2025-10-01 09:40:00'),
(11, 5, 5, 1, '投诉响应效率显著提升，支持。', '2025-10-01 10:00:00'),
(12, 5, 6, 1, '数据看板建设完成度高，同意晋升。', '2025-10-01 10:10:00'),
(13, 5, 7, 1, '团队满意度提升，赞成。', '2025-10-01 10:15:00'),
(14, 5, 9, 0, '建议完善稽核联动策略后再晋升。', '2025-10-01 10:25:00'),
(15, 5, 3, 1, '对研发协作支持充分，表示同意。', '2025-10-01 10:30:00');

-- ----------------------------
-- Table structure for biz_purchase_request
-- ----------------------------
DROP TABLE IF EXISTS `biz_purchase_request`;
CREATE TABLE `biz_purchase_request`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '申购单号',
  `applicant_id` bigint NOT NULL COMMENT '申请人ID',
  `dept_id` bigint NOT NULL COMMENT '申请部门ID',
  `asset_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资产名称',
  `category_id` bigint NOT NULL COMMENT '资产分类ID',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '申购数量',
  `specification` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '规格要求',
  `purpose` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '申购用途',
  `estimated_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '预估价格',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审批，1-已通过，2-已拒绝，3-已采购',
  `approver_id` bigint NULL DEFAULT NULL COMMENT '审批人ID',
  `approve_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `approve_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审批意见',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `request_no`(`request_no`) USING BTREE,
  UNIQUE INDEX `uk_request_no`(`request_no`) USING BTREE,
  INDEX `idx_applicant_id`(`applicant_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '资产申购单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of biz_purchase_request
-- ----------------------------
INSERT INTO `biz_purchase_request` (`id`, `request_no`, `applicant_id`, `dept_id`, `asset_name`, `category_id`, `quantity`, `specification`, `purpose`, `estimated_price`, `status`, `approver_id`, `approve_time`, `approve_remark`, `create_time`, `update_time`) VALUES
(1, 'PR20251108001', 3, 2, '巡逻无人机', 1, 2, '4K高清摄像头，续航30分钟', '园区安防巡逻', 12000.00, 1, 2, '2025-11-07 10:30:00', '同意采购，纳入安防预算', '2025-11-06 15:20:00', '2025-11-07 10:30:00'),
(2, 'PR20251108002', 2, 2, '会议室拼接屏', 7, 1, '3x3拼接，支持HDMI输入', '提升客户接待展示效果', 35000.00, 0, NULL, NULL, NULL, '2025-11-08 09:15:00', '2025-11-08 09:15:00'),
(3, 'PR20251109001', 6, 3, '财务分析工作站', 2, 5, '32G内存，2TB NVMe', '年终结算分析使用', 56000.00, 0, NULL, NULL, NULL, '2025-11-09 10:20:00', '2025-11-09 10:20:00'),
(4, 'PR20251021001', 7, 6, '培训平板电脑', 2, 10, '10英寸触控屏，支持手写笔', '搭建线上培训课堂', 45000.00, 1, 5, '2025-10-21 14:00:00', '批准采购，列入培训预算', '2025-10-20 16:30:00', '2025-10-21 14:00:00'),
(5, 'PR20250905001', 8, 7, '园区巡逻摄像头', 1, 12, '支持AI识别与夜视', '扩展园区安防盲区', 96000.00, 1, 1, '2025-09-08 10:10:00', '批准采购并纳入安防专项', '2025-09-05 09:45:00', '2025-09-08 10:10:00'),
(6, 'PR20251102001', 7, 6, '健康活动礼包', 5, 200, '内含手册、体温贴、口罩', '配合健康巡检活动', 15000.00, 0, NULL, NULL, NULL, '2025-11-02 11:30:00', '2025-11-02 11:30:00'),
(7, 'PR20251001001', 6, 3, '档案室恒温除湿设备', 5, 2, '独立除湿+环境监测', '保障财务档案安全', 32000.00, 1, 1, '2025-10-05 09:30:00', '同意采购，列入维护预算', '2025-10-01 15:50:00', '2025-10-05 09:30:00');

-- ----------------------------
-- Table structure for sys_asset
-- ----------------------------
DROP TABLE IF EXISTS `sys_asset`;
CREATE TABLE `sys_asset`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `asset_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资产名称',
  `asset_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资产编号',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `dept_id` bigint NOT NULL COMMENT '所属部门ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '当前责任人ID',
  `specification` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '规格说明',
  `model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '型号',
  `purchase_date` date NULL DEFAULT NULL COMMENT '采购日期',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '采购价格',
  `status` tinyint NOT NULL COMMENT '状态：0-闲置，1-在用，2-维修中，3-报废',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '存放位置',
  `is_bookable` tinyint NULL DEFAULT 0 COMMENT '是否可预约：0-否，1-是',
  `warranty_period` int NULL DEFAULT NULL COMMENT '保修期（月）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `asset_code`(`asset_code`) USING BTREE,
  UNIQUE INDEX `uk_asset_code`(`asset_code`) USING BTREE,
  INDEX `idx_category_id`(`category_id`) USING BTREE,
  INDEX `idx_dept_id`(`dept_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '资产表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_asset
-- ----------------------------
INSERT INTO `sys_asset` (`id`, `asset_name`, `asset_code`, `category_id`, `dept_id`, `user_id`, `specification`, `model`, `purchase_date`, `price`, `status`, `location`, `is_bookable`, `warranty_period`, `create_time`, `update_time`) VALUES
(1, '会议室投影仪', 'AST001', 6, 2, 3, '4500流明，支持无线投屏', 'NEC-X1200', '2024-04-10', 6800.00, 1, '行政楼二层会议室', 1, 24, '2025-11-06 10:11:00', '2025-11-06 10:11:00'),
(2, '财务部激光打印机', 'AST002', 6, 3, NULL, 'A3幅面双面打印', 'HP-LJ5200', '2024-03-15', 5200.00, 0, '财务部资料室', 0, 18, '2025-11-06 10:11:00', '2025-11-06 10:11:00'),
(3, '行政楼大型会议室', 'AST003', 7, 1, NULL, '可容纳50人，配备视频会议系统', 'ROOM-A', '2023-12-01', 0.00, 1, '行政楼三层A区', 1, NULL, '2025-11-06 10:11:00', '2025-11-06 10:11:00'),
(4, '财务部核算服务器', 'AST004', 2, 3, 6, '双路至强、128G内存', 'Dell PowerEdge R750', '2022-11-01', 98000.00, 1, '财务中心机房', 0, 36, '2025-11-08 09:32:00', '2025-11-08 09:32:00'),
(5, '园区巡逻无人车', 'AST005', 1, 7, 8, '自动驾驶巡逻底盘，热成像摄像头', 'Guard-01', '2023-04-12', 150000.00, 1, '园区主干道路', 0, 18, '2025-11-08 09:32:00', '2025-11-08 09:32:00'),
(6, '共享打印中心设备', 'AST006', 6, 4, 7, '高速A3彩色一体机，支持云打印', 'Xerox-DC3100', '2024-01-05', 38000.00, 1, '行政楼一层打印间', 1, 24, '2025-11-08 09:32:00', '2025-11-08 09:32:00'),
(7, '仓储电动叉车', 'AST007', 1, 2, 10, '2吨电动叉车，配备防滑货叉', 'Toyota 8FB20', '2019-05-20', 68000.00, 2, '物流仓库B区', 0, 60, '2025-11-08 09:32:00', '2025-11-08 09:32:00'),
(8, '退役数据库服务器', 'AST008', 2, 3, 6, '上一代数据库服务器，能耗偏高', 'HP DL380 G7', '2016-08-15', 0.00, 3, '财务部旧机房', 0, 72, '2025-11-08 09:32:00', '2025-11-08 09:32:00'),
(9, '高性能图形工作站', 'AST009', 2, 8, 3, 'NVIDIA RTX 6000、64G内存', 'Lenovo P620', '2024-02-18', 42000.00, 1, '研发一部开放工位区', 0, 36, '2025-11-08 10:12:00', '2025-11-08 10:12:00'),
(10, '园区无人机充电桩', 'AST010', 1, 7, 8, '具备自动识别与快充功能', 'AirDock-XS', '2023-09-21', 38000.00, 1, '运营调度中心屋顶', 0, 24, '2025-11-08 10:12:00', '2025-11-08 10:12:00'),
(11, '多功能会议音视频系统', 'AST011', 7, 1, 2, '4K摄像头+拾音阵列+智能白板', 'Poly Studio X70', '2024-05-06', 68000.00, 1, '行政楼三层主会场', 0, 36, '2025-11-08 10:12:00', '2025-11-08 10:12:00'),
(12, '售后备用笔记本电脑', 'AST012', 3, 9, 10, '14寸，i7 16G 512G', 'ThinkPad X1 2024', '2024-07-12', 13800.00, 0, '研发二部设备柜', 0, 24, '2025-11-08 10:12:00', '2025-11-08 10:12:00'),
(13, '财务档案密集柜', 'AST013', 5, 3, 6, '四列电动密集架，含湿度监测', 'Huisen-ARCH', '2021-11-01', 56000.00, 1, '财务档案室', 0, 60, '2025-11-08 10:12:00', '2025-11-08 10:12:00'),
(14, '智能巡逻摄像头', 'AST014', 1, 7, 8, 'AI识别支持人脸与异常检测', 'Hikvision-PTZ', '2023-03-16', 22000.00, 1, '园区主出入口', 0, 36, '2025-11-08 10:12:00', '2025-11-08 10:12:00'),
(15, '员工健康检测一体机', 'AST015', 1, 4, 7, '支持血压、体温及健康问卷', 'iHealth-Pro', '2024-01-28', 32000.00, 1, '行政楼大厅', 1, 24, '2025-11-08 10:12:00', '2025-11-08 10:12:00');

-- ----------------------------
-- Table structure for sys_category
-- ----------------------------
DROP TABLE IF EXISTS `sys_category`;
CREATE TABLE `sys_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
  `category_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类编码',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `order_num` int NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '资产分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_category
-- ----------------------------
INSERT INTO `sys_category` VALUES (1, '设备', 0, 'CAT001', '各类设备', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (2, 'IT设备', 1, 'CAT002', 'IT相关设备', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (3, '笔记本电脑', 2, 'CAT003', '笔记本电脑', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (4, '台式机', 2, 'CAT004', '台式电脑', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (5, '办公设备', 1, 'CAT005', '办公相关设备', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (6, '打印机', 5, 'CAT006', '打印机设备', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (7, '会议室', 0, 'CAT007', '会议室资源', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (8, '大会议室', 7, 'CAT008', '大型会议室', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_category` VALUES (9, '小会议室', 7, 'CAT009', '小型会议室', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `dept_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '部门名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父部门ID，0表示顶级部门',
  `dept_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '部门编码',
  `leader_id` bigint NULL DEFAULT NULL COMMENT '部门负责人ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `order_num` int NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '部门表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (1, '园区管理部', 0, 'DEPT001', NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_dept` VALUES (2, '技术部', 1, 'DEPT002', NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_dept` VALUES (3, '财务部', 1, 'DEPT003', NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_dept` VALUES (4, '行政部', 1, 'DEPT004', NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_dept` VALUES (5, '稽查部', 1, 'DEPT005', NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_dept` VALUES (6, '人力资源部', 1, 'DEPT006', NULL, NULL, NULL, 6, 1, '2025-11-08 09:30:00', '2025-11-08 09:30:00');
INSERT INTO `sys_dept` VALUES (7, '运营服务部', 1, 'DEPT007', NULL, NULL, NULL, 7, 1, '2025-11-08 09:30:00', '2025-11-08 09:30:00');
INSERT INTO `sys_dept` VALUES (8, '技术部-研发一部', 2, 'DEPT00201', NULL, NULL, NULL, 8, 1, '2025-11-08 10:05:00', '2025-11-08 10:05:00');
INSERT INTO `sys_dept` VALUES (9, '技术部-研发二部', 2, 'DEPT00202', NULL, NULL, NULL, 9, 1, '2025-11-08 10:05:00', '2025-11-08 10:05:00');
INSERT INTO `sys_dept` VALUES (10, '运营服务调度中心', 7, 'DEPT00701', NULL, NULL, NULL, 10, 1, '2025-11-08 10:05:00', '2025-11-08 10:05:00');

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL COMMENT '操作用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作用户名',
  `operation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作类型',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '请求参数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作地点',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-失败，1-成功',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息',
  `duration` bigint NULL DEFAULT NULL COMMENT '执行时长（毫秒）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------
INSERT INTO `sys_log` VALUES (1, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 468, '2025-11-06 11:43:50');
INSERT INTO `sys_log` VALUES (2, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 86, '2025-11-06 11:43:52');
INSERT INTO `sys_log` VALUES (3, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 85, '2025-11-06 11:43:55');
INSERT INTO `sys_log` VALUES (4, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 88, '2025-11-06 11:44:57');
INSERT INTO `sys_log` VALUES (5, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 4, '2025-11-06 11:47:51');
INSERT INTO `sys_log` VALUES (6, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 7, '2025-11-06 11:48:01');
INSERT INTO `sys_log` VALUES (7, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 70, '2025-11-06 11:49:28');
INSERT INTO `sys_log` VALUES (8, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 0, '用户名或密码错误', 79, '2025-11-06 11:50:52');
INSERT INTO `sys_log` VALUES (9, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 1, NULL, 217, '2025-11-06 11:51:31');
INSERT INTO `sys_log` VALUES (10, NULL, 'anonymousUser', 'com.smartparkassetmanagementsystem.controller.AuthController.login', 'POST /api/auth/login', 'LoginRequest(username=admin, password=123456)', '127.0.0.1', NULL, 1, NULL, 576, '2025-11-07 23:57:10');
INSERT INTO `sys_log` VALUES (11, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetController.getAssetList', 'GET /api/asset/list', '1', '127.0.0.1', NULL, 1, NULL, 131, '2025-11-07 23:57:17');
INSERT INTO `sys_log` VALUES (12, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.PurchaseRequestController.getPurchaseRequestList', 'GET /api/asset/purchase/list', '1', '127.0.0.1', NULL, 1, NULL, 14, '2025-11-07 23:57:20');
INSERT INTO `sys_log` VALUES (13, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.PurchaseRequestController.getPurchaseRequestList', 'GET /api/asset/purchase/list', '1', '127.0.0.1', NULL, 1, NULL, 130, '2025-11-07 23:57:30');
INSERT INTO `sys_log` VALUES (14, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.PurchaseRequestController.getPurchaseRequestList', 'GET /api/asset/purchase/list', '1', '127.0.0.1', NULL, 1, NULL, 99, '2025-11-07 23:57:38');
INSERT INTO `sys_log` VALUES (15, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.PurchaseRequestController.getPurchaseRequestList', 'GET /api/asset/purchase/list', '1', '127.0.0.1', NULL, 1, NULL, 918, '2025-11-08 00:13:03');
INSERT INTO `sys_log` VALUES (16, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.PurchaseRequestController.getPurchaseRequestList', 'GET /api/asset/purchase/list', '1', '127.0.0.1', NULL, 1, NULL, 22, '2025-11-08 00:13:24');
INSERT INTO `sys_log` VALUES (17, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.PurchaseRequestController.getPurchaseRequestList', 'GET /api/asset/purchase/list', '1', '127.0.0.1', NULL, 1, NULL, 283, '2025-11-08 00:15:39');
INSERT INTO `sys_log` VALUES (18, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.CategoryController.getCategoryList', 'GET /api/asset/category/list', NULL, '127.0.0.1', NULL, 1, NULL, 285, '2025-11-08 00:15:39');
INSERT INTO `sys_log` VALUES (19, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetBorrowController.getBorrowList', 'GET /api/asset/borrow/list', '1', '127.0.0.1', NULL, 1, NULL, 10, '2025-11-08 00:15:40');
INSERT INTO `sys_log` VALUES (20, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetRepairController.getRepairList', 'GET /api/asset/repair/list', '1', '127.0.0.1', NULL, 1, NULL, 12, '2025-11-08 00:15:43');
INSERT INTO `sys_log` VALUES (21, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetScrapController.getScrapList', 'GET /api/asset/scrap/list', '1', '127.0.0.1', NULL, 1, NULL, 10, '2025-11-08 00:15:44');
INSERT INTO `sys_log` VALUES (22, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.BookingController.getBookingList', 'GET /api/booking/list', '1', '127.0.0.1', NULL, 1, NULL, 10, '2025-11-08 00:15:46');
INSERT INTO `sys_log` VALUES (23, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetController.getAssetList', 'GET /api/asset/list', '1', '127.0.0.1', NULL, 1, NULL, 7, '2025-11-08 00:15:47');
INSERT INTO `sys_log` VALUES (24, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetController.getAssetList', 'GET /api/asset/list', '1', '127.0.0.1', NULL, 1, NULL, 6, '2025-11-08 00:15:59');
INSERT INTO `sys_log` VALUES (25, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.BookingController.getBookingList', 'GET /api/booking/list', '1', '127.0.0.1', NULL, 1, NULL, 3, '2025-11-08 00:16:13');
INSERT INTO `sys_log` VALUES (26, 1, 'admin', 'com.smartparkassetmanagementsystem.controller.AssetController.getAssetList', 'GET /api/asset/list', '1', '127.0.0.1', NULL, 1, NULL, 3, '2025-11-08 00:16:14');

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `permission_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限编码',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父权限ID，0表示顶级',
  `type` tinyint NOT NULL COMMENT '类型：1-菜单，2-按钮/接口',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '路由路径（菜单类型）',
  `component` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '组件路径（菜单类型）',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图标',
  `api_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'API路径（按钮/接口类型）',
  `method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'HTTP方法（GET/POST/PUT/DELETE）',
  `order_num` int NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_permission_code`(`permission_code`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 55 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` VALUES (56, '仪表盘', 'dashboard', 0, 1, NULL, NULL, NULL, NULL, NULL, 0, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (57, '查看仪表盘', 'dashboard:view', 56, 2, NULL, NULL, NULL, '/api/dashboard/overview', 'GET', 0, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (1, '系统管理', 'system', 0, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (2, '用户管理', 'system:user', 1, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (3, '角色管理', 'system:role', 1, 1, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (4, '权限管理', 'system:permission', 1, 1, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (5, '部门管理', 'system:dept', 1, 1, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (6, '操作日志', 'system:log', 1, 1, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (58, 'AI 助手', 'system:assistant', 1, 1, NULL, NULL, NULL, NULL, NULL, 6, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (10, '查询用户列表', 'system:user:list', 2, 2, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (11, '新增用户', 'system:user:add', 2, 2, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (12, '编辑用户', 'system:user:edit', 2, 2, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (13, '删除用户', 'system:user:delete', 2, 2, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (14, '导入用户', 'system:user:import', 2, 2, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (15, '导出用户', 'system:user:export', 2, 2, NULL, NULL, NULL, NULL, NULL, 6, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (16, '分配角色', 'system:user:assignRole', 2, 2, NULL, NULL, NULL, NULL, NULL, 7, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (20, '查询角色列表', 'system:role:list', 3, 2, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (21, '新增角色', 'system:role:add', 3, 2, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (22, '编辑角色', 'system:role:edit', 3, 2, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (23, '删除角色', 'system:role:delete', 3, 2, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (24, '分配权限', 'system:role:assignPermission', 3, 2, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (30, '资产管理', 'asset', 0, 1, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (31, '资产分类', 'asset:category', 30, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (32, '资产档案', 'asset:asset', 30, 1, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (33, '资产申购', 'asset:purchase', 30, 1, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (34, '资产领用', 'asset:borrow', 30, 1, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (35, '资产维修', 'asset:repair', 30, 1, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (36, '资产报废', 'asset:scrap', 30, 1, NULL, NULL, NULL, NULL, NULL, 6, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (65, '资产台账', 'asset:ledger', 30, 1, NULL, NULL, NULL, NULL, NULL, 7, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (40, '查询资产列表', 'asset:list', 32, 2, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (41, '查看资产详情', 'asset:detail', 32, 2, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (42, '新增资产', 'asset:add', 32, 2, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (43, '编辑资产', 'asset:edit', 32, 2, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (44, '删除资产', 'asset:delete', 32, 2, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (45, '导入资产', 'asset:import', 32, 2, NULL, NULL, NULL, NULL, NULL, 6, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (46, '导出资产', 'asset:export', 32, 2, NULL, NULL, NULL, NULL, NULL, 7, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (66, '查看资产台账', 'asset:ledger:view', 65, 2, NULL, NULL, NULL, '/api/asset/ledger', 'GET', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (50, '预约管理', 'booking', 0, 1, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (51, '查询预约列表', 'booking:list', 50, 2, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (52, '创建预约', 'booking:add', 50, 2, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (53, '取消预约', 'booking:cancel', 50, 2, NULL, NULL, NULL, NULL, NULL, 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (54, '查看预约日历', 'booking:calendar', 50, 2, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (55, '我的预约', 'booking:my', 50, 2, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (61, '审批管理', 'workflow', 0, 1, NULL, NULL, NULL, NULL, NULL, 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (62, '审批中心', 'workflow:approval', 61, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (63, '查看审批待办', 'workflow:approval:view', 62, 2, NULL, NULL, NULL, '/api/approval/tasks', 'GET', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (64, '审批处理', 'workflow:approval:handle', 62, 2, NULL, NULL, NULL, '/api/approval/handle', 'POST', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (59, '查看 AI 助手', 'system:assistant:view', 58, 2, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (60, 'AI 对话', 'system:assistant:chat', 58, 2, NULL, NULL, NULL, '/api/assistant/chat', 'POST', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (70, '人力中心', 'hr', 0, 1, NULL, NULL, NULL, NULL, NULL, 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (71, '员工管理', 'hr:employee', 70, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (72, '查看员工列表', 'hr:employee:list', 71, 2, NULL, NULL, NULL, '/api/hr/employee/list', 'GET', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (73, '编辑员工信息', 'hr:employee:edit', 71, 2, NULL, NULL, NULL, '/api/hr/employee', 'POST', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (74, '查看个人档案', 'hr:employee:self', 71, 2, NULL, NULL, NULL, '/api/hr/employee/me', 'GET', 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (75, '职位体系', 'hr:position', 70, 1, NULL, NULL, NULL, NULL, NULL, 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (76, '查看职位列表', 'hr:position:list', 75, 2, NULL, NULL, NULL, '/api/hr/position/list', 'GET', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (77, '编辑职位', 'hr:position:edit', 75, 2, NULL, NULL, NULL, '/api/hr/position', 'POST', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (90, '投诉管理', 'complaint', 0, 1, NULL, NULL, NULL, NULL, NULL, 6, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (91, '投诉通道', 'complaint:center', 90, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (92, '提交投诉', 'complaint:submit', 91, 2, NULL, NULL, NULL, '/api/complaint', 'POST', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (93, '查看投诉列表', 'complaint:list', 91, 2, NULL, NULL, NULL, '/api/complaint/list', 'GET', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (94, '处理投诉', 'complaint:handle', 91, 2, NULL, NULL, NULL, '/api/complaint/{id}/handle', 'POST', 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (95, '晋升管理', 'promotion', 0, 1, NULL, NULL, NULL, NULL, NULL, 7, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (96, '晋升通道', 'promotion:center', 95, 1, NULL, NULL, NULL, NULL, NULL, 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (97, '提交晋升申请', 'promotion:apply', 96, 2, NULL, NULL, NULL, '/api/promotion', 'POST', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (98, '晋升审批列表', 'promotion:list', 96, 2, NULL, NULL, NULL, '/api/promotion/pending', 'GET', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (99, '晋升投票', 'promotion:vote', 96, 2, NULL, NULL, NULL, '/api/promotion/{id}/vote', 'POST', 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (100, '查看晋升详情', 'promotion:detail', 96, 2, NULL, NULL, NULL, '/api/promotion/{id}', 'GET', 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (101, '查询维修列表', 'asset:repair:list', 35, 2, NULL, NULL, NULL, '/api/asset/repair/list', 'GET', 1, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (102, '新增维修申请', 'asset:repair:add', 35, 2, NULL, NULL, NULL, '/api/asset/repair', 'POST', 2, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (103, '查看维修详情', 'asset:repair:detail', 35, 2, NULL, NULL, NULL, '/api/asset/repair/{id}', 'GET', 3, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (104, '审批维修申请', 'asset:repair:approve', 35, 2, NULL, NULL, NULL, '/api/asset/repair/{id}/approve', 'POST', 4, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (105, '派单', 'asset:repair:assign', 35, 2, NULL, NULL, NULL, '/api/asset/repair/{id}/assign', 'POST', 5, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (106, '接单', 'asset:repair:accept', 35, 2, NULL, NULL, NULL, '/api/asset/repair/{id}/accept', 'PUT', 6, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (107, '完成维修', 'asset:repair:complete', 35, 2, NULL, NULL, NULL, '/api/asset/repair/{id}/complete', 'POST', 7, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (108, '确认维修', 'asset:repair:confirm', 35, 2, NULL, NULL, NULL, '/api/asset/repair/{id}/confirm', 'POST', 8, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (109, '查看我的维修任务', 'asset:repair:my:list', 35, 2, NULL, NULL, NULL, '/api/asset/repair/my/list', 'GET', 9, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_permission` VALUES (110, '我的维修任务', 'asset:repair:my', 35, 2, NULL, NULL, NULL, '/api/asset/repair/my/list', 'GET', 10, 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '系统管理员', 'ADMIN', '系统管理员，拥有所有权限', 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_role` VALUES (2, '部门主管', 'MANAGER', '部门主管，负责审批和查看部门数据', 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_role` VALUES (3, '普通员工', 'USER', '普通员工，可以查询、预约、申领资产', 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');
INSERT INTO `sys_role` VALUES (4, '维修人员', 'REPAIR', '维修人员，负责处理维修工单', 1, '2025-11-06 10:10:37', '2025-11-06 10:10:37');

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_id`, `permission_id`) USING BTREE,
  INDEX `idx_role_id`(`role_id`) USING BTREE,
  INDEX `idx_permission_id`(`permission_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 89 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------
INSERT INTO `sys_role_permission` VALUES (1, 1, 1, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (2, 1, 2, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (3, 1, 3, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (4, 1, 4, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (5, 1, 5, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (6, 1, 6, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (7, 1, 10, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (8, 1, 11, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (9, 1, 12, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (10, 1, 13, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (11, 1, 14, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (12, 1, 15, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (13, 1, 16, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (14, 1, 20, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (15, 1, 21, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (16, 1, 22, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (17, 1, 23, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (18, 1, 24, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (19, 1, 30, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (20, 1, 31, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (21, 1, 32, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (22, 1, 33, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (23, 1, 34, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (24, 1, 35, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (25, 1, 36, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (26, 1, 40, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (27, 1, 41, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (28, 1, 42, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (29, 1, 43, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (30, 1, 44, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (31, 1, 45, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (32, 1, 46, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (33, 1, 50, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (34, 1, 51, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (35, 1, 52, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (36, 1, 53, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (37, 1, 54, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (38, 1, 55, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (39, 1, 56, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (40, 1, 57, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (64, 2, 30, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (65, 2, 32, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (66, 2, 33, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (67, 2, 34, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (68, 2, 35, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (69, 2, 36, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (70, 2, 40, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (71, 2, 41, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (72, 2, 50, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (73, 2, 51, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (74, 2, 54, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (75, 3, 32, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (76, 3, 33, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (77, 3, 34, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (78, 3, 35, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (79, 3, 36, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (80, 3, 40, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (81, 3, 41, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (82, 3, 50, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (83, 3, 51, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (84, 3, 52, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (85, 3, 53, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (86, 3, 55, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (87, 4, 35, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (88, 4, 40, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (89, 4, 41, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (149, 4, 101, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (150, 4, 103, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (151, 4, 106, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (152, 4, 107, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (153, 4, 108, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (154, 4, 109, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (90, 1, 58, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (91, 1, 59, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (92, 1, 60, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (93, 2, 59, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (94, 2, 60, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (95, 3, 59, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (96, 3, 60, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (97, 4, 59, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (98, 4, 60, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (99, 2, 57, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (100, 3, 57, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (101, 4, 57, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (110, 1, 61, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (111, 1, 62, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (112, 1, 63, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (113, 1, 64, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (114, 2, 61, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (115, 2, 62, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (116, 2, 63, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (117, 2, 64, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (118, 1, 65, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (119, 1, 66, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (120, 2, 65, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (121, 2, 66, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (122, 1, 70, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (123, 1, 71, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (124, 1, 72, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (125, 1, 73, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (126, 1, 74, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (127, 1, 75, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (128, 1, 76, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (129, 1, 77, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (130, 2, 70, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (131, 2, 71, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (132, 2, 72, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (133, 2, 74, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (134, 2, 75, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (135, 2, 76, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (136, 3, 74, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (137, 2, 67, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (138, 1, 90, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (139, 1, 91, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (140, 1, 92, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (141, 1, 93, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (142, 1, 94, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (143, 1, 95, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (144, 1, 96, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (145, 1, 97, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (146, 1, 98, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (147, 1, 99, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (148, 1, 100, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (155, 1, 101, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (156, 1, 102, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (157, 1, 103, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (158, 1, 104, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (159, 1, 105, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (160, 1, 106, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (161, 1, 107, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (162, 1, 108, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (163, 1, 109, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (168, 1, 110, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (164, 2, 101, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (169, 4, 110, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (170, 4, 10, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (165, 2, 103, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (166, 2, 104, '2025-11-06 10:10:37');
INSERT INTO `sys_role_permission` VALUES (167, 2, 105, '2025-11-06 10:10:37');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '加密密码',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '真实姓名',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  `grade_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '职级编码(A1-A9)',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE,
  INDEX `idx_dept_id`(`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '王金鹏', 1, 'A9', 'admin@example.com', '13800138000', 1, '2025-11-06 10:10:37', '2025-11-06 11:51:24');
INSERT INTO `sys_user` VALUES (2, 'manager', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '朱莉雅', 2, 'A5', 'manager@example.com', '13800138001', 1, '2025-11-06 10:10:37', '2025-11-06 11:51:40');
INSERT INTO `sys_user` VALUES (3, 'user', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '白朵朵', 2, 'A2', 'user@example.com', '13800138002', 1, '2025-11-06 10:10:37', '2025-11-06 11:51:41');
INSERT INTO `sys_user` VALUES (4, 'repair', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '加藤', 2, 'A3', 'repair@example.com', '13800138003', 1, '2025-11-06 10:10:37', '2025-11-06 11:51:42');
INSERT INTO `sys_user` VALUES (5, 'inspector', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '赵国安', 5, 'A6', 'inspector@example.com', '13800138004', 1, '2025-11-06 10:10:37', '2025-11-06 11:51:45');
INSERT INTO `sys_user` VALUES (6, 'finance01', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '刘琦', 3, 'A4', 'finance01@example.com', '13800138005', 1, '2025-11-08 09:31:00', '2025-11-08 09:31:00');
INSERT INTO `sys_user` VALUES (7, 'hr01', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '张悦', 6, 'A4', 'hr01@example.com', '13800138006', 1, '2025-11-08 09:31:00', '2025-11-08 09:31:00');
INSERT INTO `sys_user` VALUES (8, 'ops01', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '周灿', 7, 'A5', 'ops01@example.com', '13800138007', 1, '2025-11-08 09:31:00', '2025-11-08 09:31:00');
INSERT INTO `sys_user` VALUES (9, 'auditor', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '孙行', 5, 'A6', 'auditor@example.com', '13800138008', 1, '2025-11-08 09:31:00', '2025-11-08 09:31:00');
INSERT INTO `sys_user` VALUES (10, 'staff02', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '程云', 2, 'A3', 'staff02@example.com', '13800138009', 1, '2025-11-08 09:31:00', '2025-11-08 09:31:00');
INSERT INTO `sys_user` VALUES (11, 'planner', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '韩亦', 7, 'A4', 'planner@example.com', '13800138010', 1, '2025-11-08 10:15:00', '2025-11-08 10:15:00');
INSERT INTO `sys_user` VALUES (12, 'dispatcher', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '柳成', 10, 'A3', 'dispatcher@example.com', '13800138011', 1, '2025-11-08 10:15:00', '2025-11-08 10:15:00');
INSERT INTO `sys_user` VALUES (13, 'qa01', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '苏曼', 8, 'A3', 'qa01@example.com', '13800138012', 1, '2025-11-08 10:15:00', '2025-11-08 10:15:00');
INSERT INTO `sys_user` VALUES (14, 'finance02', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '叶芷', 3, 'A3', 'finance02@example.com', '13800138013', 1, '2025-11-08 10:15:00', '2025-11-08 10:15:00');
INSERT INTO `sys_user` VALUES (15, 'support02', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '顾林', 4, 'A2', 'support02@example.com', '13800138014', 1, '2025-11-08 10:15:00', '2025-11-08 10:15:00');
INSERT INTO `sys_user` VALUES (16, 'security01', '$2a$10$l8WAs71W2ZXZoChCnH6Xzu4V.MKF9g5amOkqhEXKfodZSNdJkWlAa', '罗衡', 7, 'A3', 'security01@example.com', '13800138015', 1, '2025-11-08 10:15:00', '2025-11-08 10:15:00');

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id`, `role_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_role_id`(`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, 1, '2025-11-06 10:10:37');
INSERT INTO `sys_user_role` VALUES (2, 2, 2, '2025-11-06 10:10:37');
INSERT INTO `sys_user_role` VALUES (3, 3, 3, '2025-11-06 10:10:37');
INSERT INTO `sys_user_role` VALUES (4, 4, 4, '2025-11-06 10:10:37');
INSERT INTO `sys_user_role` VALUES (5, 5, 2, '2025-11-06 10:10:37');
INSERT INTO `sys_user_role` VALUES (6, 6, 2, '2025-11-08 09:31:00');
INSERT INTO `sys_user_role` VALUES (7, 7, 2, '2025-11-08 09:31:00');
INSERT INTO `sys_user_role` VALUES (8, 8, 2, '2025-11-08 09:31:00');
INSERT INTO `sys_user_role` VALUES (9, 9, 2, '2025-11-08 09:31:00');
INSERT INTO `sys_user_role` VALUES (10, 10, 3, '2025-11-08 09:31:00');
INSERT INTO `sys_user_role` VALUES (11, 11, 2, '2025-11-08 10:15:00');
INSERT INTO `sys_user_role` VALUES (12, 12, 3, '2025-11-08 10:15:00');
INSERT INTO `sys_user_role` VALUES (13, 13, 3, '2025-11-08 10:15:00');
INSERT INTO `sys_user_role` VALUES (14, 14, 2, '2025-11-08 10:15:00');
INSERT INTO `sys_user_role` VALUES (15, 15, 3, '2025-11-08 10:15:00');
INSERT INTO `sys_user_role` VALUES (16, 16, 2, '2025-11-08 10:15:00');

-- ----------------------------
-- Human Resource tables
-- ----------------------------
DROP TABLE IF EXISTS `sys_position`;
CREATE TABLE `sys_position`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `position_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '职位名称',
  `grade_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '职位等级编码(A1-A9)',
  `grade_order` int NOT NULL COMMENT '等级排序，值越大职位越高',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '职位描述',
  `responsibility` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '岗位职责',
  `default_router` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '默认首页路由',
  `feature_flags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '功能开关（JSON）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_grade_code`(`grade_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '职位体系表' ROW_FORMAT = Dynamic;

INSERT INTO `sys_position` (`id`, `position_name`, `grade_code`, `grade_order`, `description`, `responsibility`, `default_router`, `feature_flags`, `create_time`, `update_time`) VALUES
(1, '学徒', 'A1', 1, '入门岗位，主要承担基础协助工作', '在师傅指导下完成辅助性任务，学习公司规范。', '/hr/my-profile', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(2, '助理', 'A2', 2, '能够独立完成常规性工作', '支持所在部门的日常业务，编写基础文档。', '/booking/my', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(3, '技术工', 'A3', 3, '掌握专业技能，承担具体交付', '围绕专业领域完成排产任务，为部门提供技术支持。', '/asset/borrow', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(4, '高级工程师', 'A4', 4, '负责复杂问题的解决方案', '牵头难题分析，指导下属并推动项目交付。', '/asset/repair', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(5, '部门经理', 'A5', 5, '统筹部门运营与人员管理', '制定目标、管控成本、协同跨部门资源。', '/asset/purchase', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(6, '事业部总监', 'A6', 6, '负责事业部战略与利润目标', '规划业务蓝图，审批关键项目，培养中层干部。', '/asset/ledger', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(7, '副总裁', 'A7', 7, '分管多个部门的运营与目标', '协调重大项目与资源，参与集团级战略讨论。', '/workflow/approval', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(8, '总裁', 'A8', 8, '全面负责公司经营指标', '制定年度经营计划，向董事会汇报，统筹执行。', '/system/dept', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(9, '董事长', 'A9', 9, '公司最高决策者', '决策公司发展战略，监督经营团队，并代表股东利益。', '/dashboard', NULL, '2025-11-06 10:10:37', '2025-11-06 10:10:37');

DROP TABLE IF EXISTS `sys_position_permission`;
CREATE TABLE `sys_position_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `position_id` bigint NOT NULL COMMENT '职位ID',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限编码',
  `scope` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'GLOBAL' COMMENT '权限范围 SELF/DEPT/GLOBAL',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_position_permission`(`position_id`, `permission_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '职位权限模板表' ROW_FORMAT = Dynamic;

INSERT INTO `sys_position_permission` (`id`, `position_id`, `permission_code`, `scope`, `create_time`, `update_time`) VALUES
(1, 1, 'hr:employee:self', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(2, 1, 'booking:my', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(3, 1, 'dashboard:view', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(10, 2, 'hr:employee:self', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(11, 2, 'booking:my', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(12, 2, 'asset:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(13, 2, 'asset:detail', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(14, 2, 'asset:borrow:list', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(15, 2, 'asset:borrow:add', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(20, 3, 'asset:borrow:list', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(21, 3, 'asset:borrow:detail', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(22, 3, 'asset:repair:list', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(23, 3, 'asset:repair:add', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(30, 4, 'asset:repair:detail', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(31, 4, 'asset:repair:complete', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(32, 4, 'asset:repair:confirm', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(33, 3, 'asset:repair:accept', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(34, 4, 'asset:repair:accept', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(40, 5, 'asset:borrow:approve', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(41, 5, 'asset:purchase:list', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(42, 5, 'asset:purchase:detail', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(43, 5, 'asset:purchase:add', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(44, 5, 'asset:purchase:approve', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(45, 5, 'asset:purchase:purchase', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(46, 5, 'asset:scrap:list', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(47, 5, 'asset:scrap:add', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(48, 5, 'asset:scrap:approve', 'DEPT', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(60, 6, 'asset:ledger:view', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(61, 6, 'booking:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(62, 6, 'booking:calendar', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(63, 6, 'workflow:approval:view', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(70, 7, 'workflow:approval:handle', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(71, 7, 'system:dept:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(72, 7, 'system:assistant:view', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(80, 8, 'system:user:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(81, 8, 'system:role:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(82, 8, 'system:permission:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(83, 8, 'system:log:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),

(90, 9, 'system:user:add', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(91, 9, 'system:user:edit', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(92, 9, 'system:user:delete', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(93, 9, 'system:role:add', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(94, 9, 'system:role:edit', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(95, 9, 'system:role:delete', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(96, 9, 'system:permission:add', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(97, 9, 'system:permission:edit', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(98, 9, 'system:permission:delete', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(99, 9, 'system:dept:add', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(100, 9, 'system:dept:edit', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(101, 9, 'system:dept:delete', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(102, 9, 'system:assistant:chat', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(103, 9, 'workflow:approval:view', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(104, 9, 'workflow:approval:handle', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(105, 1, 'complaint:submit', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(106, 1, 'promotion:apply', 'SELF', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(107, 5, 'promotion:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(108, 5, 'promotion:vote', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(109, 5, 'promotion:detail', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(110, 6, 'promotion:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(111, 6, 'promotion:vote', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(112, 6, 'promotion:detail', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(113, 7, 'promotion:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(114, 7, 'promotion:vote', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(115, 7, 'promotion:detail', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(116, 8, 'promotion:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(117, 8, 'promotion:vote', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(118, 8, 'promotion:detail', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(119, 9, 'complaint:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(120, 9, 'complaint:handle', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(121, 9, 'promotion:list', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(122, 9, 'promotion:vote', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(123, 9, 'promotion:detail', 'GLOBAL', '2025-11-06 10:10:37', '2025-11-06 10:10:37');

DROP TABLE IF EXISTS `sys_employee`;
CREATE TABLE `sys_employee`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `dept_id` bigint NOT NULL COMMENT '所属部门ID',
  `position_id` bigint NOT NULL COMMENT '职位ID',
  `grade_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '职位等级(A1-A9)',
  `direct_leader_id` bigint NULL DEFAULT NULL COMMENT '直属上级员工ID',
  `entry_date` date NULL DEFAULT NULL COMMENT '入职日期',
  `employment_status` tinyint NULL DEFAULT 1 COMMENT '在职状态：1-在职，0-离职',
  `monthly_salary` decimal(10,2) NULL DEFAULT NULL COMMENT '月薪(￥)',
  `currency` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'CNY' COMMENT '币种',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id`) USING BTREE,
  INDEX `idx_dept_id`(`dept_id`) USING BTREE,
  INDEX `idx_position_id`(`position_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '员工档案表' ROW_FORMAT = Dynamic;

INSERT INTO `sys_employee` (`id`, `user_id`, `dept_id`, `position_id`, `grade_code`, `direct_leader_id`, `entry_date`, `employment_status`, `monthly_salary`, `currency`, `remark`, `create_time`, `update_time`) VALUES
(1, 1, 1, 9, 'A9', NULL, '2018-03-01', 1, 52000.00, 'CNY', '公司创始人兼董事长', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(2, 2, 2, 5, 'A5', 1, '2020-06-15', 1, 22000.00, 'CNY', '技术部负责人', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(3, 3, 2, 2, 'A2', 2, '2023-08-01', 1, 8500.00, 'CNY', '技术部助理工程师', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(4, 4, 2, 3, 'A3', 2, '2022-02-10', 1, 9600.00, 'CNY', '设备维护工程师', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(5, 5, 5, 6, 'A6', 1, '2021-05-12', 1, 26000.00, 'CNY', '稽查部专员，负责投诉稽核', '2025-11-06 10:10:37', '2025-11-06 10:10:37'),
(6, 6, 3, 4, 'A4', 2, '2021-03-01', 1, 18000.00, 'CNY', '财务分析主管，负责内控项目', '2025-11-08 09:31:00', '2025-11-08 09:31:00'),
(7, 7, 6, 4, 'A4', 5, '2022-07-18', 1, 16800.00, 'CNY', '人力资源BP，统筹培训项目', '2025-11-08 09:31:00', '2025-11-08 09:31:00'),
(8, 8, 7, 5, 'A5', 1, '2019-11-25', 1, 21000.00, 'CNY', '运营服务部经理，负责园区运营', '2025-11-08 09:31:00', '2025-11-08 09:31:00'),
(9, 9, 5, 6, 'A6', 1, '2017-04-08', 1, 27500.00, 'CNY', '稽查部高级专员，负责投诉复核', '2025-11-08 09:31:00', '2025-11-08 09:31:00'),
(10, 10, 2, 3, 'A3', 2, '2024-05-06', 1, 9800.00, 'CNY', '仓储设备管理员，负责叉车维护', '2025-11-08 09:31:00', '2025-11-08 09:31:00'),
(11, 11, 7, 4, 'A4', 8, '2021-09-01', 1, 17600.00, 'CNY', '运营规划主管，负责活动策划与指标跟踪', '2025-11-08 10:15:00', '2025-11-08 10:15:00'),
(12, 12, 10, 3, 'A3', 8, '2022-04-16', 1, 10800.00, 'CNY', '调度主管，负责无人车与巡逻资源派发', '2025-11-08 10:15:00', '2025-11-08 10:15:00'),
(13, 13, 8, 3, 'A3', 2, '2023-03-10', 1, 11200.00, 'CNY', '研发质量工程师，负责质量验证', '2025-11-08 10:15:00', '2025-11-08 10:15:00'),
(14, 14, 3, 3, 'A3', 6, '2020-11-02', 1, 12800.00, 'CNY', '财务分析师，负责辅助预算与结算', '2025-11-08 10:15:00', '2025-11-08 10:15:00'),
(15, 15, 4, 2, 'A2', 4, '2023-12-18', 1, 7600.00, 'CNY', '行政支持专员，负责会议协调', '2025-11-08 10:15:00', '2025-11-08 10:15:00'),
(16, 16, 7, 3, 'A3', 8, '2022-06-22', 1, 11800.00, 'CNY', '安防协调员，负责巡逻设备运维', '2025-11-08 10:15:00', '2025-11-08 10:15:00');

SET FOREIGN_KEY_CHECKS = 1;
