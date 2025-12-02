package com.example.recipebooktstu.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {

    private Paint drawPaint;
    private Paint canvasPaint;
    private Canvas drawCanvas;
    private Bitmap canvasBitmap;
    private Path drawPath;
    private int currentColor = Color.BLACK;
    private float brushSize = 10f;
    private boolean eraseMode = false;

    private List<DrawPath> paths = new ArrayList<>();
    private List<DrawPath> undonePaths = new ArrayList<>();

    private static class DrawPath {
        public Path path;
        public Paint paint;

        public DrawPath(Path path, Paint paint) {
            this.path = path;
            this.paint = paint;
        }
    }

    public DrawingView(Context context) {
        super(context);
        init();
    }

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        drawPath = new Path();

        drawPaint = new Paint();
        drawPaint.setColor(currentColor);
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(brushSize);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);

        canvasPaint = new Paint(Paint.DITHER_FLAG);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawCanvas = new Canvas(canvasBitmap);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawBitmap(canvasBitmap, 0, 0, canvasPaint);

        for (DrawPath dp : paths) {
            canvas.drawPath(dp.path, dp.paint);
        }

        if (!eraseMode) {
            canvas.drawPath(drawPath, drawPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                drawPath.reset();
                drawPath.moveTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_MOVE:
                drawPath.lineTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_UP:
                drawPath.lineTo(touchX, touchY);

                DrawPath dp = new DrawPath(new Path(drawPath), new Paint(drawPaint));
                paths.add(dp);

                if (eraseMode) {
                    drawPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
                }

                drawCanvas.drawPath(drawPath, drawPaint);
                drawPath.reset();

                if (eraseMode) {
                    drawPaint.setXfermode(null);
                }
                break;
            default:
                return false;
        }

        invalidate();
        return true;
    }

    public void setBrushColor(int color) {
        currentColor = color;
        drawPaint.setColor(color);
        invalidate();
    }

    public void setBrushSize(float size) {
        brushSize = size;
        drawPaint.setStrokeWidth(size);
        invalidate();
    }

    // Метод для установки режима ластика
    public void setEraseMode(boolean isErase) {
        eraseMode = isErase;
        if (eraseMode) {
            drawPaint.setColor(Color.WHITE);
            drawPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        } else {
            drawPaint.setColor(currentColor);
            drawPaint.setXfermode(null);
        }
        invalidate();
    }

    // Метод для проверки режима ластика
    public boolean isInEraseMode() {
        return eraseMode;
    }

    public void clearCanvas() {
        paths.clear();
        undonePaths.clear();
        drawCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        invalidate();
    }

    public void undo() {
        if (paths.size() > 0) {
            undonePaths.add(paths.remove(paths.size() - 1));
            redrawCanvas();
        }
    }

    public void redo() {
        if (undonePaths.size() > 0) {
            paths.add(undonePaths.remove(undonePaths.size() - 1));
            redrawCanvas();
        }
    }

    private void redrawCanvas() {
        drawCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        for (DrawPath dp : paths) {
            drawCanvas.drawPath(dp.path, dp.paint);
        }
        invalidate();
    }

    public Bitmap getBitmap() {
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(canvasBitmap, 0, 0, canvasPaint);
        return bitmap;
    }
}