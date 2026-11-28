INSERT IGNORE INTO categorias (id, nombre) VALUES
(1, 'Tortas Cuadradas'),
(2, 'Tortas Circulares'),
(3, 'Postres Individuales'),
(4, 'Productos Sin Azucar'),
(5, 'Pasteleria Tradicional'),
(6, 'Productos Sin Gluten'),
(7, 'Productos Veganos'),
(8, 'Tortas Especiales');

INSERT IGNORE INTO productos (codigo, nombre, precio, descripcion, imagen, oferta, categoria_id) VALUES
('TC001', 'Torta Cuadrada de Chocolate', 45000, 'Torta de chocolate con capas de ganache y un toque de avellanas.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/45/Square_Piece_of_Chocolate_Cake_%2828157518369%29.jpg/960px-Square_Piece_of_Chocolate_Cake_%2828157518369%29.jpg', true, 1),
('TC002', 'Torta Cuadrada de Frutas', 50000, 'Torta con frutas frescas y crema chantilly sobre bizcocho de vainilla.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d7/Fruit_cake%281%29.jpg/960px-Fruit_cake%281%29.jpg', false, 1),
('TT001', 'Torta Circular de Vainilla', 40000, 'Bizcocho de vainilla relleno con crema pastelera y glaseado dulce.', 'https://upload.wikimedia.org/wikipedia/commons/a/a2/Vanilla_Cake.jpg', false, 2),
('TT002', 'Torta Circular de Manjar', 42000, 'Torta tradicional chilena con manjar y nueces.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/3/3d/Torta_de_Chocolate_y_Dulce_de_Leche_San_Martin_de_los_Andes.JPG/960px-Torta_de_Chocolate_y_Dulce_de_Leche_San_Martin_de_los_Andes.JPG', false, 2),
('PI001', 'Mousse de Chocolate', 5000, 'Postre individual cremoso y suave hecho con chocolate.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b9/Chocolate_mousse_%2816013444604%29.jpg/960px-Chocolate_mousse_%2816013444604%29.jpg', false, 3),
('PI002', 'Tiramisu Clasico', 5500, 'Postre italiano con capas de cafe, mascarpone y cacao.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e4/001_Tiramisu.jpg/960px-001_Tiramisu.jpg', true, 3),
('PSA001', 'Torta Sin Azucar de Naranja', 48000, 'Torta ligera endulzada naturalmente.', 'https://upload.wikimedia.org/wikipedia/commons/b/b9/Orange_Cake_Garnished_with_Fresh_Citrus_Slices.jpg', false, 4),
('PSA002', 'Cheesecake Sin Azucar', 47000, 'Cheesecake suave y cremoso sin azucar.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5b/Plain_New_York-style_cheesecake.JPG/960px-Plain_New_York-style_cheesecake.JPG', false, 4),
('PT001', 'Empanada de Manzana', 3000, 'Pasteleria rellena de manzanas especiadas.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Pastry-Turnover-Apple.jpg/960px-Pastry-Turnover-Apple.jpg', true, 5),
('PT002', 'Tarta de Santiago', 6000, 'Tarta de almendras, azucar y huevos.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ce/Tarta_de_Santiago-2009.jpg/960px-Tarta_de_Santiago-2009.jpg', false, 5),
('PG001', 'Brownie Sin Gluten', 4000, 'Brownie de chocolate sin gluten.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/a/af/Brownie_%281%29.jpg/960px-Brownie_%281%29.jpg', false, 6),
('PG002', 'Pan Sin Gluten', 3500, 'Pan suave y esponjoso sin gluten.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fc/Non_gluten_bread.jpg/960px-Non_gluten_bread.jpg', false, 6),
('PV001', 'Torta Vegana de Chocolate', 50000, 'Torta de chocolate sin productos de origen animal.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c6/Vegan_Chocolate_Cake.jpg/960px-Vegan_Chocolate_Cake.jpg', false, 7),
('PV002', 'Galletas Veganas de Avena', 4500, 'Galletas crujientes de avena sin productos de origen animal.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/8/82/Oatmeal_cookies_on_a_plate.jpg/960px-Oatmeal_cookies_on_a_plate.jpg', true, 7),
('TE001', 'Torta Especial de Cumpleanos', 55000, 'Torta personalizable para celebraciones.', 'https://upload.wikimedia.org/wikipedia/commons/a/a2/Birthday_cake_with_candles.jpg', false, 8),
('TE002', 'Torta Especial de Boda', 60000, 'Torta elegante disenada para bodas.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Wedding_cake_-_Kathmandu%2C_Nepal_on_2018.jpg/960px-Wedding_cake_-_Kathmandu%2C_Nepal_on_2018.jpg', false, 8);

