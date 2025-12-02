package com.example.recipebooktstu;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.recipebooktstu.utils.PdfExporter;
import com.google.android.material.chip.Chip;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class RecipeDetailActivity extends AppCompatActivity {

    private boolean isProductsExpanded = false;
    private LinearLayout productsList;
    private LinearLayout tagsContainer;
    private ImageButton favoriteButton;
    private FavoritesManager favoritesManager;
    private MainActivity.Recipe currentRecipe;

    private Button exportPdfButton;
    private PdfExporter pdfExporter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ПРИНУДИТЕЛЬНО СКРЫВАЕМ ACTION BAR
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_recipe_detail);

        // Инициализируем менеджер избранного
        favoritesManager = FavoritesManager.getInstance(this);

        // Инициализируем PdfExporter
        pdfExporter = new PdfExporter(this);

        // Настраиваем кнопку экспорта
        setupExportPdfButton();

        // Получаем данные из Intent
        String title = getIntent().getStringExtra("recipe_title");
        String description = getIntent().getStringExtra("recipe_description");
        int imageRes = getIntent().getIntExtra("recipe_image", R.drawable.recipe_fruit_salad);

        // Создаем объект рецепта
        currentRecipe = new MainActivity.Recipe(title, description, imageRes);

        // Находим View
        ImageView recipeImage = findViewById(R.id.recipe_detail_image);
        TextView recipeTitle = findViewById(R.id.recipe_detail_title);
        TextView recipeDescription = findViewById(R.id.recipe_detail_description);
        TextView recipeSteps = findViewById(R.id.recipe_steps);
        productsList = findViewById(R.id.products_list);
        tagsContainer = findViewById(R.id.tags_container);
        favoriteButton = findViewById(R.id.btn_favorite_detail);

        // Устанавливаем данные
        recipeImage.setImageResource(getDetailImageResource(title));
        recipeTitle.setText(title);
        recipeDescription.setText(description);
        recipeSteps.setText(getCookingSteps(title));

        // Настраиваем кнопку избранного
        setupFavoriteButton();

        // Заполняем теги
        setupTags(title);

        // Заполняем продукты
        setupProducts(title);

        // Настраиваем слайдер продуктов
        setupProductsSlider();

        // Кнопка назад
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    // Метод для получения детального изображения
    private int getDetailImageResource(String recipeTitle) {
        switch (recipeTitle) {
            case "Малиновый Тарт":
                return R.drawable.recipe_detail_raspberry_tart;
            case "Фруктовый Салат":
                return R.drawable.recipe_detail_fruit_salad;
            case "Овощное Рагу":
                return R.drawable.recipe_detail_vegetable_stew;
            case "Овсяная каша":
                return R.drawable.recipe_detail_kasha_ovsyanka;
            case "Омлет с сыром":
                return R.drawable.recipe_detail_omlet_cheesee;
            case "Блинчики":
                return R.drawable.recipe_detail_blinchiky_recipr;
            case "Смузи боул":
                return R.drawable.recipe_detail_smuzy_boul;
            case "Паста Карбонара":
                return R.drawable.recipe_detail_carbonara;
            case "Салат Цезарь":
                return R.drawable.recipe_detail_cesar;
            case "Суп Том Ям":
                return R.drawable.recipe_detail_tom_yam;
            case "Бургер":
                return R.drawable.recipe_detail_burger_domashniy;
            case "Стейк с овощами":
                return R.drawable.recipe_detail_steak_vegetables;
            case "Лосось на гриле":
                return R.drawable.recipe_detail_losos_gril;
            case "Курица терияки":
                return R.drawable.recipe_detail_kurica_teriyaky;
            case "Чизкейк":
                return R.drawable.recipe_detail_cheezcake;
            case "Яблочный пирог":
                return R.drawable.recipe_detail_aple_pie;
            default:
                return R.drawable.recipe_fruit_salad;
        }
    }

    // Метод для настройки кнопки избранного
    private void setupFavoriteButton() {
        // Проверяем, есть ли рецепт в избранном
        boolean isFavorite = favoritesManager.isFavorite(currentRecipe);
        updateFavoriteButton(isFavorite);

        // Обработчик клика
        favoriteButton.setOnClickListener(v -> toggleFavorite());
    }

    // Метод для обновления вида кнопки
    private void updateFavoriteButton(boolean isFavorite) {
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_remove_favorite);
            favoriteButton.setColorFilter(getResources().getColor(R.color.accent));
        } else {
            favoriteButton.setImageResource(R.drawable.ic_favorite_border);
            favoriteButton.setColorFilter(getResources().getColor(R.color.accent));
        }
    }

    // Метод переключения избранного
    private void toggleFavorite() {
        boolean currentFavoriteState = favoritesManager.isFavorite(currentRecipe);

        // Анимация
        Animation heartBeat = AnimationUtils.loadAnimation(this, R.anim.heart_beat);
        favoriteButton.startAnimation(heartBeat);

        if (currentFavoriteState) {
            // Удаляем из избранного
            favoritesManager.removeFromFavorites(currentRecipe);
            updateFavoriteButton(false);
            Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            // Добавляем в избранное
            favoritesManager.addToFavorites(currentRecipe);
            updateFavoriteButton(true);
            Toast.makeText(this, "Добавлено в избранное!", Toast.LENGTH_SHORT).show();
        }
    }

    private void openRecipeDetail(MainActivity.Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_description", recipe.getDescription());
        intent.putExtra("recipe_image", recipe.getImageResource()); // Передаем ID изображения
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }




    // Метод для настройки тегов
    private void setupTags(String recipeTitle) {
        tagsContainer.removeAllViews();

        String[] tags;
        switch (recipeTitle) {
            case "Малиновый Тарт":
                tags = new String[]{"Десерт", "Сладкое", "Выпечка", "Фрукты"};
                break;
            case "Фруктовый Салат":
                tags = new String[]{"Здоровое", "Быстро", "Фрукты", "Летнее"};
                break;
            case "Овощное Рагу":
                tags = new String[]{"Овощи", "Сытное", "Ужин", "Здоровое"};
                break;
            case "Овсяная каша":
                tags = new String[]{"Завтрак", "Здоровое", "Быстро", "Полезное"};
                break;
            case "Омлет с сыром":
                tags = new String[]{"Завтрак", "Белковое", "Сытное", "Быстро"};
                break;
            case "Блинчики":
                tags = new String[]{"Завтрак", "Десерт", "Сладкое", "Традиционное"};
                break;
            case "Смузи боул":
                tags = new String[]{"Завтрак", "Здоровое", "Веганское", "Быстро"};
                break;
            case "Паста Карбонара":
                tags = new String[]{"Ужин", "Итальянское", "Сытное", "Ресторанное"};
                break;
            case "Салат Цезарь":
                tags = new String[]{"Обед", "Легкое", "Ресторанное", "Сытное"};
                break;
            case "Суп Том Ям":
                tags = new String[]{"Обед", "Острое", "Тайское", "Экзотическое"};
                break;
            case "Бургер":
                tags = new String[]{"Ужин", "Сытное", "Американское", "Фастфуд"};
                break;
            case "Стейк с овощами":
                tags = new String[]{"Ужин", "Ресторанное", "Праздничное", "Сытное"};
                break;
            case "Лосось на гриле":
                tags = new String[]{"Ужин", "Здоровое", "Рыба", "ПП"};
                break;
            case "Курица терияки":
                tags = new String[]{"Обед", "Азиатское", "Сытное", "Основное блюдо"};
                break;
            case "Чизкейк":
                tags = new String[]{"Десерт", "Сладкое", "Праздничное", "Американское"};
                break;
            case "Яблочный пирог":
                tags = new String[]{"Десерт", "Выпечка", "Традиционное", "Домашнее"};
                break;
            default:
                tags = new String[]{"Вкусно", "Просто", "Популярное"};
        }

        for (String tag : tags) {
            Chip chip = new Chip(this);
            chip.setText(tag);
            chip.setChipBackgroundColorResource(R.color.chip_background);
            chip.setChipStrokeColorResource(R.color.chip_stroke);
            chip.setChipStrokeWidth(2f);
            chip.setTextSize(12f);
            tagsContainer.addView(chip);
        }
    }

    // Метод для получения шагов приготовления
    private String getCookingSteps(String recipeTitle) {
        switch (recipeTitle) {
            case "Малиновый Тарт":
                return "1. Замесите тесто из муки, масла и сахара\n" +
                        "2. Раскатайте тесто и выложите в форму\n" +
                        "3. Выложите малину на тесто\n" +
                        "4. Посыпьте сахаром и ванилином\n" +
                        "5. Выпекайте 25 минут при 180°C";
            case "Фруктовый Салат":
                return "1. Вымойте и очистите все фрукты\n" +
                        "2. Нарежьте фрукты кубиками\n" +
                        "3. Смешайте фрукты в миске\n" +
                        "4. Заправьте йогуртом и медом\n" +
                        "5. Подавайте охлажденным";
            case "Овощное Рагу":
                return "1. Подготовьте все ингредиенты\n" +
                        "2. Нарежьте овощи кубиками\n" +
                        "3. Обжарьте лук и морковь\n" +
                        "4. Добавьте остальные овощи\n" +
                        "5. Тушите под крышкой 20 минут";
            case "Овсяная каша":
                return "1. В кастрюлю налить молоко и воду, довести до кипения\n" +
                        "2. Добавить овсяные хлопья, соль и сахар\n" +
                        "3. Варить на медленном огне 10-15 минут, постоянно помешивая\n" +
                        "4. Добавить изюм и варить еще 5 минут\n" +
                        "5. Снять с огня, добавить сливочное масло\n" +
                        "6. Дать настояться 5 минут перед подачей";
            case "Омлет с сыром":
                return "1. Яйца взбить с молоком, солью и перцем\n" +
                        "2. Сыр натереть на крупной терке\n" +
                        "3. На сковороде растопить сливочное масло\n" +
                        "4. Вылить яичную смесь на сковороду\n" +
                        "5. Посыпать сыром и готовить на среднем огне 5-7 минут\n" +
                        "6. Свернуть омлет пополам и подавать с зеленью";
            case "Блинчики":
                return "1. Смешать яйца, сахар и соль\n" +
                        "2. Добавить молоко и постепенно ввести муку\n" +
                        "3. Добавить растительное масло в тесто\n" +
                        "4. Дать тесту постоять 30 минут\n" +
                        "5. Разогреть сковороду и смазать маслом\n" +
                        "6. Выпекать блины с двух сторон до золотистого цвета\n" +
                        "7. Смазывать готовые блины сливочным маслом";
            case "Смузи боул":
                return "1. Бананы и ягоды нарезать на кусочки\n" +
                        "2. Взбить в блендере фрукты с йогуртом и медом\n" +
                        "3. Вылить смузи в миску\n" +
                        "4. Сверху украсить гранолой и семенами чиа\n" +
                        "5. Добавить свежие ягоды для украшения\n" +
                        "6. Подавать немедленно";
            case "Паста Карбонара":
                return "1. Спагетти отварить в подсоленной воде\n" +
                        "2. Бекон нарезать соломкой и обжарить с чесноком\n" +
                        "3. Яйца взбить с тертым пармезаном\n" +
                        "4. Слить воду со спагетти, сохранив немного воды\n" +
                        "5. Смешать горячие спагетти с яичной смесью\n" +
                        "6. Добавить бекон и быстро перемешать\n" +
                        "7. Подавать сразу с черным перцем";
            case "Салат Цезарь":
                return "1. Куриное филе обжарить на сковороде до готовности\n" +
                        "2. Салат порвать руками, помидоры разрезать пополам\n" +
                        "3. Приготовить соус: смешать майонез, горчицу, чеснок и лимонный сок\n" +
                        "4. Салат заправить соусом\n" +
                        "5. Добавить курицу, сухарики и тертый пармезан\n" +
                        "6. Сверху положить яйцо пашот и подавать";
            case "Суп Том Ям":
                return "1. В кипящий бульон добавить лимонную траву, имбирь и чили\n" +
                        "2. Варить 10 минут на среднем огне\n" +
                        "3. Добавить шампиньоны и варить 5 минут\n" +
                        "4. Добавить креветки и варить до готовности\n" +
                        "5. Влить кокосовое молоко и рыбный соус\n" +
                        "6. Выжать сок лайма\n" +
                        "7. Подавать с кинзой";
            case "Бургер":
                return "1. Фарш смешать с солью и перцем, сформировать котлеты\n" +
                        "2. Обжарить котлеты на гриле до желаемой прожарки\n" +
                        "3. Булочки разрезать и поджарить на сковороде\n" +
                        "4. На нижнюю булочку нанести кетчуп и майонез\n" +
                        "5. Выложить лист салата, помидор, лук и огурцы\n" +
                        "6. Положить котлету и сыр\n" +
                        "7. Накрыть верхней булочкой";
            case "Стейк с овощами":
                return "1. Стейк посолить и поперчить за 30 минут до готовки\n" +
                        "2. Овощи нарезать, смешать с маслом и специями\n" +
                        "3. Обжарить стейк на раскаленной сковороде по 3-4 минуты с каждой стороны\n" +
                        "4. Завернуть стейк в фольгу и дать отдохнуть 10 минут\n" +
                        "5. Овощи запечь в духовке при 200°C 20-25 минут\n" +
                        "6. Подавать стейк с овощами";
            case "Лосось на гриле":
                return "1. Лосось сбрызнуть маслом, посолить и поперчить\n" +
                        "2. Обжарить на гриле по 4-5 минут с каждой стороны\n" +
                        "3. Спаржа бланшировать 3 минуты\n" +
                        "4. Чеснок и укроп мелко нарезать\n" +
                        "5. Приготовить соус: смешать оливковое масло, лимонный сок, чеснок и укроп\n" +
                        "6. Полить лосось соусом и подавать со спаржей";
            case "Курица терияки":
                return "1. Курицу нарезать кубиками\n" +
                        "2. Обжарить курицу до золотистой корочки\n" +
                        "3. Приготовить соус: смешать соевый соус, мед, чеснок и имбирь\n" +
                        "4. Залить курицу соусом и тушить 10 минут\n" +
                        "5. Добавить разведенный крахмал для загустения\n" +
                        "6. Посыпать кунжутом и зеленым луком\n" +
                        "7. Подавать с отварным рисом";
            case "Чизкейк":
                return "1. Печенье измельчить и смешать с растопленным маслом\n" +
                        "2. Выложить массу в форму, утрамбовать и убрать в холодильник\n" +
                        "3. Сливочный сыр взбить с сахаром\n" +
                        "4. Добавить яйца по одному, продолжая взбивать\n" +
                        "5. Добавить сметану, ваниль и лимонную цедру\n" +
                        "6. Вылить начинку на основу\n" +
                        "7. Выпекать 1 час при 160°C\n" +
                        "8. Охладить в духовке 2 часа, затем в холодильнике 6 часов";
            case "Яблочный пирог":
                return "1. Яблоки очистить и нарезать дольками\n" +
                        "2. Смешать муку, разрыхлитель и соль\n" +
                        "3. Взбить масло с сахаром, добавить яйца\n" +
                        "4. Соединить сухие и жидкие ингредиенты\n" +
                        "5. Выложить тесто в форму, сверху разместить яблоки\n" +
                        "6. Посыпать корицей и сахаром\n" +
                        "7. Выпекать 40-45 минут при 180°C\n" +
                        "8. Подавать теплым или охлажденным";
            default:
                return "1. Шаг первый\n2. Шаг второй\n3. Шаг третий";
        }
    }

    private void setupProducts(String recipeTitle) {
        // Очищаем оба списка
        productsList.removeAllViews();
        LinearLayout productsPreviewContainer = findViewById(R.id.products_preview_container);
        if (productsPreviewContainer != null) {
            productsPreviewContainer.removeAllViews();
        }

        // Создаем список продуктов в зависимости от рецепта
        List<Product> products = new ArrayList<>();

        switch (recipeTitle) {
            case "Малиновый Тарт":
                products.add(new Product("Малина", "200 г"));
                products.add(new Product("Мука", "300 г"));
                products.add(new Product("Сахар", "150 г"));
                products.add(new Product("Масло", "100 г"));
                products.add(new Product("Яйца", "2 шт"));
                products.add(new Product("Ванилин", "1 ч.л."));
                break;
            case "Фруктовый Салат":
                products.add(new Product("Яблоко", "1 шт"));
                products.add(new Product("Банан", "2 шт"));
                products.add(new Product("Апельсин", "1 шт"));
                products.add(new Product("Киви", "2 шт"));
                products.add(new Product("Виноград", "100 г"));
                products.add(new Product("Йогурт", "150 мл"));
                products.add(new Product("Мед", "2 ст.л."));
                break;
            case "Овощное Рагу":
                products.add(new Product("Картофель", "3 шт"));
                products.add(new Product("Морковь", "2 шт"));
                products.add(new Product("Лук", "1 шт"));
                products.add(new Product("Кабачок", "1 шт"));
                products.add(new Product("Перец", "2 шт"));
                products.add(new Product("Помидоры", "3 шт"));
                products.add(new Product("Чеснок", "3 зуб."));
                products.add(new Product("Масло", "3 ст.л."));
                break;
            case "Овсяная каша":
                products.add(new Product("Овсяные хлопья", "100 г"));
                products.add(new Product("Молоко", "300 мл"));
                products.add(new Product("Вода", "100 мл"));
                products.add(new Product("Сахар", "2 ст.л."));
                products.add(new Product("Соль", "щепотка"));
                products.add(new Product("Сливочное масло", "20 г"));
                break;
            case "Омлет с сыром":
                products.add(new Product("Яйца", "3 шт"));
                products.add(new Product("Молоко", "50 мл"));
                products.add(new Product("Сыр", "70 г"));
                products.add(new Product("Соль", "по вкусу"));
                products.add(new Product("Перец", "по вкусу"));
                products.add(new Product("Зелень", "для подачи"));
                products.add(new Product("Сливочное масло", "20 г"));
                break;
            case "Блинчики":
                products.add(new Product("Мука", "200 г"));
                products.add(new Product("Яйца", "2 шт"));
                products.add(new Product("Молоко", "500 мл"));
                products.add(new Product("Сахар", "2 ст.л."));
                products.add(new Product("Соль", "щепотка"));
                products.add(new Product("Растительное масло", "2 ст.л."));
                products.add(new Product("Сливочное масло", "для смазывания"));
                break;
            case "Смузи боул":
                products.add(new Product("Бананы", "2 шт"));
                products.add(new Product("Малина", "50 г"));
                products.add(new Product("Йогурт", "150 мл"));
                products.add(new Product("Мед", "1 ст.л."));
                products.add(new Product("Гранола", "30 г"));
                break;
            case "Паста Карбонара":
                products.add(new Product("Спагетти", "200 г"));
                products.add(new Product("Бекон", "150 г"));
                products.add(new Product("Яйца", "2 шт"));
                products.add(new Product("Сыр пармезан", "50 г"));
                products.add(new Product("Чеснок", "2 зуб."));
                products.add(new Product("Соль", "по вкусу"));
                products.add(new Product("Перец черный", "по вкусу"));
                products.add(new Product("Оливковое масло", "1 ст.л."));
                break;
            case "Салат Цезарь":
                products.add(new Product("Куриное филе", "200 г"));
                products.add(new Product("Салат романо", "1 кочан"));
                products.add(new Product("Помидоры черри", "100 г"));
                products.add(new Product("Багет", "50 г"));
                products.add(new Product("Сыр пармезан", "50 г"));
                products.add(new Product("Яйца", "1 шт"));
                products.add(new Product("Чеснок", "2 зуб."));
                products.add(new Product("Майонез", "3 ст.л."));
                products.add(new Product("Горчица", "1 ч.л."));
                products.add(new Product("Лимонный сок", "1 ст.л."));
                break;
            case "Суп Том Ям":
                products.add(new Product("Креветки", "200 г"));
                products.add(new Product("Шампиньоны", "150 г"));
                products.add(new Product("Лимонная трава", "2 стебля"));
                products.add(new Product("Лайм", "1 шт"));
                products.add(new Product("Имбирь", "20 г"));
                products.add(new Product("Чили перец", "1 шт"));
                products.add(new Product("Кокосовое молоко", "200 мл"));
                products.add(new Product("Кинза", "для подачи"));
                products.add(new Product("Рыбный соус", "2 ст.л."));
                break;
            case "Бургер":
                products.add(new Product("Булочки", "2 шт"));
                products.add(new Product("Говяжий фарш", "300 г"));
                products.add(new Product("Сыр", "2 ломтика"));
                products.add(new Product("Помидор", "1 шт"));
                products.add(new Product("Лук", "1/2 шт"));
                products.add(new Product("Салат листовой", "4 листа"));
                products.add(new Product("Кетчуп", "2 ст.л."));
                products.add(new Product("Майонез", "2 ст.л."));
                products.add(new Product("Соль", "по вкусу"));
                products.add(new Product("Перец", "по вкусу"));
                break;
            case "Стейк с овощами":
                products.add(new Product("Стейк говяжий", "300 г"));
                products.add(new Product("Картофель", "3 шт"));
                products.add(new Product("Морковь", "2 шт"));
                products.add(new Product("Кабачок", "1 шт"));
                products.add(new Product("Болгарский перец", "1 шт"));
                products.add(new Product("Чеснок", "3 зуб."));
                products.add(new Product("Розмарин", "2 веточки"));
                products.add(new Product("Оливковое масло", "3 ст.л."));
                products.add(new Product("Соль", "по вкусу"));
                products.add(new Product("Перец", "по вкусу"));
                break;
            case "Лосось на гриле":
                products.add(new Product("Филе лосося", "400 г"));
                products.add(new Product("Лимон", "1 шт"));
                products.add(new Product("Укроп", "пучок"));
                products.add(new Product("Чеснок", "2 зуб."));
                products.add(new Product("Оливковое масло", "2 ст.л."));
                products.add(new Product("Соль", "по вкусу"));
                products.add(new Product("Перец", "по вкусу"));
                break;
            case "Курица терияки":
                products.add(new Product("Куриное филе", "500 г"));
                products.add(new Product("Соевый соус", "60 мл"));
                products.add(new Product("Мед", "2 ст.л."));
                products.add(new Product("Чеснок", "3 зуб."));
                products.add(new Product("Имбирь", "20 г"));
                products.add(new Product("Крахмал", "1 ст.л."));
                products.add(new Product("Зеленый лук", "для подачи"));
                break;
            case "Чизкейк":
                products.add(new Product("Печенье", "200 г"));
                products.add(new Product("Сливочное масло", "100 г"));
                products.add(new Product("Сливочный сыр", "500 г"));
                products.add(new Product("Сахар", "150 г"));
                products.add(new Product("Сметана", "200 г"));
                products.add(new Product("Яйца", "3 шт"));
                products.add(new Product("Ванильный экстракт", "1 ч.л."));
                products.add(new Product("Лимонная цедра", "1 ч.л."));
                break;
            case "Яблочный пирог":
                products.add(new Product("Яблоки", "5 шт"));
                products.add(new Product("Мука", "300 г"));
                products.add(new Product("Сахар", "200 г"));
                products.add(new Product("Сливочное масло", "150 г"));
                products.add(new Product("Яйца", "2 шт"));
                products.add(new Product("Корица", "1 ч.л."));
                products.add(new Product("Соль", "щепотка"));
                break;
        }

        LayoutInflater inflater = LayoutInflater.from(this);

        // Добавляем продукты в компактный горизонтальный список с НОВЫМ ДИЗАЙНОМ
        if (productsPreviewContainer != null) {
            for (Product product : products) {
                // НОВЫЙ компактный вид с картинкой и акцентным фоном
                View productChipView = inflater.inflate(R.layout.item_product_chip, productsPreviewContainer, false);
                TextView productChipName = productChipView.findViewById(R.id.product_chip_name);
                ImageView productChipIcon = productChipView.findViewById(R.id.product_chip_icon);

                productChipName.setText(product.getName());
                productChipIcon.setImageResource(getProductIconResource(product.getName()));
                productsPreviewContainer.addView(productChipView);

                // Полный вид (название + количество) оставляем как есть
                View productView = inflater.inflate(R.layout.item_product, productsList, false);
                TextView productName = productView.findViewById(R.id.product_name);
                TextView productQuantity = productView.findViewById(R.id.product_quantity);
                productName.setText(product.getName());
                productQuantity.setText(product.getQuantity());
                productsList.addView(productView);
            }
        }
    }

    // НОВЫЙ МЕТОД для получения иконки продукта
    private int getProductIconResource(String productName) {
        String lowerName = productName.toLowerCase();

        if (lowerName.contains("малина") || lowerName.contains("ягода")) {
            return R.drawable.ic_berries;
        } else if (lowerName.contains("мука")) {
            return R.drawable.ic_flour;
        } else if (lowerName.contains("сахар")) {
            return R.drawable.ic_sugar;
        } else if (lowerName.contains("слив")) {
            return R.drawable.ic_butter;
        } else if (lowerName.contains("яйц")) {
            return R.drawable.ic_egg;
        } else if (lowerName.contains("яблок")) {
            return R.drawable.ic_apple;
        } else if (lowerName.contains("банан")) {
            return R.drawable.ic_banana;
        } else if (lowerName.contains("морков")) {
            return R.drawable.ic_carrot;
        } else if (lowerName.contains("помидор") || lowerName.contains("томат")) {
            return R.drawable.ic_pomidor;
        } else if (lowerName.contains("картош") || lowerName.contains("картоф")) {
            return R.drawable.ic_potato;
        } else if (lowerName.contains("лук") || lowerName.contains("лука")) {
            return R.drawable.ic_red_onion;
        } else if (lowerName.contains("чеснок")) {
            return R.drawable.ic_garlic;
        } else if (lowerName.contains("куриц") || lowerName.contains("фил")) {
            return R.drawable.ic_chekin_files;
        } else if (lowerName.contains("говя") || lowerName.contains("мясо")) {
            return R.drawable.ic_beef;
        } else if (lowerName.contains("бекон")) {
            return R.drawable.ic_bacon;
        } else if (lowerName.contains("сыр")) {
            return R.drawable.ic_cheese;
        } else if (lowerName.contains("молок")) {
            return R.drawable.ic_milk;
        } else if (lowerName.contains("йогурт")) {
            return R.drawable.ic_yogurt;
        } else if (lowerName.contains("рисовый уксус")) {
            return R.drawable.ic_rice_uksos;
        } else if (lowerName.contains("спагетти") || lowerName.contains("макарон")) {
            return R.drawable.ic_spaghetti;
        } else if (lowerName.contains("оливковое масло")) {
            return R.drawable.ic_olive_oil;
        } else if (lowerName.contains("соль")) {
            return R.drawable.ic_salt;
        } else if (lowerName.contains("мед")) {
            return R.drawable.ic_honey;
        } else if (lowerName.contains("лимон")) {
            return R.drawable.ic_lemon;
        } else if (lowerName.contains("лайм")) {
            return R.drawable.ic_lime;
        } else if (lowerName.contains("салат") || lowerName.contains("латук")) {
            return R.drawable.ic_lettuce_iceberg;
        } else if (lowerName.contains("перец чили")) {
            return R.drawable.perchic_chily;
        } else if (lowerName.contains("перец")) {
            return R.drawable.ic_perec;
        } else if (lowerName.contains("кокосовое молоко")) {
            return R.drawable.ic_coconat_milk;
        } else if (lowerName.contains("вода")) {
            return R.drawable.ic_water;
        } else if (lowerName.contains("багет") || lowerName.contains("французский хлеб")) {
            return R.drawable.ic_baget;
        } else if (lowerName.contains("печенье") || lowerName.contains("бисквит")) {
            return R.drawable.ic_cookies;
        } else if (lowerName.contains("кукурузный крахмал") || lowerName.contains("кукурузная мука")) {
            return R.drawable.ic_corn_krahmal;
        } else if (lowerName.contains("горчица")) {
            return R.drawable.ic_gorchica;
        } else if (lowerName.contains("кетчуп")) {
            return R.drawable.ic_ketchup;
        } else if (lowerName.contains("корица")) {
            return R.drawable.ic_korica;
        } else if (lowerName.contains("крахмал")) {
            return R.drawable.ic_krachmal;
        } else if (lowerName.contains("креветка") || lowerName.contains("креветки")) {
            return R.drawable.ic_krevetka;
        } else if (lowerName.contains("лемонграсс") || lowerName.contains("лимонная трава")) {
            return R.drawable.ic_lemongrass;
        } else if (lowerName.contains("майонез")) {
            return R.drawable.ic_maionez;
        } else if (lowerName.contains("овсян") || lowerName.contains("гран")) {
            return R.drawable.ic_ovsyanka;
        } else if (lowerName.contains("розмарин")) {
            return R.drawable.ic_razmarin;
        } else if (lowerName.contains("шамп")) {
            return R.drawable.ic_shpiony;
        } else if (lowerName.contains("сахарная пудра") || lowerName.contains("пудра сахарная")) {
            return R.drawable.ic_shugar_powder;
        } else if (lowerName.contains("смесь овощ") || lowerName.contains("овощная смесь")) {
            return R.drawable.ic_smes_ovohey;
        } else if (lowerName.contains("соевый соус") || lowerName.contains("соус соевый")) {
            return R.drawable.ic_soevy_sous;
        } else if (lowerName.contains("укроп") || lowerName.contains("зелен")) {
            return R.drawable.ic_ukrip;
        } else if (lowerName.contains("ванильный экстракт") || lowerName.contains("ванил")) {
            return R.drawable.ic_vanila_ekstrakt;
        } else if (lowerName.contains("кабачок") || lowerName.contains("цукини")) {
            return R.drawable.ic_kabachock;
        } else if (lowerName.contains("желатин")) {
            return R.drawable.ic_ghelatin;
        } else if (lowerName.contains("булочка") || lowerName.contains("булка")) {
            return R.drawable.ic_bulochki_brushe;
        } else if (lowerName.contains("имбирь")) {
            return R.drawable.ic_imbeer;
        } else if (lowerName.contains("перец болгарский") || lowerName.contains("болгарский перец")) {
            return R.drawable.ic_balgarko_peper;
        } else if (lowerName.contains("баклажан") || lowerName.contains("синеньк")) {
            return R.drawable.ic_baclajan;
        } else if (lowerName.contains("фарш") || lowerName.contains("говяжий фарш") || lowerName.contains("мясной фарш")) {
            return R.drawable.ic_farsh_gov;
        } else if (lowerName.contains("лос") || lowerName.contains("сёмга")) {
            return R.drawable.ic_losos;
        } else if (lowerName.contains("сливки") || lowerName.contains("сливочные")) {
            return R.drawable.ic_slivky;
        } else if (lowerName.contains("растительн")) {
            return R.drawable.ic_maslo;
        } else if (lowerName.contains("бул")) {
            return R.drawable.ic_bulochki_brushe;
        }

        // ОБЯЗАТЕЛЬНЫЙ возврат по умолчанию в конце метода
        return R.drawable.ic_ingredient_default;
    }

    private void setupProductsSlider() {
        View productsHeader = (View) findViewById(R.id.products_list).getParent();
        ImageView arrowIcon = findViewById(R.id.arrow_icon);
        HorizontalScrollView productsPreview = findViewById(R.id.products_preview);

        if (productsHeader != null && arrowIcon != null && productsPreview != null) {
            productsHeader.setOnClickListener(v -> {
                if (isProductsExpanded) {
                    // Скрываем полный список, показываем компактный
                    productsList.setVisibility(View.GONE);
                    productsPreview.setVisibility(View.VISIBLE);
                    arrowIcon.animate().rotation(0).setDuration(300).start();
                } else {
                    // Показываем полный список, скрываем компактный
                    productsList.setVisibility(View.VISIBLE);
                    productsPreview.setVisibility(View.GONE);
                    arrowIcon.animate().rotation(180).setDuration(300).start();
                }
                isProductsExpanded = !isProductsExpanded;
            });
        }
    }

    private void setupExportPdfButton() {
        exportPdfButton = findViewById(R.id.export_pdf_button);
        if (exportPdfButton != null) {
            exportPdfButton.setOnClickListener(v -> exportRecipeToPdf());
        } else {
            // Fallback если кнопка не найдена
            Toast.makeText(this, "Кнопка PDF не найдена", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportRecipeToPdf() {
        // Собираем данные
        String title = currentRecipe.getTitle();
        String description = ((TextView) findViewById(R.id.recipe_detail_description)).getText().toString();
        String steps = ((TextView) findViewById(R.id.recipe_steps)).getText().toString();

        // Собираем теги
        List<String> tagList = new ArrayList<>();
        for (int i = 0; i < tagsContainer.getChildCount(); i++) {
            android.view.View child = tagsContainer.getChildAt(i);
            if (child instanceof com.google.android.material.chip.Chip) {
                tagList.add(((com.google.android.material.chip.Chip) child).getText().toString());
            }
        }

        // Собираем продукты
        List<Product> productList = new ArrayList<>();
        for (int i = 0; i < productsList.getChildCount(); i++) {
            android.view.View child = productsList.getChildAt(i);
            TextView nameView = child.findViewById(R.id.product_name);
            TextView quantityView = child.findViewById(R.id.product_quantity);
            if (nameView != null && quantityView != null) {
                productList.add(new Product(
                        nameView.getText().toString(),
                        quantityView.getText().toString()
                ));
            }
        }

        // Получаем ID изображения
        int imageResId = getDetailImageResource(currentRecipe.getTitle());

        // Показываем прогресс
        Toast.makeText(this, "Создание PDF...", Toast.LENGTH_SHORT).show();

        // Экспортируем в фоновом потоке
        new Thread(() -> {
            File pdfFile = pdfExporter.exportRecipeToPdf(
                    title, description, steps,
                    tagList, productList, imageResId
            );

            runOnUiThread(() -> {
                if (pdfFile != null && pdfFile.exists()) {
                    // Показываем уведомление об успехе
                    Toast.makeText(this,
                            "PDF сохранен: " + pdfFile.getName(),
                            Toast.LENGTH_LONG).show();

                    // Предлагаем поделиться
                    showPdfShareDialog(pdfFile);
                } else {
                    Toast.makeText(this,
                            "Ошибка при создании PDF",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void showPdfShareDialog(File pdfFile) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("PDF создан успешно!");
        builder.setMessage("Файл сохранен в: " + pdfFile.getPath());

        builder.setPositiveButton("Поделиться", (dialog, which) -> sharePdfFile(pdfFile));
        builder.setNegativeButton("Открыть", (dialog, which) -> openPdfFile(pdfFile));
        builder.setNeutralButton("ОК", null);

        builder.show();
    }

    private void sharePdfFile(File pdfFile) {
        try {
            Uri fileUri = PdfExporter.getUriForFile(this, pdfFile);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Рецепт: " + currentRecipe.getTitle());
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Поделиться рецептом"));
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка при отправке файла", Toast.LENGTH_SHORT).show();
        }
    }

    private void openPdfFile(File pdfFile) {
        try {
            Uri fileUri = PdfExporter.getUriForFile(this, pdfFile);

            Intent openIntent = new Intent(Intent.ACTION_VIEW);
            openIntent.setDataAndType(fileUri, "application/pdf");
            openIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(openIntent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Установите приложение для просмотра PDF",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Класс для продукта
    public static class Product {
        private String name;
        private String quantity;

        public Product(String name, String quantity) {
            this.name = name;
            this.quantity = quantity;
        }

        public String getName() {
            return name;
        }

        public String getQuantity() {
            return quantity;
        }
    }
} // Конец класса RecipeDetailActivity
    // Класс для продукта
