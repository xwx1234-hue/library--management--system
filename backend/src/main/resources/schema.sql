
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100),
    `phone` VARCHAR(20),
    `real_name` VARCHAR(50),
    `role` INT DEFAULT 2,
    `status` INT DEFAULT 1,
    `created_at` DATETIME,
    `updated_at` DATETIME
);

CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL,
    `description` VARCHAR(500),
    `status` INT DEFAULT 1,
    `created_at` DATETIME,
    `updated_at` DATETIME
);

CREATE TABLE IF NOT EXISTS `book` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `isbn` VARCHAR(20) NOT NULL UNIQUE,
    `title` VARCHAR(100) NOT NULL,
    `author` VARCHAR(50) NOT NULL,
    `publisher` VARCHAR(100),
    `publish_date` VARCHAR(20),
    `category_id` BIGINT,
    `quantity` INT DEFAULT 0,
    `available_quantity` INT DEFAULT 0,
    `price` DECIMAL(10,2),
    `description` VARCHAR(1000),
    `status` INT DEFAULT 1,
    `created_at` DATETIME,
    `updated_at` DATETIME,
    FOREIGN KEY (`category_id`) REFERENCES `category`(`id`)
);

CREATE TABLE IF NOT EXISTS `borrow_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `book_id` BIGINT NOT NULL,
    `borrow_date` DATETIME,
    `due_date` DATETIME,
    `return_date` DATETIME,
    `status` INT DEFAULT 0,
    `created_at` DATETIME,
    `updated_at` DATETIME,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
);

INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `status`, `created_at`, `updated_at`) 
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 1, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE username = 'admin');

INSERT INTO `category` (`name`, `description`, `status`, `created_at`, `updated_at`) 
SELECT '计算机', '计算机相关书籍', 1, NOW(), NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE name = '计算机');
INSERT INTO `category` (`name`, `description`, `status`, `created_at`, `updated_at`) 
SELECT '文学', '文学作品', 1, NOW(), NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE name = '文学');
INSERT INTO `category` (`name`, `description`, `status`, `created_at`, `updated_at`) 
SELECT '历史', '历史类书籍', 1, NOW(), NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE name = '历史');
INSERT INTO `category` (`name`, `description`, `status`, `created_at`, `updated_at`) 
SELECT '科学', '科学技术类书籍', 1, NOW(), NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE name = '科学');
INSERT INTO `category` (`name`, `description`, `status`, `created_at`, `updated_at`) 
SELECT '艺术', '艺术类书籍', 1, NOW(), NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE name = '艺术');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-115-42857-7', 'JavaScript高级程序设计', 'Nicholas C. Zakas', '人民邮电出版社', '2020-10-01', (SELECT id FROM category WHERE name = '计算机'), 5, 5, 129.00, 'JavaScript技术经典名著，全面深入地介绍了JavaScript语言的核心概念', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-115-42857-7');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-111-54493-7', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '2016-12-01', (SELECT id FROM category WHERE name = '计算机'), 3, 3, 129.00, '从程序员的视角详细阐述计算机系统的本质概念', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-111-54493-7');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-5327-7953-3', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '2011-06-01', (SELECT id FROM category WHERE name = '文学'), 4, 4, 55.00, '魔幻现实主义文学代表作，描写布恩迪亚家族七代人的传奇故事', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-5327-7953-3');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-02-012906-6', '红楼梦', '曹雪芹', '人民文学出版社', '2018-07-01', (SELECT id FROM category WHERE name = '文学'), 6, 6, 98.00, '中国古典四大名著之首，描写封建大家族的兴衰史', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-02-012906-6');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-208-13636-7', '明朝那些事儿', '当年明月', '浙江人民出版社', '2017-05-01', (SELECT id FROM category WHERE name = '历史'), 5, 5, 198.00, '以史料为基础，以通俗幽默的方式讲述明朝历史', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-208-13636-7');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-5327-8123-9', '三体', '刘慈欣', '重庆出版社', '2015-08-01', (SELECT id FROM category WHERE name = '科学'), 5, 5, 93.00, '中国科幻小说的里程碑之作，讲述人类文明与三体文明的史诗级碰撞', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-5327-8123-9');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-5153-5206-3', '设计心理学', '唐纳德·诺曼', '中信出版社', '2015-10-01', (SELECT id FROM category WHERE name = '艺术'), 3, 3, 89.00, '从心理学角度探讨设计原则，帮助设计师创造更好的产品', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-5153-5206-3');

INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `quantity`, `available_quantity`, `price`, `description`, `status`, `created_at`, `updated_at`)
SELECT '978-7-115-51767-8', 'Vue.js设计与实现', '霍春阳', '人民邮电出版社', '2022-08-01', (SELECT id FROM category WHERE name = '计算机'), 4, 4, 129.00, '深入Vue.js源码，剖析其设计思想与实现原理', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `book` WHERE isbn = '978-7-115-51767-8');
