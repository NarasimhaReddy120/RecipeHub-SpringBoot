-- ─── Seed data ────────────────────────────────────────────────────────────────
-- Runs once after Hibernate creates the schema.
-- All tables are empty at this point (ddl-auto=create drops them first).
-- ChefTrevin (id=4) is the only admin.

INSERT INTO chef (id, username, email, password, is_admin) VALUES
(1, 'JoeCool',      'snoopy@null.com',           'redbarron',       false),
(2, 'CharlieBrown', 'goodgrief@peanuts.com',      'thegreatpumpkin', false),
(3, 'RevaBuddy',    'revature@revature.com',       'codelikeaboss',   false),
(4, 'ChefTrevin',   'trevin@revature.com',         'trevature',       true);

INSERT INTO recipe (id, name, instructions, chef_id) VALUES
(1, 'carrot soup',   'Put carrot in water.  Boil.  Maybe salt.',              1),
(2, 'potato soup',   'Put potato in water.  Boil.  Maybe salt.',              2),
(3, 'tomato soup',   'Put tomato in water.  Boil.  Maybe salt.',              2),
(4, 'lemon rice soup','Put lemon and rice in water.  Boil.  Maybe salt.',     4),
(5, 'stone soup',    'Put stone in water.  Boil.  Maybe salt.',               4);

INSERT INTO ingredient (id, name) VALUES
(1, 'carrot'),
(2, 'potato'),
(3, 'tomato'),
(4, 'lemon'),
(5, 'rice'),
(6, 'stone');

INSERT INTO recipe_ingredient (id, recipe_id, ingredient_id, vol, unit, is_metric) VALUES
(1, 1, 1, 1.00, 'cups',  false),
(2, 2, 2, 2.00, 'cups',  false),
(3, 3, 3, 2.00, 'cups',  false),
(4, 4, 4, 1.00, 'Tbs',   false),
(5, 4, 5, 2.00, 'cups',  false);
