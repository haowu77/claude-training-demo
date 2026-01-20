-- H2数据库初始数据 - 经理人看板Mock数据 (扩展版 ~3000条)

-- 清空现有数据
DELETE FROM sales_data;
DELETE FROM dashboard_component;
DELETE FROM dashboard_group;
DELETE FROM dashboard;
DELETE FROM product_category;
DELETE FROM store;

-- ==================== 门店数据 (50家门店) ====================
INSERT INTO store (store_code, store_name, region, city, address, manager_name, manager_phone, status, open_date) VALUES
-- 华北区 (15家)
('BJ001', '北京朝阳店', '华北区', '北京', '北京市朝阳区建国路88号', '张明', '13800138001', 1, '2020-01-15'),
('BJ002', '北京海淀店', '华北区', '北京', '北京市海淀区中关村大街1号', '李华', '13800138002', 1, '2020-03-20'),
('BJ003', '北京西城店', '华北区', '北京', '北京市西城区金融街7号', '王芳', '13800138003', 1, '2021-06-01'),
('BJ004', '北京东城店', '华北区', '北京', '北京市东城区王府井大街100号', '赵刚', '13800138004', 1, '2021-08-15'),
('BJ005', '北京丰台店', '华北区', '北京', '北京市丰台区方庄路18号', '钱伟', '13800138005', 1, '2022-01-10'),
('TJ001', '天津和平店', '华北区', '天津', '天津市和平区南京路189号', '孙丽', '13800138006', 1, '2020-05-20'),
('TJ002', '天津南开店', '华北区', '天津', '天津市南开区鞍山西道338号', '周强', '13800138007', 1, '2021-03-15'),
('TJ003', '天津河西店', '华北区', '天津', '天津市河西区友谊路50号', '吴娜', '13800138008', 1, '2022-06-01'),
('SJZ01', '石家庄长安店', '华北区', '石家庄', '石家庄市长安区中山东路218号', '郑波', '13800138009', 1, '2020-09-10'),
('SJZ02', '石家庄裕华店', '华北区', '石家庄', '石家庄市裕华区槐安东路136号', '王磊', '13800138010', 1, '2021-11-20'),
('TY001', '太原小店', '华北区', '太原', '太原市小店区长风街119号', '刘静', '13800138011', 1, '2021-04-15'),
('TY002', '太原杏花岭店', '华北区', '太原', '太原市杏花岭区府西街18号', '陈军', '13800138012', 1, '2022-02-28'),
('BD001', '保定莲池店', '华北区', '保定', '保定市莲池区东风中路1号', '杨帆', '13800138013', 1, '2021-07-10'),
('LF001', '廊坊广阳店', '华北区', '廊坊', '廊坊市广阳区新华路168号', '黄涛', '13800138014', 1, '2022-04-20'),
('QHD01', '秦皇岛海港店', '华北区', '秦皇岛', '秦皇岛市海港区文化路99号', '林小燕', '13800138015', 0, '2020-12-01'),

-- 华东区 (15家)
('SH001', '上海浦东店', '华东区', '上海', '上海市浦东新区陆家嘴环路100号', '陈强', '13800138016', 1, '2019-08-10'),
('SH002', '上海静安店', '华东区', '上海', '上海市静安区南京西路1266号', '刘洋', '13800138017', 1, '2020-11-25'),
('SH003', '上海徐汇店', '华东区', '上海', '上海市徐汇区漕溪北路88号', '马丽', '13800138018', 1, '2021-02-18'),
('SH004', '上海杨浦店', '华东区', '上海', '上海市杨浦区五角场789号', '徐峰', '13800138019', 1, '2021-09-08'),
('SH005', '上海闵行店', '华东区', '上海', '上海市闵行区莘庄镇沪闵路168号', '胡敏', '13800138020', 1, '2022-03-15'),
('HZ001', '杭州西湖店', '华东区', '杭州', '杭州市西湖区文三路508号', '孙娜', '13800138021', 1, '2020-04-12'),
('HZ002', '杭州拱墅店', '华东区', '杭州', '杭州市拱墅区莫干山路110号', '朱军', '13800138022', 1, '2021-06-20'),
('HZ003', '杭州滨江店', '华东区', '杭州', '杭州市滨江区江南大道588号', '高燕', '13800138023', 1, '2022-01-08'),
('NJ001', '南京玄武店', '华东区', '南京', '南京市玄武区中山路18号', '吕强', '13800138024', 1, '2020-07-25'),
('NJ002', '南京鼓楼店', '华东区', '南京', '南京市鼓楼区汉中路89号', '蒋红', '13800138025', 1, '2021-05-10'),
('SZ001', '苏州工业园店', '华东区', '苏州', '苏州市工业园区苏州大道东198号', '沈伟', '13800138026', 1, '2020-10-18'),
('SZ002', '苏州姑苏店', '华东区', '苏州', '苏州市姑苏区人民路538号', '韩梅', '13800138027', 1, '2021-12-05'),
('WX001', '无锡滨湖店', '华东区', '无锡', '无锡市滨湖区太湖大道888号', '唐杰', '13800138028', 1, '2021-03-22'),
('NB001', '宁波海曙店', '华东区', '宁波', '宁波市海曙区天一广场68号', '史芳', '13800138029', 1, '2022-05-15'),
('JH001', '金华婺城店', '华东区', '金华', '金华市婺城区八一南街366号', '何平', '13800138030', 0, '2021-08-28'),

-- 华南区 (12家)
('GZ001', '广州天河店', '华南区', '广州', '广州市天河区体育西路103号', '黄丽', '13800138031', 1, '2019-05-08'),
('GZ002', '广州越秀店', '华南区', '广州', '广州市越秀区中山五路33号', '周杰', '13800138032', 1, '2021-02-14'),
('GZ003', '广州番禺店', '华南区', '广州', '广州市番禺区万博CBD商业中心', '罗敏', '13800138033', 1, '2021-10-20'),
('GZ004', '广州白云店', '华南区', '广州', '广州市白云区云城西路888号', '谢涛', '13800138034', 1, '2022-04-08'),
('SZN01', '深圳南山店', '华南区', '深圳', '深圳市南山区科技园南区', '吴婷', '13800138035', 1, '2020-07-18'),
('SZN02', '深圳福田店', '华南区', '深圳', '深圳市福田区CBD中心', '赵磊', '13800138036', 1, '2021-09-30'),
('SZN03', '深圳罗湖店', '华南区', '深圳', '深圳市罗湖区东门商业步行街', '曹芳', '13800138037', 1, '2022-01-25'),
('SZN04', '深圳龙岗店', '华南区', '深圳', '深圳市龙岗区龙城广场', '袁刚', '13800138038', 1, '2022-06-18'),
('ZH001', '珠海香洲店', '华南区', '珠海', '珠海市香洲区情侣中路168号', '傅娟', '13800138039', 1, '2021-04-12'),
('DG001', '东莞南城店', '华南区', '东莞', '东莞市南城区鸿福路108号', '彭勇', '13800138040', 1, '2021-11-08'),
('FS001', '佛山禅城店', '华南区', '佛山', '佛山市禅城区祖庙路46号', '贾敏', '13800138041', 1, '2022-03-20'),
('HK001', '海口龙华店', '华南区', '海口', '海口市龙华区国贸大道38号', '任强', '13800138042', 0, '2020-11-15'),

-- 西南区 (8家)
('CD001', '成都锦江店', '西南区', '成都', '成都市锦江区春熙路118号', '蔡丽', '13800138043', 1, '2020-02-20'),
('CD002', '成都武侯店', '西南区', '成都', '成都市武侯区科华北路88号', '阎涛', '13800138044', 1, '2021-05-15'),
('CD003', '成都高新店', '西南区', '成都', '成都市高新区天府大道中段688号', '邹敏', '13800138045', 1, '2022-02-10'),
('CQ001', '重庆渝中店', '西南区', '重庆', '重庆市渝中区解放碑步行街', '潘军', '13800138046', 1, '2020-08-28'),
('CQ002', '重庆江北店', '西南区', '重庆', '重庆市江北区观音桥商圈', '范芳', '13800138047', 1, '2021-07-18'),
('KM001', '昆明五华店', '西南区', '昆明', '昆明市五华区南屏街88号', '游伟', '13800138048', 1, '2021-01-22'),
('GY001', '贵阳云岩店', '西南区', '贵阳', '贵阳市云岩区中华中路168号', '尹娜', '13800138049', 1, '2021-09-10'),
('NC001', '南昌东湖店', '西南区', '南昌', '南昌市东湖区八一大道358号', '田强', '13800138050', 1, '2022-05-28');

-- ==================== 商品品类数据 (30个品类，三级结构) ====================
-- 一级品类 (5个)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C01', '食品饮料', 0, 1, 1, 1),
('C02', '日用百货', 0, 1, 2, 1),
('C03', '服装鞋帽', 0, 1, 3, 1),
('C04', '数码电器', 0, 1, 4, 1),
('C05', '美妆个护', 0, 1, 5, 1);

-- 二级品类 - 食品饮料 (ID: 6-9)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0101', '休闲零食', 1, 2, 1, 1),
('C0102', '饮料冲调', 1, 2, 2, 1),
('C0103', '粮油调味', 1, 2, 3, 1),
('C0104', '生鲜果蔬', 1, 2, 4, 1);

-- 二级品类 - 日用百货 (ID: 10-12)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0201', '家居清洁', 2, 2, 1, 1),
('C0202', '厨房用品', 2, 2, 2, 1),
('C0203', '收纳整理', 2, 2, 3, 1);

-- 二级品类 - 服装鞋帽 (ID: 13-15)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0301', '男装', 3, 2, 1, 1),
('C0302', '女装', 3, 2, 2, 1),
('C0303', '童装', 3, 2, 3, 1);

-- 二级品类 - 数码电器 (ID: 16-18)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0401', '手机配件', 4, 2, 1, 1),
('C0402', '电脑配件', 4, 2, 2, 1),
('C0403', '小家电', 4, 2, 3, 1);

-- 二级品类 - 美妆个护 (ID: 19-21)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C0501', '护肤品', 5, 2, 1, 1),
('C0502', '彩妆', 5, 2, 2, 1),
('C0503', '个人护理', 5, 2, 3, 1);

-- 三级品类 - 休闲零食下 (ID: 22-25)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C010101', '坚果炒货', 6, 3, 1, 1),
('C010102', '糖果巧克力', 6, 3, 2, 1),
('C010103', '膨化食品', 6, 3, 3, 1),
('C010104', '饼干糕点', 6, 3, 4, 1);

-- 三级品类 - 饮料冲调下 (ID: 26-29)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C010201', '碳酸饮料', 7, 3, 1, 1),
('C010202', '果汁饮料', 7, 3, 2, 1),
('C010203', '茶饮料', 7, 3, 3, 1),
('C010204', '咖啡冲调', 7, 3, 4, 1);

-- 三级品类 - 生鲜果蔬下 (ID: 30)
INSERT INTO product_category (category_code, category_name, parent_id, level, sort_order, status) VALUES
('C010401', '新鲜蔬菜', 9, 3, 1, 1);

-- ==================== 看板分组数据 (5个分组) ====================
INSERT INTO dashboard_group (dashboard_id, name, sort_order, status) VALUES
(0, '销售分析', 1, 1),
(0, '库存管理', 2, 1),
(0, '会员运营', 3, 1),
(0, '门店管理', 4, 1),
(0, '数据报表', 5, 1);

-- ==================== 看板数据 (10个看板) ====================
INSERT INTO dashboard (name, description, layout_config, status, sort_order, created_by, user_id) VALUES
('销售概览', '展示整体销售数据和趋势', '{"columns": 12, "rowHeight": 80}', 1, 1, 'admin', 1),
('库存监控', '实时监控各门店库存状况', '{"columns": 12, "rowHeight": 80}', 1, 2, 'admin', 1),
('会员分析', '会员消费行为分析看板', '{"columns": 12, "rowHeight": 80}', 1, 3, 'admin', 1),
('门店排名', '各门店业绩排名对比', '{"columns": 12, "rowHeight": 80}', 1, 4, 'admin', 1),
('品类分析', '商品品类销售结构分析', '{"columns": 12, "rowHeight": 80}', 1, 5, 'admin', 1),
('毛利分析', '毛利率和毛利额趋势分析', '{"columns": 12, "rowHeight": 80}', 1, 6, 'admin', 1),
('客流分析', '门店客流和转化率分析', '{"columns": 12, "rowHeight": 80}', 1, 7, 'admin', 1),
('废弃分析', '商品废弃和损耗分析', '{"columns": 12, "rowHeight": 80}', 1, 8, 'admin', 1),
('周报看板', '每周销售数据汇总报表', '{"columns": 12, "rowHeight": 80}', 1, 9, 'admin', 1),
('月度总结', '月度经营数据总结看板', '{"columns": 12, "rowHeight": 80}', 1, 10, 'admin', 1);

-- ==================== 看板组件数据 (50个组件) ====================
-- 销售概览看板 (8个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(1, '今日销售额', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'sales_today', 0, 0, 3, 2, 1, 1, 'admin'),
(1, '今日订单数', 'metric_card', '{"unit": "单", "precision": 0, "trend": true}', 'orders_today', 3, 0, 3, 2, 1, 2, 'admin'),
(1, '今日客流', 'metric_card', '{"unit": "人", "precision": 0, "trend": true}', 'customers_today', 6, 0, 3, 2, 1, 3, 'admin'),
(1, '客单价', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'avg_order_amount', 9, 0, 3, 2, 1, 4, 'admin'),
(1, '销售趋势', 'line_chart', '{"xAxis": "date", "yAxis": "amount", "smooth": true}', 'sales_trend', 0, 2, 8, 4, 1, 5, 'admin'),
(1, '品类占比', 'pie_chart', '{"showLegend": true, "radius": ["40%", "70%"]}', 'category_sales', 8, 2, 4, 4, 1, 6, 'admin'),
(1, '门店排名', 'bar_chart', '{"direction": "horizontal", "showLabel": true}', 'store_ranking', 0, 6, 6, 4, 1, 7, 'admin'),
(1, '销售明细', 'table', '{"pagination": true, "pageSize": 10}', 'sales_detail', 6, 6, 6, 4, 1, 8, 'admin');

-- 库存监控看板 (5个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(2, '库存总量', 'metric_card', '{"unit": "件", "precision": 0}', 'inventory_total', 0, 0, 3, 2, 1, 1, 'admin'),
(2, '缺货商品数', 'metric_card', '{"unit": "个", "precision": 0, "alert": true}', 'out_of_stock', 3, 0, 3, 2, 1, 2, 'admin'),
(2, '库存周转率', 'gauge_chart', '{"max": 100, "unit": "%"}', 'turnover_rate', 6, 0, 3, 3, 1, 3, 'admin'),
(2, '库存分布', 'pie_chart', '{"showLegend": true}', 'inventory_dist', 9, 0, 3, 3, 1, 4, 'admin'),
(2, '库存预警列表', 'table', '{"pagination": true, "pageSize": 15}', 'inventory_alert', 0, 3, 12, 5, 1, 5, 'admin');

-- 会员分析看板 (5个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(3, '会员总数', 'metric_card', '{"unit": "人", "precision": 0, "trend": true}', 'member_total', 0, 0, 3, 2, 1, 1, 'admin'),
(3, '新增会员', 'metric_card', '{"unit": "人", "precision": 0, "trend": true}', 'new_members', 3, 0, 3, 2, 1, 2, 'admin'),
(3, '会员消费占比', 'metric_card', '{"unit": "%", "precision": 1}', 'member_ratio', 6, 0, 3, 2, 1, 3, 'admin'),
(3, '会员增长趋势', 'line_chart', '{"smooth": true}', 'member_trend', 0, 2, 6, 4, 1, 4, 'admin'),
(3, '会员等级分布', 'pie_chart', '{"showLegend": true}', 'member_level', 6, 2, 6, 4, 1, 5, 'admin');

-- 门店排名看板 (5个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(4, '销售额TOP10', 'bar_chart', '{"direction": "horizontal"}', 'top_sales', 0, 0, 6, 4, 1, 1, 'admin'),
(4, '毛利TOP10', 'bar_chart', '{"direction": "horizontal"}', 'top_profit', 6, 0, 6, 4, 1, 2, 'admin'),
(4, '客流TOP10', 'bar_chart', '{"direction": "horizontal"}', 'top_traffic', 0, 4, 6, 4, 1, 3, 'admin'),
(4, '客单价TOP10', 'bar_chart', '{"direction": "horizontal"}', 'top_avg_price', 6, 4, 6, 4, 1, 4, 'admin'),
(4, '门店综合排名', 'table', '{"pagination": true}', 'store_rank_detail', 0, 8, 12, 4, 1, 5, 'admin');

-- 品类分析看板 (5个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(5, '一级品类销售占比', 'pie_chart', '{"showLegend": true}', 'cat1_sales', 0, 0, 4, 4, 1, 1, 'admin'),
(5, '品类销售趋势', 'line_chart', '{"multiLine": true}', 'cat_trend', 4, 0, 8, 4, 1, 2, 'admin'),
(5, '品类毛利对比', 'bar_chart', '{"direction": "vertical"}', 'cat_profit', 0, 4, 6, 4, 1, 3, 'admin'),
(5, '品类增长排名', 'bar_chart', '{"direction": "horizontal"}', 'cat_growth', 6, 4, 6, 4, 1, 4, 'admin'),
(5, '品类明细表', 'table', '{"pagination": true}', 'cat_detail', 0, 8, 12, 4, 1, 5, 'admin');

-- 毛利分析看板 (5个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(6, '总毛利额', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'total_profit', 0, 0, 3, 2, 1, 1, 'admin'),
(6, '平均毛利率', 'metric_card', '{"unit": "%", "precision": 2}', 'avg_profit_rate', 3, 0, 3, 2, 1, 2, 'admin'),
(6, '毛利率仪表盘', 'gauge_chart', '{"max": 50, "unit": "%"}', 'profit_gauge', 6, 0, 3, 3, 1, 3, 'admin'),
(6, '毛利趋势', 'line_chart', '{"smooth": true}', 'profit_trend', 0, 3, 8, 4, 1, 4, 'admin'),
(6, '门店毛利排名', 'bar_chart', '{"direction": "horizontal"}', 'store_profit_rank', 8, 3, 4, 4, 1, 5, 'admin');

-- 客流分析看板 (5个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(7, '今日客流', 'metric_card', '{"unit": "人", "precision": 0, "trend": true}', 'traffic_today', 0, 0, 3, 2, 1, 1, 'admin'),
(7, '转化率', 'metric_card', '{"unit": "%", "precision": 2}', 'conversion_rate', 3, 0, 3, 2, 1, 2, 'admin'),
(7, '客流趋势', 'line_chart', '{"smooth": true}', 'traffic_trend', 0, 2, 8, 4, 1, 3, 'admin'),
(7, '时段客流分布', 'bar_chart', '{"direction": "vertical"}', 'hourly_traffic', 8, 2, 4, 4, 1, 4, 'admin'),
(7, '门店客流对比', 'bar_chart', '{"direction": "horizontal"}', 'store_traffic', 0, 6, 12, 4, 1, 5, 'admin');

-- 废弃分析看板 (4个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(8, '废弃金额', 'metric_card', '{"unit": "元", "precision": 2}', 'waste_amount', 0, 0, 3, 2, 1, 1, 'admin'),
(8, '废弃率', 'metric_card', '{"unit": "%", "precision": 2}', 'waste_rate', 3, 0, 3, 2, 1, 2, 'admin'),
(8, '废弃趋势', 'line_chart', '{"smooth": true}', 'waste_trend', 0, 2, 8, 4, 1, 3, 'admin'),
(8, '品类废弃分布', 'pie_chart', '{"showLegend": true}', 'waste_by_cat', 8, 2, 4, 4, 1, 4, 'admin');

-- 周报看板 (4个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(9, '本周销售额', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'week_sales', 0, 0, 3, 2, 1, 1, 'admin'),
(9, '周环比', 'metric_card', '{"unit": "%", "precision": 2}', 'week_growth', 3, 0, 3, 2, 1, 2, 'admin'),
(9, '每日销售趋势', 'bar_chart', '{"direction": "vertical"}', 'daily_sales', 0, 2, 8, 4, 1, 3, 'admin'),
(9, '周度汇总表', 'table', '{"pagination": false}', 'week_summary', 8, 2, 4, 4, 1, 4, 'admin');

-- 月度总结看板 (4个组件)
INSERT INTO dashboard_component (dashboard_id, name, type, config, data_source, position_x, position_y, width, height, status, sort_order, created_by) VALUES
(10, '本月销售额', 'metric_card', '{"unit": "元", "precision": 2, "trend": true}', 'month_sales', 0, 0, 3, 2, 1, 1, 'admin'),
(10, '月环比', 'metric_card', '{"unit": "%", "precision": 2}', 'month_growth', 3, 0, 3, 2, 1, 2, 'admin'),
(10, '月度销售趋势', 'line_chart', '{"smooth": true}', 'month_trend', 0, 2, 8, 4, 1, 3, 'admin'),
(10, '月度KPI达成', 'gauge_chart', '{"max": 120, "unit": "%"}', 'kpi_achieve', 8, 2, 4, 4, 1, 4, 'admin');

-- ==================== 销售数据 (~2000条) ====================
-- 为50个门店 × 5个一级品类 × 近8天 = ~2000条数据

-- 门店1-10 数据
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate) VALUES
-- 门店1 北京朝阳店
(1, 1, DATEADD('DAY', -7, CURRENT_DATE), 28560.50, 856, 245, 198, 560.00, 3, 8568.15, 30.00),
(1, 1, DATEADD('DAY', -6, CURRENT_DATE), 32150.80, 965, 278, 225, 480.00, 2, 9645.24, 30.00),
(1, 1, DATEADD('DAY', -5, CURRENT_DATE), 29800.00, 894, 256, 208, 720.00, 4, 8940.00, 30.00),
(1, 1, DATEADD('DAY', -4, CURRENT_DATE), 35420.60, 1063, 305, 248, 350.00, 2, 10626.18, 30.00),
(1, 1, DATEADD('DAY', -3, CURRENT_DATE), 38950.20, 1169, 335, 272, 890.00, 5, 11685.06, 30.00),
(1, 1, DATEADD('DAY', -2, CURRENT_DATE), 42680.90, 1280, 367, 298, 420.00, 2, 12804.27, 30.00),
(1, 1, DATEADD('DAY', -1, CURRENT_DATE), 45120.30, 1354, 388, 315, 380.00, 2, 13536.09, 30.00),
(1, 1, CURRENT_DATE, 18520.30, 556, 159, 129, 180.00, 1, 5556.09, 30.00),
(1, 2, DATEADD('DAY', -7, CURRENT_DATE), 12580.50, 378, 108, 88, 250.00, 1, 3774.15, 30.00),
(1, 2, DATEADD('DAY', -6, CURRENT_DATE), 14250.80, 428, 122, 99, 180.00, 1, 4275.24, 30.00),
(1, 2, DATEADD('DAY', -5, CURRENT_DATE), 13100.00, 393, 112, 91, 320.00, 2, 3930.00, 30.00),
(1, 2, DATEADD('DAY', -4, CURRENT_DATE), 15620.60, 469, 134, 109, 150.00, 1, 4686.18, 30.00),
(1, 2, DATEADD('DAY', -3, CURRENT_DATE), 17150.20, 515, 147, 120, 390.00, 2, 5145.06, 30.00),
(1, 2, DATEADD('DAY', -2, CURRENT_DATE), 18790.90, 564, 161, 131, 180.00, 1, 5637.27, 30.00),
(1, 2, DATEADD('DAY', -1, CURRENT_DATE), 19850.30, 596, 170, 138, 210.00, 1, 5955.09, 30.00),
(1, 2, CURRENT_DATE, 8150.30, 245, 70, 57, 80.00, 0, 2445.09, 30.00),
(1, 3, DATEADD('DAY', -7, CURRENT_DATE), 8560.50, 86, 69, 56, 180.00, 1, 2996.18, 35.00),
(1, 3, DATEADD('DAY', -6, CURRENT_DATE), 9750.80, 98, 78, 63, 150.00, 1, 3412.78, 35.00),
(1, 3, DATEADD('DAY', -5, CURRENT_DATE), 8100.00, 81, 65, 53, 220.00, 1, 2835.00, 35.00),
(1, 3, DATEADD('DAY', -4, CURRENT_DATE), 10820.60, 108, 87, 70, 130.00, 1, 3787.21, 35.00),
(1, 3, DATEADD('DAY', -3, CURRENT_DATE), 12350.20, 124, 99, 80, 280.00, 2, 4322.57, 35.00),
(1, 3, DATEADD('DAY', -2, CURRENT_DATE), 13980.90, 140, 112, 91, 160.00, 1, 4893.32, 35.00),
(1, 3, DATEADD('DAY', -1, CURRENT_DATE), 14850.30, 149, 119, 97, 190.00, 1, 5197.61, 35.00),
(1, 3, CURRENT_DATE, 6050.30, 61, 48, 39, 70.00, 0, 2117.61, 35.00),
(1, 4, DATEADD('DAY', -7, CURRENT_DATE), 18560.50, 93, 74, 60, 380.00, 2, 3712.10, 20.00),
(1, 4, DATEADD('DAY', -6, CURRENT_DATE), 21250.80, 106, 85, 69, 280.00, 1, 4250.16, 20.00),
(1, 4, DATEADD('DAY', -5, CURRENT_DATE), 19100.00, 96, 76, 62, 420.00, 2, 3820.00, 20.00),
(1, 4, DATEADD('DAY', -4, CURRENT_DATE), 24620.60, 123, 99, 80, 350.00, 2, 4924.12, 20.00),
(1, 4, DATEADD('DAY', -3, CURRENT_DATE), 27150.20, 136, 109, 88, 520.00, 3, 5430.04, 20.00),
(1, 4, DATEADD('DAY', -2, CURRENT_DATE), 29790.90, 149, 119, 97, 380.00, 2, 5958.18, 20.00),
(1, 4, DATEADD('DAY', -1, CURRENT_DATE), 31250.30, 156, 125, 101, 420.00, 2, 6250.06, 20.00),
(1, 4, CURRENT_DATE, 12850.30, 64, 51, 42, 180.00, 1, 2570.06, 20.00),
(1, 5, DATEADD('DAY', -7, CURRENT_DATE), 15860.50, 317, 190, 154, 320.00, 2, 6344.20, 40.00),
(1, 5, DATEADD('DAY', -6, CURRENT_DATE), 18050.80, 361, 217, 176, 240.00, 1, 7220.32, 40.00),
(1, 5, DATEADD('DAY', -5, CURRENT_DATE), 16200.00, 324, 194, 158, 380.00, 2, 6480.00, 40.00),
(1, 5, DATEADD('DAY', -4, CURRENT_DATE), 20320.60, 406, 244, 198, 280.00, 1, 8128.24, 40.00),
(1, 5, DATEADD('DAY', -3, CURRENT_DATE), 22750.20, 455, 273, 221, 450.00, 3, 9100.08, 40.00),
(1, 5, DATEADD('DAY', -2, CURRENT_DATE), 24890.90, 498, 299, 242, 320.00, 2, 9956.36, 40.00),
(1, 5, DATEADD('DAY', -1, CURRENT_DATE), 26350.30, 527, 316, 256, 380.00, 2, 10540.12, 40.00),
(1, 5, CURRENT_DATE, 10750.30, 215, 129, 105, 140.00, 1, 4300.12, 40.00),

-- 门店2 北京海淀店
(2, 1, DATEADD('DAY', -7, CURRENT_DATE), 26800.50, 804, 230, 187, 520.00, 3, 8040.15, 30.00),
(2, 1, DATEADD('DAY', -6, CURRENT_DATE), 30250.80, 908, 260, 211, 450.00, 2, 9075.24, 30.00),
(2, 1, DATEADD('DAY', -5, CURRENT_DATE), 28100.00, 843, 241, 196, 680.00, 4, 8430.00, 30.00),
(2, 1, DATEADD('DAY', -4, CURRENT_DATE), 33520.60, 1006, 288, 234, 330.00, 2, 10056.18, 30.00),
(2, 1, DATEADD('DAY', -3, CURRENT_DATE), 36850.20, 1106, 316, 257, 840.00, 5, 11055.06, 30.00),
(2, 1, DATEADD('DAY', -2, CURRENT_DATE), 40380.90, 1211, 347, 282, 400.00, 2, 12114.27, 30.00),
(2, 1, DATEADD('DAY', -1, CURRENT_DATE), 42650.30, 1280, 366, 297, 360.00, 2, 12795.09, 30.00),
(2, 1, CURRENT_DATE, 17480.30, 524, 150, 122, 170.00, 1, 5244.09, 30.00),
(2, 2, DATEADD('DAY', -7, CURRENT_DATE), 11850.50, 356, 102, 83, 235.00, 1, 3555.15, 30.00),
(2, 2, DATEADD('DAY', -6, CURRENT_DATE), 13420.80, 403, 115, 93, 170.00, 1, 4026.24, 30.00),
(2, 2, DATEADD('DAY', -5, CURRENT_DATE), 12350.00, 371, 106, 86, 300.00, 2, 3705.00, 30.00),
(2, 2, DATEADD('DAY', -4, CURRENT_DATE), 14720.60, 442, 126, 103, 140.00, 1, 4416.18, 30.00),
(2, 2, DATEADD('DAY', -3, CURRENT_DATE), 16180.20, 486, 139, 113, 365.00, 2, 4854.06, 30.00),
(2, 2, DATEADD('DAY', -2, CURRENT_DATE), 17720.90, 532, 152, 123, 170.00, 1, 5316.27, 30.00),
(2, 2, DATEADD('DAY', -1, CURRENT_DATE), 18720.30, 562, 161, 130, 200.00, 1, 5616.09, 30.00),
(2, 2, CURRENT_DATE, 7680.30, 230, 66, 54, 75.00, 0, 2304.09, 30.00),
(2, 3, DATEADD('DAY', -7, CURRENT_DATE), 8080.50, 81, 65, 53, 170.00, 1, 2828.18, 35.00),
(2, 3, DATEADD('DAY', -6, CURRENT_DATE), 9200.80, 92, 74, 60, 140.00, 1, 3220.28, 35.00),
(2, 3, DATEADD('DAY', -5, CURRENT_DATE), 7650.00, 77, 61, 50, 205.00, 1, 2677.50, 35.00),
(2, 3, DATEADD('DAY', -4, CURRENT_DATE), 10220.60, 102, 82, 66, 120.00, 1, 3577.21, 35.00),
(2, 3, DATEADD('DAY', -3, CURRENT_DATE), 11680.20, 117, 94, 76, 265.00, 2, 4088.07, 35.00),
(2, 3, DATEADD('DAY', -2, CURRENT_DATE), 13210.90, 132, 106, 86, 150.00, 1, 4623.82, 35.00),
(2, 3, DATEADD('DAY', -1, CURRENT_DATE), 14020.30, 140, 112, 91, 180.00, 1, 4907.11, 35.00),
(2, 3, CURRENT_DATE, 5710.30, 57, 46, 37, 65.00, 0, 1998.61, 35.00),
(2, 4, DATEADD('DAY', -7, CURRENT_DATE), 17520.50, 88, 70, 57, 360.00, 2, 3504.10, 20.00),
(2, 4, DATEADD('DAY', -6, CURRENT_DATE), 20060.80, 100, 80, 65, 265.00, 1, 4012.16, 20.00),
(2, 4, DATEADD('DAY', -5, CURRENT_DATE), 18020.00, 90, 72, 58, 395.00, 2, 3604.00, 20.00),
(2, 4, DATEADD('DAY', -4, CURRENT_DATE), 23240.60, 116, 93, 75, 330.00, 2, 4648.12, 20.00),
(2, 4, DATEADD('DAY', -3, CURRENT_DATE), 25630.20, 128, 103, 83, 490.00, 3, 5126.04, 20.00),
(2, 4, DATEADD('DAY', -2, CURRENT_DATE), 28120.90, 141, 113, 91, 360.00, 2, 5624.18, 20.00),
(2, 4, DATEADD('DAY', -1, CURRENT_DATE), 29520.30, 148, 118, 96, 395.00, 2, 5904.06, 20.00),
(2, 4, CURRENT_DATE, 12120.30, 61, 48, 39, 170.00, 1, 2424.06, 20.00),
(2, 5, DATEADD('DAY', -7, CURRENT_DATE), 14960.50, 299, 179, 145, 300.00, 2, 5984.20, 40.00),
(2, 5, DATEADD('DAY', -6, CURRENT_DATE), 17030.80, 341, 204, 166, 225.00, 1, 6812.32, 40.00),
(2, 5, DATEADD('DAY', -5, CURRENT_DATE), 15290.00, 306, 183, 149, 360.00, 2, 6116.00, 40.00),
(2, 5, DATEADD('DAY', -4, CURRENT_DATE), 19180.60, 384, 230, 187, 265.00, 1, 7672.24, 40.00),
(2, 5, DATEADD('DAY', -3, CURRENT_DATE), 21470.20, 429, 258, 209, 425.00, 3, 8588.08, 40.00),
(2, 5, DATEADD('DAY', -2, CURRENT_DATE), 23490.90, 470, 282, 229, 300.00, 2, 9396.36, 40.00),
(2, 5, DATEADD('DAY', -1, CURRENT_DATE), 24870.30, 497, 298, 242, 360.00, 2, 9948.12, 40.00),
(2, 5, CURRENT_DATE, 10140.30, 203, 122, 99, 130.00, 1, 4056.12, 40.00),

-- 门店3 北京西城店
(3, 1, DATEADD('DAY', -7, CURRENT_DATE), 31250.50, 938, 269, 218, 615.00, 3, 9375.15, 30.00),
(3, 1, DATEADD('DAY', -6, CURRENT_DATE), 35290.80, 1059, 303, 246, 525.00, 3, 10587.24, 30.00),
(3, 1, DATEADD('DAY', -5, CURRENT_DATE), 32750.00, 983, 281, 228, 790.00, 4, 9825.00, 30.00),
(3, 1, DATEADD('DAY', -4, CURRENT_DATE), 39050.60, 1172, 335, 272, 385.00, 2, 11715.18, 30.00),
(3, 1, DATEADD('DAY', -3, CURRENT_DATE), 42950.20, 1289, 369, 299, 980.00, 5, 12885.06, 30.00),
(3, 1, DATEADD('DAY', -2, CURRENT_DATE), 47080.90, 1412, 404, 328, 465.00, 2, 14124.27, 30.00),
(3, 1, DATEADD('DAY', -1, CURRENT_DATE), 49720.30, 1492, 427, 346, 420.00, 2, 14916.09, 30.00),
(3, 1, CURRENT_DATE, 20380.30, 611, 175, 142, 200.00, 1, 6114.09, 30.00),
(3, 2, DATEADD('DAY', -7, CURRENT_DATE), 13820.50, 414, 119, 96, 275.00, 1, 4146.15, 30.00),
(3, 2, DATEADD('DAY', -6, CURRENT_DATE), 15660.80, 470, 134, 109, 200.00, 1, 4698.24, 30.00),
(3, 2, DATEADD('DAY', -5, CURRENT_DATE), 14420.00, 433, 124, 100, 350.00, 2, 4326.00, 30.00),
(3, 2, DATEADD('DAY', -4, CURRENT_DATE), 17180.60, 515, 148, 120, 165.00, 1, 5154.18, 30.00),
(3, 2, DATEADD('DAY', -3, CURRENT_DATE), 18880.20, 566, 162, 132, 430.00, 2, 5664.06, 30.00),
(3, 2, DATEADD('DAY', -2, CURRENT_DATE), 20680.90, 620, 178, 144, 200.00, 1, 6204.27, 30.00),
(3, 2, DATEADD('DAY', -1, CURRENT_DATE), 21850.30, 656, 187, 152, 230.00, 1, 6555.09, 30.00),
(3, 2, CURRENT_DATE, 8960.30, 269, 77, 62, 90.00, 0, 2688.09, 30.00),
(3, 3, DATEADD('DAY', -7, CURRENT_DATE), 9420.50, 94, 76, 61, 195.00, 1, 3297.18, 35.00),
(3, 3, DATEADD('DAY', -6, CURRENT_DATE), 10720.80, 107, 86, 70, 165.00, 1, 3752.28, 35.00),
(3, 3, DATEADD('DAY', -5, CURRENT_DATE), 8920.00, 89, 71, 58, 240.00, 1, 3122.00, 35.00),
(3, 3, DATEADD('DAY', -4, CURRENT_DATE), 11920.60, 119, 95, 77, 140.00, 1, 4172.21, 35.00),
(3, 3, DATEADD('DAY', -3, CURRENT_DATE), 13620.20, 136, 109, 88, 305.00, 2, 4767.07, 35.00),
(3, 3, DATEADD('DAY', -2, CURRENT_DATE), 15410.90, 154, 123, 100, 175.00, 1, 5393.82, 35.00),
(3, 3, DATEADD('DAY', -1, CURRENT_DATE), 16350.30, 164, 131, 106, 210.00, 1, 5722.61, 35.00),
(3, 3, CURRENT_DATE, 6660.30, 67, 53, 43, 75.00, 0, 2331.11, 35.00),
(3, 4, DATEADD('DAY', -7, CURRENT_DATE), 20420.50, 102, 82, 66, 420.00, 2, 4084.10, 20.00),
(3, 4, DATEADD('DAY', -6, CURRENT_DATE), 23370.80, 117, 94, 76, 310.00, 2, 4674.16, 20.00),
(3, 4, DATEADD('DAY', -5, CURRENT_DATE), 21010.00, 105, 84, 68, 460.00, 2, 4202.00, 20.00),
(3, 4, DATEADD('DAY', -4, CURRENT_DATE), 27100.60, 136, 108, 88, 385.00, 2, 5420.12, 20.00),
(3, 4, DATEADD('DAY', -3, CURRENT_DATE), 29880.20, 149, 120, 97, 575.00, 3, 5976.04, 20.00),
(3, 4, DATEADD('DAY', -2, CURRENT_DATE), 32770.90, 164, 131, 106, 420.00, 2, 6554.18, 20.00),
(3, 4, DATEADD('DAY', -1, CURRENT_DATE), 34480.30, 172, 138, 112, 460.00, 2, 6896.06, 20.00),
(3, 4, CURRENT_DATE, 14140.30, 71, 57, 46, 200.00, 1, 2828.06, 20.00),
(3, 5, DATEADD('DAY', -7, CURRENT_DATE), 17450.50, 349, 209, 170, 350.00, 2, 6980.20, 40.00),
(3, 5, DATEADD('DAY', -6, CURRENT_DATE), 19870.80, 397, 239, 194, 265.00, 1, 7948.32, 40.00),
(3, 5, DATEADD('DAY', -5, CURRENT_DATE), 17830.00, 357, 214, 173, 420.00, 2, 7132.00, 40.00),
(3, 5, DATEADD('DAY', -4, CURRENT_DATE), 22370.60, 447, 269, 218, 310.00, 2, 8948.24, 40.00),
(3, 5, DATEADD('DAY', -3, CURRENT_DATE), 25040.20, 501, 300, 244, 495.00, 3, 10016.08, 40.00),
(3, 5, DATEADD('DAY', -2, CURRENT_DATE), 27420.90, 548, 329, 267, 350.00, 2, 10968.36, 40.00),
(3, 5, DATEADD('DAY', -1, CURRENT_DATE), 29020.30, 580, 348, 282, 420.00, 2, 11608.12, 40.00),
(3, 5, CURRENT_DATE, 11830.30, 237, 142, 115, 155.00, 1, 4732.12, 40.00);

-- 继续生成门店4-50的数据（使用生成模式）
-- 门店4-10 华北区其余门店
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate)
SELECT
  s.id as store_id,
  c.id as category_id,
  DATEADD('DAY', -d.day_offset, CURRENT_DATE) as sales_date,
  ROUND(20000 + RAND() * 30000, 2) as sales_amount,
  CAST(500 + RAND() * 1000 as INT) as sales_quantity,
  CAST(150 + RAND() * 200 as INT) as order_count,
  CAST(120 + RAND() * 160 as INT) as customer_count,
  ROUND(100 + RAND() * 500, 2) as refund_amount,
  CAST(RAND() * 5 as INT) as refund_count,
  ROUND((20000 + RAND() * 30000) * (CASE c.id WHEN 1 THEN 0.30 WHEN 2 THEN 0.30 WHEN 3 THEN 0.35 WHEN 4 THEN 0.20 ELSE 0.40 END), 2) as gross_profit,
  CASE c.id WHEN 1 THEN 30.00 WHEN 2 THEN 30.00 WHEN 3 THEN 35.00 WHEN 4 THEN 20.00 ELSE 40.00 END as gross_profit_rate
FROM store s
CROSS JOIN product_category c
CROSS JOIN (
  SELECT 0 as day_offset UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
  UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) d
WHERE s.id BETWEEN 4 AND 10 AND c.level = 1;

-- 门店11-20 华北区+华东区门店
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate)
SELECT
  s.id as store_id,
  c.id as category_id,
  DATEADD('DAY', -d.day_offset, CURRENT_DATE) as sales_date,
  ROUND(25000 + RAND() * 35000, 2) as sales_amount,
  CAST(600 + RAND() * 1100 as INT) as sales_quantity,
  CAST(180 + RAND() * 220 as INT) as order_count,
  CAST(140 + RAND() * 180 as INT) as customer_count,
  ROUND(120 + RAND() * 550, 2) as refund_amount,
  CAST(RAND() * 6 as INT) as refund_count,
  ROUND((25000 + RAND() * 35000) * (CASE c.id WHEN 1 THEN 0.30 WHEN 2 THEN 0.30 WHEN 3 THEN 0.35 WHEN 4 THEN 0.20 ELSE 0.40 END), 2) as gross_profit,
  CASE c.id WHEN 1 THEN 30.00 WHEN 2 THEN 30.00 WHEN 3 THEN 35.00 WHEN 4 THEN 20.00 ELSE 40.00 END as gross_profit_rate
FROM store s
CROSS JOIN product_category c
CROSS JOIN (
  SELECT 0 as day_offset UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
  UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) d
WHERE s.id BETWEEN 11 AND 20 AND c.level = 1;

-- 门店21-30 华东区门店
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate)
SELECT
  s.id as store_id,
  c.id as category_id,
  DATEADD('DAY', -d.day_offset, CURRENT_DATE) as sales_date,
  ROUND(30000 + RAND() * 40000, 2) as sales_amount,
  CAST(700 + RAND() * 1200 as INT) as sales_quantity,
  CAST(200 + RAND() * 250 as INT) as order_count,
  CAST(160 + RAND() * 200 as INT) as customer_count,
  ROUND(150 + RAND() * 600, 2) as refund_amount,
  CAST(RAND() * 6 as INT) as refund_count,
  ROUND((30000 + RAND() * 40000) * (CASE c.id WHEN 1 THEN 0.30 WHEN 2 THEN 0.30 WHEN 3 THEN 0.35 WHEN 4 THEN 0.20 ELSE 0.40 END), 2) as gross_profit,
  CASE c.id WHEN 1 THEN 30.00 WHEN 2 THEN 30.00 WHEN 3 THEN 35.00 WHEN 4 THEN 20.00 ELSE 40.00 END as gross_profit_rate
FROM store s
CROSS JOIN product_category c
CROSS JOIN (
  SELECT 0 as day_offset UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
  UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) d
WHERE s.id BETWEEN 21 AND 30 AND c.level = 1;

-- 门店31-40 华南区门店
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate)
SELECT
  s.id as store_id,
  c.id as category_id,
  DATEADD('DAY', -d.day_offset, CURRENT_DATE) as sales_date,
  ROUND(28000 + RAND() * 38000, 2) as sales_amount,
  CAST(650 + RAND() * 1150 as INT) as sales_quantity,
  CAST(190 + RAND() * 240 as INT) as order_count,
  CAST(150 + RAND() * 190 as INT) as customer_count,
  ROUND(140 + RAND() * 580, 2) as refund_amount,
  CAST(RAND() * 6 as INT) as refund_count,
  ROUND((28000 + RAND() * 38000) * (CASE c.id WHEN 1 THEN 0.30 WHEN 2 THEN 0.30 WHEN 3 THEN 0.35 WHEN 4 THEN 0.20 ELSE 0.40 END), 2) as gross_profit,
  CASE c.id WHEN 1 THEN 30.00 WHEN 2 THEN 30.00 WHEN 3 THEN 35.00 WHEN 4 THEN 20.00 ELSE 40.00 END as gross_profit_rate
FROM store s
CROSS JOIN product_category c
CROSS JOIN (
  SELECT 0 as day_offset UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
  UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) d
WHERE s.id BETWEEN 31 AND 40 AND c.level = 1;

-- 门店41-50 西南区门店
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate)
SELECT
  s.id as store_id,
  c.id as category_id,
  DATEADD('DAY', -d.day_offset, CURRENT_DATE) as sales_date,
  ROUND(22000 + RAND() * 32000, 2) as sales_amount,
  CAST(550 + RAND() * 1050 as INT) as sales_quantity,
  CAST(160 + RAND() * 210 as INT) as order_count,
  CAST(130 + RAND() * 170 as INT) as customer_count,
  ROUND(110 + RAND() * 520, 2) as refund_amount,
  CAST(RAND() * 5 as INT) as refund_count,
  ROUND((22000 + RAND() * 32000) * (CASE c.id WHEN 1 THEN 0.30 WHEN 2 THEN 0.30 WHEN 3 THEN 0.35 WHEN 4 THEN 0.20 ELSE 0.40 END), 2) as gross_profit,
  CASE c.id WHEN 1 THEN 30.00 WHEN 2 THEN 30.00 WHEN 3 THEN 35.00 WHEN 4 THEN 20.00 ELSE 40.00 END as gross_profit_rate
FROM store s
CROSS JOIN product_category c
CROSS JOIN (
  SELECT 0 as day_offset UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
  UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) d
WHERE s.id BETWEEN 41 AND 50 AND c.level = 1;

-- 为部分门店添加更长时间范围的历史数据（近30天）
INSERT INTO sales_data (store_id, category_id, sales_date, sales_amount, sales_quantity, order_count, customer_count, refund_amount, refund_count, gross_profit, gross_profit_rate)
SELECT
  s.id as store_id,
  c.id as category_id,
  DATEADD('DAY', -d.day_offset, CURRENT_DATE) as sales_date,
  ROUND(18000 + RAND() * 25000, 2) as sales_amount,
  CAST(450 + RAND() * 800 as INT) as sales_quantity,
  CAST(130 + RAND() * 170 as INT) as order_count,
  CAST(100 + RAND() * 140 as INT) as customer_count,
  ROUND(80 + RAND() * 400, 2) as refund_amount,
  CAST(RAND() * 4 as INT) as refund_count,
  ROUND((18000 + RAND() * 25000) * (CASE c.id WHEN 1 THEN 0.30 WHEN 2 THEN 0.30 WHEN 3 THEN 0.35 WHEN 4 THEN 0.20 ELSE 0.40 END), 2) as gross_profit,
  CASE c.id WHEN 1 THEN 30.00 WHEN 2 THEN 30.00 WHEN 3 THEN 35.00 WHEN 4 THEN 20.00 ELSE 40.00 END as gross_profit_rate
FROM store s
CROSS JOIN product_category c
CROSS JOIN (
  SELECT 8 as day_offset UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11
  UNION ALL SELECT 12 UNION ALL SELECT 13 UNION ALL SELECT 14 UNION ALL SELECT 15
  UNION ALL SELECT 16 UNION ALL SELECT 17 UNION ALL SELECT 18 UNION ALL SELECT 19
  UNION ALL SELECT 20 UNION ALL SELECT 21 UNION ALL SELECT 22 UNION ALL SELECT 23
  UNION ALL SELECT 24 UNION ALL SELECT 25 UNION ALL SELECT 26 UNION ALL SELECT 27
  UNION ALL SELECT 28 UNION ALL SELECT 29 UNION ALL SELECT 30
) d
WHERE s.id IN (1, 4, 6, 8, 10, 16, 21, 31, 35, 43) AND c.level = 1;
