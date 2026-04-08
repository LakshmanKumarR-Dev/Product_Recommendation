-- ============================================================
--  RECOMMENDA — Database Setup Script (MySQL)
--  Run this once to initialize the database.
--  For PostgreSQL: remove AUTO_INCREMENT → use SERIAL
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS recommenda_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE recommenda_db;

-- 2. Drop existing table (for fresh setup)
DROP TABLE IF EXISTS products;

-- 3. Create products table
CREATE TABLE products (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255)    NOT NULL,
    category    VARCHAR(100)    NOT NULL,
    price       DECIMAL(10, 2)  NOT NULL CHECK (price >= 0),
    rating      DECIMAL(3, 1)   NOT NULL DEFAULT 0.0
                                CHECK (rating >= 0 AND rating <= 5),
    description TEXT,
    image_url   VARCHAR(500),
    created_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_category (category),
    INDEX idx_price    (price),
    INDEX idx_rating   (rating)
);

-- 4. Seed sample data
INSERT INTO products (name, category, price, rating, description, image_url) VALUES

-- Electronics
('Sony WH-1000XM5 Headphones', 'Electronics', 29990.00, 4.9,
 'Industry-leading noise cancellation headphones with 30-hour battery life and crystal-clear call quality.',
 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400'),

('Apple AirPods Pro (2nd Gen)', 'Electronics', 24900.00, 4.8,
 'Active noise cancellation, adaptive transparency, and personalized spatial audio for an immersive experience.',
 'https://images.unsplash.com/photo-1588423771073-b8903fead85b?w=400'),

('Noise ColorFit Pro 4', 'Electronics', 2499.00, 4.3,
 'Smartwatch with AMOLED display, GPS, SpO2 monitoring and 100+ sports modes.',
 NULL),

('boAt Airdopes 141', 'Electronics', 799.00, 4.1,
 'True wireless earbuds with 42 hours total playback and IPX4 water resistance.',
 NULL),

('Samsung 43" Smart TV', 'Electronics', 32999.00, 4.6,
 '4K Crystal UHD Smart TV with PurColor and Motion Xcelerator for smooth gaming.',
 'https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400'),

('Logitech MX Master 3', 'Electronics', 8495.00, 4.7,
 'Advanced wireless mouse with MagSpeed scrolling and ergonomic design for power users.',
 NULL),

-- Fashion
('Levi''s 511 Slim Fit Jeans', 'Fashion', 2699.00, 4.5,
 'Classic slim fit jeans made from stretch denim for all-day comfort.',
 'https://images.unsplash.com/photo-1542272604-787c3835535d?w=400'),

('Peter England Formal Shirt', 'Fashion', 999.00, 4.2,
 'Premium cotton formal shirt with wrinkle-free finish, perfect for office wear.',
 NULL),

('Nike Air Max 270', 'Fashion', 10995.00, 4.6,
 'Lifestyle shoes with the tallest Air unit in Nike history for all-day comfort.',
 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400'),

('Allen Solly Polo T-Shirt', 'Fashion', 799.00, 4.0,
 'Soft pique fabric polo with classic fit, available in multiple colors.',
 NULL),

('Woodland Leather Boots', 'Fashion', 3499.00, 4.4,
 'Full-grain leather ankle boots with anti-skid rubber outsole for outdoor adventures.',
 NULL),

-- Books
('Atomic Habits - James Clear', 'Books', 399.00, 4.9,
 'An Easy & Proven Way to Build Good Habits & Break Bad Ones. A global bestseller.',
 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400'),

('The Psychology of Money', 'Books', 349.00, 4.8,
 'Timeless lessons on wealth, greed, and happiness by Morgan Housel.',
 NULL),

('Deep Work - Cal Newport', 'Books', 299.00, 4.7,
 'Rules for Focused Success in a Distracted World. Learn to work deeply.',
 NULL),

('Rich Dad Poor Dad', 'Books', 259.00, 4.6,
 'What the Rich Teach Their Kids About Money That the Poor and Middle Class Do Not.',
 NULL),

('The Alchemist', 'Books', 199.00, 4.8,
 'Paulo Coelho''s masterpiece about following your dreams and listening to your heart.',
 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400'),

-- Sports
('Cosco Champion Basketball', 'Sports', 849.00, 4.3,
 'Official size & weight basketball with butyl rubber bladder for superior air retention.',
 NULL),

('Decathlon DOMYOS Mat 500', 'Sports', 1799.00, 4.5,
 '15mm thick anti-slip yoga & fitness mat, durable and easy to clean.',
 NULL),

('Nivia Storm Football', 'Sports', 699.00, 4.2,
 'Machine-stitched size 5 football suitable for training on grass and hard courts.',
 NULL),

('Strauss Adjustable Dumbbells (5kg pair)', 'Sports', 1299.00, 4.4,
 'Chrome-plated cast iron dumbbells for strength training and home gym workouts.',
 NULL),

('Yonex Muscle Power 29 Racquet', 'Sports', 799.00, 4.3,
 'Graphite-reinforced badminton racquet with isometric head for a larger sweet spot.',
 NULL),

-- Home & Living
('Philips Air Purifier AC1215', 'Home', 11995.00, 4.5,
 'Removes 99.97% pollutants, HEPA filter, covers up to 49 sqm, AeraSense technology.',
 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400'),

('Milton Thermosteel Flask 1L', 'Home', 699.00, 4.6,
 'Keeps beverages hot for 24 hours and cold for 48 hours. Stainless steel interior.',
 NULL),

('Pigeon Induction Cooktop', 'Home', 1499.00, 4.3,
 '1800W induction with 7 preset menu options and auto shut-off for safety.',
 NULL),

('Solimo Reversible Comforter', 'Home', 899.00, 4.4,
 'Ultra-soft microfiber comforter for all-season use. Machine washable.',
 NULL),

-- Beauty
('L''Oreal Paris Revitalift Serum', 'Beauty', 699.00, 4.4,
 'Anti-aging vitamin C serum that visibly brightens skin and reduces dark spots.',
 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400'),

('Mamaearth Onion Shampoo', 'Beauty', 349.00, 4.3,
 'Controls hair fall with the power of onion oil and plant keratin. Sulphate-free.',
 NULL),

('WOW Skin Science Face Wash', 'Beauty', 299.00, 4.2,
 'Apple cider vinegar face wash that removes excess oil and unclogs pores.',
 NULL),

('Nivea Men Face Wash', 'Beauty', 199.00, 4.1,
 'Deep impact face wash for men with active charcoal to remove 10x more dirt.',
 NULL);

-- 5. Verify
SELECT COUNT(*) AS total_products FROM products;
SELECT category, COUNT(*) AS count, ROUND(AVG(price),2) AS avg_price
FROM products GROUP BY category ORDER BY count DESC;
