-- 修改orders表添加新字段
ALTER TABLE `orders` ADD COLUMN `original_cost` varchar(255) DEFAULT NULL;
ALTER TABLE `orders` ADD COLUMN `promotion_discount` varchar(255) DEFAULT NULL;
ALTER TABLE `orders` ADD COLUMN `coupon_discount` varchar(255) DEFAULT NULL;

-- ----------------------------
-- Table structure for brand_promotion
-- ----------------------------
DROP TABLE IF EXISTS `brand_promotion`;
CREATE TABLE `brand_promotion` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `storename` varchar(255) DEFAULT NULL,
  `min_amount` decimal(19,2) DEFAULT NULL,
  `discount_amount` decimal(19,2) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `start_time` varchar(255) DEFAULT NULL,
  `end_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of brand_promotion
-- ----------------------------
INSERT INTO `brand_promotion` VALUES (1, '怡情姿旗舰店', 500.00, 50.00, '怡情姿旗舰店满500减50', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `brand_promotion` VALUES (2, '侃侃衣诚旗舰店', 300.00, 30.00, '侃侃衣诚旗舰店满300减30', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `brand_promotion` VALUES (3, '锐雪加', 400.00, 40.00, '锐雪加满400减40', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `brand_promotion` VALUES (4, 'PRICH官方旗舰店', 800.00, 100.00, 'PRICH官方旗舰店满800减100', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `brand_promotion` VALUES (5, '深圳铭薇服饰', 200.00, 20.00, '深圳铭薇服饰满200减20', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `brand_promotion` VALUES (6, '衣家伊人', 250.00, 25.00, '衣家伊人满250减25', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');

-- ----------------------------
-- Table structure for global_promotion
-- ----------------------------
DROP TABLE IF EXISTS `global_promotion`;
CREATE TABLE `global_promotion` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `promotion_name` varchar(255) DEFAULT NULL,
  `min_amount` decimal(19,2) DEFAULT NULL,
  `discount_amount` decimal(19,2) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `start_time` varchar(255) DEFAULT NULL,
  `end_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of global_promotion
-- ----------------------------
INSERT INTO `global_promotion` VALUES (1, '全场满600减50', 600.00, 50.00, '不同品牌商品统一满600减50，与品牌满减不重叠', 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');

-- ----------------------------
-- Table structure for coupon
-- ----------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `coupon_name` varchar(255) DEFAULT NULL,
  `coupon_type` varchar(255) DEFAULT NULL,
  `min_amount` decimal(19,2) DEFAULT NULL,
  `discount_amount` decimal(19,2) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `total_count` int(11) DEFAULT NULL,
  `used_count` int(11) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `start_time` varchar(255) DEFAULT NULL,
  `end_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of coupon
-- ----------------------------
INSERT INTO `coupon` VALUES (1, '新人专享券', 'NEW_USER', 100.00, 20.00, '新用户注册专享，满100减20', 10000, 0, 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `coupon` VALUES (2, '邀请好友券', 'REFERRAL', 200.00, 30.00, '邀请好友注册成功获得，满200减30', 10000, 0, 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `coupon` VALUES (3, '会员专享券', 'NORMAL', 500.00, 50.00, '会员专享优惠券，满500减50', 5000, 0, 1, '2024-01-01 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `coupon` VALUES (4, '限时特惠券', 'NORMAL', 300.00, 40.00, '限时特惠，满300减40', 2000, 0, 1, '2024-01-01 00:00:00', '2025-06-30 23:59:59');

-- ----------------------------
-- Table structure for user_coupon
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `userunumber` varchar(255) DEFAULT NULL,
  `coupon_id` bigint(20) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `receive_time` varchar(255) DEFAULT NULL,
  `use_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of user_coupon
-- ----------------------------
INSERT INTO `user_coupon` VALUES (1, '170705107', 1, 0, '2024-01-01 10:00:00', NULL);
INSERT INTO `user_coupon` VALUES (2, '170705107', 3, 0, '2024-01-01 10:00:00', NULL);
INSERT INTO `user_coupon` VALUES (3, '170705106', 1, 0, '2024-01-01 10:00:00', NULL);
INSERT INTO `user_coupon` VALUES (4, '170705101', 1, 0, '2024-01-01 10:00:00', NULL);
INSERT INTO `user_coupon` VALUES (5, '170705104', 2, 0, '2024-01-01 10:00:00', NULL);

-- ----------------------------
-- Table structure for order_promotion
-- ----------------------------
DROP TABLE IF EXISTS `order_promotion`;
CREATE TABLE `order_promotion` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_number` varchar(255) DEFAULT NULL,
  `promotion_type` varchar(255) DEFAULT NULL,
  `promotion_id` bigint(20) DEFAULT NULL,
  `promotion_name` varchar(255) DEFAULT NULL,
  `discount_amount` decimal(19,2) DEFAULT NULL,
  `create_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
