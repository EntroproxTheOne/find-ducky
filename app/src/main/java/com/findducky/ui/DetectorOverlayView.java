package com.findducky.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import com.findducky.model.SignalSample;
import com.findducky.signal.SignalState;
import com.findducky.signal.SignalTrend;
import com.findducky.signal.SignalZone;

import java.util.ArrayList;
import java.util.List;

public class DetectorOverlayView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private SignalState state;
    private List<SignalSample> samples = new ArrayList<>();
    private float currentBearingDegrees;
    private boolean detailsMode;

    public DetectorOverlayView(Context context) {
        super(context);
    }

    public DetectorOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void update(SignalState state, List<SignalSample> samples, float currentBearingDegrees, boolean detailsMode) {
        this.state = state;
        this.samples = samples == null ? new ArrayList<>() : samples;
        this.currentBearingDegrees = currentBearingDegrees;
        this.detailsMode = detailsMode;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int color = colorForState();
        int alpha = alphaForState();

        paint.setShader(new RadialGradient(width / 2f, height / 2f, Math.max(width, height) * 0.65f,
                withAlpha(color, alpha), Color.TRANSPARENT, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);

        drawBearingRing(canvas, width, height, color);
        drawSignalPoints(canvas, width, height);
        drawCenterPulse(canvas, width, height, color);
    }

    private void drawBearingRing(Canvas canvas, int width, int height, int color) {
        float cx = width / 2f;
        float cy = detailsMode ? height * 0.38f : height * 0.46f;
        float radius = Math.min(width, height) * 0.28f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4f);
        paint.setColor(withAlpha(Color.WHITE, 80));
        canvas.drawCircle(cx, cy, radius, paint);

        if (state != null && state.sampleCount > 0) {
            float angle = (state.strongestBearingDegrees - currentBearingDegrees - 90f);
            double radians = Math.toRadians(angle);
            float x = cx + (float) Math.cos(radians) * radius;
            float y = cy + (float) Math.sin(radians) * radius;
            paint.setStrokeWidth(10f);
            paint.setColor(withAlpha(color, 220));
            canvas.drawLine(cx, cy, x, y, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, 18f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSignalPoints(Canvas canvas, int width, int height) {
        float cx = width / 2f;
        float cy = detailsMode ? height * 0.38f : height * 0.46f;
        float radius = Math.min(width, height) * 0.34f;
        for (SignalSample sample : samples) {
            float relative = sample.bearingDegrees - currentBearingDegrees - 90f;
            double radians = Math.toRadians(relative);
            float strength = Math.max(0f, Math.min(1f, (sample.rssi + 95f) / 45f));
            float x = cx + (float) Math.cos(radians) * radius * strength;
            float y = cy + (float) Math.sin(radians) * radius * strength;
            paint.setColor(withAlpha(colorForRssi(sample.rssi), 95));
            canvas.drawCircle(x, y, 7f + strength * 11f, paint);
        }
    }

    private void drawCenterPulse(Canvas canvas, int width, int height, int color) {
        float cx = width / 2f;
        float cy = detailsMode ? height * 0.38f : height * 0.46f;
        int confidence = state == null ? 0 : state.confidencePercent;
        paint.setColor(withAlpha(color, 100 + confidence));
        canvas.drawCircle(cx, cy, 34f + confidence * 0.35f, paint);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(34f);
        String text = state == null ? "SCAN" : state.latestRssi + " dBm";
        canvas.drawText(text, cx, cy + 12f, paint);
    }

    private int colorForState() {
        if (state == null) {
            return Color.rgb(255, 68, 68);
        }
        return colorForZone(state.zone);
    }

    private int alphaForState() {
        if (state == null) {
            return 70;
        }
        int trendBoost = state.trend == SignalTrend.WARMER ? 35 : 0;
        return Math.min(190, 65 + state.confidencePercent + trendBoost);
    }

    private static int colorForZone(SignalZone zone) {
        if (zone == SignalZone.STRONG) {
            return Color.rgb(47, 191, 113);
        }
        if (zone == SignalZone.GOOD) {
            return Color.rgb(106, 214, 92);
        }
        if (zone == SignalZone.MODERATE) {
            return Color.rgb(255, 212, 71);
        }
        return Color.rgb(255, 82, 82);
    }

    private static int colorForRssi(int rssi) {
        if (rssi >= -55) {
            return Color.rgb(47, 191, 113);
        }
        if (rssi >= -68) {
            return Color.rgb(106, 214, 92);
        }
        if (rssi >= -80) {
            return Color.rgb(255, 212, 71);
        }
        return Color.rgb(255, 82, 82);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color), Color.green(color), Color.blue(color));
    }
}

