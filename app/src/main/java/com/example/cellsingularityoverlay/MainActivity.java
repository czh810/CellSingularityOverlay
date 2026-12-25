package com.example.cellsingularityoverlay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 48, 36, 36);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackgroundColor(0xFF10151F);

        TextView title = new TextView(this);
        title.setText("CELL  //  MOD 管理器");
        title.setTextColor(0xFF70E7FF);
        title.setTextSize(22);
        title.setPadding(0, 0, 0, 24);
        box.addView(title);

        TextView note = new TextView(this);
        note.setText("独立存档工具：导入可访问的存档、查看变量、编辑并导出副本。不会直接访问游戏私有目录或注入游戏进程。");
        note.setTextColor(0xFFE2E8F0);
        note.setTextSize(15);
        note.setPadding(0, 0, 0, 24);
        box.addView(note);

        Button editor = new Button(this);
        editor.setText("打开存档编辑器");
        editor.setOnClickListener(v -> startActivity(new Intent(this, SaveEditorActivity.class)));
        box.addView(editor);

        Button permission = new Button(this);
        permission.setText("授予悬浮窗权限");
        permission.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        box.addView(permission);

        Button start = new Button(this);
        start.setText("启动悬浮窗");
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "请先授予悬浮窗权限", Toast.LENGTH_SHORT).show();
                return;
            }
            startService(new Intent(this, OverlayService.class));
            Toast.makeText(this, "悬浮窗已启动", Toast.LENGTH_SHORT).show();
        });
        box.addView(start);

        Button stop = new Button(this);
        stop.setText("关闭悬浮窗");
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        box.addView(stop);

        setContentView(box);
    }
}
