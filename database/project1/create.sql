-- 创建电影数据表
CREATE TABLE movies (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(100) NOT NULL,
    actors TEXT NOT NULL,
    year INTEGER NOT NULL
);