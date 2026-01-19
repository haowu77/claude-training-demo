-- H2数据库Schema - 经理人看板

-- 门店表
CREATE TABLE IF NOT EXISTS store (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_code VARCHAR(50) NOT NULL COMMENT '门店编码',
    store_name VARCHAR(100) NOT NULL COMMENT '门店名称',
    region VARCHAR(50) COMMENT '所属区域',
    city VARCHAR(50) COMMENT '所在城市',
    address VARCHAR(255) COMMENT '详细地址',
    manager_name VARCHAR(50) COMMENT '店长姓名',
    manager_phone VARCHAR(20) COMMENT '店长电话',
    status INT DEFAULT 1 COMMENT '状态: 0-闭店, 1-营业中',
    open_date DATE COMMENT '开业日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
);

-- 商品品类表
CREATE TABLE IF NOT EXISTS product_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_code VARCHAR(50) NOT NULL COMMENT '品类编码',
    category_name VARCHAR(100) NOT NULL COMMENT '品类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级品类ID, 0表示顶级',
    level INT DEFAULT 1 COMMENT '层级: 1-一级, 2-二级, 3-三级',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
);

-- 看板表
CREATE TABLE IF NOT EXISTS dashboard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '看板名称',
    description VARCHAR(500) COMMENT '看板描述',
    layout_config CLOB COMMENT '布局配置(JSON格式)',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    user_id BIGINT COMMENT '用户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
);

-- 看板分组表
CREATE TABLE IF NOT EXISTS dashboard_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dashboard_id BIGINT NOT NULL COMMENT '所属看板ID',
    name VARCHAR(100) NOT NULL COMMENT '分组名称',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
);

-- 看板组件表
CREATE TABLE IF NOT EXISTS dashboard_component (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dashboard_id BIGINT NOT NULL COMMENT '所属看板ID',
    group_id BIGINT COMMENT '所属分组ID',
    name VARCHAR(100) NOT NULL COMMENT '组件名称',
    type VARCHAR(50) NOT NULL COMMENT '组件类型',
    config CLOB COMMENT '组件配置(JSON格式)',
    data_source VARCHAR(100) COMMENT '数据源标识',
    query_config CLOB COMMENT '查询配置(JSON格式)',
    position_x INT DEFAULT 0 COMMENT 'X坐标位置',
    position_y INT DEFAULT 0 COMMENT 'Y坐标位置',
    width INT DEFAULT 6 COMMENT '组件宽度(栅格单位)',
    height INT DEFAULT 4 COMMENT '组件高度(栅格单位)',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除'
);

-- 销售数据表
CREATE TABLE IF NOT EXISTS sales_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL COMMENT '门店ID',
    category_id BIGINT NOT NULL COMMENT '品类ID',
    sales_date DATE NOT NULL COMMENT '销售日期',
    sales_amount DECIMAL(12,2) DEFAULT 0 COMMENT '销售金额',
    sales_quantity INT DEFAULT 0 COMMENT '销售数量',
    order_count INT DEFAULT 0 COMMENT '订单数',
    customer_count INT DEFAULT 0 COMMENT '客户数',
    refund_amount DECIMAL(12,2) DEFAULT 0 COMMENT '退款金额',
    refund_count INT DEFAULT 0 COMMENT '退款单数',
    gross_profit DECIMAL(12,2) DEFAULT 0 COMMENT '毛利额',
    gross_profit_rate DECIMAL(5,2) DEFAULT 0 COMMENT '毛利率(%)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_store_code ON store(store_code);
CREATE INDEX IF NOT EXISTS idx_store_region ON store(region);
CREATE INDEX IF NOT EXISTS idx_category_parent ON product_category(parent_id);
CREATE INDEX IF NOT EXISTS idx_dashboard_user ON dashboard(user_id);
CREATE INDEX IF NOT EXISTS idx_component_dashboard ON dashboard_component(dashboard_id);
CREATE INDEX IF NOT EXISTS idx_sales_store_date ON sales_data(store_id, sales_date);
CREATE INDEX IF NOT EXISTS idx_sales_category_date ON sales_data(category_id, sales_date);
