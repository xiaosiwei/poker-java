ALTER TABLE `cds`.`cds_app_user`
    ADD COLUMN `telegram_user_id` bigint(20) NULL COMMENT '所属telegram用户ID' AFTER `refer_user_id`,
ADD COLUMN `private_key` varchar(255) NULL COMMENT '用户钱包私钥' AFTER `telegram_user_id`;

CREATE TABLE `cds_app_telegram_config`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT,
    `telegram_user_id` bigint(20) DEFAULT NULL COMMENT '所属telegram用户ID',
    `language`         int(11) NOT NULL COMMENT '默认语言：1=中文，2=英文',
    `default_user_id`  bigint(20) NOT NULL COMMENT '默认用户ID',
    `create_time`      datetime DEFAULT NULL,
    `update_time`      datetime DEFAULT NULL,
    `deleted`          tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删键',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=163068919152653 DEFAULT CHARSET=utf8mb4;