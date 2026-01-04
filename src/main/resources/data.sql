-- user_types
INSERT INTO user_types (name) VALUES ('OWNER') ON CONFLICT DO NOTHING;
INSERT INTO user_types (name) VALUES ('CLIENT') ON CONFLICT DO NOTHING;

-- users
INSERT INTO users (name, email, login, password, created_at, updated_at, address, user_type_id) VALUES ('Corby McKimm', 'cmckimm0@cafepress.com', 'cmckimm0', '$2a$10$6xt2UI/0lX8aKWhM52JaQe7Gtq7HA8/aLRerm8uz6p4DgLpFyXevK', '2025-08-05 00:00:00', null, '5 Charing Cross Circle', 1) ON CONFLICT DO NOTHING;
INSERT INTO users (name, email, login, password, created_at, updated_at, address, user_type_id) VALUES ('Doroteya Waind', 'dwaind1@chicagotribune.com', 'dwaind1', '$2a$10$6xt2UI/0lX8aKWhM52JaQe7Gtq7HA8/aLRerm8uz6p4DgLpFyXevK', '2025-10-20 13:27:41', null, '219 Fordem Alley', 2) ON CONFLICT DO NOTHING;
INSERT INTO users (name, email, login, password, created_at, updated_at, address, user_type_id) VALUES ('Horten Verey', 'hverey2@china.com.cn', 'hverey2', '$2a$10$6xt2UI/0lX8aKWhM52JaQe7Gtq7HA8/aLRerm8uz6p4DgLpFyXevK', '2025-02-14 07:45:21', null, '73 Forest Run Trail', 2) ON CONFLICT DO NOTHING;

-- menu_items
INSERT INTO menu_items (name, description, price, available_in_restaurant_only, photo) VALUES ('Onion Rings', 'This classic fast-food and pub favorite features a satisfying contrast between the crunchy, savory exterior and the sweet, tender onion interior.', 7.99, false, '/app/shared_files/photos/dishes/8938232.jpg') ON CONFLICT DO NOTHING;
INSERT INTO menu_items (name, description, price, available_in_restaurant_only, photo) VALUES ('Bruschetta', 'Bruschetta is a classic Italian antipasto (appetizer) of grilled or toasted bread rubbed with garlic, drizzled with olive oil, and seasoned with salt.', 10.35, false, '/app/shared_files/photos/dishes/8985732.jpg') ON CONFLICT DO NOTHING;
INSERT INTO menu_items (name, description, price, available_in_restaurant_only, photo) VALUES ('Grilled Salmon', 'Grilled Salmon is a dish featuring a salmon fillet that has been cooked by direct heat on a grill, which imparts a distinct smoky, charred flavor and produces a crispy exterior with a tender, flaky interior.', 28.39, true, '/app/shared_files/photos/dishes/8870932.jpg') ON CONFLICT DO NOTHING;

-- restaurants
INSERT INTO restaurants (name, address, cuisine_type, opening_hours, owner_id) VALUES ('GustoGiallo', '8 Utah Avenue', 'Italian', '08:30 - 15:30', 1) ON CONFLICT DO NOTHING;
INSERT INTO restaurants (name, address, cuisine_type, opening_hours, owner_id) VALUES ('Uncle Sam''s Eats', '34 Oxford Terrace', 'American', '10:45 - 18:50', 1) ON CONFLICT DO NOTHING;
INSERT INTO restaurants (name, address, cuisine_type, opening_hours, owner_id) VALUES ('Tropical Taste', '4686 Forest Dale Park', 'Brazilian', '11:10 - 23:45', 1) ON CONFLICT DO NOTHING;
