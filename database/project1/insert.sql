-- 插入基础示例数据（前面20条）
INSERT INTO movies (title, director, actors, year) VALUES
('The Shawshank Redemption', 'Frank Darabont', 'Tim Robbins,Morgan Freeman,Bob Gunton', 1994),
('The Godfather', 'Francis Ford Coppola', 'Marlon Brando,Al Pacino,James Caan', 1972),
('The Dark Knight', 'Christopher Nolan', 'Christian Bale,Heath Ledger,Aaron Eckhart', 2008),
('Pulp Fiction', 'Quentin Tarantino', 'John Travolta,Uma Thurman,Samuel L. Jackson', 1994),
('Forrest Gump', 'Robert Zemeckis', 'Tom Hanks,Robin Wright,Gary Sinise', 1994),
('Inception', 'Christopher Nolan', 'Leonardo DiCaprio,Joseph Gordon-Levitt,Ellen Page', 2010),
('The Matrix', 'Lana Wachowski,Lilly Wachowski', 'Keanu Reeves,Laurence Fishburne,Carrie-Anne Moss', 1999),
('Goodfellas', 'Martin Scorsese', 'Robert De Niro,Ray Liotta,Joe Pesci', 1990),
('The Silence of the Lambs', 'Jonathan Demme', 'Jodie Foster,Anthony Hopkins,Scott Glenn', 1991),
('Parasite', 'Bong Joon Ho', 'Song Kang-ho,Lee Sun-kyun,Cho Yeo-jeong', 2019),
('La La Land', 'Damien Chazelle', 'Ryan Gosling,Emma Stone,John Legend', 2016),
('The Avengers', 'Joss Whedon', 'Robert Downey Jr.,Chris Evans,Scarlett Johansson', 2012),
('Interstellar', 'Christopher Nolan', 'Matthew McConaughey,Anne Hathaway,Jessica Chastain', 2014),
('The Lion King', 'Roger Allers,Rob Minkoff', 'Matthew Broderick,Jeremy Irons,James Earl Jones', 1994),
('Gladiator', 'Ridley Scott', 'Russell Crowe,Joaquin Phoenix,Connie Nielsen', 2000),
('The Departed', 'Martin Scorsese', 'Leonardo DiCaprio,Matt Damon,Jack Nicholson', 2006),
('Whiplash', 'Damien Chazelle', 'Miles Teller,J.K. Simmons,Paul Reiser', 2014),
('The Prestige', 'Christopher Nolan', 'Christian Bale,Hugh Jackman,Scarlett Johansson', 2006),
('Back to the Future', 'Robert Zemeckis', 'Michael J. Fox,Christopher Lloyd,Lea Thompson', 1985),
('The Social Network', 'David Fincher', 'Jesse Eisenberg,Andrew Garfield,Justin Timberlake', 2010);

-- 批量生成10,000条数据的函数
CREATE OR REPLACE FUNCTION generate_movies_data()
RETURNS void AS $$
DECLARE
    i INTEGER;
    movie_title VARCHAR(255);
    movie_director VARCHAR(100);
    movie_actors TEXT;
    movie_year INTEGER;
    title_prefixes TEXT[] := ARRAY['The', 'A', 'My', 'Our', 'Your', 'Their', 'His', 'Her'];
    title_words TEXT[] := ARRAY['Adventure', 'Journey', 'Quest', 'Dream', 'Secret', 'Mystery', 'Legend', 'Story', 'Tale', 'Saga', 'Odyssey', 'Voyage', 'Expedition', 'Mission', 'Crusade'];
    title_suffixes TEXT[] := ARRAY['of Destiny', 'of Time', 'of Dreams', 'of Hope', 'of Courage', 'of Glory', 'of Honor', 'of Freedom', 'of Love', 'of War', 'of Peace', 'of the Future', 'of the Past'];
    first_names TEXT[] := ARRAY['John', 'Jane', 'Michael', 'Sarah', 'David', 'Emily', 'Chris', 'Jessica', 'Robert', 'Lisa', 'James', 'Mary', 'William', 'Jennifer', 'Thomas', 'Susan'];
    last_names TEXT[] := ARRAY['Smith', 'Johnson', 'Williams', 'Brown', 'Jones', 'Miller', 'Davis', 'Garcia', 'Rodriguez', 'Wilson', 'Martinez', 'Anderson', 'Taylor', 'Thomas', 'Moore'];
    actor_first_names TEXT[] := ARRAY['Tom', 'Leonardo', 'Brad', 'Angelina', 'Johnny', 'Scarlett', 'Matt', 'Julia', 'George', 'Meryl', 'Denzel', 'Nicole', 'Russell', 'Anne', 'Hugh'];
    actor_last_names TEXT[] := ARRAY['Hanks', 'DiCaprio', 'Pitt', 'Jolie', 'Depp', 'Johansson', 'Damon', 'Roberts', 'Clooney', 'Streep', 'Washington', 'Kidman', 'Crowe', 'Hathaway', 'Jackman'];
BEGIN
    FOR i IN 1..9980 LOOP
        -- 生成随机标题
        movie_title := title_prefixes[1 + floor(random() * array_length(title_prefixes, 1))] || ' ' ||
                      title_words[1 + floor(random() * array_length(title_words, 1))] || ' ' ||
                      title_suffixes[1 + floor(random() * array_length(title_suffixes, 1))];
        
        -- 生成随机导演
        movie_director := first_names[1 + floor(random() * array_length(first_names, 1))] || ' ' ||
                         last_names[1 + floor(random() * array_length(last_names, 1))];
        
        -- 生成随机演员（3-5个）
        movie_actors := actor_first_names[1 + floor(random() * array_length(actor_first_names, 1))] || ' ' ||
                       actor_last_names[1 + floor(random() * array_length(actor_last_names, 1))] || ',' ||
                       actor_first_names[1 + floor(random() * array_length(actor_first_names, 1))] || ' ' ||
                       actor_last_names[1 + floor(random() * array_length(actor_last_names, 1))] || ',' ||
                       actor_first_names[1 + floor(random() * array_length(actor_first_names, 1))] || ' ' ||
                       actor_last_names[1 + floor(random() * array_length(actor_last_names, 1))];
        
        -- 随机年份（1950-2023）
        movie_year := 1950 + floor(random() * 74);
        
        -- 每100条插入一些包含特定关键词的电影
        IF i % 100 = 0 THEN
            movie_title := 'Love ' || movie_title;
        ELSIF i % 50 = 0 THEN
            movie_title := movie_title || ' with Love';
        ELSIF i % 25 = 0 THEN
            movie_actors := 'Tom ' || last_names[1 + floor(random() * array_length(last_names, 1))] || ',' || movie_actors;
        END IF;
        
        INSERT INTO movies (title, director, actors, year)
        VALUES (movie_title, movie_director, movie_actors, movie_year);
    END LOOP;
END;
$$ LANGUAGE plpgsql;

-- 执行数据生成函数
SELECT generate_movies_data();

-- 删除生成函数
DROP FUNCTION generate_movies_data();

-- 创建索引以提高查询性能
CREATE INDEX idx_movies_title ON movies(title);
CREATE INDEX idx_movies_director ON movies(director);
CREATE INDEX idx_movies_year ON movies(year);
CREATE INDEX idx_movies_title_pattern ON movies(title varchar_pattern_ops);