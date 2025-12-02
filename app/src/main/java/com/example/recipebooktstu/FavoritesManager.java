package com.example.recipebooktstu;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoritesManager {

    private static final String PREFERENCES_NAME = "RecipeFavorites";
    private static final String KEY_FAVORITE_RECIPES = "favorite_recipes_list";

    private static FavoritesManager instance;
    private SharedPreferences preferences;
    private Gson gson = new Gson();

    private FavoritesManager(Context context) {
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized FavoritesManager getInstance(Context context) {
        if (instance == null) {
            instance = new FavoritesManager(context.getApplicationContext());
        }
        return instance;
    }

    public void addToFavorites(MainActivity.Recipe recipe) {
        // Получаем текущий список
        List<MainActivity.Recipe> favorites = getFavoriteRecipes();

        // Проверяем, нет ли уже такого рецепта
        for (MainActivity.Recipe favRecipe : favorites) {
            if (favRecipe.getTitle().equals(recipe.getTitle())) {
                return; // Уже в избранном
            }
        }

        // Добавляем новый рецепт
        favorites.add(recipe);

        // Сохраняем обновленный список
        saveFavoriteRecipes(favorites);
    }

    public void removeFromFavorites(MainActivity.Recipe recipe) {
        List<MainActivity.Recipe> favorites = getFavoriteRecipes();

        // Удаляем рецепт по названию
        favorites.removeIf(favRecipe -> favRecipe.getTitle().equals(recipe.getTitle()));

        // Сохраняем обновленный список
        saveFavoriteRecipes(favorites);
    }

    public boolean isFavorite(MainActivity.Recipe recipe) {
        List<MainActivity.Recipe> favorites = getFavoriteRecipes();

        for (MainActivity.Recipe favRecipe : favorites) {
            if (favRecipe.getTitle().equals(recipe.getTitle())) {
                return true;
            }
        }

        return false;
    }

    public List<MainActivity.Recipe> getFavoriteRecipes() {
        String json = preferences.getString(KEY_FAVORITE_RECIPES, "[]");

        Type type = new TypeToken<ArrayList<MainActivity.Recipe>>() {}.getType();
        List<MainActivity.Recipe> recipes = gson.fromJson(json, type);

        if (recipes == null) {
            recipes = new ArrayList<>();
        }

        return recipes;
    }

    public int getFavoritesCount() {
        return getFavoriteRecipes().size();
    }

    public void clearAllFavorites() {
        preferences.edit()
                .remove(KEY_FAVORITE_RECIPES)
                .apply();
    }

    private void saveFavoriteRecipes(List<MainActivity.Recipe> recipes) {
        String json = gson.toJson(recipes);
        preferences.edit()
                .putString(KEY_FAVORITE_RECIPES, json)
                .apply();
    }

    // Метод для проверки наличия рецепта по названию
    public boolean containsRecipe(String recipeTitle) {
        List<MainActivity.Recipe> favorites = getFavoriteRecipes();

        for (MainActivity.Recipe recipe : favorites) {
            if (recipe.getTitle().equals(recipeTitle)) {
                return true;
            }
        }

        return false;
    }

    // Метод для получения рецепта по названию
    public MainActivity.Recipe getRecipeByTitle(String recipeTitle) {
        List<MainActivity.Recipe> favorites = getFavoriteRecipes();

        for (MainActivity.Recipe recipe : favorites) {
            if (recipe.getTitle().equals(recipeTitle)) {
                return recipe;
            }
        }

        return null;
    }
}