package cookbook.backend;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the database schema and fills it with sample data on first start.
 *
 * <p>Every statement is idempotent ({@code IF NOT EXISTS} / {@code INSERT IGNORE}),
 * so running this on an existing database changes nothing.
 */
public class Database {

  private final Connection con = new Connect().connect();
  private final DataConnection dataCon = new DataConnection();

  /**
   * Creates the schema if it does not exist and selects it.
   */
  public void createSchema() {
    try (Statement stm = con.createStatement()) {
      stm.executeUpdate("CREATE DATABASE IF NOT EXISTS " + Connect.SCHEMA);
      con.setCatalog(Connect.SCHEMA);
    } catch (SQLException e) {
      throw new IllegalStateException("Could not create the database schema", e);
    }
  }

  /**
   * Creates all tables that do not exist yet.
   */
  public void populateSchema() {
    this.createSchema();

    String[] tables = {

      "CREATE TABLE IF NOT EXISTS users (" 
        + "username VARCHAR(10) NOT NULL," 
        + "fname VARCHAR(15) NOT NULL,"
        + "lname VARCHAR(15) NOT NULL," 
        + "password TEXT(1000) NOT NULL," 
        + "isadmin TINYINT(1) NOT NULL," 
        + "PRIMARY KEY(username)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS recipe (" 
        + "name VARCHAR(100) NOT NULL," 
        + "recipe_id INT AUTO_INCREMENT," 
        + "short_desc TEXT(300) NULL," 
        + "cook_time INT NOT NULL," 
        + "PRIMARY KEY(recipe_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS daily_special(" 
        + "day DATE NOT NULL, "  
        + "recipe_id INT NOT NULL, " 
        + "FOREIGN KEY (recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE, "
        + "PRIMARY KEY(day)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS rating (" 
        + "rate INT(5) NOT NULL," 
        + "username VARCHAR(10) NOT NULL," 
        + "recipe_id INT NOT NULL," 
        + "FOREIGN KEY(username) REFERENCES users(username)  ON DELETE CASCADE," 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "UNIQUE(username, recipe_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS recipe_img (" 
        + "path VARCHAR(255) NOT NULL," 
        + "recipe_id INT NOT NULL," 
        + "UNIQUE (path, recipe_id), " 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE" 
        + ");",

      "CREATE TABLE IF NOT EXISTS recipes_sent (" 
        + "messageID INT AUTO_INCREMENT, " 
        + "sender VARCHAR(10) NOT NULL, " 
        + "recipient VARCHAR(10) NOT NULL, " 
        + "message TEXT(300), " 
        + "recipe_id INT NOT NULL, " 
        + "seen VARCHAR(1) NOT NULL," 
        + "datetime_sent DATETIME NOT NULL, " 
        + "PRIMARY KEY (messageID), " 
        + "FOREIGN KEY(sender) REFERENCES users(username) ON DELETE CASCADE, " 
        + "FOREIGN KEY(recipient) REFERENCES users(username) ON DELETE CASCADE, " 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE, " 
        + "UNIQUE(sender, recipient, recipe_id, message(300))" 
        + ");",

      "CREATE TABLE IF NOT EXISTS recipe_desc (" 
        + "recipe_id INT NOT NULL," 
        + "recipe_desc TEXT(1000)," 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "UNIQUE(recipe_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS tags (" 
        + "tag_id INT AUTO_INCREMENT," 
        + "tag_name VARCHAR(50) NOT NULL," 
        + "PRIMARY KEY(tag_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS recipe_tags ("
        + "recipe_id INT NOT NULL," 
        + "tag_id INT NOT NULL," 
        + "PRIMARY KEY (recipe_id, tag_id)," 
        + "FOREIGN KEY (recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "FOREIGN KEY (tag_id) REFERENCES tags(tag_id) ON DELETE CASCADE" 
        + ");",

      "CREATE TABLE IF NOT EXISTS ingredient (" 
        + "ingr_id INT AUTO_INCREMENT," 
        + "ingrd_name VARCHAR(50) NOT NULL," 
        + "PRIMARY KEY(ingr_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS measurement (" 
        + "msr_id INT AUTO_INCREMENT," 
        + "msr_name VARCHAR(50) NOT NULL," 
        + "PRIMARY KEY(msr_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS recipe_ingredients(" 
        + "ingr_id INT NOT NULL," 
        + "amount FLOAT NOT NULL," 
        + "measure_id INT NOT NULL," 
        + "recipe_id INT NOT NULL," 
        + "UNIQUE(ingr_id, recipe_id)," 
        + "FOREIGN KEY(ingr_id) REFERENCES ingredient(ingr_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(measure_id) REFERENCES measurement(msr_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE" 
        + ");",

      "CREATE TABLE IF NOT EXISTS user_favs(" 
        + "username VARCHAR(10) NOT NULL," 
        + "recipe_id INT NOT NULL," 
        + "UNIQUE(username, recipe_id)," 
        + "FOREIGN KEY(username) REFERENCES users(username) ON DELETE CASCADE," 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE" 
        + ");",

      "CREATE TABLE IF NOT EXISTS comments(" 
        + "comment_id INT NOT NULL AUTO_INCREMENT," 
        + "commenter_uname VARCHAR(10) NOT NULL," 
        + "recipe_id INT NOT NULL," 
        + "comment_contents TEXT(1500) NOT NULL," 
        + "FOREIGN KEY(commenter_uname) REFERENCES users(username) ON DELETE CASCADE," 
        + "FOREIGN KEY(recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "PRIMARY KEY (comment_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS weekly_dinner (" 
        + "dinner_id INT AUTO_INCREMENT," 
        + "week_num INT(52)," 
        + "day_num INT(7)," 
        + "username VARCHAR(10) NOT NULL," 
        + "UNIQUE(dinner_id, week_num, day_num, username), " 
        + "FOREIGN KEY(username) REFERENCES users(username) ON DELETE CASCADE," 
        + "PRIMARY KEY(dinner_id)" 
        + ");",

      "CREATE TABLE IF NOT EXISTS dinner (" 
        + "name VARCHAR(100)," 
        + "dinner_id INT AUTO_INCREMENT," 
        + "starter_id INT NOT NULL," 
        + "main_id INT NOT NULL,"
        + "dessert_id INT NOT NULL," 
        + "FOREIGN KEY(starter_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(main_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(dessert_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(dinner_id) REFERENCES weekly_dinner(dinner_id) ON DELETE CASCADE" 
        + ");",

      "CREATE TABLE IF NOT EXISTS shopping_list (" 
        + "shopping_id INT AUTO_INCREMENT," 
        + "username VARCHAR(10) NOT NULL," 
        + "ingr_id INT NOT NULL," 
        + "amount FLOAT NOT NULL," 
        + "measure_id INT NOT NULL," 
        + "dinner_id INT NOT NULL, " 
        + "FOREIGN KEY(username) REFERENCES users(username) ON DELETE CASCADE," 
        + "FOREIGN KEY(ingr_id) REFERENCES ingredient(ingr_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(measure_id) REFERENCES measurement(msr_id) ON DELETE CASCADE," 
        + "FOREIGN KEY(dinner_id) REFERENCES weekly_dinner(dinner_id) ON DELETE CASCADE," 
        + "PRIMARY KEY (shopping_id)" 
        + ");",
    };

    for (String query : tables) {
      try (Statement stm = this.con.createStatement()) {
        stm.executeUpdate(query);
      } catch (SQLException e) {
        throw new IllegalStateException("Could not create a table with:\n" + query, e);
      }
    }
  }

  /**
   * Creates the schema and tables and inserts the sample users, recipes and ratings.
   */
  public void populateTables() {
    this.populateSchema();

    // username, first name, last name, password, is admin
    String[][] users = {
        {"jackson1", "Jack", "Jones", "password1", "0"},
        {"johnny1995", "John", "Doe", "password2", "0"},
        {"jane35", "Jane", "Wales", "password3", "1"},
        {"Tarrent50", "Julia", "Tarrent", "password4", "0"},
    };

    User userMethods = new User();
    for (String[] user : users) {
      // Hashing is deliberately slow, so only hash for users that are actually missing.
      if (userMethods.checkUsername(user[0])) {
        String query = "INSERT IGNORE INTO users(username, fname, lname, password, isadmin)"
            + " VALUES (?, ?, ?, ?, ?)";
        dataCon.executeUpdate(query, user[0], user[1], user[2],
            PasswordHasher.hash(user[3]), user[4]);
      }
    }

    // id, cooking time in minutes, name, short description
    String[][] recipes = {
        {"1", "25", "Smoky tomato and charred corn soup",
            "A warming tomato soup with a chipotle kick, topped with charred sweetcorn, "
          + "feta and a spoonful of yoghurt. Freezes well."},

        {"2", "20", "Warm herby cucumbers with lemon",
            "Cucumber ribbons warmed through with mint, then finished with dill, parsley "
          + "and lemon. A quick side dish for summer."},

        {"3", "30", "Pesto eggs on toast",
            "Eggs fried in a light homemade pesto and served on toast with tomatoes "
          + "and wilted spinach."},

        {"4", "10", "Breakfast egg wraps",
            "Thin omelette wraps rolled around mushrooms and tomatoes. High in protein "
          + "and ready in ten minutes."},

        {"5", "10", "Breakfast naans",
            "Warm naan breads spread with cream cheese and chutney, topped with a fried "
          + "egg and avocado."},

        {"6", "15", "Pancake platter",
            "Fluffy wholemeal pancakes served on a sharing platter with sweet and "
          + "savoury toppings."},

        {"7", "15", "Turkish-style breakfast eggs",
            "Eggs baked in a spiced onion, pepper and tomato sauce, served with "
          + "yoghurt, dill and bread for dipping."},

        {"8", "20", "Rice pudding",
            "A creamy stovetop rice pudding flavoured with nutmeg and bay. Serve it warm "
          + "with jam or fruit."},
    };

    for (String[] recipe : recipes) {
      String query = "INSERT IGNORE INTO recipe(recipe_id, cook_time, name, short_desc)"
            + " VALUES(?, ?, ?, ?)";
      dataCon.executeUpdate(query, recipe[0], recipe[1], recipe[2], recipe[3]);
    }

    // recipe id, bundled image
    String[][] recipeImg = {
        {"1", "images/recipes/tomato-corn-soup.png"},
        {"2", "images/recipes/herby-cucumbers.png"},
        {"3", "images/recipes/pesto-eggs.png"},
        {"4", "images/recipes/egg-wraps.png"},
        {"5", "images/recipes/breakfast-naans.png"},
        {"6", "images/recipes/pancake-platter.png"},
        {"7", "images/recipes/turkish-eggs.png"},
        {"8", "images/recipes/rice-pudding.png"},
    };

    for (String[] images : recipeImg) {
      // The table has no unique key on recipe_id, so check before inserting.
      String query = "INSERT INTO recipe_img(path, recipe_id) "
          + "SELECT ?, ? FROM DUAL "
          + "WHERE NOT EXISTS (SELECT 1 FROM recipe_img WHERE recipe_id = ?)";
      dataCon.executeUpdate(query, images[1], images[0], images[0]);
    }

    // recipe id, instructions
    String[][] recipeDesc = {
        {"1", "Soften the chopped onion in the oil over a medium heat for about 10 minutes. "
          + "Add the garlic and ground coriander and cook for another minute.\n"
          + "Stir in the tomatoes, stock and chilli paste. Bring to a simmer, cover and "
          + "cook gently for 20 minutes.\n"
          + "Meanwhile boil the corn cobs for 4 minutes, drain and cut off the kernels. "
          + "Fry the kernels in a hot dry pan until they are charred in places.\n"
          + "Ladle the soup into bowls and top with the feta, yoghurt and charred corn."},

        {"2", "Use a peeler to cut the cucumbers into long ribbons.\n"
          + "Warm the oil in a wide pan, add the chopped mint and cook for a minute. "
          + "Add the cucumber and toss for 2 to 3 minutes, just until warmed through.\n"
          + "Take the pan off the heat, stir in the dill and parsley and squeeze over "
          + "the lemon juice. Serve straight away."},

        {"3", "For the pesto, blend the basil, pine nuts, garlic, oil and a splash of "
          + "water until smooth, then stir in the parmesan.\n"
          + "Toast the bread. Warm the pesto in a frying pan for half a minute, then "
          + "crack the eggs into one side of the pan and add the tomatoes to the other. "
          + "Fry until the eggs are done to your liking.\n"
          + "Lift the eggs onto the toast. Add the spinach to the pan, turn up the heat "
          + "and cook until wilted. Spoon the vegetables next to the eggs."},

        {"4", "Slice the mushrooms and fry them in a little oil with the lid on for "
          + "6 to 8 minutes. Add the tomatoes and cook for another 2 minutes.\n"
          + "Beat the eggs with the parsley and oats. Pour a quarter of the mixture "
          + "into a hot, lightly oiled pan and cook it like a thin pancake, about a "
          + "minute per side.\n"
          + "Spread the wrap with a little mustard, spoon some filling down the middle "
          + "and roll it up. Repeat with the rest of the egg mixture."},

        {"5", "Fry the eggs in the oil while the naan breads warm through in the oven "
          + "or a dry pan.\n"
          + "Spread the naans with cream cheese and drizzle over the chutney.\n"
          + "Top each naan with a fried egg and sliced avocado, squeeze over the lime "
          + "juice and season."},

        {"6", "Whisk the flour with the egg yolks and half of the milk until smooth, "
          + "then whisk in the remaining milk. Beat the egg whites to soft peaks and "
          + "fold them into the batter.\n"
          + "Cook spoonfuls of batter in a lightly oiled pan over a medium heat, 2 to 3 "
          + "minutes per side, until golden.\n"
          + "Arrange the pancakes on a platter. Top half of them with salmon, soft "
          + "cheese, cucumber and lemon, and the other half with yoghurt, banana "
          + "and berries."},

        {"7", "Fry the sliced onion, pepper and chilli in a little oil until soft. "
          + "Stir in the tomatoes, season and simmer for about 10 minutes.\n"
          + "Make four dips in the sauce and crack an egg into each one. Cover and cook "
          + "gently until the whites are set.\n"
          + "Stir the milk into the yoghurt and drizzle it over the top. Scatter with "
          + "dill and serve with the bread."},

        {"8", "Put the rice, milk, sugar, bay and a grating of nutmeg into a heavy pan "
          + "and bring to a gentle simmer.\n"
          + "Cook over a low heat for about 20 minutes, stirring often, until the rice "
          + "is tender and the pudding is creamy.\n"
          + "Stir in the butter, remove the bay and serve warm."},
    };

    for (String[] desc : recipeDesc) {
      String query = "INSERT IGNORE INTO recipe_desc(recipe_id, recipe_desc) VALUES(?, ?)";
      dataCon.executeUpdate(query, desc[0], desc[1]);
    }

    // id, name
    String[][] tags = {
        {"1", "gluten_free"},
        {"2", "low_carb"},
        {"3", "dairy_free"},
        {"4", "vegetarian"},
        {"5", "vegan"},
        {"6", "paleo"},
        {"7", "keto"},
        {"8", "meal_prep"},
        {"9", "quick_and_easy"},
        {"10", "comfort_food"},
        {"11", "healthy"},
        {"12", "dessert"},
        {"13", "breakfast"},
        {"14", "lunch"},
        {"15", "dinner"},
        {"16", "appetizer"},
        {"17", "snack"},
        {"18", "holiday"},
        {"19", "BBQ"},
        {"20", "grilling"},
        {"21", "soup"},
        {"22", "salad"},
        {"23", "sandwich"},
        {"24", "pasta"},
        {"25", "pizza"},
        {"26", "seafood"},
        {"27", "chicken"},
        {"28", "beef"},
        {"29", "pork"},
        {"30", "vegetables"},
        {"31", "fruit"},
        {"32", "eggs"},
        {"33", "cheese"},
        {"34", "chocolate"},
        {"35", "coffee"},
        {"36", "tea"},
        {"37", "smoothie"},
        {"38", "juice"}
    };

    for (String[] tag : tags) {
      String query = "INSERT IGNORE INTO tags(tag_id, tag_name) VALUES(?, ?)";
      dataCon.executeUpdate(query, tag[0], tag[1]);
    }

    // recipe id, tag id
    String[][] recipeTags = {
        {"1", "21"}, {"1", "4"}, {"1", "10"},
        {"2", "5"}, {"2", "9"}, {"2", "30"},
        {"3", "13"}, {"3", "4"}, {"3", "32"},
        {"4", "13"}, {"4", "11"}, {"4", "32"},
        {"5", "13"}, {"5", "9"}, {"5", "32"},
        {"6", "13"}, {"6", "31"}, {"6", "26"},
        {"7", "13"}, {"7", "4"}, {"7", "32"},
        {"8", "12"}, {"8", "10"}, {"8", "4"},
    };

    for (String[] tag : recipeTags) {
      String query = "INSERT IGNORE INTO recipe_tags(recipe_id, tag_id) VALUES(?, ?)";
      dataCon.executeUpdate(query, tag[0], tag[1]);
    }

    // id, unit
    String[][] msrts = {
        {"1", "g"},
        {"2", "kg"},
        {"3", "ml"},
        {"4", "cl"},
        {"5", "dl"},
        {"6", "l"},
        {"7", "tsp"},
        {"8", "tbsp"},
        {"9", "whole"},
        {"10", "slice(s)"}
    };

    for (String[] msr : msrts) {
      String query = "INSERT IGNORE INTO measurement(msr_id, msr_name) VALUES(?, ?)";
      dataCon.executeUpdate(query, msr[0], msr[1]);
    }

    // id, name
    String[][] ingts = {
        {"1", "chickpeas"},
        {"2", "curry_powder"},
        {"3", "potatoes"},
        {"4", "salmon"},
        {"5", "mixed_salad_leaves"},
        {"6", "cucumber"},
        {"7", "tomatoes"},
        {"8", "corn_cobs"},
        {"9", "smoked_paprika"},
        {"10", "chipotle_paste"},
        {"11", "chives"},
        {"12", "dill"},
        {"13", "parsley"},
        {"14", "eggs"},
        {"15", "pesto"},
        {"16", "wholemeal_bread"},
        {"17", "mushrooms"},
        {"18", "naan_bread"},
        {"19", "cream_cheese"},
        {"20", "chutney"},
        {"21", "avocado"},
        {"22", "pancake_mix"},
        {"23", "rice"},
        {"24", "milk"},
        {"25", "cinnamon_stick"},
        {"26", "vanilla_pod"},
        {"27", "sugar"},
        {"28", "bay_leaves"},
        {"29", "nutmeg"},
        {"30", "cloves"},
        {"31", "ginger"},
        {"32", "garlic"},
        {"33", "black_pepper"},
        {"34", "salt"},
        {"35", "olive_oil"},
        {"36", "butter"},
        {"37", "honey"},
        {"38", "soy_sauce"},
        {"39", "lemon_juice"},
        {"40", "lime_juice"},
        {"41", "red_pepper"},
        {"42", "cumin_seeds"},
        {"43", "coriander_seeds"},
        {"44", "mustard_seeds"},
        {"45", "fennel_seeds"},
        {"46", "paprika"},
        {"47", "onion"},
        {"48", "red_chili"},
        {"49", "cherry_tomato"},
        {"50", "sourdough_bread"},
        {"51", "skimmed_milk"},
        {"52", "natural_yoghurt"},
        {"53", "red_onion"},
        {"54", "flour"},
        {"55", "low-fat_soft_cheese"},
        {"56", "lemon"},
        {"57", "banana"},
        {"58", "mixed_berries"},
        {"59", "mango_chutney"},
        {"60", "rapeseed_oil"},
        {"61", "porridge_oats"},
        {"62", "mustard_powder"},
        {"63", "rye_sourdough"},
        {"64", "baby_spinach"},
        {"65", "basil"},
        {"66", "pine_nuts"},
        {"67", "parmesan"},
        {"68", "chopped_mint"},
        {"69", "ground_coriander"},
        {"70", "vegetable_stock"},
        {"71", "chilli_paste"},
        {"72", "feta_cheese"},
        {"73", "fat-free_greek_yoghurt"},
    };

    for (String[] ingredient : ingts) {
      String query = "INSERT IGNORE INTO ingredient(ingr_id, ingrd_name) VALUES(?, ?)";
      dataCon.executeUpdate(query, ingredient[0], ingredient[1]);
    }

    // ingredient id, amount, measurement id, recipe id
    String[][] recipeIngts = {
        {"23", "100",  "1", "8"},
        {"36", "1", "1", "8"},
        {"27", "50", "1", "8"},
        {"24", "700", "3", "8"},
        {"29", "0.14", "1", "8"},
        {"28", "0.2", "1", "8"},
        {"33", "13.3", "1", "7"},
        {"47", "340", "1", "7"},
        {"41", "160", "1", "7"},
        {"48", "25", "1", "7"},
        {"49", "4", "9", "7"},
        {"50", "1", "10", "7"},
        {"14", "4", "9", "7"},
        {"51", "16.6", "1", "7"},
        {"12", "30", "1", "7"},
        {"52", "61.3", "1", "7"},
        {"54", "100", "1", "6"},
        {"14", "2", "9", "6"},
        {"51", "150", "3", "6"},
        {"34", "1", "3", "6"},
        {"4", "100", "1", "6"},
        {"55", "85", "1", "6"},
        {"6", "75", "1", "6"},
        {"56", "32", "1", "6"},
        {"53", "1", "9", "6"},
        {"52", "240", "1", "6"},
        {"57", "1", "9", "6"},
        {"58", "160", "1", "6"},
        {"35", "21.25", "1", "5"},
        {"14", "2", "9", "5"},
        {"18", "2", "9", "5"},
        {"19", "60", "1", "5"},
        {"59", "38", "1", "5"},
        {"21", "1", "9", "5"},
        {"40", "14.35", "1", "5"},
        {"48", "1", "9", "5"},
        {"17", "500", "1", "4"},
        {"60", "54.4", "1", "4"},
        {"49", "320", "1", "4"},
        {"13", "400", "1", "4"},
        {"61", "40", "1", "4"},
        {"14", "10", "9", "4"},
        {"62", "25.6", "1", "4"},
        {"63", "3", "9", "3"},
        {"14", "2", "10", "3"},
        {"7", "170", "1", "3"},
        {"64", "160", "1", "3"},
        {"32", "1", "10", "3"},
        {"65", "10", "1", "3"},
        {"66", "8.72", "1", "3"},
        {"60", "14", "1", "3"},
        {"67", "14.7", "1", "3"},
        {"35", "26.6", "1", "2"},
        {"68", "10", "1", "2"},
        {"6", "2", "9", "2"},
        {"12", "3", "1", "2"},
        {"13", "8", "1", "2"},
        {"39", "21.5", "1", "2"},
        {"60", "13.6", "1", "1"},
        {"47", "1", "9", "1"},
        {"32", "2", "10", "1"},
        {"69", "10", "1", "1"},
        {"7", "400", "1", "1"},
        {"70", "600", "3", "1"},
        {"71", "20", "1", "1"},
        {"8", "2", "9", "1"},
        {"72", "50", "1", "1"},
        {"73", "72", "1", "1"},
    };

    for (String[] recin : recipeIngts) {
      String query = "INSERT IGNORE INTO recipe_ingredients(ingr_id, amount, measure_id, recipe_id)"
          + " VALUES(?, ?, ?, ?)";
      dataCon.executeUpdate(query, recin[0], recin[1], recin[2], recin[3]);
    }

    // recipe id, username
    String[][] favs = {
        {"1", "jackson1"},
        {"2", "jackson1"},
        {"3", "jackson1"},
        {"7", "jackson1"},
        {"2", "jane35"},
        {"1", "jane35"},
        {"4", "jane35"},
        {"8", "Tarrent50"},
        {"7", "johnny1995"},
        {"6", "johnny1995"},
        {"5", "Tarrent50"},
        {"3", "Tarrent50"}
    };

    for (String[] fav : favs) {
      String query = "INSERT IGNORE INTO user_favs(recipe_id, username) VALUES(?, ?)";
      dataCon.executeUpdate(query, fav[0], fav[1]);
    }

    // id, username, recipe id, comment
    String[][] comments = {
        {"1", "jackson1", "1", "Made this on a rainy evening, exactly what I needed."},
        {"2", "jane35", "3", "The homemade pesto makes all the difference."},
        {"3", "Tarrent50", "3", "Works with kale instead of spinach too."},
        {"4", "jane35", "2", "I did not expect warm cucumber to be this good."},
        {"5", "johnny1995", "4", "Quick and filling. I added some cheese."},
        {"6", "jackson1", "5", "My new weekend breakfast."},
        {"7", "Tarrent50", "6", "Great for brunch with friends."},
        {"8", "jane35", "6", "The kids went for the sweet side, obviously."},
        {"9", "jackson1", "3", "Ten minutes well spent."},
        {"10", "johnny1995", "7", "Do not skip the yoghurt on top."},
        {"11", "Tarrent50", "8", "Creamy and comforting. Lovely with raspberry jam."},
        {"12", "jackson1", "8", "Just like the one I grew up with."},
    };

    for (String[] comment : comments) {
      String query = "INSERT IGNORE INTO comments"
          + "(comment_id, commenter_uname, recipe_id, comment_contents) "
          + "VALUES(?, ?, ?, ?)";
      dataCon.executeUpdate(query, comment[0], comment[1], comment[2], comment[3]);
    }

    // recipe id, stars, username
    String[][] rating = {
        {"1", "5", "jane35"},
        {"1", "3", "jackson1"},
        {"1", "2", "johnny1995"},
        {"1", "5", "Tarrent50"},
        {"2", "1", "jane35"},
        {"2", "2", "jackson1"},
        {"2", "4", "johnny1995"},
        {"2", "4", "Tarrent50"},
        {"3", "1", "jane35"},
        {"3", "1", "jackson1"},
        {"3", "2", "johnny1995"},
        {"3", "4", "Tarrent50"},
        {"4", "2", "jane35"},
        {"4", "1", "jackson1"},
        {"4", "4", "johnny1995"},
        {"4", "5", "Tarrent50"},
        {"5", "5", "jane35"},
        {"5", "5", "jackson1"},
        {"5", "4", "johnny1995"},
        {"5", "5", "Tarrent50"},
        {"6", "4", "jane35"},
        {"6", "2", "jackson1"},
        {"6", "2", "johnny1995"},
        {"6", "2", "Tarrent50"},
        {"7", "5", "jane35"},
        {"7", "5", "jackson1"},
        {"7", "5", "johnny1995"},
        {"7", "5", "Tarrent50"},
        {"8", "2", "jane35"},
        {"8", "5", "jackson1"},
        {"8", "2", "johnny1995"},
        {"8", "3", "Tarrent50"},
    };

    for (String[] rate : rating) {
      String query = "INSERT IGNORE INTO rating"
          + "(recipe_id, rate, username) "
          + "VALUES(?, ?, ?)";
      dataCon.executeUpdate(query, rate[0], rate[1], rate[2]);
    }
  }
}
