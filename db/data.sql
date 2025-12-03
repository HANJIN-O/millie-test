USE millie_shop;

-- Products 샘플 데이터
INSERT INTO products (name, description, original_price, stock_quantity, discount_rate, created_at, updated_at) VALUES
('노트북', '고성능 프로그래밍용 노트북', 1500000.00, 50, 10, NOW(), NOW()),
('마우스', '무선 게이밍 마우스', 50000.00, 200, 15, NOW(), NOW()),
('키보드', '기계식 키보드', 120000.00, 150, 5, NOW(), NOW()),
('모니터', '27인치 4K 모니터', 450000.00, 80, 8, NOW(), NOW()),
('헤드셋', '노이즈 캔슬링 헤드셋', 280000.00, 100, 12, NOW(), NOW()),
('웹캠', 'HD 웹캠', 80000.00, 120, 10, NOW(), NOW()),
('스피커', '블루투스 스피커', 150000.00, 90, 0, NOW(), NOW()),
('USB 허브', '7포트 USB 3.0 허브', 35000.00, 300, 0, NOW(), NOW()),
('외장 하드', '2TB 외장 하드디스크', 95000.00, 150, 5, NOW(), NOW()),
('SSD', '1TB NVMe SSD', 180000.00, 200, 7, NOW(), NOW());

-- Coupons 샘플 데이터
INSERT INTO coupons (code, name, discount_type, discount_value, min_purchase_amount, max_discount_amount, valid_from, valid_until, is_active, created_at, updated_at) VALUES
('WELCOME10', '신규 회원 10% 할인', 'PERCENTAGE', 10.00, 50000.00, 30000.00, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), TRUE, NOW(), NOW()),
('SAVE5000', '5천원 즉시 할인', 'FIXED_AMOUNT', 5000.00, 30000.00, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), TRUE, NOW(), NOW()),
('VIP20', 'VIP 회원 20% 할인', 'PERCENTAGE', 20.00, 100000.00, 50000.00, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY), TRUE, NOW(), NOW()),
('FIRSTORDER', '첫 구매 15% 할인', 'PERCENTAGE', 15.00, 0.00, 20000.00, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY), TRUE, NOW(), NOW()),
('EXPIRED', '만료된 쿠폰', 'PERCENTAGE', 10.00, 0.00, 10000.00, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE, NOW(), NOW());
