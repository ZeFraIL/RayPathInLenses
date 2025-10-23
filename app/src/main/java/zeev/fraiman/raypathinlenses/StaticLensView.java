package zeev.fraiman.raypathinlenses;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import zeev.fraiman.raypathinlenses.model.LensModel;

public class StaticLensView extends View {

    private Paint lensPaint, axisPaint, rayPaint, objectPaint, imagePaint, textPaint;
    private LensModel lensModel;

    public StaticLensView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        lensPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        lensPaint.setColor(Color.BLUE);
        lensPaint.setStyle(Paint.Style.STROKE);
        lensPaint.setStrokeWidth(5);

        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setColor(Color.BLACK);
        axisPaint.setStrokeWidth(2);

        rayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rayPaint.setColor(Color.RED);
        rayPaint.setStyle(Paint.Style.STROKE);
        rayPaint.setStrokeWidth(3);

        objectPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        objectPaint.setColor(Color.GREEN);
        objectPaint.setStrokeWidth(5);

        imagePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        imagePaint.setColor(Color.MAGENTA);
        imagePaint.setStrokeWidth(5);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(30);
    }

    public void setLensModel(LensModel lensModel) {
        this.lensModel = lensModel;
        invalidate(); // Redraw the view with new data
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (lensModel == null) return;

        // --- 1. Parameter Extraction ---
        float f = lensModel.getFocalLength();
        float u = lensModel.getObjectDistance();
        float ho = lensModel.getObjectHeight();
        float v = lensModel.getImageDistance();
        float hi = lensModel.getImageHeight();

        if (u == 0) {
            canvas.drawText("Object at the lens", 50, 100, textPaint);
            return;
        }

        boolean imageAtInfinity = Float.isInfinite(v) || Float.isInfinite(hi);

        // --- 2. Bounding Box & Scaling Calculation ---
        // Logical coordinates: lens at x=0, axis at y=0. Object at x=-u.
        float minX_logic, maxX_logic, minY_logic, maxY_logic;

        minX_logic = Math.min(-u, 0);
        maxX_logic = Math.max(-u, 0);
        minY_logic = Math.min(0, ho);
        maxY_logic = Math.max(0, ho);

        if (!imageAtInfinity) {
            minX_logic = Math.min(minX_logic, v);
            maxX_logic = Math.max(maxX_logic, v);
            minY_logic = Math.min(minY_logic, hi);
            maxY_logic = Math.max(maxY_logic, hi);
        }

        float abs_f = Math.abs(f);
        minX_logic = Math.min(minX_logic, -abs_f);
        maxX_logic = Math.max(maxX_logic, abs_f);
        minY_logic = Math.min(minY_logic, -Math.abs(ho) * 1.5f); // Add buffer for labels
        maxY_logic = Math.max(maxY_logic, Math.abs(ho) * 1.5f);

        float diagramWidth_logic = maxX_logic - minX_logic;
        float diagramHeight_logic = maxY_logic - minY_logic;

        if (diagramWidth_logic == 0 || diagramHeight_logic == 0) return;

        int viewWidth = getWidth();
        int viewHeight = getHeight();
        float padding = 80;

        float scale = Math.min((viewWidth - 2 * padding) / diagramWidth_logic,
                (viewHeight - 2 * padding) / diagramHeight_logic);

        // --- 3. Centering Calculation ---
        float diagramCenterX_logic = (minX_logic + maxX_logic) / 2;
        float diagramCenterY_logic = (minY_logic + maxY_logic) / 2;
        float offsetX = (viewWidth / 2f) - diagramCenterX_logic * scale;
        float offsetY = (viewHeight / 2f) + diagramCenterY_logic * scale;

        // --- 4. Screen Coordinate Transformation ---
        final float scaleFinal = scale;
        final float offsetXFinal = offsetX;
        final float offsetYFinal = offsetY;
        java.util.function.Function<Float, Float> toScreenX = (logicX) -> offsetXFinal + logicX * scaleFinal;
        java.util.function.Function<Float, Float> toScreenY = (logicY) -> offsetYFinal - logicY * scaleFinal;

        // --- 5. Drawing ---
        float lensX = toScreenX.apply(0f);
        float axisY = toScreenY.apply(0f);
        float objX = toScreenX.apply(-u);
        float objTopY = toScreenY.apply(ho);
        float f1X = toScreenX.apply(lensModel.getLensType().equals("converging") ? -f : f); // F'
        float f2X = toScreenX.apply(lensModel.getLensType().equals("converging") ? f : -f); // F

        canvas.drawLine(0, axisY, viewWidth, axisY, axisPaint);
        drawLens(canvas, lensX, axisY, viewHeight * 0.9f);

        canvas.drawCircle(f1X, axisY, 10, lensPaint);
        canvas.drawText("F'", f1X - 25, axisY - 15, textPaint);
        canvas.drawCircle(f2X, axisY, 10, lensPaint);
        canvas.drawText("F", f2X + 10, axisY - 15, textPaint);

        drawArrow(canvas, objX, axisY, objX, objTopY, objectPaint);
        canvas.drawText("O", objX - 10, axisY + 40, textPaint);

        if (imageAtInfinity) {
            drawRaysAtInfinity(canvas, lensX, axisY, objX, objTopY, f2X);
            canvas.drawText("Image at infinity", 50, 100, textPaint);
        } else {
            float imgX = toScreenX.apply(v);
            float imgTopY = toScreenY.apply(hi);
            drawArrow(canvas, imgX, axisY, imgX, imgTopY, imagePaint);
            canvas.drawText("I", imgX - 10, axisY + 40, textPaint);
            drawRays(canvas, lensX, axisY, objX, objTopY, imgX, imgTopY, f1X);
        }
    }

    private void drawLens(Canvas canvas, float cx, float cy, float viewHeight) {
        float lensHeight = viewHeight * 0.8f;
        Path lensPath = new Path();
        if ("converging".equals(lensModel.getLensType())) {
            lensPath.moveTo(cx, cy - lensHeight / 2);
            lensPath.quadTo(cx + 50, cy, cx, cy + lensHeight / 2);
            lensPath.quadTo(cx - 50, cy, cx, cy - lensHeight / 2);
        } else { // diverging
            lensPath.moveTo(cx - 20, cy - lensHeight / 2);
            lensPath.quadTo(cx, cy, cx - 20, cy + lensHeight / 2);
            lensPath.moveTo(cx + 20, cy - lensHeight / 2);
            lensPath.quadTo(cx, cy, cx + 20, cy + lensHeight / 2);
        }
        canvas.drawPath(lensPath, lensPaint);
    }

    private void drawRays(Canvas canvas, float lensX, float axisY, float objX, float objTopY, float imgX, float imgTopY, float nearFocalX) {
        // Ray 1: Parallel to axis, converges at image point
        canvas.drawLine(objX, objTopY, lensX, objTopY, rayPaint);
        canvas.drawLine(lensX, objTopY, imgX, imgTopY, rayPaint);

        // Ray 2: Through center of the lens, un-deflected to image point
        canvas.drawLine(objX, objTopY, imgX, imgTopY, rayPaint);

        // Ray 3: Through the near focal point, then to image point
        if (Math.abs(objX - nearFocalX) > 1e-6) {
            float slope = (objTopY - axisY) / (objX - nearFocalX);
            float yOnLens = axisY + slope * (lensX - nearFocalX);
            canvas.drawLine(objX, objTopY, lensX, yOnLens, rayPaint);
            canvas.drawLine(lensX, yOnLens, imgX, imgTopY, rayPaint);
        }
    }

    private void drawRaysAtInfinity(Canvas canvas, float lensX, float axisY, float objX, float objTopY, float farFocalX) {
        float viewWidth = getWidth();

        // Ray 1: Parallel to axis, refracts through far focal point
        canvas.drawLine(objX, objTopY, lensX, objTopY, rayPaint);
        float slope1 = (objTopY - axisY) / (lensX - farFocalX);
        float endX1 = objTopY > axisY ? viewWidth : 0;
        canvas.drawLine(lensX, objTopY, endX1, objTopY + slope1 * (endX1 - lensX), rayPaint);

        // Ray 2: Through center, undeviated and parallel to Ray 1's refracted path
        float slope2 = (objTopY - axisY) / (objX - lensX); // Same slope as Ray 1's refracted path
        float endX2 = objTopY > axisY ? viewWidth : 0;
        canvas.drawLine(objX, objTopY, endX2, objTopY + slope2 * (endX2 - objX), rayPaint);
    }

    private void drawArrow(Canvas canvas, float x0, float y0, float x1, float y1, Paint paint) {
        canvas.drawLine(x0, y0, x1, y1, paint);
        if (Math.hypot(x1 - x0, y1 - y0) < 1) return;
        float angle = (float) Math.toDegrees(Math.atan2(y1 - y0, x1 - x0));
        Path path = new Path();
        path.moveTo(x1, y1);
        path.lineTo((float)(x1 - 30 * Math.cos(Math.toRadians(angle - 30))),
                (float)(y1 - 30 * Math.sin(Math.toRadians(angle - 30))));
        path.moveTo(x1, y1);
        path.lineTo((float)(x1 - 30 * Math.cos(Math.toRadians(angle + 30))),
                (float)(y1 - 30 * Math.sin(Math.toRadians(angle + 30))));
        canvas.drawPath(path, paint);
    }
}
