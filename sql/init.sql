-- ============================================================
-- Kith（同频）校园搭子匹配平台 - MySQL 初始化脚本
-- 技术点：标准 SQL 建库建表 + 主键自增 + 唯一约束 + 外键索引
-- ============================================================

DROP DATABASE IF EXISTS kith;
CREATE DATABASE kith DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE kith;

-- 用户表
CREATE TABLE users (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    student_no   VARCHAR(20)  NOT NULL UNIQUE COMMENT '学号，登录账号',
    password     VARCHAR(64)  NOT NULL COMMENT 'SHA-256加密后的密码',
    nickname     VARCHAR(30)  NOT NULL COMMENT '昵称',
    college      VARCHAR(50)  COMMENT '学院',
    grade        VARCHAR(10)  COMMENT '年级',
    major        VARCHAR(50)  COMMENT '专业',
    role         INT          DEFAULT 0 COMMENT '0普通用户 1管理员',
    credit_score INT          DEFAULT 100 COMMENT '信用分',
    wechat       VARCHAR(40)  COMMENT '微信号',
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 搭子招募帖表
CREATE TABLE buddy_post (
    id            BIGINT      PRIMARY KEY AUTO_INCREMENT,
    owner_id      BIGINT      NOT NULL COMMENT '发帖人ID',
    owner_nickname VARCHAR(30) NOT NULL,
    title         VARCHAR(80) NOT NULL COMMENT '标题',
    type          VARCHAR(16) NOT NULL COMMENT '类型：MEAL/STUDY/SPORT/GAME/TRAVEL/OTHER',
    location      VARCHAR(60) COMMENT '地点',
    meet_time     VARCHAR(40) COMMENT '时间',
    content       VARCHAR(500) COMMENT '详细说明',
    need_count    INT         NOT NULL COMMENT '需要总人数',
    joined_count  INT         DEFAULT 1 COMMENT '已加入人数',
    status        VARCHAR(10) DEFAULT 'OPEN' COMMENT 'OPEN招募中/FULL已满/CLOSED已关闭',
    version       INT         DEFAULT 0 COMMENT '乐观锁版本号',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 申请表
CREATE TABLE applies (
    id            BIGINT      PRIMARY KEY AUTO_INCREMENT,
    post_id       BIGINT      NOT NULL,
    user_id       BIGINT      NOT NULL,
    user_nickname VARCHAR(30) NOT NULL,
    message       VARCHAR(200) COMMENT '申请留言',
    status        VARCHAR(10) DEFAULT 'PENDING' COMMENT 'PENDING待处理/ACCEPTED同意/REJECTED拒绝',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_user (post_id, user_id)
);

-- 心动角画像表（一人一份）
CREATE TABLE heart_profile (
    user_id    BIGINT      PRIMARY KEY COMMENT '所属用户ID',
    mbti       VARCHAR(8)  COMMENT 'MBTI人格类型',
    interests  VARCHAR(120) COMMENT '兴趣标签，逗号分隔',
    height     INT         COMMENT '身高cm',
    hometown   VARCHAR(30) COMMENT '家乡',
    bio        VARCHAR(300) COMMENT '灵魂自述',
    open_flag  TINYINT     DEFAULT 1 COMMENT '1开放展示 0关闭',
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 心动喜欢表
CREATE TABLE heart_like (
    id        BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_user BIGINT NOT NULL COMMENT '心动发起人',
    to_user   BIGINT NOT NULL COMMENT '心动对象',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_like (from_user, to_user)
);

-- ============================================================
-- 演示数据：密码均为 123456 的 SHA-256 值
-- ============================================================
INSERT INTO users (id, student_no, password, nickname, college, grade, major, role, credit_score, wechat) VALUES
(1,  '25050001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李明', '工学院',     '2025级', '计算机科学与技术', 1, 100, 'liming_2025'),
(33, '25050002', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王芳', '会计学院',   '2025级', '会计学',           0, 100, 'wangfang_x'),
(34, '25050003', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张伟', '电子学院',   '2025级', '电子信息工程',     0, 92,  'zhangwei_pub'),
(35, '25050004', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈静', '外国语学院', '2025级', '英语',             0, 100, 'chenjing_cafe');

INSERT INTO buddy_post
(id, owner_id, owner_nickname, title, type, location, meet_time, content, need_count, joined_count, status) VALUES
(1,  33, '王芳', '三食堂麻辣香锅拼桌，AA人均20',           'MEAL',   '第三食堂二楼', '今天 12:10', '想找两个饭搭子一起拼香锅，能吃辣的来，不玩手机认真干饭。',           3, 1, 'OPEN'),
(2,  34, '张伟', '无畏契约钻石上分车队，来个会补枪的',       'GAME',   '电竞酒店',     '今晚 20:00', '目前钻石2，主打烟位，来个枪法硬的补位，上分车队不摆烂。',           5, 2, 'OPEN'),
(3,  35, '陈静', '操场夜跑搭子，配速6分左右',               'SPORT',  '学校田径场',   '今晚 21:00', '每天五公里，找个配速接近的互相监督，跑完一起拉伸。',               2, 1, 'OPEN'),
(4,  1,  '李明', '图书馆四楼刷四级，安静自习搭子',           'STUDY',  '图书馆四层',   '明天 09:00', '目标一周刷完两套真题，互相占座监督，不聊天只学习。',               3, 3, 'FULL'),
(34, 34, '张伟', '台球室来两杆，新手老手都欢迎',             'OTHER',  '东门台球俱乐部', '周六 15:00', '周末消遣局，按小时AA，我水平一般，主打一个放松。',                 4, 1, 'OPEN'),
(35, 35, '陈静', '周末麻将局差一人，打小的纯娱乐',           'OTHER',  '学生活动中心', '周六 19:00', '五块十块娱乐局，不赌博不红脸，会打就行，零食我包。',               4, 2, 'OPEN'),
(36, 1,  '李明', '环城墙骑行，看日落路线30公里',             'TRAVEL', '南门集合',     '周日 16:00', '休闲骑不竞速，自带单车或租共享单车，终点看日落拍照。',             6, 2, 'OPEN'),
(37, 33, '王芳', '摄影搭子，校园逆光人像互拍',               'OTHER',  '梧桐道',       '周日 16:30', '有一台微单，想练人像，互相当模特，出片全返图。',                   2, 1, 'OPEN'),
(38, 1,  '李明', '期末高数串讲小组，一起过知识点',           'STUDY',  '教学楼B302',  '下周三 19:00', '整理了全套笔记和错题，四个人互相讲题，目标期末85+。',              4, 1, 'OPEN'),
(39, 33, '王芳', '新开的咖啡店探店，第二杯半价',             'MEAL',   '西街木白咖啡', '周日 14:00', '想喝新品但一个人喝不完两杯，找个搭子一起AA探店。',                 2, 1, 'OPEN'),
(40, 35, '陈静', '晨跑打卡21天计划，缺个能早起的',           'SPORT',  '田径场',       '每天 06:40', '坚持晨跑一个月，互相打电话叫醒，偷懒的请喝豆浆。',                 3, 1, 'OPEN'),
(41, 34, '张伟', '周末羽毛球双打，场地已订',                 'SPORT',  '体育馆二号场', '周六 10:00', '场地两小时已订好，水平不限，球拍自带，水我带。',                   4, 2, 'OPEN');

INSERT INTO applies (post_id, user_id, user_nickname, message, status) VALUES
(4, 34, '张伟', '四级真题我也有，带我一个', 'ACCEPTED'),
(4, 33, '王芳', '求占座，我准时到',         'ACCEPTED'),
(1, 1,  '李明', '超能吃辣，报名',           'PENDING'),
(2, 1,  '李明', '补位捷风，枪法在线',       'PENDING'),
(34, 1, '李明', '台球新手，来学习',         'PENDING');

INSERT INTO heart_profile (user_id, mbti, interests, height, hometown, bio, open_flag) VALUES
(1,  'INTJ', '编程,骑行,摄影,数学建模', 183, '河南新乡', '慢热但靠谱，喜欢把复杂的事情拆成一步一步做完，周末常泡在实验室和图书馆。', 1),
(33, 'ENFP', '摄影,探店,电影,音乐',     165, '陕西西安', '社牛本牛，相信有趣的灵魂终会相遇，想找能一起逛遍城市角落的人。',         1),
(34, 'ISTP', '电竞,台球,数码,羽毛球',   178, '陕西西安', '话不多但句句在点，动手能力强，电脑坏了找我，修不好也能帮你重启。',       1),
(35, 'ISFJ', '阅读,跑步,英语,烘焙',     162, '河南新乡', '晨型人，喜欢一切有规律的生活，愿意给朋友带早餐，也愿意认真听你说话。',   1);

INSERT INTO heart_like (from_user, to_user) VALUES
(1, 33),
(33, 1);
