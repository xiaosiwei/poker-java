/*
 Navicat Premium Data Transfer

 Source Server         : cds-test
 Source Server Type    : MySQL
 Source Server Version : 50744
 Source Host           : 103.146.51.215:3306
 Source Schema         : cds

 Target Server Type    : MySQL
 Target Server Version : 50744
 File Encoding         : 65001

 Date: 05/04/2024 20:35:05
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cds_app_activity
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_activity`;
CREATE TABLE `cds_app_activity` (
                                    `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                    `name` varchar(32) NOT NULL COMMENT '活动名称',
                                    `code` varchar(32) NOT NULL COMMENT '活动编号',
                                    `start_time` datetime NOT NULL COMMENT '活动开始时间',
                                    `end_time` datetime NOT NULL COMMENT '活动结束时间',
                                    `vip_level` int(11) NOT NULL COMMENT '参加活动最小会员等级：0=不限制',
                                    `act_type` tinyint(4) NOT NULL COMMENT '活动类型：1=能量兑换码',
                                    `ext_act_rule` varchar(255) DEFAULT NULL COMMENT '活动附加条件，JSON数据',
                                    `limit_type` tinyint(4) NOT NULL COMMENT '活动限制类型：0=不限制，1=一个用户仅能参加一次，2=一个用户一天仅一次',
                                    `status` tinyint(4) NOT NULL COMMENT '状态：1=进行中，2=结束',
                                    `create_time` datetime DEFAULT NULL,
                                    `update_time` datetime DEFAULT NULL,
                                    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_activity_redeem_code
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_activity_redeem_code`;
CREATE TABLE `cds_app_activity_redeem_code` (
                                                `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                                `activity_id` bigint(20) NOT NULL COMMENT '所属活动ID',
                                                `code` varchar(16) NOT NULL COMMENT '兑换码',
                                                `max_redeem_num` int(11) NOT NULL COMMENT '允许兑换次数',
                                                `already_redeem_num` int(11) NOT NULL COMMENT '已经兑换次数',
                                                `create_time` datetime DEFAULT NULL,
                                                `update_time` datetime DEFAULT NULL,
                                                `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                                PRIMARY KEY (`id`) USING BTREE,
                                                UNIQUE KEY `udx_code` (`code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=502 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_activity_redeem_his
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_activity_redeem_his`;
CREATE TABLE `cds_app_activity_redeem_his` (
                                               `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                               `redeem_code` varchar(16) NOT NULL COMMENT '兑换码',
                                               `redeem_user_id` bigint(20) NOT NULL COMMENT '兑奖用户ID',
                                               `activity_id` bigint(20) NOT NULL COMMENT '所属活动ID',
                                               `redeem_code_id` bigint(20) NOT NULL COMMENT '所属兑奖码ID',
                                               `redeem_day` date NOT NULL COMMENT '兑奖日期',
                                               `redeem_time` datetime NOT NULL COMMENT '兑奖时间',
                                               `create_time` datetime DEFAULT NULL,
                                               `update_time` datetime DEFAULT NULL,
                                               `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                               PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_card
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_card`;
CREATE TABLE `cds_app_card` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                `transaction_hash` varchar(128) NOT NULL COMMENT '交易hash',
                                `trans_day` varchar(16) NOT NULL COMMENT '交易日期:yyyyMMdd',
                                `from_addr` varchar(128) NOT NULL COMMENT '所属钱包地址',
                                `from_type` tinyint(4) NOT NULL COMMENT '来源类型：1=签到，2=铸造',
                                `status` tinyint(4) NOT NULL COMMENT '状态：0=待生效，1=已生效，2=已销毁',
                                `create_time` datetime DEFAULT NULL,
                                `update_time` datetime DEFAULT NULL,
                                `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_config
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_config`;
CREATE TABLE `cds_app_config` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                  `param_key` varchar(64) NOT NULL COMMENT '配置KEY',
                                  `param_value` text COMMENT '配置值',
                                  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT ' 配置的状态，为0表示失效，为1表示有效',
                                  `create_time` datetime DEFAULT NULL,
                                  `update_time` datetime DEFAULT NULL,
                                  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_guild
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_guild`;
CREATE TABLE `cds_app_guild` (
                                 `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                 `name` varchar(32) NOT NULL COMMENT '公会名称',
                                 `code` varchar(32) NOT NULL COMMENT '公会编号',
                                 `avatar` varchar(255) NOT NULL COMMENT '公会头像',
                                 `stock_num` int(11) NOT NULL COMMENT '股票数量',
                                 `stock_price` decimal(40,18) NOT NULL COMMENT '当前股票价格',
                                 `guild_score` bigint(20) NOT NULL COMMENT '公会积分，可以经过算法换算为等级展示',
                                 `fortune_user_id` bigint(20) NOT NULL COMMENT '宝藏用户ID',
                                 `create_user_id` bigint(20) NOT NULL COMMENT '创建用户ID',
                                 `create_public_address` varchar(66) NOT NULL COMMENT '创建用户钱包地址',
                                 `status` tinyint(4) NOT NULL COMMENT '状态：1=正常，2=已解散',
                                 `create_time` datetime DEFAULT NULL,
                                 `update_time` datetime DEFAULT NULL,
                                 `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                 PRIMARY KEY (`id`) USING BTREE,
                                 KEY `udx_name` (`name`) USING BTREE,
                                 KEY `udx_code` (`code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_guild_master
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_guild_master`;
CREATE TABLE `cds_app_guild_master` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                        `guild_id` bigint(20) NOT NULL COMMENT '公会ID',
                                        `guild_code` varchar(32) NOT NULL COMMENT '公会编号',
                                        `master_user_id` bigint(20) NOT NULL COMMENT '创建用户ID',
                                        `master_public_address` varchar(66) NOT NULL COMMENT '创建用户钱包地址',
                                        `begin_time` datetime NOT NULL COMMENT '开始任职时间',
                                        `end_time` datetime NOT NULL COMMENT '结束任职时间',
                                        `status` tinyint(4) NOT NULL COMMENT '状态：1=任职中，2=已离职',
                                        `create_time` datetime DEFAULT NULL,
                                        `update_time` datetime DEFAULT NULL,
                                        `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                        PRIMARY KEY (`id`) USING BTREE,
                                        KEY `idx_guild_id` (`guild_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_guild_stock
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_guild_stock`;
CREATE TABLE `cds_app_guild_stock` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                       `guild_id` bigint(20) NOT NULL COMMENT '公会ID',
                                       `guild_code` varchar(32) NOT NULL COMMENT '公会编号',
                                       `user_id` bigint(20) NOT NULL COMMENT '持有人ID',
                                       `public_address` varchar(66) NOT NULL COMMENT '持有人钱包地址',
                                       `stock_num` int(11) NOT NULL DEFAULT '0' COMMENT '股票数量',
                                       `create_time` datetime DEFAULT NULL,
                                       `update_time` datetime DEFAULT NULL,
                                       `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       UNIQUE KEY `udx_guild_user_id` (`guild_id`,`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_guild_stock_log
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_guild_stock_log`;
CREATE TABLE `cds_app_guild_stock_log` (
                                           `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                           `guild_id` bigint(20) NOT NULL COMMENT '公会ID',
                                           `guild_code` varchar(32) NOT NULL COMMENT '公会编号',
                                           `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                           `public_address` varchar(66) NOT NULL COMMENT '用户钱包地址',
                                           `op_type` tinyint(4) NOT NULL COMMENT '操作类型：1=购买，0=卖出',
                                           `stock_price` decimal(40,18) NOT NULL COMMENT '股票价格',
                                           `stock_no` int(11) NOT NULL COMMENT '股票序号',
                                           `create_time` datetime DEFAULT NULL,
                                           `update_time` datetime DEFAULT NULL,
                                           `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                           PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_order_chain
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_order_chain`;
CREATE TABLE `cds_app_order_chain` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                       `order_no` bigint(20) NOT NULL COMMENT '编号',
                                       `trans_hash` varchar(66) DEFAULT NULL COMMENT '交易HASH',
                                       `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                       `queue_id` bigint(20) NOT NULL COMMENT '队列ID，同一队列订单串行',
                                       `order_type` tinyint(4) NOT NULL COMMENT '订单类型：1=购买SP',
                                       `order_num` int(11) NOT NULL COMMENT '购买数量',
                                       `biz_param` varchar(255) NOT NULL COMMENT '业务属性：自定义JSON',
                                       `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
                                       `remark` varchar(255) NOT NULL COMMENT '备注说明',
                                       `status` tinyint(4) NOT NULL COMMENT '状态：0=待支付，1=完成，2=超时未支付，3=取消',
                                       `create_time` datetime DEFAULT NULL,
                                       `update_time` datetime DEFAULT NULL,
                                       `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       KEY `udx_order_no` (`order_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_raffle_history
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_raffle_history`;
CREATE TABLE `cds_app_raffle_history` (
                                          `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                          `user_id` bigint(20) DEFAULT NULL,
                                          `round_no` bigint(20) NOT NULL,
                                          `ticket` varchar(128) NOT NULL,
                                          `level` tinyint(4) NOT NULL,
                                          `profit` decimal(40,20) NOT NULL,
                                          `wallet_type` tinyint(4) DEFAULT NULL,
                                          `claim_date` date NOT NULL,
                                          `create_time` datetime DEFAULT NULL,
                                          `update_time` datetime DEFAULT NULL,
                                          `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                          PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_raffle_round
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_raffle_round`;
CREATE TABLE `cds_app_raffle_round` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                        `round_day` date NOT NULL COMMENT '开奖日期',
                                        `round_time` varchar(64) NOT NULL COMMENT '开奖时间',
                                        `round_no` bigint(20) NOT NULL COMMENT '轮次序号',
                                        `origin_result` varchar(128) NOT NULL COMMENT '原始结果',
                                        `final_result` varchar(6) NOT NULL COMMENT '最终计算后的结果',
                                        `active_num` bigint(20) DEFAULT '-1' COMMENT '激活ticket数量',
                                        `match_one` bigint(20) DEFAULT '-1' COMMENT '命中1位Ticket数量',
                                        `match_two` bigint(20) DEFAULT '-1' COMMENT '命中2位Ticket数量',
                                        `match_three` bigint(20) DEFAULT '-1' COMMENT '命中3位Ticket数量',
                                        `match_four` bigint(20) DEFAULT '-1' COMMENT '命中4位Ticket数量',
                                        `match_five` bigint(20) DEFAULT '-1' COMMENT '命中5位Ticket数量',
                                        `match_six` bigint(20) DEFAULT '-1' COMMENT '命中6位Ticket数量',
                                        `left_amount` decimal(50,0) DEFAULT '0' COMMENT '滚存奖池金额',
                                        `status` tinyint(4) DEFAULT NULL,
                                        `create_time` datetime DEFAULT NULL,
                                        `update_time` datetime DEFAULT NULL,
                                        `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                        PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=145 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_raffle_ticket
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_raffle_ticket`;
CREATE TABLE `cds_app_raffle_ticket` (
                                         `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                         `user_id` bigint(20) NOT NULL,
                                         `user_address` varchar(128) NOT NULL,
                                         `ticket_hash` varchar(128) DEFAULT NULL,
                                         `ticket_numbers` varchar(10) NOT NULL,
                                         `type` tinyint(4) NOT NULL,
                                         `status` tinyint(4) DEFAULT NULL,
                                         `active_time` datetime DEFAULT NULL,
                                         `active_round` bigint(20) DEFAULT NULL,
                                         `last_sub_round` bigint(20) DEFAULT NULL,
                                         `create_time` datetime DEFAULT NULL,
                                         `update_time` datetime DEFAULT NULL,
                                         `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                         PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_smc_round
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_smc_round`;
CREATE TABLE `cds_app_smc_round` (
                                     `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                     `round_no` int(11) NOT NULL COMMENT '积分竞位赛编号',
                                     `round_day` date NOT NULL COMMENT '竟位赛开始日期',
                                     `status` tinyint(4) NOT NULL COMMENT '状态：1=预售，2=进行中，3=已结束',
                                     `prize_usdt` decimal(20,20) NOT NULL COMMENT '总奖励usdt',
                                     `prize_digit` decimal(20,20) NOT NULL COMMENT '总奖励digit',
                                     `update_prize_cnt` bigint(20) NOT NULL COMMENT '奖池更新次数',
                                     `calc_score_draw_id` bigint(20) NOT NULL COMMENT '已计分最新drawId',
                                     `is_claimed` tinyint(4) NOT NULL COMMENT '是否承兑过',
                                     `create_time` datetime DEFAULT NULL,
                                     `update_time` datetime DEFAULT NULL,
                                     `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                     PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_smc_round_boost
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_smc_round_boost`;
CREATE TABLE `cds_app_smc_round_boost` (
                                           `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                           `smc_round_id` bigint(20) NOT NULL COMMENT '积分竞位赛ID',
                                           `guild_id` bigint(20) NOT NULL COMMENT '公会ID',
                                           `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                           `target_day` date NOT NULL,
                                           `is_claimed` tinyint(4) NOT NULL,
                                           `create_time` datetime DEFAULT NULL,
                                           `update_time` datetime DEFAULT NULL,
                                           `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                           PRIMARY KEY (`id`) USING BTREE,
                                           UNIQUE KEY `udx_round_id_guild_id_user_id` (`smc_round_id`,`guild_id`,`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_smc_round_sp
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_smc_round_sp`;
CREATE TABLE `cds_app_smc_round_sp` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                        `order_no` bigint(20) NOT NULL COMMENT '所属订单ID',
                                        `smc_round_id` varchar(32) NOT NULL COMMENT '积分竞位赛ID',
                                        `guild_id` bigint(20) NOT NULL COMMENT '公会ID',
                                        `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                        `from_type` tinyint(4) NOT NULL COMMENT '来源类型：1=USDT购买，2=DIGIT购买',
                                        `origin_result` varchar(66) NOT NULL COMMENT '原始结果',
                                        `final_result` varchar(10) NOT NULL COMMENT '最终结果',
                                        `create_time` datetime DEFAULT NULL,
                                        `update_time` datetime DEFAULT NULL,
                                        `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                        PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_smc_round_user_score
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_smc_round_user_score`;
CREATE TABLE `cds_app_smc_round_user_score` (
                                                `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                                `smc_round_id` varchar(32) NOT NULL COMMENT '积分竞位赛ID',
                                                `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                                `score` bigint(20) NOT NULL COMMENT '积分',
                                                `create_time` datetime DEFAULT NULL,
                                                `update_time` datetime DEFAULT NULL,
                                                `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                                PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_smc_round_user_score_log
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_smc_round_user_score_log`;
CREATE TABLE `cds_app_smc_round_user_score_log` (
                                                    `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                                    `smc_round_id` bigint(20) NOT NULL COMMENT '积分竞位赛ID',
                                                    `smc_draw_id` bigint(20) NOT NULL COMMENT 'drawId',
                                                    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                                    `smc_sp_id` bigint(20) NOT NULL COMMENT '奖励来源SP ID',
                                                    `guild_id` bigint(20) NOT NULL COMMENT '冗余guildId',
                                                    `match_num` int(11) NOT NULL COMMENT '匹配位数',
                                                    `score` bigint(20) NOT NULL COMMENT '奖励分数',
                                                    `create_time` datetime DEFAULT NULL,
                                                    `update_time` datetime DEFAULT NULL,
                                                    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user`;
CREATE TABLE `cds_app_user` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                `user_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '用户类型：0=正常用户，1=站内其他应用用户',
                                `public_address` varchar(128) NOT NULL,
                                `auth` tinyint(4) NOT NULL,
                                `avatar` text NOT NULL,
                                `name` varchar(16) NOT NULL DEFAULT '',
                                `refer_code` varchar(6) NOT NULL,
                                `refer_user_id` bigint(20) DEFAULT NULL,
                                `vip_level` int(11) DEFAULT '0' COMMENT '会员登记，默认：0，充值之后变成1',
                                `create_time` datetime DEFAULT NULL,
                                `update_time` datetime DEFAULT NULL,
                                `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user_approve_log
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user_approve_log`;
CREATE TABLE `cds_app_user_approve_log` (
                                            `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                            `public_address` varchar(66) NOT NULL,
                                            `contract_address` varchar(66) NOT NULL,
                                            `approve_amount` decimal(40,20) DEFAULT NULL,
                                            `create_time` datetime DEFAULT NULL,
                                            `update_time` datetime DEFAULT NULL,
                                            `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                            PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user_inner_addr
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user_inner_addr`;
CREATE TABLE `cds_app_user_inner_addr` (
                                           `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                           `user_id` bigint(20) NOT NULL COMMENT '所属用户地址',
                                           `addr` varchar(66) NOT NULL COMMENT '钱包地址',
                                           `password` varchar(255) NOT NULL COMMENT '钱包密码',
                                           `private_key` varchar(512) NOT NULL COMMENT '钱包私钥',
                                           `wallet_dir` varchar(255) NOT NULL COMMENT '钱包文件路径',
                                           `create_time` datetime DEFAULT NULL,
                                           `update_time` datetime DEFAULT NULL,
                                           `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                           PRIMARY KEY (`id`) USING BTREE,
                                           UNIQUE KEY `udx_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=243 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user_wallet`;
CREATE TABLE `cds_app_user_wallet` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                       `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
                                       `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
                                       `total_amount` decimal(40,20) NOT NULL COMMENT '累计总金额',
                                       `balance` decimal(40,20) NOT NULL COMMENT '余额',
                                       `frozen` decimal(40,20) NOT NULL COMMENT '冻结金额',
                                       `used` decimal(40,20) NOT NULL COMMENT '已使用金额',
                                       `create_time` datetime DEFAULT NULL,
                                       `update_time` datetime DEFAULT NULL,
                                       `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       UNIQUE KEY `udx_user_id` (`user_id`,`wallet_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user_wallet_charge
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user_wallet_charge`;
CREATE TABLE `cds_app_user_wallet_charge` (
                                              `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                              `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
                                              `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
                                              `chain_addr` varchar(128) NOT NULL COMMENT '区块链钱包地址',
                                              `biz_type` tinyint(4) NOT NULL COMMENT '业务类型',
                                              `biz_id` varchar(128) NOT NULL COMMENT '业务ID',
                                              `charge_amount` decimal(40,20) NOT NULL COMMENT '操作总金额',
                                              `status` tinyint(4) NOT NULL COMMENT '状态：0=待充值，1=充值成功',
                                              `create_time` datetime DEFAULT NULL,
                                              `update_time` datetime DEFAULT NULL,
                                              `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                              PRIMARY KEY (`id`) USING BTREE,
                                              UNIQUE KEY `udx_biz_type_biz_id` (`biz_type`,`biz_id`,`wallet_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user_wallet_log
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user_wallet_log`;
CREATE TABLE `cds_app_user_wallet_log` (
                                           `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                           `wallet_id` bigint(20) NOT NULL COMMENT 'd09s钱包ID',
                                           `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
                                           `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
                                           `op_type` tinyint(4) NOT NULL COMMENT '操作类型：1=增加，-1=减少',
                                           `biz_type` tinyint(4) NOT NULL COMMENT '业务类型',
                                           `biz_id` varchar(128) NOT NULL COMMENT '业务ID',
                                           `op_amount` decimal(40,20) NOT NULL COMMENT '操作总金额',
                                           `after_amount` decimal(40,20) NOT NULL COMMENT '操作后金额',
                                           `before_amount` decimal(40,20) NOT NULL COMMENT '操作前金额',
                                           `remark` varchar(255) NOT NULL COMMENT '备注信息',
                                           `create_time` datetime DEFAULT NULL,
                                           `update_time` datetime DEFAULT NULL,
                                           `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                           PRIMARY KEY (`id`) USING BTREE,
                                           UNIQUE KEY `udx_biz_type_biz_id_wallet_type` (`biz_id`,`wallet_type`,`biz_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=116 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_app_user_withdraw
-- ----------------------------
DROP TABLE IF EXISTS `cds_app_user_withdraw`;
CREATE TABLE `cds_app_user_withdraw` (
                                         `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                         `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
                                         `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
                                         `transaction_hash` varchar(128) DEFAULT NULL COMMENT '交易hash地址',
                                         `from_addr` varchar(128) NOT NULL COMMENT '发起地址',
                                         `accept_addr` varchar(128) NOT NULL COMMENT '收款地址',
                                         `amount` decimal(40,20) NOT NULL COMMENT '提现金额',
                                         `status` tinyint(4) NOT NULL COMMENT '提现状态：0=进行中，1=成功，2=失败',
                                         `withdraw_timestamp` bigint(20) NOT NULL COMMENT '提现发起时间',
                                         `create_time` datetime DEFAULT NULL,
                                         `update_time` datetime DEFAULT NULL,
                                         `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                         PRIMARY KEY (`id`) USING BTREE,
                                         KEY `idx_user_id` (`user_id`) USING BTREE,
                                         KEY `idx_from_recipt` (`accept_addr`,`from_addr`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_chain_addr_transaction_hash
-- ----------------------------
DROP TABLE IF EXISTS `cds_chain_addr_transaction_hash`;
CREATE TABLE `cds_chain_addr_transaction_hash` (
                                                   `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                                   `addr` varchar(128) NOT NULL COMMENT '钱包地址',
                                                   `transacation_hash` varchar(128) NOT NULL COMMENT '铭文铸造交易hash',
                                                   `create_time` datetime DEFAULT NULL,
                                                   `update_time` datetime DEFAULT NULL,
                                                   `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_chain_block
-- ----------------------------
DROP TABLE IF EXISTS `cds_chain_block`;
CREATE TABLE `cds_chain_block` (
                                   `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                   `block_number` bigint(20) NOT NULL,
                                   `block_hash` varchar(128) NOT NULL,
                                   `miner` varchar(128) NOT NULL,
                                   `block_timestamp` bigint(20) NOT NULL COMMENT '区块确认时间戳',
                                   `create_time` datetime DEFAULT NULL,
                                   `update_time` datetime DEFAULT NULL,
                                   `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                   PRIMARY KEY (`id`) USING BTREE,
                                   UNIQUE KEY `udx_block_number` (`block_number`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_chain_event_log
-- ----------------------------
DROP TABLE IF EXISTS `cds_chain_event_log`;
CREATE TABLE `cds_chain_event_log` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                       `transaction_hash` varchar(66) NOT NULL COMMENT '交易hash',
                                       `event_type` varchar(32) NOT NULL COMMENT '事件类型',
                                       `create_time` datetime DEFAULT NULL,
                                       `update_time` datetime DEFAULT NULL,
                                       `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       UNIQUE KEY `udx_trasn_id_type` (`transaction_hash`,`event_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=109 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_chain_mint_deploy_rule
-- ----------------------------
DROP TABLE IF EXISTS `cds_chain_mint_deploy_rule`;
CREATE TABLE `cds_chain_mint_deploy_rule` (
                                              `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                              `mint_tick` varchar(32) NOT NULL COMMENT '铭文代码',
                                              `blocker_number` bigint(20) NOT NULL COMMENT '所属区块编号',
                                              `transaction_hash` varchar(128) NOT NULL COMMENT '所属交易hash',
                                              `deploy_rule` varchar(255) NOT NULL COMMENT '铸造规则',
                                              `lim` bigint(20) NOT NULL COMMENT '单次最大铸造数量',
                                              `already_mint_num` bigint(20) NOT NULL COMMENT '已铸造数量',
                                              `max_mint_num` bigint(20) NOT NULL COMMENT '最大铸造数量',
                                              `status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '状态：1=激活，0=关闭',
                                              `charge_addr` varchar(128) NOT NULL COMMENT '重置使用的hash地址',
                                              `create_time` datetime DEFAULT NULL,
                                              `update_time` datetime DEFAULT NULL,
                                              `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                              PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for cds_chain_transaction
-- ----------------------------
DROP TABLE IF EXISTS `cds_chain_transaction`;
CREATE TABLE `cds_chain_transaction` (
                                         `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                         `category_type` tinyint(4) NOT NULL COMMENT '交易分类:-1=未知，0=铭文，1=USDT交易，2=卡牌，3=奖池数据',
                                         `biz_type` tinyint(4) NOT NULL COMMENT '业务类型',
                                         `block_hash` varchar(66) NOT NULL COMMENT '所属区块hash',
                                         `block_number` varchar(66) NOT NULL COMMENT '所属区块编号',
                                         `trans_from` varchar(66) NOT NULL COMMENT '交易发起方hash',
                                         `gas` varchar(66) NOT NULL COMMENT '交易消耗的GAS费用',
                                         `gas_price` varchar(66) NOT NULL COMMENT 'GAS单价',
                                         `trans_hash` varchar(66) NOT NULL COMMENT '交易hash',
                                         `trans_input` varchar(1024) NOT NULL COMMENT '交易附加calldata',
                                         `nonce` varchar(255) NOT NULL COMMENT 'nonce',
                                         `trans_to` varchar(66) NOT NULL COMMENT '目标地址HASH',
                                         `transaction_index` varchar(66) NOT NULL COMMENT '交易在区块中的位置',
                                         `trans_value` varchar(66) NOT NULL COMMENT '交易值',
                                         `trans_type` varchar(66) NOT NULL COMMENT '交易类型',
                                         `trans_status` tinyint(4) NOT NULL COMMENT '交易状态',
                                         `data_status` tinyint(4) NOT NULL COMMENT '数据状态：0=待处理，1=已处理，2=处理异常(未知交易)',
                                         `remark` varchar(128) DEFAULT NULL COMMENT '备注说明',
                                         `create_time` datetime DEFAULT NULL,
                                         `update_time` datetime DEFAULT NULL,
                                         `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
                                         PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;
