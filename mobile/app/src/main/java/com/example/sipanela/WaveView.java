package com.example.sipanela;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class WaveView extends View {

    private Paint frontWavePaint;
    private Paint backWavePaint;
    private Path frontWavePath;
    private Path backWavePath;

    private float phase = 0f;
    private float waveProgress = 0f; // 0f = bottom-right hidden, 1f = fully expanded to top-left

    private ValueAnimator phaseAnimator;
    private ValueAnimator fillAnimator;

    public WaveView(Context context) {
        super(context);
        init(context);
    }

    public WaveView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public WaveView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        int primaryColor = ContextCompat.getColor(context, R.color.navy_primary);

        frontWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        frontWavePaint.setColor(primaryColor);
        frontWavePaint.setStyle(Paint.Style.FILL);

        backWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backWavePaint.setColor(primaryColor);
        backWavePaint.setAlpha(100);
        backWavePaint.setStyle(Paint.Style.FILL);

        frontWavePath = new Path();
        backWavePath = new Path();

        startPhaseAnimation();
    }

    private void startPhaseAnimation() {
        phaseAnimator = ValueAnimator.ofFloat(0f, (float) (2 * Math.PI));
        phaseAnimator.setDuration(3000);
        phaseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        phaseAnimator.setInterpolator(new LinearInterpolator());
        phaseAnimator.addUpdateListener(animation -> {
            phase = (float) animation.getAnimatedValue();
            invalidate();
        });
        phaseAnimator.start();
    }

    public void startFillAnimation(long startDelay, long duration, @Nullable Runnable onEndListener) {
        fillAnimator = ValueAnimator.ofFloat(0f, 1f);
        fillAnimator.setStartDelay(startDelay);
        fillAnimator.setDuration(duration);
        fillAnimator.setInterpolator(new DecelerateInterpolator(1.2f));
        fillAnimator.addUpdateListener(animation -> {
            waveProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        fillAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (onEndListener != null) {
                    onEndListener.run();
                }
            }
        });
        fillAnimator.start();
    }

    public float getWaveProgress() {
        return waveProgress;
    }

    public void setWaveProgress(float progress) {
        this.waveProgress = progress;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        if (width == 0 || height == 0 || waveProgress <= 0.001f) return;

        // Moves top boundary from below screen (1.25 * height) to completely above screen (-0.45 * height)
        float currentTopY = height * (1.25f - 1.70f * waveProgress);

        // --- DRAW BACK WAVE (Layer 1 - Secondary Depth) ---
        backWavePath.reset();
        float backPhase = phase + 1.2f;
        float backAmplitude = 25f * (1f - waveProgress * 0.5f);
        float backWaveFreq = (float) (2.5 * Math.PI / width);

        float firstBackRatio = 0f;
        float firstBackBaselineY = currentTopY + (1f - firstBackRatio) * 0.35f * height + 20f;
        float firstBackY = (float) (firstBackBaselineY + backAmplitude * Math.sin(-backPhase));
        backWavePath.moveTo(0, firstBackY);

        for (int x = 0; x <= width; x += 10) {
            float ratio = x / (float) width;
            float baselineY = currentTopY + (1f - ratio) * 0.35f * height + 20f;
            float y = (float) (baselineY + backAmplitude * Math.sin(backWaveFreq * x - backPhase));
            backWavePath.lineTo(x, y);
        }
        backWavePath.lineTo(width, height);
        backWavePath.lineTo(0, height);
        backWavePath.close();

        canvas.drawPath(backWavePath, backWavePaint);

        // --- DRAW FRONT WAVE (Layer 2 - Main Navy Wave) ---
        frontWavePath.reset();
        float frontAmplitude = 22f * (1f - waveProgress * 0.5f);
        float frontWaveFreq = (float) (2 * Math.PI / width);

        float firstFrontRatio = 0f;
        float firstFrontBaselineY = currentTopY + (1f - firstFrontRatio) * 0.35f * height;
        float firstFrontY = (float) (firstFrontBaselineY + frontAmplitude * Math.sin(-phase));
        frontWavePath.moveTo(0, firstFrontY);

        for (int x = 0; x <= width; x += 10) {
            float ratio = x / (float) width;
            float baselineY = currentTopY + (1f - ratio) * 0.35f * height;
            float y = (float) (baselineY + frontAmplitude * Math.sin(frontWaveFreq * x - phase));
            frontWavePath.lineTo(x, y);
        }
        frontWavePath.lineTo(width, height);
        frontWavePath.lineTo(0, height);
        frontWavePath.close();

        canvas.drawPath(frontWavePath, frontWavePaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (phaseAnimator != null) {
            phaseAnimator.cancel();
        }
        if (fillAnimator != null) {
            fillAnimator.cancel();
        }
    }
}
