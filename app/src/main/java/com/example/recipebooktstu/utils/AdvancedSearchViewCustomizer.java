package com.example.recipebooktstu.utils;

import android.graphics.Color;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.widget.SearchView;

public class AdvancedSearchViewCustomizer {

    public static void advancedCustomization(SearchView searchView) {
        // Убираем подчеркивание
        View searchPlate = searchView.findViewById(androidx.appcompat.R.id.search_plate);
        if (searchPlate != null) {
            searchPlate.setBackgroundColor(Color.TRANSPARENT);
        }

        // Настраиваем отступы
        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        if (searchEditText != null) {
            searchEditText.setPadding(0, 0, 0, 0);
        }

        // Скрываем голосовой поиск
        View voiceButton = searchView.findViewById(androidx.appcompat.R.id.search_voice_btn);
        if (voiceButton != null) {
            voiceButton.setVisibility(View.GONE);
        }
    }
}