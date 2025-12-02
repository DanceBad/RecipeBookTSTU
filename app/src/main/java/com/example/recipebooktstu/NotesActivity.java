package com.example.recipebooktstu;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.UnderlineSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class NotesActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private ViewPager2 notesViewPager;
    private TabLayout tabLayout;
    private MaterialButton btnNewNote, btnDeleteNote;
    private LinearLayout toolbarContainer;

    private NotesAdapter notesAdapter;
    private List<Note> notesList = new ArrayList<>();
    private int currentPosition = 0;

    // Форматирование
    private boolean isBold = false;
    private boolean isItalic = false;
    private boolean isUnderline = false;
    private boolean isStrikethrough = false;
    private int currentTextColor = Color.BLACK;
    private int currentHighlightColor = Color.TRANSPARENT;
    private int currentFontSize = 16;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes_new);

        // Скрываем ActionBar если есть
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();
        setupDrawer();
        setupToolbar();
        setupBottomNavigation();
        setupToolbarButtons();
        setupViewPager();
        loadNotes();

        // Создаем первую заметку если список пустой
        if (notesList.isEmpty()) {
            createNewNote();
        }
    }

    private void initializeViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        notesViewPager = findViewById(R.id.notes_viewpager);
        tabLayout = findViewById(R.id.tab_layout);
        btnNewNote = findViewById(R.id.btn_new_note);
        btnDeleteNote = findViewById(R.id.btn_delete_note);
        toolbarContainer = findViewById(R.id.toolbar_container);
    }

    // Метод для конвертации dp в px
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            // Здесь можно добавить дополнительные действия в Toolbar
            return true;
        });
    }

    private void setupDrawer() {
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
                Intent intent = new Intent(this, FavoritesActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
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
                // Уже на странице заметок
                return true;
            }

            return false;
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_notes);
    }

    private void setupToolbarButtons() {
        // Очищаем контейнер
        toolbarContainer.removeAllViews();
        toolbarContainer.setOrientation(LinearLayout.HORIZONTAL);
        toolbarContainer.setGravity(Gravity.CENTER);

        // Массив кнопок форматирования
        FormatButton[] formatButtons = {
                new FormatButton("B", "Жирный", R.drawable.ic_bold, () -> toggleBold()),
                new FormatButton("I", "Курсив", R.drawable.ic_italic, () -> toggleItalic()),
                new FormatButton("U", "Подчеркивание", R.drawable.ic_underline, () -> toggleUnderline()),
//                new FormatButton("S", "Зачеркивание", R.drawable.ic_strikethrough, () -> toggleStrikethrough()),
                new FormatButton("•", "Список", R.drawable.ic_list_bulleted, () -> insertBulletList()),
//                new FormatButton("H", "Заголовок", R.drawable.ic_title, () -> applyHeading(1)),
//                new FormatButton("Ц", "Цвет текста", R.drawable.ic_format_color_text, () -> showTextColorPicker()),
//                new FormatButton("В", "Выделение", R.drawable.ic_highlight, () -> showHighlightColorPicker()),
                new FormatButton("T", "Размер текста", R.drawable.ic_text_size, () -> showFontSizePicker()),
//                new FormatButton("X", "Очистить формат", R.drawable.ic_clear_format, () -> clearFormatting())
        };

        LayoutInflater inflater = LayoutInflater.from(this);

        for (FormatButton buttonInfo : formatButtons) {
            View buttonView = inflater.inflate(R.layout.item_format_button, toolbarContainer, false);

            MaterialButton button = buttonView.findViewById(R.id.format_button);
            button.setText(buttonInfo.text);

            // Устанавливаем всплывающую подсказку
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                button.setTooltipText(buttonInfo.tooltip);
            }

            if (buttonInfo.iconRes != 0) {
                button.setIconResource(buttonInfo.iconRes);
                button.setText(""); // Убираем текст если есть иконка
            }

            // Параметры кнопки
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dpToPx(48),
                    dpToPx(48)
            );
            params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
            button.setLayoutParams(params);

            button.setOnClickListener(v -> {
                buttonInfo.action.run();
                updateToolbarButtons();
            });

            toolbarContainer.addView(buttonView);
        }

        updateToolbarButtons();
    }

    private void updateToolbarButtons() {
        for (int i = 0; i < toolbarContainer.getChildCount(); i++) {
            View buttonView = toolbarContainer.getChildAt(i);
            MaterialButton button = buttonView.findViewById(R.id.format_button);

            // Обновляем состояние кнопок в зависимости от текущего форматирования
            String buttonText = button.getText().toString();
            boolean isActive = false;

            switch (buttonText) {
                case "B":
                    isActive = isBold;
                    break;
                case "I":
                    isActive = isItalic;
                    break;
                case "U":
                    isActive = isUnderline;
                    break;
                case "S":
                    isActive = isStrikethrough;
                    break;
            }

            if (isActive) {
                button.setBackgroundColor(getResources().getColor(R.color.accent));
                button.setTextColor(Color.WHITE);
                button.setIconTintResource(R.color.white);
            } else {
                button.setBackgroundColor(getResources().getColor(R.color.chip_background));
                button.setTextColor(getResources().getColor(R.color.black_60));
                button.setIconTintResource(R.color.black_60);
            }
        }
    }

    private void setupViewPager() {
        notesAdapter = new NotesAdapter();
        notesViewPager.setAdapter(notesAdapter);

        // Связываем ViewPager с TabLayout
        new TabLayoutMediator(tabLayout, notesViewPager, (tab, position) -> {
            tab.setText(notesList.get(position).getShortTitle());
        }).attach();

        // Обработчик смены страницы
        notesViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentPosition = position;
                updateNoteInfo();
            }
        });

        // Обработчик кликов по кнопкам
        btnNewNote.setOnClickListener(v -> createNewNote());
        btnDeleteNote.setOnClickListener(v -> deleteCurrentNote());
    }

    private void loadNotes() {
        NotesManager notesManager = NotesManager.getInstance(this);
        notesList = notesManager.getNotes();
        notesAdapter.notifyDataSetChanged();

        if (!notesList.isEmpty()) {
            updateNoteInfo();
        }
    }

    private void createNewNote() {
        String timestamp = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
        Note newNote = new Note("Новая заметка " + (notesList.size() + 1), "", timestamp);

        notesList.add(newNote);
        notesAdapter.notifyItemInserted(notesList.size() - 1);

        // Переходим к новой заметке
        notesViewPager.setCurrentItem(notesList.size() - 1, true);

        // Сохраняем
        saveCurrentNote();
    }

    private void deleteCurrentNote() {
        if (notesList.isEmpty()) return;

        if (notesList.size() == 1) {
            // Если это последняя заметка, очищаем её вместо удаления
            Note currentNote = notesList.get(currentPosition);
            currentNote.setTitle("Новая заметка");
            currentNote.setContent("");
            currentNote.setTimestamp(new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date()));
            notesAdapter.notifyItemChanged(currentPosition);
            Toast.makeText(this, "Заметка очищена", Toast.LENGTH_SHORT).show();
        } else {
            // Удаляем текущую заметку
            notesList.remove(currentPosition);
            notesAdapter.notifyItemRemoved(currentPosition);

            // Корректируем позицию
            if (currentPosition >= notesList.size()) {
                currentPosition = notesList.size() - 1;
            }

            notesViewPager.setCurrentItem(currentPosition, true);
            Toast.makeText(this, "Заметка удалена", Toast.LENGTH_SHORT).show();
        }

        saveAllNotes();
        updateNoteInfo();
    }

    private void saveCurrentNote() {
        if (currentPosition >= 0 && currentPosition < notesList.size()) {
            Note currentNote = notesList.get(currentPosition);

            // Получаем данные из View
            View currentView = notesViewPager.getChildAt(0);
            if (currentView != null) {
                EditText titleEditText = currentView.findViewById(R.id.note_title);
                EditText contentEditText = currentView.findViewById(R.id.note_content);

                if (titleEditText != null) {
                    currentNote.setTitle(titleEditText.getText().toString().trim());
                }
                if (contentEditText != null) {
                    currentNote.setContent(contentEditText.getText().toString());
                }
            }

            // Сохраняем
            NotesManager notesManager = NotesManager.getInstance(this);
            notesManager.saveNotes(notesList);

            // Обновляем вкладку
            TabLayout.Tab tab = tabLayout.getTabAt(currentPosition);
            if (tab != null) {
                tab.setText(currentNote.getShortTitle());
            }

            updateNoteInfo();
        }
    }

    private void saveAllNotes() {
        NotesManager notesManager = NotesManager.getInstance(this);
        notesManager.saveNotes(notesList);
    }

    private void updateNoteInfo() {
        if (currentPosition >= 0 && currentPosition < notesList.size()) {
            Note currentNote = notesList.get(currentPosition);

            // Обновляем информацию в UI
            View currentView = notesViewPager.getChildAt(0);
            if (currentView != null) {
                TextView dateText = currentView.findViewById(R.id.note_date);
                TextView wordCountText = currentView.findViewById(R.id.note_word_count);

                if (dateText != null) {
                    dateText.setText("Создано: " + currentNote.getTimestamp());
                }
                if (wordCountText != null) {
                    int wordCount = currentNote.getContent().split("\\s+").length;
                    wordCountText.setText(wordCount + " слов");
                }
            }
        }
    }

    // Методы форматирования
    private void toggleBold() {
        isBold = !isBold;
        applyFormattingToSelection();
    }

    private void toggleItalic() {
        isItalic = !isItalic;
        applyFormattingToSelection();
    }

    private void toggleUnderline() {
        isUnderline = !isUnderline;
        applyFormattingToSelection();
    }

    private void toggleStrikethrough() {
        isStrikethrough = !isStrikethrough;
        applyFormattingToSelection();
    }

    private void insertBulletList() {
        applyToList("\u2022 ");
    }

    private void insertNumberedList() {
        // Находим номер для текущей строки
        applyToList("1. ");
    }

    private void applyToList(String prefix) {
        View currentView = notesViewPager.getChildAt(0);
        if (currentView == null) return;

        EditText contentEditText = currentView.findViewById(R.id.note_content);
        if (contentEditText == null) return;

        int start = contentEditText.getSelectionStart();
        Editable editable = contentEditText.getEditableText();

        // Находим начало строки
        int lineStart = start;
        while (lineStart > 0 && editable.charAt(lineStart - 1) != '\n') {
            lineStart--;
        }

        // Вставляем префикс
        editable.insert(lineStart, prefix);
        contentEditText.setSelection(start + prefix.length());
    }

    private void applyHeading(int level) {
        int fontSize = 0;
        boolean bold = true;

        switch (level) {
            case 1:
                fontSize = 24;
                break;
            case 2:
                fontSize = 20;
                break;
        }

        applyStyleToSelection(fontSize, bold);
    }

    private void applyStyleToSelection(int fontSize, boolean bold) {
        View currentView = notesViewPager.getChildAt(0);
        if (currentView == null) return;

        EditText contentEditText = currentView.findViewById(R.id.note_content);
        if (contentEditText == null) return;

        int start = contentEditText.getSelectionStart();
        int end = contentEditText.getSelectionEnd();

        if (start == end) return;

        Editable editable = contentEditText.getEditableText();

        if (fontSize > 0) {
            // Применяем размер шрифта
            android.text.style.AbsoluteSizeSpan sizeSpan = new android.text.style.AbsoluteSizeSpan(
                    (int) TypedValue.applyDimension(
                            TypedValue.COMPLEX_UNIT_SP,
                            fontSize,
                            getResources().getDisplayMetrics()
                    )
            );
            editable.setSpan(sizeSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (bold) {
            StyleSpan boldSpan = new StyleSpan(Typeface.BOLD);
            editable.setSpan(boldSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void showTextColorPicker() {
        // Простой выбор без PopupMenu
        String[] colors = {"Черный", "Красный", "Синий", "Зеленый", "Фиолетовый"};
        int[] colorValues = {Color.BLACK, Color.RED, Color.BLUE, Color.GREEN, Color.parseColor("#9C27B0")};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Выберите цвет текста");
        builder.setItems(colors, (dialog, which) -> {
            currentTextColor = colorValues[which];
            applyFormattingToSelection();
        });
        builder.show();
    }

    private void showHighlightColorPicker() {
        String[] highlights = {"Желтый", "Зеленый", "Голубой", "Оранжевый", "Без выделения"};
        int[] highlightValues = {
                Color.YELLOW,
                Color.parseColor("#C8E6C9"),
                Color.parseColor("#BBDEFB"),
                Color.parseColor("#FFE0B2"),
                Color.TRANSPARENT
        };

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Выберите цвет выделения");
        builder.setItems(highlights, (dialog, which) -> {
            currentHighlightColor = highlightValues[which];
            applyFormattingToSelection();
        });
        builder.show();
    }

    private void showFontSizePicker() {
        String[] sizes = {"Мелкий (12sp)", "Обычный (16sp)", "Крупный (20sp)", "Огромный (24sp)"};
        int[] sizeValues = {12, 16, 20, 24};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Выберите размер текста");
        builder.setItems(sizes, (dialog, which) -> {
            currentFontSize = sizeValues[which];
            applyFontSizeToSelection();
        });
        builder.show();
    }

    private void applyFormattingToSelection() {
        View currentView = notesViewPager.getChildAt(0);
        if (currentView == null) {
            // Если ViewPager не создал view, получаем текущий view через ViewPager
            RecyclerView.ViewHolder holder = ((RecyclerView) notesViewPager.getChildAt(0)).findViewHolderForAdapterPosition(currentPosition);
            if (holder != null) {
                currentView = holder.itemView;
            }
        }
        if (currentView == null) return;

        EditText contentEditText = currentView.findViewById(R.id.note_content);
        if (contentEditText == null) return;

        int start = contentEditText.getSelectionStart();
        int end = contentEditText.getSelectionEnd();

        if (start == end) return;

        Editable editable = contentEditText.getEditableText();

        // Снимаем существующие стили
        Object[] spans = editable.getSpans(start, end, Object.class);
        for (Object span : spans) {
            if (span instanceof StyleSpan ||
                    span instanceof UnderlineSpan ||
                    span instanceof StrikethroughSpan ||
                    span instanceof ForegroundColorSpan ||
                    span instanceof BackgroundColorSpan ||
                    span instanceof android.text.style.AbsoluteSizeSpan) {
                editable.removeSpan(span);
            }
        }

        // Применяем новые стили
        if (isBold || isItalic) {
            int style = Typeface.NORMAL;
            if (isBold && isItalic) style = Typeface.BOLD_ITALIC;
            else if (isBold) style = Typeface.BOLD;
            else if (isItalic) style = Typeface.ITALIC;

            editable.setSpan(new StyleSpan(style), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (isUnderline) {
            editable.setSpan(new UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (isStrikethrough) {
            editable.setSpan(new StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Цвет текста
        if (currentTextColor != Color.BLACK) {
            editable.setSpan(new ForegroundColorSpan(currentTextColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Выделение
        if (currentHighlightColor != Color.TRANSPARENT) {
            editable.setSpan(new BackgroundColorSpan(currentHighlightColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void applyFontSizeToSelection() {
        View currentView = notesViewPager.getChildAt(0);
        if (currentView == null) {
            // Если ViewPager не создал view, получаем текущий view через ViewPager
            RecyclerView.ViewHolder holder = ((RecyclerView) notesViewPager.getChildAt(0)).findViewHolderForAdapterPosition(currentPosition);
            if (holder != null) {
                currentView = holder.itemView;
            }
        }
        if (currentView == null) return;

        EditText contentEditText = currentView.findViewById(R.id.note_content);
        if (contentEditText == null) return;

        int start = contentEditText.getSelectionStart();
        int end = contentEditText.getSelectionEnd();

        if (start == end) return;

        Editable editable = contentEditText.getEditableText();

        // Применяем размер шрифта с помощью AbsoluteSizeSpan
        android.text.style.AbsoluteSizeSpan sizeSpan = new android.text.style.AbsoluteSizeSpan(
                (int) TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP,
                        currentFontSize,
                        getResources().getDisplayMetrics()
                )
        );
        editable.setSpan(sizeSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        Toast.makeText(this, "Размер текста изменен на " + currentFontSize + "sp", Toast.LENGTH_SHORT).show();
    }

    private void clearFormatting() {
        View currentView = notesViewPager.getChildAt(0);
        if (currentView == null) return;

        EditText contentEditText = currentView.findViewById(R.id.note_content);
        if (contentEditText == null) return;

        int start = contentEditText.getSelectionStart();
        int end = contentEditText.getSelectionEnd();

        if (start == end) {
            // Сбрасываем все флаги
            resetFormattingFlags();
            updateToolbarButtons();
            return;
        }

        Editable editable = contentEditText.getEditableText();

        // Удаляем все стили
        Object[] spans = editable.getSpans(start, end, Object.class);
        for (Object span : spans) {
            editable.removeSpan(span);
        }

        // Сбрасываем флаги
        resetFormattingFlags();
        updateToolbarButtons();
    }

    private void resetFormattingFlags() {
        isBold = false;
        isItalic = false;
        isUnderline = false;
        isStrikethrough = false;
        currentTextColor = Color.BLACK;
        currentHighlightColor = Color.TRANSPARENT;
        currentFontSize = 16;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            saveCurrentNote();
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveCurrentNote();
    }

    // Вспомогательный класс для кнопок форматирования
    private static class FormatButton {
        String text;
        String tooltip;
        int iconRes;
        Runnable action;

        FormatButton(String text, String tooltip, int iconRes, Runnable action) {
            this.text = text;
            this.tooltip = tooltip;
            this.iconRes = iconRes;
            this.action = action;
        }
    }

    // Адаптер для ViewPager
    private class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

        @NonNull
        @Override
        public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_note_editor, parent, false);
            return new NoteViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
            Note note = notesList.get(position);
            holder.bind(note);
        }

        @Override
        public int getItemCount() {
            return notesList.size();
        }

        class NoteViewHolder extends RecyclerView.ViewHolder {
            private EditText noteTitle, noteContent;
            private TextView noteDate, noteWordCount;
            private Note currentNote;

            NoteViewHolder(@NonNull View itemView) {
                super(itemView);
                noteTitle = itemView.findViewById(R.id.note_title);
                noteContent = itemView.findViewById(R.id.note_content);
                noteDate = itemView.findViewById(R.id.note_date);
                noteWordCount = itemView.findViewById(R.id.note_word_count);

                // Слушатели изменений
                noteTitle.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (currentNote != null) {
                            currentNote.setTitle(s.toString());
                            saveCurrentNote();

                            // Обновляем вкладку
                            TabLayout.Tab tab = tabLayout.getTabAt(getAdapterPosition());
                            if (tab != null) {
                                tab.setText(currentNote.getShortTitle());
                            }
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });

                noteContent.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (currentNote != null) {
                            currentNote.setContent(s.toString());
                            saveCurrentNote();
                            updateNoteInfo();
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }

            void bind(Note note) {
                currentNote = note;
                noteTitle.setText(note.getTitle());
                noteContent.setText(note.getContent());
                noteDate.setText("Создано: " + note.getTimestamp());

                int wordCount = note.getContent().split("\\s+").length;
                noteWordCount.setText(wordCount + " слов");
            }
        }
    }

    // Класс Note
    public static class Note {
        private String title;
        private String content;
        private String timestamp;
        private String id;

        public Note(String title, String content, String timestamp) {
            this.title = title;
            this.content = content;
            this.timestamp = timestamp;
            this.id = String.valueOf(System.currentTimeMillis());
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

        public String getId() { return id; }

        public String getShortTitle() {
            if (title.length() > 15) {
                return title.substring(0, 12) + "...";
            }
            return title;
        }
    }

    // Менеджер заметок (обновленный)
    public static class NotesManager {
        private static final String PREFERENCES_NAME = "AppNotes";
        private static final String KEY_NOTES = "saved_notes_list";
        private static NotesManager instance;

        public static synchronized NotesManager getInstance(android.content.Context context) {
            if (instance == null) {
                instance = new NotesManager(context.getApplicationContext());
            }
            return instance;
        }

        private android.content.SharedPreferences preferences;
        private com.google.gson.Gson gson;

        private NotesManager(android.content.Context context) {
            preferences = context.getSharedPreferences(PREFERENCES_NAME, android.content.Context.MODE_PRIVATE);
            gson = new com.google.gson.Gson();
        }

        public List<Note> getNotes() {
            String json = preferences.getString(KEY_NOTES, "[]");
            java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<Note>>(){}.getType();
            java.util.List<Note> notes = gson.fromJson(json, type);
            return notes != null ? notes : new ArrayList<>();
        }

        public void saveNotes(List<Note> notes) {
            String json = gson.toJson(notes);
            preferences.edit().putString(KEY_NOTES, json).apply();
        }

        public void addNote(Note note) {
            List<Note> notes = getNotes();
            notes.add(note);
            saveNotes(notes);
        }

        public void deleteNote(String noteId) {
            List<Note> notes = getNotes();
            notes.removeIf(note -> note.getId().equals(noteId));
            saveNotes(notes);
        }
    }
}