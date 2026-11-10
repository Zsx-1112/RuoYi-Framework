/*
 Navicat Premium Dump SQL

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3306
 Source Schema         : ry-cloud

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 22/09/2026 22:19:15
*/

SET NAMES utf8mb4;
SET
FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for act_evt_log
-- ----------------------------
DROP TABLE IF EXISTS `act_evt_log`;
CREATE TABLE `act_evt_log`
(
    `LOG_NR_`       bigint       NOT NULL AUTO_INCREMENT,
    `TYPE_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXECUTION_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TIME_STAMP_`   timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    `USER_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DATA_`         longblob NULL,
    `LOCK_OWNER_`   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `LOCK_TIME_`    timestamp(3) NULL DEFAULT NULL,
    `IS_PROCESSED_` tinyint NULL DEFAULT 0,
    PRIMARY KEY (`LOG_NR_`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_evt_log
-- ----------------------------

-- ----------------------------
-- Table structure for act_ge_bytearray
-- ----------------------------
DROP TABLE IF EXISTS `act_ge_bytearray`;
CREATE TABLE `act_ge_bytearray`
(
    `ID_`            varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`           int NULL DEFAULT NULL,
    `NAME_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DEPLOYMENT_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BYTES_`         longblob NULL,
    `GENERATED_`     tinyint NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX            `ACT_IDX_BYTEAR_DEPL`(`DEPLOYMENT_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_BYTEARR_DEPL` FOREIGN KEY (`DEPLOYMENT_ID_`) REFERENCES `act_re_deployment` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ge_bytearray
-- ----------------------------

-- ----------------------------
-- Table structure for act_ge_property
-- ----------------------------
DROP TABLE IF EXISTS `act_ge_property`;
CREATE TABLE `act_ge_property`
(
    `NAME_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `VALUE_` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REV_`   int NULL DEFAULT NULL,
    PRIMARY KEY (`NAME_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ge_property
-- ----------------------------
INSERT INTO `act_ge_property`
VALUES ('cfg.execution-related-entities-count', 'true', 1);
INSERT INTO `act_ge_property`
VALUES ('cfg.task-related-entities-count', 'true', 1);
INSERT INTO `act_ge_property`
VALUES ('common.schema.version', '7.2.0.2', 1);
INSERT INTO `act_ge_property`
VALUES ('eventregistry.schema.version', '7.2.0.2', 1);
INSERT INTO `act_ge_property`
VALUES ('next.dbid', '1', 1);
INSERT INTO `act_ge_property`
VALUES ('schema.history', 'create(7.2.0.2)', 1);
INSERT INTO `act_ge_property`
VALUES ('schema.version', '7.2.0.2', 1);

-- ----------------------------
-- Table structure for act_hi_actinst
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_actinst`;
CREATE TABLE `act_hi_actinst`
(
    `ID_`                varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`               int NULL DEFAULT 1,
    `PROC_DEF_ID_`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `PROC_INST_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `EXECUTION_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `ACT_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `TASK_ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CALL_PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACT_NAME_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACT_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `ASSIGNEE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `COMPLETED_BY_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `START_TIME_`        datetime(3) NOT NULL,
    `END_TIME_`          datetime(3) NULL DEFAULT NULL,
    `TRANSACTION_ORDER_` int NULL DEFAULT NULL,
    `DURATION_`          bigint NULL DEFAULT NULL,
    `DELETE_REASON_`     varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                `ACT_IDX_HI_ACT_INST_START`(`START_TIME_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_ACT_INST_END`(`END_TIME_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_ACT_INST_PROCINST`(`PROC_INST_ID_` ASC, `ACT_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_ACT_INST_EXEC`(`EXECUTION_ID_` ASC, `ACT_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_actinst
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_attachment
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_attachment`;
CREATE TABLE `act_hi_attachment`
(
    `ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`          int NULL DEFAULT NULL,
    `USER_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `NAME_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DESCRIPTION_`  varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `URL_`          varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CONTENT_ID_`   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TIME_`         datetime(3) NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_attachment
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_comment
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_comment`;
CREATE TABLE `act_hi_comment`
(
    `ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TIME_`         datetime(3) NOT NULL,
    `USER_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACTION_`       varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `MESSAGE_`      varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `FULL_MSG_`     longblob NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_comment
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_detail
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_detail`;
CREATE TABLE `act_hi_detail`
(
    `ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXECUTION_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACT_INST_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `NAME_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `VAR_TYPE_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REV_`          int NULL DEFAULT NULL,
    `TIME_`         datetime(3) NOT NULL,
    `BYTEARRAY_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DOUBLE_` double NULL DEFAULT NULL,
    `LONG_`         bigint NULL DEFAULT NULL,
    `TEXT_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TEXT2_`        varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX           `ACT_IDX_HI_DETAIL_PROC_INST`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX           `ACT_IDX_HI_DETAIL_ACT_INST`(`ACT_INST_ID_` ASC) USING BTREE,
    INDEX           `ACT_IDX_HI_DETAIL_TIME`(`TIME_` ASC) USING BTREE,
    INDEX           `ACT_IDX_HI_DETAIL_NAME`(`NAME_` ASC) USING BTREE,
    INDEX           `ACT_IDX_HI_DETAIL_TASK_ID`(`TASK_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_detail
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_entitylink
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_entitylink`;
CREATE TABLE `act_hi_entitylink`
(
    `ID_`                      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `LINK_TYPE_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`             datetime(3) NULL DEFAULT NULL,
    `SCOPE_ID_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PARENT_ELEMENT_ID_`       varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REF_SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REF_SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REF_SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ROOT_SCOPE_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ROOT_SCOPE_TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HIERARCHY_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                      `ACT_IDX_HI_ENT_LNK_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE,
    INDEX                      `ACT_IDX_HI_ENT_LNK_REF_SCOPE`(`REF_SCOPE_ID_` ASC, `REF_SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE,
    INDEX                      `ACT_IDX_HI_ENT_LNK_ROOT_SCOPE`(`ROOT_SCOPE_ID_` ASC, `ROOT_SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE,
    INDEX                      `ACT_IDX_HI_ENT_LNK_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_entitylink
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_identitylink
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_identitylink`;
CREATE TABLE `act_hi_identitylink`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `GROUP_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `USER_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`         datetime(3) NULL DEFAULT NULL,
    `PROC_INST_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_HI_IDENT_LNK_USER`(`USER_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_HI_IDENT_LNK_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_HI_IDENT_LNK_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_HI_IDENT_LNK_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_HI_IDENT_LNK_TASK`(`TASK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_HI_IDENT_LNK_PROCINST`(`PROC_INST_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_identitylink
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_procinst
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_procinst`;
CREATE TABLE `act_hi_procinst`
(
    `ID_`                        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                       int NULL DEFAULT 1,
    `PROC_INST_ID_`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `BUSINESS_KEY_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`               varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `START_TIME_`                datetime(3) NOT NULL,
    `END_TIME_`                  datetime(3) NULL DEFAULT NULL,
    `DURATION_`                  bigint NULL DEFAULT NULL,
    `START_USER_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `START_ACT_ID_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `END_ACT_ID_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUPER_PROCESS_INSTANCE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DELETE_REASON_`             varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    `NAME_`                      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CALLBACK_ID_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CALLBACK_TYPE_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REFERENCE_ID_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REFERENCE_TYPE_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROPAGATED_STAGE_INST_ID_`  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BUSINESS_STATUS_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    UNIQUE INDEX `PROC_INST_ID_`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX                        `ACT_IDX_HI_PRO_INST_END`(`END_TIME_` ASC) USING BTREE,
    INDEX                        `ACT_IDX_HI_PRO_I_BUSKEY`(`BUSINESS_KEY_` ASC) USING BTREE,
    INDEX                        `ACT_IDX_HI_PRO_SUPER_PROCINST`(`SUPER_PROCESS_INSTANCE_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_procinst
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_taskinst
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_taskinst`;
CREATE TABLE `act_hi_taskinst`
(
    `ID_`                       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                      int NULL DEFAULT 1,
    `PROC_DEF_ID_`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_DEF_ID_`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_DEF_KEY_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXECUTION_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROPAGATED_STAGE_INST_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `STATE_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `NAME_`                     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PARENT_TASK_ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DESCRIPTION_`              varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `OWNER_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ASSIGNEE_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `START_TIME_`               datetime(3) NOT NULL,
    `IN_PROGRESS_TIME_`         datetime(3) NULL DEFAULT NULL,
    `IN_PROGRESS_STARTED_BY_`   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CLAIM_TIME_`               datetime(3) NULL DEFAULT NULL,
    `CLAIMED_BY_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUSPENDED_TIME_`           datetime(3) NULL DEFAULT NULL,
    `SUSPENDED_BY_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `END_TIME_`                 datetime(3) NULL DEFAULT NULL,
    `COMPLETED_BY_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DURATION_`                 bigint NULL DEFAULT NULL,
    `DELETE_REASON_`            varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PRIORITY_`                 int NULL DEFAULT NULL,
    `IN_PROGRESS_DUE_DATE_`     datetime(3) NULL DEFAULT NULL,
    `DUE_DATE_`                 datetime(3) NULL DEFAULT NULL,
    `FORM_KEY_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CATEGORY_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    `LAST_UPDATED_TIME_`        datetime(3) NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                       `ACT_IDX_HI_TASK_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                       `ACT_IDX_HI_TASK_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                       `ACT_IDX_HI_TASK_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                       `ACT_IDX_HI_TASK_INST_PROCINST`(`PROC_INST_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_taskinst
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_tsk_log
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_tsk_log`;
CREATE TABLE `act_hi_tsk_log`
(
    `ID_`                  bigint                                                NOT NULL AUTO_INCREMENT,
    `TYPE_`                varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `TIME_STAMP_`          timestamp(3)                                          NOT NULL,
    `USER_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DATA_`                varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXECUTION_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_ACT_HI_TSK_LOG_TASK`(`TASK_ID_` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_tsk_log
-- ----------------------------

-- ----------------------------
-- Table structure for act_hi_varinst
-- ----------------------------
DROP TABLE IF EXISTS `act_hi_varinst`;
CREATE TABLE `act_hi_varinst`
(
    `ID_`                varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`               int NULL DEFAULT 1,
    `PROC_INST_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXECUTION_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `NAME_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `VAR_TYPE_`          varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BYTEARRAY_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DOUBLE_` double NULL DEFAULT NULL,
    `LONG_`              bigint NULL DEFAULT NULL,
    `TEXT_`              varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TEXT2_`             varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `META_INFO_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`       datetime(3) NULL DEFAULT NULL,
    `LAST_UPDATED_TIME_` datetime(3) NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                `ACT_IDX_HI_PROCVAR_NAME_TYPE`(`NAME_` ASC, `VAR_TYPE_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_VAR_SCOPE_ID_TYPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_VAR_SUB_ID_TYPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_PROCVAR_PROC_INST`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_PROCVAR_TASK_ID`(`TASK_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_HI_PROCVAR_EXE`(`EXECUTION_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_hi_varinst
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_bytearray
-- ----------------------------
DROP TABLE IF EXISTS `act_id_bytearray`;
CREATE TABLE `act_id_bytearray`
(
    `ID_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`   int NULL DEFAULT NULL,
    `NAME_`  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BYTES_` longblob NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_bytearray
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_group
-- ----------------------------
DROP TABLE IF EXISTS `act_id_group`;
CREATE TABLE `act_id_group`
(
    `ID_`   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`  int NULL DEFAULT NULL,
    `NAME_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_group
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_info
-- ----------------------------
DROP TABLE IF EXISTS `act_id_info`;
CREATE TABLE `act_id_info`
(
    `ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`       int NULL DEFAULT NULL,
    `USER_ID_`   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `KEY_`       varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `VALUE_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PASSWORD_`  longblob NULL,
    `PARENT_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_info
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_membership
-- ----------------------------
DROP TABLE IF EXISTS `act_id_membership`;
CREATE TABLE `act_id_membership`
(
    `USER_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `GROUP_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    PRIMARY KEY (`USER_ID_`, `GROUP_ID_`) USING BTREE,
    INDEX       `ACT_FK_MEMB_GROUP`(`GROUP_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_MEMB_GROUP` FOREIGN KEY (`GROUP_ID_`) REFERENCES `act_id_group` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_MEMB_USER` FOREIGN KEY (`USER_ID_`) REFERENCES `act_id_user` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_membership
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_priv
-- ----------------------------
DROP TABLE IF EXISTS `act_id_priv`;
CREATE TABLE `act_id_priv`
(
    `ID_`   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `NAME_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    UNIQUE INDEX `ACT_UNIQ_PRIV_NAME`(`NAME_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_priv
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_priv_mapping
-- ----------------------------
DROP TABLE IF EXISTS `act_id_priv_mapping`;
CREATE TABLE `act_id_priv_mapping`
(
    `ID_`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `PRIV_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `USER_ID_`  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `GROUP_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX       `ACT_FK_PRIV_MAPPING`(`PRIV_ID_` ASC) USING BTREE,
    INDEX       `ACT_IDX_PRIV_USER`(`USER_ID_` ASC) USING BTREE,
    INDEX       `ACT_IDX_PRIV_GROUP`(`GROUP_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_PRIV_MAPPING` FOREIGN KEY (`PRIV_ID_`) REFERENCES `act_id_priv` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_priv_mapping
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_property
-- ----------------------------
DROP TABLE IF EXISTS `act_id_property`;
CREATE TABLE `act_id_property`
(
    `NAME_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `VALUE_` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REV_`   int NULL DEFAULT NULL,
    PRIMARY KEY (`NAME_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_property
-- ----------------------------
INSERT INTO `act_id_property`
VALUES ('schema.version', '7.2.0.2', 1);

-- ----------------------------
-- Table structure for act_id_token
-- ----------------------------
DROP TABLE IF EXISTS `act_id_token`;
CREATE TABLE `act_id_token`
(
    `ID_`          varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`         int NULL DEFAULT NULL,
    `TOKEN_VALUE_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TOKEN_DATE_`  timestamp(3) NULL DEFAULT NULL,
    `IP_ADDRESS_`  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `USER_AGENT_`  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `USER_ID_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TOKEN_DATA_`  varchar(2000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_token
-- ----------------------------

-- ----------------------------
-- Table structure for act_id_user
-- ----------------------------
DROP TABLE IF EXISTS `act_id_user`;
CREATE TABLE `act_id_user`
(
    `ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`          int NULL DEFAULT NULL,
    `FIRST_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `LAST_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DISPLAY_NAME_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EMAIL_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PWD_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PICTURE_ID_`   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_id_user
-- ----------------------------

-- ----------------------------
-- Table structure for act_procdef_info
-- ----------------------------
DROP TABLE IF EXISTS `act_procdef_info`;
CREATE TABLE `act_procdef_info`
(
    `ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `PROC_DEF_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`          int NULL DEFAULT NULL,
    `INFO_JSON_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    UNIQUE INDEX `ACT_UNIQ_INFO_PROCDEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    INDEX           `ACT_IDX_INFO_PROCDEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    INDEX           `ACT_FK_INFO_JSON_BA`(`INFO_JSON_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_INFO_JSON_BA` FOREIGN KEY (`INFO_JSON_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_INFO_PROCDEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_procdef_info
-- ----------------------------

-- ----------------------------
-- Table structure for act_re_deployment
-- ----------------------------
DROP TABLE IF EXISTS `act_re_deployment`;
CREATE TABLE `act_re_deployment`
(
    `ID_`                   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `NAME_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CATEGORY_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `KEY_`                  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    `DEPLOY_TIME_`          timestamp(3) NULL DEFAULT NULL,
    `DERIVED_FROM_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DERIVED_FROM_ROOT_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PARENT_DEPLOYMENT_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ENGINE_VERSION_`       varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_re_deployment
-- ----------------------------

-- ----------------------------
-- Table structure for act_re_model
-- ----------------------------
DROP TABLE IF EXISTS `act_re_model`;
CREATE TABLE `act_re_model`
(
    `ID_`                           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                          int NULL DEFAULT NULL,
    `NAME_`                         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `KEY_`                          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CATEGORY_`                     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`                  timestamp(3) NULL DEFAULT NULL,
    `LAST_UPDATE_TIME_`             timestamp(3) NULL DEFAULT NULL,
    `VERSION_`                      int NULL DEFAULT NULL,
    `META_INFO_`                    varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DEPLOYMENT_ID_`                varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EDITOR_SOURCE_VALUE_ID_`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EDITOR_SOURCE_EXTRA_VALUE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                           `ACT_FK_MODEL_SOURCE`(`EDITOR_SOURCE_VALUE_ID_` ASC) USING BTREE,
    INDEX                           `ACT_FK_MODEL_SOURCE_EXTRA`(`EDITOR_SOURCE_EXTRA_VALUE_ID_` ASC) USING BTREE,
    INDEX                           `ACT_FK_MODEL_DEPLOYMENT`(`DEPLOYMENT_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_MODEL_DEPLOYMENT` FOREIGN KEY (`DEPLOYMENT_ID_`) REFERENCES `act_re_deployment` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_MODEL_SOURCE` FOREIGN KEY (`EDITOR_SOURCE_VALUE_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_MODEL_SOURCE_EXTRA` FOREIGN KEY (`EDITOR_SOURCE_EXTRA_VALUE_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_re_model
-- ----------------------------

-- ----------------------------
-- Table structure for act_re_procdef
-- ----------------------------
DROP TABLE IF EXISTS `act_re_procdef`;
CREATE TABLE `act_re_procdef`
(
    `ID_`                     varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                    int NULL DEFAULT NULL,
    `CATEGORY_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `NAME_`                   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `KEY_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `VERSION_`                int                                                    NOT NULL,
    `DEPLOYMENT_ID_`          varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RESOURCE_NAME_`          varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DGRM_RESOURCE_NAME_`     varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DESCRIPTION_`            varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HAS_START_FORM_KEY_`     tinyint NULL DEFAULT NULL,
    `HAS_GRAPHICAL_NOTATION_` tinyint NULL DEFAULT NULL,
    `SUSPENSION_STATE_`       int NULL DEFAULT NULL,
    `TENANT_ID_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    `ENGINE_VERSION_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DERIVED_FROM_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DERIVED_FROM_ROOT_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DERIVED_VERSION_`        int                                                    NOT NULL DEFAULT 0,
    PRIMARY KEY (`ID_`) USING BTREE,
    UNIQUE INDEX `ACT_UNIQ_PROCDEF`(`KEY_` ASC, `VERSION_` ASC, `DERIVED_VERSION_` ASC, `TENANT_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_re_procdef
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_actinst
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_actinst`;
CREATE TABLE `act_ru_actinst`
(
    `ID_`                varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`               int NULL DEFAULT 1,
    `PROC_DEF_ID_`       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `PROC_INST_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `EXECUTION_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `ACT_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `TASK_ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CALL_PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACT_NAME_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACT_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `ASSIGNEE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `COMPLETED_BY_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `START_TIME_`        datetime(3) NOT NULL,
    `END_TIME_`          datetime(3) NULL DEFAULT NULL,
    `DURATION_`          bigint NULL DEFAULT NULL,
    `TRANSACTION_ORDER_` int NULL DEFAULT NULL,
    `DELETE_REASON_`     varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_START`(`START_TIME_` ASC) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_END`(`END_TIME_` ASC) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_PROC`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_PROC_ACT`(`PROC_INST_ID_` ASC, `ACT_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_EXEC`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_EXEC_ACT`(`EXECUTION_ID_` ASC, `ACT_ID_` ASC) USING BTREE,
    INDEX                `ACT_IDX_RU_ACTI_TASK`(`TASK_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_actinst
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_deadletter_job
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_deadletter_job`;
CREATE TABLE `act_ru_deadletter_job`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                 int NULL DEFAULT NULL,
    `CATEGORY_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `EXCLUSIVE_`           tinyint(1) NULL DEFAULT NULL,
    `EXECUTION_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROCESS_INSTANCE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_NAME_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CORRELATION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_STACK_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_MSG_`       varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DUEDATE_`             timestamp(3) NULL DEFAULT NULL,
    `REPEAT_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_TYPE_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_CFG_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CUSTOM_VALUES_ID_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`         timestamp(3) NULL DEFAULT NULL,
    `TENANT_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_DEADLETTER_JOB_EXCEPTION_STACK_ID`(`EXCEPTION_STACK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_DEADLETTER_JOB_CUSTOM_VALUES_ID`(`CUSTOM_VALUES_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_DEADLETTER_JOB_CORRELATION_ID`(`CORRELATION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_DJOB_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_DJOB_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_DJOB_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_FK_DEADLETTER_JOB_EXECUTION`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_DEADLETTER_JOB_PROCESS_INSTANCE`(`PROCESS_INSTANCE_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_DEADLETTER_JOB_PROC_DEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_DEADLETTER_JOB_CUSTOM_VALUES` FOREIGN KEY (`CUSTOM_VALUES_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_DEADLETTER_JOB_EXCEPTION` FOREIGN KEY (`EXCEPTION_STACK_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_DEADLETTER_JOB_EXECUTION` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_DEADLETTER_JOB_PROC_DEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_DEADLETTER_JOB_PROCESS_INSTANCE` FOREIGN KEY (`PROCESS_INSTANCE_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_deadletter_job
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_entitylink
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_entitylink`;
CREATE TABLE `act_ru_entitylink`
(
    `ID_`                      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                     int NULL DEFAULT NULL,
    `CREATE_TIME_`             datetime(3) NULL DEFAULT NULL,
    `LINK_TYPE_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PARENT_ELEMENT_ID_`       varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REF_SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REF_SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REF_SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ROOT_SCOPE_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ROOT_SCOPE_TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HIERARCHY_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                      `ACT_IDX_ENT_LNK_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE,
    INDEX                      `ACT_IDX_ENT_LNK_REF_SCOPE`(`REF_SCOPE_ID_` ASC, `REF_SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE,
    INDEX                      `ACT_IDX_ENT_LNK_ROOT_SCOPE`(`ROOT_SCOPE_ID_` ASC, `ROOT_SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE,
    INDEX                      `ACT_IDX_ENT_LNK_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC, `LINK_TYPE_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_entitylink
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_event_subscr
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_event_subscr`;
CREATE TABLE `act_ru_event_subscr`
(
    `ID_`                   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                  int NULL DEFAULT NULL,
    `EVENT_TYPE_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `EVENT_NAME_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXECUTION_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACTIVITY_ID_`          varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CONFIGURATION_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATED_`              timestamp(3)                                           NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    `PROC_DEF_ID_`          varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_KEY_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `LOCK_TIME_`            timestamp(3) NULL DEFAULT NULL,
    `LOCK_OWNER_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                   `ACT_IDX_EVENT_SUBSCR_CONFIG_`(`CONFIGURATION_` ASC) USING BTREE,
    INDEX                   `ACT_IDX_EVENT_SUBSCR_EXEC_ID`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                   `ACT_IDX_EVENT_SUBSCR_PROC_ID`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX                   `ACT_IDX_EVENT_SUBSCR_SCOPEREF_`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_EVENT_EXEC` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_event_subscr
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_execution
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_execution`;
CREATE TABLE `act_ru_execution`
(
    `ID_`                        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                       int NULL DEFAULT NULL,
    `PROC_INST_ID_`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BUSINESS_KEY_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PARENT_ID_`                 varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`               varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUPER_EXEC_`                varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ROOT_PROC_INST_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ACT_ID_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `IS_ACTIVE_`                 tinyint NULL DEFAULT NULL,
    `IS_CONCURRENT_`             tinyint NULL DEFAULT NULL,
    `IS_SCOPE_`                  tinyint NULL DEFAULT NULL,
    `IS_EVENT_SCOPE_`            tinyint NULL DEFAULT NULL,
    `IS_MI_ROOT_`                tinyint NULL DEFAULT NULL,
    `SUSPENSION_STATE_`          int NULL DEFAULT NULL,
    `CACHED_ENT_STATE_`          int NULL DEFAULT NULL,
    `TENANT_ID_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    `NAME_`                      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `START_ACT_ID_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `START_TIME_`                datetime(3) NULL DEFAULT NULL,
    `START_USER_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `LOCK_TIME_`                 timestamp(3) NULL DEFAULT NULL,
    `LOCK_OWNER_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `IS_COUNT_ENABLED_`          tinyint NULL DEFAULT NULL,
    `EVT_SUBSCR_COUNT_`          int NULL DEFAULT NULL,
    `TASK_COUNT_`                int NULL DEFAULT NULL,
    `JOB_COUNT_`                 int NULL DEFAULT NULL,
    `TIMER_JOB_COUNT_`           int NULL DEFAULT NULL,
    `SUSP_JOB_COUNT_`            int NULL DEFAULT NULL,
    `DEADLETTER_JOB_COUNT_`      int NULL DEFAULT NULL,
    `EXTERNAL_WORKER_JOB_COUNT_` int NULL DEFAULT NULL,
    `VAR_COUNT_`                 int NULL DEFAULT NULL,
    `ID_LINK_COUNT_`             int NULL DEFAULT NULL,
    `CALLBACK_ID_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CALLBACK_TYPE_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REFERENCE_ID_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `REFERENCE_TYPE_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROPAGATED_STAGE_INST_ID_`  varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BUSINESS_STATUS_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                        `ACT_IDX_EXEC_BUSKEY`(`BUSINESS_KEY_` ASC) USING BTREE,
    INDEX                        `ACT_IDC_EXEC_ROOT`(`ROOT_PROC_INST_ID_` ASC) USING BTREE,
    INDEX                        `ACT_IDX_EXEC_REF_ID_`(`REFERENCE_ID_` ASC) USING BTREE,
    INDEX                        `ACT_FK_EXE_PROCINST`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX                        `ACT_FK_EXE_PARENT`(`PARENT_ID_` ASC) USING BTREE,
    INDEX                        `ACT_FK_EXE_SUPER`(`SUPER_EXEC_` ASC) USING BTREE,
    INDEX                        `ACT_FK_EXE_PROCDEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_EXE_PARENT` FOREIGN KEY (`PARENT_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_EXE_PROCDEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_EXE_PROCINST` FOREIGN KEY (`PROC_INST_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `ACT_FK_EXE_SUPER` FOREIGN KEY (`SUPER_EXEC_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_execution
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_external_job
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_external_job`;
CREATE TABLE `act_ru_external_job`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                 int NULL DEFAULT NULL,
    `CATEGORY_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `LOCK_EXP_TIME_`       timestamp(3) NULL DEFAULT NULL,
    `LOCK_OWNER_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCLUSIVE_`           tinyint(1) NULL DEFAULT NULL,
    `EXECUTION_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROCESS_INSTANCE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_NAME_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CORRELATION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RETRIES_`             int NULL DEFAULT NULL,
    `EXCEPTION_STACK_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_MSG_`       varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DUEDATE_`             timestamp(3) NULL DEFAULT NULL,
    `REPEAT_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_TYPE_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_CFG_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CUSTOM_VALUES_ID_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`         timestamp(3) NULL DEFAULT NULL,
    `TENANT_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_EXTERNAL_JOB_EXCEPTION_STACK_ID`(`EXCEPTION_STACK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_EXTERNAL_JOB_CUSTOM_VALUES_ID`(`CUSTOM_VALUES_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_EXTERNAL_JOB_CORRELATION_ID`(`CORRELATION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_EJOB_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_EJOB_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_EJOB_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_EXTERNAL_JOB_CUSTOM_VALUES` FOREIGN KEY (`CUSTOM_VALUES_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_EXTERNAL_JOB_EXCEPTION` FOREIGN KEY (`EXCEPTION_STACK_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_external_job
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_history_job
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_history_job`;
CREATE TABLE `act_ru_history_job`
(
    `ID_`                 varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                int NULL DEFAULT NULL,
    `LOCK_EXP_TIME_`      timestamp(3) NULL DEFAULT NULL,
    `LOCK_OWNER_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RETRIES_`            int NULL DEFAULT NULL,
    `EXCEPTION_STACK_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_MSG_`      varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_TYPE_`       varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_CFG_`        varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CUSTOM_VALUES_ID_`   varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ADV_HANDLER_CFG_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`        timestamp(3) NULL DEFAULT NULL,
    `SCOPE_TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_history_job
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_identitylink
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_identitylink`;
CREATE TABLE `act_ru_identitylink`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                 int NULL DEFAULT NULL,
    `GROUP_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `USER_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_IDENT_LNK_USER`(`USER_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_IDENT_LNK_GROUP`(`GROUP_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_IDENT_LNK_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_IDENT_LNK_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_IDENT_LNK_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_ATHRZ_PROCEDEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_TSKASS_TASK`(`TASK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_IDL_PROCINST`(`PROC_INST_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_ATHRZ_PROCEDEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_IDL_PROCINST` FOREIGN KEY (`PROC_INST_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TSKASS_TASK` FOREIGN KEY (`TASK_ID_`) REFERENCES `act_ru_task` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_identitylink
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_job
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_job`;
CREATE TABLE `act_ru_job`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                 int NULL DEFAULT NULL,
    `CATEGORY_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `LOCK_EXP_TIME_`       timestamp(3) NULL DEFAULT NULL,
    `LOCK_OWNER_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCLUSIVE_`           tinyint(1) NULL DEFAULT NULL,
    `EXECUTION_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROCESS_INSTANCE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_NAME_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CORRELATION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RETRIES_`             int NULL DEFAULT NULL,
    `EXCEPTION_STACK_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_MSG_`       varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DUEDATE_`             timestamp(3) NULL DEFAULT NULL,
    `REPEAT_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_TYPE_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_CFG_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CUSTOM_VALUES_ID_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`         timestamp(3) NULL DEFAULT NULL,
    `TENANT_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_JOB_EXCEPTION_STACK_ID`(`EXCEPTION_STACK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_JOB_CUSTOM_VALUES_ID`(`CUSTOM_VALUES_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_JOB_CORRELATION_ID`(`CORRELATION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_JOB_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_JOB_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_JOB_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_FK_JOB_EXECUTION`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_JOB_PROCESS_INSTANCE`(`PROCESS_INSTANCE_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_JOB_PROC_DEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_JOB_CUSTOM_VALUES` FOREIGN KEY (`CUSTOM_VALUES_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_JOB_EXCEPTION` FOREIGN KEY (`EXCEPTION_STACK_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_JOB_EXECUTION` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_JOB_PROC_DEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_JOB_PROCESS_INSTANCE` FOREIGN KEY (`PROCESS_INSTANCE_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_job
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_suspended_job
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_suspended_job`;
CREATE TABLE `act_ru_suspended_job`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                 int NULL DEFAULT NULL,
    `CATEGORY_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `EXCLUSIVE_`           tinyint(1) NULL DEFAULT NULL,
    `EXECUTION_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROCESS_INSTANCE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_NAME_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CORRELATION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RETRIES_`             int NULL DEFAULT NULL,
    `EXCEPTION_STACK_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_MSG_`       varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DUEDATE_`             timestamp(3) NULL DEFAULT NULL,
    `REPEAT_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_TYPE_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_CFG_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CUSTOM_VALUES_ID_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`         timestamp(3) NULL DEFAULT NULL,
    `TENANT_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_SUSPENDED_JOB_EXCEPTION_STACK_ID`(`EXCEPTION_STACK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_SUSPENDED_JOB_CUSTOM_VALUES_ID`(`CUSTOM_VALUES_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_SUSPENDED_JOB_CORRELATION_ID`(`CORRELATION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_SJOB_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_SJOB_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_SJOB_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_FK_SUSPENDED_JOB_EXECUTION`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_SUSPENDED_JOB_PROCESS_INSTANCE`(`PROCESS_INSTANCE_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_SUSPENDED_JOB_PROC_DEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_SUSPENDED_JOB_CUSTOM_VALUES` FOREIGN KEY (`CUSTOM_VALUES_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_SUSPENDED_JOB_EXCEPTION` FOREIGN KEY (`EXCEPTION_STACK_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_SUSPENDED_JOB_EXECUTION` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_SUSPENDED_JOB_PROC_DEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_SUSPENDED_JOB_PROCESS_INSTANCE` FOREIGN KEY (`PROCESS_INSTANCE_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_suspended_job
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_task
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_task`;
CREATE TABLE `act_ru_task`
(
    `ID_`                       varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`                      int NULL DEFAULT NULL,
    `EXECUTION_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_`             varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_DEF_ID_`              varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROPAGATED_STAGE_INST_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `STATE_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `NAME_`                     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PARENT_TASK_ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DESCRIPTION_`              varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_DEF_KEY_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `OWNER_`                    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ASSIGNEE_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DELEGATION_`               varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PRIORITY_`                 int NULL DEFAULT NULL,
    `CREATE_TIME_`              timestamp(3) NULL DEFAULT NULL,
    `IN_PROGRESS_TIME_`         datetime(3) NULL DEFAULT NULL,
    `IN_PROGRESS_STARTED_BY_`   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CLAIM_TIME_`               datetime(3) NULL DEFAULT NULL,
    `CLAIMED_BY_`               varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUSPENDED_TIME_`           datetime(3) NULL DEFAULT NULL,
    `SUSPENDED_BY_`             varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `IN_PROGRESS_DUE_DATE_`     datetime(3) NULL DEFAULT NULL,
    `DUE_DATE_`                 datetime(3) NULL DEFAULT NULL,
    `CATEGORY_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUSPENSION_STATE_`         int NULL DEFAULT NULL,
    `TENANT_ID_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    `FORM_KEY_`                 varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `IS_COUNT_ENABLED_`         tinyint NULL DEFAULT NULL,
    `VAR_COUNT_`                int NULL DEFAULT NULL,
    `ID_LINK_COUNT_`            int NULL DEFAULT NULL,
    `SUB_TASK_COUNT_`           int NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                       `ACT_IDX_TASK_CREATE`(`CREATE_TIME_` ASC) USING BTREE,
    INDEX                       `ACT_IDX_TASK_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                       `ACT_IDX_TASK_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                       `ACT_IDX_TASK_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                       `ACT_FK_TASK_EXE`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                       `ACT_FK_TASK_PROCINST`(`PROC_INST_ID_` ASC) USING BTREE,
    INDEX                       `ACT_FK_TASK_PROCDEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_TASK_EXE` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TASK_PROCDEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TASK_PROCINST` FOREIGN KEY (`PROC_INST_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_task
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_timer_job
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_timer_job`;
CREATE TABLE `act_ru_timer_job`
(
    `ID_`                  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`                 int NULL DEFAULT NULL,
    `CATEGORY_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`                varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `LOCK_EXP_TIME_`       timestamp(3) NULL DEFAULT NULL,
    `LOCK_OWNER_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCLUSIVE_`           tinyint(1) NULL DEFAULT NULL,
    `EXECUTION_ID_`        varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROCESS_INSTANCE_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_DEF_ID_`         varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_ID_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `ELEMENT_NAME_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`            varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`          varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_DEFINITION_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CORRELATION_ID_`      varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RETRIES_`             int NULL DEFAULT NULL,
    `EXCEPTION_STACK_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `EXCEPTION_MSG_`       varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DUEDATE_`             timestamp(3) NULL DEFAULT NULL,
    `REPEAT_`              varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_TYPE_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `HANDLER_CFG_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CUSTOM_VALUES_ID_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`         timestamp(3) NULL DEFAULT NULL,
    `TENANT_ID_`           varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX                  `ACT_IDX_TIMER_JOB_EXCEPTION_STACK_ID`(`EXCEPTION_STACK_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_TIMER_JOB_CUSTOM_VALUES_ID`(`CUSTOM_VALUES_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_TIMER_JOB_CORRELATION_ID`(`CORRELATION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_TIMER_JOB_DUEDATE`(`DUEDATE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_TJOB_SCOPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_TJOB_SUB_SCOPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_IDX_TJOB_SCOPE_DEF`(`SCOPE_DEFINITION_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX                  `ACT_FK_TIMER_JOB_EXECUTION`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_TIMER_JOB_PROCESS_INSTANCE`(`PROCESS_INSTANCE_ID_` ASC) USING BTREE,
    INDEX                  `ACT_FK_TIMER_JOB_PROC_DEF`(`PROC_DEF_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_TIMER_JOB_CUSTOM_VALUES` FOREIGN KEY (`CUSTOM_VALUES_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TIMER_JOB_EXCEPTION` FOREIGN KEY (`EXCEPTION_STACK_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TIMER_JOB_EXECUTION` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TIMER_JOB_PROC_DEF` FOREIGN KEY (`PROC_DEF_ID_`) REFERENCES `act_re_procdef` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_TIMER_JOB_PROCESS_INSTANCE` FOREIGN KEY (`PROCESS_INSTANCE_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_timer_job
-- ----------------------------

-- ----------------------------
-- Table structure for act_ru_variable
-- ----------------------------
DROP TABLE IF EXISTS `act_ru_variable`;
CREATE TABLE `act_ru_variable`
(
    `ID_`           varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin  NOT NULL,
    `REV_`          int NULL DEFAULT NULL,
    `TYPE_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `NAME_`         varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `EXECUTION_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `PROC_INST_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TASK_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_ID_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BYTEARRAY_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `DOUBLE_` double NULL DEFAULT NULL,
    `LONG_`         bigint NULL DEFAULT NULL,
    `TEXT_`         varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TEXT2_`        varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `META_INFO_`    varchar(4000) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX           `ACT_IDX_RU_VAR_SCOPE_ID_TYPE`(`SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX           `ACT_IDX_RU_VAR_SUB_ID_TYPE`(`SUB_SCOPE_ID_` ASC, `SCOPE_TYPE_` ASC) USING BTREE,
    INDEX           `ACT_FK_VAR_BYTEARRAY`(`BYTEARRAY_ID_` ASC) USING BTREE,
    INDEX           `ACT_IDX_VARIABLE_TASK_ID`(`TASK_ID_` ASC) USING BTREE,
    INDEX           `ACT_FK_VAR_EXE`(`EXECUTION_ID_` ASC) USING BTREE,
    INDEX           `ACT_FK_VAR_PROCINST`(`PROC_INST_ID_` ASC) USING BTREE,
    CONSTRAINT `ACT_FK_VAR_BYTEARRAY` FOREIGN KEY (`BYTEARRAY_ID_`) REFERENCES `act_ge_bytearray` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_VAR_EXE` FOREIGN KEY (`EXECUTION_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `ACT_FK_VAR_PROCINST` FOREIGN KEY (`PROC_INST_ID_`) REFERENCES `act_ru_execution` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of act_ru_variable
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_attendance
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_attendance`;
CREATE TABLE `ai_edu_attendance`
(
    `attendance_id`   bigint NOT NULL AUTO_INCREMENT COMMENT '考勤ID',
    `session_id`      bigint NOT NULL COMMENT '课时ID',
    `class_id`        bigint NOT NULL COMMENT '班级ID',
    `student_user_id` bigint NOT NULL COMMENT '学生ID',
    `status`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ABSENT' COMMENT '考勤状态(PRESENT/ABSENT/LATE/LEAVE/EARLY)',
    `checkin_time`    datetime NULL DEFAULT NULL COMMENT '签到时间',
    `source`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'QR' COMMENT '签到方式(QR/MANUAL/AUTO)',
    `remark`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`attendance_id`) USING BTREE,
    UNIQUE INDEX `uk_session_student`(`session_id` ASC, `student_user_id` ASC) USING BTREE,
    INDEX             `idx_student`(`student_user_id` ASC) USING BTREE,
    INDEX             `idx_class`(`class_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '考勤记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_attendance
-- ----------------------------
INSERT INTO `ai_edu_attendance`
VALUES (1, 4, 1, 100, 'PRESENT', NULL, 'MANUAL', '1312', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for ai_edu_class
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_class`;
CREATE TABLE `ai_edu_class`
(
    `class_id`         bigint                                                       NOT NULL AUTO_INCREMENT,
    `teacher_user_id`  bigint                                                       NOT NULL COMMENT '班主任（教师）用户ID',
    `class_name`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '班级名称',
    `grade`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '年级，如 七年级',
    `subject`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学科，如 语文',
    `invite_code`      varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '8位邀请码（字母+数字，库内唯一）',
    `status`           tinyint                                                      NOT NULL DEFAULT 1 COMMENT '1启用 0解散',
    `remark`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_by`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_time`      datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `update_time`      datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `invite_expire_at` datetime NULL DEFAULT NULL COMMENT '邀请码过期时间，NULL=永久有效',
    PRIMARY KEY (`class_id`) USING BTREE,
    UNIQUE INDEX `uk_class_invite_code`(`invite_code` ASC) USING BTREE,
    INDEX              `idx_class_teacher`(`teacher_user_id` ASC, `status` ASC) USING BTREE,
    INDEX              `idx_class_teacher_create`(`teacher_user_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '班级' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_class
-- ----------------------------
INSERT INTO `ai_edu_class`
VALUES (1, 1, '121', '1', '1', '54LJ16JZ', 1, '', 'zsx', '2026-07-08 14:24:38', 'zsx', '2026-07-08 18:22:42', NULL);
INSERT INTO `ai_edu_class`
VALUES (2, 1, '高三（1）班', '高三', '语文', 'TVEQY9SF', 1, '', 'zsx', '2026-07-08 18:34:19', 'zsx',
        '2026-07-08 18:34:19', NULL);

-- ----------------------------
-- Table structure for ai_edu_class_assignment
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_class_assignment`;
CREATE TABLE `ai_edu_class_assignment`
(
    `assignment_id`   bigint                                                        NOT NULL AUTO_INCREMENT,
    `class_id`        bigint                                                        NOT NULL,
    `teacher_user_id` bigint                                                        NOT NULL,
    `source_type`     varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT 'QUESTION / LESSON / ESSAY / BANK',
    `source_id`       bigint                                                        NOT NULL COMMENT '引用原 AI 产出记录ID',
    `title`           varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `description`     varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `deadline`        datetime NULL DEFAULT NULL,
    `status`          tinyint                                                       NOT NULL DEFAULT 1 COMMENT '1进行中 2已截止 3已撤回',
    `publish_time`    datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `update_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`assignment_id`) USING BTREE,
    INDEX             `idx_assignment_class`(`class_id` ASC, `status` ASC, `deadline` ASC) USING BTREE,
    INDEX             `idx_assignment_teacher`(`teacher_user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX             `idx_assignment_source`(`source_type` ASC, `source_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '班级作业' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_class_assignment
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_class_member
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_class_member`;
CREATE TABLE `ai_edu_class_member`
(
    `id`              bigint  NOT NULL AUTO_INCREMENT,
    `class_id`        bigint  NOT NULL,
    `student_user_id` bigint  NOT NULL,
    `join_time`       datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `status`          tinyint NOT NULL DEFAULT 1 COMMENT '1在班 0退出',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `update_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `total_lessons`   int NULL DEFAULT 0 COMMENT '总课时数',
    `used_lessons`    int NULL DEFAULT 0 COMMENT '已消耗课时',
    `remain_lessons`  int NULL DEFAULT 0 COMMENT '剩余课时',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_class_student`(`class_id` ASC, `student_user_id` ASC) USING BTREE,
    INDEX             `idx_student_status`(`student_user_id` ASC, `status` ASC) USING BTREE,
    INDEX             `idx_class_status`(`class_id` ASC, `status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '班级成员' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_class_member
-- ----------------------------
INSERT INTO `ai_edu_class_member`
VALUES (1, 1, 100, '2026-07-08 15:21:33', 1, 'admin', '2026-07-08 15:21:33', 'admin', '2026-07-08 15:21:33', 0, 0, 0);
INSERT INTO `ai_edu_class_member`
VALUES (2, 1, 1001, '2026-07-08 15:46:41', 0, 'test', '2026-07-08 15:46:41', 'test', '2026-07-08 17:06:01', 0, 0, 0);
INSERT INTO `ai_edu_class_member`
VALUES (3, 2, 100, '2026-07-29 14:17:59', 1, 'admin', '2026-07-29 14:17:59', 'admin', '2026-07-29 14:17:59', 0, 0, 0);

-- ----------------------------
-- Table structure for ai_edu_lesson_adjust_log
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_lesson_adjust_log`;
CREATE TABLE `ai_edu_lesson_adjust_log`
(
    `id`              bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `class_id`        bigint NOT NULL COMMENT '班级ID',
    `student_user_id` bigint NOT NULL COMMENT '学生用户ID',
    `change_lessons`  int    NOT NULL COMMENT '本次变更课时（正数增加，负数扣减）',
    `before_total`    int    NOT NULL DEFAULT 0 COMMENT '变更前总课时',
    `before_used`     int    NOT NULL DEFAULT 0 COMMENT '变更前已用课时',
    `before_remain`   int    NOT NULL DEFAULT 0 COMMENT '变更前剩余课时',
    `after_total`     int    NOT NULL DEFAULT 0 COMMENT '变更后总课时',
    `after_used`      int    NOT NULL DEFAULT 0 COMMENT '变更后已用课时',
    `after_remain`    int    NOT NULL DEFAULT 0 COMMENT '变更后剩余课时',
    `change_type`     varchar(16)     DEFAULT 'ADJUST' COMMENT '变更类型(INIT/GRANT/ADJUST/REFUND)',
    `remark`          varchar(255)    DEFAULT '' COMMENT '备注',
    `operator_id`     bigint          DEFAULT NULL COMMENT '操作人用户ID',
    `create_time`     datetime        DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_class_student` (`class_id`, `student_user_id`) USING BTREE,
    INDEX `idx_create_time` (`create_time`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '班级课时调整流水';

-- ----------------------------
-- Table structure for ai_edu_class_session
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_class_session`;
CREATE TABLE `ai_edu_class_session`
(
    `session_id`      bigint NOT NULL AUTO_INCREMENT COMMENT '课时ID',
    `schedule_id`     bigint NOT NULL COMMENT '关联排课ID',
    `class_id`        bigint NOT NULL COMMENT '班级ID',
    `teacher_user_id` bigint NOT NULL COMMENT '教师ID',
    `session_date`    date   NOT NULL COMMENT '上课日期',
    `start_time`      time   NOT NULL COMMENT '上课时间',
    `end_time`        time   NOT NULL COMMENT '下课时间',
    `location`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '实际上课地点',
    `topic`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '本节课主题',
    `status`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'SCHEDULED' COMMENT '状态(SCHEDULED/ONGOING/COMPLETED/CANCELLED)',
    `actual_start`    datetime NULL DEFAULT NULL COMMENT '实际开课时间',
    `actual_end`      datetime NULL DEFAULT NULL COMMENT '实际下课时间',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`session_id`) USING BTREE,
    INDEX             `idx_schedule`(`schedule_id` ASC) USING BTREE,
    INDEX             `idx_date`(`session_date` ASC) USING BTREE,
    INDEX             `idx_class_date`(`class_id` ASC, `session_date` ASC) USING BTREE,
    INDEX             `idx_teacher_date`(`teacher_user_id` ASC, `session_date` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课时记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_class_session
-- ----------------------------
INSERT INTO `ai_edu_class_session`
VALUES (1, 1, 2, 1001, '2026-07-14', '15:07:00', '18:30:00', NULL, NULL, 'COMPLETED', NULL, '2026-07-10 15:10:28', NULL,
        NULL, NULL, NULL);
INSERT INTO `ai_edu_class_session`
VALUES (2, 1, 2, 1001, '2026-07-21', '15:07:00', '18:30:00', NULL, NULL, 'COMPLETED', NULL, '2026-07-10 15:10:06', NULL,
        NULL, NULL, NULL);
INSERT INTO `ai_edu_class_session`
VALUES (3, 2, 1, 1, '2026-07-15', '15:10:00', '21:10:00', '21', '', 'SCHEDULED', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `ai_edu_class_session`
VALUES (4, 2, 1, 1, '2026-07-22', '15:10:00', '21:10:00', NULL, '454', 'ONGOING', '2026-07-10 15:12:13', NULL, NULL,
        NULL, NULL, NULL);

-- ----------------------------
-- Table structure for ai_edu_class_submission
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_class_submission`;
CREATE TABLE `ai_edu_class_submission`
(
    `submission_id`     bigint  NOT NULL AUTO_INCREMENT,
    `assignment_id`     bigint  NOT NULL,
    `student_user_id`   bigint  NOT NULL,
    `answer_content`    mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
    `attach_url`        varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `submit_time`       datetime NULL DEFAULT NULL,
    `review_status`     tinyint NOT NULL DEFAULT 0 COMMENT '0未提交 1已提交 2已批改 3已打回（需重做）',
    `ai_score`          int NULL DEFAULT NULL COMMENT 'AI 预批分数 0-100',
    `ai_comment`        mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
    `final_score`       int NULL DEFAULT NULL COMMENT '教师最终分数（可等于 ai_score）',
    `teacher_comment`   mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
    `review_time`       datetime NULL DEFAULT NULL,
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_time`       datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `update_time`       datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `score_detail_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '每题得分详情JSON',
    PRIMARY KEY (`submission_id`) USING BTREE,
    UNIQUE INDEX `uk_assignment_student`(`assignment_id` ASC, `student_user_id` ASC) USING BTREE,
    INDEX               `idx_submission_student`(`student_user_id` ASC, `review_status` ASC) USING BTREE,
    INDEX               `idx_submission_assignment`(`assignment_id` ASC, `review_status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '作业提交' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_class_submission
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_consumption
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_consumption`;
CREATE TABLE `ai_edu_consumption`
(
    `consumption_id`  bigint   NOT NULL AUTO_INCREMENT COMMENT '消耗记录ID',
    `student_user_id` bigint   NOT NULL COMMENT '学生ID',
    `class_id`        bigint   NOT NULL COMMENT '班级ID',
    `session_id`      bigint   NOT NULL COMMENT '课时ID',
    `consumed_at`     datetime NOT NULL COMMENT '消耗时间',
    `source`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ATTENDANCE' COMMENT '消耗来源(ATTENDANCE/MANUAL/REFUND)',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`consumption_id`) USING BTREE,
    UNIQUE INDEX      `uk_student_session`(`student_user_id` ASC, `session_id` ASC) USING BTREE,
    INDEX             `idx_student`(`student_user_id` ASC) USING BTREE,
    INDEX             `idx_class`(`class_id` ASC) USING BTREE,
    INDEX             `idx_session`(`session_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课时消耗记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_consumption
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_essay_record
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_essay_record`;
CREATE TABLE `ai_edu_essay_record`
(
    `record_id`    bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id`      bigint NOT NULL COMMENT '用户ID',
    `student_name` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '学生姓名',
    `grade`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '年级',
    `essay_type`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '作文类型',
    `essay_text`   longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '作文原文',
    `total_score`  int NULL DEFAULT 0 COMMENT '总分',
    `result_json`  longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '批改结果JSON',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`record_id`) USING BTREE,
    INDEX          `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX          `idx_grade_type`(`grade` ASC, `essay_type` ASC) USING BTREE,
    INDEX          `idx_essay_user_create`(`user_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI作文批改记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_essay_record
-- ----------------------------
INSERT INTO `ai_edu_essay_record`
VALUES (1, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:05:32');
INSERT INTO `ai_edu_essay_record`
VALUES (2, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:12:53');
INSERT INTO `ai_edu_essay_record`
VALUES (3, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:16:54');
INSERT INTO `ai_edu_essay_record`
VALUES (4, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:28:51');
INSERT INTO `ai_edu_essay_record`
VALUES (5, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:30:04');
INSERT INTO `ai_edu_essay_record`
VALUES (6, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:34:41');
INSERT INTO `ai_edu_essay_record`
VALUES (7, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"文章叙事顺序清晰，情境描写自然，情感表达真挚。\",\"suggestion\":\"建议补充细节描写并减少重复词汇，结尾可增加主题升华。\"}',
        'zsx', '2026-05-11 14:40:22');
INSERT INTO `ai_edu_essay_record`
VALUES (8, 1, '张三', '初二', '应用文',
        '初二阶段最常考的应用文体裁主要有倡议书、建议信（书信）和演讲稿。为了让你有更多的选择，我为你精心准备了两篇不同体裁、不同主题的高分范文，并附上了格式提醒，你可以根据自己的作业要求进行选择和修改。\n范文一：倡议书（主题：倡导阅读/远离手机）\n【写作指导】 倡议书的重点在于“发现问题——阐述意义——提出具体做法——发出呼吁”。语言要具有号召力和感染力。\n关于“放下手机，拥抱书香”的倡议书\n亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        94,
        '{\"recordId\":null,\"name\":\"张三\",\"grade\":\"初二\",\"type\":\"应用文\",\"total\":94,\"detail\":{\"content\":40,\"language\":34,\"structure\":20},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"这篇倡议书紧扣现实问题，结构清晰完整，既有真切的忧患意识，又有具体可行的建议，语言富有号召力，充分展现了你较强的应用文写作能力。\",\"suggestion\":\"文章内容充实、结构清晰，符合倡议书特点；建议进一步删减前面关于“范文介绍”和“写作指导”的说明性文字，突出正文主体，并在结尾补上倡议人和日期，使格式更完整规范。\"}',
        'zsx', '2026-05-29 10:47:25');
INSERT INTO `ai_edu_essay_record`
VALUES (9, 1, '张三', '初二', '应用文',
        '初二阶段最常考的应用文体裁主要有倡议书、建议信（书信）和演讲稿。为了让你有更多的选择，我为你精心准备了两篇不同体裁、不同主题的高分范文，并附上了格式提醒，你可以根据自己的作业要求进行选择和修改。\n范文一：倡议书（主题：倡导阅读/远离手机）\n【写作指导】 倡议书的重点在于“发现问题——阐述意义——提出具体做法——发出呼吁”。语言要具有号召力和感染力。\n关于“放下手机，拥抱书香”的倡议书\n亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        94,
        '{\"recordId\":null,\"name\":\"张三\",\"grade\":\"初二\",\"type\":\"应用文\",\"total\":94,\"detail\":{\"content\":40,\"language\":34,\"structure\":20},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"这篇倡议书紧扣现实问题，结构清晰完整，语言既有号召力又富有感染力，尤其是“放下手机，拥抱书香”这一主题鲜明生动，充分展现了你很强的应用文写作能力。\",\"suggestion\":\"文章内容充实、结构清晰，建议你进一步删减与题目无关的说明性文字，突出一种应用文体裁的格式特点和对象意识，使表达更简洁、更贴合作文要求。\"}',
        'zsx', '2026-05-29 10:48:03');
INSERT INTO `ai_edu_essay_record`
VALUES (10, 1, '张三', '初二', '应用文',
        '初二阶段最常考的应用文体裁主要有倡议书、建议信（书信）和演讲稿。为了让你有更多的选择，我为你精心准备了两篇不同体裁、不同主题的高分范文，并附上了格式提醒，你可以根据自己的作业要求进行选择和修改。\n范文一：倡议书（主题：倡导阅读/远离手机）\n【写作指导】 倡议书的重点在于“发现问题——阐述意义——提出具体做法——发出呼吁”。语言要具有号召力和感染力。\n关于“放下手机，拥抱书香”的倡议书\n亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        94,
        '{\"recordId\":null,\"name\":\"张三\",\"grade\":\"初二\",\"type\":\"应用文\",\"total\":94,\"detail\":{\"content\":40,\"language\":34,\"structure\":20},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"这篇倡议书紧扣现实问题，结构清晰完整，语言既有感染力又有号召力，尤其是“放下手机，拥抱书香”这一主题鲜明生动，充分展现了你较强的应用文写作能力。\",\"suggestion\":\"建议进一步突出应用文格式规范，围绕中心删减重复表述，并结合自身身份与校园实际补充更具体、可操作的倡议内容，使文章更简洁有力、真实贴切。\"}',
        'zsx', '2026-05-29 11:27:46');
INSERT INTO `ai_edu_essay_record`
VALUES (11, 1, '张三', '初二', '应用文',
        '亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        91,
        '{\"recordId\":null,\"name\":\"张三\",\"grade\":\"初二\",\"type\":\"应用文\",\"total\":91,\"detail\":{\"content\":40,\"language\":34,\"structure\":17},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"这篇倡议书紧扣现实问题，观点鲜明、条理清晰，尤其是结尾“最是书香能致远”富有感染力，既体现了应用文的号召性，也展现了你积极向上的思考与表达。\",\"suggestion\":\"总体建议：这篇倡议书主题鲜明、结构完整、号召力较强，修改时可进一步突出应用文的对象意识和行动性，适当补充更具体可行的做法与结尾呼吁，使语言更凝练、倡议更有感染力。\"}',
        'zsx', '2026-05-29 13:48:24');
INSERT INTO `ai_edu_essay_record`
VALUES (12, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"你善于抓住景物特点，用生动优美的语言描绘出公园清新明丽的早晨画面，尤其是把大树比作“绿色的大伞”，想象贴切又富有童趣！\",\"suggestion\":\"建议你在保持景物描写优美的基础上，适当加入自己的动作、心理和与爸爸之间更具体的互动，让文章内容更丰富、情感更真切。\"}',
        'zsx', '2026-05-29 13:49:04');
INSERT INTO `ai_edu_essay_record`
VALUES (13, 1, '张小明', '六年级', '记叙文',
        '那是一个阳光明媚的早晨，我和爸爸来到了公园。公园里的花都开了，五彩缤纷，美丽极了。我们沿着小路慢慢地走着，微风吹过，带来了阵阵花香，令人心旷神怡。\n\n突然，爸爸指着远处说：“你看，那棵大树多像一把绿色的大伞啊！”我顺着爸爸手指的方向望去，果然，那棵大树枝繁叶茂，在阳光下显得格外美丽。',
        68,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":68,\"detail\":{\"content\":24,\"language\":32,\"structure\":12},\"problems\":[{\"pos\":\"全文\",\"type\":\"用词重复\",\"issue\":\"\\\"美丽\\\"重复出现较多，表达略显单一。\",\"fix\":\"可替换为\\\"绚丽\\\"\\\"明媚\\\"\\\"生机盎然\\\"等近义词。\"},{\"pos\":\"整体\",\"type\":\"细节不足\",\"issue\":\"篇幅较短，景物和人物动作描写不够充分。\",\"fix\":\"可补充颜色、声音、动作和心理感受等细节。\"}],\"highlights\":\"你善于抓住清晨公园的美景来描写，语言清新生动，尤其把大树比作“绿色的大伞”，让画面一下子鲜活起来，真棒！\",\"suggestion\":\"建议你在保持景物描写优美的基础上，进一步加入人物的动作、语言和内心感受，并适当补充一两件具体小事，这样文章会更生动完整，更能体现记叙文的特点。\"}',
        'zsx', '2026-05-29 13:57:26');
INSERT INTO `ai_edu_essay_record`
VALUES (14, 1, '张小明', '六年级', '记叙文',
        '亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        91,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":91,\"detail\":{\"content\":40,\"language\":34,\"structure\":17},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"立意鲜明，紧扣“放下手机，拥抱书香”展开倡议，语言有感染力，条理清晰，既有现实针对性，又展现了你积极向上的思考与担当。\",\"suggestion\":\"建议进一步突出记叙文特点，增加自己或身边同学“沉迷手机—醒悟改变—爱上阅读”的具体经历与细节描写，用真实生动的故事代替较多议论和倡议内容，使文章更有感染力。\"}',
        'zsx', '2026-05-29 14:02:03');
INSERT INTO `ai_edu_essay_record`
VALUES (15, 1, '张小明', '六年级', '记叙文',
        '亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        91,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":91,\"detail\":{\"content\":40,\"language\":34,\"structure\":17},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"立意鲜明，紧扣“放下手机，拥抱书香”这一主题，既有现实针对性，又能层层递进地提出具体倡议，语言富有感染力，展现了你清晰的思路和强烈的责任感。\",\"suggestion\":\"建议进一步突出记叙文特点，加入自己或身边同学“沉迷手机—重新走进阅读”的具体经历与细节描写，用真实生动的故事代替单纯倡议，这样文章会更有感染力。\"}',
        'zsx', '2026-05-29 14:03:16');
INSERT INTO `ai_edu_essay_record`
VALUES (16, 1, '张小明', '六年级', '记叙文',
        '亲爱的同学们：\n大家好！\n随着科技的飞速发展，智能手机已经成为我们生活中不可或缺的工具。然而，不知从何时起，校园里、家庭中，“低头族”越来越多。许多同学将宝贵的课余时间耗费在刷短视频、玩网络游戏上，这不仅导致视力下降、精神不振，更让我们渐渐远离了散发着墨香的书籍，让原本丰富的精神世界变得浮躁与空虚。\n高尔基曾说：“书籍是人类进步的阶梯。”阅读不仅能拓宽我们的视野，更能丰盈我们的灵魂。作为新时代的初中生，我们正处于吸收知识、塑造品格的黄金时期，绝不能在虚拟的网络中虚度光阴。为此，我向全体同学发出“放下手机，拥抱书香”的倡议：\n一、 合理规划时间，做手机的主人。 每天控制使用手机娱乐的时间，不沉迷网络游戏，不盲目跟风刷短视频，把更多的精力投入到学习和现实生活中。\n二、 坚持每日阅读，养成良好习惯。 每天至少抽出半小时进行课外阅读，无论是文学名著、历史传记还是科普读物，让阅读成为像吃饭、睡觉一样自然的生活方式。\n三、 分享读书心得，共建书香校园。 积极参与班级的“读书分享会”和学校的“阅读节”活动，与同学交流阅读感悟，让好书在同学间传递，让思想在交流中碰撞。\n四、 远离不良信息，绿色健康上网。 提高网络素养，自觉抵制网络上的低俗、暴力等不良信息，利用网络查阅学习资料，让科技真正为成长助力。\n同学们，最是书香能致远。让我们暂时放下手中的屏幕，翻开一本好书，在文字中感受大千世界的奇妙，在阅读中遇见更好的自己！',
        91,
        '{\"recordId\":null,\"name\":\"张小明\",\"grade\":\"六年级\",\"type\":\"记叙文\",\"total\":91,\"detail\":{\"content\":40,\"language\":34,\"structure\":17},\"problems\":[{\"pos\":\"整体\",\"type\":\"进一步优化\",\"issue\":\"结构完整，建议继续强化结尾升华。\",\"fix\":\"结尾可加入主题感悟，使文章立意更突出。\"}],\"highlights\":\"立意鲜明，紧扣“放下手机，拥抱书香”这一现实话题，既有问题意识，又有真切号召力，尤其结尾富有感染力，展现了你较强的思辨能力和表达水平。\",\"suggestion\":\"建议进一步突出记叙文特点，加入自己或身边同学“沉迷手机—醒悟改变—爱上阅读”的具体经历与细节描写，用真实故事代替单纯倡议，这样文章会更生动感人，也更符合文体要求。\"}',
        'zsx', '2026-06-01 16:34:29');

-- ----------------------------
-- Table structure for ai_edu_feedback
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_feedback`;
CREATE TABLE `ai_edu_feedback`
(
    `feedback_id`     bigint NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
    `class_id`        bigint NOT NULL COMMENT '班级ID',
    `parent_user_id`  bigint NOT NULL COMMENT '家长用户ID',
    `student_user_id` bigint NOT NULL COMMENT '相关学生ID',
    `content`         text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '反馈内容',
    `category`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'OTHER' COMMENT '分类(LEARNING/BEHAVIOR/SUGGESTION/OTHER)',
    `status`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PENDING' COMMENT '状态(PENDING/PROCESSING/RESOLVED/CLOSED)',
    `reply_content`   text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '教师回复',
    `replied_at`      datetime NULL DEFAULT NULL COMMENT '回复时间',
    `replied_by`      bigint NULL DEFAULT NULL COMMENT '回复人(教师ID)',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`feedback_id`) USING BTREE,
    INDEX             `idx_class`(`class_id` ASC) USING BTREE,
    INDEX             `idx_parent`(`parent_user_id` ASC) USING BTREE,
    INDEX             `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '家长反馈表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_feedback
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_lesson_record
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_lesson_record`;
CREATE TABLE `ai_edu_lesson_record`
(
    `record_id`    bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id`      bigint NOT NULL COMMENT '用户ID',
    `grade`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '年级',
    `subject`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '学科',
    `lesson_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '课题',
    `duration`     int NULL DEFAULT 40 COMMENT '课时长度（分钟）',
    `style`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '教学风格',
    `focus_text`   mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '教学重点说明',
    `result_json`  longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '教案结果JSON',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`record_id`) USING BTREE,
    INDEX          `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX          `idx_grade_subject`(`grade` ASC, `subject` ASC) USING BTREE,
    INDEX          `idx_lesson_user_create`(`user_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI备课记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_lesson_record
-- ----------------------------
INSERT INTO `ai_edu_lesson_record`
VALUES (1, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"课堂总结建议：引导学生复述知识要点，并通过一道迁移题完成当堂反馈。\"]}',
        'zsx', '2026-05-11 14:05:09');
INSERT INTO `ai_edu_lesson_record`
VALUES (2, 1, '三年级', '语文', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"title\":\"语文《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"课堂总结建议：引导学生复述知识要点，并通过一道迁移题完成当堂反馈。\"]}',
        'zsx', '2026-05-11 14:05:23');
INSERT INTO `ai_edu_lesson_record`
VALUES (3, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"课堂总结建议：引导学生复述知识要点，并通过一道迁移题完成当堂反馈。\"]}',
        'zsx', '2026-05-11 14:13:05');
INSERT INTO `ai_edu_lesson_record`
VALUES (4, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"课堂总结建议：引导学生复述知识要点，并通过一道迁移题完成当堂反馈。\"]}',
        'zsx', '2026-05-11 14:34:37');
INSERT INTO `ai_edu_lesson_record`
VALUES (5, 1, '三年级', '数学', '二次函数的图像与性质', 40, '启发互动',
        '一、课题名称\n22.1 二次函数的图像与性质（以人教版为例，课题可灵活调整）\n\n二、教学目标\n1. 知识与技能\n理解二次函数的定义，能识别形如 \ny\n=\na\nx\n2\n+\nb\nx\n+\nc\ny=ax \n2\n +bx+c（\na\n≠\n0\na\n\n=0）的函数。\n\n会用描点法画出二次函数的图像，掌握抛物线开口方向、对称轴、顶点坐标等基本特征。\n\n能根据二次函数的不同形式（一般式、顶点式、交点式）快速确定其图像性质。\n\n2. 过程与方法\n通过观察 \ny\n=\nx\n2\ny=x \n2\n  与 \ny\n=\n−\nx\n2\ny=−x \n2\n  等具体函数图像，归纳出 \na\na 的符号对开口方向的影响。\n\n经历“列表—描点—连线”的作图过程，体会数形结合思想。\n\n通过对比 \ny\n=\na\nx\n2\ny=ax \n2\n 、\ny\n=\na\n(\nx\n−\nh\n)\n2\n+\nk\ny=a(x−h) \n2\n +k 与一般式之间的转化，培养学生代数变形能力。\n\n3. 情感、态度与价值观\n在探究抛物线对称美的过程中，感受数学的图形之美。\n\n通过小组合作作图与讨论，增强合作交流意识，体验从特殊到一般的认知规律。\n\n三、教学重点与难点\n教学重点\n二次函数 \ny\n=\na\nx\n2\n+\nb\nx\n+\nc\ny=ax \n2\n +bx+c 的图像特征（开口方向、对称轴、顶点坐标）。\n\n用配方法将一般式化为顶点式，从而确定顶点坐标及最值。\n\n教学难点\n理解二次函数图像的 平移变换规律：\ny\n=\na\nx\n2\ny=ax \n2\n  → \ny\n=\na\n(\nx\n−\nh\n)\n2\ny=a(x−h) \n2\n  → \ny\n=\na\n(\nx\n−\nh\n)\n2\n+\nk\ny=a(x−h) \n2\n +k 的平移过程。\n\n根据函数解析式 准确画出抛物线草图，并能根据图像解决简单的增减性与最值问题。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"二次函数的图像与性质\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"一、课题名称\\n22.1 二次函数的图像与性质（以人教版为例，课题可灵活调整）\\n\\n二、教学目标\\n1. 知识与技能\\n理解二次函数的定义，能识别形如 \\ny\\n=\\na\\nx\\n2\\n+\\nb\\nx\\n+\\nc\\ny=ax \\n2\\n +bx+c（\\na\\n≠\\n0\\na\\n\\n=0）的函数。\\n\\n会用描点法画出二次函数的图像，掌握抛物线开口方向、对称轴、顶点坐标等基本特征。\\n\\n能根据二次函数的不同形式（一般式、顶点式、交点式）快速确定其图像性质。\\n\\n2. 过程与方法\\n通过观察 \\ny\\n=\\nx\\n2\\ny=x \\n2\\n  与 \\ny\\n=\\n−\\nx\\n2\\ny=−x \\n2\\n  等具体函数图像，归纳出 \\na\\na 的符号对开口方向的影响。\\n\\n经历“列表—描点—连线”的作图过程，体会数形结合思想。\\n\\n通过对比 \\ny\\n=\\na\\nx\\n2\\ny=ax \\n2\\n 、\\ny\\n=\\na\\n(\\nx\\n−\\nh\\n)\\n2\\n+\\nk\\ny=a(x−h) \\n2\\n +k 与一般式之间的转化，培养学生代数变形能力。\\n\\n3. 情感、态度与价值观\\n在探究抛物线对称美的过程中，感受数学的图形之美。\\n\\n通过小组合作作图与讨论，增强合作交流意识，体验从特殊到一般的认知规律。\\n\\n三、教学重点与难点\\n教学重点\\n二次函数 \\ny\\n=\\na\\nx\\n2\\n+\\nb\\nx\\n+\\nc\\ny=ax \\n2\\n +bx+c 的图像特征（开口方向、对称轴、顶点坐标）。\\n\\n用配方法将一般式化为顶点式，从而确定顶点坐标及最值。\\n\\n教学难点\\n理解二次函数图像的 平移变换规律：\\ny\\n=\\na\\nx\\n2\\ny=ax \\n2\\n  → \\ny\\n=\\na\\n(\\nx\\n−\\nh\\n)\\n2\\ny=a(x−h) \\n2\\n  → \\ny\\n=\\na\\n(\\nx\\n−\\nh\\n)\\n2\\n+\\nk\\ny=a(x−h) \\n2\\n +k 的平移过程。\\n\\n根据函数解析式 准确画出抛物线草图，并能根据图像解决简单的增减性与最值问题。\",\"createdAt\":\"2026-05-11 19:27:25\",\"title\":\"数学《二次函数的图像与性质》\",\"objectives\":[\"理解并能够口头解释\\\"二次函数的图像与性质\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：二次函数的图像与性质概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：一、课题名称\\n22.1 二次函数的图像与性质（以人教版为例，课题可灵活调\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"二次函数的图像与性质\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"二次函数的图像与性质\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"下面给你一份**可直接用于课末的“课堂总结建议”**（启发互动风格），贴合你这节《二次函数的图像与性质》内容。\\n\\n---\\n\\n## 一、课堂总结目标（1分钟先点明）\\n建议教师用一句话收束本课主线：  \\n**“今天我们从‘式’出发，借助描点与变形看到了‘形’，并能由‘形’反过来判断‘性’。”**  \\n（式—形—性：解析式、图像、性质）\\n\\n---\\n\\n## 二、课堂总结结构（建议3—5分钟）\\n\\n### 1. 关键词回顾（学生说，教师板书）\\n请学生用关键词回答，教师归纳成三组：\\n\\n- **定义层**：二次函数、\\\\(a\\\\neq0\\\\)\\n- **图像层**：抛物线、开口方向、对称轴、顶点\\n- **方法层**：列表—描点—连线、配方法、数形结合\\n\\n> 这样做能避免“老师单向总结”，体现启发互动。\\n\\n---\\n\\n### 2. 核心规律“3句话”总结（建议齐读）\\n1. **\\\\(a\\\\)定开口与“胖瘦”**：\\\\(a>0\\\\)开口向上，\\\\(a<0\\\\)开口向下，\\\\(|a|\\\\)越大开口越“瘦”。  \\n2. **顶点定最值**：开口向上有最小值，开口向下有最大值。  \\n3. **形式服务读图**：一般式看整体，顶点式看顶点与平移更快。\\n\\n---\\n\\n### 3. 易错点提醒（精准短评）\\n- 把“对称轴”写成 \\\\(x=\\\\cdots\\\\) 而不是点坐标。  \\n- 平移时符号易错：\\\\(y=a(x-h)^2+k\\\\) 中，\\\\(h\\\\)“右正左负”，\\\\(k\\\\)“上正下负”。  \\n- 配方法时注意先提取 \\\\(a\\\\)（当 \\\\(a\\\\neq1\\\\) 时）。\\n\\n---\\n\\n### 4. 课堂达成自检（30秒）\\n给学生一个“红绿灯自评”：\\n\\n- 🟢 我能由解析式快速说出开口、对称轴、顶点。  \\n- 🟡 我会描点作图，但配方法还不熟。  \\n- 🔴 我对平移规律仍混淆。  \\n\\n教师据此决定课后分层作业与下节课衔接。\\n\\n---\\n\\n## 三、结束语建议（有数学味）\\n可用：  \\n**“二次函数的学习，不只是会画一条抛物线，更重要的是学会在代数与几何之间来回‘翻译’。这就是数形结合的力量。”**\\n\\n---\\n\\n如果你愿意，我还可以继续给你配一份**“本课板书式总结模板（黑板/投屏可直接用）”**和**“分层作业设计（基础/提升/探究）”**。\"]}',
        'zsx', '2026-05-11 19:27:26');
INSERT INTO `ai_edu_lesson_record`
VALUES (6, 1, '三年级', '数学', '二次函数的图像与性质', 40, '启发互动',
        '一、课题名称\n22.1 二次函数的图像与性质（以人教版为例，课题可灵活调整）\n\n二、教学目标\n1. 知识与技能\n理解二次函数的定义，能识别形如 \ny\n=\na\nx\n2\n+\nb\nx\n+\nc\ny=ax \n2\n +bx+c（\na\n≠\n0\na\n\n=0）的函数。\n\n会用描点法画出二次函数的图像，掌握抛物线开口方向、对称轴、顶点坐标等基本特征。\n\n能根据二次函数的不同形式（一般式、顶点式、交点式）快速确定其图像性质。\n\n2. 过程与方法\n通过观察 \ny\n=\nx\n2\ny=x \n2\n  与 \ny\n=\n−\nx\n2\ny=−x \n2\n  等具体函数图像，归纳出 \na\na 的符号对开口方向的影响。\n\n经历“列表—描点—连线”的作图过程，体会数形结合思想。\n\n通过对比 \ny\n=\na\nx\n2\ny=ax \n2\n 、\ny\n=\na\n(\nx\n−\nh\n)\n2\n+\nk\ny=a(x−h) \n2\n +k 与一般式之间的转化，培养学生代数变形能力。\n\n3. 情感、态度与价值观\n在探究抛物线对称美的过程中，感受数学的图形之美。\n\n通过小组合作作图与讨论，增强合作交流意识，体验从特殊到一般的认知规律。\n\n三、教学重点与难点\n教学重点\n二次函数 \ny\n=\na\nx\n2\n+\nb\nx\n+\nc\ny=ax \n2\n +bx+c 的图像特征（开口方向、对称轴、顶点坐标）。\n\n用配方法将一般式化为顶点式，从而确定顶点坐标及最值。\n\n教学难点\n理解二次函数图像的 平移变换规律：\ny\n=\na\nx\n2\ny=ax \n2\n  → \ny\n=\na\n(\nx\n−\nh\n)\n2\ny=a(x−h) \n2\n  → \ny\n=\na\n(\nx\n−\nh\n)\n2\n+\nk\ny=a(x−h) \n2\n +k 的平移过程。\n\n根据函数解析式 准确画出抛物线草图，并能根据图像解决简单的增减性与最值问题。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"二次函数的图像与性质\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"一、课题名称\\n22.1 二次函数的图像与性质（以人教版为例，课题可灵活调整）\\n\\n二、教学目标\\n1. 知识与技能\\n理解二次函数的定义，能识别形如 \\ny\\n=\\na\\nx\\n2\\n+\\nb\\nx\\n+\\nc\\ny=ax \\n2\\n +bx+c（\\na\\n≠\\n0\\na\\n\\n=0）的函数。\\n\\n会用描点法画出二次函数的图像，掌握抛物线开口方向、对称轴、顶点坐标等基本特征。\\n\\n能根据二次函数的不同形式（一般式、顶点式、交点式）快速确定其图像性质。\\n\\n2. 过程与方法\\n通过观察 \\ny\\n=\\nx\\n2\\ny=x \\n2\\n  与 \\ny\\n=\\n−\\nx\\n2\\ny=−x \\n2\\n  等具体函数图像，归纳出 \\na\\na 的符号对开口方向的影响。\\n\\n经历“列表—描点—连线”的作图过程，体会数形结合思想。\\n\\n通过对比 \\ny\\n=\\na\\nx\\n2\\ny=ax \\n2\\n 、\\ny\\n=\\na\\n(\\nx\\n−\\nh\\n)\\n2\\n+\\nk\\ny=a(x−h) \\n2\\n +k 与一般式之间的转化，培养学生代数变形能力。\\n\\n3. 情感、态度与价值观\\n在探究抛物线对称美的过程中，感受数学的图形之美。\\n\\n通过小组合作作图与讨论，增强合作交流意识，体验从特殊到一般的认知规律。\\n\\n三、教学重点与难点\\n教学重点\\n二次函数 \\ny\\n=\\na\\nx\\n2\\n+\\nb\\nx\\n+\\nc\\ny=ax \\n2\\n +bx+c 的图像特征（开口方向、对称轴、顶点坐标）。\\n\\n用配方法将一般式化为顶点式，从而确定顶点坐标及最值。\\n\\n教学难点\\n理解二次函数图像的 平移变换规律：\\ny\\n=\\na\\nx\\n2\\ny=ax \\n2\\n  → \\ny\\n=\\na\\n(\\nx\\n−\\nh\\n)\\n2\\ny=a(x−h) \\n2\\n  → \\ny\\n=\\na\\n(\\nx\\n−\\nh\\n)\\n2\\n+\\nk\\ny=a(x−h) \\n2\\n +k 的平移过程。\\n\\n根据函数解析式 准确画出抛物线草图，并能根据图像解决简单的增减性与最值问题。\",\"createdAt\":\"2026-05-11 19:28:42\",\"title\":\"数学《二次函数的图像与性质》\",\"objectives\":[\"理解并能够口头解释\\\"二次函数的图像与性质\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：二次函数的图像与性质概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：一、课题名称\\n22.1 二次函数的图像与性质（以人教版为例，课题可灵活调\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"二次函数的图像与性质\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"二次函数的图像与性质\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"下面给你一份可直接用于课末的**“课堂总结建议（启发互动风格）”**，尽量做到“短而有力、可操作”。\\n\\n---\\n\\n## 一、课堂总结目标（1分钟先点明）\\n用一句话收束本课：  \\n**“今天我们从‘式’走到‘形’，学会了用二次函数解析式快速判断抛物线的关键特征。”**\\n\\n---\\n\\n## 二、建议的课堂总结结构（5—8分钟）\\n\\n### 1. 关键词回顾（师生共建，2分钟）\\n板书或投屏4个关键词，让学生补全：\\n\\n1）**定义**：\\\\(y=ax^2+bx+c\\\\,(a\\\\neq0)\\\\)  \\n2）**三要素**：开口方向、对称轴、顶点  \\n3）**三种形式**：一般式、顶点式、交点式  \\n4）**核心方法**：配方法 + 数形结合\\n\\n> 互动句式：  \\n> - “谁能用一句话说出 \\\\(a\\\\) 的作用？”  \\n> - “顶点式为什么最适合看顶点和最值？”\\n\\n---\\n\\n### 2. 知识网络归纳（2分钟）\\n建议用“**一图三线**”总结：\\n\\n- **线1：系数看图像**\\n  - \\\\(a>0\\\\) 开口向上，\\\\(a<0\\\\) 开口向下；\\n  - \\\\(|a|\\\\) 越大，开口越“瘦”。\\n- **线2：形式看性质**\\n  - 一般式 \\\\(\\\\to\\\\) 配方 \\\\(\\\\to\\\\) 顶点式；\\n  - 顶点式 \\\\(y=a(x-h)^2+k\\\\)：顶点\\\\((h,k)\\\\)，对称轴 \\\\(x=h\\\\)。\\n- **线3：图像解问题**\\n  - 由顶点判断最值；\\n  - 由开口与对称轴判断增减性（左右两侧变化）。\\n\\n---\\n\\n### 3. 易错点“当堂纠偏”（1—2分钟）\\n针对本课难点，点3个高频错误：\\n\\n- 把对称轴误写成 \\\\(x=-\\\\frac b2\\\\)（漏掉 \\\\(a\\\\)）；\\n- 平移时符号混淆：\\\\(x-h\\\\) 是**右移** \\\\(h\\\\)；\\n- 只会“看图说话”，不会“由式定图”。\\n\\n可用一句口诀：  \\n**“先看a定开口，再找轴定中心，配方得顶点，平移看符号。”**\\n\\n---\\n\\n### 4. 形成性小检测（1分钟）\\n给1题口答/抢答即可：\\n\\n已知 \\\\(y=-2(x-1)^2+3\\\\)，快速说出：  \\n- 开口方向：____  \\n- 顶点：____  \\n- 对称轴：____  \\n- 最值：____\\n\\n（答案：向下；\\\\((1,3)\\\\)；\\\\(x=1\\\\)；最大值3）\\n\\n---\\n\\n### 5. 课堂收束与迁移（30秒）\\n结束语建议：  \\n**“二次函数的学习关键是‘式形互译’：看到式子能想图，看到图能还原性质。下节课我们将进一步用图像解决实际最值问题。”**\\n\\n---\\n\\n## 三、分层作业建议（便于落实）\\n- **基础层**：给出3个函数，写开口、对称轴、顶点。  \\n- **提高层**：将一般式配方成顶点式并画草图。  \\n- **拓展层**：设计一个“抛物线最值”生活情境题（如拱桥、喷泉、投篮轨迹）。\\n\\n---\\n\\n如果你愿意，我可以再给你配一份**“1页PPT版课堂总结模板（含板书布局）”**，你上课可直接套用。\"]}',
        'zsx', '2026-05-11 19:28:43');
INSERT INTO `ai_edu_lesson_record`
VALUES (7, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 14:19:51\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节课的**课堂总结建议**，结合“分数的意义”这一课题、启发互动的教学风格，以及学生在“单位1”上容易混淆的学情特点来设计。\\n\\n---\\n\\n## 一、课堂总结的核心目标\\n\\n课堂总结不只是“回顾知识”，更重要的是帮助学生把零散认识上升为清晰的数学模型。本节课总结建议聚焦以下三点：\\n\\n1. **再次明确分数的本质含义**  \\n   分数表示：**把一个整体平均分成若干份，表示其中的一份或几份。**\\n\\n2. **突出“单位1”这一关键概念**  \\n   让学生明白：  \\n   - “1”不一定就是一个物体；  \\n   - 它可以是**一个物体、一些物体、一个图形、一个整体**；  \\n   - 分数的意义必须先看“把谁看作整体”。\\n\\n3. **形成完整表达习惯**  \\n   引导学生用完整的话说分数意义：  \\n   **“把（ ）看作单位1，平均分成（ ）份，表示这样的（ ）份，就是（ ）。”**\\n\\n---\\n\\n## 二、课堂总结可采用的结构\\n\\n建议用“**回顾—辨析—提升**”三步进行，时间控制在3—5分钟。\\n\\n### 1. 回顾：今天我们学会了什么？\\n教师可提问：\\n\\n- 今天我们认识分数时，最关键的前提是什么？\\n- 分数是怎样产生的？\\n- 说分数时，为什么要先找到“整体”？\\n\\n可引导学生归纳：\\n\\n> 分数是把一个整体平均分后得到的。  \\n> 这个整体就是“单位1”。\\n\\n### 2. 辨析：哪些地方最容易出错？\\n针对本课难点，建议专门设置一个辨析环节：\\n\\n例如出示两种情境：\\n- 一个圆平均分成4份，取其中1份，是 \\\\( \\\\frac{1}{4} \\\\)\\n- 8个苹果平均分成4份，其中1份也是 \\\\( \\\\frac{1}{4} \\\\)\\n\\n让学生比较后说一说：\\n\\n- 两个 \\\\( \\\\frac{1}{4} \\\\) 为什么都对？\\n- 它们表示的“一样”与“不一样”分别是什么？\\n\\n引导学生认识：\\n\\n- 一样的是：都表示把“单位1”平均分成4份后的1份；\\n- 不一样的是：单位1不同，一个是“一个圆”，一个是“8个苹果”。\\n\\n这样能有效突破“单位1”混淆问题。\\n\\n### 3. 提升：用一句完整的话说分数\\n课堂最后建议让学生进行规范表达训练。\\n\\n例如：\\n- 把6支铅笔看作一个整体，平均分成3份，其中1份是这个整体的 \\\\( \\\\frac{1}{3} \\\\)。\\n- 把一张长方形纸看作单位1，平均分成5份，涂其中2份，表示 \\\\( \\\\frac{2}{5} \\\\)。\\n\\n教师最后板书或口头提炼：\\n\\n> **先找整体，再看平均分，最后说几份。**\\n\\n---\\n\\n## 三、适合本节课的总结语言示例\\n\\n教师可直接使用以下总结语：\\n\\n### 示例1：简洁型\\n> 今天我们学习了分数的意义。分数不是随便分一分就有的，而是要把一个整体**平均分**。这个整体可以是一个物体，也可以是一些物体，我们把它叫做“单位1”。所以，以后看到分数，第一步要先想：**把谁看作单位1？**\\n\\n### 示例2：强调难点型\\n> 今天最重要的收获，不只是会读写分数，而是知道了分数表示的是“整体与部分”的关系。虽然有时分的是一个圆，有时分的是几块糖、几支笔，但只要是把一个整体平均分成若干份，分数就能表示其中的一份或几份。要特别注意：**单位1变了，分数表示的具体数量也可能不同。**\\n\\n### 示例3：启发互动型\\n> 谁能用一句话告诉大家，分数是什么意思？  \\n> 谁再补充：分数前一定要先确定什么？  \\n> 对，先确定“单位1”。只有知道“把谁平均分”，我们才能真正理解这个分数表示什么。\\n\\n---\\n\\n## 四、课堂总结中的板书提炼建议\\n\\n总结时板书不宜过多，建议保留核心框架：\\n\\n### 板书提炼示例\\n**分数的意义**\\n1. 把**单位1**平均分成若干份  \\n2. 表示这样的1份或几份  \\n3. 先找**整体**，再说分数\\n\\n或者用表达模板：\\n\\n> 把（单位1）平均分成（几）份，表示这样的（几）份，就是（分数）。\\n\\n这样的板书有利于学生课末形成清晰结构。\\n\\n---\\n\\n## 五、课堂总结后的即时检测建议\\n\\n为了让总结真正落地，建议在结束前安排1分钟口头检测：\\n\\n### 口头检测题\\n1. 把一块蛋糕平均分成8份，取3份，表示几分之几？  \\n2. 把12个球看作整体，平均分成4份，其中1份是这个整体的几分之几？  \\n3. 为什么同样是 \\\\( \\\\frac{1}{2} \\\\)，表示的具体数量有时不一样？\\n\\n这类问题能快速检查学生是否真正理解“单位1”。\\n\\n---\\n\\n## 六、从教研角度给出的优化建议\\n\\n### 1. 总结时一定要“点破”单位1\\n本课如果只停留在“平均分”层面，学生容易觉得分数就是“分一分”。因此总结时一定要明确指出：\\n\\n> **分数的意义=单位1 + 平均分 + 取其中几份**\\n\\n这样能帮助学生建立完整认知框架。\\n\\n### 2. 总结应避免只由教师包办\\n既然本节课采用启发互动风格，建议总结也让学生参与完成，比如：\\n- 让学生补充关键词；\\n- 让学生举例说明一个分数；\\n- 让学生判断不同情境中的单位1。\\n\\n这样总结才真正成为学生的“主动建构”。\\n\\n### 3. 总结要从“图形整体”过渡到“数量整体”\\n因为学生往往对“一个圆、一个长方形”较容易理解，但对“6个苹果”“一堆小棒”作为单位1容易混淆。  \\n所以总结时建议有意识地把两类例子并列呈现，帮助学生打通认识。\\n\\n---\\n\\n## 七、可直接用于结课的总结范式\\n\\n如果您需要一个可直接在课堂上使用的结课话术，可以参考：\\n\\n> 同学们，今天我们学习了分数的意义。我们知道，分数是把一个整体平均分成若干份，表示其中一份或几份的数。这里最关键的是先找到这个“整体”，也就是“单位1”。这个单位1可以是一个物体，也可以是一些物体。以后看到分数，我们要先问自己：**把谁看作单位1？平均分成了几份？表示这样的几份？** 想清楚这三个问题，我们就真正读懂了分数。\\n\\n---\\n\\n如果您愿意，我还可以继续为您补充：\\n1. **这节课的完整课堂总结设计稿**  \\n2. **适合公开课的结尾提升语**  \\n3. **配套的板书设计与课后反思建议**\"]}',
        'zsx', '2026-05-28 14:19:52');
INSERT INTO `ai_edu_lesson_record`
VALUES (8, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 14:44:43\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节课的**课堂总结建议**，结合“分数的意义”这一课题、启发互动的教学风格，以及学生在“单位1”理解上易混淆的学情特点设计。\\n\\n---\\n\\n## 一、课堂总结的核心目标\\n\\n课堂总结不只是“回顾知识”，更重要的是帮助学生把零散认识提升为清晰模型。本节课总结建议聚焦三个方面：\\n\\n1. **再明确分数的本质**\\n   - 分数表示的是：**把一个整体平均分成若干份，表示其中的一份或几份。**\\n\\n2. **再突出“单位1”**\\n   - 分数中的“几分之几”，前提都是先确定：**把谁看作一个整体。**\\n   - 同样是“1/2”，如果整体不同，表示的具体数量也可能不同。\\n\\n3. **再强化语言表达**\\n   - 让学生会完整地说：\\n     - “把（一个整体）平均分成（几）份，这样的（一）份是（几分之一）。”\\n     - “表示这样的（几）份，就是（几分之几）。”\\n\\n---\\n\\n## 二、课堂总结可采用的结构\\n\\n建议用“**一问一理一用**”的方式收束课堂，既符合启发互动风格，也利于学生主动建构。\\n\\n### 1. 一问：今天我们到底学了什么？\\n教师可提问：\\n\\n- “今天我们认识的分数，和以前学的平均分有什么关系？”\\n- “分数一定是在什么情况下产生的？”\\n- “说分数前，最先要确定什么？”\\n\\n引导学生回答出：\\n\\n- 分数是在**平均分一个整体**的基础上产生的；\\n- 这个整体可以是一个物体、一些物体、一个图形、一个数量；\\n- 说分数时，要先确定**单位1**。\\n\\n---\\n\\n### 2. 一理：帮助学生形成清晰的知识模型\\n教师可板书或口头概括：\\n\\n> **分数的意义：把一个整体平均分成若干份，表示这样的一份或几份的数，叫分数。**\\n\\n并进一步追问：\\n\\n- “这里的‘一个整体’可以是什么？”\\n- “为什么一定要强调‘平均分’？”\\n- “如果不是平均分，还能不能用分数表示？”\\n\\n这样能帮助学生把“平均分”与“分数意义”牢固关联起来。\\n\\n---\\n\\n### 3. 一用：在情境中说清分数表示什么\\n课堂总结不能停留在定义上，建议让学生结合具体情境表达。\\n\\n例如出示三个对象：\\n\\n- 1块蛋糕\\n- 1张长方形纸\\n- 6个苹果\\n\\n让学生分别说：\\n\\n- “把这块蛋糕平均分成4份，1份是这块蛋糕的1/4。”\\n- “把这张纸平均分成2份，3份不能说，因为只有2份。”\\n- “把6个苹果看作一个整体，平均分成3份，其中1份是这6个苹果的1/3，也就是2个苹果。”\\n\\n这里特别有助于突破“单位1”难点：  \\n学生会发现，**单位1不一定是‘1个东西’，也可以是‘一组东西’。**\\n\\n---\\n\\n## 三、针对“单位1”易混淆的总结建议\\n\\n这是本节课最需要在总结时“点透”的地方。\\n\\n### 1. 用对比帮助学生辨析\\n教师可以在总结时设计一个简短对比：\\n\\n- 一块月饼的1/2\\n- 两块月饼的1/2\\n\\n提问：\\n\\n- “这两个1/2一样吗？”\\n- “为什么都叫1/2，表示的数量却可能不同？”\\n\\n引导学生得出：\\n\\n- 分数名称相同，不一定表示同样多；\\n- 因为**单位1不同**。\\n\\n### 2. 用一句话帮助学生记忆\\n建议总结时提炼一句学生易记的话：\\n\\n> **先看整体是谁，再看平均分成几份，最后看取了几份。**\\n\\n这句话非常适合作为本节课的“收束语”。\\n\\n### 3. 强调“单位1”不是固定不变的\\n可进一步概括：\\n\\n> **单位1可以是一个物体、一个图形，也可以是一些物体组成的整体。**\\n\\n这样能防止学生把“单位1”机械理解成“数字1”或“一个物体”。\\n\\n---\\n\\n## 四、适合本节课的课堂总结话术示例\\n\\n下面给您一个较适合启发互动风格的总结话术，可直接参考：\\n\\n### 版本一：师生互动式\\n教师：\\n“今天我们从平均分出发，认识了分数。谁能说一说，分数是怎么来的？”\\n\\n学生回答后，教师归纳：\\n“对，分数是在**把一个整体平均分**的过程中产生的。这个整体可以是一块蛋糕，也可以是6个苹果，还可以是一张纸。我们把它叫作——”\\n\\n学生：\\n“单位1。”\\n\\n教师：\\n“很好。那说一个分数时，最重要的第一步是什么？”\\n\\n学生：\\n“先确定单位1。”\\n\\n教师：\\n“对。只有先确定把谁看作整体，才能知道这个分数表示什么。最后我们一起记住一句话——”\\n\\n师生齐说：\\n“**先看整体是谁，再看平均分成几份，最后看取了几份。**”\\n\\n---\\n\\n### 版本二：简洁提升式\\n“这节课我们学习了分数的意义。分数不是凭空出现的，而是在把一个整体平均分的过程中产生的。这里最关键的是先确定‘单位1’。单位1可以是一个物体，也可以是一些物体组成的整体。以后看到分数，我们要先想：**整体是谁？平均分成几份？表示其中几份？**这样才能真正理解分数表示的意义。”\\n\\n---\\n\\n## 五、课堂总结后的即时检测建议\\n\\n为了让总结真正落地，建议在最后1—2分钟安排一个快速判断或表达练习。\\n\\n### 练习形式一：说一说\\n出示：\\n- 把8支铅笔平均分成4份，每份是这8支铅笔的（ ）\\n- 把一张纸平均分成3份，2份是这张纸的（ ）\\n\\n让学生口头表达完整句子，而不只是填空。\\n\\n### 练习形式二：辨一辨\\n判断并说明理由：\\n\\n1. “把一个苹果分成2份，每份都是1/2。”  \\n   → 要补充“平均分”，否则不准确。\\n\\n2. “6个橘子的1/3就是2个橘子。”  \\n   → 前提是把6个橘子看作一个整体并平均分成3份。\\n\\n3. “1/2一定比1/3大。”  \\n   → 如果单位1相同，才便于直接比较；这里可埋下后续学习伏笔。\\n\\n---\\n\\n## 六、从教研角度给出的优化建议\\n\\n### 1. 总结要从“定义复述”走向“模型建构”\\n不要只让学生背“分数的意义”，而要让他们形成稳定思维路径：\\n\\n**确定整体 → 平均分 → 看份数 → 说意义**\\n\\n### 2. 总结要突出“学生说”\\n既然教学风格是启发互动，建议课堂总结中教师少包办，多让学生用自己的话说。  \\n哪怕学生表达不完整，也要通过追问帮助其完善。\\n\\n### 3. 总结要有“易错点回看”\\n本课最典型的易错点就是：\\n- 忽视“平均分”\\n- 混淆“单位1”\\n- 只会认分数，不会说分数表示的意义\\n\\n所以总结时最好专门回看这三个点。\\n\\n---\\n\\n## 七、可直接用于板书收束的总结提纲\\n\\n建议板书最后呈现为：\\n\\n**分数的意义**\\n- 一个整体 → **单位1**\\n- 平均分成几份 → 分母\\n- 取其中几份 → 分子\\n\\n**理解分数三步：**\\n1. 先看整体是谁  \\n2. 再看平均分成几份  \\n3. 最后看表示其中几份\\n\\n---\\n\\n如果您愿意，我还可以继续为您整理：\\n1. **这节课的“课堂总结语”精简版（1分钟可直接说）**  \\n2. **配套板书设计**  \\n3. **课后教学反思建议**  \\n您可以直接回复一句：**“继续整理”**。\"]}',
        'zsx', '2026-05-28 14:44:43');
INSERT INTO `ai_edu_lesson_record`
VALUES (9, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:04:54\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节《分数的意义》课的**课堂总结建议**，结合“启发互动”的教学风格，并聚焦学生对“单位1”容易混淆这一难点设计。\\n\\n---\\n\\n## 一、课堂总结的核心目标\\n\\n课堂总结不只是“回顾知识”，更要帮助学生完成这三件事：\\n\\n1. **把零散活动经验上升为概念**\\n   - 从“分苹果、分图形、分一组物品”等活动中，提炼出：\\n   - **分数表示把一个整体平均分成若干份，表示其中的一份或几份。**\\n\\n2. **突出“单位1”这一关键**\\n   - 让学生明确：\\n   - **分的对象不同，单位1就可能不同，分数表示的意义也会不同。**\\n\\n3. **形成表达模板**\\n   - 帮助学生会用完整语言说分数意义：\\n   - **把（一个整体）平均分成（几）份，表示这样的（几）份，就是几分之几。**\\n\\n---\\n\\n## 二、建议采用的课堂总结结构\\n\\n建议用“**回顾活动—提炼概念—辨析单位1—规范表达**”四步进行，时间控制在 **5—8分钟** 较合适。\\n\\n---\\n\\n## 三、具体总结话术建议\\n\\n### 1. 回顾：我们今天研究的到底是什么？\\n\\n教师可以先用提问唤醒学生：\\n\\n- “今天这节课，我们不是单纯在读分数、写分数，而是在研究什么？”\\n- “这些分数都是怎么得到的？”\\n- “它们有什么共同点？”\\n\\n引导学生说出：\\n\\n- 都是把一个东西、一些物体或一个整体**平均分**得到的；\\n- 分数和“平均分”有关系；\\n- 不仅可以分一个物体，也可以分一些物体。\\n\\n教师顺势概括：\\n\\n> 今天我们进一步认识了分数的意义。分数不是凭空产生的，而是从“把一个整体平均分”中得到的。\\n\\n---\\n\\n### 2. 提炼：什么是分数的意义？\\n\\n这是总结中的核心提升环节，建议教师边板书边引导学生共同完成。\\n\\n可以总结为：\\n\\n> **把一个整体平均分成若干份，这样的一份或几份，可以用分数来表示。**\\n\\n这里建议特别强调三个关键词：\\n\\n- **一个整体**\\n- **平均分**\\n- **一份或几份**\\n\\n可以追问学生：\\n\\n- “为什么一定要平均分？”\\n- “没有平均分，能不能用这个分数表示？”\\n- “分数表示的是谁的几分之几？”\\n\\n这样能帮助学生避免把“分了”误认为“平均分了”。\\n\\n---\\n\\n### 3. 突破难点：谁是“单位1”？\\n\\n这是本课总结中最需要着力的地方。\\n\\n教师可以设计对比式总结：\\n\\n#### 例1：一个圆的 1/4\\n- 把**一个圆**平均分成4份，其中1份是这个圆的 1/4。\\n\\n#### 例2：一盘苹果的 1/4\\n- 把**一盘苹果**看作一个整体，平均分成4份，其中1份是这盘苹果的 1/4。\\n\\n然后追问：\\n\\n- “这两个 1/4 一样吗？”\\n- “为什么写的都是 1/4，表示的意思却不完全一样？”\\n\\n引导学生得出：\\n\\n> **虽然分数相同，但单位1不同，表示的具体数量和意义可能不同。**\\n\\n再帮助学生用学生能理解的话说：\\n\\n> “单位1”不一定就是数字1，也不一定只是一个物体，  \\n> 它可以是**一个物体、一些物体、一个图形、一个计量整体**，  \\n> 只要是被看作“一个整体”来平均分的，都可以看作单位1。\\n\\n这是总结时最值得板书固定下来的内容。\\n\\n---\\n\\n### 4. 规范：怎样准确表达一个分数的意义？\\n\\n建议在总结末尾给学生一个“表达支架”，帮助他们从会看图到会说理。\\n\\n可以归纳为：\\n\\n> **把（单位1）平均分成（分母）份，表示这样的（分子）份，就是这个分数。**\\n\\n例如：\\n\\n- 把一张纸平均分成4份，表示这样的3份，就是 **3/4**。\\n- 把6个苹果看作一个整体，平均分成3份，其中1份就是这6个苹果的 **1/3**。\\n\\n这样总结后，学生以后在说“分数的意义”时就有了清晰模板。\\n\\n---\\n\\n## 四、建议加入一个“辨析性总结题”\\n\\n为了检验学生是否真正理解“单位1”，课堂总结时可以出1—2个快速判断题。\\n\\n### 例题1\\n图一：一个长方形平均分成4份，涂了1份。  \\n图二：8个小圆点平均分成4份，圈了1份。  \\n\\n提问：\\n- 两幅图都可以用 **1/4** 表示吗？\\n- 它们的“单位1”分别是什么？\\n\\n### 例题2\\n“把一堆糖平均分给4个小朋友，每人得到这堆糖的 1/4。”\\n提问：\\n- 这里的 1/4 是把谁看作单位1？\\n- 为什么不是“1颗糖的 1/4”？\\n\\n这类题非常适合放在总结阶段，能让学生在比较中真正澄清概念。\\n\\n---\\n\\n## 五、板书式课堂总结建议\\n\\n课堂结尾可以形成如下板书式总结：\\n\\n### 分数的意义\\n1. **分数是由平均分产生的。**\\n2. **把一个整体平均分成几份，一份或几份可以用分数表示。**\\n3. **一个整体就是“单位1”。**\\n4. **单位1可以是：**\\n   - 一个物体\\n   - 一些物体\\n   - 一个图形\\n   - 其他整体\\n5. **单位1不同，分数表示的具体意义可能不同。**\\n\\n---\\n\\n## 六、适合启发互动风格的结课方式\\n\\n为了符合“启发互动”的教学风格，建议不要由教师单向“宣布结论”，而采用“学生说—教师提炼”的方式。\\n\\n### 方式一：一句话总结\\n请学生补充：\\n\\n- “今天我明白了，分数表示的是把________平均分后得到的结果。”\\n- “我现在知道，‘单位1’其实是指________。”\\n- “以后看到分数，我会先想________是谁。”\\n\\n### 方式二：同桌互说\\n让同桌互相用一句完整的话解释 **2/3** 的意义，但要求先说清“把谁看作单位1”。\\n\\n### 方式三：教师收束提升\\n最后教师用简洁语言收束：\\n\\n> 今天我们从“平均分”走进了“分数的意义”。  \\n> 不管是一个物体，还是一些物体，只要把它看作一个整体，平均分成若干份，就能用分数表示其中的一份或几份。  \\n> 以后看到一个分数，我们不仅要看是“几分之几”，更要先想清楚：**是谁被平均分了，也就是单位1是谁。**\\n\\n---\\n\\n## 七、最后给教师的特别建议\\n\\n这节课的总结一定要避免两个问题：\\n\\n### 1. 只总结“分子分母名称”，忽视意义建构\\n如果结尾停留在“分母表示平均分成几份，分子表示取了几份”，学生容易机械记忆，仍然不清楚“是谁被平均分”。\\n\\n### 2. 只讲“一个物体”的分数，弱化“整体”意识\\n本课既然学生已有“平均分”基础，就应在总结时把“一个物体”扩展到“一个整体”，这样才能真正突破“单位1”难点。\\n\\n---\\n\\n## 八、可直接使用的结课总结语\\n\\n您可以直接在课堂最后使用这段总结语：\\n\\n> 同学们，今天我们认识了分数的意义。分数不是随便写出来的，而是在把一个整体平均分的过程中产生的。把一个整体平均分成几份，这样的一份或几份，就可以用分数表示。这里的“一个整体”就是单位1，它可以是一个物体，也可以是一些物体。以后看到分数时，我们要先想：是谁被平均分了，也就是单位1是谁，再去理解这个分数表示什么。\\n\\n---\\n\\n如果您愿意，我还可以继续为您整理：\\n1. **这节课的“课堂小结”简案版（1分钟可直接说）**  \\n2. **适合公开课的总结提升语**  \\n3. **配套的板书设计与课后作业建议**。\"]}',
        'zsx', '2026-05-28 15:04:54');
INSERT INTO `ai_edu_lesson_record`
VALUES (10, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:16:07\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节课的**课堂总结建议**，可用于教师收束课堂、巩固重点，也可作为板书总结或课末口头提升。\\n\\n---\\n\\n## 一、课堂总结的核心目标本节课总结要紧扣两个方面：\\n\\n1. **帮助学生再次明确分数的意义**\\n - 分数不是单纯表示“几个部分”，而是表示： **把一个整体平均分成若干份，表示其中的一份或几份。**\\n\\n2. **突出“单位1”这一关键概念**\\n - 学生容易混淆“分的是什么”，所以总结时一定要反复强调： **先确定把谁看作一个整体，也就是“单位1”，再看平均分成几份，取了几份。**\\n\\n---\\n\\n## 二、建议的课堂总结话术教师可以用较简洁、清晰的方式带领学生回顾：\\n\\n###版本一：基础型总结同学们，今天我们学习了**分数的意义**。我们知道，分数是这样产生的：把**一个整体**平均分成若干份，表示这样的一份或几份，就可以用分数来表示。\\n\\n这里最重要的是两点：\\n\\n- 第一，要看清楚是不是**平均分**；\\n- 第二，要先弄明白把什么看作**一个整体，也就是单位“1”**。\\n\\n同样是一个分数，如果单位“1”不同，它表示的实际大小和意义也可能不同。所以以后看到分数时，我们不能只看数字，还要想一想：**“谁被平均分了？”“平均分成了几份？”“表示这样的几份？”**\\n\\n---\\n\\n###版本二：启发互动型总结教师可边提问边总结：\\n\\n- 今天我们认识分数时，第一步先看什么？ **先看把谁当作一个整体。**\\n\\n- 第二步看什么？ **看这个整体是不是平均分。**\\n\\n- 第三步看什么？ **看平均分成了几份，取了其中几份。**\\n\\n所以，分数表示的是——**把单位“1”平均分成若干份，表示其中的一份或几份。**\\n\\n请大家记住：**离开“单位1”，分数的意义就说不完整。**\\n\\n---\\n\\n## 三、课堂总结时要特别强调的易错点结合本课学情，建议在总结中专门点出以下问题：\\n\\n###1.不是“分了”就能用分数表示必须是**平均分**。如果分得不一样多，就不能准确地用分数表示其中的一份或几份。\\n\\n###2. “单位1”不一定就是“1个物体”\\n这是学生最容易混淆的地方。要强调：\\n\\n- 一个苹果可以看作单位“1”；\\n- 一盘苹果也可以看作单位“1”；\\n- 一条线段、一个图形、一群人、一些物品，都可以看作单位“1”。\\n\\n也就是说，**单位“1”可以是一个物体，也可以是一些物体组成的整体。**\\n\\n###3. 同一个分数，在不同情境中意义不同例如“1/2”：\\n-可能是把一个苹果平均分成2份，取1份；\\n-也可能是把一盒糖平均分成2份，取其中1份；\\n-还可能是把全班同学平均分成2组，其中1组。\\n\\n所以分数的意义一定要结合具体情境来理解和表达。\\n\\n---\\n\\n## 四、适合本课的板书式总结可以在课末形成这样的板书归纳：\\n\\n### 分数的意义把**单位“1”**平均分成若干份，表示这样的一份或几份的数，叫做**分数**。\\n\\n理解分数要看：\\n1. **谁是单位“1”**\\n2. **是不是平均分**\\n3. **分成了几份**\\n4. **表示其中几份**\\n\\n---\\n\\n## 五、建议加入的课堂提升语为了让总结更有层次，教师可以在最后提升一句：\\n\\n### 提升语1今天我们学会了用分数表示“整体和部分”的关系。以后学习分数大小比较、分数加减法时，都要从“单位1”和“平均分”出发去思考。\\n\\n### 提升语2分数不仅写在书本里，也藏在生活中。只要我们能找到“一个整体”，就能用分数来描述它的一部分。\\n\\n### 提升语3学分数，关键不是只会读、会写，而是要真正明白：**这个分数是把谁平均分后得到的。**\\n\\n---\\n\\n## 六、课末检测式总结建议为了让总结不止停留在“听懂”，可以设计1—2个快速判断题，让学生当堂说理：\\n\\n###例1把一块蛋糕分成4块，取其中1块，可以用1/4表示吗？-追问：**什么时候可以？什么时候不可以？**- 引导学生说出：**只有平均分成4份时才可以。**\\n\\n###例2“把8个苹果平均分成4份，每份是这8个苹果的几分之几？”- 引导学生说： **把8个苹果看作单位1，平均分成4份，每份是1/4。**\\n\\n###例3同样是“1/3”，为什么有时表示1块饼的1/3，有时表示一堆小棒的1/3？- 引导学生说： **因为单位1不同，但都是把一个整体平均分成3份，取其中1份。**\\n\\n---\\n\\n## 七、对教师课堂总结方式的建议既然本课教学风格是**启发互动**，总结时建议避免教师单向“灌输式收尾”，而采用：\\n\\n- **学生先说，教师再提炼**\\n- **借助问题链回顾**\\n- **结合具体情境再抽象概括**\\n- **最后用规范语言定型**\\n\\n推荐流程：\\n1.让学生说“今天分数是怎么来的”；\\n2.让学生说“什么是单位1”；\\n3.让学生举一个生活中的分数例子；\\n4. 教师最后用准确数学语言概括。\\n\\n这样既符合启发互动风格，也能帮助学生把零散经验上升为清晰概念。\\n\\n---\\n\\n## 八、一段可直接使用的课末总结词下面给您一段可直接在课堂结束时使用的总结：\\n\\n同学们，今天我们学习了分数的意义。我们知道，分数不是随便分一分就有的，而是要把**一个整体，也就是单位“1”平均分**成若干份，表示其中的一份或几份。所以，理解分数时，我们一定要先想清楚：**把谁看作单位“1”**，再看**平均分成了几份，表示这样的几份**。不管这个整体是一个物体、一个图形，还是一些物体组成的一组，只要它被平均分了，我们都可以用分数来表示其中的一部分。希望大家以后看到分数，不只会读、会写，更会说清楚它表示的意义。\\n\\n---\\n\\n如果您愿意，我还可以继续为您补充：\\n1. **这节课的“课堂结束语+作业设计”**2. **“分数的意义”课后教学反思建议**3. **适合公开课的课堂总结提升版**。\"]}',
        'zsx', '2026-05-28 15:16:07');
INSERT INTO `ai_edu_lesson_record`
VALUES (11, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:19:04\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是适合这节课的**课堂总结建议**，可用于教师收束课堂、强化重点、提升学生对“分数意义”的理解。\\n\\n---\\n\\n## 一、课堂总结的核心目标本节课总结要紧扣两个关键词：\\n\\n1. **分数表示什么**\\n ——表示把**一个整体**平均分成若干份，取其中的一份或几份。\\n\\n2. **“单位1”是什么**\\n ——分数不是只针对“一个物体”，还可以针对**一个图形、一些物体、一个整体**。\\n 学生容易混淆的地方，正是在这里要再次点明。\\n\\n---\\n\\n## 二、建议的课堂总结话术###1.先让学生自己说可以用启发式提问：\\n\\n- 今天我们学习的分数，和以前学的“平均分”有什么关系？\\n- 分数中的“几分之一”“几分之几”是怎么来的？\\n- 我们今天说的“整体”可以是什么？\\n\\n引导学生说出：\\n\\n-先确定一个整体；\\n- 把这个整体平均分；\\n- 分母表示平均分成几份；\\n- 分子表示取了几份。\\n\\n---\\n\\n###2. 突出“单位1”这个关键点教师可用简洁语言归纳：\\n\\n> 分数不是单独看“1份”有多少，而是先看**把谁当作一个整体**。>这个整体，我们叫做“单位1”。>只要这个整体被平均分了，就可以用分数来表示其中的一份或几份。\\n\\n建议配合对比总结：\\n\\n- 一个圆平均分成4份，其中1份是 **1/4**\\n- 一条线段平均分成4份，其中1份是 **1/4**\\n-8个苹果看作一个整体，平均分成4份，其中1份也是 **1/4**\\n\\n让学生明确：\\n\\n> 虽然对象不同，但只要“整体”相同意义下被平均分，分数的意义就成立。\\n\\n---\\n\\n## 三、建议强调的易错点课堂总结时要专门“点错纠偏”：\\n\\n###1.不是分了就能用分数表示必须强调：\\n\\n> **只有平均分，才能用分数表示。**\\n\\n可以追问学生：\\n\\n- 如果一个蛋糕分成了3块，但大小不一样，能不能说其中一块是1/3？\\n\\n让学生判断并说明理由。\\n\\n---\\n\\n###2. “1”不一定是一个物体这是本课最重要的易错点之一。\\n\\n教师可总结：\\n\\n>这里的“1”不是一个苹果、一个圆那么简单，> 它还可以是“一盘苹果”“一堆小棒”“一张长方形纸”……>也就是说，“1”表示的是**一个整体**。\\n\\n---\\n\\n###3. 同样是1/2，为什么大小可能不同可作为提升性总结：\\n\\n> 分数相同，不一定表示一样大的具体数量，> 因为它们对应的“单位1”可能不同。\\n\\n这句话对后续学习很有价值。\\n\\n---\\n\\n## 四、适合本课的总结板书提炼建议课堂最后板书保留为：\\n\\n**分数的意义：**\\n\\n1.先确定 **单位1（一个整体）**\\n2. 把单位1 **平均分** 成若干份3. 分母：平均分的份数4. 分子：表示取了几份可再补一句：\\n\\n**把一个整体平均分成若干份，表示这样的一份或几份的数，叫分数。**\\n\\n---\\n\\n## 五、建议的课堂总结活动###方式一：一句话总结请学生用一句话说：\\n\\n- “分数就是……”\\n- “单位1就是……”\\n- “我现在知道，1/3不一定表示一个东西，而是表示……”\\n\\n这样能帮助学生把知识内化成自己的语言。\\n\\n---\\n\\n###方式二：举例说明让学生举生活中的分数例子，并说清：\\n\\n1. 谁是整体；\\n2. 平均分成几份；\\n3.取了几份；\\n4. 用哪个分数表示。\\n\\n例如：\\n\\n- “把一盒12支铅笔平均分成3份，其中1份是这盒铅笔的1/3。”\\n\\n这种表达最能检验学生是否真正理解“分数的意义”。\\n\\n---\\n\\n###方式三：判断辨析课堂结尾可快速出示2—3题：\\n\\n- 把一个西瓜分成4块，每块都是1/4。 → 要补充条件：**平均分**才对。\\n-6个球平均分成3份，每份是这些球的1/3。 → 对。\\n- 一个圆的1/2和一张纸的1/2一样大。 → 不一定，对应的单位1不同。\\n\\n---\\n\\n## 六、课堂总结的提升表达如果希望总结更有层次，可以这样收束：\\n\\n> 今天我们从“平均分”走向了“分数”。> 我们知道了，分数不是凭空产生的，而是在“把一个整体平均分”的过程中产生的。>以后看到分数，我们要先想：**谁是单位1？平均分了吗？分成了几份？取了几份？**\\n\\n这样的总结既回扣旧知，又为后续学习分数大小比较、分数单位等内容做好铺垫。\\n\\n---\\n\\n## 七、课后延伸建议可布置一个简短观察任务：\\n\\n> 回家后找一找生活中能用分数表示的现象，> 并说一说“把什么看作单位1，平均分成了几份，表示了其中几份”。\\n\\n这样能帮助学生把“单位1”和“整体”意识迁移到真实情境中。\\n\\n---\\n\\n如果你愿意，我还可以继续帮你整理成：\\n1. **一段可直接在课末使用的教师总结语**2. **本课板书设计**3. **针对“单位1”易混点的课堂评价语**。\"]}',
        'zsx', '2026-05-28 15:19:05');
INSERT INTO `ai_edu_lesson_record`
VALUES (12, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:27:03\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是适合这节课的**课堂总结建议**，可用于教师收束全课、强化重点、提升学生表达。\\n\\n---\\n\\n## 一、课堂总结的核心目标本节课总结要紧扣两个关键词：\\n\\n1. **分数表示什么**\\n ——分数表示把**一个整体**平均分成若干份，表示其中的一份或几份。\\n\\n2. **“单位1”是什么**\\n ——这里的“1”不一定就是一个物体，也可以是**一个图形、一些物体、一个整体**。\\n\\n---\\n\\n## 二、建议的课堂总结话术###版本一：简洁清晰型同学们，今天我们学习了**分数的意义**。我们知道了：分数不是随便分一分就可以得到的，而是要把**一个整体平均分**。这个整体，就是我们今天特别重要的“**单位1**”。\\n\\n“单位1”可以是什么呢？它可以是一个圆、一张纸，也可以是6个苹果、8个小朋友这样的一组物体。只要我们把它看成**一个整体**，再进行平均分，就可以用分数来表示其中的几份。\\n\\n所以，判断一个分数表示得对不对，要看两点：\\n\\n- 是不是把**一个整体**来分；\\n- 是不是进行了**平均分**。\\n\\n---\\n\\n###版本二：启发互动型同学们，今天我们一直在研究一个问题：**分数到底是怎么来的？**\\n\\n谁能说一说，分数是在什么情况下产生的？（引导学生回答：把一个整体平均分）\\n\\n很好。那这里的“一个整体”一定是一个东西吗？（引导学生回答：不一定，也可以是一些东西）\\n\\n对，这个“一个整体”就是“**单位1**”。比如：\\n\\n-1个月饼可以看作单位1；\\n-1张长方形纸可以看作单位1；\\n-4个苹果、8面小旗，也都可以看作单位1。\\n\\n所以我们以后看到分数时，一定要先想：**是谁被平均分了？**再想：**表示的是这样的几份？**\\n\\n这样我们才能真正理解分数的意义，而不是只会读分数、写分数。\\n\\n---\\n\\n## 三、建议突出强调的易错点结合你提到的学情，课堂总结时建议专门点明：\\n\\n###1. “单位1”不是只表示“1个”\\n可总结为：\\n> “单位1”里的“1”，不是数量上的1个，而是“看作一个整体的1”。\\n\\n例如：\\n\\n-1个蛋糕是单位1；\\n-4个橘子也可以看作单位1；\\n- 一盒铅笔、一队同学，都可以看作单位1。\\n\\n###2. 没有平均分，就不能准确用分数表示可强调：\\n> 分数一定建立在“平均分”的基础上，不是分成几块就都能用分数表示。\\n\\n###3. 同一个分数，单位1不同，表示的实际数量可能不同例如：\\n- 把1个蛋糕平均分成4份，取其中1份，是1/4；\\n- 把8个苹果平均分成4份，取其中1份，也是1/4。虽然都叫1/4，但表示的具体多少并不一样。\\n\\n这一点非常有助于学生突破“单位1”混淆。\\n\\n---\\n\\n## 四、建议用“板书式总结”帮助学生形成模型课堂结尾可带着学生一起归纳成一句话：\\n\\n> **分数：把单位“1”平均分成若干份，表示这样的一份或几份。**\\n\\n也可以板书成结构化模型：\\n\\n- **先确定**：谁是单位1- **再判断**：是不是平均分- **最后表达**：取了这样的几份，用分数表示---\\n\\n## 五、适合本课的结尾提问为了体现“启发互动”风格，结尾可以用几个问题让学生自己说出来：\\n\\n1. 今天我们学习分数时，最关键的前提是什么？ → 把一个整体平均分。\\n\\n2. “单位1”只能是一个物体吗？ →不能，也可以是一些物体组成的整体。\\n\\n3. 为什么同样是1/3，表示的数量有时不一样？ → 因为单位1不同。\\n\\n4.以后看到一个分数，我们先要想什么？ →先想谁是单位1。\\n\\n---\\n\\n## 六、可直接使用的结束语###结束语1今天我们认识了分数的意义。希望大家记住：**分数不是只和“分”有关，更和“把谁来分”有关。**先找到“单位1”，再看是不是平均分，才能真正读懂分数。\\n\\n###结束语2这节课我们从“平均分”走向了“分数的意义”。以后无论看到图形中的分数，还是生活中的分数，都要先问一问：**谁是单位1？分得平均吗？表示其中的几份？**这样你就真正学会了分数。\\n\\n---\\n\\n## 七、作为教研建议，再补充一点这节课的总结最好不要只停留在“定义复述”，而要做到：\\n\\n- **回扣旧知**：平均分；\\n- **提升新知**：单位1是一个整体；\\n- **形成方法**：先找单位1，再看平均分，再说分数意义。\\n\\n这样总结，学生带走的不只是一个结论，而是一种分析分数的思维路径。\\n\\n如果你愿意，我还可以继续帮你整理成：\\n1. **1分钟课堂总结稿**2. **板书设计版总结**3. **课后教学反思建议**你可以直接用于备课或教研发言。\"]}',
        'zsx', '2026-05-28 15:27:04');
INSERT INTO `ai_edu_lesson_record`
VALUES (13, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:35:45\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节《分数的意义》课的**课堂总结建议**，结合你提供的教学风格与学生学情，重点聚焦“**单位1**”和“**一个整体被平均分**”这两个核心。\\n\\n---\\n\\n## 一、课堂总结的核心目标课堂总结不只是“回顾知识”，更要帮助学生把零散经验上升为清晰认识。本节课总结建议重点达成以下三点：\\n\\n1. **明确分数是怎样产生的** ——把“一个物体、一些物体、一个整体”**平均分**后，用分数表示其中的一份或几份。\\n\\n2. **突出“单位1”意识** ——分数表示的前提，是先看“把谁看作一个整体”。\\n\\n3. **强化分数意义的语言表达** ——能用完整的话说出： “把（ ）看作单位1，平均分成（ ）份，表示这样的（ ）份，就是（ ）。”\\n\\n---\\n\\n## 二、课堂总结时建议突出的话术教师在总结时，语言要简洁、反复扣住本质。可参考以下表达：\\n\\n###1. 总结分数的本质> 今天我们学习了分数的意义。> 分数不是随便写出来的，它一定是在**平均分**的基础上产生的。>也就是说，只有把一个整体**平均分成若干份**，才能用分数表示其中的一份或几份。\\n\\n###2. 总结“单位1”\\n>这里特别重要的是：先要弄清楚**把谁看作一个整体**。>这个整体，可以是**一个物体**，也可以是**一些物体**，还可以是**一个图形、一个班级、一堆苹果**。>这个被看作整体的“1”，我们叫做**单位1**。\\n\\n###3. 点明学生易错处> 同样是一个分数，如果**单位1不同**，它表示的具体数量和意义也可能不同。> 所以看到分数时，不能只看几分之几，还要先问一问：**“这是把谁平均分了？”**\\n\\n---\\n\\n## 三、适合本课的总结结构建议课堂结尾用“**三步总结法**”：\\n\\n### 第一步：回顾——分数从哪里来？\\n引导学生说：\\n- 分数是在**平均分**中产生的；\\n- 没有平均分，就不能准确地用分数表示。\\n\\n可追问：\\n- “为什么一定要平均分？”\\n- “如果分得不一样多，还能说是四分之一吗？”\\n\\n这样能再次夯实学生已有的“平均分”基础。\\n\\n---\\n\\n### 第二步：提升——什么是单位1？\\n这是本课总结的关键。\\n\\n教师可板书式归纳：\\n\\n> **单位1：被平均分的那个整体。**\\n\\n再结合本课例子帮助学生比较：\\n- 一个蛋糕平均分成4份，其中1份是 **1/4**；\\n-8个苹果平均分成4份，其中1份也是 **1/4**；\\n- 一条线段平均分成4段，其中1段还是 **1/4**。\\n\\n引导学生发现：\\n> 虽然都可以用 **1/4** 表示，但“1/4”对应的对象不一定一样，> 因为它们的**单位1不同**。\\n\\n---\\n\\n### 第三步：应用——怎样准确说出分数的意义？\\n建议让学生用统一句式表达，形成语言模型：\\n\\n> 把（一个整体）平均分成（几）份，表示这样的（几）份，就是（几分之几）。\\n\\n例如：\\n- 把一张纸平均分成4份，取其中1份，就是 **1/4**；\\n- 把6个圆片看作一个整体，平均分成3份，其中2份就是 **2/3**。\\n\\n最后引导学生补充一句：\\n>说分数意义时，**一定要先说清单位1**。\\n\\n---\\n\\n## 四、建议设计一个“收束性提问”\\n\\n课堂总结时，不要只由教师讲完，可以通过1—2个高质量问题帮助学生自己归纳。\\n\\n### 推荐问题1> 今天我们认识分数时，最关键的两个词是什么？\\n\\n预设学生回答：\\n- 平均分- 单位1教师顺势提升：\\n> 对，分数的意义离不开“平均分”，理解分数又离不开“单位1”。\\n\\n### 推荐问题2> 为什么同样是“1/2”，有时候表示的不一样？\\n\\n预设学生回答：\\n- 因为整体不一样；\\n- 因为单位1不一样。\\n\\n这能精准击中本课难点。\\n\\n---\\n\\n## 五、建议的课堂总结示范语你可以在课末直接使用类似下面这段总结语：\\n\\n> 同学们，今天我们学习了分数的意义。> 我们知道，分数是在**平均分**的过程中产生的。> 把一个物体、一些物体或者一个整体，**平均分成若干份**，这样的一份或几份，都可以用分数来表示。> 在这里，最重要的是先弄清楚：**把谁看作一个整体**，这个整体就是“**单位1**”。> 所以，今后看到一个分数，我们不仅要会读、会写，还要会说清楚：> **把谁平均分了，平均分成几份，表示这样的几份。**>这样，我们才真正理解了分数的意义。\\n\\n---\\n\\n## 六、板书总结建议课堂结尾板书可简洁收束为：\\n\\n**分数的意义**\\n1. 在**平均分**的基础上产生2. 把一个整体看作 **单位1**3. 把单位1平均分成若干份4. 表示其中的一份或几份也可配一个表达模板：\\n\\n> 把（单位1）平均分成（ ）份，表示这样的（ ）份，是（）。\\n\\n---\\n\\n## 七、课后延伸建议为了巩固“单位1”这一易混点，课末可布置一个小任务：\\n\\n> 请你回家找一找生活中的分数，先说清楚“把谁看作单位1”，再说这个分数表示什么。\\n\\n例如：\\n- 一块月饼的 **1/2**\\n- 一盒糖的 **3/5**\\n- 全班人数的 **1/4**\\n\\n这样能把课堂中的“整体意识”迁移到真实情境中。\\n\\n---\\n\\n## 八、教研视角下的特别建议从这节课的重点来看，课堂总结时要避免两个问题：\\n\\n###1.只总结“分子、分母名称”，忽略意义建构如果结尾只停留在“上面的数叫分子，下面的数叫分母”，容易让学生记住形式，却没真正理解分数从哪里来。\\n\\n###2.只强调“一个物体平均分”，忽略“一个整体”\\n本课学生已掌握平均分概念，真正需要突破的是：\\n> **单位1不一定只是一个东西，也可以是由多个对象组成的整体。**\\n\\n所以总结时一定要把“**一个整体被平均分**”说透。\\n\\n---\\n\\n如果你愿意，我还可以继续帮你整理成：\\n1. **一段2分钟的课堂总结实录稿**2. **板书设计样式**3. **课后反思建议**4. **评课用的课堂总结亮点评语**\"]}',
        'zsx', '2026-05-28 15:35:45');
INSERT INTO `ai_edu_lesson_record`
VALUES (14, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:38:19\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节《分数的意义》课的**课堂总结建议**，结合“启发互动”的教学风格，并聚焦学生对“单位1”容易混淆这一难点来设计：\\n\\n---\\n\\n## 一、课堂总结的核心目标课堂总结不只是“回顾知识”，更要帮助学生把零散认识上升为清晰概念。本节课总结建议重点达成以下三点：\\n\\n1. **再次明确分数的本质含义**： 分数表示把**一个整体**平均分成若干份，表示其中的一份或几份。\\n\\n2. **突出“单位1”意识**：让学生明白： -这个“整体”可以是**1个物体**， -也可以是**一些物体**， -还可以是**一个图形、一个长度、一堆苹果、一盒饼干**等。只要它被看作“一个整体”，都可以作为“单位1”。\\n\\n3. **形成表达模型**： 引导学生会用规范语言表达： **“把（ ）看作单位1，平均分成（ ）份，表示这样的（ ）份，就是（ ）。”**\\n\\n---\\n\\n## 二、建议采用的课堂总结方式###1. 用“一个问题”收束全课可以在结尾抛出一个统领性问题：\\n\\n**“今天我们学习分数，最关键的是先弄清楚什么？”**\\n\\n引导学生回答到：\\n-先看**把谁当作一个整体**\\n- 再看**平均分成几份**\\n- 最后看**取了几份**\\n\\n这样能把“单位1—平均分—几份”的思维链条完整建立起来。\\n\\n---\\n\\n###2. 用对比总结突破“单位1”难点建议教师在总结时设计两组对比：\\n\\n#### 对比1：同样是“1/2”，为什么表示的东西可能不同？\\n例如：\\n- 一个圆的1/2- 一盒6块饼干的1/2引导学生发现：\\n**分数相同，不代表具体数量相同，因为单位1不同。**\\n\\n这是本课非常关键的提升点。可以直接总结为一句板书式语言：\\n\\n> **单位1不同，同样的分数表示的具体数量可能不同。**\\n\\n#### 对比2：不是只有“一个东西”才能分帮助学生纠正“单位1就是数字1”或“单位1就是一个物体”的误解。\\n\\n可总结：\\n> **单位1不是“1个”，而是“一个整体”。**\\n\\n这是本节课最值得强化的概念句。\\n\\n---\\n\\n###3. 用“说一说”完成知识内化在课堂结尾安排学生用一句完整的话说分数意义。例如：\\n\\n- 把这张纸看作单位1，平均分成4份，其中1份是这张纸的1/4。\\n- 把8个苹果看作单位1，平均分成4份，其中1份是8个苹果的1/4，也就是2个苹果。\\n- 把一条线段看作单位1，平均分成5份，其中3份是它的3/5。\\n\\n这样做的好处是：\\n-让学生从“看图会认”上升到“会表达”\\n-让“单位1”从教师讲解变成学生自己的语言---\\n\\n## 三、建议使用的课堂总结话术教师可以参考以下较完整的总结话术：\\n\\n> 今天我们认识了分数的意义。> 我们已经知道，分数不是随便产生的，而是把**一个整体**平均分后得到的。>这里特别要注意，这个“一个整体”就是我们说的**单位1**。> 单位1不一定是一个物体，也可以是一些物体、一个图形、一段长度。> 当我们把单位1平均分成几份，分母表示平均分的份数，分子表示取了这样的几份。> 所以，理解分数时，第一步不是急着看分子分母，而是先想：**谁是单位1？**\\n\\n这段总结能够很好地回扣本课重点与难点。\\n\\n---\\n\\n## 四、板书式总结建议课堂结尾可形成简洁清晰的总结板书：\\n\\n### 分数的意义- **单位1**：一个整体- **平均分**：分成若干份- **分母**：平均分的份数- **分子**：表示其中的几份### 表达方法**把（单位1）平均分成（几）份，表示这样的（几）份，就是（分数）。**\\n\\n###重点提醒**单位1不同，同一个分数表示的具体数量可能不同。**\\n\\n---\\n\\n## 五、课堂总结后的即时检测建议为了检验总结是否真正落地，建议结尾安排1—2道口头判断或表达题：\\n\\n###题目1：判断“把4个苹果平均分成4份，每份是1/4个苹果。”引导学生辨析：应说“每份是这4个苹果的1/4”，不一定是“1/4个苹果”。\\n\\n###题目2：说意义“图中阴影部分是3/4。”追问：\\n- 把谁看作单位1？\\n- 平均分成了几份？\\n- 表示这样的几份？\\n\\n这样的检测能直接对应本课难点。\\n\\n---\\n\\n## 六、从教研角度给出的优化建议###1. 总结时一定避免只停留在“分子、分母名称”层面如果课堂总结只是说：\\n- 分子在上- 分母在下- 分数线表示平均分那么学生容易停留在形式认识，无法真正理解“分数的意义”。\\n\\n###2. 要把“单位1”作为总结主线本课最容易混淆的地方不是“平均分”，而是**平均分的对象是谁**。因此总结时建议反复追问：\\n\\n- “这里谁是单位1？”\\n- “为什么它也能看作单位1？”\\n- “换了单位1，这个分数还一样吗？”\\n\\n###3. 总结要帮助学生形成“先整体，后部分”的思维顺序很多学生一看到阴影部分就直接说分数，却忽略了整体。因此教师在总结中要强化：\\n> **看分数，先看整体；说分数，先说单位1。**\\n\\n这句话很适合作为本课结束语。\\n\\n---\\n\\n## 七、可直接用于结尾的精炼版总结如果想让课堂结尾更简洁有力，可以用下面这段：\\n\\n> 今天我们学习了分数的意义。> 分数表示把一个整体，也就是单位1，平均分成若干份，表示其中的一份或几份。>这个整体可以是一个物体，也可以是一些物体。> 所以，认识分数时最重要的是先找准单位1。>记住：**先看整体，再看平均分，最后看取了几份。**\\n\\n---\\n\\n如果你愿意，我还可以继续帮你整理：\\n1. **这节课的完整“课堂总结语”逐字稿**2. **适合板书的总结设计**3. **课后教学反思建议**4. **评课角度下的优点与改进意见**\"]}',
        'zsx', '2026-05-28 15:38:19');
INSERT INTO `ai_edu_lesson_record`
VALUES (15, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:43:28\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是适合本节课的**课堂总结建议**，突出“启发互动”风格，并紧扣“单位1”这一易错点。\\n\\n---\\n\\n## 一、课堂总结目标课堂总结要帮助学生把零散认识提升为清晰概念，重点做到：\\n\\n1. **明确分数的本质**：分数表示“把一个整体平均分后得到的几份中的一份或几份”。\\n2. **突出“单位1”**：分数不是孤立存在的，必须先看“把谁看作一个整体”。\\n3. **形成表达模型**：能用“把（ ）看作单位1，平均分成（ ）份，表示这样的（ ）份，就是（ ）”来描述分数意义。\\n4. **纠正常见混淆**：同样是“1/2”，如果单位1不同，表示的实际大小可能不同。\\n\\n---\\n\\n## 二、课堂总结可采用的方式###1. 用一句核心话收束全课建议教师最后引导学生共同概括：\\n\\n> **分数表示把一个整体平均分成若干份，这样的一份或几份。**\\n\\n然后追问：\\n\\n-这里的“一个整体”是什么？\\n- 为什么一定要“平均分”？\\n- 没有说清“整体”，这个分数完整吗？\\n\\n这样能自然把学生的注意力聚焦到“单位1”。\\n\\n---\\n\\n###2. 突出“单位1”的总结提升可以专门设计一个对比式总结：\\n\\n- 一个苹果的 \\\\( \\\\frac{1}{2} \\\\)\\n- 一盘苹果的 \\\\( \\\\frac{1}{2} \\\\)\\n- 一条绳子的 \\\\( \\\\frac{1}{2} \\\\)\\n\\n引导学生说：\\n\\n> 虽然都写成 \\\\( \\\\frac{1}{2} \\\\)，但因为“整体”不同，所以表示的具体数量或大小可能不同。\\n\\n最后板书式总结：\\n\\n> **先确定单位1，再看平均分成几份，最后看取了几份。**\\n\\n这句话非常适合作为本课总结金句。\\n\\n---\\n\\n###3. 用“填句式”帮助学生结构化表达在总结环节让学生口头完成：\\n\\n> 把（ ）看作一个整体，平均分成（ ）份，表示这样的（ ）份，就是（）。\\n\\n例如：\\n\\n- 把一张纸看作一个整体，平均分成4份，表示这样的3份，就是 \\\\( \\\\frac{3}{4} \\\\)。\\n- 把6个苹果看作一个整体，平均分成3份，其中1份就是这6个苹果的 \\\\( \\\\frac{1}{3} \\\\)。\\n\\n这样能把“分数意义”从看图识别提升到语言表达。\\n\\n---\\n\\n## 三、针对易错点的总结建议### 易错点1：把“部分”当成“单位1”\\n总结时可提醒学生：\\n\\n> 分数表示的是“整体和部分”的关系，不是只看部分本身。\\n\\n例如看到2块蛋糕中的1块，不能马上说是 \\\\( \\\\frac{1}{2} \\\\)，还要先问：\\n\\n- 原来整体是什么？\\n- 是2块中的1块，还是4块中的1块？\\n\\n### 易错点2：忽视“平均分”\\n建议教师总结时强调：\\n\\n>只有平均分，才能用分数表示。\\n\\n可以让学生判断：\\n\\n- 分成4份，但大小不一样，能不能用 \\\\( \\\\frac{1}{4} \\\\) 表示其中一份？\\n- 为什么不能？\\n\\n通过反问强化概念边界。\\n\\n### 易错点3：只会认图，不会说意义总结时不要停留在“这幅图是几分之几”，而要提升到：\\n\\n-这个分数表示什么？\\n- “谁”的几分之几？\\n-这里的单位1是什么？\\n\\n---\\n\\n## 四、适合本课的课堂总结话术示例### 示例1：教师总结型> 今天我们学习了分数的意义。我们知道，分数不是随便产生的，而是把一个整体平均分后得到的。这个整体可以是一个物体、一些物体，也可以是一段路、一堆苹果，所以学习分数时，最重要的是先找到“单位1”。只有确定了单位1，才能真正理解这个分数表示什么。\\n\\n### 示例2：师生互动型教师提问：\\n\\n- 今天学分数，最先要想什么？\\n- 为什么分数前要先找到“一个整体”？\\n- 同样是 \\\\( \\\\frac{1}{2} \\\\)，为什么有时候大小不一样？\\n\\n学生回答后，教师归纳：\\n\\n> 因为分数表示的是相对于“单位1”的一部分，单位1不同，分数表示的具体大小就可能不同。\\n\\n### 示例3：口诀型可引导学生形成简洁口诀：\\n\\n> **先找整体作单位，> 再看平均分几份，>取了这样的几份，> 分数意义说完整。**\\n\\n这种方式便于低中年级学生记忆。\\n\\n---\\n\\n## 五、板书式总结建议课堂最后可在板书中保留或补充：\\n\\n### 分数的意义- 把**一个整体**平均分成若干份- 表示这样的**一份或几份**\\n-这个整体叫做：**单位1**\\n\\n### 理解分数三步1. 找单位12. 看平均分成几份3. 看表示其中几份###关键提醒- **必须平均分**\\n- **单位1不同，分数表示的意义可能不同**\\n\\n---\\n\\n## 六、课堂总结后的延伸提问为了让总结更有“启发互动”味道，结尾可留一个开放问题：\\n\\n1. **生活中你还在哪儿见过分数？那里“单位1”是什么？**\\n2. **为什么一盒糖的 \\\\( \\\\frac{1}{2} \\\\) 和一根绳子的 \\\\( \\\\frac{1}{2} \\\\) 不一定一样多？**\\n3. **如果没有告诉你“把谁看作整体”，这个分数完整吗？为什么？**\\n\\n这些问题有助于学生把课堂知识迁移到真实情境中。\\n\\n---\\n\\n## 七、给教师的总结建议：语言上要做到“三个突出”\\n1. **突出整体**：反复说“一个整体”“单位1”。\\n2. **突出平均分**：让学生明白这是分数成立的前提。\\n3. **突出意义表达**：不仅会写、会认，更要会说“这个分数表示什么”。\\n\\n---\\n\\n如果你愿意，我还可以继续为你补充：\\n1. **一段2分钟的课堂总结实录话术**2. **本课板书设计示例**3. **课后作业设计建议**\"]}',
        'zsx', '2026-05-28 15:43:28');
INSERT INTO `ai_edu_lesson_record`
VALUES (16, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:47:10\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是一份适合本节课的**课堂总结建议**，突出“启发互动”风格，并紧扣“单位1”这一易混点。\\n\\n---\\n\\n##课堂总结建议### 一、总结目标要聚焦课堂总结建议围绕以下三个核心点展开：\\n\\n1. **分数表示什么**\\n - 分数不是单纯两个数的组合，而是表示“把一个整体平均分后，取其中的几份”。\\n\\n2. **什么是“单位1”**\\n - “单位1”不一定就是一个物体、一个圆、一个苹果；\\n -也可以是一组物体、一些图形、一个整体数量。\\n -关键是：**先确定把谁看作一个整体**。\\n\\n3. **分数意义的完整表达**\\n - 引导学生用完整语言表述：\\n **“把（单位1）平均分成（几）份，表示这样的（几）份，就是（几分之几）。”**\\n\\n---\\n\\n### 二、建议采用的课堂总结话术教师可用提问式总结，体现启发互动：\\n\\n####1.先回顾本节课“最重要的发现”\\n可以这样问：\\n\\n-这节课我们学习的分数，和以前学的“平均分”有什么关系？\\n- 分数中的“几分之一”“几分之几”是怎么来的？\\n- 在说一个分数前，最先要确定什么？\\n\\n引导学生回答后，教师归纳：\\n\\n> 分数是从平均分中产生的。>先确定一个整体，也就是“单位1”，再把它平均分成若干份，取其中的一份或几份，就可以用分数表示。\\n\\n---\\n\\n####2. 突出“单位1”的辨析这是本课重点，建议专门留出1—2分钟强化。\\n\\n可以出示对比式问题：\\n\\n- 一个蛋糕平均分成4份，1份是 **1/4**，这里的单位1是什么？\\n-8个苹果平均分成4份，其中1份是 **1/4**，这里的单位1还是“1个苹果”吗？\\n\\n引导学生发现：\\n\\n> 虽然都能说“1/4”，但前一个“单位1”是一个蛋糕，后一个“单位1”是8个苹果这个整体。> 所以，**分数相同，单位1不一定相同；单位1不同，分数表示的具体数量也可能不同。**\\n\\n这句话非常适合作为本课总结中的提升语。\\n\\n---\\n\\n### 三、建议学生形成的总结表达可以让学生自己说，再由教师板书或齐读，帮助内化：\\n\\n####版本一：基础版> 分数表示把一个整体平均分成几份，取其中的一份或几份。\\n\\n####版本二：提升版> 分数的意义是：把单位1平均分成若干份，表示这样的一份或几份的数。\\n\\n####版本三：辨析版>说分数时，要先看单位1是谁；单位1不同，分数表示的具体意义可能不同。\\n\\n---\\n\\n### 四、课堂总结的互动形式建议为了符合“启发互动”风格，建议不要由教师单向讲完，而是采用以下方式：\\n\\n####1. “我来当小老师”\\n请1—2名学生用自己的话解释：\\n- 什么是分数？\\n- 什么是单位1？\\n- 为什么“单位1”很重要？\\n\\n这样能检验学生是否真正理解，而不是机械重复。\\n\\n####2. “一句话判断”\\n教师说句子，学生判断对错并说明理由：\\n\\n- 分数一定表示把一个物体平均分。- “单位1”只能是一个东西。-只要平均分了，就可以用分数表示。-说分数意义时，要先确定整体。\\n\\n这类总结活动能有效暴露“单位1”混淆问题。\\n\\n####3. “看图说分数意义”\\n出示一个图形整体、一个物体集合，让学生分别说：\\n- 单位1是什么？\\n- 平均分成了几份？\\n-取了几份？\\n-这个分数表示什么？\\n\\n这能把“图—意—语言”三者统一起来。\\n\\n---\\n\\n### 五、板书式总结建议课堂最后可以形成简洁板书：\\n\\n**分数的意义**\\n1.先确定 **单位1（一个整体）**\\n2. 把单位1 **平均分**\\n3.取其中的 **1份或几份**\\n4. 用分数表示可补充一句重点提醒：\\n\\n> **单位1可以是一个物体，也可以是一些物体组成的整体。**\\n\\n---\\n\\n### 六、结尾提升建议教师结尾可以这样收束：\\n\\n> 今天我们认识了分数的意义，知道了分数不是凭空产生的，而是从“把一个整体平均分”中得到的。>以后看到分数时，我们不能只看数字，还要先想一想：**谁是单位1？平均分成了几份？表示其中的几份？**>这样我们才能真正读懂分数、用好分数。\\n\\n---\\n\\n## 七、课后延伸建议为巩固“单位1”理解，可布置一个小任务：\\n\\n###生活中的分数表达请学生回家找2个分数实例，并说清楚：\\n1. 单位1是什么；\\n2. 平均分成了几份；\\n3. 表示其中几份；\\n4.这个分数表示什么。\\n\\n例如：\\n- 一个西瓜切成8块，吃了3块，是 **3/8**；\\n- 一盒12支铅笔，平均分成3份，其中1份是这盒铅笔的 **1/3**。\\n\\n---\\n\\n如果你愿意，我还可以继续帮你整理成：\\n1. **适合教师现场使用的1分钟课堂总结稿**2. **本课板书设计**3. **课后反思建议**\"]}',
        'zsx', '2026-05-28 15:47:10');
INSERT INTO `ai_edu_lesson_record`
VALUES (17, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:49:17\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是针对这节《分数的意义》课的**课堂总结建议**，结合“启发互动”的教学风格，并聚焦学生对“单位1”容易混淆这一难点来设计。\\n\\n---\\n\\n## 一、课堂总结的核心目标课堂总结不只是“回顾知识”，更要帮助学生把零散认识提升为清晰结构。针对本课，建议总结时重点达成以下三点：\\n\\n1. **明确分数的本质**\\n - 分数表示把**一个整体**平均分成若干份，取其中的一份或几份。\\n\\n2. **突出“单位1”意识**\\n - 学生要知道：分数前提中的“一个整体”可以是 -1个物体 - 一些物体 - 一个图形 - 一个数量整体 -这个“整体”就是“单位1”。\\n\\n3. **形成规范表达**\\n - 能用完整语言说出：\\n - “把（单位1）平均分成（几）份，表示这样的（几）份，就是（几分之几）。”\\n\\n---\\n\\n## 二、课堂总结建议的组织方式建议采用“**回顾—辨析—提升**”三步式总结，既符合启发互动风格，也能帮助学生突破难点。\\n\\n---\\n\\n###1. 回顾：今天我们学会了什么？\\n\\n教师可通过提问引导学生自己说出本课关键内容：\\n\\n- 今天我们研究的“分数”是怎么产生的？\\n- 分数一定和什么样的“分”有关系？\\n-说分数时，首先要找到什么？\\n\\n可板书或口头归纳为：\\n\\n> 分数是把**一个整体平均分**后得到的。>说分数时，要先看把谁看作**单位1**。\\n\\n这样的总结语言简洁、聚焦，便于学生记忆。\\n\\n---\\n\\n###2. 辨析：为什么同样是“1/2”，表示的东西可能不一样？\\n\\n这是本课最关键的总结环节，建议重点强化。\\n\\n教师可以出示几个典型对象：\\n\\n- 半个苹果- 一张纸的1/2-6个苹果中的1/2- 一条线段的1/2引导学生比较：\\n\\n- 它们都能用“1/2”表示，为什么实际大小可能不同？\\n- 问题不在分数本身，而在什么不同？\\n\\n最后引导学生得出：\\n\\n> 虽然都是“1/2”，但因为**单位1不同**，所以表示的具体数量或大小可能不同。\\n\\n这一步非常重要，能有效纠正学生把“分数只看数字，不看整体”的常见误区。\\n\\n---\\n\\n###3. 提升：怎样准确表达一个分数的意义？\\n\\n建议让学生用统一句式进行表达训练：\\n\\n> 把（一个整体）平均分成（ ）份，表示这样的（ ）份，就是（）。\\n\\n例如：\\n\\n- 把一张长方形纸平均分成4份，表示这样的1份，就是1/4。\\n- 把8个苹果看作一个整体，平均分成4份，表示这样的3份，就是3/4。\\n\\n通过这样的总结，学生不仅“知道”，还能够“说清楚”。\\n\\n---\\n\\n## 三、适合本课的课堂总结话术示例教师可在课末用较有引导性的语言进行总结：\\n\\n> 今天我们一起认识了分数的意义。> 我们发现，分数不是随便分一分就有的，而是要把**一个整体平均分**。>这个整体有时是一个物体，有时是一些物体，有时是一个图形，我们都可以把它看作**单位1**。> 在表示分数时，先要想清楚“把谁看作单位1”，再看平均分成了几份，取了这样的几份。> 所以，理解分数，最重要的两个词就是：**整体**和**平均分**。\\n\\n这段总结既点明重点，又能帮助学生形成完整认知框架。\\n\\n---\\n\\n## 四、建议加入的“总结性追问”\\n\\n为了体现启发互动风格，课堂总结时不要直接“教师包办”，可以设计几个有层次的问题：\\n\\n### 基础追问- 什么是分数？\\n- 分数为什么一定要“平均分”？\\n\\n###关键追问- “单位1”一定是一个东西吗？\\n- 为什么一堆物体也可以看作“1”？\\n\\n### 提升追问- 同样是1/3，为什么表示的数量可能不同？\\n-看到一个分数时，你第一步应该想什么？\\n\\n这些问题能帮助学生从“会看”走向“会想”。\\n\\n---\\n\\n## 五、板书式总结建议课末板书可整理成简明结构：\\n\\n**分数的意义**\\n\\n1. 一个整体 —— 单位12. 平均分成若干份3. 表示其中的一份或几份**表达方法：**把（单位1）平均分成（几）份，表示这样的（几）份，就是（几分之几）。\\n\\n这样的板书总结有助于学生形成清晰的知识框架。\\n\\n---\\n\\n## 六、针对易错点的总结提醒课末一定要专门提醒学生以下几点：\\n\\n1. **不是“分了”就是分数，要“平均分”才行。**\\n2. **分数表示时，先找单位1。**\\n3. **单位1不同，同一个分数表示的具体数量可能不同。**\\n4. **“几分之几”不仅要看分子分母，还要结合整体来理解。**\\n\\n这类提醒能有效防止学生课后练习中出现机械套用。\\n\\n---\\n\\n## 七、结尾建议：用一句话收束全课可以用一句简洁有力的话结束：\\n\\n> 分数，表示的是“一个整体被平均分后的一部分或几部分”。\\n\\n或者更强调难点：\\n\\n> 学分数，先找“整体”；说分数，必须“平均分”。\\n\\n这样的结尾朗朗上口，便于学生记忆。\\n\\n---\\n\\n如果你愿意，我还可以进一步为你补充：\\n1. **这节课的“课堂总结”完整教师话术稿**2. **适合本课的板书设计**3. **课后作业与总结呼应的练习设计**\"]}',
        'zsx', '2026-05-28 15:49:18');
INSERT INTO `ai_edu_lesson_record`
VALUES (18, 1, '三年级', '数学', '分数的意义', 40, '启发互动',
        '学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。',
        '{\"recordId\":null,\"grade\":\"三年级\",\"subject\":\"数学\",\"lessonTitle\":\"分数的意义\",\"duration\":40,\"style\":\"启发互动\",\"focusText\":\"学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生建立“一个整体被平均分”的思维模型，并能在情境中表达分数意义。\",\"createdAt\":\"2026-05-28 15:52:39\",\"title\":\"数学《分数的意义》\",\"objectives\":[\"理解并能够口头解释\\\"分数的意义\\\"的核心概念。\",\"能够结合课堂情境完成练习，形成\\\"观察-分析-表达\\\"学习路径。\",\"在启发互动课堂中提升合作沟通与问题解决能力。\"],\"keyPoints\":[\"教学重点：分数的意义概念建构\",\"教学难点：知识迁移与表达应用\",\"学情提示：学生已掌握平均分概念，但在“单位1”理解上容易混淆。本节课重点是帮助学生\"],\"process\":[{\"stage\":\"导入激趣\",\"minutes\":5,\"detail\":\"通过真实案例引入\\\"分数的意义\\\"，设置问题激发思考。\"},{\"stage\":\"新知建构\",\"minutes\":13,\"detail\":\"教师示范与学生操作结合，逐步抽象核心概念并形成板书。\"},{\"stage\":\"分层练习\",\"minutes\":13,\"detail\":\"基础题巩固概念，提升题强调迁移，针对共性错误集中讲评。\"},{\"stage\":\"课堂总结\",\"minutes\":9,\"detail\":\"学生复述收获，教师梳理结构并布置延伸任务。\"}],\"homework\":[\"完成课后基础练习并标注疑惑点。\",\"任选一个生活场景，说明\\\"分数的意义\\\"的应用方式。\",\"预习下节课内容并准备1~2个问题。\",\"以下是适合这节课的**课堂总结建议**，突出“启发互动”风格，并紧扣学生对“单位1”易混淆这一难点。\\n\\n---\\n\\n##课堂总结目标通过总结，帮助学生进一步明确：\\n\\n1. **分数表示什么**：把**一个整体**平均分成若干份，表示其中的一份或几份。2. **什么是“单位1”**：这个“整体”可以是一个物体、一些物体，也可以是一个图形、一个数量。3. **分数意义的关键条件**： - 必须是**一个整体** - 必须**平均分** - 分数表示这样的**几份**\\n\\n---\\n\\n## 一、课堂总结可采用的教师引导语###1.先回顾“今天我们学了什么”\\n可以用提问式总结：\\n\\n- 今天我们认识分数时，最重要的是先找到什么？ **——先找到“一个整体”，也就是单位1。**\\n- 有了整体之后，还要怎样？ **——把它平均分。**\\n- 分数中的分母和分子分别表示什么？ **——分母表示平均分成几份，分子表示取了这样的几份。**\\n\\n这样总结，能把本节课的知识链条梳理清楚。\\n\\n---\\n\\n###2. 聚焦难点“单位1”\\n建议教师专门用一句话强化：\\n\\n> **分数不是孤立产生的，必须先看“把谁平均分”，这个“谁”就是单位1。**\\n\\n再通过对比帮助学生辨析：\\n\\n-1个月饼平均分给4人，每人得到这个月饼的 **1/4**-4个月饼看作一个整体，平均分给4人，每人得到这4个月饼整体的 **1/4**\\n\\n引导学生发现：\\n\\n> **虽然都出现了1/4，但单位1不同，表示的实际数量可能不同。**\\n\\n这句话非常适合作为本课总结中的提升点。\\n\\n---\\n\\n## 二、建议用“学生说一说”完成总结课堂总结不要只由教师讲完，可以设计学生表达：\\n\\n###句式支架让学生用下面句式说一说：\\n\\n- “把（ ）看作一个整体，平均分成（ ）份，表示这样的（ ）份，就是（ ）。”\\n- “在分数（ ）中，分母表示（），分子表示（ ）。”\\n- “我知道了，分数前要先确定（ ）。”\\n\\n### 示例- 把6个苹果看作一个整体，平均分成3份，其中1份是 **1/3**。- 把一张长方形纸看作一个整体，平均分成4份，涂其中3份，就是 **3/4**。- 我知道了，分数前要先确定**单位1**。\\n\\n这样既能检查理解，也能落实“在情境中表达分数意义”的目标。\\n\\n---\\n\\n## 三、课堂总结板书建议总结时板书尽量简洁、结构化，可形成如下框架：\\n\\n**分数的意义**\\n\\n一个整体 → 平均分 → 若干份 → 表示其中的一份或几份**单位1**：一个物体、一些物体、一个图形、一个数量**分数各部分表示：**\\n- 分母：平均分成几份- 分子：表示这样的几份**关键词：**\\n整体、平均分、单位1、几份这样的板书有利于学生形成稳定的认知结构。\\n\\n---\\n\\n## 四、课堂总结中的易错提醒建议在总结末尾专门提醒学生：\\n\\n### 易错点1：没找准单位1如看到“1/3”就只想到“3份中的1份”，却不知道“是谁被分成3份”。\\n\\n### 易错点2：不是平均分如果分得不一样多，就**不能**用分数表示其中的一份或几份。\\n\\n### 易错点3：同一个分数，意义可能不同因为单位1不同，分数表示的具体数量也可能不同。\\n\\n可用一句简洁的话收束：\\n\\n> **看分数，先看整体；说分数，要说清“把谁平均分”。**\\n\\n---\\n\\n## 五、适合本课的结课语可以选择较有启发性的结课表达：\\n\\n###版本一：简洁型> 今天我们知道了，分数是从“平均分”中产生的，但更重要的是先找到“一个整体”，也就是单位1。以后看到分数，我们不能只看几分之几，还要想：这是把谁平均分了。\\n\\n###版本二：互动型> 同学们，今天我们学分数，不只是会读、会写，更重要的是学会问自己三个问题：> **把谁看作整体？是不是平均分？表示这样的几份？**> 能回答这三个问题，你就真正理解了分数的意义。\\n\\n###版本三：提升型> 分数不仅能表示一个物体的一部分，也能表示一些物体、一个图形、一个数量中的几份。只要先确定单位1，再看平均分，分数的意义就清楚了。\\n\\n---\\n\\n## 六、课后延伸建议为了巩固“单位1”，可在总结后布置一个小任务：\\n\\n> 请你在生活中找一个分数，说清楚：>1. 把什么看作单位1；>2. 平均分成了几份；>3. 表示其中的几份。\\n\\n例如：\\n- 一块蛋糕切成8块，吃了3块，是 **3/8**；\\n-12支铅笔平均分成4份，其中1份是这12支铅笔的 **1/4**。\\n\\n---\\n\\n如果你愿意，我还可以继续帮你整理成：\\n1. **一段可直接在课末使用的课堂总结稿**2. **适合板书的总结设计**3. **听课评课角度的“课堂总结评价意见”**\"]}',
        'zsx', '2026-05-28 15:52:40');

-- ----------------------------
-- Table structure for ai_edu_notification
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_notification`;
CREATE TABLE `ai_edu_notification`
(
    `notification_id` bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `class_id`        bigint                                                        NOT NULL COMMENT '目标班级ID',
    `teacher_user_id` bigint                                                        NOT NULL COMMENT '发布教师ID',
    `title`           varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知标题',
    `content`         text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知内容',
    `priority`        varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'NORMAL' COMMENT '优先级(HIGH/NORMAL/LOW)',
    `status`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'DRAFT' COMMENT '状态(DRAFT/PUBLISHED/ARCHIVED)',
    `publish_at`      datetime NULL DEFAULT NULL COMMENT '发布时间',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`notification_id`) USING BTREE,
    INDEX             `idx_class`(`class_id` ASC) USING BTREE,
    INDEX             `idx_teacher`(`teacher_user_id` ASC) USING BTREE,
    INDEX             `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ai_edu_notification_read
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_notification_read`;
CREATE TABLE `ai_edu_notification_read`
(
    `notification_id` bigint   NOT NULL COMMENT '通知ID',
    `user_id`         bigint   NOT NULL COMMENT '阅读用户ID',
    `read_at`         datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    PRIMARY KEY (`notification_id`, `user_id`) USING BTREE,
    INDEX             `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知已读记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_notification
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_order
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_order`;
CREATE TABLE `ai_edu_order`
(
    `order_id`             bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号',
    `user_id`              bigint                                                       NOT NULL COMMENT '用户ID',
    `plan_id`              bigint NULL DEFAULT NULL COMMENT '套餐ID',
    `plan_code`            varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '套餐编码',
    `plan_name`            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '套餐名称',
    `item_type`            varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'MEMBERSHIP' COMMENT '商品类型(MEMBERSHIP/LESSON_PACKAGE)',
    `package_id`           bigint NULL DEFAULT NULL COMMENT '课时包ID',
    `class_id`             bigint NULL DEFAULT NULL COMMENT '课时入账班级ID',
    `student_user_id`      bigint NULL DEFAULT NULL COMMENT '课时归属学生ID',
    `lesson_count`         int NOT NULL DEFAULT 0 COMMENT '购买课时数',
    `amount`               decimal(10, 2) NULL DEFAULT 0.00 COMMENT '订单金额',
    `order_status`         varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'CREATED' COMMENT '订单状态',
    `pay_status`           varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'UNPAID' COMMENT '支付状态',
    `pay_channel`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'MOCK' COMMENT '支付渠道',
    `channel_trade_no`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '渠道流水号',
    `source_scene`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '来源场景',
    `return_path`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '支付后返回路径',
    `snapshot_json`        longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '订单快照JSON',
    `paid_time`            datetime NULL DEFAULT NULL COMMENT '支付时间',
    `effective_start_time` datetime NULL DEFAULT NULL COMMENT '生效开始时间',
    `effective_end_time`   datetime NULL DEFAULT NULL COMMENT '生效结束时间',
    `create_by`            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`          datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`          datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`order_id`) USING BTREE,
    UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
    INDEX                  `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX                  `idx_user_status`(`user_id` ASC, `order_status` ASC, `pay_status` ASC) USING BTREE,
    INDEX                  `idx_order_user_status`(`user_id` ASC, `pay_status` ASC, `order_status` ASC) USING BTREE,
    INDEX                  `idx_order_user_paid_time`(`user_id` ASC, `paid_time` ASC) USING BTREE,
    INDEX                  `idx_status_create`(`order_status` ASC, `pay_status` ASC, `create_time` ASC) USING BTREE,
    INDEX                  `idx_item_type`(`item_type` ASC, `pay_status` ASC, `order_status` ASC) USING BTREE,
    INDEX                  `idx_pay_status_time`(`pay_status` ASC, `paid_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI会员订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ai_edu_lesson_package
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_lesson_package`;
CREATE TABLE `ai_edu_lesson_package`
(
    `package_id`   bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '课时包ID',
    `package_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课时包名称',
    `lesson_count` int                                                          NOT NULL DEFAULT 0 COMMENT '包含课时数',
    `price_amount` decimal(10, 2)                                               NOT NULL DEFAULT 0.00 COMMENT '售价',
    `description`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '说明',
    `status`       char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci     NULL DEFAULT '0' COMMENT '状态（0上架 1下架）',
    `sort_no`      int                                                          NULL DEFAULT 0 COMMENT '排序（升序）',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime                                                     NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`  datetime                                                     NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`package_id`) USING BTREE,
    INDEX          `idx_status_sort`(`status` ASC, `sort_no` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI课时包' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_lesson_package
-- ----------------------------
INSERT INTO `ai_edu_lesson_package`
VALUES (1, '体验课时包（10课时）', 10, 399.00, '适合先体验的学生，10 课时按班消课', '0', 1, 'admin', now(), 'admin', now());
INSERT INTO `ai_edu_lesson_package`
VALUES (2, '标准课时包（30课时）', 30, 999.00, '常规班课推荐，30 课时按班消课', '0', 2, 'admin', now(), 'admin', now());
INSERT INTO `ai_edu_lesson_package`
VALUES (3, '冲刺课时包（60课时）', 60, 1799.00, '长期学习更划算，60 课时按班消课', '0', 3, 'admin', now(), 'admin', now());

-- ----------------------------
-- Records of ai_edu_order
-- ----------------------------
INSERT INTO `ai_edu_order`
VALUES (1, 'AIE202607281156540001', 1, 2, 'PRO', '专业会员', 30.00, 'CREATED', 'UNPAID', 'MOCK', NULL, 'member',
        '/ai-edu/member',
        '{\"planId\":2,\"planCode\":\"PRO\",\"name\":\"专业会员\",\"sub\":\"适合课堂高频使用与导出\",\"price\":\"¥30\",\"priceAmount\":30.00,\"unit\":\"/月\",\"billingCycle\":\"MONTH\",\"color\":\"#2563eb\",\"popular\":true,\"current\":false,\"ctaText\":\"立即开通\",\"features\":[\"AI出题次数 100\",\"AI备课次数 60\",\"作文批改次数 80\",\"题目导出\",\"作文导出\"],\"rights\":[\"AI出题次数 100\",\"AI备课次数 60\",\"作文批改次数 80\",\"题目导出\",\"作文导出\"]}',
        NULL, NULL, NULL, 'zsx', '2026-07-28 11:56:54', 'zsx', '2026-07-28 11:56:54');

-- ----------------------------
-- Table structure for ai_edu_parent_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_parent_message`;
CREATE TABLE `ai_edu_parent_message`
(
    `message_id`  bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `class_id`    bigint NOT NULL COMMENT '班级ID',
    `sender_id`   bigint NOT NULL COMMENT '发送者ID',
    `receiver_id` bigint NOT NULL COMMENT '接收者ID',
    `content`     text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
    `msg_type`    varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'TEXT' COMMENT '消息类型(TEXT/IMAGE/FILE)',
    `is_read`     char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '是否已读(0否 1是)',
    `read_at`     datetime NULL DEFAULT NULL COMMENT '读取时间',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime NULL DEFAULT NULL,
    PRIMARY KEY (`message_id`) USING BTREE,
    INDEX         `idx_sender_receiver`(`sender_id` ASC, `receiver_id` ASC) USING BTREE,
    INDEX         `idx_class`(`class_id` ASC) USING BTREE,
    INDEX         `idx_receiver_unread`(`receiver_id` ASC, `is_read` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '家长消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_parent_message
-- ----------------------------
INSERT INTO `ai_edu_parent_message`
VALUES (1, 1, 1, 111111, '7y867', 'TEXT', '0', NULL, NULL, NULL);
INSERT INTO `ai_edu_parent_message`
VALUES (2, 1, 1, 111111, '766', 'TEXT', '0', NULL, NULL, NULL);
INSERT INTO `ai_edu_parent_message`
VALUES (3, 1, 1, 111111, '567', 'TEXT', '0', NULL, NULL, NULL);
INSERT INTO `ai_edu_parent_message`
VALUES (4, 1, 1, 111111, 'try', 'TEXT', '0', NULL, NULL, NULL);
INSERT INTO `ai_edu_parent_message`
VALUES (5, 1, 1, 1001, '1121231', 'TEXT', '0', NULL, NULL, NULL);

-- ----------------------------
-- Table structure for ai_edu_parent_student
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_parent_student`;
CREATE TABLE `ai_edu_parent_student`
(
    `id`              bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_user_id`  bigint NOT NULL COMMENT '家长用户ID',
    `student_user_id` bigint NOT NULL COMMENT '学生用户ID',
    `relation`        varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '关系(父亲/母亲/其他)',
    `status`          tinyint NOT NULL DEFAULT 1 COMMENT '绑定状态：0待确认 1已生效 2已拒绝',
    `apply_user_id`   bigint NULL COMMENT '发起申请人（家长自行申请时为其本人）',
    `confirm_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '确认/拒绝人账号',
    `confirm_time`    datetime NULL DEFAULT NULL COMMENT '确认/拒绝时间',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_parent_student`(`parent_user_id` ASC, `student_user_id` ASC) USING BTREE,
    INDEX             `idx_parent`(`parent_user_id` ASC) USING BTREE,
    INDEX             `idx_student`(`student_user_id` ASC) USING BTREE,
    INDEX             `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '家长学生关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_parent_student
-- ----------------------------
INSERT INTO `ai_edu_parent_student`
VALUES (2, 1001, 100, '外公', 1, 1001, 'admin', '2025-09-01 00:00:00', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for ai_edu_payment_record
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_payment_record`;
CREATE TABLE `ai_edu_payment_record`
(
    `payment_id`    bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '支付记录ID',
    `order_id`      bigint                                                       NOT NULL COMMENT '订单ID',
    `order_no`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号',
    `user_id`       bigint                                                       NOT NULL COMMENT '用户ID',
    `channel_code`  varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'MOCK' COMMENT '支付渠道编码',
    `trade_no`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '支付流水号',
    `pay_amount`    decimal(10, 2) NULL DEFAULT 0.00 COMMENT '支付金额',
    `pay_status`    varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'UNPAID' COMMENT '支付状态',
    `callback_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '回调内容JSON',
    `paid_time`     datetime NULL DEFAULT NULL COMMENT '支付时间',
    `create_by`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`   datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`   datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`payment_id`) USING BTREE,
    UNIQUE INDEX `uk_pay_record_channel_trade`(`order_no` ASC, `channel_code` ASC, `trade_no` ASC) USING BTREE,
    INDEX           `idx_order_id`(`order_id` ASC) USING BTREE,
    INDEX           `idx_user_paid_time`(`user_id` ASC, `paid_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI支付记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_payment_record
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_plan
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_plan`;
CREATE TABLE `ai_edu_plan`
(
    `plan_id`        bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
    `plan_code`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '套餐编码',
    `plan_name`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '套餐名称',
    `plan_level`     int NULL DEFAULT 1 COMMENT '套餐等级',
    `price_amount`   decimal(10, 2) NULL DEFAULT 0.00 COMMENT '套餐价格',
    `price_unit`     varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'MONTH' COMMENT '计费周期',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `is_recommended` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '是否推荐（0否 1是）',
    `display_order`  int NULL DEFAULT 1 COMMENT '展示顺序',
    `theme_color`    varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '主题色',
    `sub_title`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '副标题',
    `description`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '套餐说明',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`plan_id`) USING BTREE,
    UNIQUE INDEX `uk_plan_code`(`plan_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI商业套餐表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_plan
-- ----------------------------
INSERT INTO `ai_edu_plan`
VALUES (1, 'FREE', '免费版', 1, 0.00, 'MONTH', '0', '0', 1, '#64748b', '适合轻量体验与初次试用', '基础体验套餐',
        'admin', '2026-06-01 13:50:23', 'zsx', '2026-06-16 13:53:31');
INSERT INTO `ai_edu_plan`
VALUES (2, 'PRO', '专业会员', 2, 30.00, 'MONTH', '0', '1', 2, '#2563eb', '适合课堂高频使用与导出', 'P0 主推商业化套餐',
        'admin', '2026-06-01 13:50:23', 'zsx', '2026-06-16 13:32:10');
INSERT INTO `ai_edu_plan`
VALUES (3, 'ADVANCED', '高级会员', 3, 69.00, 'MONTH', '0', '0', 3, '#0f766e', '适合教研协同与高配额场景',
        '高频教学与组织使用套餐', 'admin', '2026-06-01 13:50:23', '', NULL);

-- ----------------------------
-- Table structure for ai_edu_plan_right
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_plan_right`;
CREATE TABLE `ai_edu_plan_right`
(
    `right_id`      bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '权益ID',
    `plan_id`       bigint                                                       NOT NULL COMMENT '套餐ID',
    `right_code`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权益编码',
    `right_value`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '权益值',
    `right_type`    varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'NUMBER' COMMENT '权益类型',
    `display_name`  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '展示名称',
    `display_group` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'core' COMMENT '展示分组',
    `display_order` int NULL DEFAULT 1 COMMENT '展示顺序',
    PRIMARY KEY (`right_id`) USING BTREE,
    INDEX           `idx_plan_id`(`plan_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI套餐权益表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_plan_right
-- ----------------------------
INSERT INTO `ai_edu_plan_right`
VALUES (1, 1, 'QUESTION_MONTHLY_QUOTA', '5', 'NUMBER', 'AI出题次数', 'core', 1);
INSERT INTO `ai_edu_plan_right`
VALUES (2, 1, 'LESSON_MONTHLY_QUOTA', '3', 'NUMBER', 'AI备课次数', 'core', 2);
INSERT INTO `ai_edu_plan_right`
VALUES (3, 1, 'ESSAY_MONTHLY_QUOTA', '3', 'NUMBER', '作文批改次数', 'core', 3);
INSERT INTO `ai_edu_plan_right`
VALUES (4, 1, 'EXPORT_QUESTION', 'false', 'BOOLEAN', '题目导出', 'premium', 4);
INSERT INTO `ai_edu_plan_right`
VALUES (5, 1, 'EXPORT_ESSAY', 'false', 'BOOLEAN', '作文导出', 'premium', 5);
INSERT INTO `ai_edu_plan_right`
VALUES (6, 2, 'QUESTION_MONTHLY_QUOTA', '100', 'NUMBER', 'AI出题次数', 'core', 1);
INSERT INTO `ai_edu_plan_right`
VALUES (7, 2, 'LESSON_MONTHLY_QUOTA', '60', 'NUMBER', 'AI备课次数', 'core', 2);
INSERT INTO `ai_edu_plan_right`
VALUES (8, 2, 'ESSAY_MONTHLY_QUOTA', '80', 'NUMBER', '作文批改次数', 'core', 3);
INSERT INTO `ai_edu_plan_right`
VALUES (9, 2, 'EXPORT_QUESTION', 'true', 'BOOLEAN', '题目导出', 'premium', 4);
INSERT INTO `ai_edu_plan_right`
VALUES (10, 2, 'EXPORT_ESSAY', 'true', 'BOOLEAN', '作文导出', 'premium', 5);
INSERT INTO `ai_edu_plan_right`
VALUES (11, 3, 'QUESTION_MONTHLY_QUOTA', '999', 'NUMBER', 'AI出题次数', 'core', 1);
INSERT INTO `ai_edu_plan_right`
VALUES (12, 3, 'LESSON_MONTHLY_QUOTA', '999', 'NUMBER', 'AI备课次数', 'core', 2);
INSERT INTO `ai_edu_plan_right`
VALUES (13, 3, 'ESSAY_MONTHLY_QUOTA', '999', 'NUMBER', '作文批改次数', 'core', 3);
INSERT INTO `ai_edu_plan_right`
VALUES (14, 3, 'EXPORT_QUESTION', 'true', 'BOOLEAN', '题目导出', 'premium', 4);
INSERT INTO `ai_edu_plan_right`
VALUES (15, 3, 'EXPORT_ESSAY', 'true', 'BOOLEAN', '作文导出', 'premium', 5);

-- ----------------------------
-- Table structure for ai_edu_question_bank
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_question_bank`;
CREATE TABLE `ai_edu_question_bank`
(
    `bank_id`            bigint NOT NULL AUTO_INCREMENT COMMENT '题库ID',
    `user_id`            bigint NOT NULL COMMENT '用户ID',
    `question_record_id` bigint NOT NULL COMMENT '来源记录ID',
    `question_index`     int NULL DEFAULT 1 COMMENT '题目序号（从1开始）',
    `question_json`      longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '题目JSON',
    `create_by`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`        datetime NULL DEFAULT NULL COMMENT '创建时间',
    `knowledge_tags`     varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '知识点标签(逗号分隔)',
    PRIMARY KEY (`bank_id`) USING BTREE,
    INDEX                `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX                `idx_record_id`(`question_record_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI题库表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_question_bank
-- ----------------------------
INSERT INTO `ai_edu_question_bank`
VALUES (1, 1, 2, 1,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (2, 1, 2, 2,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (3, 1, 2, 3,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (4, 1, 2, 4,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (5, 1, 2, 5,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (6, 1, 2, 6,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (7, 1, 2, 7,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (8, 1, 2, 8,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (9, 1, 2, 9,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (10, 1, 2, 10,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}',
        'zsx', '2026-05-11 14:04:54', '');
INSERT INTO `ai_edu_question_bank`
VALUES (11, 1, 16, 1,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文段主要描写的时间是？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 夜晚\"],\"answer\":\"A\",\"analysis\":\"开头直接写“清晨”，点明时间。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (12, 1, 16, 2,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？这样写有什么好处？\",\"options\":[],\"answer\":\"把荷花比作穿着粉裙的小姑娘。这样写生动形象，突出荷花的颜色和姿态美。\",\"analysis\":\"抓住比喻句，说明表达效果。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (13, 1, 16, 3,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 做游戏\",\"B. 描绘景色\",\"C. 捉小鱼\",\"D. 背诵课文\"],\"answer\":\"B\",\"analysis\":\"文中写孩子们拿画板认真描绘景色。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (14, 1, 16, 4,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导大家重点观察了哪三方面？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状和水面倒影。\",\"analysis\":\"按原文并列信息作答即可。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (15, 1, 16, 5,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“轻轻摇曳”最能表现荷花怎样的状态？\",\"options\":[\"A. 静止不动\",\"B. 被雨打落\",\"C. 随风摆动\",\"D. 快速旋转\"],\"answer\":\"C\",\"analysis\":\"“摇曳”就是随风轻摆。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (16, 1, 16, 6,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"根据老师提醒，写景时为什么要用具体词语？\",\"options\":[],\"answer\":\"用具体词语能把看到的景物写清楚、写生动，让读者更容易感受到作者的真实感受。\",\"analysis\":\"联系“具体词语表达感受”作答。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (17, 1, 16, 7,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合文段的整体氛围？\",\"options\":[\"A. 紧张忙乱\",\"B. 宁静美好\",\"C. 悲伤沉重\",\"D. 惊险刺激\"],\"answer\":\"B\",\"analysis\":\"清晨、公园、荷花与写生体现宁静美好。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (18, 1, 16, 8,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请用一句话概括这段材料的主要内容。\",\"options\":[],\"answer\":\"清晨，老师带孩子们在公园池塘边观察荷花景色，并指导他们用具体词语表达感受。\",\"analysis\":\"概括时间、人物、事件即可。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (19, 1, 16, 9,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“认真地描绘”中的“认真”说明了孩子们什么态度？\",\"options\":[\"A. 马虎敷衍\",\"B. 专注用心\",\"C. 害怕紧张\",\"D. 无聊厌烦\"],\"answer\":\"B\",\"analysis\":\"“认真”体现专注、用心。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (20, 1, 16, 10,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"仿照文段，写一句描写景物并含有比喻的句子。\",\"options\":[],\"answer\":\"示例：湖边的柳条在风中摆动，像小姑娘的长辫子轻轻甩动。\",\"analysis\":\"句子要有景物和恰当比喻。\"}',
        'zsx', '2026-05-11 16:36:43', '');
INSERT INTO `ai_edu_question_bank`
VALUES (21, 1, 18, 1,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"第1题：下列哪一项最能概括短文的主要内容？\",\"options\":[\"A. 春天到了，景物和人们的活动都充满生机与快乐\",\"B. 小朋友们最喜欢在冬天放风筝\",\"C. 文章主要写了柳树在河边生长的过程\",\"D. 小燕子从北方飞到南方过冬\"],\"answer\":\"A\",\"analysis\":\"短文围绕“春天悄悄地来了”展开，写了小草、柳树、花朵、燕子和小朋友们的活动，最后表达“我爱春天”的感情，中心是春天充满生机、色彩和快乐。B、D与原文季节和迁徙方向不符，C只涉及局部内容，不能概括全文。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (22, 1, 18, 2,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文中把柳树的枝条比作什么？这样写有什么好处？\",\"options\":[],\"answer\":\"把柳树枝条比作小姑娘的长辫子。这样写更生动形象，突出柳枝柔美轻盈。\",\"analysis\":\"抓住比喻句，说明其表达效果即可。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (23, 1, 18, 3,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“粉的像霞，白的像雪”描写的是哪两种花？\",\"options\":[\"A. 荷花和菊花\",\"B. 桃花和杏花\",\"C. 梅花和兰花\",\"D. 桂花和梨花\"],\"answer\":\"B\",\"analysis\":\"原文明确写“桃花、杏花都开了”。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (24, 1, 18, 4,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"小燕子“叽叽喳喳地叫着”好像在说什么？这表达了什么情感？\",\"options\":[],\"answer\":\"好像在说“春天真美呀！”表达了对春天的喜爱和赞美之情。\",\"analysis\":\"结合原句，概括燕子对春天的感受。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (25, 1, 18, 5,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"小朋友们在春天做了哪些活动？\",\"options\":[\"A. 堆雪人、滑冰\",\"B. 奔跑、放风筝\",\"C. 游泳、捉鱼\",\"D. 采蘑菇、砍柴\"],\"answer\":\"B\",\"analysis\":\"文中写“在草地上快乐地奔跑、放风筝”。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (26, 1, 18, 6,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写出文中两处体现春天气息的景物描写。\",\"options\":[],\"answer\":\"示例：小草探出嫩绿脑袋；柳树抽出细细枝条；桃花杏花开放；小燕子飞回。\",\"analysis\":\"任写两处且符合原文即可。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (27, 1, 18, 7,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“春天悄悄地来了”中“悄悄地”最能说明春天怎样到来？\",\"options\":[\"A. 很突然很吵闹\",\"B. 不知不觉、轻轻地到来\",\"C. 非常缓慢且寒冷\",\"D. 伴随暴风雨到来\"],\"answer\":\"B\",\"analysis\":\"“悄悄地”强调轻柔、无声无息。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (28, 1, 18, 8,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文章最后一句连用两个“爱她的……”，有什么表达作用？\",\"options\":[],\"answer\":\"运用反复，增强语气，突出“我”对春天强烈而真挚的喜爱。\",\"analysis\":\"从修辞和情感两方面作答。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (29, 1, 18, 9,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最适合作为这篇短文的中心意思？\",\"options\":[\"A. 春天景美人欢，充满生机\",\"B. 冬天寒冷需要保暖\",\"C. 夏天适合吃水果\",\"D. 秋天是丰收季节\"],\"answer\":\"A\",\"analysis\":\"全文围绕春景和人们的快乐展开。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (30, 1, 18, 10,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合短文，说说你为什么喜欢春天。（不少于两点）\",\"options\":[],\"answer\":\"示例：我喜欢春天，因为花开草绿、空气清新；还能和伙伴奔跑放风筝，处处充满活力。\",\"analysis\":\"联系文本景物与活动，言之有理即可。\"}',
        'zsx', '2026-05-11 19:08:05', '');
INSERT INTO `ai_edu_question_bank`
VALUES (31, 1, 19, 1,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"一元二次方程的一般形式是（ ）。\",\"options\":[\"A. ax+b=0\",\"B. ax²+bx+c=0（a≠0）\",\"C. x²+b=0\",\"D. ax²+c=0（a=0）\"],\"answer\":\"B\",\"analysis\":\"一般形式含x²、x和常数项，且a不为0。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (32, 1, 19, 2,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"写出一元二次方程的求根公式，并说明Δ表示什么。\",\"options\":[],\"answer\":\"x=[-b±√(b²-4ac)]/(2a)；Δ=b²-4ac，叫判别式。\",\"analysis\":\"公式法核心是求根公式与判别式定义。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (33, 1, 19, 3,
        '{\"type\":\"判断题\",\"difficulty\":2,\"content\":\"当Δ>0时，一元二次方程有两个不相等的实数根。\",\"options\":[\"A. 正确\",\"B. 错误\"],\"answer\":\"A\",\"analysis\":\"判别式大于0对应两个不同实根。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (34, 1, 19, 4,
        '{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"对于方程ax²+bx+c=0，判别式Δ=______。\",\"options\":[],\"answer\":\"b²-4ac\",\"analysis\":\"判别式由系数a、b、c组成。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (35, 1, 19, 5,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"方程2x²-5x+1=0的判别式Δ等于（ ）。\",\"options\":[\"A. 17\",\"B. 15\",\"C. 25\",\"D. -17\"],\"answer\":\"A\",\"analysis\":\"Δ=(-5)²-4×2×1=25-8=17。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (36, 1, 19, 6,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"用公式法解方程x²-6x+9=0。\",\"options\":[],\"answer\":\"a=1,b=-6,c=9，Δ=36-36=0，x=[6±0]/2=3，所以x1=x2=3。\",\"analysis\":\"Δ=0时两根相等，均为3。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (37, 1, 19, 7,
        '{\"type\":\"判断题\",\"difficulty\":2,\"content\":\"当Δ<0时，方程在实数范围内没有根。\",\"options\":[\"A. 正确\",\"B. 错误\"],\"answer\":\"A\",\"analysis\":\"判别式小于0时无实数根。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (38, 1, 19, 8,
        '{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"已知方程x²+4x+4=0，则Δ=______，方程有______个实数根。\",\"options\":[],\"answer\":\"0，2个相等\",\"analysis\":\"Δ=4²-4×1×4=0，故两实根相等。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (39, 1, 19, 9,
        '{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一种方法最通用，能解所有一元二次方程？（ ）\",\"options\":[\"A. 直接开平方法\",\"B. 配方法\",\"C. 公式法\",\"D. 估算法\"],\"answer\":\"C\",\"analysis\":\"材料指出公式法最为通用。\"}',
        'zsx', '2026-05-11 19:23:15', '');
INSERT INTO `ai_edu_question_bank`
VALUES (40, 1, 19, 10,
        '{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"用公式法解2x²-5x+1=0，并写出两个根。\",\"options\":[],\"answer\":\"a=2,b=-5,c=1，Δ=17，x=[5±√17]/4，所以x1=(5+√17)/4，x2=(5-√17)/4。\",\"analysis\":\"先求Δ，再代入求根公式。\"}',
        'zsx', '2026-05-11 19:23:15', '');

-- ----------------------------
-- Table structure for ai_edu_question_record
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_question_record`;
CREATE TABLE `ai_edu_question_record`
(
    `record_id`      bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id`        bigint NOT NULL COMMENT '用户ID',
    `grade`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '年级',
    `subject`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '学科',
    `title`          varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '材料标题',
    `question_count` int NULL DEFAULT 0 COMMENT '题目数量',
    `difficulty`     tinyint NULL DEFAULT 2 COMMENT '难度等级',
    `types_json`     text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '题型JSON',
    `source_text`    mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '材料内容',
    `result_json`    longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '出题结果JSON',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`record_id`) USING BTREE,
    INDEX            `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX            `idx_grade_subject`(`grade` ASC, `subject` ASC) USING BTREE,
    INDEX            `idx_question_user_create`(`user_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI出题记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_question_record
-- ----------------------------
INSERT INTO `ai_edu_question_record`
VALUES (1, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:04:24', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (2, 1, '五年级', '数学', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:04:47', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (3, 1, '三年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:06:54', 'zsx', '2026-05-11 14:08:50');
INSERT INTO `ai_edu_question_record`
VALUES (4, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:13:10', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (5, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:13:35', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (6, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:17:06', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (7, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:22:09', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (8, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:22:22', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (9, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:28:01', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (10, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:34:33', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (11, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第1题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。；教学建议：先定位核心信息，再结合题型要求设置干扰项，答案需回扣材料原句。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第3题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第5题最准确的一项是：池塘边，孩子们拿着画板认真地描绘着眼前的景色\",\"options\":[\"A. 强调了\\\"池塘边，孩子们拿\\\"的主要特征\",\"B. 描述了与\\\"池塘边，孩子\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"池塘边，孩子们拿着画\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第7题最准确的一项是：清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\",\"options\":[\"A. 强调了\\\"清晨，公园里的荷\\\"的主要特征\",\"B. 描述了与\\\"清晨，公园里\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"A\",\"analysis\":\"题干关键词为\\\"清晨，公园里的荷花在\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"池塘边，孩子们拿着画板认真地描绘着眼前的景色\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"根据材料判断，第9题最准确的一项是：老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受\",\"options\":[\"A. 强调了\\\"老师引导大家观察\\\"的主要特征\",\"B. 描述了与\\\"老师引导大家\\\"无关的背景信息\",\"C. 说明作者完全否定文中观点\",\"D. 仅描述外在现象，缺少关键依据\"],\"answer\":\"C\",\"analysis\":\"题干关键词为\\\"老师引导大家观察花瓣\\\"，答案应与材料主旨保持一致。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合\\\"清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘\\\"，请简要说明作者是如何组织材料并表达感受的。\",\"options\":null,\"answer\":\"可从内容层次、表达手法与情感变化三个方面回答。\",\"analysis\":\"简答题建议采用\\\"观点+依据+结论\\\"结构，保证条理清晰。\"}]',
        'zsx', '2026-05-11 14:44:54', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (12, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\",\"填空题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？\",\"options\":[\"A. 小船\",\"B. 小姑娘\",\"C. 白云\",\"D. 小鸟\"],\"answer\":\"B\",\"analysis\":\"原文写“像一位位穿着粉裙的小姑娘”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导同学们观察了哪三方面内容？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状和水面倒影。\",\"analysis\":\"直接提取文中老师提醒观察的三点。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"清晨，公园里的荷花在微风中轻轻______。\",\"options\":[],\"answer\":\"摇曳\",\"analysis\":\"原句为“在微风中轻轻摇曳”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 放风筝\",\"B. 做游戏\",\"C. 描绘景色\",\"D. 捉小鱼\"],\"answer\":\"C\",\"analysis\":\"文中写孩子们拿着画板认真描绘景色。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请用一句话写出你对“荷花在微风中轻轻摇曳”的感受，要求有具体词语。\",\"options\":[],\"answer\":\"示例：荷花在风中轻轻摆动，姿态柔美，像在跳优雅的舞蹈。\",\"analysis\":\"考查具体词语表达感受，言之有理即可。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"老师提醒同学们要用______词语表达自己的感受。\",\"options\":[],\"answer\":\"具体\",\"analysis\":\"原文明确提出“要用具体词语表达”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合这段文字的时间和地点？\",\"options\":[\"A. 傍晚，教室里\",\"B. 清晨，公园里\",\"C. 中午，操场上\",\"D. 夜晚，街道旁\"],\"answer\":\"B\",\"analysis\":\"开头点明“清晨，公园里”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"这段文字主要描写了怎样的活动场景？\",\"options\":[],\"answer\":\"主要描写了老师带领孩子们在池塘边观察荷花并写生的场景。\",\"analysis\":\"概括人物、地点和主要活动即可。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"池塘边，孩子们拿着______认真地描绘着眼前的景色。\",\"options\":[],\"answer\":\"画板\",\"analysis\":\"原句中关键词是“拿着画板认真地描绘”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“像一位位穿着粉裙的小姑娘”运用了什么修辞手法？\",\"options\":[\"A. 比喻\",\"B. 夸张\",\"C. 排比\",\"D. 设问\"],\"answer\":\"A\",\"analysis\":\"把荷花比作小姑娘，属于比喻。\"}]',
        'zsx', '2026-05-11 16:24:20', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (13, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\",\"填空题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文段中把荷花比作什么？\",\"options\":[\"A. 小船\",\"B. 粉裙的小姑娘\",\"C. 白云\",\"D. 小鸟\"],\"answer\":\"B\",\"analysis\":\"原句“像一位位穿着粉裙的小姑娘”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导同学们主要观察了哪三方面内容？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状、水面倒影。\",\"analysis\":\"直接提取文段中的并列信息即可。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"清晨，公园里的荷花在微风中轻轻______。\",\"options\":[],\"answer\":\"摇曳\",\"analysis\":\"根据原文“轻轻摇曳”填写。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 放风筝\",\"B. 做游戏\",\"C. 拿着画板描绘景色\",\"D. 读课文\"],\"answer\":\"C\",\"analysis\":\"文段明确写到孩子们拿画板描绘景色。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"“认真地描绘”中的“认真”体现了孩子们怎样的学习态度？\",\"options\":[],\"answer\":\"体现了专注、细心、积极观察的学习态度。\",\"analysis\":\"结合“认真地”可概括其态度特点。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"老师提醒同学们要用______词语表达自己的感受。\",\"options\":[],\"answer\":\"具体\",\"analysis\":\"原文末句有“用具体词语表达”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合文段描写的时间和地点？\",\"options\":[\"A. 傍晚，校园操场\",\"B. 清晨，公园池塘边\",\"C. 中午，教室里\",\"D. 夜晚，街道旁\"],\"answer\":\"B\",\"analysis\":\"开头点明“清晨，公园里”，并写池塘边。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写出文段中一个比喻句，并说明把什么比作什么。\",\"options\":[],\"answer\":\"“荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。”把荷花比作穿粉裙的小姑娘。\",\"analysis\":\"抓住“像”字句判断比喻关系。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"池塘边，孩子们拿着______认真地描绘着眼前的景色。\",\"options\":[],\"answer\":\"画板\",\"analysis\":\"根据原句“拿着画板认真地描绘”作答。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"这段文字主要表达了怎样的课堂活动特点？\",\"options\":[\"A. 只背诵不观察\",\"B. 观察细致并学会准确表达\",\"C. 只做实验不记录\",\"D. 只听讲不实践\"],\"answer\":\"B\",\"analysis\":\"老师引导观察并强调具体词语表达。\"}]',
        'zsx', '2026-05-11 16:24:50', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (14, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\",\"填空题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文段中把荷花比作什么？\",\"options\":[\"A. 小鸟\",\"B. 小姑娘\",\"C. 小树\",\"D. 小船\"],\"answer\":\"B\",\"analysis\":\"原文“像一位位穿着粉裙的小姑娘”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导同学们主要观察了哪三方面内容？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状、水面倒影。\",\"analysis\":\"直接提取文段中老师提醒的观察点。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"清晨，公园里的荷花在微风中轻轻______。\",\"options\":[],\"answer\":\"摇曳\",\"analysis\":\"对应原句“在微风中轻轻摇曳”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 放风筝\",\"B. 做游戏\",\"C. 描绘景色\",\"D. 读课文\"],\"answer\":\"C\",\"analysis\":\"文中写“拿着画板认真地描绘景色”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写出文段中一个体现“认真”学习状态的细节。\",\"options\":[],\"answer\":\"孩子们拿着画板认真地描绘着眼前的景色。\",\"analysis\":\"抓住人物动作和神态词“认真地描绘”。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"老师提醒同学们要用______词语表达自己的感受。\",\"options\":[],\"answer\":\"具体\",\"analysis\":\"原文末句有明确提示。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“荷花在微风中轻轻摇曳”主要表现了景物的什么特点？\",\"options\":[\"A. 安静柔美\",\"B. 紧张激烈\",\"C. 寒冷萧瑟\",\"D. 杂乱无章\"],\"answer\":\"A\",\"analysis\":\"“微风、轻轻、摇曳”体现柔和美感。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合文段，说说为什么要用具体词语表达感受。\",\"options\":[],\"answer\":\"具体词语能让景物更清楚、生动，读者更容易感受到画面和情感。\",\"analysis\":\"联系写作表达效果作答即可。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"池塘边，孩子们拿着______认真地描绘着眼前的景色。\",\"options\":[],\"answer\":\"画板\",\"analysis\":\"原文有“拿着画板”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"这段文字主要描写的是哪个时间的公园景象？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 深夜\"],\"answer\":\"A\",\"analysis\":\"开头点明时间是“清晨”。\"}]',
        'zsx', '2026-05-11 16:25:10', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (15, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\",\"填空题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？\",\"options\":[\"A. 小鸟\",\"B. 小姑娘\",\"C. 老师\",\"D. 画板\"],\"answer\":\"B\",\"analysis\":\"句中“像一位位穿着粉裙的小姑娘”是比喻。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导同学们观察了哪三方面内容？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状和水面倒影。\",\"analysis\":\"直接提取材料中的并列信息即可。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"清晨，公园里的荷花在微风中轻轻______。\",\"options\":[],\"answer\":\"摇曳\",\"analysis\":\"根据原句“在微风中轻轻摇曳”填写。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 放风筝\",\"B. 做游戏\",\"C. 描绘景色\",\"D. 捉鱼\"],\"answer\":\"C\",\"analysis\":\"文中写“孩子们拿着画板认真地描绘景色”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请用一句话写出你从“荷花在微风中轻轻摇曳”感受到的画面。\",\"options\":[],\"answer\":\"示例：荷花随风轻摆，像在晨光里跳舞，画面很柔美。\",\"analysis\":\"围绕“轻轻摇曳”写出具体感受即可。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"老师提醒同学们要用______词语表达自己的感受。\",\"options\":[],\"answer\":\"具体\",\"analysis\":\"原文末句明确提出“用具体词语表达”。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合这段文字的时间和地点？\",\"options\":[\"A. 傍晚的教室\",\"B. 清晨的公园\",\"C. 中午的操场\",\"D. 夜晚的街道\"],\"answer\":\"B\",\"analysis\":\"开头点明“清晨，公园里”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"“认真地描绘”中的“认真”说明了孩子们怎样的学习态度？\",\"options\":[],\"answer\":\"说明孩子们观察细致、态度专注，学习很投入。\",\"analysis\":\"抓住“认真”体现的专注与用心。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"文中“像一位位穿着粉裙的小姑娘”运用了______修辞手法。\",\"options\":[],\"answer\":\"比喻\",\"analysis\":\"把荷花比作小姑娘，属于比喻。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"如果要把这段话写得更生动，最应该注意老师提醒的哪一点？\",\"options\":[\"A. 多用具体词语\",\"B. 少写景物\",\"C. 只写人物\",\"D. 不写感受\"],\"answer\":\"A\",\"analysis\":\"材料明确提醒“要用具体词语表达感受”。\"}]',
        'zsx', '2026-05-11 16:28:39', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (16, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文段主要描写的时间是？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 夜晚\"],\"answer\":\"A\",\"analysis\":\"开头直接写“清晨”，点明时间。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？这样写有什么好处？\",\"options\":[],\"answer\":\"把荷花比作穿着粉裙的小姑娘。这样写生动形象，突出荷花的颜色和姿态美。\",\"analysis\":\"抓住比喻句，说明表达效果。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 做游戏\",\"B. 描绘景色\",\"C. 捉小鱼\",\"D. 背诵课文\"],\"answer\":\"B\",\"analysis\":\"文中写孩子们拿画板认真描绘景色。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导大家重点观察了哪三方面？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状和水面倒影。\",\"analysis\":\"按原文并列信息作答即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“轻轻摇曳”最能表现荷花怎样的状态？\",\"options\":[\"A. 静止不动\",\"B. 被雨打落\",\"C. 随风摆动\",\"D. 快速旋转\"],\"answer\":\"C\",\"analysis\":\"“摇曳”就是随风轻摆。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"根据老师提醒，写景时为什么要用具体词语？\",\"options\":[],\"answer\":\"用具体词语能把看到的景物写清楚、写生动，让读者更容易感受到作者的真实感受。\",\"analysis\":\"联系“具体词语表达感受”作答。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合文段的整体氛围？\",\"options\":[\"A. 紧张忙乱\",\"B. 宁静美好\",\"C. 悲伤沉重\",\"D. 惊险刺激\"],\"answer\":\"B\",\"analysis\":\"清晨、公园、荷花与写生体现宁静美好。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请用一句话概括这段材料的主要内容。\",\"options\":[],\"answer\":\"清晨，老师带孩子们在公园池塘边观察荷花景色，并指导他们用具体词语表达感受。\",\"analysis\":\"概括时间、人物、事件即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“认真地描绘”中的“认真”说明了孩子们什么态度？\",\"options\":[\"A. 马虎敷衍\",\"B. 专注用心\",\"C. 害怕紧张\",\"D. 无聊厌烦\"],\"answer\":\"B\",\"analysis\":\"“认真”体现专注、用心。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"仿照文段，写一句描写景物并含有比喻的句子。\",\"options\":[],\"answer\":\"示例：湖边的柳条在风中摆动，像小姑娘的长辫子轻轻甩动。\",\"analysis\":\"句子要有景物和恰当比喻。\"}]',
        'zsx', '2026-05-11 16:36:22', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (17, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？\",\"options\":[\"A. 小姑娘\",\"B. 小鸟\",\"C. 小树\",\"D. 小船\"],\"answer\":\"A\",\"analysis\":\"原文写“像一位位穿着粉裙的小姑娘”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[],\"answer\":\"孩子们拿着画板，认真描绘眼前的景色。\",\"analysis\":\"直接提取材料中的动作描写即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"老师引导大家重点观察了哪三方面？\",\"options\":[\"A. 天空颜色、风向、鸟叫\",\"B. 花瓣颜色、叶片形状、水面倒影\",\"C. 花香浓淡、泥土湿度、鱼群数量\",\"D. 太阳高度、云朵形状、树干粗细\"],\"answer\":\"B\",\"analysis\":\"材料中明确列出这三项观察内容。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"“轻轻摇曳”写出了荷花怎样的状态？\",\"options\":[],\"answer\":\"写出了荷花在微风中柔美、轻盈地摆动。\",\"analysis\":\"结合“微风中”体会动态美。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合老师的表达要求？\",\"options\":[\"A. 荷花很好看\",\"B. 我很喜欢这里\",\"C. 粉色花瓣层层舒展，倒影在水面轻轻晃动\",\"D. 公园真不错\"],\"answer\":\"C\",\"analysis\":\"C使用了具体词语和细节描写。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写一句话描写水面倒影，要求用具体词语。\",\"options\":[],\"answer\":\"示例：碧绿的荷叶倒映在清亮的水面上，随着微波轻轻荡开。\",\"analysis\":\"抓住颜色、状态等具体词语。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"这段材料主要描写的时间是？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 深夜\"],\"answer\":\"A\",\"analysis\":\"开头直接点明“清晨”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"从材料看，老师希望同学们养成什么写作习惯？\",\"options\":[],\"answer\":\"先认真观察，再用具体、准确的词语表达感受。\",\"analysis\":\"由“引导观察”和“提醒表达”概括。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“认真地描绘”体现了孩子们怎样的态度？\",\"options\":[\"A. 马虎应付\",\"B. 专注用心\",\"C. 紧张害怕\",\"D. 无聊懒散\"],\"answer\":\"B\",\"analysis\":\"“认真”直接表现专注、用心。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请概括这段材料的主要内容。\",\"options\":[],\"answer\":\"清晨公园里，孩子们在老师指导下观察荷花景色并学习用具体词语表达感受。\",\"analysis\":\"概括时间、地点、人物和主要事件。\"}]',
        'zsx', '2026-05-11 16:37:19', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (18, 1, '五年级', '语文', '春天来了', 10, 2, '[\"选择题\",\"简答题\"]',
        '春天悄悄地来了。\n\n小草从泥土里探出了嫩绿的小脑袋，好奇地打量着这个世界。河边的柳树抽出了细细的枝条，微风吹过，像小姑娘的长辫子轻轻摆动。桃花、杏花都开了，粉的像霞，白的像雪，散发出淡淡的清香。\n\n小燕子从南方飞回来了，叽叽喳喳地叫着，好像在说：“春天真美呀！”小朋友们脱掉了厚厚的棉袄，在草地上快乐地奔跑、放风筝。\n\n我爱春天，爱她的生机勃勃，爱她的五彩缤纷！',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"第1题：下列哪一项最能概括短文的主要内容？\",\"options\":[\"A. 春天到了，景物和人们的活动都充满生机与快乐\",\"B. 小朋友们最喜欢在冬天放风筝\",\"C. 文章主要写了柳树在河边生长的过程\",\"D. 小燕子从北方飞到南方过冬\"],\"answer\":\"A\",\"analysis\":\"短文围绕“春天悄悄地来了”展开，写了小草、柳树、花朵、燕子和小朋友们的活动，最后表达“我爱春天”的感情，中心是春天充满生机、色彩和快乐。B、D与原文季节和迁徙方向不符，C只涉及局部内容，不能概括全文。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文中把柳树的枝条比作什么？这样写有什么好处？\",\"options\":[],\"answer\":\"把柳树枝条比作小姑娘的长辫子。这样写更生动形象，突出柳枝柔美轻盈。\",\"analysis\":\"抓住比喻句，说明其表达效果即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“粉的像霞，白的像雪”描写的是哪两种花？\",\"options\":[\"A. 荷花和菊花\",\"B. 桃花和杏花\",\"C. 梅花和兰花\",\"D. 桂花和梨花\"],\"answer\":\"B\",\"analysis\":\"原文明确写“桃花、杏花都开了”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"小燕子“叽叽喳喳地叫着”好像在说什么？这表达了什么情感？\",\"options\":[],\"answer\":\"好像在说“春天真美呀！”表达了对春天的喜爱和赞美之情。\",\"analysis\":\"结合原句，概括燕子对春天的感受。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"小朋友们在春天做了哪些活动？\",\"options\":[\"A. 堆雪人、滑冰\",\"B. 奔跑、放风筝\",\"C. 游泳、捉鱼\",\"D. 采蘑菇、砍柴\"],\"answer\":\"B\",\"analysis\":\"文中写“在草地上快乐地奔跑、放风筝”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写出文中两处体现春天气息的景物描写。\",\"options\":[],\"answer\":\"示例：小草探出嫩绿脑袋；柳树抽出细细枝条；桃花杏花开放；小燕子飞回。\",\"analysis\":\"任写两处且符合原文即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“春天悄悄地来了”中“悄悄地”最能说明春天怎样到来？\",\"options\":[\"A. 很突然很吵闹\",\"B. 不知不觉、轻轻地到来\",\"C. 非常缓慢且寒冷\",\"D. 伴随暴风雨到来\"],\"answer\":\"B\",\"analysis\":\"“悄悄地”强调轻柔、无声无息。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文章最后一句连用两个“爱她的……”，有什么表达作用？\",\"options\":[],\"answer\":\"运用反复，增强语气，突出“我”对春天强烈而真挚的喜爱。\",\"analysis\":\"从修辞和情感两方面作答。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最适合作为这篇短文的中心意思？\",\"options\":[\"A. 春天景美人欢，充满生机\",\"B. 冬天寒冷需要保暖\",\"C. 夏天适合吃水果\",\"D. 秋天是丰收季节\"],\"answer\":\"A\",\"analysis\":\"全文围绕春景和人们的快乐展开。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合短文，说说你为什么喜欢春天。（不少于两点）\",\"options\":[],\"answer\":\"示例：我喜欢春天，因为花开草绿、空气清新；还能和伙伴奔跑放风筝，处处充满活力。\",\"analysis\":\"联系文本景物与活动，言之有理即可。\"}]',
        'zsx', '2026-05-11 18:10:32', 'zsx', '2026-05-11 19:07:54');
INSERT INTO `ai_edu_question_record`
VALUES (19, 1, '五年级', '数学', '一元二次方程的解法', 10, 2, '[\"选择题\",\"简答题\",\"判断题\",\"填空题\"]',
        '一元二次方程的一般形式为 \na\nx\n2\n+\nb\nx\n+\nc\n=\n0\nax \n2\n +bx+c=0（其中 \na\n≠\n0\na\n\n=0）。常用的解法有三种：直接开平方法、配方法和公式法。\n\n公式法最为通用。利用求根公式：\n\nx\n=\n−\nb\n±\nb\n2\n−\n4\na\nc\n2\na\nx= \n2a\n−b± \nb \n2\n −4ac\n​\n \n​\n \n其中 \nΔ\n=\nb\n2\n−\n4\na\nc\nΔ=b \n2\n −4ac 称为判别式。\n\n当 \nΔ\n&gt;\n0\nΔ&gt;0 时，方程有两个不相等的实数根；\n\n当 \nΔ\n=\n0\nΔ=0 时，有两个相等的实数根；\n\n当 \nΔ\n&lt;\n0\nΔ\n0\nΔ=(−5) \n2\n −4×2×1=25−8=17&gt;0，代入公式得：\n\nx\n=\n5\n±\n17\n4\nx= \n4\n5± \n17\n​\n \n​\n \n所以原方程的解为 \nx\n1\n=\n5\n+\n17\n4\nx \n1\n​\n = \n4\n5+ \n17\n​\n \n​\n ，\nx\n2\n=\n5\n−\n17\n4\nx \n2\n​\n = \n4\n5− \n17\n​\n \n​\n 。\n\n掌握公式法，就能解所有一元二次方程。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"一元二次方程的一般形式是（ ）。\",\"options\":[\"A. ax+b=0\",\"B. ax²+bx+c=0（a≠0）\",\"C. x²+b=0\",\"D. ax²+c=0（a=0）\"],\"answer\":\"B\",\"analysis\":\"一般形式含x²、x和常数项，且a不为0。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"写出一元二次方程的求根公式，并说明Δ表示什么。\",\"options\":[],\"answer\":\"x=[-b±√(b²-4ac)]/(2a)；Δ=b²-4ac，叫判别式。\",\"analysis\":\"公式法核心是求根公式与判别式定义。\"},{\"type\":\"判断题\",\"difficulty\":2,\"content\":\"当Δ>0时，一元二次方程有两个不相等的实数根。\",\"options\":[\"A. 正确\",\"B. 错误\"],\"answer\":\"A\",\"analysis\":\"判别式大于0对应两个不同实根。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"对于方程ax²+bx+c=0，判别式Δ=______。\",\"options\":[],\"answer\":\"b²-4ac\",\"analysis\":\"判别式由系数a、b、c组成。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"方程2x²-5x+1=0的判别式Δ等于（ ）。\",\"options\":[\"A. 17\",\"B. 15\",\"C. 25\",\"D. -17\"],\"answer\":\"A\",\"analysis\":\"Δ=(-5)²-4×2×1=25-8=17。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"用公式法解方程x²-6x+9=0。\",\"options\":[],\"answer\":\"a=1,b=-6,c=9，Δ=36-36=0，x=[6±0]/2=3，所以x1=x2=3。\",\"analysis\":\"Δ=0时两根相等，均为3。\"},{\"type\":\"判断题\",\"difficulty\":2,\"content\":\"当Δ<0时，方程在实数范围内没有根。\",\"options\":[\"A. 正确\",\"B. 错误\"],\"answer\":\"A\",\"analysis\":\"判别式小于0时无实数根。\"},{\"type\":\"填空题\",\"difficulty\":2,\"content\":\"已知方程x²+4x+4=0，则Δ=______，方程有______个实数根。\",\"options\":[],\"answer\":\"0，2个相等\",\"analysis\":\"Δ=4²-4×1×4=0，故两实根相等。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一种方法最通用，能解所有一元二次方程？（ ）\",\"options\":[\"A. 直接开平方法\",\"B. 配方法\",\"C. 公式法\",\"D. 估算法\"],\"answer\":\"C\",\"analysis\":\"材料指出公式法最为通用。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"用公式法解2x²-5x+1=0，并写出两个根。\",\"options\":[],\"answer\":\"a=2,b=-5,c=1，Δ=17，x=[5±√17]/4，所以x1=(5+√17)/4，x2=(5-√17)/4。\",\"analysis\":\"先求Δ，再代入求根公式。\"}]',
        'zsx', '2026-05-11 19:14:53', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (20, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文中描写的时间是哪个时候？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 深夜\"],\"answer\":\"A\",\"analysis\":\"开头直接写“清晨”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？请写出来。\",\"options\":[],\"answer\":\"把荷花比作一位位穿着粉裙的小姑娘。\",\"analysis\":\"抓住比喻句作答即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 跑步游戏\",\"B. 认真画画\",\"C. 大声唱歌\",\"D. 捉小鱼\"],\"answer\":\"B\",\"analysis\":\"文中写孩子们拿着画板描绘景色。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导大家观察了哪三方面内容？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状和水面倒影。\",\"analysis\":\"根据老师提醒的内容概括。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“荷花在微风中轻轻摇曳”中的“摇曳”最接近下面哪个意思？\",\"options\":[\"A. 安静不动\",\"B. 来回摆动\",\"C. 快速奔跑\",\"D. 大声呼喊\"],\"answer\":\"B\",\"analysis\":\"“摇曳”指轻轻摆动。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"从材料中找出一个表示孩子们画画时态度认真的词语。\",\"options\":[],\"answer\":\"认真地。\",\"analysis\":\"直接摘录描写态度的词语。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下面哪一项最符合老师对同学们的表达要求？\",\"options\":[\"A. 只说“很好看”\",\"B. 用具体词语表达感受\",\"C. 不观察就下结论\",\"D. 只写自己喜欢的颜色\"],\"answer\":\"B\",\"analysis\":\"材料末尾有明确提醒。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请用一句话概括这段材料的主要内容。\",\"options\":[],\"answer\":\"清晨，老师带着孩子们在公园观察荷花并认真描绘美丽景色。\",\"analysis\":\"概括时间、人物和主要事情。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"这段材料主要表现了怎样的画面？\",\"options\":[\"A. 热闹的比赛场面\",\"B. 美丽的公园晨景和观察活动\",\"C. 紧张的考试情景\",\"D. 夜晚的城市风光\"],\"answer\":\"B\",\"analysis\":\"内容围绕晨景与观察写生展开。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"如果你也在现场观察荷花，你会用哪些具体词语来表达感受？请写出两个。\",\"options\":[],\"answer\":\"示例：粉嫩、清香。\",\"analysis\":\"答案合理、具体即可。\"}]',
        'zsx', '2026-05-26 17:59:59', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (21, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"材料中，荷花在微风中轻轻摇曳，像什么？\",\"options\":[\"A. 一位位穿着粉裙的小姑娘\",\"B. 一只只飞舞的蝴蝶\",\"C. 一棵棵高大的树木\",\"D. 一朵朵白云\"],\"answer\":\"A\",\"analysis\":\"文中把荷花比作穿着粉裙的小姑娘。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？请根据材料回答。\",\"options\":[],\"answer\":\"孩子们拿着画板，认真地描绘眼前的景色。\",\"analysis\":\"直接概括材料中的相关句子即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"老师引导大家观察的内容不包括哪一项？\",\"options\":[\"A. 花瓣颜色\",\"B. 叶片形状\",\"C. 水面倒影\",\"D. 天空中的小鸟\"],\"answer\":\"D\",\"analysis\":\"材料提到前三项，没有提到小鸟。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师提醒同学们写景时要注意什么？\",\"options\":[],\"answer\":\"要用具体词语表达自己的感受。\",\"analysis\":\"抓住老师提醒的关键内容作答。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“荷花在微风中轻轻摇曳”说明了什么？\",\"options\":[\"A. 荷花被大雨打落了\",\"B. 荷花在风中优美摆动\",\"C. 荷花已经枯萎了\",\"D. 荷花被人摘走了\"],\"answer\":\"B\",\"analysis\":\"“轻轻摇曳”写出荷花摆动的美感。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写出材料中一个比喻句。\",\"options\":[],\"answer\":\"荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。\",\"analysis\":\"含有“像”的句子是比喻句。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"这段材料主要描写的是哪个时间的景象？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 深夜\"],\"answer\":\"A\",\"analysis\":\"材料开头明确写了“清晨”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"从材料看，老师为什么要引导大家仔细观察景物？\",\"options\":[],\"answer\":\"因为仔细观察花瓣颜色、叶片形状和倒影，才能更具体地描绘景色，表达感受。\",\"analysis\":\"结合观察内容和表达要求回答。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一个词最能体现孩子们画画时的态度？\",\"options\":[\"A. 马虎\",\"B. 认真\",\"C. 着急\",\"D. 随便\"],\"answer\":\"B\",\"analysis\":\"材料中直接写到孩子们“认真地描绘”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请用一句话概括这段材料的主要内容。\",\"options\":[],\"answer\":\"清晨，老师带着孩子们在公园池塘边观察荷花并学习用具体词语描绘景色。\",\"analysis\":\"概括时间、地点、人物和主要事情。\"}]',
        'zsx', '2026-05-26 18:00:54', '', NULL);
INSERT INTO `ai_edu_question_record`
VALUES (22, 1, '五年级', '语文', '荷花', 10, 2, '[\"选择题\",\"简答题\"]',
        '清晨，公园里的荷花在微风中轻轻摇曳，像一位位穿着粉裙的小姑娘。池塘边，孩子们拿着画板认真地描绘着眼前的景色。老师引导大家观察花瓣颜色、叶片形状和水面倒影，并提醒同学们要用具体词语表达自己的感受。',
        '[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"文中描写的时间是哪个时候？\",\"options\":[\"A. 清晨\",\"B. 中午\",\"C. 傍晚\",\"D. 夜晚\"],\"answer\":\"A\",\"analysis\":\"开头直接写“清晨”。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"文中把荷花比作什么？请写出来。\",\"options\":[],\"answer\":\"把荷花比作一位位穿着粉裙的小姑娘。\",\"analysis\":\"抓住比喻句作答即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"孩子们在池塘边做什么？\",\"options\":[\"A. 做游戏\",\"B. 描绘景色\",\"C. 捉小鱼\",\"D. 背诵课文\"],\"answer\":\"B\",\"analysis\":\"文中写孩子们拿着画板描绘景色。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师引导大家观察了哪三方面内容？\",\"options\":[],\"answer\":\"花瓣颜色、叶片形状和水面倒影。\",\"analysis\":\"按原文列出三方面即可。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“荷花在微风中轻轻摇曳”说明了什么？\",\"options\":[\"A. 荷花开得很少\",\"B. 风很大\",\"C. 荷花姿态柔美\",\"D. 天气很冷\"],\"answer\":\"C\",\"analysis\":\"“轻轻摇曳”表现荷花柔美。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"老师提醒同学们表达感受时要注意什么？\",\"options\":[],\"answer\":\"要用具体词语表达自己的感受。\",\"analysis\":\"根据最后一句回答。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪一项最符合文中公园的景象？\",\"options\":[\"A. 热闹嘈杂\",\"B. 清新优美\",\"C. 阴暗可怕\",\"D. 荒凉冷清\"],\"answer\":\"B\",\"analysis\":\"清晨荷花、微风，画面清新优美。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"请写出文中一个表示人物认真态度的词语。\",\"options\":[],\"answer\":\"认真。\",\"analysis\":\"“认真地描绘”体现态度。\"},{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"“像一位位穿着粉裙的小姑娘”运用了什么修辞手法？\",\"options\":[\"A. 比喻\",\"B. 夸张\",\"C. 排比\",\"D. 设问\"],\"answer\":\"A\",\"analysis\":\"把荷花比作小姑娘，是比喻。\"},{\"type\":\"简答题\",\"difficulty\":2,\"content\":\"结合材料，说说怎样才能把眼前的景色写具体。\",\"options\":[],\"answer\":\"要认真观察景物特点，如颜色、形状、倒影，并用具体词语写出感受。\",\"analysis\":\"结合观察和用词两方面作答。\"}]',
        'zsx', '2026-05-28 15:52:59', '', NULL);

-- ----------------------------
-- Table structure for ai_edu_refund_record
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_refund_record`;
CREATE TABLE `ai_edu_refund_record`
(
    `refund_id`         bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '退款ID',
    `refund_no`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '退款单号',
    `order_id`          bigint                                                       NOT NULL COMMENT '订单ID',
    `order_no`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号',
    `user_id`           bigint                                                       NOT NULL COMMENT '用户ID',
    `channel_code`      varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '支付渠道编码',
    `channel_refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '渠道退款单号',
    `refund_amount`     decimal(10, 2) NULL DEFAULT 0.00 COMMENT '退款金额',
    `refund_status`     varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PROCESSING' COMMENT '退款状态(PROCESSING/SUCCESS/FAILED)',
    `refund_source`     varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ADMIN' COMMENT '退款来源(ADMIN/CHANNEL)',
    `reason`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '退款原因',
    `operator`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '操作人',
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`       datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`       datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`refund_id`) USING BTREE,
    UNIQUE INDEX `uk_refund_no`(`refund_no` ASC) USING BTREE,
    UNIQUE INDEX `uk_refund_order`(`order_no` ASC) USING BTREE,
    INDEX             `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE,
    INDEX             `idx_refund_status_time`(`refund_status` ASC, `update_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI会员退款流水表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_refund_record
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_recon_diff
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_recon_diff`;
CREATE TABLE `ai_edu_recon_diff`
(
    `diff_id`      bigint         NOT NULL AUTO_INCREMENT COMMENT '差异ID',
    `biz_date`     date           NOT NULL COMMENT '对账业务日期',
    `diff_type`    varchar(32)    NOT NULL COMMENT '差异类型',
    `order_no`     varchar(64)    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单号',
    `refund_no`    varchar(64)    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款单号',
    `order_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '订单侧金额',
    `flow_amount`  decimal(10, 2) NULL DEFAULT NULL COMMENT '流水侧金额',
    `detail`       varchar(500)   CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '差异说明',
    `status`       varchar(16)    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'OPEN' COMMENT '状态（OPEN/IGNORED）',
    `create_by`    varchar(64)    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime       NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64)    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`  datetime       NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`diff_id`) USING BTREE,
    INDEX `idx_biz_date`(`biz_date` ASC, `status` ASC) USING BTREE,
    INDEX `idx_order_no`(`order_no` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI订单对账差异' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_recon_diff
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_schedule
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_schedule`;
CREATE TABLE `ai_edu_schedule`
(
    `schedule_id`     bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '排课ID',
    `class_id`        bigint                                                       NOT NULL COMMENT '班级ID',
    `semester_id`     bigint                                                       NOT NULL COMMENT '学期ID',
    `teacher_user_id` bigint                                                       NOT NULL COMMENT '教师ID',
    `subject`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '科目',
    `weekday`         tinyint                                                      NOT NULL COMMENT '星期(1-7)',
    `lesson_slot`     varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课时段(如 1-2)',
    `start_time`      time                                                         NOT NULL COMMENT '上课时间如08:00',
    `end_time`        time                                                         NOT NULL COMMENT '下课时间如09:30',
    `location`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '上课地点',
    `repeat_type`     varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'WEEKLY' COMMENT '重复类型(WEEKLY/BIWEEKLY)',
    `status`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '状态(0停用 1正常)',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL,
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`schedule_id`) USING BTREE,
    INDEX             `idx_class_semester`(`class_id` ASC, `semester_id` ASC) USING BTREE,
    INDEX             `idx_teacher_time`(`teacher_user_id` ASC, `weekday` ASC, `start_time` ASC, `end_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '排课表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_schedule
-- ----------------------------
INSERT INTO `ai_edu_schedule`
VALUES (1, 1, 1, 1, '数学', 3, '1-2', '15:07:00', '18:30:00', '教师101', NULL, NULL, NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for ai_edu_semester
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_semester`;
CREATE TABLE `ai_edu_semester`
(
    `semester_id`   bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '学期ID',
    `semester_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '学期名称(如2026年春季)',
    `start_date`    date                                                         NOT NULL COMMENT '开始日期',
    `end_date`      date                                                         NOT NULL COMMENT '结束日期',
    `status`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态(0未开始 1进行中 2已结束)',
    `create_by`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`   datetime NULL DEFAULT NULL,
    `update_by`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`   datetime NULL DEFAULT NULL,
    PRIMARY KEY (`semester_id`) USING BTREE,
    INDEX           `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学期表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_semester
-- ----------------------------
INSERT INTO `ai_edu_semester`
VALUES (1, '2026年夏季', '2026-07-10', '2026-09-10', '1', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for ai_edu_template
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_template`;
CREATE TABLE `ai_edu_template`
(
    `template_id`    bigint NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    `user_id`        bigint NOT NULL COMMENT '用户ID',
    `module_type`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '模块类型',
    `name`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '模板名称',
    `payload_json`   longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '模板内容JSON',
    `last_used_time` datetime NULL DEFAULT NULL COMMENT '最近使用时间',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`template_id`) USING BTREE,
    INDEX            `idx_user_module_time`(`user_id` ASC, `module_type` ASC, `last_used_time` ASC) USING BTREE,
    INDEX            `idx_user_create_time`(`user_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI模板表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_template
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_user_quota_snapshot
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_user_quota_snapshot`;
CREATE TABLE `ai_edu_user_quota_snapshot`
(
    `snapshot_id`       bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '快照ID',
    `user_id`           bigint                                                       NOT NULL COMMENT '用户ID',
    `quota_type`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '额度类型(question/lesson/essay)',
    `quota_total`       int NULL DEFAULT 0 COMMENT '总额度',
    `used_count`        int NULL DEFAULT 0 COMMENT '已使用次数',
    `remain_count`      int NULL DEFAULT 0 COMMENT '剩余次数',
    `quota_period`      varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'MONTHLY' COMMENT '额度周期',
    `period_start`      datetime NULL DEFAULT NULL COMMENT '周期开始时间',
    `period_end`        datetime NULL DEFAULT NULL COMMENT '周期结束时间',
    `last_consume_time` datetime NULL DEFAULT NULL COMMENT '最近消费时间',
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`       datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`       datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`snapshot_id`) USING BTREE,
    UNIQUE INDEX `uk_user_quota_period`(`user_id` ASC, `quota_type` ASC, `quota_period` ASC, `period_start` ASC, `period_end` ASC) USING BTREE,
    INDEX               `idx_user_period`(`user_id` ASC, `period_start` ASC, `period_end` ASC) USING BTREE,
    INDEX               `idx_quota_user_period`(`user_id` ASC, `quota_type` ASC, `period_end` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI用户额度快照表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_user_quota_snapshot
-- ----------------------------
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (1, 1, 'question', 5, 0, 5, 'MONTHLY', '2026-05-01 00:00:00', '2026-06-01 00:00:00', NULL, 'system',
        '2026-05-29 17:51:35', 'system', '2026-05-29 17:51:35');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (2, 1, 'lesson', 3, 0, 3, 'MONTHLY', '2026-05-01 00:00:00', '2026-06-01 00:00:00', NULL, 'system',
        '2026-05-29 17:51:35', 'system', '2026-05-29 17:51:35');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (3, 1, 'essay', 3, 0, 3, 'MONTHLY', '2026-05-01 00:00:00', '2026-06-01 00:00:00', NULL, 'system',
        '2026-05-29 17:51:35', 'system', '2026-05-29 17:51:35');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (32, 1, 'question', 5, 0, 5, 'MONTHLY', '2026-06-01 00:00:00', '2026-07-01 00:00:00', NULL, 'system',
        '2026-06-01 14:09:06', 'system', '2026-06-01 14:09:06');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (33, 1, 'lesson', 3, 0, 3, 'MONTHLY', '2026-06-01 00:00:00', '2026-07-01 00:00:00', NULL, 'system',
        '2026-06-01 14:09:06', 'system', '2026-06-01 14:09:06');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (34, 1, 'essay', 3, 1, 2, 'MONTHLY', '2026-06-01 00:00:00', '2026-07-01 00:00:00', '2026-06-01 16:34:29',
        'system', '2026-06-01 14:09:06', 'zsx', '2026-06-01 16:34:29');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (42, 1, 'question', 5, 0, 5, 'MONTHLY', '2026-07-01 00:00:00', '2026-08-01 00:00:00', NULL, 'system',
        '2026-07-08 14:14:08', 'system', '2026-07-08 14:14:08');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (43, 1, 'lesson', 3, 0, 3, 'MONTHLY', '2026-07-01 00:00:00', '2026-08-01 00:00:00', NULL, 'system',
        '2026-07-08 14:14:08', 'system', '2026-07-08 14:14:08');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (44, 1, 'essay', 3, 0, 3, 'MONTHLY', '2026-07-01 00:00:00', '2026-08-01 00:00:00', NULL, 'system',
        '2026-07-08 14:14:09', 'system', '2026-07-08 14:14:09');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (45, 100, 'question', 5, 0, 5, 'MONTHLY', '2026-07-01 00:00:00', '2026-08-01 00:00:00', NULL, 'system',
        '2026-07-29 15:17:33', 'system', '2026-07-29 15:17:33');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (46, 100, 'lesson', 3, 0, 3, 'MONTHLY', '2026-07-01 00:00:00', '2026-08-01 00:00:00', NULL, 'system',
        '2026-07-29 15:17:33', 'system', '2026-07-29 15:17:33');
INSERT INTO `ai_edu_user_quota_snapshot`
VALUES (47, 100, 'essay', 3, 0, 3, 'MONTHLY', '2026-07-01 00:00:00', '2026-08-01 00:00:00', NULL, 'system',
        '2026-07-29 15:17:33', 'system', '2026-07-29 15:17:33');

-- ----------------------------
-- Table structure for ai_edu_warning_record
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_warning_record`;
CREATE TABLE `ai_edu_warning_record`
(
    `record_id`       bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `class_id`        bigint                                                        NOT NULL COMMENT '班级ID',
    `rule_id`         bigint                                                        NOT NULL COMMENT '触发规则ID',
    `rule_type`       varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '规则类型',
    `student_user_id` bigint                                                        NOT NULL COMMENT '风险学生ID',
    `warning_value`   decimal(10, 2) NULL DEFAULT 0.00 COMMENT '触发值',
    `warning_msg`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '预警描述',
    `severity`        varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'MEDIUM' COMMENT '严重度(LOW/MEDIUM/HIGH)',
    `status`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'UNREAD' COMMENT '状态(UNREAD/READ/HANDLED/IGNORED)',
    `handled_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '处理人',
    `handle_time`     datetime NULL DEFAULT NULL COMMENT '处理时间',
    `handle_note`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '处理备注',
    `create_time`     datetime NULL DEFAULT NULL,
    PRIMARY KEY (`record_id`) USING BTREE,
    INDEX             `idx_class`(`class_id` ASC) USING BTREE,
    INDEX             `idx_student`(`student_user_id` ASC) USING BTREE,
    INDEX             `idx_teacher_student`(`class_id` ASC, `student_user_id` ASC) USING BTREE,
    INDEX             `idx_status_time`(`status` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学情预警记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_warning_record
-- ----------------------------

-- ----------------------------
-- Table structure for ai_edu_warning_rule
-- ----------------------------
DROP TABLE IF EXISTS `ai_edu_warning_rule`;
CREATE TABLE `ai_edu_warning_rule`
(
    `rule_id`           bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    `class_id`          bigint                                                       NOT NULL COMMENT '班级ID',
    `teacher_user_id`   bigint                                                       NOT NULL COMMENT '创建教师ID',
    `rule_type`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '规则类型(SUBMISSION_RATE/SCORE_DROP/MISS_DEADLINE/SCORE_LOW)',
    `threshold`         decimal(10, 2)                                               NOT NULL COMMENT '阈值(%)',
    `consecutive_times` int NULL DEFAULT 1 COMMENT '连续触发次数',
    `enabled`           char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '是否启用(0/1)',
    `remark`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`       datetime NULL DEFAULT NULL,
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`       datetime NULL DEFAULT NULL,
    PRIMARY KEY (`rule_id`) USING BTREE,
    INDEX               `idx_class_teacher`(`class_id` ASC, `teacher_user_id` ASC) USING BTREE,
    INDEX               `idx_teacher_type`(`teacher_user_id` ASC, `rule_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学情预警规则' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_edu_warning_rule
-- ----------------------------
INSERT INTO `ai_edu_warning_rule`
VALUES (1, 2, 1, 'SUBMISSION_RATE', 50.00, 1, '1', '', 'zsx', '2026-07-29 10:53:51', 'zsx', '2026-07-29 10:53:51');

-- ----------------------------
-- Table structure for flw_channel_definition
-- ----------------------------
DROP TABLE IF EXISTS `flw_channel_definition`;
CREATE TABLE `flw_channel_definition`
(
    `ID_`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `NAME_`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `VERSION_`        int NULL DEFAULT NULL,
    `KEY_`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `CATEGORY_`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `TYPE_`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `IMPLEMENTATION_` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `DEPLOYMENT_ID_`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `CREATE_TIME_`    datetime(3) NULL DEFAULT NULL,
    `TENANT_ID_`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `RESOURCE_NAME_`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `DESCRIPTION_`    varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    UNIQUE INDEX `ACT_IDX_CHANNEL_DEF_UNIQ`(`KEY_` ASC, `VERSION_` ASC, `TENANT_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flw_channel_definition
-- ----------------------------

-- ----------------------------
-- Table structure for flw_event_definition
-- ----------------------------
DROP TABLE IF EXISTS `flw_event_definition`;
CREATE TABLE `flw_event_definition`
(
    `ID_`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `NAME_`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `VERSION_`       int NULL DEFAULT NULL,
    `KEY_`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `CATEGORY_`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `DEPLOYMENT_ID_` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `TENANT_ID_`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `RESOURCE_NAME_` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `DESCRIPTION_`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    UNIQUE INDEX `ACT_IDX_EVENT_DEF_UNIQ`(`KEY_` ASC, `VERSION_` ASC, `TENANT_ID_` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flw_event_definition
-- ----------------------------

-- ----------------------------
-- Table structure for flw_event_deployment
-- ----------------------------
DROP TABLE IF EXISTS `flw_event_deployment`;
CREATE TABLE `flw_event_deployment`
(
    `ID_`                   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `NAME_`                 varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `CATEGORY_`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `DEPLOY_TIME_`          datetime(3) NULL DEFAULT NULL,
    `TENANT_ID_`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `PARENT_DEPLOYMENT_ID_` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flw_event_deployment
-- ----------------------------

-- ----------------------------
-- Table structure for flw_event_resource
-- ----------------------------
DROP TABLE IF EXISTS `flw_event_resource`;
CREATE TABLE `flw_event_resource`
(
    `ID_`             varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `NAME_`           varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `DEPLOYMENT_ID_`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `RESOURCE_BYTES_` longblob NULL,
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX             `FLW_IDX_EVENT_RSRC_DPL`(`DEPLOYMENT_ID_` ASC) USING BTREE,
    CONSTRAINT `FLW_FK_EVENT_RSRC_DPL` FOREIGN KEY (`DEPLOYMENT_ID_`) REFERENCES `flw_event_deployment` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flw_event_resource
-- ----------------------------

-- ----------------------------
-- Table structure for flw_ru_batch
-- ----------------------------
DROP TABLE IF EXISTS `flw_ru_batch`;
CREATE TABLE `flw_ru_batch`
(
    `ID_`            varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`           int NULL DEFAULT NULL,
    `TYPE_`          varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `SEARCH_KEY_`    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SEARCH_KEY2_`   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`   datetime(3) NOT NULL,
    `COMPLETE_TIME_` datetime(3) NULL DEFAULT NULL,
    `STATUS_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `BATCH_DOC_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flw_ru_batch
-- ----------------------------

-- ----------------------------
-- Table structure for flw_ru_batch_part
-- ----------------------------
DROP TABLE IF EXISTS `flw_ru_batch_part`;
CREATE TABLE `flw_ru_batch_part`
(
    `ID_`            varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `REV_`           int NULL DEFAULT NULL,
    `BATCH_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TYPE_`          varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
    `SCOPE_ID_`      varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SUB_SCOPE_ID_`  varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SCOPE_TYPE_`    varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SEARCH_KEY_`    varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `SEARCH_KEY2_`   varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `CREATE_TIME_`   datetime(3) NOT NULL,
    `COMPLETE_TIME_` datetime(3) NULL DEFAULT NULL,
    `STATUS_`        varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `RESULT_DOC_ID_` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
    `TENANT_ID_`     varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '',
    PRIMARY KEY (`ID_`) USING BTREE,
    INDEX            `FLW_IDX_BATCH_PART`(`BATCH_ID_` ASC) USING BTREE,
    CONSTRAINT `FLW_FK_BATCH_PART_PARENT` FOREIGN KEY (`BATCH_ID_`) REFERENCES `flw_ru_batch` (`ID_`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flw_ru_batch_part
-- ----------------------------

-- ----------------------------
-- Table structure for fp_poster
-- ----------------------------
DROP TABLE IF EXISTS `fp_poster`;
CREATE TABLE `fp_poster`
(
    `id`          bigint                                                       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `uid`         bigint                                                       NOT NULL DEFAULT 0 COMMENT '用户ID',
    `uuid`        varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '海报编码',
    `name`        varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '海报名称',
    `preview`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '预览地址',
    `json`        json NULL COMMENT '元数据',
    `remark`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `status`      tinyint                                                      NOT NULL DEFAULT 1 COMMENT '状态：1启用，2禁用',
    `is_delete`   tinyint                                                      NOT NULL DEFAULT 0 COMMENT '删除状态：0不删除，1删除',
    `visits`      int                                                          NOT NULL DEFAULT 0 COMMENT '访问次数',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 71 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '海报' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of fp_poster
-- ----------------------------
INSERT INTO `fp_poster`
VALUES (51, 2, '923a6f65fc086df6', '规划书V3.0-第一页', 'store/preview/20260706/7a90cefcf2817580.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 31, \"bgc\": \"#fafbfc\", \"key\": \"Dj6swjdx\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第一页\", \"type\": \"png\", \"uuid\": \"923a6f65fc086df6\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"center\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 60, \"t\": \"text\", \"v\": \"第一章 基本信息\", \"w\": 2480, \"x\": 0, \"y\": 298, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"yVVFQio4\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 861, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/manage/1783070639000.png\", \"w\": 2077, \"x\": 206, \"y\": 1443, \"z\": 2, \"fn\": \"\", \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"wlMDjEvc\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 923, \"s\": 44, \"t\": \"text\", \"v\": \"    英语作为全球通用语言，词汇量的积累是能力提升的核心基石。系统的单词学习不仅能全面夯实听说读写各项技能，更能为孩子构建可持续发展的语言竞争力，在学业赛道上建立先发优势。从语言得规律来看，基础词汇量是突破日常交流的门槛，而高阶词汇的掌握则是实现深度阅读的关键。在国内升学体系中，英语词汇的扎实程度直接影响考试表现：中学阶段的英语测评中，词汇应用能力在试卷分值中占据相当比例，尤其在中高考等关键节点，更是决定成绩层级的重要因素。可以说，单词功底是孩子应对国内英语应试与实现能力进阶的双重保障。 \\n    综合孩子的学习情况、学习习惯来看，我们为您定制了一份专属的学习规划报告，旨在帮助孩子在英语学习的道路上少走弯路，更快实现学业目标。报告内容主要包括以下几大模块：\", \"w\": 2298, \"x\": 89, \"y\": 426, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 88, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"qNlXkl8B\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 528, \"s\": 44, \"t\": \"text\", \"v\": \"   大部分英语教育意识超前的家长会把主要精力放在孩子的小学阶段，毕竟这个阶段孩子的可塑性最高的，在这段时期投入更多的时间和精力去培养孩子，回报也是最大的，能让孩子升到高年级后省很多心，学习习惯和方法好的孩子，成绩是只会越来越好的，良性循环。小学阶段，其实除开成绩以外，还是培养孩子英语学习兴趣最重要的阶段，不科学和不高效的方法只会让孩子觉得学习是一件很困难的事情，久而久之就会让孩子出现学习不主动，抵触，畏难等情绪，直至厌学和最终放弃学习。鼎英语始终坚持三个目标“记得住 不会忘 愿意学”，真正从小掌握高效的学习方法，才是能让孩子领先于起跑线以及受益终身的制胜法宝。\", \"w\": 2290, \"x\": 96, \"y\": 2601, \"z\": 4, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishImportantResult\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"7wyl4QEX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 56, \"s\": 40, \"t\": \"text\", \"v\": \"1\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 5, \"fn\": \"01/45a47154255b851c.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 56, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"rkCeuQB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 176, \"s\": 44, \"t\": \"text\", \"v\": \"   通过这份专属的学习规划报告，我们将帮助孩子在英语学习的道路上更有方向、更有效率，助您在学海无涯中找到通往高分的捷径。\", \"w\": 2290, \"x\": 96, \"y\": 2405, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"0m0nUmme\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260706/7a90cefcf2817580.png\", \"quality\": 80}',
        NULL, '2026-06-23 20:09:26', '2026-07-06 09:07:01', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (52, 2, '63be289107031790', '规划书V3.0-第二页', 'store/preview/20260703/8286ec8eea6279cc.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 32, \"bgc\": \"#fafbfc\", \"key\": \"1\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第二页\", \"type\": \"png\", \"uuid\": \"63be289107031790\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 50, \"t\": \"text\", \"v\": \"学员基本信息\", \"w\": 2200, \"x\": 153, \"y\": 325, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"kh9JDfVw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 56, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/7ed56d748ffb42b8b38696608e51355e.png\", \"w\": 53, \"x\": 92, \"y\": 325, \"z\": 2, \"fn\": \"\", \"st\": 0, \"vd\": \"图片d9eaWs\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"yVxwI3eK\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"学员姓名：\", \"w\": 2294, \"x\": 92, \"y\": 472, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentName\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"GQCoDf20\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"学员编号：\", \"w\": 2294, \"x\": 92, \"y\": 572, \"z\": 4, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentCode\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"gy1BCc2q\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"年级：\", \"w\": 2294, \"x\": 92, \"y\": 672, \"z\": 5, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grade\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"BBKoCgCv\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 200, \"s\": 44, \"t\": \"text\", \"v\": \"试课词库：\", \"w\": 2294, \"x\": 92, \"y\": 772, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyBooks\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"XPqkRgFX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"体验课学习效率：\", \"w\": 2294, \"x\": 92, \"y\": 972, \"z\": 7, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordsRate\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Wk7yZLHY\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"英语成绩：\", \"w\": 2294, \"x\": 92, \"y\": 1072, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishScore\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"gt68yzZp\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"数学成绩：\", \"w\": 2294, \"x\": 92, \"y\": 1172, \"z\": 9, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"mathScore\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"7eGGiWKL\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"语文成绩：\", \"w\": 2294, \"x\": 92, \"y\": 1272, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"chineseScore\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"gGeY5uth\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"体验课抗遗忘：\", \"w\": 2294, \"x\": 92, \"y\": 1372, \"z\": 11, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"resistForgetAcc\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"azoWzfE3\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 650, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/8216358d12d8493f8fd36b12b95c97f6.png\", \"w\": 895, \"x\": 798, \"y\": 1699, \"z\": 12, \"fn\": \"\", \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"raL6xR7a\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 50, \"t\": \"text\", \"v\": \"学员词汇水平分析\", \"w\": 2200, \"x\": 153, \"y\": 2429, \"z\": 13, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"文字ljhcJ9\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ffJ074UU\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 56, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/7ed56d748ffb42b8b38696608e51355e.png\", \"w\": 53, \"x\": 92, \"y\": 2429, \"z\": 14, \"fn\": \"\", \"st\": 0, \"vd\": \"图片d9eaWs\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"RhYX2o9K\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 792, \"s\": 44, \"t\": \"text\", \"v\": \"该学员目前小学五六年级，应该对应小学高级体验词库和小学较高水平，但是目前的词汇水平是零起点，试课词库是小学初级体验词库和小学高级体验词库。该学员的词汇量有些滞后，我们要知道，词汇量是英语学习和运用中的基石，它直接决定了我们在听、说、读、写各方面的能力。单词能解决咱们70%提分问题。 想象一下，在阅读方面，如果词汇量足够多的话，就能够轻松地翻译各种文章，有信心应对各种大型考试。举个例子，高考翻译过来的中文，相当于一篇小学五六年级的文章，如果单词都认识，考试将变得非常简单。因此，如果该学员想提升英语水平，亟需提高自己的词汇储备。\", \"w\": 2294, \"x\": 92, \"y\": 2528, \"z\": 15, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentLevelOne\", \"vs\": 88, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"F1q398By\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 56, \"s\": 40, \"t\": \"text\", \"v\": \"2\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 16, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"F0FrfKpP\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 67, \"s\": 44, \"t\": \"text\", \"v\": \"小学较高水平:\", \"w\": 2294, \"x\": 92, \"y\": 1472, \"z\": 17, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"expWords\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"GU0ioRJW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 67, \"s\": 44, \"t\": \"text\", \"v\": \"现实掌握词汇量:\", \"w\": 2294, \"x\": 92, \"y\": 1572, \"z\": 18, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordLevel\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"efjA730m\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.31, \"preview\": \"store/preview/20260703/8286ec8eea6279cc.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:34:45', '2026-07-03 10:47:39', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (53, 2, 'ac19d55cf0a178ec', '规划书V3.0-第三页', 'store/preview/20260623/922054e3cb509e21.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 33, \"bgc\": \"#fafbfc\", \"key\": \"1\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第三页\", \"type\": \"png\", \"uuid\": \"ac19d55cf0a178ec\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 50, \"t\": \"text\", \"v\": \"【第一条 建议】\", \"w\": 1900, \"x\": 64, \"y\": 245, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentLevelThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"OfCMlLmi\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"1. 词汇学习：建议从基础词汇开始，逐步扩展到小学高级词汇。请输入文字\", \"w\": 2293, \"x\": 92, \"y\": 349, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentLevelFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"0nmoVxUE\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"2. 阅读材料：选择适合其年级的英文读物，帮助其熟悉常用词汇和句型。\", \"w\": 2293, \"x\": 92, \"y\": 437, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentLevelFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"0mqGhd4I\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"3. 词汇游戏：通过有趣的词汇游戏，增加学习的乐趣，激发学习兴趣。\", \"w\": 2293, \"x\": 92, \"y\": 529, \"z\": 4, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentLevelSix\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"lTP6RnX4\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"4. 定期复习：建立词汇笔记本，定期复习已学的单词，巩固记忆。\", \"w\": 2293, \"x\": 92, \"y\": 620, \"z\": 5, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studentLevelSeven\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"YsAYzPSs\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 562, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/2ddbaa62dc044c008d75c9f4cea36a03.png\", \"w\": 949, \"x\": 765, \"y\": 780, \"z\": 6, \"fn\": \"\", \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"axkFuGyB\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 50, \"t\": \"text\", \"v\": \"【记忆类型】\", \"w\": 1900, \"x\": 64, \"y\": 1505, \"z\": 7, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"s0jjvREG\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 100, \"s\": 44, \"t\": \"text\", \"v\": \"1.记忆类型：记得慢忘得快\", \"w\": 2293, \"x\": 92, \"y\": 1615, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishMemoryOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"1qm4c77N\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 900, \"s\": 44, \"t\": \"text\", \"v\": \"2.类型描述：这类人群通常具备一定的信息接收与存储能力，在初次学习新知识时，能够快速理解并记住部分内容，表现出正常的瞬时记忆和短时记忆功能。然而，由于记忆痕迹不够牢固、缺乏有效的巩固过程，信息在大脑中留存的时间较短，遗忘速度明显快于常人。在缺乏及时复习、强化的情况下，刚记住的内容可能在短时间内大量遗忘，导致知识掌握不扎实，在需要调用知识时难以准确提取，进而影响学习和工作效果。\\n3.学习建议：首先要调整学习心态，不要因为记忆速度慢而产生焦虑和抵触情绪。可以借助单词速记产品，将单词分成小组进行记忆，利用格式塔框架建构法，提高记忆数量，同时，要加强对单词的复习和巩固，制定合理的复习计划，通过不断重复来强化记忆。另外，还可以通过增加学习的趣味性来提高学习的积极性和专注度，例如使用趣味复习等方式复习单词，提高记忆质量。\\n\", \"w\": 2293, \"x\": 92, \"y\": 1685, \"z\": 9, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishMemoryTwo\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"L1asgTlw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 56, \"s\": 40, \"t\": \"text\", \"v\": \"3\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 10, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Cexg7bFu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 507, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/768d338efe71494fac6d0c46441ad056.png\", \"w\": 1004, \"x\": 738, \"y\": 2700, \"z\": 11, \"fn\": \"\", \"st\": 0, \"vd\": \"图片Jmexjn\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"bQuqRWNx\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260623/922054e3cb509e21.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:35:59', '2026-06-23 21:37:05', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (54, 2, '5b70fca2304c73a8', '规划书V3.0-第四页', 'store/preview/20260706/2b410f1a090a5c8d.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 34, \"bgc\": \"#fafbfc\", \"key\": \"1\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第四页\", \"type\": \"png\", \"uuid\": \"5b70fca2304c73a8\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"center\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 60, \"t\": \"text\", \"v\": \"第二章 课程规划\", \"w\": 2480, \"x\": 0, \"y\": 240, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"0MkRM0g1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"本学习规划方案基于学员实际学习时长、当前学习水平及80万+学员学习轨迹大数据分析制定，深度聚焦英语语言学习八大核心模块（单词速记、语法渗透、超级阅读、全能听力、考试超人、拼读超人、少儿分级阅读、思维写作），构建小升初 - 中考 -高考三大学段的阶梯式课程矩阵。 方案通过「同步衔接课程 +考纲强化课程」双轨设计，精准匹配各学段学业目标与考试要求，结合艾宾浩斯记忆曲线与自适应学习算法，助力学员在有限时间内实现语言能力与应试成绩的双重突破。\", \"w\": 2351, \"x\": 92, \"y\": 439, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CkGYAoLC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 1168, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/manage/1782380585000.png\", \"w\": 1598, \"x\": 480, \"y\": 868, \"z\": 3, \"fn\": \"\", \"st\": 0, \"vd\": \"图片llYbZT\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"AGo63aMf\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 56, \"s\": 40, \"t\": \"text\", \"v\": \"4\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"U8C5YDt9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 140, \"s\": 48, \"t\": \"text\", \"v\": \"总目标 1年半轻松搞定初中毕业水平\", \"w\": 2401, \"x\": 86, \"y\": 2138, \"z\": 5, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"goalDesc\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"N0w0OwXz\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段一】\", \"w\": 237, \"x\": 66, \"y\": 2309, \"z\": 6, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"6BfIrUfW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 237, \"x\": 92, \"y\": 2542, \"z\": 7, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4Am7rr06\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 132, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—春季\", \"w\": 2300, \"x\": 92, \"y\": 2394, \"z\": 8, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"NLy94y2U\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 220, \"x\": 92, \"y\": 2690, \"z\": 9, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ZJurGgoT\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 132, \"s\": 44, \"t\": \"text\", \"v\": \"初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分初中部分\", \"w\": 2150, \"x\": 300, \"y\": 2542, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetOneValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"qOPLkl8U\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"30小时\", \"w\": 237, \"x\": 300, \"y\": 2690, \"z\": 11, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourOneValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"iXB258mA\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 220, \"x\": 92, \"y\": 2776, \"z\": 12, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"RFdxtV3Q\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),\", \"w\": 2294, \"x\": 92, \"y\": 2840, \"z\": 13, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"SYo92MD2\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 220, \"x\": 92, \"y\": 3140, \"z\": 14, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"VnlPK8QS\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),\", \"w\": 2294, \"x\": 92, \"y\": 3200, \"z\": 15, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"tfu6NS5P\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260706/2b410f1a090a5c8d.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:37:13', '2026-07-06 09:06:48', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (55, 2, '094b5d2a9ff800a8', '规划书V3.0-旧版第五页', 'store/preview/20260625/bca6791865ce739c.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 35, \"bgc\": \"#fafbfc\", \"key\": \"OmfR9ask\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-旧版第五页\", \"type\": \"png\", \"uuid\": \"094b5d2a9ff800a8\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段二】\", \"w\": 237, \"x\": 64, \"y\": 241, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3Xhn2aNy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—暑假\", \"w\": 2310, \"x\": 90, \"y\": 330, \"z\": 2, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"atEf5YZn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 313, \"y\": 464, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetTwoValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Hc8AWPzg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 92, \"y\": 464, \"z\": 4, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"90ZEpYJO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 92, \"y\": 632, \"z\": 5, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CqVIFGAu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 313, \"y\": 632, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourTwoValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4OH4wjzf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 92, \"y\": 690, \"z\": 7, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"u1vpKa0J\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 750, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jJsdNiER\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 92, \"y\": 1030, \"z\": 9, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UffXPmIW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 1080, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jiaMhOj1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段三】\", \"w\": 1900, \"x\": 64, \"y\": 1740, \"z\": 11, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"JzWocYvh\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—暑假\", \"w\": 2310, \"x\": 90, \"y\": 1820, \"z\": 12, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Izc0DHXl\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 92, \"y\": 1953, \"z\": 13, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"RBcGVxZD\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 313, \"y\": 1953, \"z\": 14, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetThreeValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"MuHUBhgC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 92, \"y\": 2100, \"z\": 15, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LgsxIEWI\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 313, \"y\": 2100, \"z\": 16, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourThreeValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CjpU4M38\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 92, \"y\": 2167, \"z\": 17, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"rOdRAbKD\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 2220, \"z\": 18, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"O3QlNFTW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 92, \"y\": 2499, \"z\": 19, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"r6iMNLtw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2549, \"z\": 20, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"1AjwOvjn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 56, \"s\": 40, \"t\": \"text\", \"v\": \"5\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 21, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"eu2FSxB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 63, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 2640, \"z\": 22, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"m2BzpikF\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 2690, \"z\": 23, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"QrHABvuO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 63, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 3070, \"z\": 24, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"k1IGj6fN\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 3130, \"z\": 25, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"aNG8O5ps\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 63, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 1170, \"z\": 26, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"75bD2Ekc\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 1230, \"z\": 27, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"v00UWKkb\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 63, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 1600, \"z\": 28, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"cLLzOBLH\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 1640, \"z\": 29, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"W1EiUeOv\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.4, \"preview\": \"store/preview/20260625/bca6791865ce739c.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:38:10', '2026-06-25 14:17:46', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (56, 2, 'e2bc34ebf20e6b22', '规划书V3.0-旧版第六页', 'store/preview/20260625/976c2ba5cc0f7cb1.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 36, \"bgc\": \"#fafbfc\", \"key\": \"1\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-旧版第六页\", \"type\": \"png\", \"uuid\": \"e2bc34ebf20e6b22\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段四】\", \"w\": 237, \"x\": 64, \"y\": 241, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3Xhn2aNy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—寒假\", \"w\": 2300, \"x\": 90, \"y\": 336, \"z\": 2, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"atEf5YZn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 333, \"y\": 484, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFourValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Hc8AWPzg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 112, \"y\": 484, \"z\": 4, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"90ZEpYJO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 112, \"y\": 632, \"z\": 5, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CqVIFGAu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 333, \"y\": 632, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFourValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4OH4wjzf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 112, \"y\": 718, \"z\": 7, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"u1vpKa0J\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时））\", \"w\": 2294, \"x\": 92, \"y\": 790, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jJsdNiER\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 112, \"y\": 1090, \"z\": 9, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UffXPmIW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 1160, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jiaMhOj1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"6\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 11, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"eu2FSxB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段五】\", \"w\": 237, \"x\": 64, \"y\": 1810, \"z\": 12, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"zogUrUYF\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—寒假\", \"w\": 2300, \"x\": 90, \"y\": 1890, \"z\": 13, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"puT1q2iX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 112, \"y\": 2043, \"z\": 14, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"KTflZRjB\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 333, \"y\": 2043, \"z\": 15, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFiveValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"g3BnL4Cq\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读\", \"w\": 217, \"x\": 112, \"y\": 1250, \"z\": 16, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pqiCmcNw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 1300, \"z\": 17, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fn1LUwnC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力\", \"w\": 217, \"x\": 112, \"y\": 1670, \"z\": 18, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"wBhB6RpQ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 1710, \"z\": 19, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"8MLCG9rZ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 112, \"y\": 2190, \"z\": 20, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"kGA0J1oe\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 333, \"y\": 2190, \"z\": 21, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFiveValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UfOVkXLX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 112, \"y\": 2257, \"z\": 22, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"D0qPRjeK\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时））\", \"w\": 2294, \"x\": 92, \"y\": 2310, \"z\": 23, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"MJCHaHGA\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 112, \"y\": 2599, \"z\": 24, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"hXNAvPzQ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2649, \"z\": 25, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"kS1hEJ9H\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读\", \"w\": 217, \"x\": 112, \"y\": 2750, \"z\": 26, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UlICKFDm\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 2810, \"z\": 27, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"meer5NqI\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力\", \"w\": 217, \"x\": 112, \"y\": 3190, \"z\": 28, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"gAgQ1lQX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"备注：课时安排灵活：根据学员基础与掌握进度动态调整，确保高效学习。实际课时按需增减，多退少补。\", \"w\": 2294, \"x\": 92, \"y\": 3230, \"z\": 29, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3wHioo6L\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.4, \"preview\": \"store/preview/20260625/976c2ba5cc0f7cb1.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:38:48', '2026-06-25 14:18:00', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (57, 2, '5725d6824b9a665a', '规划书V3.0-第九页', 'store/preview/20260625/cdd25ddef1e5624d.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 37, \"bgc\": \"#fafbfc\", \"key\": \"1\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第九页\", \"type\": \"png\", \"uuid\": \"5725d6824b9a665a\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"c\": \"#000000\", \"h\": 56, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/7ed56d748ffb42b8b38696608e51355e.png\", \"w\": 56, \"x\": 92, \"y\": 527, \"z\": 1, \"fn\": \"\", \"st\": 0, \"vd\": \"图片7GXuB1\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"IafdGsnh\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"课程规划原则\", \"w\": 300, \"x\": 177, \"y\": 527, \"z\": 2, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"y1S8wNUi\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 290, \"s\": 44, \"t\": \"text\", \"v\": \"   课程规划应以学员的实际能力为基础，而非单纯依赖年级。这种做法的优势在于能够更精准地满足学员的需求。通过科学的能力测评体系，可以细分学员的能力维度，如听、说、读、写等，打破年级壁垒，使得不同年级的学员能够在相同水平的课程中学习。此外，这种方法可以帮助学员在适合自己的难度下学习，从而提高学习的自信心和效果。\", \"w\": 2297, \"x\": 93, \"y\": 611, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Rgb8WRd2\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 371, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/b9ebf6be4acf4554b0914b1f41b6c286.png\", \"w\": 1623, \"x\": 429, \"y\": 1084, \"z\": 4, \"fn\": \"\", \"st\": 0, \"vd\": \"图片X2TB3S\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"BphjDOd7\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 48, \"s\": 48, \"t\": \"text\", \"v\": \" 2.1.目标分解原则\", \"w\": 490, \"x\": 92, \"y\": 1738, \"z\": 5, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LbL617rf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 1241, \"s\": 44, \"t\": \"text\", \"v\": \"①从规划与行动层面来看，拆解学习目标能够让学习者对整个学习过程有更清晰、更具条理的规划。当我们将总目标拆解为一个个具体的小目标，就如同在这片汪洋中树立起了一座座清晰的灯塔，为我们指明前进的方向。每个小目标都明确了具体的学习内容和时间节点，学习者可以根据这些小目标制定详细的学习计划，知道在什么时间该做什么事，大大增强了学习的计划性和执行力。这种清晰的规划还能帮助学习者合理分配时间和精力，避免因盲目学习而导致的时间浪费，从而显著提升学习效率。\\n②从心理层面而言，拆解学习目标有助于增强学习者的信心和成就感。当我们面对一个庞大而遥远的目标时，很容易在过程中产生焦虑和挫败感，因为在较长的时间内看不到明显的成果。而将目标拆解后，每完成一个小目标，都是一次小小的成功，都能给学习者带来积极的反馈和成就感。这种成就感就像一个个加油站，为学习者补充能量，让他们更有动力和信心继续前进。\\n③从学习效果的角度分析，目标拆解能够促进知识的系统化掌握和深入理解。当我们将一个大目标拆解成多个小目标时，实际上是将复杂的知识体系进行了分解。在逐个完成小目标的过程中，我们可以更细致地学习和理解每个部分的知识，避免因目标过大而导致的学习浮于表面。\\n④学习目标的拆解还能增强学习者应对变化和调整计划的能力。在学习过程中，难免会遇到各种突发情况或发现最初的目标设定存在不合理之处。当目标被拆解后，我们可以根据实际情况灵活调整其中的某个或某些小目标，而不会对整个\", \"w\": 2294, \"x\": 93, \"y\": 1829, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"bXY2Lpd3\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"9\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 7, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"J8EMu0gT\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 176, \"s\": 44, \"t\": \"text\", \"v\": \"备注：只学不会的，课时按基础弱学生估算。实力强则减少课时，多退少补。阶段课时根据学习效率、习惯等综合设定，随进度动态调整，确保高效提升\", \"w\": 2294, \"x\": 100, \"y\": 270, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ZPmcz7fJ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/cdd25ddef1e5624d.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:39:28', '2026-06-25 14:22:28', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (58, 2, 'bbc2338dc2fa2756', '规划书V3.0-第十页', 'store/preview/20260625/39db71ccae4445f1.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 38, \"bgc\": \"#fafbfc\", \"key\": \"0KWbGkSk\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十页\", \"type\": \"png\", \"uuid\": \"bbc2338dc2fa2756\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \" 2.2.学习顺序原则\", \"w\": 498, \"x\": 92, \"y\": 1416, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"C2Rsr3J4\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"    英语提升规划里，基础重要一切。英语提升百分之七十的问题在于单词，每个学生先过的是单词关，然后是短语关，再是语法关，再是阅读完型关，最后是听力写作关。这些学习内容先易后难，符合科学的学习规律，让学员更容易吸收。单词关是必过的一关，根据学员基础不同，也有不同的课程安排。基础弱先打地基；要解决英语信心，需要搞定同步课程；保持学科优势，直接安排超前课程。单词关先解决两会问题，也就是“会读英文 会认中文”，再解决三会“会读 会认 会写”，最后再解决四会“会读 会认 会写 会用”。沿着科学的学习路径，事半功倍。\", \"w\": 2294, \"x\": 93, \"y\": 1507, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"A0f3HLci\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 638, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/1a2a408a6ca84dd3bcaa19a78cb0f793.png\", \"w\": 1557, \"x\": 462, \"y\": 2159, \"z\": 3, \"fn\": \"\", \"st\": 0, \"vd\": \"图片EQx1Hf\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"sbitoJ8X\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 80, \"s\": 40, \"t\": \"text\", \"v\": \"10\", \"w\": 49, \"x\": 1228, \"y\": 3388, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"s2ZAhoHU\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 132, \"s\": 44, \"t\": \"text\", \"v\": \"学习计划造成太大的影响。\", \"w\": 2294, \"x\": 93, \"y\": 230, \"z\": 5, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 88, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"EzE6nG0h\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 642, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/bf9401fd9988486ab2ef8432cb0c3b93.png\", \"w\": 872, \"x\": 804, \"y\": 537, \"z\": 6, \"fn\": \"\", \"st\": 0, \"vd\": \"图片FzTNAZ\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"11IMdaUO\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/39db71ccae4445f1.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:39:55', '2026-06-25 14:23:06', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (59, 2, '3e85b1fcd66cc4e3', '规划书V3.0-第十一页', 'store/preview/20260707/205af2fe3cd47e64.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 39, \"bgc\": \"#fafbfc\", \"key\": \"0KWbGkSk\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十一页\", \"type\": \"png\", \"uuid\": \"3e85b1fcd66cc4e3\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"c\": \"#000000\", \"h\": 482, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/3b14f862d445466392a64336a25a4175.png\", \"w\": 1255, \"x\": 613, \"y\": 1776, \"z\": 1, \"fn\": \"\", \"st\": 0, \"vd\": \"图片gP6EBP\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"oOsuZRVa\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"第二阶段: 句型与简单对话\", \"w\": 1900, \"x\": 92, \"y\": 2494, \"z\": 2, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"JqNfaHQv\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"· 目标: 能够运用基础词汇进行简单对话。\\n· 内容:学习常用句型（如问候、介绍等）。进行简单的对话练习，增强口语表达能力。结合游戏和活动，提高学习兴趣。\\n· 学习常用句型（如问候、介绍等）。\\n· 进行简单的对话练习，增强口语表达能力。\\n\", \"w\": 2294, \"x\": 92, \"y\": 2573, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanFive\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"cijJNEHj\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"11\", \"w\": 50, \"x\": 1228, \"y\": 3388, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"cedUoLrY\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"第一阶段：基础词汇和谐音训练\", \"w\": 1900, \"x\": 92, \"y\": 1002, \"z\": 5, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"EKsIDulC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 528, \"s\": 44, \"t\": \"text\", \"v\": \"· 目标: 建立基本的词汇量，提高单词记忆能力。\\n· 内容:学习常用词汇（如家庭、学校、动物等）。语音训练，帮助学员掌握正确的发音。使用记忆法（如联想记忆）来加深对词汇的记忆。\\n· 学习常用词汇（如家庭、学校、动物等）。\\n· 语音训练，帮助学员掌握正确的发音。\\n· 使用记忆法（如联想记忆）来加深对词汇的记忆。\\n\", \"w\": 2294, \"x\": 92, \"y\": 1081, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanThree\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pLlF9ojK\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 80, \"s\": 44, \"t\": \"text\", \"v\": \"现实掌握水平: 零起点\", \"w\": 2294, \"x\": 93, \"y\": 824, \"z\": 7, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"actualLevel\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"nA6w4k49\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 80, \"s\": 44, \"t\": \"text\", \"v\": \"记忆类型: 记得慢，忘得快\", \"w\": 2294, \"x\": 93, \"y\": 910, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"memoryType\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"sFsZU1UO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 130, \"s\": 44, \"t\": \"text\", \"v\": \"试课词库: 小学高级体验词库\", \"w\": 2294, \"x\": 93, \"y\": 690, \"z\": 9, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyBooks\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"N4HvHbU5\", \"wrap\": true, \"angle\": 0, \"active\": true, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"词汇水平: 小学高级体验词库和小学较高水平\", \"w\": 2294, \"x\": 93, \"y\": 590, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"bookLevel\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"al5hxiYu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"年级: 小学五六年级\", \"w\": 2294, \"x\": 93, \"y\": 490, \"z\": 11, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grade\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"zZLyYgfS\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 48, \"s\": 48, \"t\": \"text\", \"v\": \"学员信息分析\", \"w\": 1900, \"x\": 92, \"y\": 390, \"z\": 12, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4lW3rqUV\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 50, \"t\": \"text\", \"v\": \"课程规划原则\", \"w\": 1900, \"x\": 162, \"y\": 280, \"z\": 13, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"xB0cRyuy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 56, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/7ed56d748ffb42b8b38696608e51355e.png\", \"w\": 53, \"x\": 92, \"y\": 280, \"z\": 14, \"fn\": \"\", \"st\": 0, \"vd\": \"图片MCxkss\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"8laJfSl2\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.29, \"preview\": \"store/preview/20260707/205af2fe3cd47e64.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:40:56', '2026-07-07 14:49:22', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (60, 2, '00651cf71903df07', '规划书V3.0-第十二页', 'store/preview/20260625/02acd9c7ae60eb9e.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 40, \"bgc\": \"#fafbfc\", \"key\": \"0KWbGkSk\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十二页\", \"type\": \"png\", \"uuid\": \"00651cf71903df07\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"第三阶段: 阅读与理解\", \"w\": 1900, \"x\": 92, \"y\": 1162, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanSix\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"i6cAbDLB\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 880, \"s\": 44, \"t\": \"text\", \"v\": \"· 目标: 能够运用基础词汇进行简单对话。\\n· 内容:学习常用句型（如问候、介绍等）。进行简单的对话练习，增强口语表达能力。结合游戏和活动，提高学习兴趣。\\n· 学习常用句型（如问候、介绍等）。\\n· 进行简单的对话练习，增强口语表达能力。\\n· 结合游戏和活动，提高学习兴趣。\\n· 时长: 8周，每周2次课程，每次1小时。\\n· 学习常用句型（如问候、介绍等）。\\n· 进行简单的对话练习，增强口语表达能力。\\n· 结合游戏和活动，提高学习兴趣。\", \"w\": 2294, \"x\": 92, \"y\": 1261, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanSeven\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"q1AzCbAK\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 634, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/26c64f21b87c4243981e65ebef9a2d4e.png\", \"w\": 1169, \"x\": 656, \"y\": 2354, \"z\": 3, \"fn\": \"\", \"st\": 0, \"vd\": \"图片cCTqVr\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"avlZkbMi\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"12\", \"w\": 48, \"x\": 1228, \"y\": 3388, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Tj9yCHDV\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 575, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/176c67b0b523464b90db0f84edc774fb.png\", \"w\": 903, \"x\": 789, \"y\": 251, \"z\": 5, \"fn\": \"\", \"st\": 0, \"vd\": \"图片Ludpi9\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"rP68B1wL\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/02acd9c7ae60eb9e.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:41:32', '2026-06-25 14:24:11', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (61, 2, 'ea08739534d42e0d', '规划书V3.0-第十三页', 'store/preview/20260625/0b36c9b355a4a7fc.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 41, \"bgc\": \"#fafbfc\", \"key\": \"0KWbGkSk\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十三页\", \"type\": \"png\", \"uuid\": \"ea08739534d42e0d\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"c\": \"#000000\", \"h\": 541, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/d324e85bca214abab8b1c1d150385e36.png\", \"w\": 1240, \"x\": 620, \"y\": 1441, \"z\": 1, \"fn\": \"\", \"st\": 0, \"vd\": \"图片9AjhaD\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"9zies4C7\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"第五阶段:综合应用\", \"w\": 1900, \"x\": 92, \"y\": 2219, \"z\": 2, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanTen\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"RB5HliRb\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 880, \"s\": 44, \"t\": \"text\", \"v\": \"· 目标: 能够在真实情境中运用所学知识。\\n· 内容:进行综合性的语言活动，如演讲、讨论等。复习之前所学内容，确保知识的巩固与应用。设置模拟情境，提高学员的应变能力。\\n· 进行综合性的语言活动，如演讲、讨论等。\\n· 复习之前所学内容，确保知识的巩固与应用。\\n· 设置模拟情境，提高学员的应变能力。\\n· 时长: 8周，每周2次课程，每次1小时。\\n· 进行综合性的语言活动，如演讲、讨论等。\\n· 复习之前所学内容，确保知识的巩固与应用。\\n· 设置模拟情境，提高学员的应变能力。\", \"w\": 2294, \"x\": 93, \"y\": 2318, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanEleven\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"8p9uc7tF\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"通过这样的课程规划，学员可以在逐步提升中建立自信，夯实英语基础，为未来的学习打下良好的基础。\", \"w\": 2293, \"x\": 93, \"y\": 3230, \"z\": 4, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"文字aQAs3u\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"iNSdZFjj\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"13\", \"w\": 48, \"x\": 1228, \"y\": 3388, \"z\": 5, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LlAKuwLH\", \"wrap\": true, \"angle\": 0, \"active\": true, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 880, \"s\": 44, \"t\": \"text\", \"v\": \"· 目标: 提高听力理解能力，增强口语表达。\\n· 内容:听力训练，包括听简单对话和故事。进行角色扮演和情景对话练习。\\n通过小组活动，提高口语表达的自信心。\\n· 听力训练，包括听简单对话和故事。\\n· 进行角色扮演和情景对话练习。\\n· 通过小组活动，提高口语表达的自信心。\\n· 时长: 8周，每周2次课程，每次1小时。\\n· 听力训练，包括听简单对话和故事。\\n· 进行角色扮演和情景对话练习。\\n· 通过小组活动，提高口语表达的自信心。\", \"w\": 2294, \"x\": 93, \"y\": 344, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanNine\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"GfVNuH6z\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"第四阶段:听力与口语提升\", \"w\": 1900, \"x\": 92, \"y\": 245, \"z\": 7, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"englishPlanEight\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LITrjXJM\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/0b36c9b355a4a7fc.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:41:34', '2026-06-25 14:24:27', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (62, 2, '5c54b5bf627e8892', '规划书V3.0-第十四页', 'store/preview/20260707/de8af00018461638.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 42, \"bgc\": \"#fafbfc\", \"key\": \"0KWbGkSk\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十四页\", \"type\": \"png\", \"uuid\": \"5c54b5bf627e8892\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"c\": \"#000000\", \"h\": 56, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/7ed56d748ffb42b8b38696608e51355e.png\", \"w\": 56, \"x\": 92, \"y\": 1130, \"z\": 1, \"fn\": \"\", \"st\": 0, \"vd\": \"图片xRS7iq\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"WUdKlBHy\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"课程规划\", \"w\": 196, \"x\": 180, \"y\": 1130, \"z\": 2, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"XvOrQVDX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 1496, \"s\": 44, \"t\": \"text\", \"v\": \"   单词速记：筑牢语言根基的底层工程，构建全学段词库网络，实现「音 - 形 - 义 - 复」四维解码。渗透语法：构建语言逻辑的神经网络，提升做题能力，实现「语法知识→解题能力→语言输出」的三阶跃迁。\\n   渗透语法：构建语言逻辑的神经网络，提升做题能力，实现「语法知识→解题能力→语言输出」的三阶跃迁。\\n   超级阅读：培养学术思维的核心阵地，达到快速提升效果，打造「解决实际应用能力 + 跨文化理解 + 批判性思维」的三维能力模型。\\n   全能听力：突破语言输入的最后一公里，构建「语音识别→语义理解→语境推理」的闭环能力链以上四大模块学习中，口语全模块渗透，通过「输入（听读）- 内化（学练）-输出（说写）」的完整学习链路确保效果。\\n   拼读超人：打通英文单词音形对应底层逻辑，实现见词能读、听音能写；借鉴汉语拼音学习逻辑搭建英语拼读体系，降低入门门槛，零基础也能自主认读、拼写单词，夯实单词速记前置基础。\\n   考试超人：中高考应试提分专项阵地，深挖命题底层规律，按初高中考纲完整拆解听力、单选、完形、阅读、语法填空、书面表达全题型专属解题技巧。搭建「题型识别→考点定位→秒杀技巧→复盘」标准化应试链路，实现会做的题快速拿分、难题巧用方法稳分，系统性压缩答题时长、降低主观失分。\\n   思维写作：搭建书面输出的标准化得分体系，落地黄金六步法（审 - 列 - 译 - 写 - 连 - 仿） 完整写作闭环：审题精准锁定写作核心、列提纲搭建文章逻辑、翻译核心词汇短语夯实表达、输出高分句型升级文采、连字成句连句成段保证行文流畅、同类话题仿写巩固复用。实现「不会写→写得出→写得好→拿高分」四层写作能力跃升。\\n   少儿分级阅读：让孩子爱上阅读，自信开口表达! 敢于开口朗读短句、流利朗读短句、读懂简单情节、能梳理故事脉络,适配课内学习，可拆解篇章逻辑、读懂多题材文本，实现全题材自主阅读。\\n\", \"w\": 2294, \"x\": 92, \"y\": 1229, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"6dhvEeFf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"14\", \"w\": 48, \"x\": 1216, \"y\": 3388, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"uMFdUmyL\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 653, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/6911f295177240e99b47889aa9e9226a.png\", \"w\": 1465, \"x\": 508, \"y\": 251, \"z\": 5, \"fn\": \"\", \"st\": 0, \"vd\": \"图片NDEn7j\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"uj3tqV3x\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260707/de8af00018461638.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:41:41', '2026-07-07 08:58:05', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (63, 2, '2ed372b100d8f9be', '规划书V3.0-第十五页', 'store/preview/20260625/1aceedb6459b9d84.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 43, \"bgc\": \"#fafbfc\", \"key\": \"0KWbGkSk\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十五页\", \"type\": \"png\", \"uuid\": \"2ed372b100d8f9be\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"center\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 60, \"t\": \"text\", \"v\": \"第三章  高效学习计划表\", \"w\": 2480, \"x\": 0, \"y\": 225, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"yHLIHxBe\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 267, \"s\": 45, \"t\": \"text\", \"v\": \"   家长您好！艾宾浩斯遗忘曲线显示，知识24小时内遗忘最快。每周3次及以上的高频学习，能让知识快速扎根，孩子英语听说能力提升幅度比低频学习高40%！及时复习同样关键，及时的复习能让知识吸收率提升60%。短期高频学习像闯关游戏，轻松高效；战线拉长则像重新 “开荒”，易疲惫且效果差。建议保证上课频率，助力孩子高效学习！\", \"w\": 2293, \"x\": 96, \"y\": 410, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"DMQbOY5x\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 482, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/7110a1c02f484b4bb015899e74e0093f.png\", \"w\": 853, \"x\": 813, \"y\": 1333, \"z\": 3, \"fn\": \"\", \"st\": 0, \"vd\": \"图片rNfb8T\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"7xpQAMTW\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"center\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 60, \"t\": \"text\", \"v\": \"第四章  四大模块\", \"w\": 2480, \"x\": 0, \"y\": 2145, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UW0lFCAr\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 766, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/182b10bf69b14e8ca6576b2fb02c0e27.png\", \"w\": 781, \"x\": 849, \"y\": 2402, \"z\": 5, \"fn\": \"\", \"st\": 0, \"vd\": \"图片ZxRE2F\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"ozOiBYi7\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"15\", \"w\": 48, \"x\": 1216, \"y\": 3388, \"z\": 6, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CDqVPiKL\", \"wrap\": true, \"angle\": 0, \"active\": true, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 48, \"t\": \"text\", \"v\": \"上课规划（每周/小时）：\", \"w\": 1000, \"x\": 92, \"y\": 726, \"z\": 7, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UeCG6F94\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"每周2～3小时，暑假集中突击（短期高效出效果）\", \"w\": 978, \"x\": 92, \"y\": 817, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"classPlan\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"OwxDsuXn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 48, \"t\": \"text\", \"v\": \"复习规划（每天）：\", \"w\": 1000, \"x\": 92, \"y\": 937, \"z\": 9, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ruguXOGb\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 96, \"s\": 44, \"t\": \"text\", \"v\": \"每天1对1抗遗忘复习\", \"w\": 978, \"x\": 92, \"y\": 1028, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"reviewPlan\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"7lbmwp4O\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/1aceedb6459b9d84.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:41:52', '2026-06-25 14:25:00', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (64, 2, '048531417dd7c37c', '规划书V3.0-第十六页', 'store/preview/20260625/779dad29e7cec816.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 44, \"bgc\": \"#fafbfc\", \"key\": \"2\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十六页\", \"type\": \"png\", \"uuid\": \"048531417dd7c37c\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"二、合理规划时间\", \"w\": 1200, \"x\": 121, \"y\": 979, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4DWXKenU\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"    科学的时间规划能够显著提高学习效率。研究表明，每周保证3次以上的学习频率，有助于巩固记忆和提高语言技能。对于五年级学生来说，他们的日常安排可能包括学校课程、课外活动和家庭作业，因此，需要灵活调整学习时间。\\n    家长可以与孩子一起制定学习计划，每周至少安排三次30分钟到1小时的英语学习时间。可以根据孩子的课外活动和家庭作业的安排，选择合适的时间段，例如周末的上午或放学后的时间。此外，利用碎片时间也很重要，比如每天的上下学路上，可以利用手机应用进行英语听力练习。\", \"w\": 2290, \"x\": 98, \"y\": 1066, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessFive\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"BnzxXVbe\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"三、定期复习回顾\", \"w\": 1200, \"x\": 119, \"y\": 1531, \"z\": 3, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessSix\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Mo94Oy9T\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"   根据21天抗遗忘的原则，定期复习能够有效巩固学生的记忆。在学习新知识后，家长可以帮助孩子制定复习计划，确保他们在第1、2、3、5、7、9、12、14、17、21天进行复习。可以使用复习卡片或在线测验工具，帮助孩子自测和巩固记忆。\\n   此外，家长可以创造一个轻松的复习环境，让孩子在愉悦的氛围中复习。利用游戏、歌曲等形式进行复习，可以提高孩子的参与感和积极性，从而增强复习的效果。\", \"w\": 2290, \"x\": 96, \"y\": 1622, \"z\": 4, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessSeven\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"zjx7FqCR\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"四、保持学习动力\", \"w\": 1200, \"x\": 119, \"y\": 2094, \"z\": 5, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessEight\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"WllaWx3S\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"   根据21天抗遗忘的原则，定期复习能够有效巩固学生的记忆。在学习新知识后，家长可以帮助孩子制定复习计划，确保他们在第1、2、3、5、7、9、12、14、17、21天进行复习。可以使用复习卡片或在线测验工具，帮助孩子自测和巩固记忆。\\n   此外，家长可以创造一个轻松的复习环境，让孩子在愉悦的氛围中复习。利用游戏、歌曲等形式进行复习，可以提高孩子的参与感和积极性，从而增强复习的效果。\", \"w\": 2290, \"x\": 92, \"y\": 2185, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessNine\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"w4zkpK5e\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"课外英语阅读建议\", \"w\": 1200, \"x\": 96, \"y\": 2657, \"z\": 7, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pSXVR93N\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"一、新课标的课外阅读要求\", \"w\": 1200, \"x\": 120, \"y\": 2756, \"z\": 8, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jUGd67C6\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 450, \"s\": 44, \"t\": \"text\", \"v\": \"   根据新课标的要求，高三学生应在课外阅读中达到一定的深度与广度。具体来说，高三学生应能阅读原版英文书籍、文学作品及各类英语报刊，培养较强的阅读理解能力和批判性思维能力。同时，要求学生能够分析和评论所读材料，形成自己的观点。课外阅读应包括经典文学、现代小说以及相关主题的非小说类读物，以拓宽学生的视野和提升其语言能力。\", \"w\": 2294, \"x\": 92, \"y\": 2844, \"z\": 9, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readThree\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"gqcsPgg8\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"16\", \"w\": 48, \"x\": 1216, \"y\": 3388, \"z\": 10, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"lW8ociyQ\", \"wrap\": true, \"angle\": 0, \"active\": true, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 440, \"s\": 44, \"t\": \"text\", \"v\": \"    对于小学五年级的学员来说，严格按照排课表上课，不轻易请假，对于英语学习至关重要。首先，规律的学习时间帮助学生建立学习习惯，使他们在心理上和生理上都为学习做好准备。家长可以通过制定固定的学习日程，确保孩子每天都有一定的时间来复习和预习。同时，家长应该与孩子沟通，让他们理解按时上课的重要性，以及缺课可能带来的学习困难。为了确保学员能够坚持执行学习计划，家长可以每周设置一次家庭会议，讨论学习进度和遇到的问题。通过这种方式，不仅可以增强孩子的责任感，还可以帮助家长及时发现并解决问题，提高学习的连贯性和有效性。\", \"w\": 2290, \"x\": 96, \"y\": 507, \"z\": 11, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessThree\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"OpQLerGo\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 50, \"t\": \"text\", \"v\": \"完善英语学习规划 - 学习过程管理部分\", \"w\": 1200, \"x\": 121, \"y\": 280, \"z\": 12, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pOjQTjoB\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 48, \"s\": 48, \"t\": \"text\", \"v\": \"一、基础词汇和谐音训练\", \"w\": 1200, \"x\": 121, \"y\": 420, \"z\": 13, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"studyProcessTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"XIAMMoNq\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/779dad29e7cec816.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:42:03', '2026-06-25 14:25:19', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (65, 2, 'f323880e927e538c', '规划书V3.0-第十七页', 'store/preview/20260625/d807250d0db48892.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 45, \"bgc\": \"#fafbfc\", \"key\": \"xFJJLO3B\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十七页\", \"type\": \"png\", \"uuid\": \"f323880e927e538c\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"四、 制定阅读计划\", \"w\": 391, \"x\": 119, \"y\": 1129, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readEight\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"qbyBmaU3\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"制定合理的阅读计划是关键。建议学生每周安排固定的阅读时间，比如每天晚上1小时进行课外阅读。在周末，可以安排较长的阅读时间，进行深度阅读。需要注意的是，学生应避开考试复习的高峰期，保持阅读的持续性和规律性。另外，学生可以记录每本书的阅读进度和心得，帮助自己更好地掌握所读内容。\", \"w\": 2294, \"x\": 92, \"y\": 1220, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readNine\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"hpJ0Ll0i\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"五、 阅读方法指导\", \"w\": 391, \"x\": 119, \"y\": 1528, \"z\": 3, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readTen\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ckFeGZ0W\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 247, \"s\": 44, \"t\": \"text\", \"v\": \"    有效的阅读方法可以极大提高孩子的阅读效果。家长可以教授孩子一些基本的阅读技巧，如快速浏览、划重点等。同时，鼓励孩子在阅读后进行总结和讨论，增强他们的理解能力。可以定期组织家庭阅读分享会，让孩子与家人分享他们的阅读体验，这不仅增强了他们的表达能力，也提高了他们的阅读兴趣。\", \"w\": 2294, \"x\": 92, \"y\": 1619, \"z\": 4, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readEleven\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"GOcrjCXf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"17\", \"w\": 48, \"x\": 1216, \"y\": 3388, \"z\": 5, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"PXzdylQl\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 1280, \"s\": 42, \"t\": \"text\", \"v\": \"《To Kill a Mockingbird》、《1984》、《Pride and Prejudice》、《The Great Gatsby》、《Brave New World》、《Wuthering Heights》、《Jane Eyre》、《Moby Dick》、《The Catcher in the Rye》、《The Picture of Dorian Gray》、《The Chronicles of Narnia》、《Harry Potter series》、《The Hobbit》、《Lord of the Flies》、《Animal Farm》、《The Fault in Our Stars》、《Little Women》、《The Alchemist》、《The Kite Runner》、《The Bell Jar》、《Life of Pi》、《The Secret Garden》、《The Grapes of Wrath》、《Fahrenheit 451》、《Great Expectations》、《A Tale of Two Cities》、《The Adventures of Huckleberry Finn》、《The Diary of a Young Girl》、《The Outsiders》、《The Glass Castle》、《The Perks of Being a Wallflower》、《The Road》、《The Lovely Bones》、《Cloud Atlas》、《The Help》、《The Immortal Life of Henrietta Lacks》、《Educated》、《The Night Circus》、《The Book Thief》、《Eleanor Oliphant Is Completely Fine》、《The Things They Carried》、《The Sun Also Rises》、《Where the Crawdads Sing》、《The Brief Wondrous Life of Oscar Wao》、《The Ocean at the End of the Lane》、《Station Eleven》、《The Underground Railroad》、《A Man Called Ove》、《The Light We Lost》、《The Nightingale》、《Before the Fall》\", \"w\": 2300, \"x\": 92, \"y\": 2101, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readFourteen\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"57iW5L1W\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"六、 课外读物推荐\", \"w\": 391, \"x\": 119, \"y\": 1928, \"z\": 7, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readTwelve\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ExqISPlu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"以下是100本适合小学五年级学员的课外读物推荐\", \"w\": 2294, \"x\": 92, \"y\": 1999, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readThirteen\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"1ckOwYPZ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 67, \"s\": 48, \"t\": \"text\", \"v\": \"三、 选择阅读材料\", \"w\": 391, \"x\": 120, \"y\": 636, \"z\": 9, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readSix\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"2alTYMCA\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"在选择课外阅读材料时，可以推荐一些适合高三学生的原版书籍和英语报刊杂志。例如，《了不起的狐狸爸爸》适合培养学生的想象力，而《1984》则能够让学生思考社会问题。除此之外，报刊如《The Economist》和《TIME》不仅提供时事新闻，还能帮助学生提升对复杂文章的理解能力。这些材料不仅能够增强学生的语言能力，还能拓宽他们的视野，提升思辨能力。\", \"w\": 2294, \"x\": 100, \"y\": 730, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readSeven\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3ap7GpCF\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"二、 确定课外阅读目标\", \"w\": 1900, \"x\": 120, \"y\": 242, \"z\": 11, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"i5QolHVy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"   在选择阅读材料时，家长可以推荐一些原版书籍和英语报刊杂志。例如，可以推荐《神奇树屋》系列，这些书籍不仅情节吸引人，而且语言相对简单，适合五年级学生。此外，英语儿童杂志，如《National Geographic Kids》，也可以作为课外阅读的好选择，它们既有趣又富有知识性，能够拓宽孩子的视野。\", \"w\": 2294, \"x\": 93, \"y\": 333, \"z\": 12, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readFive\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"GACJlYZW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/d807250d0db48892.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:42:06', '2026-06-25 14:25:41', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (66, 2, '74b0e6d37ca16bb7', '规划书V3.0-第十八页', 'store/preview/20260625/f362d8bdcad35ff2.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 46, \"bgc\": \"#fafbfc\", \"key\": \"zi5PUTMa\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-第十八页\", \"type\": \"png\", \"uuid\": \"74b0e6d37ca16bb7\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 50, \"s\": 50, \"t\": \"text\", \"v\": \"完善英语学习规划-家校协作与心理支持部分\", \"w\": 1900, \"x\": 92, \"y\": 280, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"waiFJ5mh\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"18\", \"w\": 48, \"x\": 1216, \"y\": 3388, \"z\": 2, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"HEKSE64E\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"c\": \"#000000\", \"h\": 481, \"s\": 30, \"t\": \"image\", \"v\": \"https://document.dxznjy.com/course/8d1ecb6edcd142b6b0f19efbca8fcd37.png\", \"w\": 1296, \"x\": 562, \"y\": 2467, \"z\": 3, \"fn\": \"\", \"st\": 0, \"vd\": \"图片1UGzGo\", \"vs\": 0, \"bgc\": \"\", \"bool\": false, \"lock\": false, \"name\": \"图片\", \"uuid\": \"GBbOaIq6\", \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 48, \"t\": \"text\", \"v\": \"一、已为学员制定长期英语学习规划\", \"w\": 1900, \"x\": 119, \"y\": 420, \"z\": 4, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"0pT9xclc\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 540, \"s\": 44, \"t\": \"text\", \"v\": \"    及时互通学员信息是家校协作的基础，有助于双方全面了解学员学习、心理状态，形成教育合力。高中阶段学习压力大、节奏快，学员易出现学习波动与心理问题，信息滞后会导致教育不及时、策略不精准。通过多种方式实现高效信息互通。建立家校沟通群，教师每日分享学员课堂表现、作业情况、学习任务；每周发布学习周报，总结本周学习重点、测试成绩、存在问题；每月召开线上或线下家长会，深入交流学员学习进度、心理变化，共同制定教育计划。同时，利用学习管理平台，家长可随时查看学员成绩、作业提交情况、考勤记录等数据，及时与教师沟通。\", \"w\": 2294, \"x\": 95, \"y\": 495, \"z\": 5, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportThree\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pAaF248T\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 48, \"t\": \"text\", \"v\": \"二、家长要配合校方进行监督\", \"w\": 1900, \"x\": 119, \"y\": 1079, \"z\": 6, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"7m3LjhCs\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 540, \"s\": 44, \"t\": \"text\", \"v\": \"    家长配合校方监督是学员养成良好学习习惯、提升学习效果的重要保障。在学习时间管理上，家长督促学员合理安排课余时间，避免沉迷电子产品、娱乐活动，确保完成学习任务；在作业完成方面，检查作业完成质量，关注书写、答题规范，鼓励独立思考，对敷衍了事行为及时纠正。监督学员复习与预习，提醒按计划复习知识点，预习新课内容；关注学习资料准备，协助购买教材、辅导资料、课外读物；鼓励学员参加英语学习活动，如英语竞赛、演讲比赛、英语角，提升学习兴趣与综合能力。\", \"w\": 2294, \"x\": 95, \"y\": 1150, \"z\": 7, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportFive\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pPZrMYrn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 48, \"t\": \"text\", \"v\": \"三、家长引导学员学习意愿度\", \"w\": 1900, \"x\": 119, \"y\": 1734, \"z\": 8, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportSix\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"DPHJAtq6\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 628, \"s\": 44, \"t\": \"text\", \"v\": \"    高中阶段学习任务重，部分学员会产生厌学、逃避情绪，家长需正确引导学习意愿度。首先，了解学员兴趣爱好，将其与英语学习结合。若学员喜欢音乐，推荐英文歌曲、音乐类英语节目；喜欢电影，引导观看英文原版电影，阅读电影英文介绍、影评。其次，帮助学员明确学习目标与意义，将英语学习与未来职业规划、大学专业选择、个人发展联系起来，激发内在学习动力。再者，营造良好家庭学习氛围，家长以身作则，减少娱乐活动干扰，多陪伴学习，如一起阅读英文书籍、讨论英语问题。当学员遇到困难挫折时，给予理解支持，鼓励坚持，帮助调整心态，积极面对学习挑战，配合校方学习安排，共同促进学员成长进步。\", \"w\": 2294, \"x\": 95, \"y\": 1805, \"z\": 9, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"supportSeven\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"tn8otyQh\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.3, \"preview\": \"store/preview/20260625/f362d8bdcad35ff2.png\", \"quality\": 80}',
        NULL, '2026-06-23 21:42:09', '2026-06-25 14:25:58', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (67, 2, '1504625d3a5fdd53', '规划书V3.0-新版第五页', 'store/preview/20260625/2f4ddaff15b90f06.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 47, \"bgc\": \"#fafbfc\", \"key\": \"6\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-新版第五页\", \"type\": \"png\", \"uuid\": \"1504625d3a5fdd53\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段二】\", \"w\": 237, \"x\": 64, \"y\": 1925, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3Xhn2aNy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—暑假\", \"w\": 2310, \"x\": 92, \"y\": 2025, \"z\": 2, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"atEf5YZn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 313, \"y\": 2160, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetTwoValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Hc8AWPzg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 92, \"y\": 2160, \"z\": 4, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"90ZEpYJO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 92, \"y\": 2286, \"z\": 5, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CqVIFGAu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 313, \"y\": 2286, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourTwoValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4OH4wjzf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 92, \"y\": 2377, \"z\": 7, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"u1vpKa0J\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 2447, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jJsdNiER\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 92, \"y\": 2740, \"z\": 9, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UffXPmIW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 2810, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jiaMhOj1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 56, \"s\": 40, \"t\": \"text\", \"v\": \"5\", \"w\": 24, \"x\": 1228, \"y\": 3388, \"z\": 11, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"eu2FSxB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 63, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 2930, \"z\": 12, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"75bD2Ekc\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 3000, \"z\": 13, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"v00UWKkb\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 990, \"z\": 14, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"iMoPLzT8\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"拼读超人：\", \"w\": 217, \"x\": 92, \"y\": 920, \"z\": 15, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"33S2IHiO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"考试超人：\", \"w\": 217, \"x\": 92, \"y\": 1110, \"z\": 16, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"zfVwU0Uu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 90, \"y\": 1180, \"z\": 17, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"cK7bcjuf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"思维写作：\", \"w\": 217, \"x\": 92, \"y\": 1300, \"z\": 18, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"tpHMrlso\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 82, \"y\": 1370, \"z\": 19, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Y7PDkjQq\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 84, \"y\": 1560, \"z\": 20, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"vDqjPXYx\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"少儿分级阅读：\", \"w\": 360, \"x\": 84, \"y\": 1490, \"z\": 21, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"SAyS0nTB\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 730, \"z\": 22, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"IYTrAIos\", \"wrap\": true, \"angle\": 0, \"active\": true, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 800, \"z\": 23, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"EffAEh8p\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),【2025】总部版大学阅读20(20小时),\", \"w\": 2294, \"x\": 92, \"y\": 340, \"z\": 24, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseOneValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fCWiH1Ps\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 270, \"z\": 25, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseOne\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"JJhNgajE\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.4, \"preview\": \"store/preview/20260625/2f4ddaff15b90f06.png\", \"quality\": 80}',
        NULL, '2026-06-25 10:03:22', '2026-06-25 18:58:06', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (68, 2, '702a1612a6415ba8', '规划书V3.0-新版第六页', 'store/preview/20260625/2b1b47b853d12edf.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 48, \"bgc\": \"#fafbfc\", \"key\": \"8\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-新版第六页\", \"type\": \"png\", \"uuid\": \"702a1612a6415ba8\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段三】\", \"w\": 237, \"x\": 70, \"y\": 1505, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3Xhn2aNy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—寒假\", \"w\": 2300, \"x\": 92, \"y\": 1605, \"z\": 2, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"atEf5YZn\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 313, \"y\": 1740, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetThreeValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Hc8AWPzg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 92, \"y\": 1740, \"z\": 4, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"90ZEpYJO\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 92, \"y\": 1866, \"z\": 5, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"CqVIFGAu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 313, \"y\": 1866, \"z\": 6, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourThreeValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4OH4wjzf\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 92, \"y\": 1957, \"z\": 7, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"u1vpKa0J\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时））\", \"w\": 2294, \"x\": 92, \"y\": 2027, \"z\": 8, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jJsdNiER\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 92, \"y\": 2320, \"z\": 9, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UffXPmIW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 2390, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jiaMhOj1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"6\", \"w\": 24, \"x\": 1228, \"y\": 3410, \"z\": 11, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"eu2FSxB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 2510, \"z\": 12, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pqiCmcNw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 2580, \"z\": 13, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fn1LUwnC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 2940, \"z\": 14, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"wBhB6RpQ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 3010, \"z\": 15, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"8MLCG9rZ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"拼读超人：\", \"w\": 217, \"x\": 92, \"y\": 3130, \"z\": 16, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"c4fgltMg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 3200, \"z\": 17, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"L4TZ1VYU\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"考试超人：\", \"w\": 217, \"x\": 92, \"y\": 650, \"z\": 18, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fc4HRKyN\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 720, \"z\": 19, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"dZjTMC83\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"思维写作：\", \"w\": 217, \"x\": 92, \"y\": 840, \"z\": 20, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"cs7Cha0i\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 910, \"z\": 21, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"RMUBRqIR\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"少儿分级阅读：\", \"w\": 370, \"x\": 92, \"y\": 1030, \"z\": 22, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"uN3UK0z6\", \"wrap\": true, \"angle\": 0, \"active\": true, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 1100, \"z\": 23, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"w1ZzABZZ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 270, \"z\": 24, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"64QtMvaw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 340, \"z\": 25, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"xMTWBbHC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"拼读超人：\", \"w\": 217, \"x\": 92, \"y\": 460, \"z\": 26, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingTwo\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"rzgyMUIb\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 530, \"z\": 27, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingTwoValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"RPSxI2WP\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.4, \"preview\": \"store/preview/20260625/2b1b47b853d12edf.png\", \"quality\": 80}',
        NULL, '2026-06-25 10:06:10', '2026-06-25 18:44:53', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (69, 2, 'bc52289f5745106b', '规划书V3.0-新版第七页', 'store/preview/20260625/f5754b21b7852221.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 49, \"bgc\": \"#fafbfc\", \"key\": \"4\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-新版第七页\", \"type\": \"png\", \"uuid\": \"bc52289f5745106b\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 92, \"y\": 1685, \"z\": 1, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"UffXPmIW\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 1745, \"z\": 2, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jiaMhOj1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"7\", \"w\": 24, \"x\": 1228, \"y\": 3410, \"z\": 3, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"eu2FSxB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 1865, \"z\": 4, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"pqiCmcNw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 1935, \"z\": 5, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fn1LUwnC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 2370, \"z\": 6, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"wBhB6RpQ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2440, \"z\": 7, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"8MLCG9rZ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"拼读超人：\", \"w\": 217, \"x\": 92, \"y\": 2560, \"z\": 8, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"c4fgltMg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2630, \"z\": 9, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"L4TZ1VYU\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"考试超人：\", \"w\": 217, \"x\": 92, \"y\": 2750, \"z\": 10, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"yExmIjKm\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2820, \"z\": 11, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"FA5Ushu7\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"思维写作：\", \"w\": 217, \"x\": 92, \"y\": 2940, \"z\": 12, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3rZ8v9Ae\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"少儿分级阅读：\", \"w\": 380, \"x\": 92, \"y\": 3130, \"z\": 13, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LBgPX2HS\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 3010, \"z\": 14, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"j8MllhiA\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 3200, \"z\": 15, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"40N0q0eu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段四】\", \"w\": 237, \"x\": 70, \"y\": 870, \"z\": 16, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"vos8FMbY\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—寒假\", \"w\": 2300, \"x\": 92, \"y\": 970, \"z\": 17, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Tf1LJETy\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 62, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 92, \"y\": 1105, \"z\": 18, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"13XPRFB0\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 313, \"y\": 1105, \"z\": 19, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFourValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fs4NozKm\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 92, \"y\": 1231, \"z\": 20, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"4fgJdISR\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#333333\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 400, \"x\": 313, \"y\": 1231, \"z\": 21, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFourValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"hMXsKhVs\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 92, \"y\": 1322, \"z\": 22, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFour\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ayhcUvXj\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时））\", \"w\": 2294, \"x\": 92, \"y\": 1392, \"z\": 23, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFourValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"gz6LADfi\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"考试超人：\", \"w\": 217, \"x\": 92, \"y\": 270, \"z\": 24, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"zPNrVCW4\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 340, \"z\": 25, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"mAvNTGmo\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"思维写作：\", \"w\": 217, \"x\": 92, \"y\": 460, \"z\": 26, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"QHbD5tNC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 530, \"z\": 27, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"ynkEZ2sJ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"少儿分级阅读：\", \"w\": 540, \"x\": 92, \"y\": 650, \"z\": 28, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingThree\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"7u5mgMK1\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） \", \"w\": 2294, \"x\": 92, \"y\": 720, \"z\": 29, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingThreeValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"mtHKUj4Y\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.4, \"preview\": \"store/preview/20260625/f5754b21b7852221.png\", \"quality\": 80}',
        NULL, '2026-06-25 14:00:17', '2026-06-25 18:28:04', 1, 0, 0);
INSERT INTO `fp_poster`
VALUES (70, 2, 'ece07ae19c3eac41', '规划书V3.0-新版第八页', 'store/preview/20260625/47d26b595c384ff7.png', '{
  \
  "h\": 3508, \"w\": 2480, \"id\": 50, \"bgc\": \"#fafbfc\", \"key\": \"7\", \"use\": \"bgUrl\", \"name\": \"规划书V3.0-新版第八页\", \"type\": \"png\", \"uuid\": \"ece07ae19c3eac41\", \"bgUrl\": \"https://document.dxznjy.com/course/75857bdc8dd14f78a26748df3aae9f3e.png\", \"items\": [{\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 40, \"s\": 40, \"t\": \"text\", \"v\": \"8\", \"w\": 24, \"x\": 1228, \"y\": 3410, \"z\": 1, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"page\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"eu2FSxB9\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"全能听力：\", \"w\": 217, \"x\": 92, \"y\": 1713, \"z\": 2, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"wBhB6RpQ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 1773, \"z\": 3, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"hearingCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"8MLCG9rZ\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"拼读超人：\", \"w\": 217, \"x\": 92, \"y\": 1883, \"z\": 4, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"c4fgltMg\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 1943, \"z\": 5, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"spellingFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"L4TZ1VYU\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"考试超人：\", \"w\": 217, \"x\": 92, \"y\": 2053, \"z\": 6, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"yExmIjKm\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2113, \"z\": 7, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"examingFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"FA5Ushu7\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"思维写作：\", \"w\": 217, \"x\": 92, \"y\": 2223, \"z\": 8, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"3rZ8v9Ae\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"少儿分级阅读：\", \"w\": 380, \"x\": 92, \"y\": 2413, \"z\": 9, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LBgPX2HS\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2293, \"z\": 10, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"writingFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"j8MllhiA\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 2483, \"z\": 11, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"LeveledReadingFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"40N0q0eu\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"单词速记：\", \"w\": 217, \"x\": 92, \"y\": 740, \"z\": 12, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"XExwXfz8\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 264, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时））\", \"w\": 2294, \"x\": 92, \"y\": 800, \"z\": 13, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"wordCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"jjI0uBr4\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"渗透语法：\", \"w\": 217, \"x\": 92, \"y\": 1093, \"z\": 14, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"80NYP9P2\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时）\", \"w\": 2294, \"x\": 92, \"y\": 1153, \"z\": 15, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"grammarCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"LrIAhb14\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 88, \"s\": 44, \"t\": \"text\", \"v\": \"超级阅读：\", \"w\": 217, \"x\": 92, \"y\": 1263, \"z\": 16, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"P1RWhGmC\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 352, \"s\": 44, \"t\": \"text\", \"v\": \"小学同步词库（30小时）、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）、小学同步词库（30小时） 、初中考纲词库（25小时）\", \"w\": 2294, \"x\": 92, \"y\": 1353, \"z\": 17, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"readCourseFiveValue\", \"vs\": 44, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"lB7SaOEw\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 96, \"s\": 48, \"t\": \"text\", \"v\": \"【阶段五】\", \"w\": 257, \"x\": 70, \"y\": 270, \"z\": 18, \"fn\": \"01/alibabaSemiBold.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"HGWQslgm\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 120, \"s\": 44, \"t\": \"text\", \"v\": \"时段任务—寒假\", \"w\": 2300, \"x\": 92, \"y\": 370, \"z\": 19, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"timeTaskFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"nxBfzE0K\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"阶段目标：\", \"w\": 224, \"x\": 92, \"y\": 505, \"z\": 20, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"8IiY0mud\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 124, \"s\": 44, \"t\": \"text\", \"v\": \"初中短语、小学语法\", \"w\": 2100, \"x\": 313, \"y\": 505, \"z\": 21, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageTargetFiveValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"fCTlQxKb\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#1C5540\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"建议课时：\", \"w\": 224, \"x\": 92, \"y\": 631, \"z\": 22, \"fn\": \"01/a537307b0b68954d.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFive\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"Pd9Od9mX\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}, {\"a\": \"left\", \"c\": \"#555555\", \"h\": 44, \"s\": 44, \"t\": \"text\", \"v\": \"40小时\", \"w\": 2100, \"x\": 313, \"y\": 631, \"z\": 23, \"fn\": \"01/0d44d315557a4a25.woff\", \"ls\": 0, \"st\": 0, \"vd\": \"stageHourFiveValue\", \"vs\": 0, \"bgc\": \"\", \"bius\": \"\", \"bool\": false, \"lock\": false, \"name\": \"文字\", \"uuid\": \"DBydZkBF\", \"wrap\": true, \"angle\": 0, \"active\": false, \"aspectRatio\": false}], \"scale\": 0.4, \"preview\": \"store/preview/20260625/47d26b595c384ff7.png\", \"quality\": 80}',
        NULL, '2026-06-25 14:11:55', '2026-06-25 18:20:08', 1, 0, 0);

-- ----------------------------
-- Table structure for gen_table
-- ----------------------------
DROP TABLE IF EXISTS `gen_table`;
CREATE TABLE `gen_table`
(
    `table_id`          bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_name`        varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '表名称',
    `table_comment`     varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '表描述',
    `sub_table_name`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '关联子表的表名',
    `sub_table_fk_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '子表关联的外键名',
    `class_name`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '实体类名称',
    `tpl_category`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
    `tpl_web_type`      varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '前端模板类型（element-ui模版 element-plus模版）',
    `package_name`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生成包路径',
    `module_name`       varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生成模块名',
    `business_name`     varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生成业务名',
    `function_name`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生成功能名',
    `function_author`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生成功能作者',
    `gen_type`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
    `gen_path`          varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
    `options`           varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '其它生成选项',
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`       datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`       datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`            varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`table_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '代码生成业务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gen_table
-- ----------------------------

-- ----------------------------
-- Table structure for gen_table_column
-- ----------------------------
DROP TABLE IF EXISTS `gen_table_column`;
CREATE TABLE `gen_table_column`
(
    `column_id`      bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_id`       bigint NULL DEFAULT NULL COMMENT '归属表编号',
    `column_name`    varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '列名称',
    `column_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '列描述',
    `column_type`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '列类型',
    `java_type`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'JAVA类型',
    `java_field`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'JAVA字段名',
    `is_pk`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否主键（1是）',
    `is_increment`   char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否自增（1是）',
    `is_required`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否必填（1是）',
    `is_insert`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否为插入字段（1是）',
    `is_edit`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否编辑字段（1是）',
    `is_list`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否列表字段（1是）',
    `is_query`       char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '是否查询字段（1是）',
    `query_type`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
    `html_type`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
    `dict_type`      varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典类型',
    `sort`           int NULL DEFAULT NULL COMMENT '排序',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`column_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '代码生成业务表字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of gen_table_column
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`
(
    `config_id`    int NOT NULL AUTO_INCREMENT COMMENT '参数主键',
    `config_name`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '参数名称',
    `config_key`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '参数键名',
    `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '参数键值',
    `config_type`  char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
    `create_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`  datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config`
VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', '2025-06-04 17:33:33', '',
        NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config`
VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', '2025-06-04 17:33:33', '', NULL,
        '初始化密码 123456');
INSERT INTO `sys_config`
VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', '2025-06-04 17:33:33', '', NULL,
        '深色主题theme-dark，浅色主题theme-light');
INSERT INTO `sys_config`
VALUES (4, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'false', 'Y', 'admin', '2025-06-04 17:33:33',
        '', NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO `sys_config`
VALUES (5, '用户登录-黑名单列表', 'sys.login.blackIPList', '', 'Y', 'admin', '2025-06-04 17:33:33', '', NULL,
        '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');
INSERT INTO `sys_config`
VALUES (6, '用户管理-初始密码修改策略', 'sys.account.initPasswordModify', '1', 'Y', 'admin', '2025-06-04 17:33:33', '',
        NULL, '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框');
INSERT INTO `sys_config`
VALUES (7, '用户管理-账号密码更新周期', 'sys.account.passwordValidateDays', '0', 'Y', 'admin', '2025-06-04 17:33:33',
        '', NULL,
        '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`
(
    `dept_id`     bigint NOT NULL AUTO_INCREMENT COMMENT '部门id',
    `parent_id`   bigint NULL DEFAULT 0 COMMENT '父部门id',
    `ancestors`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '祖级列表',
    `dept_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '部门名称',
    `order_num`   int NULL DEFAULT 0 COMMENT '显示顺序',
    `leader`      varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '负责人',
    `phone`       varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
    `email`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
    `del_flag`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 200 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept`
VALUES (100, 0, '0', '若依科技', 0, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', '2025-06-04 17:33:33', '',
        NULL);
INSERT INTO `sys_dept`
VALUES (101, 100, '0,100', '深圳总公司', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (102, 100, '0,100', '长沙分公司', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (103, 101, '0,100,101', '研发部门', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (104, 101, '0,100,101', '市场部门', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (105, 101, '0,100,101', '测试部门', 3, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (106, 101, '0,100,101', '财务部门', 4, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (107, 101, '0,100,101', '运维部门', 5, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (108, 102, '0,100,102', '市场部门', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);
INSERT INTO `sys_dept`
VALUES (109, 102, '0,100,102', '财务部门', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin',
        '2025-06-04 17:33:33', '', NULL);

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`
(
    `dict_code`   bigint NOT NULL AUTO_INCREMENT COMMENT '字典编码',
    `dict_sort`   int NULL DEFAULT 0 COMMENT '字典排序',
    `dict_label`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典标签',
    `dict_value`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典键值',
    `dict_type`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典类型',
    `css_class`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
    `list_class`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '表格回显样式',
    `is_default`  char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 109 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data`
VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '性别男');
INSERT INTO `sys_dict_data`
VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '性别女');
INSERT INTO `sys_dict_data`
VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '性别未知');
INSERT INTO `sys_dict_data`
VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '显示菜单');
INSERT INTO `sys_dict_data`
VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '隐藏菜单');
INSERT INTO `sys_dict_data`
VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '停用状态');
INSERT INTO `sys_dict_data`
VALUES (8, 1, '正常', '0', 'sys_job_status', '', 'primary', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (9, 2, '暂停', '1', 'sys_job_status', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '停用状态');
INSERT INTO `sys_dict_data`
VALUES (10, 1, '默认', 'DEFAULT', 'sys_job_group', '', '', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '默认分组');
INSERT INTO `sys_dict_data`
VALUES (11, 2, '系统', 'SYSTEM', 'sys_job_group', '', '', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '系统分组');
INSERT INTO `sys_dict_data`
VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '系统默认是');
INSERT INTO `sys_dict_data`
VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '系统默认否');
INSERT INTO `sys_dict_data`
VALUES (14, 1, '通知', '1', 'sys_notice_type', '', 'warning', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '通知');
INSERT INTO `sys_dict_data`
VALUES (15, 2, '公告', '2', 'sys_notice_type', '', 'success', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '公告');
INSERT INTO `sys_dict_data`
VALUES (16, 1, '正常', '0', 'sys_notice_status', '', 'primary', 'Y', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (17, 2, '关闭', '1', 'sys_notice_status', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '关闭状态');
INSERT INTO `sys_dict_data`
VALUES (18, 99, '其他', '0', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '其他操作');
INSERT INTO `sys_dict_data`
VALUES (19, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '新增操作');
INSERT INTO `sys_dict_data`
VALUES (20, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '修改操作');
INSERT INTO `sys_dict_data`
VALUES (21, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '删除操作');
INSERT INTO `sys_dict_data`
VALUES (22, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '授权操作');
INSERT INTO `sys_dict_data`
VALUES (23, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '导出操作');
INSERT INTO `sys_dict_data`
VALUES (24, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '导入操作');
INSERT INTO `sys_dict_data`
VALUES (25, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '强退操作');
INSERT INTO `sys_dict_data`
VALUES (26, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '生成操作');
INSERT INTO `sys_dict_data`
VALUES (27, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '清空操作');
INSERT INTO `sys_dict_data`
VALUES (28, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '正常状态');
INSERT INTO `sys_dict_data`
VALUES (29, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', '0', 'admin', '2025-06-04 17:33:33', '', NULL,
        '停用状态');
INSERT INTO `sys_dict_data`
VALUES (100, 0, '请假', 'leave', 'wf_business_type', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 14:53:02', 'zsx',
        '2026-04-28 16:43:04', NULL);
INSERT INTO `sys_dict_data`
VALUES (101, 1, '加班', 'overtime', 'wf_business_type', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 14:53:22', 'zsx',
        '2026-04-28 16:44:01', NULL);
INSERT INTO `sys_dict_data`
VALUES (102, 2, '报销', 'expense', 'wf_business_type', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 14:53:34', 'zsx',
        '2026-04-28 16:44:15', NULL);
INSERT INTO `sys_dict_data`
VALUES (103, 3, '出差', 'travel', 'wf_business_type', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 14:53:50', 'zsx',
        '2026-04-28 16:44:26', NULL);
INSERT INTO `sys_dict_data`
VALUES (104, 0, '财务支付审批', '0', 'wf_process_category', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 15:49:44', '',
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (105, 1, '人力事务审批', '1', 'wf_process_category', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 15:50:08', '',
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (106, 2, '行政事务审批', '2', 'wf_process_category', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 15:50:30', '',
        NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (107, 3, '管理类事务审批', '3', 'wf_process_category', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 15:50:49',
        '', NULL, NULL);
INSERT INTO `sys_dict_data`
VALUES (108, 5, '其他事务审批', '5', 'wf_process_category', NULL, 'default', 'N', '0', 'zsx', '2026-04-28 16:00:57', '',
        NULL, NULL);

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`
(
    `dict_id`     bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
    `dict_name`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典名称',
    `dict_type`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典类型',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_id`) USING BTREE,
    UNIQUE INDEX `dict_type`(`dict_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 102 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典类型表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type`
VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '用户性别列表');
INSERT INTO `sys_dict_type`
VALUES (2, '菜单状态', 'sys_show_hide', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '菜单状态列表');
INSERT INTO `sys_dict_type`
VALUES (3, '系统开关', 'sys_normal_disable', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '系统开关列表');
INSERT INTO `sys_dict_type`
VALUES (4, '任务状态', 'sys_job_status', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '任务状态列表');
INSERT INTO `sys_dict_type`
VALUES (5, '任务分组', 'sys_job_group', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '任务分组列表');
INSERT INTO `sys_dict_type`
VALUES (6, '系统是否', 'sys_yes_no', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '系统是否列表');
INSERT INTO `sys_dict_type`
VALUES (7, '通知类型', 'sys_notice_type', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '通知类型列表');
INSERT INTO `sys_dict_type`
VALUES (8, '通知状态', 'sys_notice_status', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '通知状态列表');
INSERT INTO `sys_dict_type`
VALUES (9, '操作类型', 'sys_oper_type', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '操作类型列表');
INSERT INTO `sys_dict_type`
VALUES (10, '系统状态', 'sys_common_status', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '登录状态列表');
INSERT INTO `sys_dict_type`
VALUES (100, '业务类型', 'wf_business_type', '0', 'zsx', '2026-04-28 14:51:36', '', NULL, '流程审批业务');
INSERT INTO `sys_dict_type`
VALUES (101, '流程事务分类', 'wf_process_category', '0', 'zsx', '2026-04-28 15:49:14', '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS `sys_job`;
CREATE TABLE `sys_job`
(
    `job_id`          bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `job_name`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '任务名称',
    `job_group`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
    `invoke_target`   varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '调用目标字符串',
    `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT 'cron执行表达式',
    `misfire_policy`  varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
    `concurrent`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
    `status`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0正常 1暂停）',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`          varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注信息',
    PRIMARY KEY (`job_id`, `job_name`, `job_group`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '定时任务调度表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_job
-- ----------------------------
INSERT INTO `sys_job`
VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin',
        '2025-06-04 17:33:34', '', NULL, '');
INSERT INTO `sys_job`
VALUES (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin',
        '2025-06-04 17:33:34', '', NULL, '');
INSERT INTO `sys_job`
VALUES (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?',
        '3', '1', '1', 'admin', '2025-06-04 17:33:34', '', NULL, '');

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_job_log`;
CREATE TABLE `sys_job_log`
(
    `job_log_id`     bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
    `job_name`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '任务名称',
    `job_group`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '任务组名',
    `invoke_target`  varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '调用目标字符串',
    `job_message`    varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '日志信息',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
    `exception_info` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '异常信息',
    `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`job_log_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '定时任务调度日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_job_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`
(
    `info_id`     bigint NOT NULL AUTO_INCREMENT COMMENT '访问ID',
    `user_name`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '用户账号',
    `ipaddr`      varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '登录IP地址',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
    `msg`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '提示信息',
    `access_time` datetime NULL DEFAULT NULL COMMENT '访问时间',
    PRIMARY KEY (`info_id`) USING BTREE,
    INDEX         `idx_sys_logininfor_s`(`status` ASC) USING BTREE,
    INDEX         `idx_sys_logininfor_lt`(`access_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 224 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统访问记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_logininfor
-- ----------------------------
INSERT INTO `sys_logininfor`
VALUES (100, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-27 17:04:01');
INSERT INTO `sys_logininfor`
VALUES (101, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 10:26:47');
INSERT INTO `sys_logininfor`
VALUES (102, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 10:30:29');
INSERT INTO `sys_logininfor`
VALUES (103, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 10:46:35');
INSERT INTO `sys_logininfor`
VALUES (104, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 10:48:04');
INSERT INTO `sys_logininfor`
VALUES (105, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 10:49:09');
INSERT INTO `sys_logininfor`
VALUES (106, 'zsx', '192.168.112.1', '1', '密码输入错误1次', '2026-04-28 10:49:18');
INSERT INTO `sys_logininfor`
VALUES (107, 'zsx', '192.168.112.1', '1', '密码输入错误2次', '2026-04-28 10:53:17');
INSERT INTO `sys_logininfor`
VALUES (108, 'zsx', '192.168.112.1', '1', '密码输入错误3次', '2026-04-28 10:53:28');
INSERT INTO `sys_logininfor`
VALUES (109, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 10:53:39');
INSERT INTO `sys_logininfor`
VALUES (110, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 10:54:09');
INSERT INTO `sys_logininfor`
VALUES (111, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 10:54:15');
INSERT INTO `sys_logininfor`
VALUES (112, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 10:56:24');
INSERT INTO `sys_logininfor`
VALUES (113, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 10:56:41');
INSERT INTO `sys_logininfor`
VALUES (114, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 10:57:00');
INSERT INTO `sys_logininfor`
VALUES (115, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 10:57:10');
INSERT INTO `sys_logininfor`
VALUES (116, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 10:57:58');
INSERT INTO `sys_logininfor`
VALUES (117, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 10:58:08');
INSERT INTO `sys_logininfor`
VALUES (118, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 11:01:08');
INSERT INTO `sys_logininfor`
VALUES (119, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 11:01:20');
INSERT INTO `sys_logininfor`
VALUES (120, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 11:03:01');
INSERT INTO `sys_logininfor`
VALUES (121, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 11:03:10');
INSERT INTO `sys_logininfor`
VALUES (122, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 11:03:19');
INSERT INTO `sys_logininfor`
VALUES (123, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 11:03:23');
INSERT INTO `sys_logininfor`
VALUES (124, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 11:06:53');
INSERT INTO `sys_logininfor`
VALUES (125, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 11:07:03');
INSERT INTO `sys_logininfor`
VALUES (126, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 11:08:19');
INSERT INTO `sys_logininfor`
VALUES (127, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 11:08:23');
INSERT INTO `sys_logininfor`
VALUES (128, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 11:12:18');
INSERT INTO `sys_logininfor`
VALUES (129, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 11:12:24');
INSERT INTO `sys_logininfor`
VALUES (130, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 17:38:20');
INSERT INTO `sys_logininfor`
VALUES (131, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 17:38:28');
INSERT INTO `sys_logininfor`
VALUES (132, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 17:40:11');
INSERT INTO `sys_logininfor`
VALUES (133, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 17:40:16');
INSERT INTO `sys_logininfor`
VALUES (134, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 17:54:05');
INSERT INTO `sys_logininfor`
VALUES (135, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-28 17:54:12');
INSERT INTO `sys_logininfor`
VALUES (136, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-28 17:54:34');
INSERT INTO `sys_logininfor`
VALUES (137, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 17:54:44');
INSERT INTO `sys_logininfor`
VALUES (138, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 18:01:59');
INSERT INTO `sys_logininfor`
VALUES (139, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-28 18:14:48');
INSERT INTO `sys_logininfor`
VALUES (140, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-28 18:22:14');
INSERT INTO `sys_logininfor`
VALUES (141, 'zsx', '192.168.112.1', '0', '退出成功', '2026-04-29 09:34:54');
INSERT INTO `sys_logininfor`
VALUES (142, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-29 09:35:03');
INSERT INTO `sys_logininfor`
VALUES (143, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-29 09:35:43');
INSERT INTO `sys_logininfor`
VALUES (144, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-29 11:04:44');
INSERT INTO `sys_logininfor`
VALUES (145, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-29 16:03:59');
INSERT INTO `sys_logininfor`
VALUES (146, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:08:04');
INSERT INTO `sys_logininfor`
VALUES (147, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:08:19');
INSERT INTO `sys_logininfor`
VALUES (148, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:08:45');
INSERT INTO `sys_logininfor`
VALUES (149, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:09:09');
INSERT INTO `sys_logininfor`
VALUES (150, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:09:23');
INSERT INTO `sys_logininfor`
VALUES (151, 'zsx', '127.0.0.1', '1', '密码输入错误1次', '2026-04-29 17:10:19');
INSERT INTO `sys_logininfor`
VALUES (152, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:10:20');
INSERT INTO `sys_logininfor`
VALUES (153, 'ry', '127.0.0.1', '1', '密码输入错误1次', '2026-04-29 17:10:20');
INSERT INTO `sys_logininfor`
VALUES (154, 'ry', '127.0.0.1', '0', '登录成功', '2026-04-29 17:10:20');
INSERT INTO `sys_logininfor`
VALUES (155, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:13:05');
INSERT INTO `sys_logininfor`
VALUES (156, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:13:05');
INSERT INTO `sys_logininfor`
VALUES (157, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:13:23');
INSERT INTO `sys_logininfor`
VALUES (158, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:41:36');
INSERT INTO `sys_logininfor`
VALUES (159, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:41:50');
INSERT INTO `sys_logininfor`
VALUES (160, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:42:30');
INSERT INTO `sys_logininfor`
VALUES (161, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:48:39');
INSERT INTO `sys_logininfor`
VALUES (162, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:49:50');
INSERT INTO `sys_logininfor`
VALUES (163, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:49:51');
INSERT INTO `sys_logininfor`
VALUES (164, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:50:45');
INSERT INTO `sys_logininfor`
VALUES (165, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:50:46');
INSERT INTO `sys_logininfor`
VALUES (166, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:51:00');
INSERT INTO `sys_logininfor`
VALUES (167, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:51:27');
INSERT INTO `sys_logininfor`
VALUES (168, 'admin', '127.0.0.1', '0', '登录成功', '2026-04-29 17:51:27');
INSERT INTO `sys_logininfor`
VALUES (169, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:51:44');
INSERT INTO `sys_logininfor`
VALUES (170, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:51:56');
INSERT INTO `sys_logininfor`
VALUES (171, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:52:29');
INSERT INTO `sys_logininfor`
VALUES (172, 'zsx', '127.0.0.1', '0', '登录成功', '2026-04-29 17:52:41');
INSERT INTO `sys_logininfor`
VALUES (173, 'zsx', '192.168.112.1', '0', '登录成功', '2026-04-29 18:02:12');
INSERT INTO `sys_logininfor`
VALUES (174, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-29 18:36:30');
INSERT INTO `sys_logininfor`
VALUES (175, 'ry', '192.168.112.1', '0', '登录成功', '2026-04-29 18:36:58');
INSERT INTO `sys_logininfor`
VALUES (176, 'ry', '192.168.112.1', '0', '退出成功', '2026-04-29 18:43:44');
INSERT INTO `sys_logininfor`
VALUES (177, 'test', '192.168.112.1', '0', '登录成功', '2026-04-29 18:43:53');
INSERT INTO `sys_logininfor`
VALUES (178, 'test', '192.168.112.1', '0', '退出成功', '2026-04-29 19:00:37');
INSERT INTO `sys_logininfor`
VALUES (179, 'test', '192.168.112.1', '0', '登录成功', '2026-04-29 19:00:47');
INSERT INTO `sys_logininfor`
VALUES (180, 'test', '192.168.112.1', '0', '退出成功', '2026-04-29 19:03:44');
INSERT INTO `sys_logininfor`
VALUES (181, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-29 19:03:51');
INSERT INTO `sys_logininfor`
VALUES (182, 'admin', '192.168.112.1', '0', '退出成功', '2026-04-29 19:08:15');
INSERT INTO `sys_logininfor`
VALUES (183, 'test', '192.168.112.1', '0', '登录成功', '2026-04-29 19:08:26');
INSERT INTO `sys_logininfor`
VALUES (184, 'admin', '192.168.112.1', '0', '登录成功', '2026-04-29 19:09:32');
INSERT INTO `sys_logininfor`
VALUES (185, 'zsx', '192.168.112.1', '0', '登录成功', '2026-05-11 10:46:04');
INSERT INTO `sys_logininfor`
VALUES (186, 'zsx', '192.168.112.1', '0', '登录成功', '2026-05-26 17:59:25');
INSERT INTO `sys_logininfor`
VALUES (187, 'zsx', '192.168.112.1', '0', '退出成功', '2026-05-27 18:12:48');
INSERT INTO `sys_logininfor`
VALUES (188, 'zsx', '192.168.112.1', '0', '登录成功', '2026-05-27 18:13:07');
INSERT INTO `sys_logininfor`
VALUES (189, 'zsx', '192.168.112.1', '0', '登录成功', '2026-05-28 14:16:24');
INSERT INTO `sys_logininfor`
VALUES (190, 'zsx', '192.168.112.1', '0', '退出成功', '2026-05-29 10:10:50');
INSERT INTO `sys_logininfor`
VALUES (191, 'zsx', '192.168.112.1', '0', '登录成功', '2026-05-29 10:11:00');
INSERT INTO `sys_logininfor`
VALUES (192, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-01 11:00:59');
INSERT INTO `sys_logininfor`
VALUES (193, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-04 15:15:14');
INSERT INTO `sys_logininfor`
VALUES (194, 'zsx', '192.168.112.1', '0', '退出成功', '2026-06-04 15:19:07');
INSERT INTO `sys_logininfor`
VALUES (195, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-10 20:03:37');
INSERT INTO `sys_logininfor`
VALUES (196, 'zsx', '192.168.112.1', '0', '退出成功', '2026-06-11 09:44:49');
INSERT INTO `sys_logininfor`
VALUES (197, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-11 09:44:54');
INSERT INTO `sys_logininfor`
VALUES (198, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-15 17:02:34');
INSERT INTO `sys_logininfor`
VALUES (199, 'zsx', '192.168.112.1', '0', '退出成功', '2026-06-16 10:42:31');
INSERT INTO `sys_logininfor`
VALUES (200, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-16 10:42:35');
INSERT INTO `sys_logininfor`
VALUES (201, 'zsx', '192.168.112.1', '0', '退出成功', '2026-06-17 10:08:34');
INSERT INTO `sys_logininfor`
VALUES (202, 'zsx', '192.168.112.1', '0', '登录成功', '2026-06-17 10:48:43');
INSERT INTO `sys_logininfor`
VALUES (203, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-08 11:56:09');
INSERT INTO `sys_logininfor`
VALUES (204, 'admin', '192.168.112.1', '0', '登录成功', '2026-07-08 15:21:24');
INSERT INTO `sys_logininfor`
VALUES (205, 'admin', '192.168.112.1', '0', '退出成功', '2026-07-08 15:45:54');
INSERT INTO `sys_logininfor`
VALUES (206, 'test', '192.168.112.1', '1', '密码输入错误1次', '2026-07-08 15:46:02');
INSERT INTO `sys_logininfor`
VALUES (207, 'test', '192.168.112.1', '1', '用户密码不在指定范围', '2026-07-08 15:46:12');
INSERT INTO `sys_logininfor`
VALUES (208, 'test', '192.168.112.1', '0', '登录成功', '2026-07-08 15:46:34');
INSERT INTO `sys_logininfor`
VALUES (209, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-08 16:17:05');
INSERT INTO `sys_logininfor`
VALUES (210, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-10 15:06:54');
INSERT INTO `sys_logininfor`
VALUES (211, 'test', '192.168.112.1', '1', '密码输入错误1次', '2026-07-10 15:13:41');
INSERT INTO `sys_logininfor`
VALUES (212, 'test', '192.168.112.1', '0', '登录成功', '2026-07-10 15:13:48');
INSERT INTO `sys_logininfor`
VALUES (213, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-14 11:06:04');
INSERT INTO `sys_logininfor`
VALUES (214, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-24 11:51:05');
INSERT INTO `sys_logininfor`
VALUES (215, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-28 11:55:26');
INSERT INTO `sys_logininfor`
VALUES (216, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-28 11:55:26');
INSERT INTO `sys_logininfor`
VALUES (217, 'zsx', '192.168.112.1', '0', '登录成功', '2026-07-29 10:52:37');
INSERT INTO `sys_logininfor`
VALUES (218, 'admin', '192.168.112.1', '1', '密码输入错误1次', '2026-07-29 14:15:55');
INSERT INTO `sys_logininfor`
VALUES (219, 'admin', '192.168.112.1', '1', '密码输入错误2次', '2026-07-29 14:16:03');
INSERT INTO `sys_logininfor`
VALUES (220, 'admin', '192.168.112.1', '1', '密码输入错误3次', '2026-07-29 14:16:50');
INSERT INTO `sys_logininfor`
VALUES (221, 'admin', '192.168.112.1', '0', '登录成功', '2026-07-29 14:16:57');
INSERT INTO `sys_logininfor`
VALUES (222, 'test', '192.168.112.1', '0', '登录成功', '2026-07-29 14:40:32');
INSERT INTO `sys_logininfor`
VALUES (223, 'zsx', '192.168.112.1', '0', '登录成功', '2026-08-26 16:06:54');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`
(
    `menu_id`     bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `menu_name`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
    `parent_id`   bigint NULL DEFAULT 0 COMMENT '父菜单ID',
    `order_num`   int NULL DEFAULT 0 COMMENT '显示顺序',
    `path`        varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '路由地址',
    `component`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '组件路径',
    `query`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '路由参数',
    `route_name`  varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '路由名称',
    `is_frame`    int NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
    `is_cache`    int NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
    `menu_type`   char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    `visible`     char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
    `perms`       varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限标识',
    `icon`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#' COMMENT '菜单图标',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2277 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu`
VALUES (1, '系统管理', 0, 1, 'system', NULL, '', '', 1, 0, 'M', '0', '0', '', 'system', 'admin', '2025-06-04 17:33:33',
        '', NULL, '系统管理目录');
INSERT INTO `sys_menu`
VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', '', 1, 0, 'M', '0', '0', '', 'monitor', 'admin',
        '2025-06-04 17:33:33', '', NULL, '系统监控目录');
INSERT INTO `sys_menu`
VALUES (3, '系统工具', 0, 3, 'tool', NULL, '', '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', '2025-06-04 17:33:33', '',
        NULL, '系统工具目录');
INSERT INTO `sys_menu`
VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user',
        'admin', '2025-06-04 17:33:33', '', NULL, '用户管理菜单');
INSERT INTO `sys_menu`
VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples',
        'admin', '2025-06-04 17:33:33', '', NULL, '角色管理菜单');
INSERT INTO `sys_menu`
VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', '', 1, 0, 'C', '0', '0', 'system:menu:list',
        'tree-table', 'admin', '2025-06-04 17:33:33', '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu`
VALUES (103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree',
        'admin', '2025-06-04 17:33:33', '', NULL, '部门管理菜单');
INSERT INTO `sys_menu`
VALUES (104, '岗位管理', 1, 5, 'post', 'system/post/index', '', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post',
        'admin', '2025-06-04 17:33:33', '', NULL, '岗位管理菜单');
INSERT INTO `sys_menu`
VALUES (105, '字典管理', 1, 6, 'dict', 'system/dict/index', '', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict',
        'admin', '2025-06-04 17:33:33', '', NULL, '字典管理菜单');
INSERT INTO `sys_menu`
VALUES (106, '参数设置', 1, 7, 'config', 'system/config/index', '', '', 1, 0, 'C', '0', '0', 'system:config:list',
        'edit', 'admin', '2025-06-04 17:33:33', '', NULL, '参数设置菜单');
INSERT INTO `sys_menu`
VALUES (107, '通知公告', 1, 8, 'notice', 'system/notice/index', '', '', 1, 0, 'C', '0', '0', 'system:notice:list',
        'message', 'admin', '2025-06-04 17:33:33', '', NULL, '通知公告菜单');
INSERT INTO `sys_menu`
VALUES (108, '日志管理', 1, 9, 'log', '', '', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', '2025-06-04 17:33:33', '',
        NULL, '日志管理菜单');
INSERT INTO `sys_menu`
VALUES (109, '在线用户', 2, 1, 'online', 'monitor/online/index', '', '', 1, 0, 'C', '0', '0', 'monitor:online:list',
        'online', 'admin', '2025-06-04 17:33:33', '', NULL, '在线用户菜单');
INSERT INTO `sys_menu`
VALUES (110, '定时任务', 2, 2, 'job', 'monitor/job/index', '', '', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job',
        'admin', '2025-06-04 17:33:33', '', NULL, '定时任务菜单');
INSERT INTO `sys_menu`
VALUES (111, 'Sentinel控制台', 2, 3, 'http://localhost:8718', '', '', '', 0, 0, 'C', '0', '0', 'monitor:sentinel:list',
        'sentinel', 'admin', '2025-06-04 17:33:33', '', NULL, '流量控制菜单');
INSERT INTO `sys_menu`
VALUES (112, 'Nacos控制台', 2, 4, 'http://localhost:8848/nacos', '', '', '', 0, 0, 'C', '0', '0', 'monitor:nacos:list',
        'nacos', 'admin', '2025-06-04 17:33:33', '', NULL, '服务治理菜单');
INSERT INTO `sys_menu`
VALUES (113, 'Admin控制台', 2, 5, 'http://localhost:9100/login', '', '', '', 0, 0, 'C', '0', '0', 'monitor:server:list',
        'server', 'admin', '2025-06-04 17:33:33', '', NULL, '服务监控菜单');
INSERT INTO `sys_menu`
VALUES (114, '表单构建', 3, 1, 'build', 'tool/build/index', '', '', 1, 0, 'C', '0', '0', 'tool:build:list', 'build',
        'admin', '2025-06-04 17:33:33', '', NULL, '表单构建菜单');
INSERT INTO `sys_menu`
VALUES (115, '代码生成', 3, 2, 'gen', 'tool/gen/index', '', '', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin',
        '2025-06-04 17:33:33', '', NULL, '代码生成菜单');
INSERT INTO `sys_menu`
VALUES (116, '系统接口', 3, 3, 'http://localhost:8080/swagger-ui/index.html', '', '', '', 0, 0, 'C', '0', '0',
        'tool:swagger:list', 'swagger', 'admin', '2025-06-04 17:33:33', '', NULL, '系统接口菜单');
INSERT INTO `sys_menu`
VALUES (500, '操作日志', 108, 1, 'operlog', 'system/operlog/index', '', '', 1, 0, 'C', '0', '0', 'system:operlog:list',
        'form', 'admin', '2025-06-04 17:33:33', '', NULL, '操作日志菜单');
INSERT INTO `sys_menu`
VALUES (501, '登录日志', 108, 2, 'logininfor', 'system/logininfor/index', '', '', 1, 0, 'C', '0', '0',
        'system:logininfor:list', 'logininfor', 'admin', '2025-06-04 17:33:33', '', NULL, '登录日志菜单');
INSERT INTO `sys_menu`
VALUES (1000, '用户查询', 100, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1001, '用户新增', 100, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1002, '用户修改', 100, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1003, '用户删除', 100, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1004, '用户导出', 100, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1005, '用户导入', 100, 6, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1006, '重置密码', 100, 7, '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1007, '角色查询', 101, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1008, '角色新增', 101, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1009, '角色修改', 101, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1010, '角色删除', 101, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1011, '角色导出', 101, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1012, '菜单查询', 102, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1013, '菜单新增', 102, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1014, '菜单修改', 102, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1015, '菜单删除', 102, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1016, '部门查询', 103, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1017, '部门新增', 103, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1018, '部门修改', 103, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1019, '部门删除', 103, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1020, '岗位查询', 104, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1021, '岗位新增', 104, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1022, '岗位修改', 104, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1023, '岗位删除', 104, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1024, '岗位导出', 104, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1025, '字典查询', 105, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1026, '字典新增', 105, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1027, '字典修改', 105, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1028, '字典删除', 105, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1029, '字典导出', 105, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1030, '参数查询', 106, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1031, '参数新增', 106, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1032, '参数修改', 106, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1033, '参数删除', 106, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1034, '参数导出', 106, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1035, '公告查询', 107, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1036, '公告新增', 107, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1037, '公告修改', 107, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1038, '公告删除', 107, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1039, '操作查询', 500, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:operlog:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1040, '操作删除', 500, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:operlog:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1041, '日志导出', 500, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:operlog:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1042, '登录查询', 501, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:logininfor:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1043, '登录删除', 501, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:logininfor:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1044, '日志导出', 501, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:logininfor:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1045, '账户解锁', 501, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'system:logininfor:unlock', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1046, '在线查询', 109, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1047, '批量强退', 109, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1048, '单条强退', 109, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1049, '任务查询', 110, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1050, '任务新增', 110, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1051, '任务修改', 110, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1052, '任务删除', 110, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1053, '状态修改', 110, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1054, '任务导出', 110, 6, '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1055, '生成查询', 115, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1056, '生成修改', 115, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1057, '生成删除', 115, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1058, '导入代码', 115, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1059, '预览代码', 115, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (1060, '生成代码', 115, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 'admin',
        '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2100, '流程审批', 0, 5, 'workflow', NULL, '', '', 1, 0, 'M', '0', '0', '', 'guide', 'admin',
        '2026-04-28 13:56:40', 'zsx', '2026-04-28 14:09:52', 'Workflow');
INSERT INTO `sys_menu`
VALUES (2101, '待办列表', 2100, 1, 'todo', 'workflow/task/todo', '', '', 1, 0, 'C', '0', '0', 'workflow:task:todo',
        'message', 'admin', '2026-04-28 13:56:40', 'zsx', '2026-04-28 14:08:41', '');
INSERT INTO `sys_menu`
VALUES (2102, '已办列表', 2100, 2, 'done', 'workflow/task/done', '', '', 1, 0, 'C', '0', '0', 'workflow:task:done',
        'checkbox', 'admin', '2026-04-28 13:56:40', 'zsx', '2026-04-28 14:08:59', '');
INSERT INTO `sys_menu`
VALUES (2103, '我的实例', 2100, 3, 'myInstance', 'workflow/instance/my', '', '', 1, 0, 'C', '0', '0',
        'workflow:instance:myList', 'user', 'admin', '2026-04-28 13:56:40', 'zsx', '2026-04-28 14:09:11', '');
INSERT INTO `sys_menu`
VALUES (2104, '流程定义', 2100, 4, 'wfDefinition', 'workflow/definition/index', '', '', 1, 0, 'C', '0', '0',
        'workflow:definition:list', 'tree-table', 'admin', '2026-04-28 13:56:40', 'zsx', '2026-04-28 14:09:24', '');
INSERT INTO `sys_menu`
VALUES (2110, 'Approve action', 2101, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:task:complete', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2122, 'Transfer task', 2101, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:task:transfer', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2123, 'Return task', 2101, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:task:return', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2124, 'Add sign task', 2101, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:task:addSign', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2111, 'Start process', 2103, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:instance:start', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2112, 'Cancel process', 2103, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:instance:cancel', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2113, 'Instance detail', 2103, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:instance:query', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2114, 'Def query', 2104, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:definition:query', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2115, 'Def add', 2104, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:definition:add', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2116, 'Def edit', 2104, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:definition:edit', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2117, 'Def remove', 2104, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:definition:remove', '#', 'admin',
        '2026-04-28 13:56:40', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2121, '委托管理', 2100, 5, 'delegate', 'workflow/delegate/index', '', '', 1, 0, 'C', '0', '0',
        'workflow:delegate:list', 'user', 'admin', '2026-04-29 17:42:56', 'zsx', '2026-04-29 18:03:58',
        'workflow delegate menu');
INSERT INTO `sys_menu`
VALUES (2122, 'Delegate query', 2121, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:delegate:query', '#', 'admin',
        '2026-04-29 17:42:56', '', NULL, 'workflow delegate query perm');
INSERT INTO `sys_menu`
VALUES (2123, 'Delegate add', 2121, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:delegate:add', '#', 'admin',
        '2026-04-29 17:42:56', '', NULL, 'workflow delegate add perm');
INSERT INTO `sys_menu`
VALUES (2124, 'Delegate edit', 2121, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:delegate:edit', '#', 'admin',
        '2026-04-29 17:42:56', '', NULL, 'workflow delegate edit perm');
INSERT INTO `sys_menu`
VALUES (2125, 'Delegate remove', 2121, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'workflow:delegate:remove', '#', 'admin',
        '2026-04-29 17:42:56', '', NULL, 'workflow delegate remove perm');
INSERT INTO `sys_menu`
VALUES (2200, 'AI教育平台', 0, 6, 'ai-edu', NULL, '', '', 1, 0, 'M', '0', '0', '', 'education', 'admin',
        '2026-05-11 13:48:04', '', NULL, 'AI教育平台目录');
INSERT INTO `sys_menu`
VALUES (2201, '首页工作台', 2200, 1, 'home', 'ai-edu/home/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:dashboard:overview', 'dashboard', 'admin', '2026-05-11 13:48:04', '', NULL, 'AI教育首页菜单');
INSERT INTO `sys_menu`
VALUES (2202, 'AI出题', 2200, 2, 'question', 'ai-edu/question/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:question:generate', 'question', 'admin', '2026-05-11 13:48:04', '', NULL, 'AI出题菜单');
INSERT INTO `sys_menu`
VALUES (2203, 'AI备课', 2200, 3, 'lesson', 'ai-edu/lesson/index', '', '', 1, 0, 'C', '0', '0', 'aiedu:lesson:generate',
        'education', 'admin', '2026-05-11 13:48:04', '', NULL, 'AI备课菜单');
INSERT INTO `sys_menu`
VALUES (2204, 'AI作文批改', 2200, 4, 'essay', 'ai-edu/essay/index', '', '', 1, 0, 'C', '0', '0', 'aiedu:essay:correct',
        'edit', 'admin', '2026-05-11 13:48:04', '', NULL, 'AI作文批改菜单');
INSERT INTO `sys_menu`
VALUES (2205, '会员中心', 2200, 11, 'member', 'ai-edu/member/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:member:overview', 'money', 'admin', '2026-05-11 13:48:04', 'zsx', '2026-07-29 10:59:10',
        'AI会员中心菜单');
INSERT INTO `sys_menu`
VALUES (2210, '首页查询', 2201, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:dashboard:overview', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2211, '出题生成', 2202, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:question:generate', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2212, '单题重生', 2202, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:question:regen', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2213, '保存题库', 2202, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:question:saveBank', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2214, '备课生成', 2203, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:lesson:generate', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2215, '作文批改', 2204, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:essay:correct', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2216, '会员查询', 2205, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'aiedu:member:overview', '#', 'admin',
        '2026-05-11 13:48:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2220, 'AI教育管理', 0, 7, 'ai-edu/admin', NULL, '', '', 1, 0, 'M', '0', '0', '', 'education', 'admin',
        '2026-06-17 10:46:03', '', NULL, 'AI教育管理后台目录');
INSERT INTO `sys_menu`
VALUES (2221, '套餐管理', 2220, 1, 'plan', 'ai-edu/admin/plan/index', '', 'AiEduAdminPlan', 1, 0, 'C', '0', '0',
        'aiedu:plan:list', 'shopping', 'admin', '2026-06-17 10:46:03', '', NULL, 'AI套餐管理菜单');
INSERT INTO `sys_menu`
VALUES (2222, '订单管理', 2220, 2, 'order', 'ai-edu/admin/order/index', '', 'AiEduAdminOrder', 1, 0, 'C', '0', '0',
        'aiedu:order:list', 'money', 'admin', '2026-06-17 10:46:03', '', NULL, 'AI订单管理菜单');
INSERT INTO `sys_menu`
VALUES (2223, '用户额度', 2220, 3, 'quota', 'ai-edu/admin/quota/index', '', 'AiEduAdminQuota', 1, 0, 'C', '0', '0',
        'aiedu:quota:list', 'table', 'admin', '2026-06-17 10:46:03', '', NULL, 'AI用户额度菜单');
INSERT INTO `sys_menu`
VALUES (2224, '套餐查询', 2221, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:plan:query', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2225, '套餐新增', 2221, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:plan:add', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2226, '套餐修改', 2221, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:plan:edit', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2227, '套餐保存(含权益)', 2221, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:plan:save', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2228, '订单查询', 2222, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:order:query', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2229, '订单退款', 2222, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:order:refund', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2230, '额度调整', 2223, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:quota:edit', '#', 'admin',
        '2026-06-17 10:46:04', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2240, '学情预警', 2200, 8, 'warning', 'ai-edu/warning/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:warning:overview', 'redis', 'admin', '2026-06-17 10:46:38', 'zsx', '2026-07-29 10:58:34',
        '学情预警中心菜单');
INSERT INTO `sys_menu`
VALUES (2241, '预警查询', 2240, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:warning:list', '#', 'admin',
        '2026-06-17 10:46:38', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2242, '预警规则管理', 2240, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:warning:rule', '#', 'admin',
        '2026-06-17 10:46:38', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2243, '预警处理', 2240, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:warning:handle', '#', 'admin',
        '2026-06-17 10:46:38', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2250, '排课管理', 2200, 5, 'schedule', 'ai-edu/schedule/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:schedule:overview', 'date', 'admin', '2026-06-17 10:36:41', 'zsx', '2026-07-29 10:57:58',
        '排课管理菜单');
INSERT INTO `sys_menu`
VALUES (2251, '排课查询', 2250, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:schedule:list', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2252, '排课新增', 2250, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:schedule:add', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2253, '排课编辑', 2250, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:schedule:edit', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2254, '排课删除', 2250, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:schedule:remove', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2255, '生成课时', 2250, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:schedule:generate', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2256, '课时管理', 2200, 7, 'schedule/session', ' ai-edu/schedule/session', '', '', 1, 0, 'C', '0', '0',
        'aiedu:session:overview', 'time', 'admin', '2026-06-17 10:36:41', 'zsx', '2026-07-29 10:58:29', '课时管理菜单');
INSERT INTO `sys_menu`
VALUES (2257, '课时查询', 2256, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:session:list', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2258, '开始上课', 2256, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:session:start', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2259, '下课', 2256, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:session:end', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2260, '考勤管理', 2200, 6, 'attendance', 'ai-edu/attendance/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:attendance:overview', 'user', 'admin', '2026-06-17 10:36:41', 'zsx', '2026-07-29 10:58:12',
        '考勤管理菜单');
INSERT INTO `sys_menu`
VALUES (2261, '考勤查询', 2260, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:attendance:list', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2262, '签到', 2260, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:attendance:checkin', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2263, '手动考勤', 2260, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:attendance:manual', '#', 'admin',
        '2026-06-17 10:36:41', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2270, '家校沟通', 2200, 9, 'communication', 'ai-edu/communication/index', '', '', 1, 0, 'C', '0', '0',
        'aiedu:communication:overview', 'clipboard', 'admin', '2026-06-17 10:46:46', 'zsx', '2026-07-29 10:58:51',
        '家校沟通菜单');
INSERT INTO `sys_menu`
VALUES (2271, '通知公告', 2270, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:communication:notification', '#',
        'admin', '2026-06-17 10:46:46', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2272, '发布通知', 2270, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:communication:publish', '#', 'admin',
        '2026-06-17 10:46:46', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2273, '消息发送', 2270, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:communication:message', '#', 'admin',
        '2026-06-17 10:46:46', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2274, '反馈管理', 2270, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:communication:feedback', '#', 'admin',
        '2026-06-17 10:46:46', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2275, '回复反馈', 2270, 5, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:communication:reply', '#', 'admin',
        '2026-06-17 10:46:46', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2276, '班级管理', 2200, 10, 'classroom', 'ai-edu/classroom/index', NULL, '', 1, 0, 'C', '0', '0', '', 'dict',
        'zsx', '2026-06-17 13:42:33', 'zsx', '2026-07-29 10:58:59', '');
INSERT INTO `sys_menu`
VALUES (2277, '课时调整', 2250, 6, '', NULL, '', '', 1, 0, 'F', '0', '0',
        'aiedu:lesson:adjust', '#', 'admin', '2026-11-10 10:00:00', '', NULL, '班级课时充值/扣减');
INSERT INTO `sys_menu`
VALUES (2278, '家长中心', 2200, 11, 'parent', 'ai-edu/parent/index', '', '', 1, 0, 'C', '0', '0', 'aiedu:parent:portal', 'peoples',
        'admin', '2026-11-11 10:00:00', '', NULL, '家长绑定申请与孩子学习概览');
INSERT INTO `sys_menu`
VALUES (2280, '课时包管理', 2220, 4, 'lesson-package', 'ai-edu/admin/lesson-package/index', '', 'AiEduAdminLessonPackage', 1, 0, 'C', '0', '0', 'aiedu:lesson-package:list', 'money', 'admin', '2026-11-10 10:00:00', '', NULL, '课时包商品维护');
INSERT INTO `sys_menu`
VALUES (2281, '课时包查询', 2280, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:lesson-package:query', '#', 'admin', '2026-11-10 10:00:00', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2282, '课时包新增', 2280, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:lesson-package:add', '#', 'admin', '2026-11-10 10:00:00', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2283, '课时包修改', 2280, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:lesson-package:edit', '#', 'admin', '2026-11-10 10:00:00', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2284, '课时包删除', 2280, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:lesson-package:remove', '#', 'admin', '2026-11-10 10:00:00', '', NULL, '');
INSERT INTO `sys_role_menu`
VALUES (1, 2280);
INSERT INTO `sys_role_menu`
VALUES (1, 2281);
INSERT INTO `sys_role_menu`
VALUES (1, 2282);
INSERT INTO `sys_role_menu`
VALUES (1, 2283);
INSERT INTO `sys_role_menu`
VALUES (1, 2284);
INSERT INTO `sys_menu`
VALUES (2285, '对账与报表', 2220, 5, 'report', 'ai-edu/admin/report/index', '', 'AiEduAdminReport', 1, 0, 'C', '0', '0', 'aiedu:report:list', 'chart', 'admin', '2026-11-10 12:00:00', '', NULL, '营收报表、订单流水导出与每日对账');
INSERT INTO `sys_menu`
VALUES (2286, '执行对账', 2285, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:report:recon', '#', 'admin', '2026-11-10 12:00:00', '', NULL, '');
INSERT INTO `sys_menu`
VALUES (2287, '报表导出', 2285, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'aiedu:report:export', '#', 'admin', '2026-11-10 12:00:00', '', NULL, '');
INSERT INTO `sys_role_menu`
VALUES (1, 2285);
INSERT INTO `sys_role_menu`
VALUES (1, 2286);
INSERT INTO `sys_role_menu`
VALUES (1, 2287);

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`
(
    `notice_id`      int                                                          NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `notice_title`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '公告标题',
    `notice_type`    char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci     NOT NULL COMMENT '公告类型（1通知 2公告）',
    `notice_content` longblob NULL COMMENT '公告内容',
    `status`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
    `create_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`         varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`notice_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------
INSERT INTO `sys_notice`
VALUES (1, '温馨提醒：2018-07-01 若依新版本发布啦', '2', 0xE696B0E78988E69CACE58685E5AEB9, '0', 'admin',
        '2025-06-04 17:33:34', '', NULL, '管理员');
INSERT INTO `sys_notice`
VALUES (2, '维护通知：2018-07-01 若依系统凌晨维护', '1', 0xE7BBB4E68AA4E58685E5AEB9, '0', 'admin', '2025-06-04 17:33:34',
        '', NULL, '管理员');

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`
(
    `oper_id`        bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    `title`          varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '模块标题',
    `business_type`  int NULL DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
    `method`         varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '方法名称',
    `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '请求方式',
    `operator_type`  int NULL DEFAULT 0 COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
    `oper_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '操作人员',
    `dept_name`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '部门名称',
    `oper_url`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '请求URL',
    `oper_ip`        varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '主机地址',
    `oper_location`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '操作地点',
    `oper_param`     varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '请求参数',
    `json_result`    varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '返回参数',
    `status`         int NULL DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
    `error_msg`      varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '错误消息',
    `oper_time`      datetime NULL DEFAULT NULL COMMENT '操作时间',
    `cost_time`      bigint NULL DEFAULT 0 COMMENT '消耗时间',
    PRIMARY KEY (`oper_id`) USING BTREE,
    INDEX            `idx_sys_oper_log_bt`(`business_type` ASC) USING BTREE,
    INDEX            `idx_sys_oper_log_s`(`status` ASC) USING BTREE,
    INDEX            `idx_sys_oper_log_ot`(`oper_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 193 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------
INSERT INTO `sys_oper_log`
VALUES (100, '用户管理', 1, 'com.ruoyi.system.controller.SysUserController.add()', 'POST', 1, 'admin', NULL, '/user',
        '192.168.112.1', '',
        '{\"admin\":false,\"createBy\":\"admin\",\"deptId\":100,\"email\":\"3012577692zsx@gmail.com\",\"nickName\":\"121\",\"params\":{},\"phonenumber\":\"15090671274\",\"postIds\":[1],\"remark\":\"2121\",\"roleIds\":[2],\"sex\":\"0\",\"status\":\"0\",\"userId\":100,\"userName\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-27 18:00:53', 284);
INSERT INTO `sys_oper_log`
VALUES (101, '用户管理', 2, 'com.ruoyi.system.controller.SysUserController.edit()', 'PUT', 1, 'admin', NULL, '/user',
        '192.168.112.1', '',
        '{\"admin\":false,\"avatar\":\"\",\"createBy\":\"admin\",\"createTime\":\"2026-04-27 18:00:51\",\"delFlag\":\"0\",\"dept\":{\"ancestors\":\"0\",\"children\":[],\"deptId\":100,\"deptName\":\"若依科技\",\"leader\":\"若依\",\"orderNum\":0,\"params\":{},\"parentId\":0,\"status\":\"0\"},\"deptId\":100,\"email\":\"3012577692zsx@gmail.com\",\"loginIp\":\"\",\"nickName\":\"121\",\"params\":{},\"phonenumber\":\"15090671274\",\"postIds\":[1],\"remark\":\"2121\",\"roleIds\":[],\"roles\":[{\"admin\":false,\"dataScope\":\"2\",\"deptCheckStrictly\":false,\"flag\":false,\"menuCheckStrictly\":false,\"params\":{},\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\"}],\"sex\":\"0\",\"status\":\"0\",\"updateBy\":\"admin\",\"userId\":100,\"userName\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 10:48:24', 107);
INSERT INTO `sys_oper_log`
VALUES (102, '角色管理', 2, 'com.ruoyi.system.controller.SysRoleController.dataScope()', 'PUT', 1, 'admin', NULL,
        '/role/dataScope', '192.168.112.1', '',
        '{\"admin\":false,\"createTime\":\"2025-06-04 17:33:33\",\"dataScope\":\"1\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"deptIds\":[],\"flag\":false,\"menuCheckStrictly\":true,\"params\":{},\"remark\":\"普通角色\",\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 10:56:07', 17);
INSERT INTO `sys_oper_log`
VALUES (103, '角色管理', 4, 'com.ruoyi.system.controller.SysRoleController.selectAuthUserAll()', 'PUT', 1, 'admin',
        NULL, '/role/authUser/selectAll', '192.168.112.1', '', '{\"roleId\":\"2\",\"userIds\":\"100\"}',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 10:57:50', 7);
INSERT INTO `sys_oper_log`
VALUES (104, '个人信息', 2, 'com.ruoyi.system.controller.SysProfileController.updatePwd()', 'PUT', 1, 'zsx', NULL,
        '/user/profile/updatePwd', '192.168.112.1', '', '{} ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL,
        '2026-04-28 11:02:58', 537);
INSERT INTO `sys_oper_log`
VALUES (105, '用户管理', 2, 'com.ruoyi.system.controller.SysUserController.changeStatus()', 'PUT', 1, 'admin', NULL,
        '/user/changeStatus', '192.168.112.1', '', '{\"admin\":true,\"params\":{},\"status\":\"1\",\"userId\":1} ',
        NULL, 1, '不允许操作超级管理员用户', '2026-04-28 11:08:38', 4);
INSERT INTO `sys_oper_log`
VALUES (106, '用户管理', 2, 'com.ruoyi.system.controller.SysUserController.changeStatus()', 'PUT', 1, 'admin', NULL,
        '/user/changeStatus', '192.168.112.1', '', '{\"admin\":true,\"params\":{},\"status\":\"1\",\"userId\":1} ',
        NULL, 1, '不允许操作超级管理员用户', '2026-04-28 11:08:45', 2);
INSERT INTO `sys_oper_log`
VALUES (107, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/4', '192.168.112.1', '', '4 ', '{\"msg\":\"菜单已分配,不允许删除\",\"code\":601}', 0, NULL,
        '2026-04-28 11:13:25', 11);
INSERT INTO `sys_oper_log`
VALUES (108, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"createTime\":\"2025-06-04 17:33:33\",\"icon\":\"guide\",\"isCache\":\"0\",\"isFrame\":\"0\",\"menuId\":4,\"menuName\":\"若依官网\",\"menuType\":\"M\",\"orderNum\":4,\"params\":{},\"parentId\":0,\"path\":\"http://ruoyi.vip\",\"perms\":\"\",\"query\":\"\",\"routeName\":\"\",\"status\":\"1\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 11:13:35', 58);
INSERT INTO `sys_oper_log`
VALUES (109, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/4', '192.168.112.1', '', '4 ', '{\"msg\":\"菜单已分配,不允许删除\",\"code\":601}', 0, NULL,
        '2026-04-28 11:13:38', 3);
INSERT INTO `sys_oper_log`
VALUES (110, '角色管理', 2, 'com.ruoyi.system.controller.SysRoleController.dataScope()', 'PUT', 1, 'zsx', NULL,
        '/role/dataScope', '192.168.112.1', '',
        '{\"admin\":false,\"createTime\":\"2025-06-04 17:33:33\",\"dataScope\":\"3\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"deptIds\":[],\"flag\":false,\"menuCheckStrictly\":true,\"params\":{},\"remark\":\"普通角色\",\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 11:14:09', 18);
INSERT INTO `sys_oper_log`
VALUES (111, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/4', '192.168.112.1', '', '4 ', '{\"msg\":\"菜单已分配,不允许删除\",\"code\":601}', 0, NULL,
        '2026-04-28 11:14:20', 2);
INSERT INTO `sys_oper_log`
VALUES (112, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/4', '192.168.112.1', '', '4 ', '{\"msg\":\"菜单已分配,不允许删除\",\"code\":601}', 0, NULL,
        '2026-04-28 11:14:26', 5);
INSERT INTO `sys_oper_log`
VALUES (113, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/4', '192.168.112.1', '', '4 ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 11:17:09',
        13);
INSERT INTO `sys_oper_log`
VALUES (114, '角色管理', 2, 'com.ruoyi.system.controller.SysRoleController.edit()', 'PUT', 1, 'zsx', NULL, '/role',
        '192.168.112.1', '',
        '{\"admin\":false,\"createTime\":\"2025-06-04 17:33:33\",\"dataScope\":\"3\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[1,100,1000,1001,1002,1003,1004,1005,1006,101,1007,1008,1009,1010,1011,102,1012,1013,1014,1015,103,1016,1017,1018,1019,104,1020,1021,1022,1023,1024,105,1025,1026,1027,1028,1029,106,1030,1031,1032,1033,1034,107,1035,1036,1037,1038,108,500,1039,1040,1041,501,1042,1043,1044,1045,2,109,1046,1047,1048,110,1049,1050,1051,1052,1053,1054,111,112,113,3,114,115,1055,1056,1058,1057,1059,1060,116],\"params\":{},\"remark\":\"普通角色\",\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\",\"updateBy\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 11:46:31', 38);
INSERT INTO `sys_oper_log`
VALUES (115, '角色管理', 2, 'com.ruoyi.system.controller.SysRoleController.dataScope()', 'PUT', 1, 'zsx', NULL,
        '/role/dataScope', '192.168.112.1', '',
        '{\"admin\":false,\"createTime\":\"2025-06-04 17:33:33\",\"dataScope\":\"1\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"deptIds\":[],\"flag\":false,\"menuCheckStrictly\":true,\"params\":{},\"remark\":\"普通角色\",\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 11:46:44', 8);
INSERT INTO `sys_oper_log`
VALUES (116, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"workflow/task/todo\",\"createTime\":\"2026-04-28 13:56:40\",\"icon\":\"message\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2101,\"menuName\":\"待办列表\",\"menuType\":\"C\",\"orderNum\":1,\"params\":{},\"parentId\":2100,\"path\":\"todo\",\"perms\":\"workflow:task:todo\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:08:42', 11);
INSERT INTO `sys_oper_log`
VALUES (117, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"workflow/task/done\",\"createTime\":\"2026-04-28 13:56:40\",\"icon\":\"checkbox\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2102,\"menuName\":\"已办列表\",\"menuType\":\"C\",\"orderNum\":2,\"params\":{},\"parentId\":2100,\"path\":\"done\",\"perms\":\"workflow:task:done\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:08:59', 15);
INSERT INTO `sys_oper_log`
VALUES (118, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"workflow/instance/my\",\"createTime\":\"2026-04-28 13:56:40\",\"icon\":\"user\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2103,\"menuName\":\"我的实例\",\"menuType\":\"C\",\"orderNum\":3,\"params\":{},\"parentId\":2100,\"path\":\"myInstance\",\"perms\":\"workflow:instance:myList\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:09:11', 9);
INSERT INTO `sys_oper_log`
VALUES (119, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"workflow/definition/index\",\"createTime\":\"2026-04-28 13:56:40\",\"icon\":\"tree-table\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2104,\"menuName\":\"流程定义\",\"menuType\":\"C\",\"orderNum\":4,\"params\":{},\"parentId\":2100,\"path\":\"wfDefinition\",\"perms\":\"workflow:definition:list\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:09:24', 9);
INSERT INTO `sys_oper_log`
VALUES (120, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"createTime\":\"2026-04-28 13:56:40\",\"icon\":\"guide\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2100,\"menuName\":\"流程审批\",\"menuType\":\"M\",\"orderNum\":5,\"params\":{},\"parentId\":0,\"path\":\"workflow\",\"perms\":\"\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:09:52', 12);
INSERT INTO `sys_oper_log`
VALUES (121, 'WfDefinition', 1, 'com.ruoyi.workflow.controller.WfDefinitionController.add()', 'POST', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 14:11:06\",\"defId\":2,\"defKey\":\"Take_leave\",\"name\":\"请假\",\"params\":{},\"remark\":\"\",\"status\":\"0\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:11:06', 73);
INSERT INTO `sys_oper_log`
VALUES (122, '字典类型', 1, 'com.ruoyi.system.controller.SysDictTypeController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/type', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"dictName\":\"业务类型\",\"dictType\":\"wf_business_type\",\"params\":{},\"remark\":\"流程审批业务\",\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:51:36', 23);
INSERT INTO `sys_oper_log`
VALUES (123, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"请假\",\"dictSort\":0,\"dictType\":\"wf_business_type\",\"dictValue\":\"0\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:53:02', 12);
INSERT INTO `sys_oper_log`
VALUES (124, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"加班\",\"dictSort\":1,\"dictType\":\"wf_business_type\",\"dictValue\":\"1\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:53:22', 9);
INSERT INTO `sys_oper_log`
VALUES (125, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"报销\",\"dictSort\":2,\"dictType\":\"wf_business_type\",\"dictValue\":\"2\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:53:34', 51);
INSERT INTO `sys_oper_log`
VALUES (126, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"出差\",\"dictSort\":3,\"dictType\":\"wf_business_type\",\"dictValue\":\"3\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 14:53:50', 10);
INSERT INTO `sys_oper_log`
VALUES (127, 'WfDefinition', 3, 'com.ruoyi.workflow.controller.WfDefinitionController.remove()', 'DELETE', 1, 'zsx',
        NULL, '/definition/2', '192.168.112.1', '', '[2] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL,
        '2026-04-28 15:01:53', 31);
INSERT INTO `sys_oper_log`
VALUES (128, 'WfDefinition', 3, 'com.ruoyi.workflow.controller.WfDefinitionController.remove()', 'DELETE', 1, 'zsx',
        NULL, '/definition/1', '192.168.112.1', '', '[1] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL,
        '2026-04-28 15:01:55', 9);
INSERT INTO `sys_oper_log`
VALUES (129, 'WfDefinition', 1, 'com.ruoyi.workflow.controller.WfDefinitionController.add()', 'POST', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 15:02:16\",\"defId\":3,\"defKey\":\"cy\",\"name\":\"产研中心流程审批\",\"params\":{},\"remark\":\"\",\"status\":\"0\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:02:16', 10);
INSERT INTO `sys_oper_log`
VALUES (130, '字典类型', 1, 'com.ruoyi.system.controller.SysDictTypeController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/type', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"dictName\":\"流程事务分类\",\"dictType\":\"wf_process_category\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:49:14', 23);
INSERT INTO `sys_oper_log`
VALUES (131, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"财务支付审批\",\"dictSort\":0,\"dictType\":\"wf_process_category\",\"dictValue\":\"0\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:49:44', 29);
INSERT INTO `sys_oper_log`
VALUES (132, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"人力事务审批\",\"dictSort\":1,\"dictType\":\"wf_process_category\",\"dictValue\":\"1\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:50:08', 12);
INSERT INTO `sys_oper_log`
VALUES (133, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"行政事务审批\",\"dictSort\":2,\"dictType\":\"wf_process_category\",\"dictValue\":\"2\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:50:30', 89);
INSERT INTO `sys_oper_log`
VALUES (134, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"管理类事务审批\",\"dictSort\":3,\"dictType\":\"wf_process_category\",\"dictValue\":\"3\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:50:49', 23);
INSERT INTO `sys_oper_log`
VALUES (135, 'WfDefinition', 3, 'com.ruoyi.workflow.controller.WfDefinitionController.remove()', 'DELETE', 1, 'zsx',
        NULL, '/definition/1', '192.168.112.1', '', '[1] ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL,
        '2026-04-28 15:50:59', 51);
INSERT INTO `sys_oper_log`
VALUES (136, 'WfDefinition', 1, 'com.ruoyi.workflow.controller.WfDefinitionController.add()', 'POST', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 15:52:34\",\"defId\":2,\"defKey\":\"leave\",\"defaultBusinessType\":\"0\",\"icon\":\"\",\"name\":\"测试请假\",\"params\":{},\"remark\":\"\",\"sortOrder\":0,\"status\":\"0\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 15:52:34', 68);
INSERT INTO `sys_oper_log`
VALUES (137, '字典数据', 1, 'com.ruoyi.system.controller.SysDictDataController.add()', 'POST', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"default\":false,\"dictLabel\":\"其他事务审批\",\"dictSort\":5,\"dictType\":\"wf_process_category\",\"dictValue\":\"5\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:00:57', 9);
INSERT INTO `sys_oper_log`
VALUES (138, 'WfDefinition', 1, 'com.ruoyi.workflow.controller.WfDefinitionController.add()', 'POST', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"5\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:01:24\",\"defId\":3,\"defKey\":\"1211\",\"defaultBusinessType\":\"2\",\"icon\":\"\",\"name\":\"121\",\"params\":{},\"remark\":\"\",\"sortOrder\":1,\"status\":\"0\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:01:24', 10);
INSERT INTO `sys_oper_log`
VALUES (139, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 15:52:35\",\"defId\":2,\"defKey\":\"leave\",\"defaultBusinessType\":\"0\",\"icon\":\"emoji\",\"name\":\"测试请假\",\"params\":{},\"remark\":\"\",\"sortOrder\":0,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:04:31\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:04:31', 15);
INSERT INTO `sys_oper_log`
VALUES (140, 'WfDefinition', 1, 'com.ruoyi.workflow.controller.WfDefinitionController.add()', 'POST', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:05:11\",\"defId\":4,\"defKey\":\"2312\",\"defaultBusinessType\":\"3\",\"icon\":\"\",\"name\":\"2121\",\"params\":{},\"remark\":\"\",\"sortOrder\":2,\"status\":\"0\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:05:11', 5);
INSERT INTO `sys_oper_log`
VALUES (141, 'WfDefinition', 1, 'com.ruoyi.workflow.controller.WfDefinitionController.add()', 'POST', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"3\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:10:30\",\"defId\":5,\"defKey\":\"3232\",\"defaultBusinessType\":\"3\",\"icon\":\"3232\",\"name\":\"3232\",\"params\":{},\"remark\":\"\",\"sortOrder\":0,\"status\":\"0\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:10:30', 11);
INSERT INTO `sys_oper_log`
VALUES (142, '字典数据', 2, 'com.ruoyi.system.controller.SysDictDataController.edit()', 'PUT', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 14:53:02\",\"default\":false,\"dictCode\":100,\"dictLabel\":\"请假\",\"dictSort\":0,\"dictType\":\"wf_business_type\",\"dictValue\":\"leave\",\"isDefault\":\"N\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\",\"updateBy\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:43:04', 14);
INSERT INTO `sys_oper_log`
VALUES (143, '字典数据', 2, 'com.ruoyi.system.controller.SysDictDataController.edit()', 'PUT', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 14:53:22\",\"default\":false,\"dictCode\":101,\"dictLabel\":\"加班\",\"dictSort\":1,\"dictType\":\"wf_business_type\",\"dictValue\":\"overtime\",\"isDefault\":\"N\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\",\"updateBy\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:44:01', 10);
INSERT INTO `sys_oper_log`
VALUES (144, '字典数据', 2, 'com.ruoyi.system.controller.SysDictDataController.edit()', 'PUT', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 14:53:34\",\"default\":false,\"dictCode\":102,\"dictLabel\":\"报销\",\"dictSort\":2,\"dictType\":\"wf_business_type\",\"dictValue\":\"expense\",\"isDefault\":\"N\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\",\"updateBy\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:44:15', 23);
INSERT INTO `sys_oper_log`
VALUES (145, '字典数据', 2, 'com.ruoyi.system.controller.SysDictDataController.edit()', 'PUT', 1, 'zsx', NULL,
        '/dict/data', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 14:53:50\",\"default\":false,\"dictCode\":103,\"dictLabel\":\"出差\",\"dictSort\":3,\"dictType\":\"wf_business_type\",\"dictValue\":\"travel\",\"isDefault\":\"N\",\"listClass\":\"default\",\"params\":{},\"status\":\"0\",\"updateBy\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:44:26', 8);
INSERT INTO `sys_oper_log`
VALUES (146, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"3\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:10:30\",\"defId\":5,\"defKey\":\"3232\",\"defaultBusinessType\":\"travel\",\"icon\":\"3232\",\"name\":\"3232\",\"params\":{},\"remark\":\"\",\"sortOrder\":0,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:45:33\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:45:33', 11);
INSERT INTO `sys_oper_log`
VALUES (147, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 15:52:35\",\"defId\":2,\"defKey\":\"leave\",\"defaultBusinessType\":\"expense\",\"icon\":\"emoji\",\"name\":\"测试请假\",\"params\":{},\"remark\":\"\",\"sortOrder\":0,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:45:39\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:45:39', 9);
INSERT INTO `sys_oper_log`
VALUES (148, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 15:52:35\",\"defId\":2,\"defKey\":\"leave\",\"defaultBusinessType\":\"leave\",\"icon\":\"emoji\",\"name\":\"测试请假\",\"params\":{},\"remark\":\"\",\"sortOrder\":0,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:45:43\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:45:43', 9);
INSERT INTO `sys_oper_log`
VALUES (149, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"5\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:01:24\",\"defId\":3,\"defKey\":\"1211\",\"defaultBusinessType\":\"overtime\",\"icon\":\"\",\"name\":\"121\",\"params\":{},\"remark\":\"\",\"sortOrder\":1,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:45:49\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:45:49', 10);
INSERT INTO `sys_oper_log`
VALUES (150, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:05:11\",\"defId\":4,\"defKey\":\"2312\",\"defaultBusinessType\":\"travel\",\"icon\":\"\",\"name\":\"2121\",\"params\":{},\"remark\":\"\",\"sortOrder\":2,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:45:53\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:45:53', 12);
INSERT INTO `sys_oper_log`
VALUES (151, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"0\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 16:05:11\",\"defId\":4,\"defKey\":\"2312\",\"defaultBusinessType\":\"expense\",\"icon\":\"\",\"name\":\"2121\",\"params\":{},\"remark\":\"\",\"sortOrder\":2,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 16:46:00\",\"version\":1} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 16:46:00', 9);
INSERT INTO `sys_oper_log`
VALUES (152, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"5\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"Leader\\\",\\\"assigneeUserId\\\":1,\\\"next\\\":\\\"end\\\"},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 20:12:03\",\"defId\":6,\"defKey\":\"1211\",\"defaultBusinessType\":\"overtime\",\"icon\":\"\",\"name\":\"加班加班\",\"params\":{},\"remark\":\"\",\"sortOrder\":1,\"status\":\"1\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 20:12:48\",\"version\":2} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-28 20:12:50', 73);
INSERT INTO `sys_oper_log`
VALUES (153, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"5\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"指定上级\\\",\\\"next\\\":\\\"task1\\\",\\\"assigneeUserIds\\\":[1,100],\\\"multiApprover\\\":true,\\\"signType\\\":\\\"all\\\"},\\\"task1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"HRBP\\\",\\\"next\\\":\\\"end\\\",\\\"assigneeUserId\\\":1},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-28 20:12:03\",\"defId\":6,\"defKey\":\"1211\",\"defaultBusinessType\":\"overtime\",\"icon\":\"\",\"name\":\"加班加班\",\"params\":{},\"remark\":\"\",\"sortOrder\":1,\"status\":\"0\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-28 20:13:07\",\"version\":2} ',
        NULL, 1, '已发布版本不可直接改流程图，请先创建新版本', '2026-04-29 10:29:38', 72);
INSERT INTO `sys_oper_log`
VALUES (154, 'WfDefinition', 2, 'com.ruoyi.workflow.controller.WfDefinitionController.edit()', 'PUT', 1, 'zsx', NULL,
        '/definition', '192.168.112.1', '',
        '{\"categoryCode\":\"5\",\"content\":\"{\\\"startNode\\\":\\\"start\\\",\\\"nodes\\\":{\\\"start\\\":{\\\"type\\\":\\\"start\\\",\\\"next\\\":\\\"approve1\\\"},\\\"approve1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"直属上级\\\",\\\"next\\\":\\\"task1\\\",\\\"assigneeUserIds\\\":[1,100],\\\"multiApprover\\\":true,\\\"signType\\\":\\\"all\\\"},\\\"task1\\\":{\\\"type\\\":\\\"task\\\",\\\"name\\\":\\\"HRBP\\\",\\\"next\\\":\\\"end\\\",\\\"assigneeUserId\\\":1},\\\"end\\\":{\\\"type\\\":\\\"end\\\"}}}\",\"createBy\":\"zsx\",\"createTime\":\"2026-04-29 10:29:50\",\"defId\":7,\"defKey\":\"1211\",\"defaultBusinessType\":\"overtime\",\"icon\":\"\",\"name\":\"加班加班\",\"params\":{},\"remark\":\"\",\"sortOrder\":1,\"status\":\"1\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-04-29 10:30:28\",\"version\":3} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 10:30:28', 19);
INSERT INTO `sys_oper_log`
VALUES (155, '用户委托代理', 1, 'com.ruoyi.workflow.controller.WfUserDelegateController.add()', 'POST', 1, NULL, NULL,
        '/delegate', '127.0.0.1', '',
        '{\"createBy\":\"\",\"createTime\":\"2026-04-29 17:49:51\",\"delegateId\":1,\"delegateToId\":100,\"delegatorId\":2,\"enabled\":\"1\",\"endTime\":\"2026-05-01 17:49:51\",\"params\":{},\"processDefKey\":\"1211\",\"remark\":\"smoke-e2e-auto\",\"startTime\":\"2026-04-29 17:44:51\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 17:49:51', 103);
INSERT INTO `sys_oper_log`
VALUES (156, '用户委托代理', 1, 'com.ruoyi.workflow.controller.WfUserDelegateController.add()', 'POST', 1, 'zsx', NULL,
        '/delegate', '127.0.0.1', '',
        '{\"delegateToId\":100,\"delegatorId\":2,\"enabled\":\"1\",\"endTime\":\"2026-05-01 17:50:46\",\"params\":{},\"processDefKey\":\"1211\",\"remark\":\"smoke-e2e-auto\",\"startTime\":\"2026-04-29 17:45:46\"} ',
        NULL, 1, '委托时间范围与已有启用配置冲突', '2026-04-29 17:50:46', 9);
INSERT INTO `sys_oper_log`
VALUES (157, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"workflow/delegate/index\",\"createTime\":\"2026-04-29 17:42:56\",\"icon\":\"user\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2121,\"menuName\":\"委托管理\",\"menuType\":\"C\",\"orderNum\":5,\"params\":{},\"parentId\":2100,\"path\":\"delegate\",\"perms\":\"workflow:delegate:list\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 18:03:58', 45);
INSERT INTO `sys_oper_log`
VALUES (158, '用户委托代理', 1, 'com.ruoyi.workflow.controller.WfUserDelegateController.add()', 'POST', 1, 'zsx', NULL,
        '/delegate', '192.168.112.1', '',
        '{\"createBy\":\"zsx\",\"createTime\":\"2026-04-29 18:35:28\",\"delegateId\":2,\"delegateToId\":100,\"delegatorId\":1,\"enabled\":\"1\",\"endTime\":\"2026-04-30 00:00:00\",\"params\":{},\"processDefKey\":\"leave\",\"startTime\":\"2026-04-29 18:35:22\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 18:35:28', 57);
INSERT INTO `sys_oper_log`
VALUES (159, '用户管理', 1, 'com.ruoyi.system.controller.SysUserController.add()', 'POST', 1, 'ry', NULL, '/user',
        '192.168.112.1', '',
        '{\"admin\":false,\"createBy\":\"ry\",\"deptId\":100,\"nickName\":\"test\",\"params\":{},\"postIds\":[],\"roleIds\":[],\"sex\":\"0\",\"status\":\"0\",\"userId\":1001,\"userName\":\"test\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 18:43:25', 129);
INSERT INTO `sys_oper_log`
VALUES (160, '用户管理', 4, 'com.ruoyi.system.controller.SysUserController.insertAuthRole()', 'PUT', 1, 'zsx', NULL,
        '/user/authRole', '192.168.112.1', '', '{\"roleIds\":\"2\",\"userId\":\"1001\"}',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 18:44:18', 16);
INSERT INTO `sys_oper_log`
VALUES (161, '用户管理', 4, 'com.ruoyi.system.controller.SysUserController.insertAuthRole()', 'PUT', 1, 'zsx', NULL,
        '/user/authRole', '192.168.112.1', '', '{\"roleIds\":\"2\",\"userId\":\"1001\"}',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-04-29 18:50:04', 16);
INSERT INTO `sys_oper_log`
VALUES (162, '菜单管理', 1, 'com.ruoyi.system.controller.SysMenuController.add()', 'POST', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/admin/order/index\",\"createBy\":\"zsx\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuName\":\"订单管理\",\"menuType\":\"C\",\"orderNum\":6,\"params\":{},\"parentId\":2200,\"path\":\"order\",\"status\":\"0\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 10:57:41', 38);
INSERT INTO `sys_oper_log`
VALUES (163, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/admin/order/index\",\"createTime\":\"2026-06-16 10:57:41\",\"icon\":\"user\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2217,\"menuName\":\"订单管理\",\"menuType\":\"C\",\"orderNum\":6,\"params\":{},\"parentId\":2200,\"path\":\"order\",\"perms\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 10:58:34', 15);
INSERT INTO `sys_oper_log`
VALUES (164, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/2217', '192.168.112.1', '', '2217 ', '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL,
        '2026-06-16 11:41:13', 20);
INSERT INTO `sys_oper_log`
VALUES (165, '套餐管理', 2, 'com.ruoyi.aiedu.controller.AiAdminPlanController.editStatus()', 'PUT', 1, 'zsx', NULL,
        '/admin/plan/status', '192.168.112.1', '', '{\"planId\":1,\"status\":\"1\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 11:47:15', 45);
INSERT INTO `sys_oper_log`
VALUES (166, '套餐管理', 2, 'com.ruoyi.aiedu.controller.AiAdminPlanController.editStatus()', 'PUT', 1, 'zsx', NULL,
        '/admin/plan/status', '192.168.112.1', '', '{\"planId\":1,\"status\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 11:47:31', 5);
INSERT INTO `sys_oper_log`
VALUES (167, '套餐管理', 2, 'com.ruoyi.aiedu.controller.AiAdminPlanController.edit()', 'PUT', 1, 'zsx', NULL,
        '/admin/plan', '192.168.112.1', '',
        '{\"description\":\"P0 主推商业化套餐\",\"displayOrder\":2,\"isRecommended\":\"1\",\"planCode\":\"PRO\",\"planId\":2,\"planLevel\":2,\"planName\":\"专业会员\",\"priceAmount\":30,\"priceUnit\":\"MONTH\",\"status\":\"0\",\"subTitle\":\"适合课堂高频使用与导出\",\"themeColor\":\"#2563eb\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-06-16 13:32:10.298\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 13:32:10', 11);
INSERT INTO `sys_oper_log`
VALUES (168, '套餐管理', 2, 'com.ruoyi.aiedu.controller.AiAdminPlanController.edit()', 'PUT', 1, 'zsx', NULL,
        '/admin/plan', '192.168.112.1', '',
        '{\"description\":\"基础体验套餐\",\"displayOrder\":1,\"isRecommended\":\"0\",\"planCode\":\"FREE\",\"planId\":1,\"planLevel\":1,\"planName\":\"免费版11\",\"priceAmount\":0,\"priceUnit\":\"MONTH\",\"status\":\"0\",\"subTitle\":\"适合轻量体验与初次试用\",\"themeColor\":\"#64748b\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-06-16 13:53:25.749\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 13:53:25', 7);
INSERT INTO `sys_oper_log`
VALUES (169, '套餐管理', 2, 'com.ruoyi.aiedu.controller.AiAdminPlanController.edit()', 'PUT', 1, 'zsx', NULL,
        '/admin/plan', '192.168.112.1', '',
        '{\"description\":\"基础体验套餐\",\"displayOrder\":1,\"isRecommended\":\"0\",\"planCode\":\"FREE\",\"planId\":1,\"planLevel\":1,\"planName\":\"免费版\",\"priceAmount\":0,\"priceUnit\":\"MONTH\",\"status\":\"0\",\"subTitle\":\"适合轻量体验与初次试用\",\"themeColor\":\"#64748b\",\"updateBy\":\"zsx\",\"updateTime\":\"2026-06-16 13:53:31.357\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-16 13:53:31', 5);
INSERT INTO `sys_oper_log`
VALUES (170, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/warning/index\",\"createTime\":\"2026-06-17 10:46:38\",\"icon\":\"warning\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2240,\"menuName\":\"学情预警\",\"menuType\":\"C\",\"orderNum\":6,\"params\":{},\"parentId\":2200,\"path\":\"warning\",\"perms\":\"aiedu:warning:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 11:04:05', 31);
INSERT INTO `sys_oper_log`
VALUES (171, '角色管理', 2, 'com.ruoyi.system.controller.SysRoleController.edit()', 'PUT', 1, 'zsx', NULL, '/role',
        '192.168.112.1', '',
        '{\"admin\":false,\"createTime\":\"2025-06-04 17:33:33\",\"dataScope\":\"1\",\"delFlag\":\"0\",\"deptCheckStrictly\":true,\"flag\":false,\"menuCheckStrictly\":true,\"menuIds\":[1,100,1000,1001,1002,1003,1004,1005,1006,101,1007,1008,1009,1010,1011,102,1012,1013,1014,1015,103,1016,1017,1018,1019,104,1020,1021,1022,1023,1024,105,1025,1026,1027,1028,1029,106,1030,1031,1032,1033,1034,107,1035,1036,1037,1038,108,500,1039,1040,1041,501,1042,1043,1044,1045,2,109,1046,1047,1048,110,1049,1050,1051,1052,1053,1054,111,112,113,3,114,115,1055,1056,1058,1057,1059,1060,116,2100,2101,2110,2102,2103,2111,2112,2113,2104,2114,2115,2116,2117,2121,2122,2123,2124,2125,2200,2201,2210,2202,2211,2212,2213,2203,2214,2204,2215,2205,2216,2240,2241,2242,2243,2250,2251,2252,2253,2254,2255,2256,2257,2258,2259,2260,2261,2262,2263,2270,2271,2272,2273,2274,2275],\"params\":{},\"remark\":\"普通角色\",\"roleId\":2,\"roleKey\":\"common\",\"roleName\":\"普通角色\",\"roleSort\":2,\"status\":\"0\",\"updateBy\":\"zsx\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 11:05:59', 101);
INSERT INTO `sys_oper_log`
VALUES (172, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/communication/index\",\"createTime\":\"2026-06-17 10:46:46\",\"icon\":\"clipboard\",\"isCache\":\"1\",\"isFrame\":\"1\",\"menuId\":2270,\"menuName\":\"家校沟通\",\"menuType\":\"C\",\"orderNum\":10,\"params\":{},\"parentId\":2200,\"path\":\"communication\",\"perms\":\"aiedu:communication:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:32:41', 12);
INSERT INTO `sys_oper_log`
VALUES (173, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/attendance/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"user\",\"isCache\":\"1\",\"isFrame\":\"1\",\"menuId\":2260,\"menuName\":\"考勤管理\",\"menuType\":\"C\",\"orderNum\":9,\"params\":{},\"parentId\":2200,\"path\":\"attendance\",\"perms\":\"aiedu:attendance:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:33:10', 6);
INSERT INTO `sys_oper_log`
VALUES (174, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/schedule/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"date\",\"isCache\":\"1\",\"isFrame\":\"1\",\"menuId\":2250,\"menuName\":\"排课管理\",\"menuType\":\"C\",\"orderNum\":7,\"params\":{},\"parentId\":2200,\"path\":\"schedule\",\"perms\":\"aiedu:schedule:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:33:20', 8);
INSERT INTO `sys_oper_log`
VALUES (175, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/2256', '192.168.112.1', '', '2256 ', '{\"msg\":\"存在子菜单,不允许删除\",\"code\":601}', 0, NULL,
        '2026-06-17 13:33:44', 3);
INSERT INTO `sys_oper_log`
VALUES (176, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/schedule/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"date\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2250,\"menuName\":\"排课管理\",\"menuType\":\"C\",\"orderNum\":7,\"params\":{},\"parentId\":2200,\"path\":\"schedule\",\"perms\":\"aiedu:schedule:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:38:21', 30);
INSERT INTO `sys_oper_log`
VALUES (177, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/schedule/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"time\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2256,\"menuName\":\"课时管理\",\"menuType\":\"C\",\"orderNum\":8,\"params\":{},\"parentId\":2200,\"path\":\"session\",\"perms\":\"aiedu:session:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:38:31', 6);
INSERT INTO `sys_oper_log`
VALUES (178, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/communication/index\",\"createTime\":\"2026-06-17 10:46:46\",\"icon\":\"clipboard\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2270,\"menuName\":\"家校沟通\",\"menuType\":\"C\",\"orderNum\":10,\"params\":{},\"parentId\":2200,\"path\":\"communication\",\"perms\":\"aiedu:communication:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:38:37', 6);
INSERT INTO `sys_oper_log`
VALUES (179, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/attendance/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"user\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2260,\"menuName\":\"考勤管理\",\"menuType\":\"C\",\"orderNum\":9,\"params\":{},\"parentId\":2200,\"path\":\"attendance\",\"perms\":\"aiedu:attendance:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:38:41', 7);
INSERT INTO `sys_oper_log`
VALUES (180, '菜单管理', 3, 'com.ruoyi.system.controller.SysMenuController.remove()', 'DELETE', 1, 'zsx', NULL,
        '/menu/2256', '192.168.112.1', '', '2256 ', '{\"msg\":\"存在子菜单,不允许删除\",\"code\":601}', 0, NULL,
        '2026-06-17 13:39:19', 2);
INSERT INTO `sys_oper_log`
VALUES (181, '菜单管理', 1, 'com.ruoyi.system.controller.SysMenuController.add()', 'POST', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/classroom/index\",\"createBy\":\"zsx\",\"icon\":\"dict\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuName\":\"班级管理\",\"menuType\":\"C\",\"orderNum\":11,\"params\":{},\"parentId\":2200,\"path\":\"classroom\",\"status\":\"0\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-06-17 13:42:33', 8);
INSERT INTO `sys_oper_log`
VALUES (182, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/warning/index\",\"createTime\":\"2026-06-17 10:46:38\",\"icon\":\"redis\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2240,\"menuName\":\"学情预警\",\"menuType\":\"C\",\"orderNum\":6,\"params\":{},\"parentId\":2200,\"path\":\"warning\",\"perms\":\"aiedu:warning:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-14 11:20:28', 21);
INSERT INTO `sys_oper_log`
VALUES (183, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\" /ai-edu/schedule/session\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"time\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2256,\"menuName\":\"课时管理\",\"menuType\":\"C\",\"orderNum\":8,\"params\":{},\"parentId\":2200,\"path\":\"session\",\"perms\":\"aiedu:session:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-14 11:20:52', 7);
INSERT INTO `sys_oper_log`
VALUES (184, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\" ai-edu/schedule/session\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"time\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2256,\"menuName\":\"课时管理\",\"menuType\":\"C\",\"orderNum\":8,\"params\":{},\"parentId\":2200,\"path\":\"session\",\"perms\":\"aiedu:session:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-14 11:21:27', 8);
INSERT INTO `sys_oper_log`
VALUES (185, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\" ai-edu/schedule/session\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"time\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2256,\"menuName\":\"课时管理\",\"menuType\":\"C\",\"orderNum\":8,\"params\":{},\"parentId\":2200,\"path\":\"schedule/session\",\"perms\":\"aiedu:session:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-14 11:23:04', 7);
INSERT INTO `sys_oper_log`
VALUES (186, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/schedule/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"date\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2250,\"menuName\":\"排课管理\",\"menuType\":\"C\",\"orderNum\":5,\"params\":{},\"parentId\":2200,\"path\":\"schedule\",\"perms\":\"aiedu:schedule:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:57:58', 49);
INSERT INTO `sys_oper_log`
VALUES (187, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/attendance/index\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"user\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2260,\"menuName\":\"考勤管理\",\"menuType\":\"C\",\"orderNum\":6,\"params\":{},\"parentId\":2200,\"path\":\"attendance\",\"perms\":\"aiedu:attendance:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:58:12', 10);
INSERT INTO `sys_oper_log`
VALUES (188, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\" ai-edu/schedule/session\",\"createTime\":\"2026-06-17 10:36:41\",\"icon\":\"time\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2256,\"menuName\":\"课时管理\",\"menuType\":\"C\",\"orderNum\":7,\"params\":{},\"parentId\":2200,\"path\":\"schedule/session\",\"perms\":\"aiedu:session:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:58:29', 8);
INSERT INTO `sys_oper_log`
VALUES (189, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/warning/index\",\"createTime\":\"2026-06-17 10:46:38\",\"icon\":\"redis\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2240,\"menuName\":\"学情预警\",\"menuType\":\"C\",\"orderNum\":8,\"params\":{},\"parentId\":2200,\"path\":\"warning\",\"perms\":\"aiedu:warning:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:58:34', 12);
INSERT INTO `sys_oper_log`
VALUES (190, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/communication/index\",\"createTime\":\"2026-06-17 10:46:46\",\"icon\":\"clipboard\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2270,\"menuName\":\"家校沟通\",\"menuType\":\"C\",\"orderNum\":9,\"params\":{},\"parentId\":2200,\"path\":\"communication\",\"perms\":\"aiedu:communication:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:58:51', 9);
INSERT INTO `sys_oper_log`
VALUES (191, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/classroom/index\",\"createTime\":\"2026-06-17 13:42:33\",\"icon\":\"dict\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2276,\"menuName\":\"班级管理\",\"menuType\":\"C\",\"orderNum\":10,\"params\":{},\"parentId\":2200,\"path\":\"classroom\",\"perms\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:58:59', 8);
INSERT INTO `sys_oper_log`
VALUES (192, '菜单管理', 2, 'com.ruoyi.system.controller.SysMenuController.edit()', 'PUT', 1, 'zsx', NULL, '/menu',
        '192.168.112.1', '',
        '{\"children\":[],\"component\":\"ai-edu/member/index\",\"createTime\":\"2026-05-11 13:48:04\",\"icon\":\"money\",\"isCache\":\"0\",\"isFrame\":\"1\",\"menuId\":2205,\"menuName\":\"会员中心\",\"menuType\":\"C\",\"orderNum\":11,\"params\":{},\"parentId\":2200,\"path\":\"member\",\"perms\":\"aiedu:member:overview\",\"query\":\"\",\"routeName\":\"\",\"status\":\"0\",\"updateBy\":\"zsx\",\"visible\":\"0\"} ',
        '{\"msg\":\"操作成功\",\"code\":200}', 0, NULL, '2026-07-29 10:59:10', 8);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`
(
    `post_id`     bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
    `post_code`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '岗位编码',
    `post_name`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '岗位名称',
    `post_sort`   int                                                          NOT NULL COMMENT '显示顺序',
    `status`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci     NOT NULL COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '岗位信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post`
VALUES (1, 'ceo', '董事长', 1, '0', 'admin', '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_post`
VALUES (2, 'se', '项目经理', 2, '0', 'admin', '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_post`
VALUES (3, 'hr', '人力资源', 3, '0', 'admin', '2025-06-04 17:33:33', '', NULL, '');
INSERT INTO `sys_post`
VALUES (4, 'user', '普通员工', 4, '0', 'admin', '2025-06-04 17:33:33', '', NULL, '');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`
(
    `role_id`             bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`           varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '角色名称',
    `role_key`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色权限字符串',
    `role_sort`           int                                                           NOT NULL COMMENT '显示顺序',
    `data_scope`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
    `menu_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
    `dept_check_strictly` tinyint(1) NULL DEFAULT 1 COMMENT '部门树选择项是否关联显示',
    `status`              char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci      NOT NULL COMMENT '角色状态（0正常 1停用）',
    `del_flag`            char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`         datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`         datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`              varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role`
VALUES (1, '超级管理员', 'admin', 1, '1', 1, 1, '0', '0', 'admin', '2025-06-04 17:33:33', '', NULL, '超级管理员');
INSERT INTO `sys_role`
VALUES (2, '普通角色', 'common', 2, '1', 1, 1, '0', '0', 'admin', '2025-06-04 17:33:33', 'zsx', '2026-06-17 11:05:59',
        '普通角色');

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`
(
    `role_id` bigint NOT NULL COMMENT '角色ID',
    `dept_id` bigint NOT NULL COMMENT '部门ID',
    PRIMARY KEY (`role_id`, `dept_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色和部门关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_dept
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`
(
    `role_id` bigint NOT NULL COMMENT '角色ID',
    `menu_id` bigint NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu`
VALUES (1, 2220);
INSERT INTO `sys_role_menu`
VALUES (1, 2221);
INSERT INTO `sys_role_menu`
VALUES (1, 2222);
INSERT INTO `sys_role_menu`
VALUES (1, 2223);
INSERT INTO `sys_role_menu`
VALUES (1, 2224);
INSERT INTO `sys_role_menu`
VALUES (1, 2225);
INSERT INTO `sys_role_menu`
VALUES (1, 2226);
INSERT INTO `sys_role_menu`
VALUES (1, 2227);
INSERT INTO `sys_role_menu`
VALUES (1, 2228);
INSERT INTO `sys_role_menu`
VALUES (1, 2229);
INSERT INTO `sys_role_menu`
VALUES (1, 2230);
INSERT INTO `sys_role_menu`
VALUES (1, 2240);
INSERT INTO `sys_role_menu`
VALUES (1, 2241);
INSERT INTO `sys_role_menu`
VALUES (1, 2242);
INSERT INTO `sys_role_menu`
VALUES (1, 2243);
INSERT INTO `sys_role_menu`
VALUES (1, 2250);
INSERT INTO `sys_role_menu`
VALUES (1, 2251);
INSERT INTO `sys_role_menu`
VALUES (1, 2252);
INSERT INTO `sys_role_menu`
VALUES (1, 2253);
INSERT INTO `sys_role_menu`
VALUES (1, 2254);
INSERT INTO `sys_role_menu`
VALUES (1, 2255);
INSERT INTO `sys_role_menu`
VALUES (1, 2256);
INSERT INTO `sys_role_menu`
VALUES (1, 2257);
INSERT INTO `sys_role_menu`
VALUES (1, 2258);
INSERT INTO `sys_role_menu`
VALUES (1, 2259);
INSERT INTO `sys_role_menu`
VALUES (1, 2260);
INSERT INTO `sys_role_menu`
VALUES (1, 2261);
INSERT INTO `sys_role_menu`
VALUES (1, 2262);
INSERT INTO `sys_role_menu`
VALUES (1, 2263);
INSERT INTO `sys_role_menu`
VALUES (1, 2270);
INSERT INTO `sys_role_menu`
VALUES (1, 2271);
INSERT INTO `sys_role_menu`
VALUES (1, 2272);
INSERT INTO `sys_role_menu`
VALUES (1, 2273);
INSERT INTO `sys_role_menu`
VALUES (1, 2274);
INSERT INTO `sys_role_menu`
VALUES (1, 2275);
INSERT INTO `sys_role_menu`
VALUES (1, 2277);
INSERT INTO `sys_role_menu`
VALUES (1, 2278);
INSERT INTO `sys_role_menu`
VALUES (2, 1);
INSERT INTO `sys_role_menu`
VALUES (2, 2);
INSERT INTO `sys_role_menu`
VALUES (2, 3);
INSERT INTO `sys_role_menu`
VALUES (2, 100);
INSERT INTO `sys_role_menu`
VALUES (2, 101);
INSERT INTO `sys_role_menu`
VALUES (2, 102);
INSERT INTO `sys_role_menu`
VALUES (2, 103);
INSERT INTO `sys_role_menu`
VALUES (2, 104);
INSERT INTO `sys_role_menu`
VALUES (2, 105);
INSERT INTO `sys_role_menu`
VALUES (2, 106);
INSERT INTO `sys_role_menu`
VALUES (2, 107);
INSERT INTO `sys_role_menu`
VALUES (2, 108);
INSERT INTO `sys_role_menu`
VALUES (2, 109);
INSERT INTO `sys_role_menu`
VALUES (2, 110);
INSERT INTO `sys_role_menu`
VALUES (2, 111);
INSERT INTO `sys_role_menu`
VALUES (2, 112);
INSERT INTO `sys_role_menu`
VALUES (2, 113);
INSERT INTO `sys_role_menu`
VALUES (2, 114);
INSERT INTO `sys_role_menu`
VALUES (2, 115);
INSERT INTO `sys_role_menu`
VALUES (2, 116);
INSERT INTO `sys_role_menu`
VALUES (2, 500);
INSERT INTO `sys_role_menu`
VALUES (2, 501);
INSERT INTO `sys_role_menu`
VALUES (2, 1000);
INSERT INTO `sys_role_menu`
VALUES (2, 1001);
INSERT INTO `sys_role_menu`
VALUES (2, 1002);
INSERT INTO `sys_role_menu`
VALUES (2, 1003);
INSERT INTO `sys_role_menu`
VALUES (2, 1004);
INSERT INTO `sys_role_menu`
VALUES (2, 1005);
INSERT INTO `sys_role_menu`
VALUES (2, 1006);
INSERT INTO `sys_role_menu`
VALUES (2, 1007);
INSERT INTO `sys_role_menu`
VALUES (2, 1008);
INSERT INTO `sys_role_menu`
VALUES (2, 1009);
INSERT INTO `sys_role_menu`
VALUES (2, 1010);
INSERT INTO `sys_role_menu`
VALUES (2, 1011);
INSERT INTO `sys_role_menu`
VALUES (2, 1012);
INSERT INTO `sys_role_menu`
VALUES (2, 1013);
INSERT INTO `sys_role_menu`
VALUES (2, 1014);
INSERT INTO `sys_role_menu`
VALUES (2, 1015);
INSERT INTO `sys_role_menu`
VALUES (2, 1016);
INSERT INTO `sys_role_menu`
VALUES (2, 1017);
INSERT INTO `sys_role_menu`
VALUES (2, 1018);
INSERT INTO `sys_role_menu`
VALUES (2, 1019);
INSERT INTO `sys_role_menu`
VALUES (2, 1020);
INSERT INTO `sys_role_menu`
VALUES (2, 1021);
INSERT INTO `sys_role_menu`
VALUES (2, 1022);
INSERT INTO `sys_role_menu`
VALUES (2, 1023);
INSERT INTO `sys_role_menu`
VALUES (2, 1024);
INSERT INTO `sys_role_menu`
VALUES (2, 1025);
INSERT INTO `sys_role_menu`
VALUES (2, 1026);
INSERT INTO `sys_role_menu`
VALUES (2, 1027);
INSERT INTO `sys_role_menu`
VALUES (2, 1028);
INSERT INTO `sys_role_menu`
VALUES (2, 1029);
INSERT INTO `sys_role_menu`
VALUES (2, 1030);
INSERT INTO `sys_role_menu`
VALUES (2, 1031);
INSERT INTO `sys_role_menu`
VALUES (2, 1032);
INSERT INTO `sys_role_menu`
VALUES (2, 1033);
INSERT INTO `sys_role_menu`
VALUES (2, 1034);
INSERT INTO `sys_role_menu`
VALUES (2, 1035);
INSERT INTO `sys_role_menu`
VALUES (2, 1036);
INSERT INTO `sys_role_menu`
VALUES (2, 1037);
INSERT INTO `sys_role_menu`
VALUES (2, 1038);
INSERT INTO `sys_role_menu`
VALUES (2, 1039);
INSERT INTO `sys_role_menu`
VALUES (2, 1040);
INSERT INTO `sys_role_menu`
VALUES (2, 1041);
INSERT INTO `sys_role_menu`
VALUES (2, 1042);
INSERT INTO `sys_role_menu`
VALUES (2, 1043);
INSERT INTO `sys_role_menu`
VALUES (2, 1044);
INSERT INTO `sys_role_menu`
VALUES (2, 1045);
INSERT INTO `sys_role_menu`
VALUES (2, 1046);
INSERT INTO `sys_role_menu`
VALUES (2, 1047);
INSERT INTO `sys_role_menu`
VALUES (2, 1048);
INSERT INTO `sys_role_menu`
VALUES (2, 1049);
INSERT INTO `sys_role_menu`
VALUES (2, 1050);
INSERT INTO `sys_role_menu`
VALUES (2, 1051);
INSERT INTO `sys_role_menu`
VALUES (2, 1052);
INSERT INTO `sys_role_menu`
VALUES (2, 1053);
INSERT INTO `sys_role_menu`
VALUES (2, 1054);
INSERT INTO `sys_role_menu`
VALUES (2, 1055);
INSERT INTO `sys_role_menu`
VALUES (2, 1056);
INSERT INTO `sys_role_menu`
VALUES (2, 1057);
INSERT INTO `sys_role_menu`
VALUES (2, 1058);
INSERT INTO `sys_role_menu`
VALUES (2, 1059);
INSERT INTO `sys_role_menu`
VALUES (2, 1060);
INSERT INTO `sys_role_menu`
VALUES (2, 2100);
INSERT INTO `sys_role_menu`
VALUES (2, 2101);
INSERT INTO `sys_role_menu`
VALUES (2, 2102);
INSERT INTO `sys_role_menu`
VALUES (2, 2103);
INSERT INTO `sys_role_menu`
VALUES (2, 2104);
INSERT INTO `sys_role_menu`
VALUES (2, 2110);
INSERT INTO `sys_role_menu`
VALUES (2, 2111);
INSERT INTO `sys_role_menu`
VALUES (2, 2112);
INSERT INTO `sys_role_menu`
VALUES (2, 2113);
INSERT INTO `sys_role_menu`
VALUES (2, 2114);
INSERT INTO `sys_role_menu`
VALUES (2, 2115);
INSERT INTO `sys_role_menu`
VALUES (2, 2116);
INSERT INTO `sys_role_menu`
VALUES (2, 2117);
INSERT INTO `sys_role_menu`
VALUES (2, 2121);
INSERT INTO `sys_role_menu`
VALUES (2, 2122);
INSERT INTO `sys_role_menu`
VALUES (2, 2123);
INSERT INTO `sys_role_menu`
VALUES (2, 2124);
INSERT INTO `sys_role_menu`
VALUES (2, 2125);
INSERT INTO `sys_role_menu`
VALUES (2, 2200);
INSERT INTO `sys_role_menu`
VALUES (2, 2201);
INSERT INTO `sys_role_menu`
VALUES (2, 2202);
INSERT INTO `sys_role_menu`
VALUES (2, 2203);
INSERT INTO `sys_role_menu`
VALUES (2, 2204);
INSERT INTO `sys_role_menu`
VALUES (2, 2205);
INSERT INTO `sys_role_menu`
VALUES (2, 2210);
INSERT INTO `sys_role_menu`
VALUES (2, 2211);
INSERT INTO `sys_role_menu`
VALUES (2, 2212);
INSERT INTO `sys_role_menu`
VALUES (2, 2213);
INSERT INTO `sys_role_menu`
VALUES (2, 2214);
INSERT INTO `sys_role_menu`
VALUES (2, 2215);
INSERT INTO `sys_role_menu`
VALUES (2, 2216);
INSERT INTO `sys_role_menu`
VALUES (2, 2240);
INSERT INTO `sys_role_menu`
VALUES (2, 2241);
INSERT INTO `sys_role_menu`
VALUES (2, 2242);
INSERT INTO `sys_role_menu`
VALUES (2, 2243);
INSERT INTO `sys_role_menu`
VALUES (2, 2250);
INSERT INTO `sys_role_menu`
VALUES (2, 2251);
INSERT INTO `sys_role_menu`
VALUES (2, 2252);
INSERT INTO `sys_role_menu`
VALUES (2, 2253);
INSERT INTO `sys_role_menu`
VALUES (2, 2254);
INSERT INTO `sys_role_menu`
VALUES (2, 2255);
INSERT INTO `sys_role_menu`
VALUES (2, 2256);
INSERT INTO `sys_role_menu`
VALUES (2, 2257);
INSERT INTO `sys_role_menu`
VALUES (2, 2258);
INSERT INTO `sys_role_menu`
VALUES (2, 2259);
INSERT INTO `sys_role_menu`
VALUES (2, 2260);
INSERT INTO `sys_role_menu`
VALUES (2, 2261);
INSERT INTO `sys_role_menu`
VALUES (2, 2262);
INSERT INTO `sys_role_menu`
VALUES (2, 2263);
INSERT INTO `sys_role_menu`
VALUES (2, 2270);
INSERT INTO `sys_role_menu`
VALUES (2, 2271);
INSERT INTO `sys_role_menu`
VALUES (2, 2272);
INSERT INTO `sys_role_menu`
VALUES (2, 2273);
INSERT INTO `sys_role_menu`
VALUES (2, 2274);
INSERT INTO `sys_role_menu`
VALUES (2, 2275);
INSERT INTO `sys_role_menu`
VALUES (2, 2277);
INSERT INTO `sys_role_menu`
VALUES (2, 2278);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`
(
    `user_id`         bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `dept_id`         bigint NULL DEFAULT NULL COMMENT '部门ID',
    `user_name`       varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户账号',
    `nick_name`       varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户昵称',
    `user_type`       varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
    `email`           varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '用户邮箱',
    `phonenumber`     varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '手机号码',
    `sex`             char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
    `avatar`          varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '头像地址',
    `password`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '密码',
    `status`          char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '账号状态（0正常 1停用）',
    `del_flag`        char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `login_ip`        varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '最后登录IP',
    `login_date`      datetime NULL DEFAULT NULL COMMENT '最后登录时间',
    `pwd_update_date` datetime NULL DEFAULT NULL COMMENT '密码最后更新时间',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`          varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1002 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user`
VALUES (1, 100, 'zsx', 'zsx', '00', '3012577692zsx@gmail.com', '15090671274', '0', '',
        '$2a$10$MPmFhbKiSIYEtWaxS0HuTuXNC1XmpawhBCoHkNrAxPGeYsgyHcYFa', '0', '0', '192.168.112.1',
        '2026-08-26 08:06:54', '2026-04-28 11:02:58', 'admin', '2026-04-27 18:00:51', 'admin', '2026-04-28 11:02:58',
        '2121');
INSERT INTO `sys_user`
VALUES (2, 105, 'ry', '若依', '00', 'ry@qq.com', '15666666666', '1', '',
        '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.112.1',
        '2026-04-29 10:36:58', '2025-06-04 17:33:33', 'admin', '2025-06-04 17:33:33', '', NULL, '测试员');
INSERT INTO `sys_user`
VALUES (100, 103, 'admin', '若依', '00', 'ry@163.com', '15888888888', '1', '',
        '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '192.168.112.1',
        '2026-07-29 06:16:57', '2025-06-04 17:33:33', 'admin', '2025-06-04 17:33:33', '', NULL, '管理员');
INSERT INTO `sys_user`
VALUES (1001, 100, 'test', 'test', '00', '', '', '0', '',
        '$2a$10$m.1.RNcKsQhMUqpqv1tYaurJ2YDX6X1uWbsQBCTojzDVH1LRWnnpq', '0', '0', '192.168.112.1',
        '2026-07-29 06:40:32', NULL, 'ry', '2026-04-29 18:43:25', '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`
(
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `post_id` bigint NOT NULL COMMENT '岗位ID',
    PRIMARY KEY (`user_id`, `post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户与岗位关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_post
-- ----------------------------
INSERT INTO `sys_user_post`
VALUES (1, 1);
INSERT INTO `sys_user_post`
VALUES (2, 2);
INSERT INTO `sys_user_post`
VALUES (100, 1);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`
(
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `role_id` bigint NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户和角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role`
VALUES (1, 1);
INSERT INTO `sys_user_role`
VALUES (2, 2);
INSERT INTO `sys_user_role`
VALUES (100, 2);
INSERT INTO `sys_user_role`
VALUES (1001, 2);

-- ----------------------------
-- Table structure for user_wechat_mapping
-- ----------------------------
DROP TABLE IF EXISTS `user_wechat_mapping`;
CREATE TABLE `user_wechat_mapping`
(
    `id`            bigint                                                       NOT NULL COMMENT '主键ID',
    `system_id`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '系统ID',
    `user_id`       bigint                                                       NOT NULL COMMENT '内部用户ID',
    `mobile`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
    `role`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色',
    `business_type` int                                                          NOT NULL COMMENT '业务类型：1-甄选，2-鼎星星，3-鼎教教，4-其他',
    `unionid`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '微信UnionID',
    `openid`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '微信OpenID',
    `platform_type` int                                                          NOT NULL COMMENT '平台类型：1-小程序，2-服务号，3-公众号',
    `bind_status`   int NULL DEFAULT 1 COMMENT '1有效 0解绑',
    `create_time`   datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_system_user_mobile_role_platform`(`system_id` ASC, `user_id` ASC, `mobile` ASC, `role` ASC, `platform_type` ASC, `unionid` ASC, `openid` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户微信身份映射表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_wechat_mapping
-- ----------------------------
INSERT INTO `user_wechat_mapping`
VALUES (1212, '111', 1491006820818509824, '121212121', '21', 1, '121', '121', 1, 1, '2026-08-13 15:46:35',
        '2026-08-13 15:46:35');

-- ----------------------------
-- Table structure for wf_cc
-- ----------------------------
DROP TABLE IF EXISTS `wf_cc`;
CREATE TABLE `wf_cc`
(
    `cc_id`       bigint NOT NULL AUTO_INCREMENT COMMENT '抄送主键',
    `instance_id` bigint NOT NULL COMMENT '流程实例ID',
    `node_id`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '触发抄送的节点ID',
    `user_id`     bigint NOT NULL COMMENT '被抄送用户ID',
    `is_read`     char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '是否已读：0未读，1已读',
    `read_time`   datetime NULL DEFAULT NULL COMMENT '已读时间',
    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`cc_id`) USING BTREE,
    INDEX         `idx_user_read`(`user_id` ASC, `is_read` ASC) USING BTREE,
    INDEX         `idx_instance`(`instance_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程抄送表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_cc
-- ----------------------------
INSERT INTO `wf_cc`
VALUES (1, 17, NULL, 1, '0', '2026-04-29 16:04:05', '2026-04-29 15:47:39');
INSERT INTO `wf_cc`
VALUES (2, 19, NULL, 100, '0', NULL, '2026-04-29 18:07:38');
INSERT INTO `wf_cc`
VALUES (3, 19, NULL, 1, '0', NULL, '2026-04-29 18:07:38');
INSERT INTO `wf_cc`
VALUES (4, 21, NULL, 1, '0', NULL, '2026-04-29 19:04:36');
INSERT INTO `wf_cc`
VALUES (5, 21, NULL, 2, '0', NULL, '2026-04-29 19:04:36');
INSERT INTO `wf_cc`
VALUES (6, 21, NULL, 100, '0', NULL, '2026-04-29 19:04:36');
INSERT INTO `wf_cc`
VALUES (7, 21, NULL, 1001, '0', NULL, '2026-04-29 19:04:36');
INSERT INTO `wf_cc`
VALUES (8, 24, NULL, 1, '0', NULL, '2026-04-29 19:13:17');
INSERT INTO `wf_cc`
VALUES (9, 24, NULL, 2, '0', NULL, '2026-04-29 19:13:17');
INSERT INTO `wf_cc`
VALUES (10, 24, NULL, 100, '0', NULL, '2026-04-29 19:13:17');
INSERT INTO `wf_cc`
VALUES (11, 24, NULL, 1001, '0', NULL, '2026-04-29 19:13:17');

-- ----------------------------
-- Table structure for wf_definition
-- ----------------------------
DROP TABLE IF EXISTS `wf_definition`;
CREATE TABLE `wf_definition`
(
    `def_id`                bigint                                                       NOT NULL AUTO_INCREMENT COMMENT 'PK',
    `def_key`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'definition key',
    `engine_type`           varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'LINEAR' COMMENT 'LINEAR=JSON linear graph, BPMN=Flowable BPMN 2.0',
    `category_code`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'wf_process_category',
    `name`                  varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `default_business_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'default businessType',
    `version`               int NULL DEFAULT 1,
    `status`                char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '0 published 1 draft 2 archived',
    `sort_order`            int NULL DEFAULT 0 COMMENT 'portal sort',
    `icon`                  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'portal icon',
    `content`               text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'graph JSON',
    `remark`                varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_by`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
    `create_time`           datetime NULL DEFAULT NULL,
    `update_by`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
    `update_time`           datetime NULL DEFAULT NULL,
    PRIMARY KEY (`def_id`) USING BTREE,
    INDEX                   `idx_def_key`(`def_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'workflow definition' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_definition
-- ----------------------------
INSERT INTO `wf_definition`
VALUES (2, 'leave', 'LINEAR', '0', '测试请假', 'leave', 1, '0', 0, 'emoji',
        '{\"startNode\":\"start\",\"nodes\":{\"start\":{\"type\":\"start\",\"next\":\"approve1\"},\"approve1\":{\"type\":\"task\",\"name\":\"Leader\",\"assigneeUserId\":1,\"next\":\"end\"},\"end\":{\"type\":\"end\"}}}',
        '', 'zsx', '2026-04-28 15:52:35', 'zsx', '2026-04-28 16:45:44');
INSERT INTO `wf_definition`
VALUES (3, '1211', 'LINEAR', '5', '121', 'overtime', 1, '2', 1, '',
        '{\"startNode\":\"start\",\"nodes\":{\"start\":{\"type\":\"start\",\"next\":\"approve1\"},\"approve1\":{\"type\":\"task\",\"name\":\"Leader\",\"assigneeUserId\":1,\"next\":\"end\"},\"end\":{\"type\":\"end\"}}}',
        '', 'zsx', '2026-04-28 16:01:24', 'zsx', '2026-04-28 20:13:07');
INSERT INTO `wf_definition`
VALUES (4, '2312', 'LINEAR', '0', '2121', 'expense', 1, '0', 2, '',
        '{\"startNode\":\"start\",\"nodes\":{\"start\":{\"type\":\"start\",\"next\":\"approve1\"},\"approve1\":{\"type\":\"task\",\"name\":\"Leader\",\"assigneeUserId\":1,\"next\":\"end\"},\"end\":{\"type\":\"end\"}}}',
        '', 'zsx', '2026-04-28 16:05:11', 'zsx', '2026-04-28 16:46:01');
INSERT INTO `wf_definition`
VALUES (5, '3232', 'LINEAR', '3', '3232', 'travel', 1, '0', 0, '3232',
        '{\"startNode\":\"start\",\"nodes\":{\"start\":{\"type\":\"start\",\"next\":\"approve1\"},\"approve1\":{\"type\":\"task\",\"name\":\"Leader\",\"assigneeUserId\":1,\"next\":\"end\"},\"end\":{\"type\":\"end\"}}}',
        '', 'zsx', '2026-04-28 16:10:30', 'zsx', '2026-04-28 16:45:33');
INSERT INTO `wf_definition`
VALUES (6, '1211', 'LINEAR', '5', '加班加班', 'overtime', 2, '2', 1, '',
        '{\"startNode\":\"start\",\"nodes\":{\"start\":{\"type\":\"start\",\"next\":\"approve1\"},\"approve1\":{\"type\":\"task\",\"name\":\"Leader\",\"assigneeUserId\":1,\"next\":\"end\"},\"end\":{\"type\":\"end\"}}}',
        '', 'zsx', '2026-04-28 20:12:03', 'zsx', '2026-04-29 10:30:51');
INSERT INTO `wf_definition`
VALUES (7, '1211', 'LINEAR', '5', '加班加班', 'overtime', 3, '0', 1, '',
        '{\"startNode\":\"start\",\"nodes\":{\"start\":{\"type\":\"start\",\"next\":\"approve1\"},\"approve1\":{\"type\":\"task\",\"name\":\"直属上级\",\"next\":\"task1\",\"assigneeUserIds\":[1,100],\"multiApprover\":true,\"signType\":\"all\"},\"task1\":{\"type\":\"task\",\"name\":\"HRBP\",\"next\":\"end\",\"assigneeUserId\":1},\"end\":{\"type\":\"end\"}}}',
        '', 'zsx', '2026-04-29 10:29:50', 'zsx', '2026-04-29 10:30:51');

-- ----------------------------
-- Table structure for wf_historic_instance
-- ----------------------------
DROP TABLE IF EXISTS `wf_historic_instance`;
CREATE TABLE `wf_historic_instance`
(
    `historic_instance_id` bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '历史实例主键',
    `instance_id`          bigint                                                        NOT NULL COMMENT '原流程实例ID',
    `engine_instance_id`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `def_id`               bigint                                                        NOT NULL COMMENT '流程定义ID',
    `def_key`              varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '流程定义Key',
    `engine_type`          varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `business_type`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '业务类型',
    `business_key`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '业务主键',
    `title`                varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '流程实例标题',
    `status`               char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci      NOT NULL COMMENT '终态：1已通过，2已驳回，3已取消',
    `start_user_id`        bigint                                                        NOT NULL COMMENT '发起人用户ID',
    `variables_json`       text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '流程变量JSON',
    `current_node_id`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '终态节点ID',
    `current_node_name`    varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '终态节点名称',
    `start_time`           datetime NULL DEFAULT NULL COMMENT '发起时间',
    `end_time`             datetime NULL DEFAULT NULL COMMENT '结束时间',
    `duration`             bigint NULL DEFAULT NULL COMMENT '流程总耗时（毫秒）',
    `create_time`          datetime NULL DEFAULT NULL COMMENT '归档时间',
    PRIMARY KEY (`historic_instance_id`) USING BTREE,
    UNIQUE INDEX `uk_instance_id`(`instance_id` ASC) USING BTREE,
    INDEX                  `idx_start_user_status_time`(`start_user_id` ASC, `status` ASC, `start_time` ASC) USING BTREE,
    INDEX                  `idx_def_key_start_time`(`def_key` ASC, `start_time` ASC) USING BTREE,
    INDEX                  `idx_status_start_time`(`status` ASC, `start_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '历史流程实例表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_historic_instance
-- ----------------------------
INSERT INTO `wf_historic_instance`
VALUES (1, 16, NULL, 7, '1211', NULL, 'overtime', 'bk_eadd284ba0624e13ad7a1bc4de19f310', '加班加班', '1', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"1212121\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 15:25:16\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":8.5,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":100,\"task1\":1},\"wf_node_approvers\":{\"approve1\":100,\"task1\":1}}',
        'task1', 'HRBP', '2026-04-29 15:25:42', '2026-04-29 15:27:31', 109000, '2026-04-29 15:27:31');
INSERT INTO `wf_historic_instance`
VALUES (2, 17, NULL, 7, '1211', NULL, 'overtime', 'bk_2f31ce3c3c7d47b7968a9dc3a08fb3a1', '加班加班', '1', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"不过分吧分工表分工表\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 00:00:00\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":24,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":100,\"task1\":1},\"wf_node_approvers\":{\"approve1\":100,\"task1\":1},\"wfCcUserIds\":[1],\"wf_cc_user_ids\":[1]}',
        'task1', 'HRBP', '2026-04-29 15:42:35', '2026-04-29 15:47:39', 304000, '2026-04-29 15:47:38');
INSERT INTO `wf_historic_instance`
VALUES (3, 18, NULL, 7, '1211', NULL, 'overtime', 'bk_09fc675f89e74d1ab0f9bdb6a81e7e51', 'smoke-e2e-20260429175128',
        '1', 1, '{\"wfNodeApprovers\":{\"approve1\":1,\"task1\":2},\"wf_node_approvers\":{\"approve1\":1,\"task1\":2}}',
        'task1', 'HRBP', '2026-04-29 17:51:28', '2026-04-29 17:51:29', 1000, '2026-04-29 17:51:29');
INSERT INTO `wf_historic_instance`
VALUES (4, 19, NULL, 7, '1211', NULL, 'overtime', 'bk_d7e2fee9e2334f93bf73ffafa68f315d', '加班加班', '1', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"1221\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 18:06:00\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":6,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":100,\"task1\":1},\"wf_node_approvers\":{\"approve1\":100,\"task1\":1},\"wfCcUserIds\":[100,1],\"wf_cc_user_ids\":[100,1]}',
        'task1', 'HRBP', '2026-04-29 18:06:20', '2026-04-29 18:07:38', 78000, '2026-04-29 18:07:37');
INSERT INTO `wf_historic_instance`
VALUES (5, 21, NULL, 2, 'leave', NULL, 'leave', 'bk_c8692a72431747f89d6de0e9158304b9', '测试请假', '1', 1001,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-29 19:01:50\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":5,\"reason\":\"测试委托\",\"deptId\":100,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":1},\"wf_node_approvers\":{\"approve1\":1},\"wfCcUserIds\":[1,2,100,1001],\"wf_cc_user_ids\":[1,2,100,1001]}',
        'approve1', 'Leader', '2026-04-29 19:02:47', '2026-04-29 19:04:36', 109000, '2026-04-29 19:04:35');
INSERT INTO `wf_historic_instance`
VALUES (6, 22, NULL, 2, 'leave', NULL, 'leave', 'bk_c064049a992b43df9f6a08f24a198be1', '测试请假', '1', 100,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-29 19:05:39\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":5,\"reason\":\"1111111111111\",\"deptId\":100,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":1},\"wf_node_approvers\":{\"approve1\":1}}',
        'approve1', 'Leader', '2026-04-29 19:05:49', '2026-04-29 19:06:32', 43000, '2026-04-29 19:06:31');
INSERT INTO `wf_historic_instance`
VALUES (7, 23, NULL, 2, 'leave', NULL, 'leave', 'bk_0ef01670948047168d1238a95c193c5b', '测试请假', '2', 1001,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-29 19:09:50\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":5,\"reason\":\"12121\",\"deptId\":100,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":1},\"wf_node_approvers\":{\"approve1\":1}}',
        'approve1', 'Leader', '2026-04-29 19:09:59', '2026-04-29 19:10:30', 31000, '2026-04-29 19:10:30');
INSERT INTO `wf_historic_instance`
VALUES (8, 24, NULL, 7, '1211', NULL, 'overtime', 'bk_2b3e06ee40f94de78c395fbbea6e1f2d', '加班加班', '1', 1001,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"121\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 19:11:31\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":5,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":100,\"task1\":1},\"wf_node_approvers\":{\"approve1\":100,\"task1\":1},\"wfCcUserIds\":[1,2,100,1001],\"wf_cc_user_ids\":[1,2,100,1001]}',
        'task1', 'HRBP', '2026-04-29 19:11:52', '2026-04-29 19:13:17', 85000, '2026-04-29 19:13:16');
INSERT INTO `wf_historic_instance`
VALUES (9, 4, NULL, 2, 'leave', NULL, 'leave', 'bk-1777369283250', '测试请假111', '2', 1,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-28 17:41:07\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":30.5,\"reason\":\"12112\",\"deptId\":101,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":100}}',
        'approve1', 'Leader', '2026-04-28 17:41:23', '2026-05-11 11:00:26', 1099143000, '2026-05-11 11:00:26');

-- ----------------------------
-- Table structure for wf_historic_task
-- ----------------------------
DROP TABLE IF EXISTS `wf_historic_task`;
CREATE TABLE `wf_historic_task`
(
    `historic_task_id`  bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '历史任务主键',
    `task_id`           bigint                                                       NOT NULL COMMENT '原流程任务ID',
    `instance_id`       bigint                                                       NOT NULL COMMENT '原流程实例ID',
    `node_id`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '流程节点ID',
    `node_name`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '流程节点名称',
    `assignee_user_id`  bigint                                                       NOT NULL COMMENT '处理人用户ID',
    `status`            char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci     NOT NULL COMMENT '结果：1同意，2驳回，3取消，4退回',
    `task_type`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'NORMAL' COMMENT '任务类型：NORMAL正常，TRANSFER转办，ADD_SIGN加签，RECHECK退回重审',
    `parent_task_id`    bigint NULL DEFAULT NULL COMMENT '父任务ID',
    `original_assignee` bigint NULL DEFAULT NULL COMMENT '原始处理人',
    `comment`           varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批意见',
    `start_time`        datetime NULL DEFAULT NULL COMMENT '任务开始时间',
    `finish_time`       datetime NULL DEFAULT NULL COMMENT '任务完成时间',
    `duration`          bigint NULL DEFAULT NULL COMMENT '任务处理耗时（毫秒）',
    `create_time`       datetime NULL DEFAULT NULL COMMENT '归档时间',
    PRIMARY KEY (`historic_task_id`) USING BTREE,
    UNIQUE INDEX `uk_task_id`(`task_id` ASC) USING BTREE,
    INDEX               `idx_instance`(`instance_id` ASC) USING BTREE,
    INDEX               `idx_assignee_status_finish`(`assignee_user_id` ASC, `status` ASC, `finish_time` ASC) USING BTREE,
    INDEX               `idx_finish_time`(`finish_time` ASC) USING BTREE,
    INDEX               `idx_parent_task`(`parent_task_id` ASC) USING BTREE,
    INDEX               `idx_task_type_status_finish`(`task_type` ASC, `status` ASC, `finish_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '历史流程任务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_historic_task
-- ----------------------------
INSERT INTO `wf_historic_task`
VALUES (1, 30, 16, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '121211', '2026-04-29 15:25:42',
        '2026-04-29 15:26:26', 44000, '2026-04-29 15:27:31');
INSERT INTO `wf_historic_task`
VALUES (2, 31, 16, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, '6778987989898', '2026-04-29 15:26:26',
        '2026-04-29 15:27:31', 65000, '2026-04-29 15:27:31');
INSERT INTO `wf_historic_task`
VALUES (4, 32, 17, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '尽快两节课两节课', '2026-04-29 15:42:35',
        '2026-04-29 15:47:09', 274000, '2026-04-29 15:47:38');
INSERT INTO `wf_historic_task`
VALUES (5, 33, 17, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, '胡库', '2026-04-29 15:47:09', '2026-04-29 15:47:39',
        30000, '2026-04-29 15:47:38');
INSERT INTO `wf_historic_task`
VALUES (7, 34, 18, 'approve1', '直属上级', 1, '1', 'NORMAL', NULL, NULL, 'smoke-approve1-zsx', '2026-04-29 17:51:28',
        '2026-04-29 17:51:29', 1000, '2026-04-29 17:51:29');
INSERT INTO `wf_historic_task`
VALUES (8, 35, 18, 'approve1', '直属上级', 100, '1', 'ADD_SIGN', 34, 2, 'smoke-approve1-admin-sign',
        '2026-04-29 17:51:28', '2026-04-29 17:51:29', 1000, '2026-04-29 17:51:29');
INSERT INTO `wf_historic_task`
VALUES (9, 36, 18, 'task1', 'HRBP', 100, '4', 'NORMAL', NULL, 2, 'smoke-return-to-approve1', '2026-04-29 17:51:29',
        '2026-04-29 17:51:29', 0, '2026-04-29 17:51:29');
INSERT INTO `wf_historic_task`
VALUES (10, 37, 18, 'approve1', '直属上级', 100, '1', 'TRANSFER', 36, 1, 'smoke-approve1-recheck-admin',
        '2026-04-29 17:51:29', '2026-04-29 17:51:29', 0, '2026-04-29 17:51:29');
INSERT INTO `wf_historic_task`
VALUES (11, 38, 18, 'task1', 'HRBP', 100, '1', 'NORMAL', NULL, 2, 'smoke-final-approve', '2026-04-29 17:51:29',
        '2026-04-29 17:51:29', 0, '2026-04-29 17:51:29');
INSERT INTO `wf_historic_task`
VALUES (14, 39, 19, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '43耳朵', '2026-04-29 18:06:20',
        '2026-04-29 18:07:17', 57000, '2026-04-29 18:07:37');
INSERT INTO `wf_historic_task`
VALUES (15, 40, 19, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, '不能不', '2026-04-29 18:07:17',
        '2026-04-29 18:07:38', 21000, '2026-04-29 18:07:37');
INSERT INTO `wf_historic_task`
VALUES (17, 43, 21, 'approve1', 'Leader', 100, '1', 'NORMAL', NULL, 1, '121', '2026-04-29 19:02:47',
        '2026-04-29 19:04:36', 109000, '2026-04-29 19:04:35');
INSERT INTO `wf_historic_task`
VALUES (18, 44, 22, 'approve1', 'Leader', 100, '1', 'NORMAL', NULL, 1, 'jjkj', '2026-04-29 19:05:49',
        '2026-04-29 19:06:32', 43000, '2026-04-29 19:06:31');
INSERT INTO `wf_historic_task`
VALUES (19, 45, 23, 'approve1', 'Leader', 100, '2', 'NORMAL', NULL, 1, '121', '2026-04-29 19:09:59',
        '2026-04-29 19:10:30', 31000, '2026-04-29 19:10:30');
INSERT INTO `wf_historic_task`
VALUES (20, 46, 24, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '23re2w42', '2026-04-29 19:11:52',
        '2026-04-29 19:13:04', 72000, '2026-04-29 19:13:16');
INSERT INTO `wf_historic_task`
VALUES (21, 47, 24, 'approve1', '直属上级', 1, '1', 'ADD_SIGN', 46, NULL, '2311', '2026-04-29 19:12:14',
        '2026-04-29 19:12:27', 13000, '2026-04-29 19:13:16');
INSERT INTO `wf_historic_task`
VALUES (22, 48, 24, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, '2323', '2026-04-29 19:13:04', '2026-04-29 19:13:17',
        13000, '2026-04-29 19:13:16');
INSERT INTO `wf_historic_task`
VALUES (23, 4, 4, 'approve1', 'Leader', 1, '2', 'NORMAL', NULL, NULL, '123132', '2026-04-28 17:41:23',
        '2026-05-11 11:00:26', 1099143000, '2026-05-11 11:00:26');

-- ----------------------------
-- Table structure for wf_instance
-- ----------------------------
DROP TABLE IF EXISTS `wf_instance`;
CREATE TABLE `wf_instance`
(
    `instance_id`        bigint                                                        NOT NULL AUTO_INCREMENT,
    `engine_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT 'Flowable processInstanceId',
    `def_id`             bigint                                                        NOT NULL,
    `def_key`            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL,
    `engine_type`        varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT 'LINEAR',
    `business_type`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL,
    `business_key`       varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `title`              varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `status`             char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci      NOT NULL DEFAULT '0' COMMENT '0 running 1 approved 2 rejected 3 cancelled',
    `start_user_id`      bigint                                                        NOT NULL,
    `variables_json`     text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
    `current_node_id`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `current_node_name`  varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `create_by`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
    `create_time`        datetime NULL DEFAULT NULL,
    `update_by`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
    `update_time`        datetime NULL DEFAULT NULL,
    PRIMARY KEY (`instance_id`) USING BTREE,
    UNIQUE INDEX `uk_business`(`business_type` ASC, `business_key` ASC) USING BTREE,
    INDEX                `idx_start_user_status_time`(`start_user_id` ASC, `status` ASC, `create_time` ASC) USING BTREE,
    INDEX                `idx_def_key_create_time`(`def_key` ASC, `create_time` ASC) USING BTREE,
    INDEX                `idx_status_create_time`(`status` ASC, `create_time` ASC) USING BTREE,
    INDEX                `idx_engine_instance`(`engine_instance_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'workflow instance' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_instance
-- ----------------------------
INSERT INTO `wf_instance`
VALUES (1, NULL, 5, '3232', 'LINEAR', '3', 'bk-1777363870958', '3232', '1', 1, NULL, 'approve1', 'Leader', 'zsx',
        '2026-04-28 16:11:12', 'zsx', '2026-04-28 16:12:47');
INSERT INTO `wf_instance`
VALUES (2, NULL, 2, 'leave', 'LINEAR', 'leave', 'bk-1777368168805', '测试请假', '3', 1,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-28 17:21:57\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":30.5,\"reason\":\"12121\",\"deptId\":100,\"attachmentUrls\":[\"http://127.0.0.1:9300/statics/2026/04/28/张思祥-AI实操考核_20260428172240A001.docx\"]}',
        'approve1', 'Leader', 'zsx', '2026-04-28 17:22:49', 'zsx', '2026-04-28 17:32:21');
INSERT INTO `wf_instance`
VALUES (3, NULL, 2, 'leave', 'LINEAR', 'leave', 'bk-1777369062414', '测试请假', '0', 1,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-28 17:37:36\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":30.5,\"reason\":\"121\",\"deptId\":100,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":100}}',
        'approve1', 'Leader', 'zsx', '2026-04-28 17:37:42', '', NULL);
INSERT INTO `wf_instance`
VALUES (5, NULL, 2, 'leave', 'LINEAR', 'leave', 'bk-1777369580372', '测试请假333', '2', 1,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-28 17:46:11\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":30,\"reason\":\"232\",\"deptId\":100,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":100}}',
        NULL, NULL, 'zsx', '2026-04-28 17:46:20', 'admin', '2026-04-29 09:36:44');
INSERT INTO `wf_instance`
VALUES (6, NULL, 2, 'leave', 'LINEAR', 'leave', 'bk-1777370037961', '测试请假555', '2', 1,
        '{\"leaveType\":\"annual\",\"startTime\":\"2026-04-28 17:53:34\",\"endTime\":\"2026-04-29 00:00:00\",\"durationHours\":6,\"reason\":\"454\",\"deptId\":100,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":100}}',
        'approve1', 'Leader', 'zsx', '2026-04-28 17:53:58', 'admin', '2026-04-28 17:54:28');
INSERT INTO `wf_instance`
VALUES (7, NULL, 3, '1211', 'LINEAR', 'overtime', 'bk-1777371790610', '121', '0', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"121\",\"reason\":\"申请申请\",\"deptId\":101,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":1},\"wf_node_approvers\":{\"approve1\":1}}',
        'approve1', 'Leader', 'zsx', '2026-04-28 18:23:11', '', NULL);
INSERT INTO `wf_instance`
VALUES (8, NULL, 6, '1211', 'LINEAR', 'overtime', 'bk-1777426645852', '加班加班', '0', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"121212121\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 09:37:15\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":14.5,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":100},\"wf_node_approvers\":{\"approve1\":100}}',
        'approve1', 'Leader', 'zsx', '2026-04-29 09:37:26', '', NULL);
INSERT INTO `wf_instance`
VALUES (9, NULL, 5, '3232', 'LINEAR', 'travel', 'bk-1777427755046', '3232', '0', 1,
        '{\"businessKind\":\"travel\",\"title\":\"3232\",\"reason\":\"出差出差\",\"deptId\":100,\"attachmentUrls\":[],\"destination\":\"上海\",\"startDate\":\"2026-04-29\",\"endDate\":\"2026-04-30\",\"amount\":1000000000,\"wfNodeApprovers\":{\"approve1\":100},\"wf_node_approvers\":{\"approve1\":100}}',
        'approve1', 'Leader', 'zsx', '2026-04-29 09:55:55', '', NULL);
INSERT INTO `wf_instance`
VALUES (10, NULL, 7, '1211', 'LINEAR', 'overtime', 'bk-1777429903970', '加班加班', '1', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"测试多节点审批\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 10:31:18\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":13.5,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":[1,100],\"task1\":1},\"wf_node_approvers\":{\"approve1\":[1,100],\"task1\":1}}',
        NULL, NULL, 'zsx', '2026-04-29 10:31:44', 'zsx', '2026-04-29 10:33:56');
INSERT INTO `wf_instance`
VALUES (11, NULL, 7, '1211', 'LINEAR', 'overtime', 'bk-1777430160968', '加班加班', '2', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"加班13小时\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 10:35:24\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":13.5,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":[1,100],\"task1\":1},\"wf_node_approvers\":{\"approve1\":[1,100],\"task1\":1}}',
        NULL, NULL, 'zsx', '2026-04-29 10:36:01', 'zsx', '2026-04-29 10:37:06');
INSERT INTO `wf_instance`
VALUES (12, NULL, 7, '1211', 'LINEAR', 'overtime', 'bk-1777430313235', '加班加班', '1', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"我去武切维奇\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 10:38:18\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":13.5,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":[1,100],\"task1\":1},\"wf_node_approvers\":{\"approve1\":[1,100],\"task1\":1}}',
        NULL, NULL, 'zsx', '2026-04-29 10:38:33', 'zsx', '2026-04-29 10:40:03');
INSERT INTO `wf_instance`
VALUES (13, NULL, 7, '1211', 'LINEAR', 'overtime', 'bk-1777431276975', '加班加班', '2', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"21121212\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 10:54:29\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":13,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":[1,100],\"task1\":1},\"wf_node_approvers\":{\"approve1\":[1,100],\"task1\":1}}',
        NULL, NULL, 'zsx', '2026-04-29 10:54:37', 'zsx', '2026-04-29 10:54:43');
INSERT INTO `wf_instance`
VALUES (14, NULL, 7, '1211', 'LINEAR', 'overtime', 'bk-1777431384858', '加班加班', '1', 1,
        '{\"businessKind\":\"overtime\",\"title\":\"加班加班\",\"reason\":\"221221211\",\"deptId\":100,\"attachmentUrls\":[],\"startTime\":\"2026-04-29 10:56:14\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":13,\"overtimeDate\":\"2026-04-29\",\"wfNodeApprovers\":{\"approve1\":[1,100],\"task1\":1},\"wf_node_approvers\":{\"approve1\":[1,100],\"task1\":1}}',
        'task1', 'HRBP', 'zsx', '2026-04-29 10:56:25', 'zsx', '2026-04-29 10:58:36');
INSERT INTO `wf_instance`
VALUES (15, NULL, 2, 'leave', 'LINEAR', 'leave', 'bk-1777432180866', '测试请假', '1', 1,
        '{\"leaveType\":\"personal\",\"startTime\":\"2026-04-29 11:08:13\",\"endTime\":\"2026-04-30 18:18:30\",\"durationHours\":31,\"reason\":\"世界那么大，我要去看看\",\"deptId\":103,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":1},\"wf_node_approvers\":{\"approve1\":1}}',
        'approve1', 'Leader', 'zsx', '2026-04-29 11:09:41', 'zsx', '2026-04-29 11:11:04');
INSERT INTO `wf_instance`
VALUES (20, NULL, 2, 'leave', 'LINEAR', 'leave', 'bk_3f930a566b28419ab15cd1a57bf83ca8', '测试请假', '0', 2,
        '{\"leaveType\":\"personal\",\"startTime\":\"2026-04-29 18:37:46\",\"endTime\":\"2026-04-30 00:00:00\",\"durationHours\":5.5,\"reason\":\"121212121\",\"deptId\":101,\"attachmentUrls\":[],\"wfNodeApprovers\":{\"approve1\":1},\"wf_node_approvers\":{\"approve1\":1},\"wfCcUserIds\":[1,100,2],\"wf_cc_user_ids\":[1,100,2]}',
        'approve1', 'Leader', 'ry', '2026-04-29 18:38:19', '', NULL);

-- ----------------------------
-- Table structure for wf_node_assignee
-- ----------------------------
DROP TABLE IF EXISTS `wf_node_assignee`;
CREATE TABLE `wf_node_assignee`
(
    `config_id`      bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '配置主键',
    `def_id`         bigint                                                        NOT NULL COMMENT '流程定义ID',
    `node_id`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '节点ID',
    `assignee_type`  varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '分配类型：USER/ROLE/DEPT/PARENT_DEPT/SCRIPT',
    `assignee_value` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分配值：用户ID/角色Key/部门ID/表达式',
    `sort_order`     int NULL DEFAULT 0 COMMENT '排序号',
    PRIMARY KEY (`config_id`) USING BTREE,
    INDEX            `idx_def_node`(`def_id` ASC, `node_id` ASC) USING BTREE,
    INDEX            `idx_type_value`(`assignee_type` ASC, `assignee_value` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '节点审批人配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_node_assignee
-- ----------------------------

-- ----------------------------
-- Table structure for wf_task
-- ----------------------------
DROP TABLE IF EXISTS `wf_task`;
CREATE TABLE `wf_task`
(
    `task_id`           bigint                                                       NOT NULL AUTO_INCREMENT,
    `engine_task_id`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Flowable taskId',
    `instance_id`       bigint                                                       NOT NULL,
    `node_id`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    `node_name`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `assignee_user_id`  bigint                                                       NOT NULL,
    `status`            char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci     NOT NULL DEFAULT '0' COMMENT '0 pending 1 approved 2 rejected 3 cancelled',
    `task_type`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'NORMAL' COMMENT '任务类型：NORMAL正常，TRANSFER转办，ADD_SIGN加签，RECHECK退回重审',
    `parent_task_id`    bigint NULL DEFAULT NULL COMMENT '父任务ID（加签/退回重审挂载原任务）',
    `original_assignee` bigint NULL DEFAULT NULL COMMENT '原始处理人（转办或委托前处理人）',
    `comment`           varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `finish_time`       datetime NULL DEFAULT NULL,
    `create_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
    `create_time`       datetime NULL DEFAULT NULL,
    `update_by`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
    `update_time`       datetime NULL DEFAULT NULL,
    PRIMARY KEY (`task_id`) USING BTREE,
    INDEX               `idx_instance`(`instance_id` ASC) USING BTREE,
    INDEX               `idx_assignee_status_time`(`assignee_user_id` ASC, `status` ASC, `create_time` ASC) USING BTREE,
    INDEX               `idx_parent_task`(`parent_task_id` ASC) USING BTREE,
    INDEX               `idx_task_type_status_time`(`task_type` ASC, `status` ASC, `create_time` ASC) USING BTREE,
    INDEX               `idx_node_status`(`node_name` ASC, `status` ASC) USING BTREE,
    UNIQUE INDEX `uk_engine_task`(`engine_task_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 49 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'workflow task' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_task
-- ----------------------------
INSERT INTO `wf_task`
VALUES (1, NULL, 1, 'approve1', 'Leader', 1, '1', 'NORMAL', NULL, NULL, '90', '2026-04-28 16:12:47', 'zsx',
        '2026-04-28 16:11:12', 'zsx', '2026-04-28 16:12:47');
INSERT INTO `wf_task`
VALUES (2, NULL, 2, 'approve1', 'Leader', 1, '3', 'NORMAL', NULL, NULL, NULL, '2026-04-28 17:32:21', 'zsx',
        '2026-04-28 17:22:49', 'zsx', '2026-04-28 17:32:21');
INSERT INTO `wf_task`
VALUES (3, NULL, 3, 'approve1', 'Leader', 1, '0', 'NORMAL', NULL, NULL, NULL, NULL, 'zsx', '2026-04-28 17:37:42', '',
        NULL);
INSERT INTO `wf_task`
VALUES (5, NULL, 5, 'approve1', 'Leader', 100, '2', 'NORMAL', NULL, NULL, '驳回\n', '2026-04-29 09:36:44', 'zsx',
        '2026-04-28 17:46:20', 'admin', '2026-04-29 09:36:44');
INSERT INTO `wf_task`
VALUES (6, NULL, 6, 'approve1', 'Leader', 100, '2', 'NORMAL', NULL, NULL, '不同意请假', '2026-04-28 17:54:28', 'zsx',
        '2026-04-28 17:53:58', 'admin', '2026-04-28 17:54:28');
INSERT INTO `wf_task`
VALUES (7, NULL, 7, 'approve1', 'Leader', 1, '1', 'NORMAL', NULL, NULL, '6767', '2026-04-29 18:39:22', 'zsx',
        '2026-04-28 18:23:11', 'zsx', '2026-04-29 18:39:22');
INSERT INTO `wf_task`
VALUES (8, NULL, 8, 'approve1', 'Leader', 100, '0', 'NORMAL', NULL, NULL, NULL, NULL, 'zsx', '2026-04-29 09:37:26', '',
        NULL);
INSERT INTO `wf_task`
VALUES (9, NULL, 9, 'approve1', 'Leader', 100, '0', 'NORMAL', NULL, NULL, NULL, NULL, 'zsx', '2026-04-29 09:55:55', '',
        NULL);
INSERT INTO `wf_task`
VALUES (10, NULL, 10, 'approve1', '直属上级', 1, '1', 'NORMAL', NULL, NULL, '1111', '2026-04-29 10:32:52', 'zsx',
        '2026-04-29 10:31:44', 'zsx', '2026-04-29 10:32:52');
INSERT INTO `wf_task`
VALUES (11, NULL, 10, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '22222', '2026-04-29 10:33:17', 'zsx',
        '2026-04-29 10:31:44', 'admin', '2026-04-29 10:33:17');
INSERT INTO `wf_task`
VALUES (12, NULL, 10, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, 'HRBP同意', '2026-04-29 10:33:56', 'admin',
        '2026-04-29 10:33:17', 'zsx', '2026-04-29 10:33:56');
INSERT INTO `wf_task`
VALUES (13, NULL, 11, 'approve1', '直属上级', 1, '2', 'NORMAL', NULL, NULL, '1221', '2026-04-29 10:37:06', 'zsx',
        '2026-04-29 10:36:01', 'zsx', '2026-04-29 10:37:06');
INSERT INTO `wf_task`
VALUES (14, NULL, 11, 'approve1', '直属上级', 100, '3', 'NORMAL', NULL, NULL, NULL, '2026-04-29 10:37:06', 'zsx',
        '2026-04-29 10:36:01', 'zsx', '2026-04-29 10:37:06');
INSERT INTO `wf_task`
VALUES (15, NULL, 12, 'approve1', '直属上级', 1, '1', 'NORMAL', NULL, NULL, '通天塔融会贯通如果特染发太热',
        '2026-04-29 10:38:42', 'zsx', '2026-04-29 10:38:33', 'zsx', '2026-04-29 10:38:42');
INSERT INTO `wf_task`
VALUES (16, NULL, 12, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '大幅度色熔沸点色人防',
        '2026-04-29 10:38:59', 'zsx', '2026-04-29 10:38:33', 'admin', '2026-04-29 10:38:59');
INSERT INTO `wf_task`
VALUES (17, NULL, 12, 'task1', 'HRBP', 1, '4', 'NORMAL', NULL, NULL, '1212', '2026-04-29 10:39:24', 'admin',
        '2026-04-29 10:38:59', 'zsx', '2026-04-29 10:39:24');
INSERT INTO `wf_task`
VALUES (18, NULL, 12, 'approve1', '直属上级', 1, '1', 'NORMAL', NULL, NULL, '234饿4二千四百三十四',
        '2026-04-29 10:39:44', 'zsx', '2026-04-29 10:39:24', 'zsx', '2026-04-29 10:39:44');
INSERT INTO `wf_task`
VALUES (19, NULL, 12, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '32323 ', '2026-04-29 10:39:52', 'zsx',
        '2026-04-29 10:39:24', 'admin', '2026-04-29 10:39:52');
INSERT INTO `wf_task`
VALUES (20, NULL, 12, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, '34若3饿天完 去', '2026-04-29 10:40:03', 'admin',
        '2026-04-29 10:39:52', 'zsx', '2026-04-29 10:40:03');
INSERT INTO `wf_task`
VALUES (21, NULL, 13, 'approve1', '直属上级', 1, '2', 'NORMAL', NULL, NULL, '21212', '2026-04-29 10:54:43', 'zsx',
        '2026-04-29 10:54:37', 'zsx', '2026-04-29 10:54:43');
INSERT INTO `wf_task`
VALUES (22, NULL, 13, 'approve1', '直属上级', 100, '3', 'NORMAL', NULL, NULL, NULL, '2026-04-29 10:54:42', 'zsx',
        '2026-04-29 10:54:37', 'zsx', '2026-04-29 10:54:42');
INSERT INTO `wf_task`
VALUES (23, NULL, 14, 'approve1', '直属上级', 1, '1', 'NORMAL', NULL, NULL, '1212', '2026-04-29 10:56:38', 'zsx',
        '2026-04-29 10:56:25', 'zsx', '2026-04-29 10:56:38');
INSERT INTO `wf_task`
VALUES (24, NULL, 14, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '12121', '2026-04-29 10:56:45', 'zsx',
        '2026-04-29 10:56:25', 'admin', '2026-04-29 10:56:45');
INSERT INTO `wf_task`
VALUES (25, NULL, 14, 'task1', 'HRBP', 1, '4', 'NORMAL', NULL, NULL, '32323', '2026-04-29 10:57:11', 'admin',
        '2026-04-29 10:56:45', 'zsx', '2026-04-29 10:57:11');
INSERT INTO `wf_task`
VALUES (26, NULL, 14, 'approve1', '直属上级', 1, '1', 'NORMAL', NULL, NULL, '微服务热', '2026-04-29 10:58:20', 'zsx',
        '2026-04-29 10:57:11', 'zsx', '2026-04-29 10:58:20');
INSERT INTO `wf_task`
VALUES (27, NULL, 14, 'approve1', '直属上级', 100, '1', 'NORMAL', NULL, NULL, '额规范耳热', '2026-04-29 10:58:27',
        'zsx', '2026-04-29 10:57:11', 'admin', '2026-04-29 10:58:27');
INSERT INTO `wf_task`
VALUES (28, NULL, 14, 'task1', 'HRBP', 1, '1', 'NORMAL', NULL, NULL, 're', '2026-04-29 10:58:36', 'admin',
        '2026-04-29 10:58:27', 'zsx', '2026-04-29 10:58:36');
INSERT INTO `wf_task`
VALUES (29, NULL, 15, 'approve1', 'Leader', 1, '1', 'NORMAL', NULL, NULL, '', '2026-04-29 11:11:04', 'zsx',
        '2026-04-29 11:09:41', 'zsx', '2026-04-29 11:11:04');
INSERT INTO `wf_task`
VALUES (41, NULL, 20, 'approve1', 'Leader', 100, '0', 'NORMAL', NULL, 1, NULL, NULL, 'ry', '2026-04-29 18:38:19', '',
        NULL);
INSERT INTO `wf_task`
VALUES (42, NULL, 7, 'approve1', 'Leader', 100, '0', 'ADD_SIGN', 7, 2, '[add-sign] 12', NULL, 'zsx',
        '2026-04-29 18:39:15', 'zsx', '2026-04-29 18:39:15');

-- ----------------------------
-- Table structure for wf_task_ext
-- ----------------------------
DROP TABLE IF EXISTS `wf_task_ext`;
CREATE TABLE `wf_task_ext`
(
    `ext_id`      bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '扩展记录主键',
    `task_id`     bigint                                                       NOT NULL COMMENT '任务ID',
    `operation`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型：TRANSFER/ADD_SIGN/REJECT_BACK/DELEGATE_ASSIGN',
    `from_user`   bigint NULL DEFAULT NULL COMMENT '操作发起人',
    `to_user`     bigint NULL DEFAULT NULL COMMENT '操作目标人',
    `comment`     varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作说明',
    `create_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (`ext_id`) USING BTREE,
    INDEX         `idx_task`(`task_id` ASC) USING BTREE,
    INDEX         `idx_operation_time`(`operation` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程任务扩展操作明细表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_task_ext
-- ----------------------------
INSERT INTO `wf_task_ext`
VALUES (1, 35, 'ADD_SIGN', 1, 2, 'smoke-add-sign', '2026-04-29 17:51:28');
INSERT INTO `wf_task_ext`
VALUES (2, 35, 'DELEGATE_ASSIGN', 2, 100, '委托代办: user#2 -> user#100', '2026-04-29 17:51:28');
INSERT INTO `wf_task_ext`
VALUES (3, 36, 'DELEGATE_ASSIGN', 2, 100, '委托代办: user#2 -> user#100', '2026-04-29 17:51:29');
INSERT INTO `wf_task_ext`
VALUES (4, 37, 'REJECT_BACK', 100, 1, 'smoke-return-to-approve1', '2026-04-29 17:51:29');
INSERT INTO `wf_task_ext`
VALUES (5, 37, 'TRANSFER', 1, 100, 'smoke-transfer-to-admin', '2026-04-29 17:51:29');
INSERT INTO `wf_task_ext`
VALUES (6, 38, 'DELEGATE_ASSIGN', 2, 100, '委托代办: user#2 -> user#100', '2026-04-29 17:51:29');
INSERT INTO `wf_task_ext`
VALUES (7, 41, 'DELEGATE_ASSIGN', 1, 100, '委托代办: user#1 -> user#100', '2026-04-29 18:38:19');
INSERT INTO `wf_task_ext`
VALUES (8, 42, 'ADD_SIGN', 1, 2, '12', '2026-04-29 18:39:15');
INSERT INTO `wf_task_ext`
VALUES (9, 42, 'DELEGATE_ASSIGN', 2, 100, '委托代办: user#2 -> user#100', '2026-04-29 18:39:15');
INSERT INTO `wf_task_ext`
VALUES (10, 43, 'DELEGATE_ASSIGN', 1, 100, '委托代办: user#1 -> user#100', '2026-04-29 19:02:47');
INSERT INTO `wf_task_ext`
VALUES (11, 44, 'DELEGATE_ASSIGN', 1, 100, '委托代办: user#1 -> user#100', '2026-04-29 19:05:49');
INSERT INTO `wf_task_ext`
VALUES (12, 45, 'DELEGATE_ASSIGN', 1, 100, '委托代办: user#1 -> user#100', '2026-04-29 19:09:59');
INSERT INTO `wf_task_ext`
VALUES (13, 47, 'ADD_SIGN', 100, 1, '1212', '2026-04-29 19:12:14');

-- ----------------------------
-- Table structure for wf_user_delegate
-- ----------------------------
DROP TABLE IF EXISTS `wf_user_delegate`;
CREATE TABLE `wf_user_delegate`
(
    `delegate_id`     bigint   NOT NULL AUTO_INCREMENT COMMENT '委托主键',
    `delegator_id`    bigint   NOT NULL COMMENT '委托人用户ID',
    `delegate_to_id`  bigint   NOT NULL COMMENT '被委托人用户ID',
    `start_time`      datetime NOT NULL COMMENT '委托开始时间',
    `end_time`        datetime NOT NULL COMMENT '委托结束时间',
    `process_def_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '限定流程定义Key，空表示全部流程',
    `enabled`         char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1' COMMENT '是否启用：0禁用，1启用',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建人',
    `create_time`     datetime NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新人',
    `update_time`     datetime NULL DEFAULT NULL COMMENT '更新时间',
    `remark`          varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`delegate_id`) USING BTREE,
    INDEX             `idx_delegate_range`(`delegator_id` ASC, `enabled` ASC, `start_time` ASC, `end_time` ASC) USING BTREE,
    INDEX             `idx_delegate_to`(`delegate_to_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户委托代理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wf_user_delegate
-- ----------------------------
INSERT INTO `wf_user_delegate`
VALUES (1, 2, 100, '2026-04-29 17:44:51', '2026-05-01 17:49:51', '1211', '0', '', '2026-04-29 17:49:51', 'zsx',
        '2026-04-29 19:11:15', 'smoke-e2e-auto');
INSERT INTO `wf_user_delegate`
VALUES (2, 1, 100, '2026-04-29 18:35:22', '2026-04-30 00:00:00', 'leave', '0', 'zsx', '2026-04-29 18:35:28', 'zsx',
        '2026-04-29 19:11:17', NULL);

SET
FOREIGN_KEY_CHECKS = 1;
