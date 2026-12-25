package com.example.cellsingularityoverlay;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        buildPanel();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(2, 0xFF38BDF8);
        return d;
    }

    private TextView label(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(14, 10, 14, 10);
        return t;
    }

    private void demo(String feature) {
        Toast.makeText(this, feature + "：原型按钮，尚未连接游戏数据", Toast.LENGTH_SHORT).show();
    }

    private void addButton(LinearLayout root, String text) {
        TextView b = label(text, 14, Color.WHITE);
        b.setBackground(shape(0xFF202B3A, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 5, 0, 5);
        root.addView(b, lp);
        b.setOnClickListener(v -> demo(text));
    }

    private void buildPanel() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 8, 12, 12);
        root.setBackground(shape(0xEE101827, 22));

        TextView header = label("CELL  /  控制台     ⋮", 16, 0xFF70E7FF);
        header.setBackground(shape(0xFF172538, 16));
        root.addView(header);

        TextView hint = label("拖动标题栏移动 · 当前为演示原型", 11, 0xFFCBD5E1);
        root.addView(hint);

        addButton(root, "熵资源（待接入）");
        addButton(root, "信息资源（待接入）");
        addButton(root, "基因资源（待接入）");
        addButton(root, "资源倍率 ×2 / ×5 / ×10（待接入）");
        addButton(root, "进化加速（待接入）");
        addButton(root, "自动购买（待接入）");

        TextView close = label("关闭悬浮窗", 14, 0xFFFF9B9B);
        close.setGravity(Gravity.CENTER);
        root.addView(close);
        close.setOnClickListener(v -> stopSelf());

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24; params.y = 160;

        header.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY; float downX, downY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    downX = e.getRawX(); downY = e.getRawY(); return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - downX);
                    params.y = startY + (int)(e.getRawY() - downY);
                    wm.updateViewLayout(panel, params); return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });

        panel = root;
        wm.addView(panel, params);
    }

    @Override public void onDestroy() {
        if (panel != null && wm != null) { wm.removeView(panel); panel = null; }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
