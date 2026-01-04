-- user_types
INSERT INTO user_types (name) VALUES ('OWNER') ON CONFLICT DO NOTHING;
INSERT INTO user_types (name) VALUES ('CLIENT') ON CONFLICT DO NOTHING;

INSERT INTO users (name, email, login, password, last_modification_date, address, user_role) VALUES ('Corby McKimm', 'cmckimm0@cafepress.com', 'cmckimm0', '$2a$10$6xt2UI/0lX8aKWhM52JaQe7Gtq7HA8/aLRerm8uz6p4DgLpFyXevK', '2025-08-05', '5 Charing Cross Circle', 'OWNER') ON CONFLICT DO NOTHING;
INSERT INTO users (name, email, login, password, last_modification_date, address, user_role) VALUES ('Doroteya Waind', 'dwaind1@chicagotribune.com', 'dwaind1', '$2a$10$6xt2UI/0lX8aKWhM52JaQe7Gtq7HA8/aLRerm8uz6p4DgLpFyXevK', '2025-10-20', '219 Fordem Alley', 'CLIENT') ON CONFLICT DO NOTHING;
INSERT INTO users (name, email, login, password, last_modification_date, address, user_role) VALUES ('Horten Verey', 'hverey2@china.com.cn', 'hverey2', '$2a$10$6xt2UI/0lX8aKWhM52JaQe7Gtq7HA8/aLRerm8uz6p4DgLpFyXevK', '2025-02-14', '73 Forest Run Trail', 'CLIENT') ON CONFLICT DO NOTHING;