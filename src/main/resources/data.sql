INSERT INTO users (user_id, username, password, email, platform_type, created_at, status)
VALUES (1, 'testuser', 'pw', 'test@example.com', 'NATIVE', NOW(), 'ACTIVE');

INSERT INTO profile (profile_id, user_id, nickname, birth_date, gender, region, face_features, face_preference, absolute_score)
VALUES (1, 1, '테스트유저', DATE '1995-01-01', TRUE, '서울', '0000000000', '0000000000', 50);
