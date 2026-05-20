package com.genz.genztalks.shimmer;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

public class ShimmerView extends View {

    private Paint paint;
    private LinearGradient gradient;
    private Matrix matrix;
    private float translateX = 0;
    private ValueAnimator animator;

    public ShimmerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        matrix = new Matrix();

        animator = ValueAnimator.ofFloat(0, 1000);
        animator.setDuration(1200);
        animator.setRepeatCount(ValueAnimator.INFINITE);

        animator.addUpdateListener(animation -> {
            translateX = (float) animation.getAnimatedValue();
            invalidate();
        });

        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        gradient = new LinearGradient(
                translateX - 300, 0,
                translateX, getHeight(),
                new int[]{
                        Color.parseColor("#2A2A2A"),
                        Color.parseColor("#3A3A3A"),
                        Color.parseColor("#2A2A2A")
                },
                null,
                Shader.TileMode.CLAMP
        );

        paint.setShader(gradient);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
    }
}