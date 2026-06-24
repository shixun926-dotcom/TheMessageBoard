-- ============================================
-- 留言板系统 - 数据库初始化脚本
-- 适用于 MySQL 8.0
-- ============================================

-- 创建数据库
create database liuyan;
use liuyan;

-- 创建用户表
Create table userTable (
    id int(11) primary key auto_increment,
    Username varchar(20),
    Password varchar(20)
);

-- 创建留言表
Create table lyTable (
    id int(11) primary key auto_increment,
    userId int(11) references userTable(id),
    date datetime,
    title varchar(20),
    content varchar(500)
);

-- 插入测试用户（可选）
-- insert into userTable (username, password) values ('admin', '123456');
