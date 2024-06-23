/*
 Navicat Premium Data Transfer

 Source Server         : NT-Test
 Source Server Type    : MySQL
 Source Server Version : 50744 (5.7.44)
 Source Host           : 103.146.159.28:3306
 Source Schema         : newtoken

 Target Server Type    : MySQL
 Target Server Version : 50744 (5.7.44)
 File Encoding         : 65001

 Date: 24/06/2024 00:17:03
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for nt_admin_gather_order
-- ----------------------------
DROP TABLE IF EXISTS `nt_admin_gather_order`;
CREATE TABLE `nt_admin_gather_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `orderId` bigint(20) NOT NULL COMMENT '归集单号',
  `protocol` tinyint(4) NOT NULL COMMENT '协议',
  `walletType` tinyint(4) NOT NULL COMMENT '钱包类型',
  `fromUserId` bigint(20) NOT NULL COMMENT '来源用户ID',
  `fromAddr` varchar(100) NOT NULL COMMENT '归集来源地址',
  `toAddr` varchar(100) NOT NULL COMMENT '归集目标地址',
  `amount` decimal(40,20) NOT NULL COMMENT '归集金额',
  `feeTransHash` varchar(255) DEFAULT NULL COMMENT '归集手续费hash',
  `transHash` varchar(255) DEFAULT NULL COMMENT '归集交易hash',
  `status` tinyint(4) NOT NULL COMMENT '状态：0=初始化，10=手续费转入中，20=手续费就绪，30=交易待确认，40=交易成功，-10=手续费转入失败，-30=交易提交异常，-40=交易失败',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_admin_sub_user
-- ----------------------------
DROP TABLE IF EXISTS `nt_admin_sub_user`;
CREATE TABLE `nt_admin_sub_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `name` varchar(32) NOT NULL COMMENT '名字',
  `user_name` varchar(32) NOT NULL COMMENT '账号',
  `login_password` varchar(128) NOT NULL COMMENT '登陆密码',
  `salt` varchar(32) NOT NULL COMMENT '盐值',
  `status` tinyint(4) NOT NULL COMMENT '用户状态：0=冻结，1=正常',
  `user_type` tinyint(4) NOT NULL COMMENT '用户类型',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_admin_summary
-- ----------------------------
DROP TABLE IF EXISTS `nt_admin_summary`;
CREATE TABLE `nt_admin_summary` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `total_member_count` bigint(20) DEFAULT NULL,
  `new_member_count` bigint(20) DEFAULT NULL,
  `total_deposit_usdt` decimal(40,20) DEFAULT NULL,
  `total_coin_exchange` decimal(40,20) DEFAULT NULL,
  `total_usdt_exchange` decimal(40,20) DEFAULT NULL,
  `total_usdt_withdraw` decimal(40,20) DEFAULT NULL,
  `total_fee_withdraw` decimal(40,20) DEFAULT NULL,
  `total_usdt_payment` decimal(40,20) DEFAULT NULL,
  `total_game_count_coin` bigint(20) DEFAULT NULL,
  `total_bet_amount_coin` decimal(40,20) DEFAULT NULL,
  `insurance_profit_coin` decimal(40,20) DEFAULT NULL,
  `total_dividend_amount_coin` decimal(40,20) DEFAULT NULL,
  `total_refer_dividend_amount_coin` decimal(40,20) DEFAULT NULL,
  `total_agent_dividend_amount_coin` decimal(40,20) DEFAULT NULL,
  `total_game_count_usdt` bigint(20) DEFAULT NULL,
  `total_bet_amount_usdt` decimal(40,20) DEFAULT NULL,
  `insurance_profit_usdt` decimal(40,20) DEFAULT NULL,
  `total_dividend_amount_usdt` decimal(40,20) DEFAULT NULL,
  `total_refer_dividend_amount_usdt` decimal(40,20) DEFAULT NULL,
  `total_agent_dividend_amount_usdt` decimal(40,20) DEFAULT NULL,
  `summary_day` date NOT NULL COMMENT '统计日期',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_admin_user
-- ----------------------------
DROP TABLE IF EXISTS `nt_admin_user`;
CREATE TABLE `nt_admin_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `app_user_id` bigint(20) DEFAULT NULL COMMENT '所属APP用户ID',
  `name` varchar(32) NOT NULL COMMENT '名称',
  `user_name` varchar(32) NOT NULL COMMENT '用户名',
  `login_password` varchar(128) NOT NULL COMMENT '登陆密码',
  `salt` varchar(64) NOT NULL COMMENT '盐值',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `user_type` tinyint(4) NOT NULL COMMENT '用户类型',
  `telegram_user_id` bigint(20) DEFAULT NULL COMMENT 'tgID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_admin_withdraw_config
-- ----------------------------
DROP TABLE IF EXISTS `nt_admin_withdraw_config`;
CREATE TABLE `nt_admin_withdraw_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `trc_enable` tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否开启TRC充值',
  `trc_addr` varchar(128) DEFAULT NULL,
  `trc_private_key` varchar(255) DEFAULT NULL,
  `erc_enable` tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否开启ERC充值',
  `erc_addr` varchar(255) DEFAULT NULL,
  `erc_private_key` varchar(255) DEFAULT NULL,
  `min_amount_limit` decimal(40,20) NOT NULL DEFAULT '0.00000000000000000000' COMMENT '最小充值金额限制',
  `max_amount_limit` decimal(40,20) DEFAULT '99999999.00000000000000000000' COMMENT '最大充值金额限制',
  `day_times_limit` int(11) DEFAULT NULL COMMENT '每日最大提现次数',
  `no_audit_amount` decimal(40,20) DEFAULT NULL COMMENT '免审金额',
  `fee_type_change_threshold` decimal(40,20) DEFAULT NULL COMMENT '手续费计算类型阈值',
  `fee_fix` decimal(40,20) DEFAULT NULL COMMENT '固定手续费',
  `fee_relative` decimal(40,20) DEFAULT NULL COMMENT '手续费百分比',
  `mark` varchar(255) DEFAULT NULL COMMENT '备注说明',
  `verify_user_name` varchar(32) DEFAULT NULL COMMENT '修改人账号',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_config
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_config`;
CREATE TABLE `nt_app_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) DEFAULT NULL,
  `param_key` varchar(64) NOT NULL COMMENT '配置KEY',
  `param_value` text COMMENT '配置值',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT ' 配置的状态，为0表示失效，为1表示有效',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_notice
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_notice`;
CREATE TABLE `nt_app_notice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `title` varchar(255) NOT NULL COMMENT '标题',
  `preview_img` varchar(255) DEFAULT NULL COMMENT '预览图',
  `content` varchar(255) NOT NULL COMMENT '内容',
  `show_home` tinyint(4) NOT NULL COMMENT '是否展示在首页',
  `weight` int(11) NOT NULL COMMENT '权重',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_order_chain
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_order_chain`;
CREATE TABLE `nt_app_order_chain` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_no` bigint(20) NOT NULL COMMENT '编号',
  `queue_id` bigint(20) NOT NULL COMMENT '队列ID，同一队列订单串行',
  `from_addr` varchar(64) NOT NULL COMMENT '来源地址',
  `trans_hash` varchar(128) DEFAULT NULL COMMENT '交易HASH',
  `to_addr` varchar(64) NOT NULL COMMENT '目标地址',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_type` tinyint(4) NOT NULL COMMENT '订单类型：1=购买SP',
  `biz_param` varchar(255) NOT NULL COMMENT '业务属性：自定义JSON',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注说明',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `amount` decimal(40,20) DEFAULT NULL COMMENT '金额',
  `realAmount` decimal(40,20) DEFAULT NULL COMMENT '实际金额',
  `feeAmount` decimal(40,20) DEFAULT NULL COMMENT '手续费金额',
  `protocol` tinyint(4) DEFAULT NULL COMMENT '协议',
  `verifyUserName` varchar(32) DEFAULT NULL COMMENT '审核用户账号',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `udx_order_no` (`order_no`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_telegram_bot
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_telegram_bot`;
CREATE TABLE `nt_app_telegram_bot` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '管理员ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `name` varchar(32) NOT NULL COMMENT '机器人名称',
  `username` varchar(32) NOT NULL COMMENT '机器人用户名',
  `token` varchar(64) NOT NULL COMMENT '机器人Token',
  `callback_key` varchar(32) NOT NULL COMMENT '回调KEY',
  `thread_num` int(11) NOT NULL DEFAULT '3' COMMENT '并发线程数',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：1=启用，0=禁用',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_telegram_config
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_telegram_config`;
CREATE TABLE `nt_app_telegram_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '管理员ID',
  `telegram_user_id` bigint(20) NOT NULL COMMENT 'TG用户ID',
  `language` tinyint(4) NOT NULL COMMENT '语言',
  `user_id` bigint(20) DEFAULT NULL COMMENT '所属用户ID',
  `refer_user_id` bigint(20) DEFAULT NULL COMMENT '推荐用户ID',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user`;
CREATE TABLE `nt_app_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sex` tinyint(4) NOT NULL COMMENT '性别',
  `avatar` varchar(255) DEFAULT NULL,
  `name` varchar(32) NOT NULL COMMENT '名称',
  `user_type` tinyint(4) NOT NULL COMMENT '用户类型',
  `refer_code` varchar(16) NOT NULL COMMENT '推荐码',
  `mobile` varchar(16) NOT NULL COMMENT '手机号码',
  `account` varchar(64) DEFAULT NULL COMMENT '账号',
  `refer_chain` varchar(255) DEFAULT NULL COMMENT '完整推荐链路',
  `refer_user_id` bigint(20) NOT NULL COMMENT '推荐用户ID',
  `vip_level` int(11) NOT NULL COMMENT '会员等级',
  `telegram_user_id` bigint(20) DEFAULT NULL COMMENT 'tg用户ID',
  `login_password` varchar(255) DEFAULT NULL COMMENT '登录密码',
  `pay_password` varchar(255) DEFAULT NULL COMMENT '支付密码',
  `salt` varchar(64) DEFAULT NULL COMMENT '盐值',
  `status` tinyint(4) NOT NULL COMMENT '用户状态：0=冻结，1=正常',
  `last_login_time` datetime DEFAULT NULL COMMENT '最近登陆时间',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user_config
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user_config`;
CREATE TABLE `nt_app_user_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `user_id` bigint(20) NOT NULL,
  `param_key` varchar(128) NOT NULL,
  `param_value` varchar(512) NOT NULL,
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user_dividend_conf
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user_dividend_conf`;
CREATE TABLE `nt_app_user_dividend_conf` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_type` tinyint(4) NOT NULL COMMENT '用户类型',
  `dividend_rate` decimal(40,20) NOT NULL COMMENT '分成比例',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user_dividend_day
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user_dividend_day`;
CREATE TABLE `nt_app_user_dividend_day` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_type` tinyint(4) NOT NULL COMMENT '用户类型',
  `amount` decimal(40,20) NOT NULL COMMENT '抽水金额',
  `dividend_day` date NOT NULL COMMENT '日期',
  `status` tinyint(4) NOT NULL COMMENT '状态：0=待处理，1=已完成',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user_dividend_log
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user_dividend_log`;
CREATE TABLE `nt_app_user_dividend_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `from_user_id` bigint(20) NOT NULL COMMENT '来源用户ID',
  `to_user_id` bigint(20) NOT NULL COMMENT '目标用户ID',
  `user_type` tinyint(4) NOT NULL COMMENT '用户类型',
  `amount` decimal(40,20) NOT NULL COMMENT '金额',
  `dividend_rate` decimal(40,20) NOT NULL COMMENT '分成比例',
  `status` tinyint(4) NOT NULL COMMENT '状态：0=待处理，1=已完成',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user_wallet`;
CREATE TABLE `nt_app_user_wallet` (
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
) ENGINE=InnoDB AUTO_INCREMENT=166871777151045 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_user_wallet_log
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_user_wallet_log`;
CREATE TABLE `nt_app_user_wallet_log` (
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
) ENGINE=InnoDB AUTO_INCREMENT=166945760477254 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_app_wallet_charge
-- ----------------------------
DROP TABLE IF EXISTS `nt_app_wallet_charge`;
CREATE TABLE `nt_app_wallet_charge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
  `charge_amount` decimal(40,20) NOT NULL COMMENT '充值金额',
  `biz_type` int(11) NOT NULL COMMENT '业务类型',
  `biz_Id` varchar(128) NOT NULL COMMENT '业务ID',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_chain_event_log
-- ----------------------------
DROP TABLE IF EXISTS `nt_chain_event_log`;
CREATE TABLE `nt_chain_event_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) DEFAULT NULL COMMENT '所属管理员ID',
  `transaction_hash` varchar(66) NOT NULL COMMENT '交易hash',
  `event_type` varchar(32) NOT NULL COMMENT '事件类型',
  `content` varchar(512) NOT NULL COMMENT '日志内容',
  `status` tinyint(4) NOT NULL COMMENT '处理状态：0=待处理，1=成功，2=失败，-1=异常',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `udx_trasn_id_type` (`transaction_hash`,`event_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=166242908373056 DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_chain_gather_wallet
-- ----------------------------
DROP TABLE IF EXISTS `nt_chain_gather_wallet`;
CREATE TABLE `nt_chain_gather_wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `protocol` tinyint(4) NOT NULL COMMENT '协议',
  `addr` varchar(100) DEFAULT NULL COMMENT '地址',
  `private_key` varchar(255) DEFAULT NULL COMMENT '私钥',
  `password` varchar(255) DEFAULT NULL COMMENT '密码',
  `wallet_dir` varchar(255) DEFAULT NULL COMMENT '目录',
  `amount` decimal(40,20) NOT NULL COMMENT '钱包余额',
  `gather_threshold` decimal(40,20) NOT NULL COMMENT '归集阈值',
  `auto_gather` tinyint(4) NOT NULL COMMENT '是否开启自动归集',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_chain_user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `nt_chain_user_wallet`;
CREATE TABLE `nt_chain_user_wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
  `protocol` tinyint(4) NOT NULL COMMENT '钱包协议',
  `addr` varchar(128) NOT NULL COMMENT '地址',
  `private_key` varchar(128) NOT NULL COMMENT '私钥',
  `password` varchar(128) DEFAULT NULL COMMENT '钱包密码',
  `wallet_dir` varchar(128) DEFAULT NULL COMMENT '钱包目录',
  `amount` decimal(40,20) NOT NULL DEFAULT '0.00000000000000000000' COMMENT '钱包余额',
  `gas_amount` decimal(40,20) NOT NULL COMMENT 'GAS余额',
  `gather_status` tinyint(4) NOT NULL COMMENT '归集状态:0=未进行，1=归集中',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_holdem_player_stat
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_holdem_player_stat`;
CREATE TABLE `nt_game_holdem_player_stat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `player_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `table_id` bigint(20) NOT NULL,
  `wallet_type` tinyint(4) NOT NULL,
  `total_game_num` int(11) NOT NULL,
  `buy_in_amount` decimal(40,20) NOT NULL,
  `buy_out_amount` decimal(40,20) DEFAULT NULL,
  `small_bland_times` int(11) NOT NULL,
  `big_bland_times` int(11) NOT NULL,
  `status` tinyint(4) NOT NULL COMMENT '状态：0=进行中，1=完成',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_holdem_table_rule
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_holdem_table_rule`;
CREATE TABLE `nt_game_holdem_table_rule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `room_type` tinyint(4) NOT NULL,
  `table_type` tinyint(4) NOT NULL,
  `table_scale` tinyint(4) NOT NULL,
  `small_blind_amount` decimal(40,20) NOT NULL,
  `big_blind_amount` decimal(40,20) NOT NULL,
  `min_follow_amount` decimal(40,20) NOT NULL,
  `min_bet_amount` decimal(40,20) NOT NULL,
  `max_bet_amount` decimal(40,20) NOT NULL,
  `ante` decimal(40,20) NOT NULL,
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_info
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_info`;
CREATE TABLE `nt_game_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `table_id` bigint(20) NOT NULL COMMENT '所属桌子ID',
  `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
  `status` tinyint(4) NOT NULL COMMENT '游戏状态：1=进行中，0=已结束',
  `biz_value` text NOT NULL COMMENT '业务数据:JSON',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_player
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_player`;
CREATE TABLE `nt_game_player` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `name` varchar(64) NOT NULL COMMENT '名称',
  `room_type` tinyint(4) NOT NULL COMMENT '房间类型',
  `table_id` bigint(20) NOT NULL COMMENT '桌子ID',
  `game_id` bigint(20) NOT NULL COMMENT '游戏ID',
  `table_game_round` int(11) NOT NULL COMMENT '桌子游戏轮次',
  `chip_amount` decimal(40,20) NOT NULL COMMENT '可用金额',
  `total_chip_amount` decimal(40,20) NOT NULL COMMENT '总带入金额',
  `seat_no` int(11) DEFAULT NULL COMMENT '座位号',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `mark_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '标记状态',
  `biz_value` text NOT NULL COMMENT '业务数据:JSON',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_player_action
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_player_action`;
CREATE TABLE `nt_game_player_action` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `player_id` int(11) NOT NULL COMMENT '玩家ID',
  `wallet_type` varchar(255) NOT NULL COMMENT '钱包类型',
  `game_id` int(11) NOT NULL COMMENT '游戏ID',
  `room_type` varchar(255) NOT NULL COMMENT '房间类型',
  `table_id` bigint(20) NOT NULL COMMENT '桌子ID',
  `op_chip_amount` decimal(40,20) DEFAULT NULL COMMENT '操作注额',
  `before_player_chip_amount` decimal(40,20) DEFAULT NULL COMMENT '操作钱可用额度',
  `after_player_chip_amount` decimal(40,20) DEFAULT NULL COMMENT '操作后可用额度',
  `biz_value` text COMMENT '业务数据:JSON',
  `table_action` tinyint(4) NOT NULL COMMENT '桌子动作',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_room
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_room`;
CREATE TABLE `nt_game_room` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `room_type` tinyint(4) NOT NULL,
  `wallet_type` tinyint(4) NOT NULL,
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_table
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_table`;
CREATE TABLE `nt_game_table` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `room_type` tinyint(4) NOT NULL COMMENT '房间类型',
  `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
  `table_no` int(11) NOT NULL COMMENT '桌子编号',
  `game_round` int(11) NOT NULL COMMENT '游戏轮次',
  `game_id` bigint(20) NOT NULL COMMENT '游戏ID',
  `is_self_definition` tinyint(4) NOT NULL COMMENT '是否自定义',
  `password` varchar(32) DEFAULT NULL COMMENT '密码',
  `owner_user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
  `table_rule_id` bigint(20) NOT NULL COMMENT '桌子规则ID',
  `cur_player_num` int(11) NOT NULL COMMENT '当前玩家数量',
  `max_player_num` int(11) NOT NULL COMMENT '最大玩家数量',
  `status` tinyint(4) NOT NULL COMMENT '状态',
  `biz_value` text NOT NULL COMMENT '业务数据:JSON',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for nt_game_table_rule
-- ----------------------------
DROP TABLE IF EXISTS `nt_game_table_rule`;
CREATE TABLE `nt_game_table_rule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_user_id` bigint(20) NOT NULL COMMENT '所属管理员ID',
  `table_id` bigint(20) NOT NULL COMMENT '桌子ID',
  `room_type` tinyint(4) NOT NULL COMMENT '房间类型',
  `wallet_type` tinyint(4) NOT NULL COMMENT '钱包类型',
  `game_scale` tinyint(4) NOT NULL COMMENT '游戏规模',
  `table_player_num_limit` int(11) NOT NULL COMMENT '人数限制',
  `min_buy_in_amount` decimal(40,20) NOT NULL COMMENT '最小带入金额',
  `max_buy_in_amount` decimal(40,20) NOT NULL COMMENT '最大带入金额',
  `biz_value` text NOT NULL COMMENT '业务数据',
  `dividend_rate` decimal(40,20) NOT NULL COMMENT '抽水比例',
  `max_dividend_amount` decimal(40,20) NOT NULL COMMENT '最大抽水金额上限',
  `weight` int(11) NOT NULL COMMENT '权重',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;
