-- Dev reference seed data (applied ONLY in 'dev' profile)

INSERT INTO restaurant_info (name, description, address, phone, email, latitude, longitude, opening_hours) VALUES
    (
        'RestaurantHub Kitchen & Grill',
        'Nhà hàng phục vụ ăn tại bàn, đặt món đến lấy và giao hàng tận nơi nhanh chóng.',
        '128 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh',
        '028-3822-6868',
        'contact@restauranthub.vn',
        10.7734120,
        106.7037210,
        '08:00 - 22:00 (Thứ 2 - Chủ nhật)'
    );

INSERT INTO restaurant_tables (code, name, capacity, floor_area, status, active) VALUES
    ('T01', 'Bàn 01 - Cửa sổ', 2, 'Tầng 1', 'AVAILABLE', TRUE),
    ('T02', 'Bàn 02 - Cửa sổ', 2, 'Tầng 1', 'AVAILABLE', TRUE),
    ('T03', 'Bàn 03 - Sảnh chính', 4, 'Tầng 1', 'AVAILABLE', TRUE),
    ('T04', 'Bàn 04 - Sảnh chính', 4, 'Tầng 1', 'AVAILABLE', TRUE),
    ('T05', 'Bàn 05 - Gia đình', 6, 'Tầng 2', 'AVAILABLE', TRUE),
    ('T06', 'Bàn 06 - Gia đình', 6, 'Tầng 2', 'AVAILABLE', TRUE),
    ('T07', 'Bàn 07 - Nhóm lớn', 8, 'Tầng 2', 'AVAILABLE', TRUE),
    ('T08', 'Bàn 08 - Sân vườn', 4, 'Sân vườn', 'AVAILABLE', TRUE);

INSERT INTO menu_categories (name, slug, description, display_order, active) VALUES
    ('Gà', 'ga', 'Các món gà rán, gà nướng và gà sốt đặc trưng', 1, TRUE),
    ('Cơm', 'com', 'Các món cơm nóng hổi ăn kèm thịt, rau củ và canh', 2, TRUE),
    ('Đồ uống', 'do-uong', 'Trà trái cây, nước ép và nước giải khát mát lạnh', 3, TRUE);

INSERT INTO menu_items (category_id, name, slug, description, price, image_url, available, active, spicy_level, tags) VALUES
    ((SELECT id FROM menu_categories WHERE slug = 'ga'), 'Gà rán giòn cay', 'ga-ran-gion-cay', 'Đùi và cánh gà tẩm gia vị cay nhẹ, chiên giòn rụm.', 65000, '/images/menu/placeholder-ga.svg', TRUE, TRUE, 2, 'ga,cay,chien'),
    ((SELECT id FROM menu_categories WHERE slug = 'ga'), 'Gà nướng mật ong', 'ga-nuong-mat-ong', 'Gà ta ướp mật ong rừng nướng than hoa thơm lừng.', 89000, '/images/menu/placeholder-ga.svg', TRUE, TRUE, 0, 'ga,nuong,mat-ong'),
    ((SELECT id FROM menu_categories WHERE slug = 'ga'), 'Cánh gà sốt bơ tỏi', 'canh-ga-sot-bo-toi', 'Cánh gà chiên giòn phủ sốt bơ tỏi béo thơm.', 75000, '/images/menu/placeholder-ga.svg', TRUE, TRUE, 0, 'ga,bo-toi'),
    ((SELECT id FROM menu_categories WHERE slug = 'ga'), 'Gà sốt cay Hàn Quốc', 'ga-sot-cay-han-quoc', 'Gà không xương áo sốt gochujang đậm đà cay nồng.', 82000, '/images/menu/placeholder-ga.svg', TRUE, TRUE, 3, 'ga,cay,han-quoc'),
    ((SELECT id FROM menu_categories WHERE slug = 'ga'), 'Gà hấp lá chanh', 'ga-hap-la-chanh', 'Gà thả vườn hấp lá chanh ăn kèm muối tiêu chanh.', 125000, '/images/menu/placeholder-ga.svg', TRUE, TRUE, 0, 'ga,hap,thanh-dam'),
    ((SELECT id FROM menu_categories WHERE slug = 'ga'), 'Salad ức gà áp chảo', 'salad-uc-ga-ap-chao', 'Ức gà áp chảo mềm ngọt cùng rau xà lách và sốt mè rang.', 68000, '/images/menu/placeholder-ga.svg', TRUE, TRUE, 0, 'ga,salad,healthy'),

    ((SELECT id FROM menu_categories WHERE slug = 'com'), 'Cơm gà Hải Nam', 'com-ga-hai-nam', 'Cơm nấu nước luộc gà thơm dẻo ăn kèm gà luộc và nước mắm gừng.', 59000, '/images/menu/placeholder-com.svg', TRUE, TRUE, 0, 'com,ga'),
    ((SELECT id FROM menu_categories WHERE slug = 'com'), 'Cơm gà xối mỡ', 'com-ga-xoi-mo', 'Đùi gà xối mỡ da giòn rụm kèm cơm chiên đỏ và đồ chua.', 62000, '/images/menu/placeholder-com.svg', TRUE, TRUE, 0, 'com,ga,xoi-mo'),
    ((SELECT id FROM menu_categories WHERE slug = 'com'), 'Cơm sườn nướng mật ong', 'com-suon-nuong-mat-ong', 'Cơm tấm sườn cốt lết nướng mật ong, bì chả và mỡ hành.', 65000, '/images/menu/placeholder-com.svg', TRUE, TRUE, 0, 'com,suon,nuong'),
    ((SELECT id FROM menu_categories WHERE slug = 'com'), 'Cơm chiên dương châu', 'com-chien-duong-chau', 'Cơm chiên tơi hạt cùng lạp xưởng, tôm, đậu Hà Lan và trứng.', 55000, '/images/menu/placeholder-com.svg', TRUE, TRUE, 0, 'com,chien'),
    ((SELECT id FROM menu_categories WHERE slug = 'com'), 'Cơm bò lúc lắc', 'com-bo-luc-lac', 'Thịt bò mềm xào ớt chuông hành tây ăn kèm cơm trắng và khoai tây.', 85000, '/images/menu/placeholder-com.svg', TRUE, TRUE, 1, 'com,bo'),

    ((SELECT id FROM menu_categories WHERE slug = 'do-uong'), 'Trà đào cam sả', 'tra-dao-cam-sa', 'Trà đen ủ lạnh hòa quyện đào miếng giòn, cam tươi và hương sả.', 35000, '/images/menu/placeholder-drink.svg', TRUE, TRUE, 0, 'tra,dao,mat'),
    ((SELECT id FROM menu_categories WHERE slug = 'do-uong'), 'Trà chanh mật ong', 'tra-chanh-mat-ong', 'Trà xanh tươi mát kết hợp chanh tươi và mật ong nguyên chất.', 29000, '/images/menu/placeholder-drink.svg', TRUE, TRUE, 0, 'tra,chanh,mat'),
    ((SELECT id FROM menu_categories WHERE slug = 'do-uong'), 'Nước ép cam tươi', 'nuoc-ep-cam-tuoi', '100% cam sành vắt tươi không đường hóa học.', 39000, '/images/menu/placeholder-drink.svg', TRUE, TRUE, 0, 'nuoc-ep,cam'),
    ((SELECT id FROM menu_categories WHERE slug = 'do-uong'), 'Coca-Cola lon mát lạnh', 'coca-cola-lon', 'Nước ngọt có gas ướp lạnh 330ml.', 20000, '/images/menu/placeholder-drink.svg', TRUE, TRUE, 0, 'nuoc-ngot,gas');

INSERT INTO ingredients (code, name, unit, current_stock, min_stock_threshold, unit_cost, active) VALUES
    ('ING_CHICKEN', 'Thịt gà tươi', 'kg', 45.000, 10.000, 95000, TRUE),
    ('ING_RICE', 'Gạo thơm ST25', 'kg', 80.000, 20.000, 32000, TRUE),
    ('ING_HONEY', 'Mật ong nguyên chất', 'l', 12.000, 3.000, 180000, TRUE),
    ('ING_CHILI_SAUCE', 'Sốt ớt cay Hàn Quốc', 'kg', 15.000, 4.000, 110000, TRUE),
    ('ING_PEACH_SYRUP', 'Đào ngâm và siro đào', 'kg', 18.000, 5.000, 85000, TRUE),
    ('ING_LEMON', 'Chanh tươi', 'kg', 10.000, 3.000, 35000, TRUE);

INSERT INTO recipes (menu_item_id, ingredient_id, quantity_required) VALUES
    ((SELECT id FROM menu_items WHERE slug = 'ga-ran-gion-cay'), (SELECT id FROM ingredients WHERE code = 'ING_CHICKEN'), 0.300),
    ((SELECT id FROM menu_items WHERE slug = 'ga-ran-gion-cay'), (SELECT id FROM ingredients WHERE code = 'ING_CHILI_SAUCE'), 0.040),
    ((SELECT id FROM menu_items WHERE slug = 'ga-nuong-mat-ong'), (SELECT id FROM ingredients WHERE code = 'ING_CHICKEN'), 0.350),
    ((SELECT id FROM menu_items WHERE slug = 'ga-nuong-mat-ong'), (SELECT id FROM ingredients WHERE code = 'ING_HONEY'), 0.030),
    ((SELECT id FROM menu_items WHERE slug = 'com-ga-hai-nam'), (SELECT id FROM ingredients WHERE code = 'ING_CHICKEN'), 0.250),
    ((SELECT id FROM menu_items WHERE slug = 'com-ga-hai-nam'), (SELECT id FROM ingredients WHERE code = 'ING_RICE'), 0.180),
    ((SELECT id FROM menu_items WHERE slug = 'tra-dao-cam-sa'), (SELECT id FROM ingredients WHERE code = 'ING_PEACH_SYRUP'), 0.060),
    ((SELECT id FROM menu_items WHERE slug = 'tra-chanh-mat-ong'), (SELECT id FROM ingredients WHERE code = 'ING_LEMON'), 0.050),
    ((SELECT id FROM menu_items WHERE slug = 'tra-chanh-mat-ong'), (SELECT id FROM ingredients WHERE code = 'ING_HONEY'), 0.020);

INSERT INTO delivery_zones (code, name, delivery_fee, min_order_amount, estimated_minutes, active) VALUES
    ('ZONE_INNER', 'Nội thành bán kính dưới 3km', 15000, 50000, 20, TRUE),
    ('ZONE_MID', 'Khu vực 3km - 6km', 25000, 80000, 35, TRUE),
    ('ZONE_OUTER', 'Ngoại thành 6km - 10km', 35000, 120000, 50, TRUE);
