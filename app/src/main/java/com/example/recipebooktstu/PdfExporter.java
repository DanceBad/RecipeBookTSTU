package com.example.recipebooktstu.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.recipebooktstu.RecipeDetailActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfExporter {

    private Context context;

    public PdfExporter(Context context) {
        this.context = context;
    }

    public File exportRecipeToPdf(String title, String description, String steps,
                                  List<String> tags, List<RecipeDetailActivity.Product> products,
                                  int imageResId) {
        try {
            // Создаем имя файла
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Рецепт_" + cleanFileName(title) + "_" + timestamp + ".pdf";

            // Создаем директорию
            File pdfDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Рецепты");
            if (!pdfDir.exists()) {
                pdfDir.mkdirs();
            }

            File pdfFile = new File(pdfDir, fileName);

            // Создаем PDF документ
            PdfDocument document = new PdfDocument();

            // Создаем страницу A4 (в пикселях) - 595x842 для A4 при 72 DPI
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint paint = new Paint();
            paint.setColor(Color.BLACK);
            paint.setTextSize(12);

            // Начальная позиция текста
            int x = 50;
            int y = 50;
            int lineHeight = 20;
            int pageWidth = 595;

            // Заголовок
            paint.setTextSize(24);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            String[] titleLines = splitText(title, 40);
            for (String line : titleLines) {
                canvas.drawText(line, x, y, paint);
                y += lineHeight * 1.5;
            }

            // Дата
            paint.setTextSize(10);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            String dateString = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
            canvas.drawText("Создано: " + dateString, pageWidth - 150, 50, paint);
            y += lineHeight;

            // Теги
            if (tags != null && !tags.isEmpty()) {
                paint.setTextSize(12);
                StringBuilder tagsText = new StringBuilder("Теги: ");
                for (String tag : tags) {
                    tagsText.append("#").append(tag).append(" ");
                }
                String[] tagLines = splitText(tagsText.toString(), 70);
                for (String line : tagLines) {
                    canvas.drawText(line, x, y, paint);
                    y += lineHeight;
                }
                y += lineHeight;
            }

            // Разделитель
            paint.setStrokeWidth(1);
            canvas.drawLine(x, y, pageWidth - x, y, paint);
            y += lineHeight * 2;

            // Описание
            paint.setTextSize(14);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText("Описание:", x, y, paint);
            y += lineHeight;

            paint.setTextSize(12);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            String[] descLines = splitText(description, 80);
            for (String line : descLines) {
                if (y > 750) {
                    document.finishPage(page);
                    page = document.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 50;
                }
                canvas.drawText(line, x, y, paint);
                y += lineHeight;
            }
            y += lineHeight;

            // Ингредиенты
            paint.setTextSize(14);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText("Ингредиенты:", x, y, paint);
            y += lineHeight;

            paint.setTextSize(12);
            if (products != null && !products.isEmpty()) {
                for (RecipeDetailActivity.Product product : products) {
                    if (y > 750) {
                        document.finishPage(page);
                        page = document.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = 50;
                    }
                    String productLine = "• " + product.getName() + " - " + product.getQuantity();
                    canvas.drawText(productLine, x, y, paint);
                    y += lineHeight;
                }
            }
            y += lineHeight;

            // Разделитель
            paint.setStrokeWidth(1);
            canvas.drawLine(x, y, pageWidth - x, y, paint);
            y += lineHeight * 2;

            // Способ приготовления
            paint.setTextSize(14);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText("Способ приготовления:", x, y, paint);
            y += lineHeight;

            paint.setTextSize(12);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            String[] stepsLines = splitText(steps, 80);
            for (String line : stepsLines) {
                if (y > 750) {
                    document.finishPage(page);
                    page = document.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 50;
                }
                canvas.drawText(line, x, y, paint);
                y += lineHeight;
            }

            // Подвал на последней странице
            y = 800;
            paint.setTextSize(10);
            canvas.drawText("Рецепт создан в приложении RecipeBook", pageWidth / 2 - 100, y, paint);

            document.finishPage(page);

            // Сохраняем файл
            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();

            return pdfFile;

        } catch (IOException e) {
            Log.e("PDF_EXPORT", "Ошибка создания PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private String[] splitText(String text, int lineLength) {
        if (text == null || text.isEmpty()) {
            return new String[]{" "};
        }

        StringBuilder result = new StringBuilder();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (currentLine.length() + word.length() + 1 <= lineLength) {
                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            } else {
                if (result.length() > 0) {
                    result.append("\n");
                }
                result.append(currentLine.toString());
                currentLine = new StringBuilder(word);
            }
        }

        if (currentLine.length() > 0) {
            if (result.length() > 0) {
                result.append("\n");
            }
            result.append(currentLine.toString());
        }

        return result.toString().split("\n");
    }

    private String cleanFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Zа-яА-Я0-9]", "_");
    }

    public static Uri getUriForFile(Context context, File file) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return FileProvider.getUriForFile(context,
                    context.getPackageName() + ".provider",
                    file);
        } else {
            return Uri.fromFile(file);
        }
    }
}