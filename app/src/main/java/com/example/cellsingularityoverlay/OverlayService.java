package com.example.cellsingularityoverlay;

import android.app.AlertDialog;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;
    private SharedPreferences prefs;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("local_controls", MODE_PRIVATE);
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
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(14, 10, 14, 10);
        return t;
    }

    private void addButton(LinearLayout root, String text, Runnable action) {
        TextView b = label(text, 14, Color.WHITE);
        b.setBackground(shape(0xFF202B3A, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 5, 0, 5);
        root.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void showOverlayDialog(AlertDialog dialog) {
        if (dialog.getWindow() != null) {
            dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        }
        dialog.show();
    }

    private void editLocalResource(String title, String key) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(prefs.getString(key, "0"));
        input.setSelectAllOnFocus(true);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(title + " · 本地记录")
            .setMessage("输入一个数值保存到本应用。此数值仅用于面板本地记录，不会写入游戏。")
            .setView(input)
            .setNegativeButton("取消", null)
            .setPositiveButton("保存", (d, which) -> {
                String value = input.getText().toString().trim();
                if (value.isEmpty()) value = "0";
                prefs.edit().putString(key, value).apply();
                Toast.makeText(this, title + "本地记录已保存：" + value, Toast.LENGTH_SHORT).show();
            }).create();
        showOverlayDialog(dialog);
    }

    private void chooseMultiplier() {
        final String[] choices = {"×1", "×2", "×5", "×10"};
        final int[] values = {1, 2, 5, 10};
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("资源倍率 · 本地计算")
            .setItems(choices, (d, which) -> {
                prefs.edit().putInt("multiplier", values[which]).apply();
                Toast.makeText(this, "本地计算倍率已设为 ×" + values[which] +
                    "（不会改变游戏资源）", Toast.LENGTH_LONG).show();
            }).setNegativeButton("取消", null).create();
        showOverlayDialog(dialog);
    }

    private void chooseSpeed() {
        final String[] choices = {"×1（默认）", "×2", "×5"};
        final int[] values = {1, 2, 5};
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("进化加速 · 面板预设")
            .setMessage("这里只保存你选择的预设，不会改变游戏运行速度。")
            .setItems(choices, (d, which) -> {
                prefs.edit().putInt("speed_preset", values[which]).apply();
                Toast.makeText(this, "已保存面板预设 ×" + values[which], Toast.LENGTH_SHORT).show();
            }).setNegativeButton("取消", null).create();
        showOverlayDialog(dialog);
    }

    private void toggleAutoBuy(TextView button) {
        boolean enabled = !prefs.getBoolean("auto_buy", false);
        prefs.edit().putBoolean("auto_buy", enabled).apply();
        button.setText("自动购买设置：" + (enabled ? "已开启（仅本地开关）" : "已关闭"));
        Toast.makeText(this, "已" + (enabled ? "开启" : "关闭") +
            "本地开关；当前不会自动操作游戏", Toast.LENGTH_LONG).show();
    }

    private void showCompatibility() {
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("游戏数据接口检测")
            .setMessage("检测结果：尚未发现本项目可合法调用的官方游戏数据接口。\n\n" +
                "当前可用：本地资源数值记录、倍率计算预设、加速预设和自动购买开关。\n\n" +
                "这些设置不会修改 Google Play 官方版的游戏进度、资源或存档。")
            .setPositiveButton("知道了", null)
            .create();
        showOverlayDialog(dialog);
    }

    private void buildPanel() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 8, 12, 12);
        root.setBackground(shape(0xEE101827, 22));

        TextView header = label("CELL  /  控制台     ⋮", 16, 0xFF70E7FF);
        header.setBackground(shape(0xFF172538, 16));
        root.addView(header);

        TextView hint = label("拖动标题栏移动 · 本地控制面板", 11, 0xFFCBD5E1);
        root.addView(hint);

        addButton(root, "熵资源：编辑本地数值", () -> editLocalResource("熵资源", "entropy"));
        addButton(root, "信息资源：编辑本地数值", () -> editLocalResource("信息资源", "ideas"));
        addButton(root, "基因资源：编辑本地数值", () -> editLocalResource("基因资源", "genes"));
        addButton(root, "资源倍率：选择 ×2 / ×5 / ×10", this::chooseMultiplier);
        addButton(root, "进化加速：选择预设", this::chooseSpeed);

        TextView autoBuy = label("自动购买设置：" +
            (prefs.getBoolean("auto_buy", false) ? "已开启（仅本地开关）" : "已关闭"), 14, Color.WHITE);
        autoBuy.setBackground(shape(0xFF202B3A, 18));
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        autoLp.setMargins(0, 5, 0, 5);
        root.addView(autoBuy, autoLp);
        autoBuy.setOnClickListener(v -> toggleAutoBuy(autoBuy));

        addButton(root, "检查游戏数据接口", this::showCompatibility);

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
        params.x = 24;
        params.y = 160;

        header.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY;
            float downX, downY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x;
                    startY = params.y;
                    downX = e.getRawX();
                    downY = e.getRawY();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - downX);
                    params.y = startY + (int)(e.getRawY() - downY);
                    wm.updateViewLayout(panel, params);
                    return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });

        panel = root;
        wm.addView(panel, params);
    }

    @Override public void onDestroy() {
        if (panel != null && wm != null) {
            wm.removeView(panel);
            panel = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) {
        return null;
    }
}
