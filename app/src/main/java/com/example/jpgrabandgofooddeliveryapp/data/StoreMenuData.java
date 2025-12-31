package com.example.jpgrabandgofooddeliveryapp.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides sample menu data for all stores.
 * Each store has unique food items with different prices and descriptions.
 */
public class StoreMenuData {

    private static final Map<String, List<MenuItem>> storeMenus = new HashMap<>();

    static {
        initializeMenus();
    }

    private static void initializeMenus() {
        // =============================================
        // ALING NENA STORE - Filipino Home Cooking
        // =============================================
        List<MenuItem> alingNenaMenu = new ArrayList<>();
        alingNenaMenu.add(new MenuItem("an_001", "aling_nena_store", "Chicken Adobo", 
            "Classic Filipino chicken braised in vinegar, soy sauce, garlic, and bay leaves. Served with steamed rice.", 
            65.00, "stores/aling_nena/foods/chicken_adobo.jpg"));
        alingNenaMenu.add(new MenuItem("an_002", "aling_nena_store", "Pork Sinigang", 
            "Sour tamarind soup with tender pork, kangkong, tomatoes, and vegetables.", 
            75.00, "stores/aling_nena/foods/pork_sinigang.jpg"));
        alingNenaMenu.add(new MenuItem("an_003", "aling_nena_store", "Beef Caldereta", 
            "Rich tomato-based beef stew with potatoes, carrots, bell peppers, and olives.", 
            95.00, "stores/aling_nena/foods/beef_caldereta.jpg"));
        alingNenaMenu.add(new MenuItem("an_004", "aling_nena_store", "Adobong Kangkong", 
            "Water spinach cooked in adobo style with garlic and soy sauce.", 
            40.00, "stores/aling_nena/foods/adobong_kangkong.jpg"));
        alingNenaMenu.add(new MenuItem("an_005", "aling_nena_store", "Plain Rice", 
            "Freshly steamed white rice.", 
            15.00, "stores/aling_nena/foods/plain_rice.jpg"));
        alingNenaMenu.add(new MenuItem("an_006", "aling_nena_store", "Fried Rice", 
            "Garlic fried rice with egg bits.", 
            20.00, "stores/aling_nena/foods/fried_rice.jpg"));
        // Beverages
        alingNenaMenu.add(new MenuItem("an_007", "aling_nena_store", "Iced Tea", 
            "Refreshing house-blend iced tea.", 
            20.00, "stores/aling_nena/foods/iced_tea.jpg"));
        alingNenaMenu.add(new MenuItem("an_008", "aling_nena_store", "Calamansi Juice", 
            "Fresh squeezed calamansi with honey.", 
            25.00, "stores/aling_nena/foods/calamansi_juice.jpg"));
        alingNenaMenu.add(new MenuItem("an_009", "aling_nena_store", "Bottled Water", 
            "500ml purified drinking water.", 
            15.00, "stores/aling_nena/foods/bottled_water.jpg"));
        alingNenaMenu.add(new MenuItem("an_010", "aling_nena_store", "Buko Pandan Shake", 
            "Creamy coconut and pandan shake.", 
            35.00, "stores/aling_nena/foods/buko_pandan_shake.jpg"));
        alingNenaMenu.add(new MenuItem("an_011", "aling_nena_store", "Mango Shake", 
            "Fresh Philippine mango shake.", 
            40.00, "stores/aling_nena/foods/mango_shake.jpg"));
        // Snacks
        alingNenaMenu.add(new MenuItem("an_012", "aling_nena_store", "Lumpiang Shanghai (6 pcs)", 
            "Crispy fried spring rolls with sweet chili sauce.", 
            45.00, "stores/aling_nena/foods/lumpiang_shanghai.jpg"));
        // Desserts
        alingNenaMenu.add(new MenuItem("an_013", "aling_nena_store", "Leche Flan", 
            "Creamy caramel custard dessert.", 
            35.00, "stores/aling_nena/foods/leche_flan.jpg"));
        alingNenaMenu.add(new MenuItem("an_014", "aling_nena_store", "Turon (2 pcs)", 
            "Caramelized banana spring rolls.", 
            25.00, "stores/aling_nena/foods/turon.jpg"));
        alingNenaMenu.add(new MenuItem("an_015", "aling_nena_store", "Halo-Halo", 
            "Classic shaved ice dessert with mixed sweets.", 
            55.00, "stores/aling_nena/foods/halo_halo.jpg"));
        alingNenaMenu.add(new MenuItem("an_016", "aling_nena_store", "Biko", 
            "Sweet sticky rice cake with coconut.", 
            25.00, "stores/aling_nena/foods/biko.jpg"));
        // More Rice Meals
        alingNenaMenu.add(new MenuItem("an_017", "aling_nena_store", "Chicken Rice Bowl", 
            "Grilled chicken strips over steamed rice.", 
            55.00, "stores/aling_nena/foods/chicken_rice_bowl.jpg"));
        // More Viands
        alingNenaMenu.add(new MenuItem("an_018", "aling_nena_store", "Lechon Kawali", 
            "Crispy deep-fried pork belly.", 
            85.00, "stores/aling_nena/foods/lechon_kawali.jpg"));
        alingNenaMenu.add(new MenuItem("an_019", "aling_nena_store", "Pork Menudo", 
            "Pork stew with liver, potatoes, and tomato sauce.", 
            70.00, "stores/aling_nena/foods/pork_menudo.jpg"));
        alingNenaMenu.add(new MenuItem("an_020", "aling_nena_store", "Chicken Tinola", 
            "Ginger chicken soup with green papaya.", 
            65.00, "stores/aling_nena/foods/chicken_tinola.jpg"));
        // Soups
        alingNenaMenu.add(new MenuItem("an_021", "aling_nena_store", "Bulalo", 
            "Beef shank soup with bone marrow.", 
            120.00, "stores/aling_nena/foods/bulalo.jpg"));
        alingNenaMenu.add(new MenuItem("an_022", "aling_nena_store", "Miso Soup", 
            "Japanese-style miso with tofu.", 
            30.00, "stores/aling_nena/foods/miso_soup.jpg"));
        // Rice Meals
        alingNenaMenu.add(new MenuItem("an_023", "aling_nena_store", "Pastil", 
            "Davao-style rice wrapped in banana leaf with savory shredded chicken. A popular Mindanao street food.", 
            35.00, "stores/aling_nena/foods/pastil.jpg"));
        storeMenus.put("aling_nena_store", alingNenaMenu);

        // =============================================
        // MANANG'S KITCHEN - Traditional Filipino Dishes
        // =============================================
        List<MenuItem> manangsMenu = new ArrayList<>();
        // Main Dishes
        manangsMenu.add(new MenuItem("mk_001", "manangs_kitchen", "Kare-Kare", 
            "Rich peanut-based stew with oxtail, tripe, and vegetables. Served with bagoong.", 
            120.00, "stores/manangs_kitchen/foods/kare_kare.jpg"));
        manangsMenu.add(new MenuItem("mk_002", "manangs_kitchen", "Beef Mechado", 
            "Tender beef braised in tomato sauce with potatoes and soy sauce.", 
            95.00, "stores/manangs_kitchen/foods/beef_mechado.jpg"));
        manangsMenu.add(new MenuItem("mk_003", "manangs_kitchen", "Pork Humba", 
            "Sweet braised pork belly with black beans. Visayan specialty.", 
            85.00, "stores/manangs_kitchen/foods/pork_humba.jpg"));
        manangsMenu.add(new MenuItem("mk_004", "manangs_kitchen", "Monggo with Pork", 
            "Hearty mung bean soup with pork, spinach, and bitter melon leaves.", 
            65.00, "stores/manangs_kitchen/foods/monggo_with_pork.jpg"));
        manangsMenu.add(new MenuItem("mk_005", "manangs_kitchen", "Sinigang Rice Meal", 
            "Sour tamarind pork soup served with steamed rice. Hearty and comforting.", 
            90.00, "stores/manangs_kitchen/foods/sinigang_rice.jpg"));
        // Soup
        manangsMenu.add(new MenuItem("mk_006", "manangs_kitchen", "Molo Soup", 
            "Wonton dumpling soup with pork filling. Light and savory.", 
            55.00, "stores/manangs_kitchen/foods/molo_soup.jpg"));
        // Rice
        manangsMenu.add(new MenuItem("mk_007", "manangs_kitchen", "Java Rice", 
            "Fragrant rice cooked with turmeric and aromatics. Colorful and flavorful.", 
            25.00, "stores/manangs_kitchen/foods/java_rice.jpg"));
        manangsMenu.add(new MenuItem("mk_008", "manangs_kitchen", "Brown Rice", 
            "Healthy whole grain rice. Nutritious alternative.", 
            25.00, "stores/manangs_kitchen/foods/brown_rice.jpg"));
        // Snacks
        manangsMenu.add(new MenuItem("mk_009", "manangs_kitchen", "Empanada", 
            "Crispy meat-filled pastry with flaky golden crust.", 
            40.00, "stores/manangs_kitchen/foods/empanada.jpg"));
        manangsMenu.add(new MenuItem("mk_010", "manangs_kitchen", "Banana Cue (3 pcs)", 
            "Deep-fried caramelized saba bananas with brown sugar glaze.", 
            30.00, "stores/manangs_kitchen/foods/banana_cue.jpg"));
        manangsMenu.add(new MenuItem("mk_011", "manangs_kitchen", "Puto (4 pcs)", 
            "Soft and fluffy steamed rice cakes. Traditional Filipino kakanin.", 
            25.00, "stores/manangs_kitchen/foods/puto.jpg"));
        // Desserts
        manangsMenu.add(new MenuItem("mk_012", "manangs_kitchen", "Halo-Halo", 
            "Iconic Filipino shaved ice dessert with mixed sweets, fruits, and ube ice cream.", 
            55.00, "stores/manangs_kitchen/foods/halo_halo.jpg"));
        manangsMenu.add(new MenuItem("mk_013", "manangs_kitchen", "Biko", 
            "Sweet sticky rice cake with latik (coconut curds). Filipino delicacy.", 
            35.00, "stores/manangs_kitchen/foods/biko.jpg"));
        manangsMenu.add(new MenuItem("mk_014", "manangs_kitchen", "Sapin-Sapin", 
            "Layered glutinous rice dessert in vibrant colors. Sweet and chewy.", 
            40.00, "stores/manangs_kitchen/foods/sapin_sapin.jpg"));
        manangsMenu.add(new MenuItem("mk_015", "manangs_kitchen", "Mais con Yelo", 
            "Sweet corn with shaved ice and milk. Refreshing classic.", 
            40.00, "stores/manangs_kitchen/foods/mais_con_yelo.jpg"));
        // Beverages
        manangsMenu.add(new MenuItem("mk_016", "manangs_kitchen", "Buko Juice", 
            "Fresh young coconut water with coconut meat. Naturally sweet.", 
            35.00, "stores/manangs_kitchen/foods/buko_juice.jpg"));
        manangsMenu.add(new MenuItem("mk_017", "manangs_kitchen", "Avocado Shake", 
            "Creamy avocado smoothie. Rich and refreshing.", 
            50.00, "stores/manangs_kitchen/foods/avocado_shake.jpg"));
        manangsMenu.add(new MenuItem("mk_018", "manangs_kitchen", "Melon Juice", 
            "Fresh cantaloupe juice. Sweet and cooling.", 
            40.00, "stores/manangs_kitchen/foods/melon_juice.jpg"));
        storeMenus.put("manangs_kitchen", manangsMenu);

        // =============================================
        // LOLA'S EATERY - Coffee & Cakes
        // =============================================
        List<MenuItem> lolasMenu = new ArrayList<>();
        // Coffee
        lolasMenu.add(new MenuItem("le_001", "lolas_eatery", "Brewed Coffee", 
            "Freshly brewed local coffee. Hot and aromatic.", 
            35.00, "stores/lolas_eatery/foods/brewed_coffee.jpg"));
        lolasMenu.add(new MenuItem("le_002", "lolas_eatery", "Iced Coffee", 
            "Cold brewed coffee over ice. Refreshing pick-me-up.", 
            45.00, "stores/lolas_eatery/foods/iced_coffee.jpg"));
        // Cakes
        lolasMenu.add(new MenuItem("le_003", "lolas_eatery", "Chocolate Cake", 
            "Rich and moist chocolate cake with chocolate frosting. Decadent treat.", 
            85.00, "stores/lolas_eatery/foods/chocolate_cake.jpg"));
        lolasMenu.add(new MenuItem("le_004", "lolas_eatery", "Ube Cake", 
            "Purple yam flavored cake. Distinctly Filipino and delicious.", 
            85.00, "stores/lolas_eatery/foods/ube_cake.jpg"));
        lolasMenu.add(new MenuItem("le_005", "lolas_eatery", "Cupcake", 
            "Assorted flavored cupcakes with colorful frosting. Perfect snack.", 
            45.00, "stores/lolas_eatery/foods/cupcake.jpg"));
        storeMenus.put("lolas_eatery", lolasMenu);

        // =============================================
        // TITO'S GRILL - Fast Food & Quick Bites
        // =============================================
        List<MenuItem> titosMenu = new ArrayList<>();
        // Rice Meals
        titosMenu.add(new MenuItem("tg_001", "titos_grill", "Chicken Joy Meal", 
            "Crispy fried chicken with rice and gravy. Student favorite!", 
            89.00, "stores/titos_grill/foods/chicken_joy_meal.jpg"));
        titosMenu.add(new MenuItem("tg_002", "titos_grill", "Burger Steak Meal", 
            "Juicy beef patties in savory mushroom gravy with rice.", 
            79.00, "stores/titos_grill/foods/burger_steak_meal.jpg"));
        titosMenu.add(new MenuItem("tg_003", "titos_grill", "Palabok", 
            "Rice noodles in rich shrimp sauce with egg, chicharon, and tinapa flakes.", 
            69.00, "stores/titos_grill/foods/palabok.jpg"));
        titosMenu.add(new MenuItem("tg_004", "titos_grill", "Fried Chicken (2 pcs)", 
            "Golden crispy fried chicken. Juicy and flavorful.", 
            99.00, "stores/titos_grill/foods/fried_chicken.jpg"));
        // Sides & Snacks
        titosMenu.add(new MenuItem("tg_005", "titos_grill", "French Fries (Regular)", 
            "Crispy golden fries with ketchup. Perfect snack.", 
            45.00, "stores/titos_grill/foods/french_fries.jpg"));
        titosMenu.add(new MenuItem("tg_006", "titos_grill", "French Fries (Large)", 
            "Large serving of crispy golden fries. Great for sharing.", 
            65.00, "stores/titos_grill/foods/french_fries_large.jpg"));
        titosMenu.add(new MenuItem("tg_007", "titos_grill", "Chicken Nuggets (6 pcs)", 
            "Crispy chicken nuggets with dipping sauce. Kids' favorite.", 
            59.00, "stores/titos_grill/foods/chicken_nuggets.jpg"));
        // Soup
        titosMenu.add(new MenuItem("tg_008", "titos_grill", "Mushroom Soup", 
            "Creamy mushroom soup. Warm and comforting.", 
            39.00, "stores/titos_grill/foods/mushroom_soup.jpg"));
        // Dessert
        titosMenu.add(new MenuItem("tg_009", "titos_grill", "Ice Cream Cone", 
            "Soft serve ice cream in a crispy cone. Sweet treat.", 
            29.00, "stores/titos_grill/foods/ice_cream_cone.jpg"));
        // Beverages
        titosMenu.add(new MenuItem("tg_010", "titos_grill", "Iced Tea", 
            "Refreshing house iced tea. Ice cold.", 
            25.00, "stores/titos_grill/foods/iced_tea.jpg"));
        titosMenu.add(new MenuItem("tg_011", "titos_grill", "Regular Soft Drinks", 
            "Coke, Sprite, or Royal Orange. Ice cold.", 
            29.00, "stores/titos_grill/foods/regular_soft_drinks.jpg"));
        titosMenu.add(new MenuItem("tg_012", "titos_grill", "Large Soft Drinks", 
            "Large Coke, Sprite, or Royal Orange. More refreshment.", 
            39.00, "stores/titos_grill/foods/large_soft_drinks.jpg"));
        storeMenus.put("titos_grill", titosMenu);

        // =============================================
        // ATE VI'S CAFE - Healthy Options
        // =============================================
        List<MenuItem> ateVisMenu = new ArrayList<>();
        ateVisMenu.add(new MenuItem("av_001", "ate_vis_cafe", "Grilled Chicken Salad", 
            "Fresh greens with grilled chicken, tomatoes, and vinaigrette.", 
            95.00, "stores/ate_vis_cafe/foods/grilled_chicken_salad.jpg"));
        ateVisMenu.add(new MenuItem("av_002", "ate_vis_cafe", "Brown Rice Bowl", 
            "Healthy brown rice with steamed vegetables and tofu.", 
            75.00, "stores/ate_vis_cafe/foods/brown_rice_bowl.jpg"));
        ateVisMenu.add(new MenuItem("av_003", "ate_vis_cafe", "Tuna Poke Bowl", 
            "Fresh tuna with rice, avocado, and sesame dressing.", 
            120.00, "stores/ate_vis_cafe/foods/tuna_poke_bowl.jpg"));
        ateVisMenu.add(new MenuItem("av_004", "ate_vis_cafe", "Grilled Salmon", 
            "Fresh salmon fillet with lemon butter sauce.", 
            150.00, "stores/ate_vis_cafe/foods/grilled_salmon.jpg"));
        ateVisMenu.add(new MenuItem("av_005", "ate_vis_cafe", "Steamed Fish", 
            "Light steamed fish with ginger and vegetables.", 
            110.00, "stores/ate_vis_cafe/foods/steamed_fish.jpg"));
        ateVisMenu.add(new MenuItem("av_006", "ate_vis_cafe", "Chicken Breast", 
            "Grilled lean chicken breast with herbs.", 
            95.00, "stores/ate_vis_cafe/foods/chicken_breast.jpg"));
        ateVisMenu.add(new MenuItem("av_007", "ate_vis_cafe", "Tofu Steak", 
            "Grilled tofu with teriyaki glaze.", 
            75.00, "stores/ate_vis_cafe/foods/tofu_steak.jpg"));
        // Beverages
        ateVisMenu.add(new MenuItem("av_008", "ate_vis_cafe", "Fresh Orange Juice", 
            "100% fresh squeezed oranges.", 
            45.00, "stores/ate_vis_cafe/foods/fresh_orange_juice.jpg"));
        ateVisMenu.add(new MenuItem("av_009", "ate_vis_cafe", "Coconut Water", 
            "Pure young coconut water.", 
            40.00, "stores/ate_vis_cafe/foods/coconut_water.jpg"));
        // Soups
        ateVisMenu.add(new MenuItem("av_010", "ate_vis_cafe", "Vegetable Soup", 
            "Light vegetable broth with fresh veggies.", 
            55.00, "stores/ate_vis_cafe/foods/vegetable_soup.jpg"));
        storeMenus.put("ate_vis_cafe", ateVisMenu);

        // =============================================
        // TITA MELY'S CARINDERIA - Classic Carinderia Style
        // =============================================
        List<MenuItem> titaMelysMenu = new ArrayList<>();
        // Main Dishes
        titaMelysMenu.add(new MenuItem("tm_001", "tita_melys_carinderia", "Fried Chicken", 
            "Golden crispy fried chicken. Juicy inside, crunchy outside.", 
            65.00, "stores/tita_melys_carinderia/foods/fried_chicken.jpg"));
        titaMelysMenu.add(new MenuItem("tm_002", "tita_melys_carinderia", "Pork Chop", 
            "Pan-fried breaded pork chop with gravy on the side.", 
            70.00, "stores/tita_melys_carinderia/foods/pork_chop.jpg"));
        titaMelysMenu.add(new MenuItem("tm_003", "tita_melys_carinderia", "Chicken Afritada", 
            "Chicken braised in tomato sauce with potatoes and bell peppers.", 
            75.00, "stores/tita_melys_carinderia/foods/chicken_afritada.jpg"));
        titaMelysMenu.add(new MenuItem("tm_004", "tita_melys_carinderia", "Chicken Curry", 
            "Tender chicken in rich coconut curry sauce with vegetables.", 
            80.00, "stores/tita_melys_carinderia/foods/chicken_curry.jpg"));
        titaMelysMenu.add(new MenuItem("tm_005", "tita_melys_carinderia", "Beef Steak", 
            "Filipino-style bistek with caramelized onions in soy-calamansi sauce.", 
            85.00, "stores/tita_melys_carinderia/foods/beef_steak.jpg"));
        titaMelysMenu.add(new MenuItem("tm_006", "tita_melys_carinderia", "Pork Igado", 
            "Savory pork and liver stir-fry with bell peppers. Ilocano specialty.", 
            75.00, "stores/tita_melys_carinderia/foods/pork_igado.jpg"));
        // Soup
        titaMelysMenu.add(new MenuItem("tm_007", "tita_melys_carinderia", "Sinigang", 
            "Hearty sour tamarind soup with pork and vegetables.", 
            85.00, "stores/tita_melys_carinderia/foods/sinigang.jpg"));
        // Rice
        titaMelysMenu.add(new MenuItem("tm_008", "tita_melys_carinderia", "Plain Rice", 
            "Steamed white rice. Freshly cooked.", 
            15.00, "stores/tita_melys_carinderia/foods/plain_rice.jpg"));
        titaMelysMenu.add(new MenuItem("tm_009", "tita_melys_carinderia", "Extra Rice", 
            "Additional serving of steamed rice.", 
            12.00, "stores/tita_melys_carinderia/foods/extra_rice.jpg"));
        // Snacks
        titaMelysMenu.add(new MenuItem("tm_010", "tita_melys_carinderia", "Puto (4 pcs)", 
            "Soft and fluffy steamed rice cakes. Filipino kakanin classic.", 
            25.00, "stores/tita_melys_carinderia/foods/puto.jpg"));
        // Desserts
        titaMelysMenu.add(new MenuItem("tm_011", "tita_melys_carinderia", "Halo-Halo", 
            "Iconic Filipino shaved ice dessert with mixed sweets and ube ice cream.", 
            55.00, "stores/tita_melys_carinderia/foods/halo_halo.jpg"));
        titaMelysMenu.add(new MenuItem("tm_012", "tita_melys_carinderia", "Mais con Yelo", 
            "Sweet corn with shaved ice and milk. Refreshing treat.", 
            40.00, "stores/tita_melys_carinderia/foods/mais_con_yelo.jpg"));
        titaMelysMenu.add(new MenuItem("tm_013", "tita_melys_carinderia", "Banana Float", 
            "Frozen banana dessert with graham crackers and cream. Sweet and cold.", 
            45.00, "stores/tita_melys_carinderia/foods/banana_float.jpg"));
        // Beverages
        titaMelysMenu.add(new MenuItem("tm_014", "tita_melys_carinderia", "Iced Tea", 
            "Refreshing house-brewed iced tea. Ice cold.", 
            20.00, "stores/tita_melys_carinderia/foods/iced_tea.jpg"));
        titaMelysMenu.add(new MenuItem("tm_015", "tita_melys_carinderia", "Pineapple Juice", 
            "Sweet and tangy pineapple juice. Refreshing.", 
            25.00, "stores/tita_melys_carinderia/foods/pineapple_juice.jpg"));
        titaMelysMenu.add(new MenuItem("tm_016", "tita_melys_carinderia", "Soft Drinks", 
            "Coke, Sprite, or Royal Orange. Ice cold.", 
            20.00, "stores/tita_melys_carinderia/foods/soft_drinks.jpg"));
        storeMenus.put("tita_melys_carinderia", titaMelysMenu);
        storeMenus.put("tita_mely's_carinderia", titaMelysMenu); // Alternative key

        // =============================================
        // KUSINA NI MARIA - Traditional Filipino Home Cooking
        // =============================================
        List<MenuItem> kusinaNiMariaMenu = new ArrayList<>();
        // Rice Meals
        kusinaNiMariaMenu.add(new MenuItem("km_001", "kusina_ni_maria", "Chicken Adobo Rice", 
            "Classic Filipino chicken adobo braised in soy sauce and vinegar with rice.", 
            85.00, "stores/kusina_ni_maria/foods/chicken_adobo_rice.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_002", "kusina_ni_maria", "Pork Sinigang Rice", 
            "Hearty sour tamarind pork soup served with steamed rice.", 
            90.00, "stores/kusina_ni_maria/foods/pork_sinigang_rice.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_003", "kusina_ni_maria", "Beef Caldereta Rice", 
            "Rich tomato-based beef stew with potatoes and peppers, served with rice.", 
            110.00, "stores/kusina_ni_maria/foods/beef_caldereta_rice.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_004", "kusina_ni_maria", "Kare-Kare Rice", 
            "Oxtail and tripe in rich peanut sauce with vegetables, served with rice.", 
            120.00, "stores/kusina_ni_maria/foods/kare_kare_rice.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_005", "kusina_ni_maria", "Lechon Kawali Rice", 
            "Crispy deep-fried pork belly with lechon sauce, served with rice.", 
            95.00, "stores/kusina_ni_maria/foods/lechon_kawali.jpg"));
        // Soups
        kusinaNiMariaMenu.add(new MenuItem("km_006", "kusina_ni_maria", "Tinola", 
            "Classic ginger chicken soup with green papaya and chili leaves.", 
            85.00, "stores/kusina_ni_maria/foods/tinola.jpg"));
        // Snacks
        kusinaNiMariaMenu.add(new MenuItem("km_007", "kusina_ni_maria", "Lumpiang Shanghai (6 pcs)", 
            "Crispy Filipino spring rolls filled with seasoned ground pork.", 
            45.00, "stores/kusina_ni_maria/foods/lumpiang_shanghai.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_008", "kusina_ni_maria", "Empanada", 
            "Savory meat-filled pastry with flaky golden crust.", 
            35.00, "stores/kusina_ni_maria/foods/empanada.jpg"));
        // Desserts
        kusinaNiMariaMenu.add(new MenuItem("km_009", "kusina_ni_maria", "Leche Flan", 
            "Creamy caramel custard. Rich and decadent Filipino classic.", 
            50.00, "stores/kusina_ni_maria/foods/leche_flan.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_010", "kusina_ni_maria", "Halo-Halo", 
            "Iconic Filipino shaved ice dessert with mixed sweets, fruits, and ube ice cream.", 
            55.00, "stores/kusina_ni_maria/foods/halo_halo.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_011", "kusina_ni_maria", "Puto (4 pcs)", 
            "Soft and fluffy steamed rice cakes. Traditional Filipino kakanin.", 
            25.00, "stores/kusina_ni_maria/foods/puto.jpg"));
        // Beverages
        kusinaNiMariaMenu.add(new MenuItem("km_012", "kusina_ni_maria", "Iced Tea", 
            "Refreshing house-brewed iced tea. Ice cold.", 
            25.00, "stores/kusina_ni_maria/foods/iced_tea.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_013", "kusina_ni_maria", "Calamansi Juice", 
            "Fresh squeezed calamansi with honey. Tangy and refreshing.", 
            30.00, "stores/kusina_ni_maria/foods/calamansi_juice.jpg"));
        kusinaNiMariaMenu.add(new MenuItem("km_014", "kusina_ni_maria", "Buko Juice", 
            "Fresh young coconut water with coconut meat. Naturally sweet.", 
            35.00, "stores/kusina_ni_maria/foods/buko_juice.jpg"));
        storeMenus.put("kusina_ni_maria", kusinaNiMariaMenu);

        // =============================================
        // DESSERT HAVEN - Cakes, Desserts & Beverages
        // =============================================
        List<MenuItem> dessertHavenMenu = new ArrayList<>();
        // Cakes
        dessertHavenMenu.add(new MenuItem("dh_001", "dessert_haven", "Cheesecake", 
            "Creamy New York style cheesecake with graham cracker crust. Rich and smooth.", 
            85.00, "stores/dessert_haven/foods/cheesecake.jpg"));
        dessertHavenMenu.add(new MenuItem("dh_002", "dessert_haven", "Chocolate Cake Slice", 
            "Decadent chocolate cake with rich chocolate frosting. Moist and delicious.", 
            75.00, "stores/dessert_haven/foods/chocolate_cake_slice.jpg"));
        dessertHavenMenu.add(new MenuItem("dh_003", "dessert_haven", "Red Velvet Cake", 
            "Classic red velvet cake with cream cheese frosting. Soft and velvety.", 
            80.00, "stores/dessert_haven/foods/red_velvet_cake.jpg"));
        dessertHavenMenu.add(new MenuItem("dh_004", "dessert_haven", "Ube Cake Slice", 
            "Purple yam flavored cake with ube frosting. Distinctly Filipino.", 
            75.00, "stores/dessert_haven/foods/ube_cake_slice.jpg"));
        // Filipino Desserts
        dessertHavenMenu.add(new MenuItem("dh_005", "dessert_haven", "Leche Flan", 
            "Creamy caramel custard. Rich, silky, and decadent Filipino classic.", 
            55.00, "stores/dessert_haven/foods/leche_flan.jpg"));
        // Coffee Beverages
        dessertHavenMenu.add(new MenuItem("dh_006", "dessert_haven", "Coffee Latte", 
            "Smooth espresso with steamed milk. Perfect pick-me-up.", 
            65.00, "stores/dessert_haven/foods/coffee_latte.jpg"));
        dessertHavenMenu.add(new MenuItem("dh_007", "dessert_haven", "Iced Mocha", 
            "Iced espresso with chocolate and milk. Refreshing and indulgent.", 
            75.00, "stores/dessert_haven/foods/iced_mocha.jpg"));
        // Tea & Shakes
        dessertHavenMenu.add(new MenuItem("dh_008", "dessert_haven", "Milk Tea", 
            "Classic milk tea with tapioca pearls. Sweet and creamy.", 
            55.00, "stores/dessert_haven/foods/milk_tea.jpg"));
        dessertHavenMenu.add(new MenuItem("dh_009", "dessert_haven", "Fruit Tea", 
            "Refreshing fruit-infused tea. Light and fruity.", 
            50.00, "stores/dessert_haven/foods/fruit_tea.jpg"));
        dessertHavenMenu.add(new MenuItem("dh_010", "dessert_haven", "Milkshake", 
            "Thick and creamy classic milkshake. Choose your favorite flavor.", 
            60.00, "stores/dessert_haven/foods/milkshake.jpg"));
        storeMenus.put("dessert_haven", dessertHavenMenu);

        // =============================================
        // GRILL MASTER - Grilled Meats & Filipino Favorites
        // =============================================
        List<MenuItem> grillMasterMenu = new ArrayList<>();
        // Rice Meals
        grillMasterMenu.add(new MenuItem("gm_001", "grill_master", "Sisig Rice", 
            "Sizzling pork sisig served on top of garlic rice. Crispy and flavorful.", 
            95.00, "stores/grill_master/foods/sisig_rice.jpg"));
        grillMasterMenu.add(new MenuItem("gm_002", "grill_master", "Liempo Rice", 
            "Grilled pork belly liempo with garlic rice and atchara.", 
            90.00, "stores/grill_master/foods/liempo_rice.jpg"));
        grillMasterMenu.add(new MenuItem("gm_003", "grill_master", "BBQ Rice Combo", 
            "Filipino-style pork BBQ skewers with garlic rice and sauce.", 
            85.00, "stores/grill_master/foods/bbq_rice_combo.jpg"));
        grillMasterMenu.add(new MenuItem("gm_004", "grill_master", "Inasal Meal", 
            "Chicken inasal with unlimited rice and soup. Bacolod style.", 
            99.00, "stores/grill_master/foods/inasal_meal.jpg"));
        grillMasterMenu.add(new MenuItem("gm_005", "grill_master", "Pork Chop Rice", 
            "Grilled pork chop with garlic rice. Juicy and tender.", 
            85.00, "stores/grill_master/foods/pork_chop.jpg"));
        // Grilled Seafood
        grillMasterMenu.add(new MenuItem("gm_006", "grill_master", "Grilled Bangus", 
            "Grilled milkfish stuffed with tomatoes and onions. Filipino classic.", 
            120.00, "stores/grill_master/foods/grilled_bangus.jpg"));
        grillMasterMenu.add(new MenuItem("gm_007", "grill_master", "Grilled Tuna Belly", 
            "Fresh tuna belly grilled to perfection with calamansi.", 
            130.00, "stores/grill_master/foods/grilled_tuna.jpg"));
        grillMasterMenu.add(new MenuItem("gm_008", "grill_master", "Inihaw na Pusit", 
            "Grilled squid with soy-calamansi dipping sauce. Smoky and tender.", 
            110.00, "stores/grill_master/foods/inihaw_na_pusit.jpg"));
        // Soups
        grillMasterMenu.add(new MenuItem("gm_009", "grill_master", "Sinigang na Baboy", 
            "Sour tamarind pork soup with vegetables. Hearty and comforting.", 
            110.00, "stores/grill_master/foods/sinigang_na_baboy.jpg"));
        grillMasterMenu.add(new MenuItem("gm_010", "grill_master", "Bulalo", 
            "Beef bone marrow soup with corn and cabbage. Rich and satisfying.", 
            150.00, "stores/grill_master/foods/bulalo.jpg"));
        // Desserts & Snacks
        grillMasterMenu.add(new MenuItem("gm_011", "grill_master", "Grilled Banana", 
            "Caramelized grilled saba banana with brown sugar glaze.", 
            30.00, "stores/grill_master/foods/grilled_banana.jpg"));
        grillMasterMenu.add(new MenuItem("gm_012", "grill_master", "Mais con Yelo", 
            "Sweet corn with shaved ice and milk. Refreshing dessert.", 
            40.00, "stores/grill_master/foods/mais_con_yelo.jpg"));
        // Beverages
        grillMasterMenu.add(new MenuItem("gm_013", "grill_master", "Buko Juice", 
            "Fresh young coconut juice with coconut meat. Naturally sweet.", 
            35.00, "stores/grill_master/foods/buko_juice.jpg"));
        grillMasterMenu.add(new MenuItem("gm_014", "grill_master", "Soft Drinks", 
            "Coke, Sprite, or Royal Orange. Ice cold.", 
            25.00, "stores/grill_master/foods/soft_drinks.jpg"));
        storeMenus.put("grill_master", grillMasterMenu);

        // =============================================
        // TITO'S FAST FOOD - Quick Bites & Burgers
        // =============================================
        List<MenuItem> titosFastFoodMenu = new ArrayList<>();
        // Rice Meals
        titosFastFoodMenu.add(new MenuItem("tf_001", "titos_fast_food", "Chicken Joy Meal", 
            "Crispy fried chicken with rice and gravy.", 
            85.00, "stores/titos_fast_food/foods/chicken_joy.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_002", "titos_fast_food", "Burger Steak Meal", 
            "Beef patties with mushroom gravy and rice.", 
            75.00, "stores/titos_fast_food/foods/burger_steak.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_003", "titos_fast_food", "Spaghetti Meal", 
            "Sweet Filipino-style spaghetti with hotdog and cheese.", 
            65.00, "stores/titos_fast_food/foods/spaghetti.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_004", "titos_fast_food", "Palabok", 
            "Rice noodles in shrimp sauce with egg and chicharon.", 
            70.00, "stores/titos_fast_food/foods/palabok.jpg"));
        // Viands
        titosFastFoodMenu.add(new MenuItem("tf_005", "titos_fast_food", "Classic Burger", 
            "Beef patty with lettuce, tomato, and special sauce.", 
            55.00, "stores/titos_fast_food/foods/burger.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_006", "titos_fast_food", "Cheeseburger", 
            "Beef patty with melted cheese.", 
            65.00, "stores/titos_fast_food/foods/cheeseburger.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_007", "titos_fast_food", "Hotdog Sandwich", 
            "Grilled hotdog in soft bun with condiments.", 
            45.00, "stores/titos_fast_food/foods/hotdog.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_008", "titos_fast_food", "Fried Chicken (2 pcs)", 
            "Crispy golden fried chicken.", 
            95.00, "stores/titos_fast_food/foods/fried_chicken.jpg"));
        // Snacks
        titosFastFoodMenu.add(new MenuItem("tf_009", "titos_fast_food", "French Fries (Regular)", 
            "Crispy golden fries with ketchup.", 
            40.00, "stores/titos_fast_food/foods/fries.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_010", "titos_fast_food", "French Fries (Large)", 
            "Large serving of crispy fries.", 
            55.00, "stores/titos_fast_food/foods/fries_large.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_011", "titos_fast_food", "Chicken Nuggets (6 pcs)", 
            "Golden crispy chicken nuggets.", 
            55.00, "stores/titos_fast_food/foods/nuggets.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_012", "titos_fast_food", "Onion Rings", 
            "Crispy battered onion rings.", 
            45.00, "stores/titos_fast_food/foods/onion_rings.jpg"));
        // Beverages
        titosFastFoodMenu.add(new MenuItem("tf_013", "titos_fast_food", "Coke Float", 
            "Coca-cola with vanilla ice cream.", 
            45.00, "stores/titos_fast_food/foods/coke_float.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_014", "titos_fast_food", "Regular Softdrinks", 
            "Coke, Sprite, or Royal.", 
            25.00, "stores/titos_fast_food/foods/softdrinks.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_015", "titos_fast_food", "Large Softdrinks", 
            "Large cup - Coke, Sprite, or Royal.", 
            35.00, "stores/titos_fast_food/foods/softdrinks_large.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_016", "titos_fast_food", "Iced Tea", 
            "Refreshing house iced tea.", 
            25.00, "stores/titos_fast_food/foods/iced_tea.jpg"));
        // Desserts
        titosFastFoodMenu.add(new MenuItem("tf_017", "titos_fast_food", "Sundae", 
            "Vanilla ice cream with chocolate or caramel topping.", 
            35.00, "stores/titos_fast_food/foods/sundae.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_018", "titos_fast_food", "Apple Pie", 
            "Warm apple pie with cinnamon.", 
            35.00, "stores/titos_fast_food/foods/apple_pie.jpg"));
        titosFastFoodMenu.add(new MenuItem("tf_019", "titos_fast_food", "Ice Cream Cone", 
            "Soft serve vanilla ice cream.", 
            25.00, "stores/titos_fast_food/foods/ice_cream.jpg"));
        // Soups
        titosFastFoodMenu.add(new MenuItem("tf_020", "titos_fast_food", "Mushroom Soup", 
            "Creamy mushroom soup.", 
            35.00, "stores/titos_fast_food/foods/mushroom_soup.jpg"));
        storeMenus.put("titos_fast_food", titosFastFoodMenu);

        // =============================================
        // FRESH BITES CAFÉ - Healthy Options
        // =============================================
        List<MenuItem> freshBitesMenu = new ArrayList<>();
        // Rice Meals
        freshBitesMenu.add(new MenuItem("fb_001", "fresh_bites_cafe", "Grilled Chicken Salad", 
            "Fresh greens with grilled chicken, tomatoes, and vinaigrette.", 
            95.00, "stores/fresh_bites_cafe/foods/chicken_salad.jpg"));
        freshBitesMenu.add(new MenuItem("fb_002", "fresh_bites_cafe", "Brown Rice Bowl", 
            "Healthy brown rice with steamed vegetables and tofu.", 
            75.00, "stores/fresh_bites_cafe/foods/brown_rice_bowl.jpg"));
        freshBitesMenu.add(new MenuItem("fb_003", "fresh_bites_cafe", "Tuna Poke Bowl", 
            "Fresh tuna with rice, avocado, and sesame dressing.", 
            120.00, "stores/fresh_bites_cafe/foods/poke_bowl.jpg"));
        freshBitesMenu.add(new MenuItem("fb_004", "fresh_bites_cafe", "Quinoa Salad", 
            "Protein-rich quinoa with mixed vegetables.", 
            85.00, "stores/fresh_bites_cafe/foods/quinoa_salad.jpg"));
        // Viands
        freshBitesMenu.add(new MenuItem("fb_005", "fresh_bites_cafe", "Grilled Salmon", 
            "Fresh salmon fillet with lemon butter sauce.", 
            150.00, "stores/fresh_bites_cafe/foods/grilled_salmon.jpg"));
        freshBitesMenu.add(new MenuItem("fb_006", "fresh_bites_cafe", "Steamed Fish", 
            "Light steamed fish with ginger and vegetables.", 
            110.00, "stores/fresh_bites_cafe/foods/steamed_fish.jpg"));
        freshBitesMenu.add(new MenuItem("fb_007", "fresh_bites_cafe", "Chicken Breast", 
            "Grilled lean chicken breast with herbs.", 
            95.00, "stores/fresh_bites_cafe/foods/chicken_breast.jpg"));
        freshBitesMenu.add(new MenuItem("fb_008", "fresh_bites_cafe", "Tofu Steak", 
            "Grilled tofu with teriyaki glaze.", 
            75.00, "stores/fresh_bites_cafe/foods/tofu_steak.jpg"));
        // Snacks
        freshBitesMenu.add(new MenuItem("fb_009", "fresh_bites_cafe", "Veggie Sticks", 
            "Fresh carrot, celery, cucumber with hummus.", 
            55.00, "stores/fresh_bites_cafe/foods/veggie_sticks.jpg"));
        freshBitesMenu.add(new MenuItem("fb_010", "fresh_bites_cafe", "Mixed Nuts", 
            "Healthy assorted nuts and seeds.", 
            65.00, "stores/fresh_bites_cafe/foods/mixed_nuts.jpg"));
        freshBitesMenu.add(new MenuItem("fb_011", "fresh_bites_cafe", "Fruit Cup", 
            "Fresh seasonal fruits.", 
            50.00, "stores/fresh_bites_cafe/foods/fruit_cup.jpg"));
        freshBitesMenu.add(new MenuItem("fb_012", "fresh_bites_cafe", "Granola Bar", 
            "Homemade oat and honey bar.", 
            40.00, "stores/fresh_bites_cafe/foods/granola_bar.jpg"));
        // Beverages
        freshBitesMenu.add(new MenuItem("fb_013", "fresh_bites_cafe", "Green Smoothie", 
            "Spinach, banana, and apple blend.", 
            65.00, "stores/fresh_bites_cafe/foods/green_smoothie.jpg"));
        freshBitesMenu.add(new MenuItem("fb_014", "fresh_bites_cafe", "Berry Smoothie", 
            "Mixed berries with yogurt.", 
            60.00, "stores/fresh_bites_cafe/foods/berry_smoothie.jpg"));
        freshBitesMenu.add(new MenuItem("fb_015", "fresh_bites_cafe", "Fresh Orange Juice", 
            "100% fresh squeezed oranges.", 
            45.00, "stores/fresh_bites_cafe/foods/orange_juice.jpg"));
        freshBitesMenu.add(new MenuItem("fb_016", "fresh_bites_cafe", "Coconut Water", 
            "Pure young coconut water.", 
            40.00, "stores/fresh_bites_cafe/foods/coconut_water.jpg"));
        // Desserts
        freshBitesMenu.add(new MenuItem("fb_017", "fresh_bites_cafe", "Greek Yogurt Parfait", 
            "Yogurt with granola and fresh berries.", 
            75.00, "stores/fresh_bites_cafe/foods/yogurt_parfait.jpg"));
        freshBitesMenu.add(new MenuItem("fb_018", "fresh_bites_cafe", "Chia Pudding", 
            "Chia seeds in coconut milk with mango.", 
            65.00, "stores/fresh_bites_cafe/foods/chia_pudding.jpg"));
        freshBitesMenu.add(new MenuItem("fb_019", "fresh_bites_cafe", "Acai Bowl", 
            "Frozen acai with toppings.", 
            95.00, "stores/fresh_bites_cafe/foods/acai_bowl.jpg"));
        // Soups
        freshBitesMenu.add(new MenuItem("fb_020", "fresh_bites_cafe", "Vegetable Soup", 
            "Light vegetable broth with fresh veggies.", 
            55.00, "stores/fresh_bites_cafe/foods/veggie_soup.jpg"));
        storeMenus.put("fresh_bites_cafe", freshBitesMenu);
        storeMenus.put("fresh_bites_café", freshBitesMenu);

        // =============================================
        // SWEET DELIGHTS - Desserts & Pastries
        // =============================================
        List<MenuItem> sweetDelightsMenu = new ArrayList<>();
        // Desserts
        sweetDelightsMenu.add(new MenuItem("sd_001", "sweet_delights", "Chocolate Cake Slice", 
            "Rich moist chocolate cake.", 
            65.00, "stores/sweet_delights/foods/chocolate_cake.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_002", "sweet_delights", "Cheesecake", 
            "Creamy New York style cheesecake.", 
            75.00, "stores/sweet_delights/foods/cheesecake.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_003", "sweet_delights", "Red Velvet Cake", 
            "Classic red velvet with cream cheese frosting.", 
            70.00, "stores/sweet_delights/foods/red_velvet.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_004", "sweet_delights", "Ube Cake Slice", 
            "Filipino purple yam cake.", 
            60.00, "stores/sweet_delights/foods/ube_cake.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_005", "sweet_delights", "Mango Float", 
            "Layers of graham, cream, and fresh mangoes.", 
            55.00, "stores/sweet_delights/foods/mango_float.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_006", "sweet_delights", "Leche Flan", 
            "Creamy caramel custard.", 
            50.00, "stores/sweet_delights/foods/leche_flan.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_007", "sweet_delights", "Brazo de Mercedes", 
            "Meringue roll with custard filling.", 
            65.00, "stores/sweet_delights/foods/brazo.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_008", "sweet_delights", "Sans Rival", 
            "Cashew meringue layer cake.", 
            80.00, "stores/sweet_delights/foods/sans_rival.jpg"));
        // Snacks
        sweetDelightsMenu.add(new MenuItem("sd_009", "sweet_delights", "Ensaymada", 
            "Sweet brioche topped with butter and cheese.", 
            35.00, "stores/sweet_delights/foods/ensaymada.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_010", "sweet_delights", "Pan de Coco", 
            "Sweet bread with coconut filling.", 
            25.00, "stores/sweet_delights/foods/pan_de_coco.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_011", "sweet_delights", "Pandesal (3 pcs)", 
            "Classic Filipino bread rolls.", 
            20.00, "stores/sweet_delights/foods/pandesal.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_012", "sweet_delights", "Spanish Bread", 
            "Rolled bread with butter-sugar filling.", 
            25.00, "stores/sweet_delights/foods/spanish_bread.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_013", "sweet_delights", "Hopia (2 pcs)", 
            "Flaky pastry with mung bean or ube filling.", 
            30.00, "stores/sweet_delights/foods/hopia.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_014", "sweet_delights", "Brownies", 
            "Fudgy chocolate brownies.", 
            45.00, "stores/sweet_delights/foods/brownies.jpg"));
        // Beverages
        sweetDelightsMenu.add(new MenuItem("sd_015", "sweet_delights", "Hot Chocolate", 
            "Rich creamy hot chocolate.", 
            45.00, "stores/sweet_delights/foods/hot_chocolate.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_016", "sweet_delights", "Coffee Latte", 
            "Espresso with steamed milk.", 
            55.00, "stores/sweet_delights/foods/latte.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_017", "sweet_delights", "Iced Mocha", 
            "Coffee with chocolate and milk.", 
            60.00, "stores/sweet_delights/foods/iced_mocha.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_018", "sweet_delights", "Milk Tea", 
            "Classic milk tea with pearls.", 
            55.00, "stores/sweet_delights/foods/milk_tea.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_019", "sweet_delights", "Fruit Tea", 
            "Refreshing fruit-infused tea.", 
            50.00, "stores/sweet_delights/foods/fruit_tea.jpg"));
        sweetDelightsMenu.add(new MenuItem("sd_020", "sweet_delights", "Milkshake", 
            "Vanilla, chocolate, or strawberry.", 
            55.00, "stores/sweet_delights/foods/milkshake.jpg"));
        storeMenus.put("sweet_delights", sweetDelightsMenu);

        // =============================================
        // MAMA'S KITCHEN - Traditional Meals
        // =============================================
        List<MenuItem> mamasKitchenMenu = new ArrayList<>();
        // Rice Meals
        mamasKitchenMenu.add(new MenuItem("mk2_001", "mamas_kitchen", "Chicken Adobo Rice", 
            "Classic chicken adobo with garlic rice.", 
            75.00, "stores/mamas_kitchen/foods/adobo_rice.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_002", "mamas_kitchen", "Pork Sinigang Rice", 
            "Sour pork soup with steamed rice.", 
            85.00, "stores/mamas_kitchen/foods/sinigang_rice.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_003", "mamas_kitchen", "Kare-Kare Rice", 
            "Oxtail stew with bagoong and rice.", 
            110.00, "stores/mamas_kitchen/foods/kare_kare_rice.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_004", "mamas_kitchen", "Beef Caldereta Rice", 
            "Rich beef stew with rice.", 
            95.00, "stores/mamas_kitchen/foods/caldereta_rice.jpg"));
        // Viands
        mamasKitchenMenu.add(new MenuItem("mk2_005", "mamas_kitchen", "Lechon Kawali", 
            "Crispy deep-fried pork belly.", 
            90.00, "stores/mamas_kitchen/foods/lechon_kawali.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_006", "mamas_kitchen", "Pinakbet", 
            "Mixed vegetables in shrimp paste.", 
            55.00, "stores/mamas_kitchen/foods/pinakbet.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_007", "mamas_kitchen", "Laing", 
            "Taro leaves in coconut milk.", 
            60.00, "stores/mamas_kitchen/foods/laing.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_008", "mamas_kitchen", "Bicol Express", 
            "Spicy pork in coconut milk.", 
            75.00, "stores/mamas_kitchen/foods/bicol_express.jpg"));
        // Snacks
        mamasKitchenMenu.add(new MenuItem("mk2_009", "mamas_kitchen", "Lumpiang Shanghai", 
            "Crispy spring rolls.", 
            45.00, "stores/mamas_kitchen/foods/lumpia.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_010", "mamas_kitchen", "Tokwa't Baboy", 
            "Fried tofu and pork in vinegar.", 
            55.00, "stores/mamas_kitchen/foods/tokwa.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_011", "mamas_kitchen", "Empanada", 
            "Meat-filled pastry.", 
            35.00, "stores/mamas_kitchen/foods/empanada.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_012", "mamas_kitchen", "Puto (4 pcs)", 
            "Steamed rice cakes.", 
            25.00, "stores/mamas_kitchen/foods/puto.jpg"));
        // Beverages
        mamasKitchenMenu.add(new MenuItem("mk2_013", "mamas_kitchen", "Sago Gulaman", 
            "Sweet tapioca and jelly drink.", 
            25.00, "stores/mamas_kitchen/foods/sago.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_014", "mamas_kitchen", "Calamansi Juice", 
            "Fresh calamansi with honey.", 
            25.00, "stores/mamas_kitchen/foods/calamansi.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_015", "mamas_kitchen", "Buko Juice", 
            "Fresh coconut water.", 
            30.00, "stores/mamas_kitchen/foods/buko.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_016", "mamas_kitchen", "Iced Tea", 
            "House iced tea.", 
            20.00, "stores/mamas_kitchen/foods/iced_tea.jpg"));
        // Desserts
        mamasKitchenMenu.add(new MenuItem("mk2_017", "mamas_kitchen", "Halo-Halo", 
            "Shaved ice with mixed sweets.", 
            55.00, "stores/mamas_kitchen/foods/halo_halo.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_018", "mamas_kitchen", "Leche Flan", 
            "Creamy caramel custard.", 
            45.00, "stores/mamas_kitchen/foods/leche_flan.jpg"));
        mamasKitchenMenu.add(new MenuItem("mk2_019", "mamas_kitchen", "Buko Pandan", 
            "Coconut and pandan dessert.", 
            40.00, "stores/mamas_kitchen/foods/buko_pandan.jpg"));
        // Soups
        mamasKitchenMenu.add(new MenuItem("mk2_020", "mamas_kitchen", "Tinola", 
            "Chicken ginger soup.", 
            75.00, "stores/mamas_kitchen/foods/tinola.jpg"));
        storeMenus.put("mamas_kitchen", mamasKitchenMenu);

        // =============================================
        // UNCLE JOE'S GRILL - Grilled Specialties
        // =============================================
        List<MenuItem> uncleJoesMenu = new ArrayList<>();
        // Rice Meals
        uncleJoesMenu.add(new MenuItem("uj_001", "uncle_joes_grill", "Liempo Rice", 
            "Grilled pork belly with garlic rice.", 
            95.00, "stores/uncle_joes_grill/foods/liempo_rice.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_002", "uncle_joes_grill", "Inasal Meal", 
            "Grilled chicken with unlimited rice.", 
            99.00, "stores/uncle_joes_grill/foods/inasal_meal.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_003", "uncle_joes_grill", "BBQ Rice Combo", 
            "3 pork BBQ sticks with rice.", 
            85.00, "stores/uncle_joes_grill/foods/bbq_rice.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_004", "uncle_joes_grill", "Sisig Rice", 
            "Sizzling sisig on garlic rice.", 
            90.00, "stores/uncle_joes_grill/foods/sisig_rice.jpg"));
        // Viands
        uncleJoesMenu.add(new MenuItem("uj_005", "uncle_joes_grill", "Inihaw na Pusit", 
            "Grilled stuffed squid.", 
            110.00, "stores/uncle_joes_grill/foods/grilled_squid.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_006", "uncle_joes_grill", "Grilled Tuna", 
            "Fresh grilled tuna belly.", 
            125.00, "stores/uncle_joes_grill/foods/grilled_tuna.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_007", "uncle_joes_grill", "Grilled Bangus", 
            "Whole grilled milkfish.", 
            115.00, "stores/uncle_joes_grill/foods/grilled_bangus.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_008", "uncle_joes_grill", "Pork Chop", 
            "Thick-cut grilled pork chop.", 
            95.00, "stores/uncle_joes_grill/foods/pork_chop.jpg"));
        // Snacks
        uncleJoesMenu.add(new MenuItem("uj_009", "uncle_joes_grill", "Isaw (5 pcs)", 
            "Grilled chicken intestines.", 
            40.00, "stores/uncle_joes_grill/foods/isaw.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_010", "uncle_joes_grill", "Betamax (5 pcs)", 
            "Grilled pork blood.", 
            35.00, "stores/uncle_joes_grill/foods/betamax.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_011", "uncle_joes_grill", "Adidas (3 pcs)", 
            "Grilled chicken feet.", 
            35.00, "stores/uncle_joes_grill/foods/adidas.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_012", "uncle_joes_grill", "Chicharon Bulaklak", 
            "Crispy pork ruffle fat.", 
            85.00, "stores/uncle_joes_grill/foods/chicharon.jpg"));
        // Beverages
        uncleJoesMenu.add(new MenuItem("uj_013", "uncle_joes_grill", "Red Horse Beer", 
            "Ice cold beer.", 
            55.00, "stores/uncle_joes_grill/foods/beer.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_014", "uncle_joes_grill", "Softdrinks", 
            "Coke, Sprite, Royal.", 
            25.00, "stores/uncle_joes_grill/foods/softdrinks.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_015", "uncle_joes_grill", "Gulaman", 
            "Sweet jelly drink.", 
            25.00, "stores/uncle_joes_grill/foods/gulaman.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_016", "uncle_joes_grill", "Buko Juice", 
            "Fresh coconut water.", 
            35.00, "stores/uncle_joes_grill/foods/buko.jpg"));
        // Desserts
        uncleJoesMenu.add(new MenuItem("uj_017", "uncle_joes_grill", "Grilled Banana", 
            "Caramelized saba banana.", 
            25.00, "stores/uncle_joes_grill/foods/grilled_banana.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_018", "uncle_joes_grill", "Mais con Yelo", 
            "Sweet corn shaved ice.", 
            35.00, "stores/uncle_joes_grill/foods/mais_con_yelo.jpg"));
        // Soups
        uncleJoesMenu.add(new MenuItem("uj_019", "uncle_joes_grill", "Sinigang na Baboy", 
            "Sour pork soup.", 
            95.00, "stores/uncle_joes_grill/foods/sinigang.jpg"));
        uncleJoesMenu.add(new MenuItem("uj_020", "uncle_joes_grill", "Bulalo", 
            "Beef bone marrow soup.", 
            150.00, "stores/uncle_joes_grill/foods/bulalo.jpg"));
        storeMenus.put("uncle_joes_grill", uncleJoesMenu);

        // =============================================
        // AUNTIE MARY'S BAKESHOP - Baked Goods
        // =============================================
        List<MenuItem> auntieMaryMenu = new ArrayList<>();
        // Snacks (Breads)
        auntieMaryMenu.add(new MenuItem("am_001", "auntie_marys_bakeshop", "Pandesal (6 pcs)", 
            "Fresh-baked Filipino bread rolls.", 
            25.00, "stores/auntie_marys/foods/pandesal.jpg"));
        auntieMaryMenu.add(new MenuItem("am_002", "auntie_marys_bakeshop", "Ensaymada", 
            "Sweet brioche with butter and cheese.", 
            40.00, "stores/auntie_marys/foods/ensaymada.jpg"));
        auntieMaryMenu.add(new MenuItem("am_003", "auntie_marys_bakeshop", "Pan de Coco (3 pcs)", 
            "Bread with sweet coconut filling.", 
            30.00, "stores/auntie_marys/foods/pan_de_coco.jpg"));
        auntieMaryMenu.add(new MenuItem("am_004", "auntie_marys_bakeshop", "Spanish Bread (3 pcs)", 
            "Rolled bread with butter-sugar.", 
            30.00, "stores/auntie_marys/foods/spanish_bread.jpg"));
        auntieMaryMenu.add(new MenuItem("am_005", "auntie_marys_bakeshop", "Monay (4 pcs)", 
            "Soft dense bread rolls.", 
            25.00, "stores/auntie_marys/foods/monay.jpg"));
        auntieMaryMenu.add(new MenuItem("am_006", "auntie_marys_bakeshop", "Cheese Bread", 
            "Soft bread with cheese topping.", 
            35.00, "stores/auntie_marys/foods/cheese_bread.jpg"));
        auntieMaryMenu.add(new MenuItem("am_007", "auntie_marys_bakeshop", "Ube Bread", 
            "Purple yam flavored bread.", 
            35.00, "stores/auntie_marys/foods/ube_bread.jpg"));
        auntieMaryMenu.add(new MenuItem("am_008", "auntie_marys_bakeshop", "Croissant", 
            "Buttery flaky croissant.", 
            45.00, "stores/auntie_marys/foods/croissant.jpg"));
        // Desserts (Cakes & Pastries)
        auntieMaryMenu.add(new MenuItem("am_009", "auntie_marys_bakeshop", "Chocolate Cake (Slice)", 
            "Moist chocolate layer cake.", 
            65.00, "stores/auntie_marys/foods/chocolate_cake.jpg"));
        auntieMaryMenu.add(new MenuItem("am_010", "auntie_marys_bakeshop", "Ube Cake (Slice)", 
            "Filipino purple yam cake.", 
            60.00, "stores/auntie_marys/foods/ube_cake.jpg"));
        auntieMaryMenu.add(new MenuItem("am_011", "auntie_marys_bakeshop", "Mamon", 
            "Soft sponge cake.", 
            30.00, "stores/auntie_marys/foods/mamon.jpg"));
        auntieMaryMenu.add(new MenuItem("am_012", "auntie_marys_bakeshop", "Brownies", 
            "Fudgy chocolate brownies.", 
            45.00, "stores/auntie_marys/foods/brownies.jpg"));
        auntieMaryMenu.add(new MenuItem("am_013", "auntie_marys_bakeshop", "Cupcakes (2 pcs)", 
            "Frosted vanilla or chocolate.", 
            50.00, "stores/auntie_marys/foods/cupcakes.jpg"));
        auntieMaryMenu.add(new MenuItem("am_014", "auntie_marys_bakeshop", "Egg Pie", 
            "Creamy egg custard pie.", 
            55.00, "stores/auntie_marys/foods/egg_pie.jpg"));
        auntieMaryMenu.add(new MenuItem("am_015", "auntie_marys_bakeshop", "Buko Pie", 
            "Coconut cream pie.", 
            65.00, "stores/auntie_marys/foods/buko_pie.jpg"));
        auntieMaryMenu.add(new MenuItem("am_016", "auntie_marys_bakeshop", "Hopia (3 pcs)", 
            "Flaky pastry with filling.", 
            35.00, "stores/auntie_marys/foods/hopia.jpg"));
        // Beverages
        auntieMaryMenu.add(new MenuItem("am_017", "auntie_marys_bakeshop", "Brewed Coffee", 
            "Hot local coffee.", 
            25.00, "stores/auntie_marys/foods/coffee.jpg"));
        auntieMaryMenu.add(new MenuItem("am_018", "auntie_marys_bakeshop", "Iced Coffee", 
            "Cold brewed coffee.", 
            35.00, "stores/auntie_marys/foods/iced_coffee.jpg"));
        auntieMaryMenu.add(new MenuItem("am_019", "auntie_marys_bakeshop", "Hot Chocolate", 
            "Rich hot cocoa.", 
            35.00, "stores/auntie_marys/foods/hot_chocolate.jpg"));
        auntieMaryMenu.add(new MenuItem("am_020", "auntie_marys_bakeshop", "Fresh Milk", 
            "Cold fresh milk.", 
            30.00, "stores/auntie_marys/foods/milk.jpg"));
        storeMenus.put("auntie_marys_bakeshop", auntieMaryMenu);
        
        // =============================================
        // STORE ID MAPPINGS FOR CAFETERIA LOGIN
        // These map numeric IDs (from store_session) to the stores with actual images
        // Store IDs are assigned based on login order in CafeteriaLoginActivity
        // =============================================
        // ID 1: Aling Nena Store
        storeMenus.put("1", alingNenaMenu);
        // ID 2: Manang's Kitchen
        storeMenus.put("2", manangsMenu);
        // ID 3: Lola's Eatery
        storeMenus.put("3", lolasMenu);
        storeMenus.put("lola's_eatery", lolasMenu);
        // ID 4: Tito's Grill
        storeMenus.put("4", titosMenu);
        storeMenus.put("tito's_grill", titosMenu);
        // ID 5: Ate Vi's Cafe
        storeMenus.put("5", ateVisMenu);
        storeMenus.put("ate_vi's_cafe", ateVisMenu);
        // ID 6: Tita Mely's Carinderia
        storeMenus.put("6", titaMelysMenu);
        // ID 7: Kusina ni Maria
        storeMenus.put("7", kusinaNiMariaMenu);
        // ID 8: Dessert Haven
        storeMenus.put("8", dessertHavenMenu);
        storeMenus.put("dessert_haven", dessertHavenMenu);
        // ID 9: Grill Master
        storeMenus.put("9", grillMasterMenu);
    }

    /**
     * Get menu items for a specific store.
     * @param storeId The store ID (e.g., "aling_nena_store", "manangs_kitchen", "1", "Aling Nena Store")
     * @return List of menu items for the store, or empty list if store not found
     */
    public static List<MenuItem> getMenuForStore(String storeId) {
        if (storeId == null || storeId.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Try exact match first (for numeric IDs like "1", "2", etc.)
        if (storeMenus.containsKey(storeId)) {
            return new ArrayList<>(storeMenus.get(storeId));
        }
        
        // Normalize the store ID (lowercase, replace spaces with underscores)
        String normalizedId = storeId.toLowerCase()
                .replace(" ", "_")
                .replace("'", "")
                .replace("'", "")
                .replace("'", "")
                .replace("`", "");
        
        // Try exact match with normalized ID
        if (storeMenus.containsKey(normalizedId)) {
            return new ArrayList<>(storeMenus.get(normalizedId));
        }
        
        // Map common store names to their keys
        String mappedKey = mapStoreNameToKey(storeId);
        if (mappedKey != null && storeMenus.containsKey(mappedKey)) {
            return new ArrayList<>(storeMenus.get(mappedKey));
        }
        
        // Try partial match as last resort
        for (String key : storeMenus.keySet()) {
            // Skip numeric keys for partial matching
            if (key.matches("\\d+")) continue;
            
            if (normalizedId.contains(key) || key.contains(normalizedId)) {
                return new ArrayList<>(storeMenus.get(key));
            }
        }
        
        return new ArrayList<>();
    }
    
    /**
     * Map display store names to internal keys
     */
    private static String mapStoreNameToKey(String storeName) {
        if (storeName == null) return null;
        
        String lower = storeName.toLowerCase().trim();
        
        // Map store display names to keys
        if (lower.contains("aling nena") || lower.contains("alingnena")) {
            return "aling_nena_store";
        }
        if (lower.contains("manang") || lower.contains("kitchen")) {
            return "manangs_kitchen";
        }
        if (lower.contains("lola") || lower.contains("eatery")) {
            return "lolas_eatery";
        }
        if (lower.contains("tito") && lower.contains("grill")) {
            return "titos_grill";
        }
        if (lower.contains("ate vi") || lower.contains("atevi")) {
            return "ate_vis_cafe";
        }
        if (lower.contains("tita mely") || lower.contains("titamely") || lower.contains("carinderia")) {
            return "tita_melys_carinderia";
        }
        if (lower.contains("kusina") || lower.contains("maria")) {
            return "kusina_ni_maria";
        }
        if (lower.contains("dessert") || lower.contains("haven")) {
            return "dessert_haven";
        }
        if (lower.contains("grill master") || lower.contains("grillmaster")) {
            return "grill_master";
        }
        
        return null;
    }

    /**
     * Get all store IDs that have menus.
     * @return List of store IDs
     */
    public static List<String> getAllStoreIds() {
        return new ArrayList<>(storeMenus.keySet());
    }

    /**
     * Check if a store has a menu.
     * @param storeId The store ID
     * @return true if the store has a menu, false otherwise
     */
    public static boolean hasMenu(String storeId) {
        return !getMenuForStore(storeId).isEmpty();
    }
}
