DROP TABLE IF EXISTS `t_plant_station_point`;
CREATE TABLE `t_plant_station_point`  (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '通用点名',
  `plant_station_id` bigint(20) NULL DEFAULT NULL COMMENT '厂站ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_001`(`plant_station_id`) USING BTREE,
  UNIQUE INDEX `index_002`(`name`, `plant_station_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通用点名表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_plant_station_unit
-- ----------------------------
DROP TABLE IF EXISTS `t_plant_station_unit`;
CREATE TABLE `t_plant_station_unit`  (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '机组名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机组描述',
  `plant_station_id` bigint(20) NOT NULL COMMENT '厂站ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `un_001`(`name`, `plant_station_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '厂站机组表' ROW_FORMAT = Dynamic;

DROP TABLE IF EXISTS `t_mete_analysis_scheme`;
CREATE TABLE `t_mete_analysis_scheme`  (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '方案名称',
  `column_x` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'x轴，多个逗号拼接',
  `column_y` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'y轴，多个逗号拼接',
  `plant_station_id` bigint(20) NOT NULL COMMENT '厂站id',
  `create_by` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `create_time` datetime(0) NOT NULL,
  `update_by` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_time` datetime(0) NULL DEFAULT NULL,
  `tenant_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测点对比分析方案表' ROW_FORMAT = Dynamic;


ALTER TABLE `t_mete_mete` ADD `plant_station_unit_id` bigint(20) comment '所属机组ID';
ALTER TABLE `t_mete_mete` ADD `plant_station_point_id` bigint(20) comment '通用测点名ID';

ALTER TABLE `t_mete_mete` ADD INDEX `index_001`(`plant_station_id`, `create_by`, `plant_station_unit_id`, `plant_station_point_id`) USING BTREE;
ALTER TABLE `t_mete_mete` ADD  INDEX `index_002`(`plant_station_id`, `state`) USING BTREE;
ALTER TABLE `t_mete_mete` ADD  INDEX `index_003`(`plant_station_point_id`, `state`) USING BTREE;

INSERT INTO `t_sys_dict_item`(`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (1801153646676148226, 299, '浮点数', 'floatNum', NULL, 4, 1, 'root', '2024-06-13 15:24:28', NULL, NULL);
INSERT INTO `t_sys_dict_item`(`id`, `dict_id`, `item_text`, `item_value`, `description`, `sort_order`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES (1801153559690477569, 299, '长整数', 'longNum', NULL, 3, 1, 'root', '2024-06-13 15:24:07', NULL, NULL);

update t_data_driver set url_prefix = 'jdbc:TAOS-RS://host:6041/数据库名?timezone=Asia/Shanghai' where id in (28, 29);