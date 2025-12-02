package com.example.recipebooktstu;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;


import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.navigation.NavigationView;
import com.example.recipebooktstu.utils.CustomSearchViewHelper;

import java.util.ArrayList;
import java.util.List;




public class MainActivity extends AppCompatActivity {

    private SearchView searchView;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton burgerBtn;
    private ImageButton filterBtn;
    private BottomNavigationView bottomNavigationView;
    private LinearLayout recommendationsContainer;
    private LinearLayout collectionContainer;

    // Добавленные поля для фильтров
    private RecipeFilters currentFilters = new RecipeFilters();
    private List<Recipe> allRecipes = new ArrayList<>();
    private List<Recipe> filteredRecipes = new ArrayList<>();

    // ПОЛЯ ДЛЯ ПОИСКА
    private String currentSearchQuery = "";
    private List<Recipe> searchResults = new ArrayList<>();
    private boolean isSearchActive = false;

    private FavoritesManager favoritesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        favoritesManager = FavoritesManager.getInstance(this);

        initializeViews();
        setupCustomSearchView();
        setupBurgerMenu();
        setupFilterDialog();
        setupBottomNavigation();
        setupRecyclerViews();
        disableBottomNavTooltips();
    }

    private void initializeViews() {
        searchView = findViewById(R.id.search_view);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        burgerBtn = findViewById(R.id.burger_btn);
        filterBtn = findViewById(R.id.filter_btn);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        recommendationsContainer = findViewById(R.id.recommendations_container);
        collectionContainer = findViewById(R.id.collection_container);
    }

    private void setupRecyclerViews() {
        // Заполняем рекомендации
        setupRecommendations();

        // Заполняем подборку
        setupCollection();
    }

    private void setupRecommendations() {
        Log.d("FILTERS", "=== СОЗДАНИЕ РЕКОМЕНДАЦИЙ ===");
        Log.d("FILTERS", "Фильтры активны: " + currentFilters.isActive());
        Log.d("FILTERS", "Поиск активен: " + isSearchActive);
        Log.d("FILTERS", "Всего рецептов: " + allRecipes.size());
        Log.d("FILTERS", "Отфильтрованных: " + filteredRecipes.size());

        // Очищаем контейнер
        recommendationsContainer.removeAllViews();

        // ИНИЦИАЛИЗИРУЕМ РЕЦЕПТЫ ЕСЛИ СПИСОК ПУСТОЙ
        if (allRecipes.isEmpty()) {
            Log.d("FILTERS", "Инициализируем рецепты...");

            // Создаем тестовые данные с ПРАВИЛЬНЫМИ названиями категорий как в чипах
            allRecipes.add(new Recipe("Овсяная каша", "Питательная каша с ягодами", R.drawable.recipe_kasha_ovsyanka, "Завтрак", 15, "Легко"));
            allRecipes.add(new Recipe("Омлет с сыром", "Пышный омлет с сыром", R.drawable.recipe_omlet_cheesee, "Завтрак", 10, "Легко"));
            allRecipes.add(new Recipe("Блинчики", "Тонкие блинчики с вареньем", R.drawable.recipe_blinchiky_recipr, "Завтрак", 25, "Средне"));
            allRecipes.add(new Recipe("Смузи боул", "Фруктовый смузи с гранолой", R.drawable.recipe_smuzy_boul, "Завтрак", 5, "Легко"));

            // ОБЕДЫ
            allRecipes.add(new Recipe("Паста Карбонара", "Итальянская классика", R.drawable.recipe_carbonara, "Обед", 20, "Средне"));
            allRecipes.add(new Recipe("Салат Цезарь", "Классический салат с курицей", R.drawable.recipe_cesar, "Обед", 15, "Легко"));
            allRecipes.add(new Recipe("Суп Том Ям", "Острый тайский суп", R.drawable.recipe_tom_yam, "Обед", 30, "Сложно"));
            allRecipes.add(new Recipe("Бургер", "Домашний бургер с котлетой", R.drawable.recipe_burger_domashniy, "Обед", 25, "Средне"));

            // УЖИНЫ
            allRecipes.add(new Recipe("Овощное Рагу", "Ароматное блюдо с сезонными овощами", R.drawable.recipe_vegetable_stew, "Ужин", 40, "Средне"));
            allRecipes.add(new Recipe("Стейк с овощами", "Сочное мясо с гарниром", R.drawable.recipe_steak_vegetables, "Ужин", 25, "Сложно"));
            allRecipes.add(new Recipe("Лосось на гриле", "Рыба с лимоном и травами", R.drawable.recipe_losos_gril, "Ужин", 20, "Средне"));
            allRecipes.add(new Recipe("Курица терияки", "Курица в сладком соусе", R.drawable.recipe_kurica_teriyaky, "Ужин", 30, "Средне"));

            // ДЕСЕРТЫ
            allRecipes.add(new Recipe("Малиновый Тарт", "Сладкий десерт с ягодной начинкой", R.drawable.recipe_raspberry_tart, "Десерт", 45, "Средне"));

            allRecipes.add(new Recipe("Чизкейк", "Нежный чизкейк с ягодами", R.drawable.recipe_cheezcake, "Десерт", 60, "Сложно"));
            allRecipes.add(new Recipe("Яблочный пирог", "Ароматный домашний пирог", R.drawable.recipe_aple_pie, "Десерт", 50, "Средне"));

            Log.d("FILTERS", "Рецепты инициализированы: " + allRecipes.size());
        }

        // Определяем какие рецепты показывать
        List<Recipe> recipesToShow;
        if (currentFilters.isActive()) {
            recipesToShow = filteredRecipes;
            Log.d("FILTERS", "Показываем ОТФИЛЬТРОВАННЫЕ рецепты: " + recipesToShow.size());
        } else {
            recipesToShow = allRecipes;
            Log.d("FILTERS", "Показываем ВСЕ рецепты: " + recipesToShow.size());
        }

        // Если фильтры активны и ничего не найдено
        if (currentFilters.isActive() && recipesToShow.isEmpty()) {
            Log.d("FILTERS", "Показываем сообщение 'не найдено'");

            // Показываем сообщение, если ничего не найдено
            TextView noResults = new TextView(this);
            noResults.setText("Рецепты не найдены\nПопробуйте изменить фильтры");
            noResults.setGravity(Gravity.CENTER);
            noResults.setTextSize(16);
            noResults.setTextColor(Color.GRAY);
            noResults.setPadding(0, 100, 0, 100);
            recommendationsContainer.addView(noResults);

            // Добавляем кнопку сброса
            Button resetBtn = new Button(this);
            resetBtn.setText("Сбросить фильтры");
            resetBtn.setBackgroundColor(Color.parseColor("#FF6200EE")); // accent color
            resetBtn.setTextColor(Color.WHITE);
            resetBtn.setOnClickListener(v -> {
                Log.d("FILTERS", "Сброс фильтров из кнопки");
                currentFilters.reset();
                updateRecipesDisplay();
                Toast.makeText(this, "Фильтры сброшены", Toast.LENGTH_SHORT).show();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.gravity = Gravity.CENTER;
            resetBtn.setLayoutParams(params);
            recommendationsContainer.addView(resetBtn);
            return;
        }

        // Динамически добавляем карточки
        LayoutInflater inflater = LayoutInflater.from(this);
        Log.d("FILTERS", "Добавляем карточки: " + recipesToShow.size());

        for (Recipe recipe : recipesToShow) {
            View cardView = inflater.inflate(R.layout.item_recipe_card_vertical, recommendationsContainer, false);

            TextView title = cardView.findViewById(R.id.recipe_title);
            TextView description = cardView.findViewById(R.id.recipe_description);
            ImageView image = cardView.findViewById(R.id.recipe_image);
            ImageButton favoriteButton = cardView.findViewById(R.id.btn_favorite);

            title.setText(recipe.getTitle());
            description.setText(recipe.getDescription());
            image.setImageResource(recipe.getImageResource());

            // Проверяем, есть ли рецепт в избранном
            boolean isFavorite = favoritesManager.isFavorite(recipe);
            updateFavoriteButton(favoriteButton, isFavorite);

            // Обработчик кнопки избранного
            favoriteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleFavorite(recipe, favoriteButton);
                }
            });

            // Делаем карточку кликабельной
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openRecipeDetail(recipe);
                }
            });

            recommendationsContainer.addView(cardView);
            Log.d("FILTERS", "Добавлена карточка: " + recipe.getTitle());

        }

        Log.d("FILTERS", "Всего добавлено карточек: " + recommendationsContainer.getChildCount());
    }

    // Метод для открытия страницы рецепта
    private void openRecipeDetail(Recipe recipe) {
        Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_description", recipe.getDescription());
        intent.putExtra("recipe_image", recipe.getImageResource());
        startActivity(intent);

        // Анимация перехода
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void setupCollection() {
        // Очищаем контейнер
        collectionContainer.removeAllViews();

        // Создаем другие блюда для подборки
        List<CollectionItem> collectionItems = new ArrayList<>();
        collectionItems.add(new CollectionItem("Кекс ежевичный", R.drawable.keks));
        collectionItems.add(new CollectionItem("Ролл с лососем", R.drawable.rolly));
        collectionItems.add(new CollectionItem("Чизбургер", R.drawable.burger));
        collectionItems.add(new CollectionItem("Японские моти", R.drawable.moti));
        collectionItems.add(new CollectionItem("Оливье", R.drawable.olivie));

        // Динамически добавляем карточки подборки
        LayoutInflater inflater = LayoutInflater.from(this);
        for (CollectionItem item : collectionItems) {
            View cardView = inflater.inflate(R.layout.item_category_collection_horizontal, collectionContainer, false);

            TextView name = cardView.findViewById(R.id.collection_name);
            ImageView image = cardView.findViewById(R.id.collection_image);

            name.setText(item.getName());
            image.setImageResource(item.getImageResource());

            collectionContainer.addView(cardView);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                // Уже на главной
                return true;
            } else if (itemId == R.id.nav_favorites) {
                // Переход на страницу избранного
                Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.nav_add) {
                // Кнопка добавления рецепта - ПЕРЕХОД НА НОВУЮ СТРАНИЦУ
                Intent intent = new Intent(MainActivity.this, AddRecipeActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.nav_notes) {
                // Переход на страницу заметок
                Intent intent = new Intent(MainActivity.this, NotesActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }

            return false;
        });

        // Устанавливаем выделение "Главная" как активное
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void showAddRecipeDialog() {

    }

    private void disableBottomNavTooltips() {
        // Убираем всплывающие подсказки при долгом нажатии
        View bottomNavView = bottomNavigationView.getChildAt(0);
        if (bottomNavView != null) {
            bottomNavView.setTooltipText(null);
        }

        // Альтернативный способ - отключаем tooltip для всех элементов
        for (int i = 0; i < bottomNavigationView.getMenu().size(); i++) {
            View view = bottomNavigationView.findViewById(bottomNavigationView.getMenu().getItem(i).getItemId());
            if (view != null) {
                view.setTooltipText(null);
            }
        }
    }

    private void showFragment(String fragmentName) {
        // Здесь вы можете добавить логику отображения соответствующих фрагментов
        // Временно оставляем Toast для демонстрации
        // Toast.makeText(this, "Переход на: " + fragmentName, Toast.LENGTH_SHORT).show();
    }

    // ========================= ПОИСК =========================
    private void setupCustomSearchView() {
        CustomSearchViewHelper.customizeSearchView(
                searchView,
                R.drawable.ic_custom_search,
                R.drawable.ic_check_mark
        );

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                // Скрываем клавиатуру после поиска
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    // Если строка поиска очищена
                    clearSearch();
                }
                return false;
            }
        });

        // Обработчик кнопки закрытия (крестика)
        ImageView closeButton = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        if (closeButton != null) {
            closeButton.setOnClickListener(v -> {
                searchView.setQuery("", false);
                clearSearch();
            });
        }
    }

    private void performSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            clearSearch();
            return;
        }

        String searchQuery = query.trim().toLowerCase();
        currentSearchQuery = searchQuery;
        isSearchActive = true;

        // Фильтруем рецепты по запросу
        searchResults.clear();

        // Определяем, в каком списке искать
        List<Recipe> sourceList;
        if (currentFilters.isActive()) {
            sourceList = filteredRecipes;
            Log.d("SEARCH", "Ищем в отфильтрованных рецептах: " + filteredRecipes.size());
        } else {
            sourceList = allRecipes;
            Log.d("SEARCH", "Ищем во всех рецептах: " + allRecipes.size());
        }

        for (Recipe recipe : sourceList) {
            // Ищем в названии, описании и категории
            if (recipe.getTitle().toLowerCase().contains(searchQuery) ||
                    recipe.getDescription().toLowerCase().contains(searchQuery) ||
                    recipe.getCategory().toLowerCase().contains(searchQuery)) {

                searchResults.add(recipe);
                Log.d("SEARCH", "Найден рецепт: " + recipe.getTitle());
            }
        }

        Log.d("SEARCH", "Найдено рецептов: " + searchResults.size());
        updateSearchDisplay();
    }

    private void clearSearch() {
        currentSearchQuery = "";
        isSearchActive = false;
        searchResults.clear();
        updateRecipesDisplay();

        // Обновляем заголовки
        updateTitles();
        Log.d("SEARCH", "Поиск очищен");
    }

    private void updateSearchDisplay() {
        Log.d("SEARCH", "Обновление UI поиска. Найдено: " + searchResults.size());

        if (searchResults.isEmpty() && !currentSearchQuery.isEmpty()) {
            // Показываем сообщение "ничего не найдено"
            showNoSearchResults();
        } else if (!searchResults.isEmpty()) {
            // Показываем результаты поиска
            showSearchResults();
        }

        updateTitles();
    }

    private void showSearchResults() {
        // Очищаем контейнер
        recommendationsContainer.removeAllViews();

        // Изменяем заголовок
        TextView recommendationsTitle = findViewById(R.id.recommendations_title);
        if (recommendationsTitle != null) {
            recommendationsTitle.setText("Результаты поиска: \"" + currentSearchQuery + "\"");
        }

        // Скрываем подборку
        LinearLayout collectionSection = findViewById(R.id.collection_container);
        TextView collectionTitle = findViewById(R.id.collection_title);
        if (collectionSection != null) collectionSection.setVisibility(View.GONE);
        if (collectionTitle != null) collectionTitle.setVisibility(View.GONE);

        // Динамически добавляем найденные рецепты
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Recipe recipe : searchResults) {
            View cardView = inflater.inflate(R.layout.item_recipe_card_vertical, recommendationsContainer, false);

            TextView title = cardView.findViewById(R.id.recipe_title);
            TextView description = cardView.findViewById(R.id.recipe_description);
            ImageView image = cardView.findViewById(R.id.recipe_image);
            ImageButton favoriteButton = cardView.findViewById(R.id.btn_favorite);

            title.setText(recipe.getTitle());
            description.setText(recipe.getDescription());
            image.setImageResource(recipe.getImageResource());

            // Подсветка найденного текста
            highlightSearchText(title, currentSearchQuery);
            highlightSearchText(description, currentSearchQuery);

            // Проверяем, есть ли рецепт в избранном
            boolean isFavorite = favoritesManager.isFavorite(recipe);
            updateFavoriteButton(favoriteButton, isFavorite);

            // Обработчик кнопки избранного
            favoriteButton.setOnClickListener(v -> toggleFavorite(recipe, favoriteButton));

            // Делаем карточку кликабельной
            cardView.setOnClickListener(v -> openRecipeDetail(recipe));

            recommendationsContainer.addView(cardView);
        }
    }

    private void showNoSearchResults() {
        // Очищаем контейнер
        recommendationsContainer.removeAllViews();

        // Изменяем заголовок
        TextView recommendationsTitle = findViewById(R.id.recommendations_title);
        if (recommendationsTitle != null) {
            recommendationsTitle.setText("Ничего не найдено");
        }

        // Скрываем подборку
        LinearLayout collectionSection = findViewById(R.id.collection_container);
        TextView collectionTitle = findViewById(R.id.collection_title);
        if (collectionSection != null) collectionSection.setVisibility(View.GONE);
        if (collectionTitle != null) collectionTitle.setVisibility(View.GONE);

        // Создаем сообщение
        LinearLayout noResultsLayout = new LinearLayout(this);
        noResultsLayout.setOrientation(LinearLayout.VERTICAL);
        noResultsLayout.setGravity(Gravity.CENTER);
        noResultsLayout.setPadding(0, 100, 0, 100);

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_search_empty);
        icon.setColorFilter(Color.GRAY);

        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                120, 120
        );
        iconParams.gravity = Gravity.CENTER;
        iconParams.bottomMargin = 24;
        icon.setLayoutParams(iconParams);

        TextView message1 = new TextView(this);
        message1.setText("По запросу \"" + currentSearchQuery + "\" ничего не найдено");
        message1.setTextSize(16);
        message1.setTextColor(Color.GRAY);
        message1.setGravity(Gravity.CENTER);

        TextView message2 = new TextView(this);
        message2.setText("Попробуйте изменить запрос или фильтры");
        message2.setTextSize(14);
        message2.setTextColor(Color.LTGRAY);
        message2.setGravity(Gravity.CENTER);
        message2.setPadding(0, 8, 0, 0);

        Button resetSearchBtn = new Button(this);
        resetSearchBtn.setText("Очистить поиск");
        resetSearchBtn.setBackgroundColor(getResources().getColor(R.color.accent));
        resetSearchBtn.setTextColor(Color.WHITE);
        resetSearchBtn.setOnClickListener(v -> {
            searchView.setQuery("", false);
            clearSearch();
        });

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.gravity = Gravity.CENTER;
        btnParams.topMargin = 24;
        resetSearchBtn.setLayoutParams(btnParams);

        noResultsLayout.addView(icon);
        noResultsLayout.addView(message1);
        noResultsLayout.addView(message2);
        noResultsLayout.addView(resetSearchBtn);

        recommendationsContainer.addView(noResultsLayout);
    }

    // Подсветка найденного текста
    private void highlightSearchText(TextView textView, String searchQuery) {
        String text = textView.getText().toString().toLowerCase();
        String search = searchQuery.toLowerCase();

        if (text.contains(search)) {
            SpannableString spannable = new SpannableString(textView.getText());

            int startIndex = text.indexOf(search);
            while (startIndex >= 0) {
                int endIndex = startIndex + search.length();
                spannable.setSpan(
                        new BackgroundColorSpan(Color.YELLOW),
                        startIndex, endIndex,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                spannable.setSpan(
                        new ForegroundColorSpan(Color.BLACK),
                        startIndex, endIndex,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                startIndex = text.indexOf(search, endIndex);
            }

            textView.setText(spannable);
        }
    }

    // Обновление заголовков
    private void updateTitles() {
        TextView recommendationsTitle = findViewById(R.id.recommendations_title);
        TextView collectionTitle = findViewById(R.id.collection_title);
        LinearLayout collectionSection = findViewById(R.id.collection_container);

        if (isSearchActive) {
            if (recommendationsTitle != null) {
                recommendationsTitle.setText("Результаты поиска");
            }
            if (collectionTitle != null) collectionTitle.setVisibility(View.GONE);
            if (collectionSection != null) collectionSection.setVisibility(View.GONE);
        } else {
            if (recommendationsTitle != null) {
                recommendationsTitle.setText("Рекомендуем вам");
            }
            if (collectionTitle != null) collectionTitle.setVisibility(View.VISIBLE);
            if (collectionSection != null) collectionSection.setVisibility(View.VISIBLE);
        }
    }
    // ========================= КОНЕЦ ПОИСКА =========================

    private void setupBurgerMenu() {
        burgerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_theme) {
                Toast.makeText(this, "Смена темы", Toast.LENGTH_SHORT).show();
            } else if (itemId == R.id.nav_about) {
                Toast.makeText(this, "О приложении", Toast.LENGTH_SHORT).show();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupFilterDialog() {
        filterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFilterDialog();
            }
        });
    }

    private void showFilterDialog() {
        final Dialog filterDialog = new Dialog(this);
        filterDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        filterDialog.setContentView(R.layout.filter_dialog);

        Window window = filterDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = window.getAttributes();
            params.gravity = Gravity.CENTER;
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.dimAmount = 0.5f;
            window.setAttributes(params);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        // Инициализация элементов диалога фильтра
        SeekBar timeSeekbar = filterDialog.findViewById(R.id.time_seekbar);
        TextView timeValue = filterDialog.findViewById(R.id.time_value);
        ChipGroup categoriesGroup = filterDialog.findViewById(R.id.chip_group_categories);
        ChipGroup difficultyGroup = filterDialog.findViewById(R.id.chip_group_difficulty);
        Button btnReset = filterDialog.findViewById(R.id.btn_reset);
        Button btnApply = filterDialog.findViewById(R.id.btn_apply);

        // Восстанавливаем текущие значения фильтров
        restoreFilterStates(timeSeekbar, timeValue, categoriesGroup, difficultyGroup);

        // Обработчик SeekBar
        if (timeSeekbar != null && timeValue != null) {
            timeSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    timeValue.setText("До " + progress + " минут");
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        // Кнопка сброса
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                resetFilters(timeSeekbar, timeValue, categoriesGroup, difficultyGroup);
                // СБРАСЫВАЕМ ФИЛЬТРЫ В ПАМЯТИ
                currentFilters.reset();
                // Сбрасываем поиск
                if (isSearchActive) {
                    searchView.setQuery("", false);
                    clearSearch();
                }
                // ОБНОВЛЯЕМ ОТОБРАЖЕНИЕ
                updateRecipesDisplay();
                Toast.makeText(this, "Фильтры сброшены", Toast.LENGTH_SHORT).show();
            });
        }

        // Кнопка применения
        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                applyFiltersFromDialog(timeSeekbar, categoriesGroup, difficultyGroup);
                filterDialog.dismiss();
                applyFilters();
            });
        }

        filterDialog.show();
    }

    // Восстановление состояний фильтров
    private void restoreFilterStates(SeekBar timeSeekbar, TextView timeValue,
                                     ChipGroup categoriesGroup, ChipGroup difficultyGroup) {
        if (timeSeekbar != null) {
            timeSeekbar.setProgress(currentFilters.getMaxCookingTime());
        }
        if (timeValue != null) {
            timeValue.setText("До " + currentFilters.getMaxCookingTime() + " минут");
        }

        // Восстанавливаем выбранные категории
        if (categoriesGroup != null) {
            for (int i = 0; i < categoriesGroup.getChildCount(); i++) {
                Chip chip = (Chip) categoriesGroup.getChildAt(i);
                String category = chip.getText().toString();
                if (currentFilters.getCategories().contains(category)) {
                    chip.setChecked(true);
                }
            }
        }

        // Восстанавливаем сложность
        if (difficultyGroup != null && currentFilters.getDifficulty() != null) {
            for (int i = 0; i < difficultyGroup.getChildCount(); i++) {
                Chip chip = (Chip) difficultyGroup.getChildAt(i);
                if (chip.getText().toString().equals(currentFilters.getDifficulty())) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
    }

    // Сброс фильтров в диалоге
    private void resetFilters(SeekBar timeSeekbar, TextView timeValue,
                              ChipGroup categoriesGroup, ChipGroup difficultyGroup) {
        if (timeSeekbar != null) {
            timeSeekbar.setProgress(60);
        }
        if (timeValue != null) {
            timeValue.setText("До 60 минут");
        }
        if (categoriesGroup != null) {
            categoriesGroup.clearCheck();
        }
        if (difficultyGroup != null) {
            difficultyGroup.clearCheck();
        }
    }

    // Применение фильтров из диалога
    private void applyFiltersFromDialog(SeekBar timeSeekbar,
                                        ChipGroup categoriesGroup,
                                        ChipGroup difficultyGroup) {
        // Время приготовления
        if (timeSeekbar != null) {
            currentFilters.setMaxCookingTime(timeSeekbar.getProgress());
        }

        // Категории
        List<String> selectedCategories = new ArrayList<>();
        if (categoriesGroup != null) {
            for (int i = 0; i < categoriesGroup.getChildCount(); i++) {
                Chip chip = (Chip) categoriesGroup.getChildAt(i);
                if (chip.isChecked()) {
                    selectedCategories.add(chip.getText().toString());
                    Log.d("FILTERS", "Выбрана категория: " + chip.getText().toString());
                }
            }
        }
        currentFilters.setCategories(selectedCategories);

        // Сложность
        String selectedDifficulty = null;
        if (difficultyGroup != null) {
            int checkedId = difficultyGroup.getCheckedChipId();
            if (checkedId != View.NO_ID) {
                Chip chip = difficultyGroup.findViewById(checkedId);
                selectedDifficulty = chip.getText().toString();
                Log.d("FILTERS", "Выбрана сложность: " + selectedDifficulty);
            }
        }
        currentFilters.setDifficulty(selectedDifficulty);

        currentFilters.setActive(true);

        Log.d("FILTERS", "=== ФИЛЬТРЫ УСТАНОВЛЕНЫ ===");
        Log.d("FILTERS", "Категории: " + selectedCategories);
        Log.d("FILTERS", "Сложность: " + selectedDifficulty);
        Log.d("FILTERS", "Время: " + currentFilters.getMaxCookingTime());
        Log.d("FILTERS", "isActive: " + currentFilters.isActive());
    }

    private void applyFilters() {
        Log.d("FILTERS", "=== НАЧАЛО ФИЛЬТРАЦИИ ===");

        // Сбрасываем поиск при применении фильтров
        if (isSearchActive) {
            searchView.setQuery("", false);
            clearSearch();
        }

        // Фильтрация рецептов
        filteredRecipes.clear();

        // Отладочная информация о текущих фильтрах
        Log.d("FILTERS", "Текущие фильтры:");
        Log.d("FILTERS", " - Категории: " + currentFilters.getCategories());
        Log.d("FILTERS", " - Сложность: " + currentFilters.getDifficulty());
        Log.d("FILTERS", " - Макс. время: " + currentFilters.getMaxCookingTime());
        Log.d("FILTERS", " - isActive: " + currentFilters.isActive());

        int matchedCount = 0;
        for (Recipe recipe : allRecipes) {
            boolean matches = matchesFilters(recipe);
            Log.d("FILTERS", "Рецепт '" + recipe.getTitle() +
                    "' - Категория: " + recipe.getCategory() +
                    ", Сложность: " + recipe.getDifficulty() +
                    " - " + (matches ? "ПОДХОДИТ" : "НЕ ПОДХОДИТ"));

            if (matches) {
                filteredRecipes.add(recipe);
                matchedCount++;
            }
        }

        Log.d("FILTERS", "Найдено подходящих рецептов: " + matchedCount);
        Log.d("FILTERS", "filteredRecipes size: " + filteredRecipes.size());

        // Обновляем UI
        updateRecipesDisplay();

        String message = "Найдено рецептов: " + filteredRecipes.size();
        if (currentFilters.isActive()) {
            message += " (фильтры применены)";
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        Log.d("FILTERS", "=== ЗАВЕРШЕНИЕ ФИЛЬТРАЦИИ ===");
    }

    // Проверка соответствия рецепта фильтрам - ИСПРАВЛЕННАЯ ВЕРСИЯ
    private boolean matchesFilters(Recipe recipe) {
        Log.d("FILTERS", "Проверка: " + recipe.getTitle());

        // Проверка времени приготовления (если выбрано)
        if (currentFilters.getMaxCookingTime() > 0 &&
                recipe.getCookingTime() > currentFilters.getMaxCookingTime()) {
            Log.d("FILTERS", "  ❌ Не подходит по времени: " + recipe.getCookingTime()
                    + " > " + currentFilters.getMaxCookingTime());
            return false;
        }

        // Проверка категорий — ЛОГИКА "ИЛИ" (рецепт должен иметь ХОТЯ БЫ ОДНУ из выбранных категорий)
        if (!currentFilters.getCategories().isEmpty()) {
            boolean categoryMatches = false;
            for (String selectedCategory : currentFilters.getCategories()) {
                if (selectedCategory.equalsIgnoreCase(recipe.getCategory())) {
                    categoryMatches = true;
                    break;
                }
            }
            if (!categoryMatches) {
                Log.d("FILTERS", "  ❌ Не подходит по категории: рецепт имеет "
                        + recipe.getCategory() + ", а требуется одна из: " + currentFilters.getCategories());
                return false;
            }
            Log.d("FILTERS", "  ✅ Категория соответствует выбранным");
        } else {
            Log.d("FILTERS", "  ℹ️ Категории не выбраны");
        }

        // Проверка сложности (если выбрана)
        if (currentFilters.getDifficulty() != null &&
                !currentFilters.getDifficulty().trim().isEmpty()) {

            if (!currentFilters.getDifficulty().equalsIgnoreCase(recipe.getDifficulty())) {
                Log.d("FILTERS", "  ❌ Не подходит по сложности: " + recipe.getDifficulty()
                        + " != " + currentFilters.getDifficulty());
                return false;
            }

            Log.d("FILTERS", "  ✅ Сложность совпадает: " + recipe.getDifficulty());
        } else {
            Log.d("FILTERS", "  ℹ️ Сложность не выбрана");
        }

        Log.d("FILTERS", "  🎯 ВСЕ УСЛОВИЯ ВЫПОЛНЕНЫ!");
        return true;
    }


    private void updateRecipesDisplay() {
        Log.d("FILTERS", "=== ОБНОВЛЕНИЕ UI ===");
        Log.d("FILTERS", "currentFilters.isActive(): " + currentFilters.isActive());
        Log.d("FILTERS", "isSearchActive: " + isSearchActive);
        Log.d("FILTERS", "filteredRecipes size: " + filteredRecipes.size());
        Log.d("FILTERS", "allRecipes size: " + allRecipes.size());

        // Если активен поиск - показываем результаты поиска
        if (isSearchActive) {
            Log.d("FILTERS", "Активен поиск, показываем результаты");
            updateSearchDisplay();
            return;
        }

        // Полностью пересоздаем рекомендации
        setupRecommendations();

        // Обновляем заголовки
        updateTitles();

        // Принудительно обновляем layout
        recommendationsContainer.invalidate();
        recommendationsContainer.requestLayout();

        Log.d("FILTERS", "UI обновлен");
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    // Класс для хранения состояния фильтров
    public static class RecipeFilters {
        private List<String> categories;
        private int maxCookingTime;
        private String difficulty;
        private boolean isActive;

        public RecipeFilters() {
            this.categories = new ArrayList<>();
            this.maxCookingTime = 60;
            this.difficulty = null;
            this.isActive = false;
        }

        // Геттеры и сеттеры
        public List<String> getCategories() { return categories; }
        public void setCategories(List<String> categories) { this.categories = categories; }

        public int getMaxCookingTime() { return maxCookingTime; }
        public void setMaxCookingTime(int maxCookingTime) { this.maxCookingTime = maxCookingTime; }

        public String getDifficulty() { return difficulty; }
        public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }

        public void reset() {
            categories.clear();
            maxCookingTime = 60;
            difficulty = null;
            isActive = false;
        }
    }

    // Класс Recipe для рекомендаций
    public static class Recipe {
        private String title;
        private String description;
        private int imageResource;
        private int detailImageResource;
        private String category;
        private int cookingTime;
        private String difficulty;

        public Recipe(String title, String description, int imageResource) {
            this.title = title;
            this.description = description;
            this.imageResource = imageResource;
            this.detailImageResource = imageResource;
            this.category = "Разное";
            this.cookingTime = 30;
            this.difficulty = "Средне";
        }

        public Recipe(String title, String description, int imageResource,
                      String category, int cookingTime, String difficulty) {
            this.title = title;
            this.description = description;
            this.imageResource = imageResource;
            this.detailImageResource = imageResource;
            this.category = category;
            this.cookingTime = cookingTime;
            this.difficulty = difficulty;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public int getImageResource() {
            return imageResource;
        }

        public int getDetailImageResource() {
            return detailImageResource;
        }

        public String getCategory() { return category; }
        public int getCookingTime() { return cookingTime; }
        public String getDifficulty() { return difficulty; }
    }

    // Класс CollectionItem для элементов подборки
    public static class CollectionItem {
        private String name;
        private int imageResource;

        public CollectionItem(String name, int imageResource) {
            this.name = name;
            this.imageResource = imageResource;
        }

        public String getName() {
            return name;
        }

        public int getImageResource() {
            return imageResource;
        }
    }

    // Старый адаптер (оставлен на случай если понадобится)
    public static class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {
        private List<Recipe> recipes;
        private int layoutResource;

        public RecipeAdapter(List<Recipe> recipes, int layoutResource) {
            this.recipes = recipes;
            this.layoutResource = layoutResource;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(layoutResource, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Recipe recipe = recipes.get(position);
            holder.title.setText(recipe.getTitle());
            holder.description.setText(recipe.getDescription());
            holder.image.setImageResource(recipe.getImageResource());
        }

        @Override
        public int getItemCount() {
            return recipes != null ? recipes.size() : 0;
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView title, description;
            ImageView image;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.recipe_title);
                description = itemView.findViewById(R.id.recipe_description);
                image = itemView.findViewById(R.id.recipe_image);
            }
        }
    }

    // Метод для обновления вида кнопки избранного
    private void updateFavoriteButton(ImageButton button, boolean isFavorite) {
        if (isFavorite) {
            button.setImageResource(R.drawable.ic_remove_favorite);
            button.setColorFilter(getResources().getColor(R.color.accent));
        } else {
            button.setImageResource(R.drawable.ic_favorite_border);
            button.setColorFilter(getResources().getColor(R.color.accent));
        }
    }

    // Метод переключения избранного
    private void toggleFavorite(Recipe recipe, ImageButton favoriteButton) {
        boolean currentFavoriteState = favoritesManager.isFavorite(recipe);

        // Анимация
        android.view.animation.Animation heartBeat =
                android.view.animation.AnimationUtils.loadAnimation(this, R.anim.heart_beat);
        favoriteButton.startAnimation(heartBeat);

        if (currentFavoriteState) {
            // Удаляем из избранного
            favoritesManager.removeFromFavorites(recipe);
            updateFavoriteButton(favoriteButton, false);
            Toast.makeText(this,
                    "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            // Добавляем в избранное
            favoritesManager.addToFavorites(recipe);
            updateFavoriteButton(favoriteButton, true);
            Toast.makeText(this,
                    "Добавлено в избранное!", Toast.LENGTH_SHORT).show();
        }
    }
}