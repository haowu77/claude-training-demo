-- =====================================================
-- 经理人看板数据库初始化脚本
-- Database: manager_dashboard
-- MySQL 8.0+
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS manager_dashboard
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE manager_dashboard;

-- =====================================================
-- 1. 看板表 (dashboard)
-- 存储用户创建的看板信息
-- =====================================================
DROP TABLE IF EXISTS dashboard;
CREATE TABLE dashboard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '看板名称',
    description VARCHAR(500) DEFAULT NULL COMMENT '看板描述',
    layout_config JSON DEFAULT NULL COMMENT '布局配置(JSON格式)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    created_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    updated_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='看板表';

-- =====================================================
-- 2. 组件表 (dashboard_component)
-- 存储看板中的各类组件(图表、指标卡等)
-- =====================================================
DROP TABLE IF EXISTS dashboard_component;
CREATE TABLE dashboard_component (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    dashboard_id BIGINT NOT NULL COMMENT '所属看板ID',
    group_id BIGINT DEFAULT NULL COMMENT '所属分组ID',
    name VARCHAR(100) NOT NULL COMMENT '组件名称',
    type VARCHAR(50) NOT NULL COMMENT '组件类型: line_chart, bar_chart, pie_chart, metric_card, table等',
    config JSON DEFAULT NULL COMMENT '组件配置(JSON格式)',
    data_source VARCHAR(100) DEFAULT NULL COMMENT '数据源标识',
    query_config JSON DEFAULT NULL COMMENT '查询配置(JSON格式)',
    position_x INT DEFAULT 0 COMMENT 'X坐标位置',
    position_y INT DEFAULT 0 COMMENT 'Y坐标位置',
    width INT DEFAULT 4 COMMENT '组件宽度(栅格单位)',
    height INT DEFAULT 3 COMMENT '组件高度(栅格单位)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    created_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    updated_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_dashboard_id (dashboard_id),
    INDEX idx_group_id (group_id),
    INDEX idx_type (type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='看板组件表';

-- =====================================================
-- 3. 分组表 (dashboard_group)
-- 用于对组件进行分组管理
-- =====================================================
DROP TABLE IF EXISTS dashboard_group;
CREATE TABLE dashboard_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    dashboard_id BIGINT NOT NULL COMMENT '所属看板ID',
    name VARCHAR(100) NOT NULL COMMENT '分组名称',
    description VARCHAR(500) DEFAULT NULL COMMENT '分组描述',
    collapsed TINYINT DEFAULT 0 COMMENT '是否折叠: 0-展开, 1-折叠',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    created_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    updated_by VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_dashboard_id (dashboard_id),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='看板分组表';

-- =====================================================
-- 4. 门店表 (store) - Mock数据表
-- 存储门店基本信息
-- =====================================================
DROP TABLE IF EXISTS store;
CREATE TABLE store (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    store_code VARCHAR(50) NOT NULL COMMENT '门店编码',
    store_name VARCHAR(100) NOT NULL COMMENT '门店名称',
    region VARCHAR(50) DEFAULT NULL COMMENT '所属区域',
    city VARCHAR(50) DEFAULT NULL COMMENT '所在城市',
    address VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    manager_name VARCHAR(50) DEFAULT NULL COMMENT '店长姓名',
    manager_phone VARCHAR(20) DEFAULT NULL COMMENT '店长电话',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-闭店, 1-营业中',
    open_date DATE DEFAULT NULL COMMENT '开业日期',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    UNIQUE KEY uk_store_code (store_code),
    INDEX idx_region (region),
    INDEX idx_city (city),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店表';

-- =====================================================
-- 5. 商品品类表 (product_category) - Mock数据表
-- 存储商品品类信息
-- =====================================================
DROP TABLE IF EXISTS product_category;
CREATE TABLE product_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    category_code VARCHAR(50) NOT NULL COMMENT '品类编码',
    category_name VARCHAR(100) NOT NULL COMMENT '品类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级品类ID, 0表示顶级',
    level INT DEFAULT 1 COMMENT '层级: 1-一级, 2-二级, 3-三级',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    UNIQUE KEY uk_category_code (category_code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_level (level),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品品类表';

-- =====================================================
-- 6. 销售数据表 (sales_data) - Mock数据表
-- 存储每日销售统计数据
-- =====================================================
DROP TABLE IF EXISTS sales_data;
CREATE TABLE sales_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    store_id BIGINT NOT NULL COMMENT '门店ID',
    category_id BIGINT DEFAULT NULL COMMENT '品类ID',
    sales_date DATE NOT NULL COMMENT '销售日期',
    sales_amount DECIMAL(15,2) DEFAULT 0.00 COMMENT '销售金额',
    sales_quantity INT DEFAULT 0 COMMENT '销售数量',
    order_count INT DEFAULT 0 COMMENT '订单数',
    customer_count INT DEFAULT 0 COMMENT '客户数',
    refund_amount DECIMAL(15,2) DEFAULT 0.00 COMMENT '退款金额',
    refund_count INT DEFAULT 0 COMMENT '退款单数',
    gross_profit DECIMAL(15,2) DEFAULT 0.00 COMMENT '毛利额',
    gross_profit_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '毛利率(%)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_store_id (store_id),
    INDEX idx_category_id (category_id),
    INDEX idx_sales_date (sales_date),
    INDEX idx_store_date (store_id, sales_date),
    INDEX idx_category_date (category_id, sales_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售数据表';

-- =====================================================
-- 初始化Mock数据
-- =====================================================

-- 插入示例看板
INSERT INTO dashboard (name, description, layout_config, status, sort_order, created_by) VALUES
('销售概览看板', '展示整体销售数据概况', '{"columns": 12, "rowHeight": 50}', 1, 1, 'system'),
('门店业绩看板', '各门店业绩对比分析', '{"columns": 12, "rowHeight": 50}', 1, 2, 'system'),
('品类分析看板', '商品品类销售分析', '{"columns": 12, "rowHeight": 50}', 1, 3, 'system');

-- 插入示例分组
INSERT INTO dashboard_group (dashboard_id, name, description, sort_order, created_by) VALUES
(1, '核心指标', '销售核心KPI指标', 1, 'system'),
(1, '趋势分析', '销售趋势图表', 2, 'system'),
(2, '门店排名', '门店业绩排名', 1, 'system'),
(3, '品类占比', '各品类销售占比', 1, 'system');

-- 插入示例组件
INSERT INTO dashboard_component (dashboard_id, group_id, name, type, config, position_x, position_y, width, height, created_by) VALUES
(1, 1, '今日销售额', 'metric_card', '{"unit": "元", "trend": true}', 0, 0, 3, 2, 'system'),
(1, 1, '今日订单数', 'metric_card', '{"unit": "单", "trend": true}', 3, 0, 3, 2, 'system'),
(1, 1, '今日客单价', 'metric_card', '{"unit": "元", "trend": true}', 6, 0, 3, 2, 'system'),
(1, 1, '今日毛利率', 'metric_card', '{"unit": "%", "trend": true}', 9, 0, 3, 2, 'system'),
(1, 2, '销售趋势图', 'line_chart', '{"xAxis": "date", "yAxis": "amount"}', 0, 2, 8, 4, 'system'),
(1, 2, '品类占比', 'pie_chart', '{"legend": true}', 8, 2, 4, 4, 'system'),
(2, 3, '门店销售排名', 'bar_chart', '{"horizontal": true}', 0, 0, 12, 5, 'system'),
(3, 4, '品类销售分布', 'pie_chart', '{"legend": true, "label": true}', 0, 0, 6, 5, 'system');

-- 插入示例门店数据
INSERT INTO store (store_code, store_name, region, city, address, manager_name, manager_phone, status, open_date) VALUES
('SH001', '上海南京路店', '华东', '上海', '上海市黄浦区南京东路100号', '张三', '13800138001', 1, '2020-01-01'),
('SH002', '上海淮海路店', '华东', '上海', '上海市徐汇区淮海中路200号', '李四', '13800138002', 1, '2020-03-15'),
('BJ001', '北京王府井店', '华北', '北京', '北京市东城区王府井大街88号', '王五', '13800138003', 1, '2019-06-01'),
('BJ002', '北京西单店', '华北', '北京', '北京市西城区西单北大街66号', '赵六', '13800138004', 1, '2019-09-20'),
('GZ001', '广州天河城店', '华南', '广州', '广州市天河区天河路208号', '陈七', '13800138005', 1, '2021-01-10'),
('GZ002', '广州北京路店', '华南', '广州', '广州市越秀区北京路168号', '周八', '13800138006', 1, '2021-05-01'),
('SZ001', '深圳华强北店', '华南', '深圳', '深圳市福田区华强北路1号', '吴九', '13800138007', 1, '2020-08-08'),
('HZ001', '杭州武林广场店', '华东', '杭州', '杭州市下城区武林广场21号', '郑十', '13800138008', 1, '2021-03-01');

-- 插入示例品类数据
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('CAT001', '食品饮料', 0, 1, 1, 1),
('CAT002', '日用百货', 0, 1, 2, 1),
('CAT003', '服装鞋帽', 0, 1, 3, 1),
('CAT004', '数码电器', 0, 1, 4, 1),
('CAT001001', '休闲零食', 1, 2, 1, 1),
('CAT001002', '饮料冲调', 1, 2, 2, 1),
('CAT001003', '粮油调味', 1, 2, 3, 1),
('CAT002001', '洗护用品', 2, 2, 1, 1),
('CAT002002', '清洁用品', 2, 2, 2, 1),
('CAT003001', '男装', 3, 2, 1, 1),
('CAT003002', '女装', 3, 2, 2, 1),
('CAT004001', '手机配件', 4, 2, 1, 1),
('CAT004002', '小家电', 4, 2, 2, 1);

-- 插入示例销售数据(最近7天)
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate) VALUES
-- 上海南京路店
(1, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 58000.00, 1200, 450, 380, 1200.00, 5, 12000.00, 20.69),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 62000.00, 1350, 480, 400, 800.00, 3, 13500.00, 21.77),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 55000.00, 1100, 420, 350, 1500.00, 6, 11000.00, 20.00),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 68000.00, 1500, 520, 430, 600.00, 2, 15000.00, 22.06),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 72000.00, 1600, 550, 460, 900.00, 4, 16500.00, 22.92),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 85000.00, 1800, 620, 520, 1100.00, 5, 19000.00, 22.35),
(1, 1, CURDATE(), 45000.00, 950, 320, 280, 500.00, 2, 10000.00, 22.22),
-- 北京王府井店
(3, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 65000.00, 1400, 500, 420, 1000.00, 4, 14000.00, 21.54),
(3, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 70000.00, 1550, 530, 450, 1200.00, 5, 15500.00, 22.14),
(3, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 60000.00, 1250, 460, 380, 800.00, 3, 13000.00, 21.67),
(3, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 75000.00, 1650, 580, 490, 1500.00, 6, 17000.00, 22.67),
(3, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 80000.00, 1750, 610, 510, 700.00, 3, 18500.00, 23.13),
(3, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 92000.00, 2000, 680, 570, 1300.00, 5, 21000.00, 22.83),
(3, 1, CURDATE(), 50000.00, 1050, 360, 300, 400.00, 2, 11500.00, 23.00),
-- 广州天河城店
(5, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 48000.00, 1000, 380, 320, 900.00, 4, 10000.00, 20.83),
(5, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 52000.00, 1100, 400, 340, 600.00, 2, 11500.00, 22.12),
(5, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 45000.00, 950, 360, 300, 1100.00, 5, 9500.00, 21.11),
(5, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 58000.00, 1250, 440, 370, 800.00, 3, 13000.00, 22.41),
(5, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 62000.00, 1350, 470, 400, 1000.00, 4, 14000.00, 22.58),
(5, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 75000.00, 1600, 540, 460, 700.00, 3, 17000.00, 22.67),
(5, 1, CURDATE(), 38000.00, 800, 280, 240, 300.00, 1, 8500.00, 22.37);
