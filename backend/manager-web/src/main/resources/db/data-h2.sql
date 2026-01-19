-- H2数据库初始数据 - 经理人看板Mock数据

-- 清空现有数据
DELETE FROM sales_data;
DELETE FROM dashboard_component;
DELETE FROM dashboard_group;
DELETE FROM dashboard;
DELETE FROM product_category;
DELETE FROM store;

-- 门店数据 (10家门店，分布在不同区域)
INSERT INTO store (store_code, store_name, region, city, address, manager_name, manager_phone, status, open_date) VALUES
('BJ001', '北京朝阳店', '华北区', '北京', '北京市朝阳区建国路88号', '张明', '13800138001', 1, '2020-01-15'),
('BJ002', '北京海淀店', '华北区', '北京', '北京市海淀区中关村大街1号', '李华', '13800138002', 1, '2020-03-20'),
('BJ003', '北京西城店', '华北区', '北京', '北京市西城区金融街7号', '王芳', '13800138003', 1, '2021-06-01'),
('SH001', '上海浦东店', '华东区', '上海', '上海市浦东新区陆家嘴环路100号', '陈强', '13800138004', 1, '2019-08-10'),
('SH002', '上海静安店', '华东区', '上海', '上海市静安区南京西路1266号', '刘洋', '13800138005', 1, '2020-11-25'),
('GZ001', '广州天河店', '华南区', '广州', '广州市天河区体育西路103号', '黄丽', '13800138006', 1, '2019-05-08'),
('GZ002', '广州越秀店', '华南区', '广州', '广州市越秀区中山五路33号', '周杰', '13800138007', 0, '2021-02-14'),
('SZ001', '深圳南山店', '华南区', '深圳', '深圳市南山区科技园南区', '吴婷', '13800138008', 1, '2020-07-18'),
('SZ002', '深圳福田店', '华南区', '深圳', '深圳市福田区CBD中心', '赵磊', '13800138009', 1, '2021-09-30'),
('HZ001', '杭州西湖店', '华东区', '杭州', '杭州市西湖区文三路508号', '孙娜', '13800138010', 1, '2020-04-12');

-- 商品品类数据 (三级品类结构)
-- 一级品类
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C01', '食品饮料', 0, 1, 1, 1),
('C02', '日用百货', 0, 1, 2, 1),
('C03', '服装鞋帽', 0, 1, 3, 1),
('C04', '数码电器', 0, 1, 4, 1),
('C05', '美妆个护', 0, 1, 5, 1);

-- 二级品类 - 食品饮料
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0101', '休闲零食', 1, 2, 1, 1),
('C0102', '饮料冲调', 1, 2, 2, 1),
('C0103', '粮油调味', 1, 2, 3, 1),
('C0104', '生鲜果蔬', 1, 2, 4, 1);

-- 二级品类 - 日用百货
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0201', '家居清洁', 2, 2, 1, 1),
('C0202', '厨房用品', 2, 2, 2, 1),
('C0203', '收纳整理', 2, 2, 3, 1);

-- 二级品类 - 服装鞋帽
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0301', '男装', 3, 2, 1, 1),
('C0302', '女装', 3, 2, 2, 1),
('C0303', '童装', 3, 2, 3, 1);

-- 二级品类 - 数码电器
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0401', '手机配件', 4, 2, 1, 1),
('C0402', '电脑配件', 4, 2, 2, 1),
('C0403', '小家电', 4, 2, 3, 1);

-- 二级品类 - 美妆个护
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0501', '护肤品', 5, 2, 1, 1),
('C0502', '彩妆', 5, 2, 2, 1),
('C0503', '个人护理', 5, 2, 3, 1);

-- 三级品类示例 (休闲零食下)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C010101', '坚果炒货', 6, 3, 1, 1),
('C010102', '糖果巧克力', 6, 3, 2, 1),
('C010103', '膨化食品', 6, 3, 3, 1),
('C010104', '饼干糕点', 6, 3, 4, 1);

-- 看板数据
INSERT INTO dashboard (name, description, layout_config, status, sort_order, created_by, user_id) VALUES
('销售概览', '展示整体销售数据和趋势', '{"columns": 12, "rowHeight": 80}', 1, 1, 'admin', 1),
('库存监控', '实时监控各门店库存状况', '{"columns": 12, "rowHeight": 80}', 1, 2, 'admin', 1),
('会员分析', '会员消费行为分析看板', '{"columns": 12, "rowHeight": 80}', 1, 3, 'admin', 1);

-- 看板组件数据 (销售概览看板)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(1, '今日销售额', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'sales_today', 0, 0, 3, 2, 1, 1, 'admin'),
(1, '今日订单数', 'metric_card', '{"unit": "单", "precision": 0, "trend": true}', 'orders_today', 3, 0, 3, 2, 1, 2, 'admin'),
(1, '今日客流', 'metric_card', '{"unit": "人", "precision": 0, "trend": true}', 'customers_today', 6, 0, 3, 2, 1, 3, 'admin'),
(1, '客单价', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'avg_order_amount', 9, 0, 3, 2, 1, 4, 'admin'),
(1, '销售趋势', 'line_chart', '{"xAxis": "date", "yAxis": "amount", "smooth": true}', 'sales_trend', 0, 2, 8, 4, 1, 5, 'admin'),
(1, '品类占比', 'pie_chart', '{"showLegend": true, "radius": ["40%", "70%"]}', 'category_sales', 8, 2, 4, 4, 1, 6, 'admin'),
(1, '门店排名', 'bar_chart', '{"direction": "horizontal", "showLabel": true}', 'store_ranking', 0, 6, 6, 4, 1, 7, 'admin'),
(1, '销售明细', 'table', '{"pagination": true, "pageSize": 10}', 'sales_detail', 6, 6, 6, 4, 1, 8, 'admin');

-- 销售数据 (最近30天，10个门店 × 5个一级品类)
-- 为了简化，这里只生成部分示例数据
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate) VALUES
-- 北京朝阳店 - 最近7天数据
(1, 1, DATEADD('DAY', -6, CURRENT_DATE), 28560.50, 856, 245, 198, 560.00, 3, 8568.15, 30.00),
(1, 1, DATEADD('DAY', -5, CURRENT_DATE), 32150.80, 965, 278, 225, 480.00, 2, 9645.24, 30.00),
(1, 1, DATEADD('DAY', -4, CURRENT_DATE), 29800.00, 894, 256, 208, 720.00, 4, 8940.00, 30.00),
(1, 1, DATEADD('DAY', -3, CURRENT_DATE), 35420.60, 1063, 305, 248, 350.00, 2, 10626.18, 30.00),
(1, 1, DATEADD('DAY', -2, CURRENT_DATE), 38950.20, 1169, 335, 272, 890.00, 5, 11685.06, 30.00),
(1, 1, DATEADD('DAY', -1, CURRENT_DATE), 42680.90, 1280, 367, 298, 420.00, 2, 12804.27, 30.00),
(1, 1, CURRENT_DATE, 18520.30, 556, 159, 129, 180.00, 1, 5556.09, 30.00),

-- 上海浦东店 - 最近7天数据
(4, 1, DATEADD('DAY', -6, CURRENT_DATE), 45680.00, 1370, 393, 319, 920.00, 5, 13704.00, 30.00),
(4, 1, DATEADD('DAY', -5, CURRENT_DATE), 48920.50, 1468, 421, 342, 680.00, 3, 14676.15, 30.00),
(4, 1, DATEADD('DAY', -4, CURRENT_DATE), 43560.80, 1307, 374, 304, 1050.00, 6, 13068.24, 30.00),
(4, 1, DATEADD('DAY', -3, CURRENT_DATE), 52180.40, 1565, 449, 365, 780.00, 4, 15654.12, 30.00),
(4, 1, DATEADD('DAY', -2, CURRENT_DATE), 56890.20, 1707, 489, 397, 1280.00, 7, 17067.06, 30.00),
(4, 1, DATEADD('DAY', -1, CURRENT_DATE), 61250.80, 1838, 527, 428, 560.00, 3, 18375.24, 30.00),
(4, 1, CURRENT_DATE, 28650.40, 860, 246, 200, 320.00, 2, 8595.12, 30.00),

-- 广州天河店 - 最近7天数据
(6, 1, DATEADD('DAY', -6, CURRENT_DATE), 38920.60, 1168, 335, 272, 780.00, 4, 11676.18, 30.00),
(6, 1, DATEADD('DAY', -5, CURRENT_DATE), 41560.80, 1247, 357, 290, 560.00, 3, 12468.24, 30.00),
(6, 1, DATEADD('DAY', -4, CURRENT_DATE), 36780.50, 1103, 316, 257, 920.00, 5, 11034.15, 30.00),
(6, 1, DATEADD('DAY', -3, CURRENT_DATE), 44890.20, 1347, 386, 314, 680.00, 3, 13467.06, 30.00),
(6, 1, DATEADD('DAY', -2, CURRENT_DATE), 48650.40, 1460, 418, 340, 1120.00, 6, 14595.12, 30.00),
(6, 1, DATEADD('DAY', -1, CURRENT_DATE), 52380.90, 1571, 450, 366, 480.00, 2, 15714.27, 30.00),
(6, 1, CURRENT_DATE, 24560.30, 737, 211, 171, 260.00, 1, 7368.09, 30.00),

-- 深圳南山店 - 最近7天数据
(8, 1, DATEADD('DAY', -6, CURRENT_DATE), 42580.00, 1277, 366, 297, 850.00, 4, 12774.00, 30.00),
(8, 1, DATEADD('DAY', -5, CURRENT_DATE), 45890.60, 1377, 395, 321, 620.00, 3, 13767.18, 30.00),
(8, 1, DATEADD('DAY', -4, CURRENT_DATE), 40120.80, 1204, 345, 280, 980.00, 5, 12036.24, 30.00),
(8, 1, DATEADD('DAY', -3, CURRENT_DATE), 49560.40, 1487, 426, 346, 720.00, 4, 14868.12, 30.00),
(8, 1, DATEADD('DAY', -2, CURRENT_DATE), 53890.20, 1617, 463, 376, 1180.00, 6, 16167.06, 30.00),
(8, 1, DATEADD('DAY', -1, CURRENT_DATE), 58120.50, 1744, 500, 406, 520.00, 3, 17436.15, 30.00),
(8, 1, CURRENT_DATE, 26890.80, 807, 231, 188, 290.00, 2, 8067.24, 30.00),

-- 杭州西湖店 - 最近7天数据
(10, 1, DATEADD('DAY', -6, CURRENT_DATE), 35680.50, 1070, 307, 249, 710.00, 4, 10704.15, 30.00),
(10, 1, DATEADD('DAY', -5, CURRENT_DATE), 38450.80, 1154, 331, 269, 530.00, 3, 11535.24, 30.00),
(10, 1, DATEADD('DAY', -4, CURRENT_DATE), 33890.00, 1017, 291, 237, 820.00, 4, 10167.00, 30.00),
(10, 1, DATEADD('DAY', -3, CURRENT_DATE), 41260.60, 1238, 355, 288, 610.00, 3, 12378.18, 30.00),
(10, 1, DATEADD('DAY', -2, CURRENT_DATE), 45120.20, 1354, 388, 315, 980.00, 5, 13536.06, 30.00),
(10, 1, DATEADD('DAY', -1, CURRENT_DATE), 48950.90, 1469, 421, 342, 440.00, 2, 14685.27, 30.00),
(10, 1, CURRENT_DATE, 22680.30, 680, 195, 158, 230.00, 1, 6804.09, 30.00),

-- 其他品类数据（日用百货）
(1, 2, DATEADD('DAY', -6, CURRENT_DATE), 12580.50, 378, 108, 88, 250.00, 1, 3774.15, 30.00),
(1, 2, DATEADD('DAY', -5, CURRENT_DATE), 14250.80, 428, 122, 99, 180.00, 1, 4275.24, 30.00),
(1, 2, DATEADD('DAY', -4, CURRENT_DATE), 13100.00, 393, 112, 91, 320.00, 2, 3930.00, 30.00),
(1, 2, DATEADD('DAY', -3, CURRENT_DATE), 15620.60, 469, 134, 109, 150.00, 1, 4686.18, 30.00),
(1, 2, DATEADD('DAY', -2, CURRENT_DATE), 17150.20, 515, 147, 120, 390.00, 2, 5145.06, 30.00),
(1, 2, DATEADD('DAY', -1, CURRENT_DATE), 18790.90, 564, 161, 131, 180.00, 1, 5637.27, 30.00),
(1, 2, CURRENT_DATE, 8150.30, 245, 70, 57, 80.00, 0, 2445.09, 30.00),

-- 服装鞋帽
(1, 3, DATEADD('DAY', -6, CURRENT_DATE), 8560.50, 86, 69, 56, 180.00, 1, 2996.18, 35.00),
(1, 3, DATEADD('DAY', -5, CURRENT_DATE), 9750.80, 98, 78, 63, 150.00, 1, 3412.78, 35.00),
(1, 3, DATEADD('DAY', -4, CURRENT_DATE), 8100.00, 81, 65, 53, 220.00, 1, 2835.00, 35.00),
(1, 3, DATEADD('DAY', -3, CURRENT_DATE), 10820.60, 108, 87, 70, 130.00, 1, 3787.21, 35.00),
(1, 3, DATEADD('DAY', -2, CURRENT_DATE), 12350.20, 124, 99, 80, 280.00, 2, 4322.57, 35.00),
(1, 3, DATEADD('DAY', -1, CURRENT_DATE), 13980.90, 140, 112, 91, 160.00, 1, 4893.32, 35.00),
(1, 3, CURRENT_DATE, 6050.30, 61, 48, 39, 70.00, 0, 2117.61, 35.00),

-- 数码电器
(1, 4, DATEADD('DAY', -6, CURRENT_DATE), 18560.50, 93, 74, 60, 380.00, 2, 3712.10, 20.00),
(1, 4, DATEADD('DAY', -5, CURRENT_DATE), 21250.80, 106, 85, 69, 280.00, 1, 4250.16, 20.00),
(1, 4, DATEADD('DAY', -4, CURRENT_DATE), 19100.00, 96, 76, 62, 420.00, 2, 3820.00, 20.00),
(1, 4, DATEADD('DAY', -3, CURRENT_DATE), 24620.60, 123, 99, 80, 350.00, 2, 4924.12, 20.00),
(1, 4, DATEADD('DAY', -2, CURRENT_DATE), 27150.20, 136, 109, 88, 520.00, 3, 5430.04, 20.00),
(1, 4, DATEADD('DAY', -1, CURRENT_DATE), 29790.90, 149, 119, 97, 380.00, 2, 5958.18, 20.00),
(1, 4, CURRENT_DATE, 12850.30, 64, 51, 42, 180.00, 1, 2570.06, 20.00),

-- 美妆个护
(1, 5, DATEADD('DAY', -6, CURRENT_DATE), 15860.50, 317, 190, 154, 320.00, 2, 6344.20, 40.00),
(1, 5, DATEADD('DAY', -5, CURRENT_DATE), 18050.80, 361, 217, 176, 240.00, 1, 7220.32, 40.00),
(1, 5, DATEADD('DAY', -4, CURRENT_DATE), 16200.00, 324, 194, 158, 380.00, 2, 6480.00, 40.00),
(1, 5, DATEADD('DAY', -3, CURRENT_DATE), 20320.60, 406, 244, 198, 280.00, 1, 8128.24, 40.00),
(1, 5, DATEADD('DAY', -2, CURRENT_DATE), 22750.20, 455, 273, 221, 450.00, 3, 9100.08, 40.00),
(1, 5, DATEADD('DAY', -1, CURRENT_DATE), 24890.90, 498, 299, 242, 320.00, 2, 9956.36, 40.00),
(1, 5, CURRENT_DATE, 10750.30, 215, 129, 105, 140.00, 1, 4300.12, 40.00);
