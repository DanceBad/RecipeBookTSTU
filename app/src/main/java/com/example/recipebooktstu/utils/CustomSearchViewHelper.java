package com.example.recipebooktstu.utils;

import android.graphics.Color;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.widget.SearchView;

public class CustomSearchViewHelper {

    public static void customizeSearchView(SearchView searchView, int searchIconRes, int submitIconRes) {
        if (searchView == null) return;

        try {
            // 1. Замена иконки поиска
            ImageView searchIcon = searchView.findViewById(androidx.appcompat.R.id.search_button);
            if (searchIcon != null) {
                searchIcon.setImageResource(searchIconRes);
                searchIcon.setColorFilter(Color.BLACK);
            }

            // 2. Замена иконки подтверждения (галочки)
            ImageView submitButton = searchView.findViewById(androidx.appcompat.R.id.search_go_btn);
            if (submitButton != null) {
                submitButton.setImageResource(submitIconRes);
                submitButton.setVisibility(View.VISIBLE);
                submitButton.setColorFilter(Color.BLACK);
            }

            // 3. НАСТРАИВАЕМ КРЕСТИК (не скрываем!)
            ImageView closeButton = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
            if (closeButton != null) {
                closeButton.setVisibility(View.VISIBLE);
                closeButton.setColorFilter(Color.BLACK);
            }

            // 4. Кастомизация поля ввода
            EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
            if (searchEditText != null) {
                searchEditText.setBackground(null);
                searchEditText.setTextColor(Color.BLACK);
                searchEditText.setHintTextColor(Color.GRAY);
                searchEditText.setHint("Введите название блюда...");
            }

            // 5. Делаем фон прозрачным
            View searchPlate = searchView.findViewById(androidx.appcompat.R.id.search_plate);
            if (searchPlate != null) {
                searchPlate.setBackgroundColor(Color.TRANSPARENT);
            }

            // 6. Делаем весь блок кликабельным
            setupSearchViewLayout(searchView);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void setupSearchViewLayout(SearchView searchView) {
        View searchViewLayout = searchView.findViewById(androidx.appcompat.R.id.search_bar);
        if (searchViewLayout != null) {
            searchViewLayout.setOnClickListener(v -> {
                searchView.setIconified(false);
            });
        }
    }
}