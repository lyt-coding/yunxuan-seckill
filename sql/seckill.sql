-- 云选秒杀业务表与菜单数据
SET NAMES utf8mb4;

DROP TABLE IF EXISTS `seckill`;
CREATE TABLE `seckill` (
  `seckill_id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品库存id',
  `name` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '商品名称',
  `inventory` int NOT NULL COMMENT '库存数量',
  `start_time` datetime NOT NULL COMMENT '秒杀开启时间',
  `end_time` datetime NOT NULL COMMENT '秒杀结束时间',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `version` bigint NOT NULL DEFAULT '0',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00',
  `original_price` decimal(10,2) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '0上架 1下架',
  PRIMARY KEY (`seckill_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1010 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='秒杀库存表';

DROP TABLE IF EXISTS `seckill_order`;
CREATE TABLE `seckill_order` (
  `order_id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `seckill_id` bigint NOT NULL COMMENT '秒杀商品id',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `user_name` varchar(64) DEFAULT '' COMMENT '用户名',
  `amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '金额',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '0待支付 1已支付 2已取消',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `active_flag` tinyint GENERATED ALWAYS AS ((case when (`status` in (_utf8mb4'0',_utf8mb4'1')) then 1 else NULL end)) STORED,
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  UNIQUE KEY `uk_seckill_user_active` (`seckill_id`,`user_id`,`active_flag`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status_expire` (`status`,`expire_time`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='秒杀订单';

INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1000,'云选降噪耳机',100,'2026-12-07T00:00','2027-12-31T23:59:59','2019-01-13T21:28:31',11,299.00,499.00,'主动降噪，40 小时续航，适合通勤与办公','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1001,'云选机械键盘',50,'2026-12-07T00:00','2027-12-31T23:59:59','2019-01-13T21:28:31',12,399.00,599.00,'87 键热插拔轴体，三模连接，码字手感扎实','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1002,'云选智能手表',30,'2026-12-07T00:00','2027-12-31T23:59:59','2019-01-13T21:28:31',11,699.00,999.00,'血氧与心率监测，两周续航，运动记录','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1003,'云选便携音箱',20,'2026-12-07T00:00','2027-12-31T23:59:59','2019-01-13T21:28:31',6,199.00,299.00,'IPX7 防水，360 度环绕音效，户外便携','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1004,'云选无线充电器',60,'2026-12-07T00:00','2027-12-31T23:59:59','2026-12-07T12:24:29',0,129.00,199.00,'15W 快充，兼容 Qi 协议，随放随充。','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1005,'云选智能台灯',40,'2026-12-07T00:00','2027-12-31T23:59:59','2026-12-07T12:24:29',0,159.00,259.00,'三档色温，触控调光，护眼不频闪。','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1006,'云选降噪耳塞',80,'2026-12-07T00:00','2027-12-31T23:59:59','2026-12-07T12:24:29',0,89.00,149.00,'入耳式主动降噪，单次续航 24 小时。','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1007,'云选便携显示器',15,'2026-12-07T00:00','2027-12-31T23:59:59','2026-12-07T12:24:29',0,899.00,1299.00,'15.6 英寸 IPS 屏，Type-C 一线连接。','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1008,'云选机械鼠标',35,'2026-12-07T00:00','2027-12-31T23:59:59','2026-12-07T12:24:29',0,199.00,329.00,'26000DPI 光学引擎，支持三模连接。','0');
INSERT INTO `seckill` (`seckill_id`,`name`,`inventory`,`start_time`,`end_time`,`create_time`,`version`,`price`,`original_price`,`description`,`status`) VALUES (1009,'云选桌面音箱',25,'2026-12-07T00:00','2027-12-31T23:59:59','2026-12-07T12:24:29',0,269.00,399.00,'2.0 声道立体声，蓝牙 5.3 低延迟。','0');

DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2000 AND 2019;
DELETE FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2019;
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2000,'秒杀中心',0,0,'mall',NULL,'','',1,0,'M','0','0','','shopping','admin','2026-12-07T13:33:04','',NULL,'秒杀用户端入口');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2001,'秒杀大厅',2000,1,'hall','seckill/hall/index','','',1,0,'C','0','0','seckill:hall:view','star','admin','2026-12-07T13:33:05','',NULL,'参与秒杀');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2002,'我的订单',2000,2,'myOrders','seckill/myOrders/index','','',1,0,'C','0','0','seckill:myOrder:list','documentation','admin','2026-12-07T13:33:05','',NULL,'查看我的秒杀订单');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2010,'秒杀管理',0,1,'seckill',NULL,'','',1,0,'M','0','0','','money','admin','2026-12-07T13:33:05','',NULL,'秒杀后台管理');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2011,'商品管理',2010,1,'goods','seckill/goods/index','','',1,0,'C','0','0','seckill:goods:list','shopping','admin','2026-12-07T13:33:05','',NULL,'秒杀商品管理');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2012,'订单管理',2010,2,'orders','seckill/orders/index','','',1,0,'C','0','0','seckill:order:list','list','admin','2026-12-07T13:33:05','',NULL,'秒杀订单管理');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2013,'商品新增',2011,1,'','','','',1,0,'F','0','0','seckill:goods:add','#','admin','2026-12-07T13:33:05','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2014,'商品修改',2011,2,'','','','',1,0,'F','0','0','seckill:goods:edit','#','admin','2026-12-07T13:33:05','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2015,'商品删除',2011,3,'','','','',1,0,'F','0','0','seckill:goods:remove','#','admin','2026-12-07T13:33:05','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2016,'订单查询',2012,1,'','','','',1,0,'F','0','0','seckill:order:query','#','admin','2026-12-07T13:33:05','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2017,'订单取消',2012,2,'','','','',1,0,'F','0','0','seckill:order:cancel','#','admin','2026-12-07T13:33:05','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2018,'订单支付',2002,1,'','','','',1,0,'F','0','0','seckill:myOrder:pay','#','admin','2026-12-07T13:33:05','',NULL,'');
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (2019,'我的订单查询',2002,2,'','','','',1,0,'F','0','0','seckill:myOrder:list','#','admin','2026-12-07T13:33:05','',NULL,'');

INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2000);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2001);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2002);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2010);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2011);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2012);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2013);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2014);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2015);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2016);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2017);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2018);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (1,2019);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (2,2000);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (2,2001);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (2,2002);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (2,2018);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES (2,2019);

INSERT INTO `sys_dict_type` (`dict_id`,`dict_name`,`dict_type`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (11,'秒杀订单状态','sk_order_status','0','admin','2026-12-07T13:32:56','',NULL,'秒杀订单状态');
INSERT INTO `sys_dict_type` (`dict_id`,`dict_name`,`dict_type`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (12,'秒杀活动状态','sk_activity_status','0','admin','2026-12-07T13:32:56','',NULL,'秒杀活动状态');
INSERT INTO `sys_dict_type` (`dict_id`,`dict_name`,`dict_type`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (13,'秒杀商品状态','sk_goods_status','0','admin','2026-12-07T13:32:56','',NULL,'秒杀商品上下架状态');

INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (100,1,'待支付','0','sk_order_status',NULL,'warning','Y','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (101,2,'已支付','1','sk_order_status',NULL,'success','N','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (102,3,'已取消','2','sk_order_status',NULL,'info','N','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (103,1,'未开始','0','sk_activity_status',NULL,'info','N','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (104,2,'进行中','1','sk_activity_status',NULL,'success','N','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (105,3,'已结束','2','sk_activity_status',NULL,'danger','N','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (106,1,'上架','0','sk_goods_status',NULL,'success','Y','0','admin','2026-12-07T13:32:56','',NULL,NULL);
INSERT INTO `sys_dict_data` (`dict_code`,`dict_sort`,`dict_label`,`dict_value`,`dict_type`,`css_class`,`list_class`,`is_default`,`status`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES (107,2,'下架','1','sk_goods_status',NULL,'info','N','0','admin','2026-12-07T13:32:56','',NULL,NULL);

-- 秒杀用户角色只保留秒杀中心
DELETE FROM sys_role_menu WHERE role_id=2;
INSERT INTO sys_role_menu(role_id,menu_id) VALUES (2,2000),(2,2001),(2,2002),(2,2018),(2,2019);
INSERT IGNORE INTO sys_role_menu(role_id,menu_id) SELECT 1,menu_id FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2019;
UPDATE sys_role SET role_name='秒杀用户' WHERE role_id=2;
UPDATE sys_user SET user_name='seckill',nick_name='秒杀用户',dept_id=103 WHERE user_id=2;
UPDATE sys_dept SET dept_name='云选科技' WHERE dept_id=100;
UPDATE sys_dept SET dept_name='运营中心' WHERE dept_id=101;
UPDATE sys_dept SET dept_name='技术中心' WHERE dept_id=102;
UPDATE sys_dept SET dept_name='商品运营部' WHERE dept_id=103;
UPDATE sys_dept SET dept_name='活动运营部' WHERE dept_id=104;
UPDATE sys_dept SET dept_name='客服部' WHERE dept_id=105;
UPDATE sys_dept SET dept_name='财务部' WHERE dept_id=106;
UPDATE sys_dept SET dept_name='技术研发部' WHERE dept_id=107;
UPDATE sys_dept SET dept_name='测试部' WHERE dept_id=108;
UPDATE sys_dept SET dept_name='运维部' WHERE dept_id=109;
UPDATE sys_post SET post_name='秒杀项目负责人' WHERE post_id=1;
UPDATE sys_post SET post_name='活动运营' WHERE post_id=2;
UPDATE sys_post SET post_name='客服专员' WHERE post_id=3;
UPDATE sys_post SET post_name='后端开发' WHERE post_id=4;
UPDATE sys_notice SET notice_title='云选秒杀平台正式上线' WHERE notice_id=1;
UPDATE sys_notice SET notice_title='双十二限时秒杀活动预告' WHERE notice_id=2;
UPDATE sys_notice SET notice_title='秒杀规则说明' WHERE notice_id=3;
