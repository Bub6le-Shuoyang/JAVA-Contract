/*
 Navicat Premium Dump SQL

 Source Server         : Bub6le
 Source Server Type    : MySQL
 Source Server Version : 50717 (5.7.17-log)
 Source Host           : localhost:3306
 Source Schema         : contract_db

 Target Server Type    : MySQL
 Target Server Version : 50717 (5.7.17-log)
 File Encoding         : 65001

 Date: 19/06/2025 22:42:55
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

drop database if exists contract_db;
create database contract_db;
use contract_db;


-- ----------------------------
-- Table structure for contract
-- ----------------------------
DROP TABLE IF EXISTS `contract`;
CREATE TABLE `contract`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '合同名称',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户名称',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '合同内容',
  `created_time` datetime NOT NULL COMMENT '起草时间',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'DRAFT' COMMENT '当前状态：DRAFT、REVIEW、FINAL、APPROVED、SIGNED',
  `attachment_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本地附件路径',
  `created_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '起草人用户名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of contract
-- ----------------------------
INSERT INTO `contract` VALUES (1, '测试合同1', '对象1', 'asdawdasd', '2025-06-19 19:03:08', 'FINAL', NULL, 'test1');
INSERT INTO `contract` VALUES (2, '测试合同2', '对象2', 'asdadasdawd', '2025-06-19 19:14:25', 'FINAL', NULL, 'test1');
INSERT INTO `contract` VALUES (3, '11111', '1111', '111111', '2025-06-19 20:27:53', 'FINAL', NULL, 'test1');
INSERT INTO `contract` VALUES (4, '合同111', '111', '11111', '2025-06-19 21:04:03', 'REJECTED', NULL, 'test1');
INSERT INTO `contract` VALUES (5, '合同222', '222', '222', '2025-06-19 21:15:33', 'REJECTED', NULL, 'test1');
INSERT INTO `contract` VALUES (6, '合同333', '333', '333', '2025-06-19 21:31:05', 'REJECTED', NULL, 'test1');
INSERT INTO `contract` VALUES (7, '合同444', '444', '444', '2025-06-19 21:45:10', 'APPROVAL', NULL, 'test3');
INSERT INTO `contract` VALUES (8, '合同555', '555', '555', '2025-06-19 21:49:26', 'APPROVAL', NULL, 'test1');

-- ----------------------------
-- Table structure for contract_process
-- ----------------------------
DROP TABLE IF EXISTS `contract_process`;
CREATE TABLE `contract_process`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `contract_id` bigint(20) NOT NULL COMMENT '合同ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程类型：REVIEW(会签)/APPROVE(审批)/SIGN(签订)',
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作人用户名',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '意见内容',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/COMPLETED/REJECTED',
  `operate_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程名称',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_contract_id`(`contract_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1935696458212593669 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of contract_process
-- ----------------------------
INSERT INTO `contract_process` VALUES (1935654596252721154, 1, 'REVIEW', 'test1', 'ok', 'COMPLETED', '2025-06-19 19:03:20', NULL);
INSERT INTO `contract_process` VALUES (1935657435838525441, 2, 'REVIEW', 'test1', 'ok', 'COMPLETED', '2025-06-19 19:14:40', NULL);
INSERT INTO `contract_process` VALUES (1935676386580566018, 3, 'REVIEW', 'test1', 'ok', 'COMPLETED', '2025-06-19 20:29:59', NULL);
INSERT INTO `contract_process` VALUES (1935685056873832449, 4, 'REVIEW', 'test1', '1111', 'COMPLETED', '2025-06-19 21:04:35', NULL);
INSERT INTO `contract_process` VALUES (1935685056873832450, 4, 'APPROVE', 'test3', 'ok', 'COMPLETED', '2025-06-19 21:40:03', NULL);
INSERT INTO `contract_process` VALUES (1935685056873832451, 4, 'APPROVE', 'manager1', NULL, 'PENDING', NULL, NULL);
INSERT INTO `contract_process` VALUES (1935687932639649794, 5, 'REVIEW', 'test1', '222', 'COMPLETED', '2025-06-19 21:16:02', NULL);
INSERT INTO `contract_process` VALUES (1935687932639649795, 5, 'APPROVE', 'test3', 'ok', 'COMPLETED', '2025-06-19 21:40:24', NULL);
INSERT INTO `contract_process` VALUES (1935687932639649796, 5, 'APPROVE', 'manager1', NULL, 'PENDING', NULL, NULL);
INSERT INTO `contract_process` VALUES (1935691958441627650, 6, 'REVIEW', 'test1', '11', 'COMPLETED', '2025-06-19 21:33:13', NULL);
INSERT INTO `contract_process` VALUES (1935691958441627651, 6, 'APPROVE', 'test3', '没问题', 'COMPLETED', '2025-06-19 21:43:43', NULL);
INSERT INTO `contract_process` VALUES (1935691958441627652, 6, 'APPROVE', 'manager1', NULL, 'PENDING', NULL, NULL);
INSERT INTO `contract_process` VALUES (1935695383564800001, 7, 'REVIEW', 'test1', '1', 'COMPLETED', '2025-06-19 21:45:54', NULL);
INSERT INTO `contract_process` VALUES (1935695383564800002, 7, 'APPROVE', 'test3', '没问题444', 'COMPLETED', '2025-06-19 21:46:38', NULL);
INSERT INTO `contract_process` VALUES (1935695383564800003, 7, 'APPROVE', 'manager1', NULL, 'PENDING', NULL, NULL);
INSERT INTO `contract_process` VALUES (1935696458212593666, 8, 'REVIEW', 'test1', '555', 'COMPLETED', '2025-06-19 21:49:42', NULL);
INSERT INTO `contract_process` VALUES (1935696458212593667, 8, 'APPROVE', 'test3', '555', 'COMPLETED', '2025-06-19 21:50:57', NULL);
INSERT INTO `contract_process` VALUES (1935696458212593668, 8, 'APPROVE', 'manager1', NULL, 'PENDING', NULL, NULL);

-- ----------------------------
-- Table structure for customer
-- ----------------------------
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户名称',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `tel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话',
  `fax` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '传真',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '银行名称',
  `bank_account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '银行账号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of customer
-- ----------------------------

-- ----------------------------
-- Table structure for log
-- ----------------------------
DROP TABLE IF EXISTS `log`;
CREATE TABLE `log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作用户',
  `operation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作内容',
  `method` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求参数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime NOT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of log
-- ----------------------------

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色描述',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'ADMIN', '系统管理员，拥有所有权限');
INSERT INTO `role` VALUES (2, 'MANAGER', '部门经理，可以审批合同');
INSERT INTO `role` VALUES (3, 'REVIEWER', '合同评审员，负责合同会签');
INSERT INTO `role` VALUES (4, 'OPERATOR', '普通操作员，可以起草合同');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'OPERATOR',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1935667832368902147 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$b9FdvCWUaTWOpI0.IBjP4u7yRMu1fMeIdKQ96XJ2qH3kHz2U.wsoS', 'ADMIN');
INSERT INTO `user` VALUES (1935287987206045697, 'test1', '$2a$10$b9FdvCWUaTWOpI0.IBjP4u7yRMu1fMeIdKQ96XJ2qH3kHz2U.wsoS', 'COUNTERSIGNER');
INSERT INTO `user` VALUES (1935288840906293250, 'test2', '$2a$10$LcAsG.L14sI0wlVIl54Ze.yK6ize.2if0IT39.QJeqZihwX5/hEqy', 'APPROVER');
INSERT INTO `user` VALUES (1935288872690728962, 'test3', '$2a$10$yDkjR3d5DL2je.JnQH9n0ONo0/4eCbl6eDHStpoz9TR0eD0w3ADyW', 'MANAGER');
INSERT INTO `user` VALUES (1935288872690728963, 'manager1', '$2a$10$yDkjR3d5DL2je.JnQH9n0ONo0/4eCbl6eDHStpoz9TR0eD0w3ADyW', 'MANAGER');
INSERT INTO `user` VALUES (1935667832368902146, '用户', '$2a$10$9Fn6ZtSBAqXv7LgTEohFp.TEUQvqkWkPWOArhoCxeeA.i2pC49oFO', 'USER');

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 1);

SET FOREIGN_KEY_CHECKS = 1;
