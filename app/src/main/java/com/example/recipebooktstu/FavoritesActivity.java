package com.example.recipebooktstu;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton burgerBtn;
    private BottomNavigationView bottomNavigationView;
    private LinearLayout favoritesContainer;
    private LinearLayout emptyFavoritesView;

    private List<MainActivity.Recipe> favoriteRecipes = new ArrayList<>();
    private FavoritesManager favoritesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_favorites);

        initializeViews();
        setupDrawer();
        setupBottomNavigation();
        loadFavoriteRecipes();
        displayFavoriteRecipes();
    }

    private void initializeViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        burgerBtn = findViewById(R.id.burger_btn);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        favoritesContainer = findViewById(R.id.favorites_container);
        emptyFavoritesView = findViewById(R.id.empty_favorites_view);

        // Инициализируем менеджер избранного
        favoritesManager = FavoritesManager.getInstance(this);
    }

    private void setupDrawer() {
        burgerBtn.setOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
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

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                // Уже на странице избранного
                return true;
            } else if (itemId == R.id.nav_add) {
                // ПЕРЕХОД НА СТРАНИЦУ ДОБАВЛЕНИЯ РЕЦЕПТА
                Intent intent = new Intent(this, AddRecipeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_notes) {
                Intent intent = new Intent(this, NotesActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }

            return false;
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_favorites);
    }
    private void loadFavoriteRecipes() {
        // Загружаем избранные рецепты через менеджер
        favoriteRecipes = favoritesManager.getFavoriteRecipes();
    }

    private void displayFavoriteRecipes() {
        // Очищаем контейнер
        favoritesContainer.removeAllViews();

        // Сначала удаляем сообщение "пусто"
        View emptyView = favoritesContainer.findViewById(R.id.empty_favorites_view);
        if (emptyView != null) {
            favoritesContainer.removeView(emptyView);
        }

        if (favoriteRecipes.isEmpty()) {
            // Показываем сообщение, что избранное пустое
            emptyFavoritesView.setVisibility(View.VISIBLE);
            favoritesContainer.addView(emptyFavoritesView);
        } else {
            emptyFavoritesView.setVisibility(View.GONE);

            // Динамически добавляем карточки избранного
            LayoutInflater inflater = LayoutInflater.from(this);

            for (MainActivity.Recipe recipe : favoriteRecipes) {
                View cardView = inflater.inflate(R.layout.item_favorite_recipe, favoritesContainer, false);

                TextView title = cardView.findViewById(R.id.recipe_title);
                TextView description = cardView.findViewById(R.id.recipe_description);
                ImageView recipeImage = cardView.findViewById(R.id.recipe_image); // НОВАЯ СТРОКА
                ImageButton removeButton = cardView.findViewById(R.id.btn_remove_favorite);

                title.setText(recipe.getTitle());
                description.setText(recipe.getDescription());

                // Обработчик удаления из избранного
                removeButton.setOnClickListener(v -> {
                    removeFromFavorites(recipe, cardView);
                });

                // Обработчик клика по карточке (открытие рецепта)
                cardView.setOnClickListener(v -> {
                    openRecipeDetail(recipe);
                });

                favoritesContainer.addView(cardView);
            }

            // Анимация появления всех карточек (используем стандартную анимацию)
            Animation animation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            LayoutAnimationController controller = new LayoutAnimationController(animation);
            controller.setDelay(0.1f);
            controller.setOrder(LayoutAnimationController.ORDER_NORMAL);

            favoritesContainer.setLayoutAnimation(controller);
            favoritesContainer.scheduleLayoutAnimation();
        }
    }

    private void removeFromFavorites(final MainActivity.Recipe recipe, final View cardView) {
        // Анимация удаления карточки (используем стандартную анимацию)
        animateCardRemoval(recipe, cardView);
    }

    private void animateCardRemoval(final MainActivity.Recipe recipe, final View cardView) {
        // Анимация вылета карточки (используем стандартную анимацию)
        Animation slideOut = AnimationUtils.loadAnimation(this, android.R.anim.slide_out_right);
        cardView.startAnimation(slideOut);

        slideOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                // Удаляем из менеджера
                favoritesManager.removeFromFavorites(recipe);

                // Обновляем UI после задержки
                new android.os.Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        loadFavoriteRecipes();
                        displayFavoriteRecipes();
                        showUndoSnackbar(recipe);
                    }
                }, 100);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
    }

    // Метод для отображения Snackbar с кнопкой "Отменить"
    private void showUndoSnackbar(final MainActivity.Recipe recipe) {
        Snackbar snackbar = Snackbar.make(
                findViewById(android.R.id.content),
                "Рецепт удален из избранного",
                Snackbar.LENGTH_LONG
        );

        snackbar.setAction("ОТМЕНИТЬ", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favoritesManager.addToFavorites(recipe);
                loadFavoriteRecipes();
                displayFavoriteRecipes();

                // Анимация возвращения
                Toast.makeText(FavoritesActivity.this, "Рецепт возвращен!", Toast.LENGTH_SHORT).show();
            }
        });

        snackbar.setActionTextColor(getResources().getColor(R.color.accent));
        snackbar.show();
    }

    private void openRecipeDetail(MainActivity.Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_description", recipe.getDescription());
        intent.putExtra("recipe_image", recipe.getImageResource());
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}