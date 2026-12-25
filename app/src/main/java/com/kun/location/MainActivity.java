package com.kun.location;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText latInput, lonInput;
    private TextView status;
    private double pendingLat, pendingLon;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF101827);
        getWindow().setNavigationBarColor(0xFF101827);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(22));
        root.setBackgroundColor(0xFFF4F6FA);

        TextView title = new TextView(this); title.setText("Kun Location"); title.setTextSize(28); title.setTextColor(0xFF142033); title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(58)));
        TextView sub = new TextView(this); sub.setText("安卓模拟位置工具 · 无需 Root"); sub.setTextSize(14); sub.setTextColor(0xFF667085); sub.setGravity(Gravity.CENTER);
        root.addView(sub, new LinearLayout.LayoutParams(-1, dp(34)));

        status = new TextView(this); status.setText("状态：尚未启动"); status.setTextSize(15); status.setTextColor(0xFF344054); status.setPadding(dp(14), dp(14), dp(14), dp(14)); status.setBackgroundColor(0xFFE7ECF3);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.setMargins(0, dp(22), 0, dp(18)); root.addView(status, sp);

        latInput = field("纬度 Latitude，例如 31.2304"); lonInput = field("经度 Longitude，例如 121.4737");
        latInput.setText("31.2304"); lonInput.setText("121.4737");
        root.addView(latInput, margin()); root.addView(lonInput, margin());

        Button start = button("开始模拟 GPS 定位", 0xFF1677FF); root.addView(start, margin());
        start.setOnClickListener(v -> startMock());
        Button stop = button("停止模拟定位", 0xFF475467); root.addView(stop, margin());
        stop.setOnClickListener(v -> { stopService(new Intent(this, MockLocationService.class)); status.setText("状态：已请求停止模拟定位"); });
        Button settings = button("打开开发者选项设置", 0xFF667085); root.addView(settings, margin());
        settings.setOnClickListener(v -> { try { startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); } catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); } });
        Button map = button("在地图中查看当前坐标", 0xFF667085); root.addView(map, margin());
        map.setOnClickListener(v -> openMap());

        TextView note = new TextView(this);
        note.setText("使用前：在系统开发者选项中，将“选择模拟位置信息应用”设为 Kun Location。此版本模拟 Android GPS_PROVIDER，不会伪造 Wi-Fi、基站、蓝牙扫描结果或 IP 定位。不同 vivo / OriginOS 版本的菜单名称可能略有不同。");
        note.setTextSize(12); note.setTextColor(0xFF667085); note.setPadding(2, dp(20), 2, 0); root.addView(note);
        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 9);
    }

    private EditText field(String hint) { EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(16); e.setHint(hint); e.setPadding(dp(14), dp(10), dp(14), dp(10)); e.setBackgroundColor(0xFFFFFFFF); return e; }
    private Button button(String text, int color) { Button b = new Button(this); b.setText(text); b.setTextColor(0xFFFFFFFF); b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color)); return b; }
    private LinearLayout.LayoutParams margin() { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(54)); p.setMargins(0, dp(7), 0, dp(7)); return p; }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    private void startMock() {
        try {
            double lat = Double.parseDouble(latInput.getText().toString().trim());
            double lon = Double.parseDouble(lonInput.getText().toString().trim());
            if (lat < -90 || lat > 90 || lon < -180 || lon > 180) throw new IllegalArgumentException();
            pendingLat = lat; pendingLon = lon;
            if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 10);
                return;
            }
            launchMock(lat, lon);
        } catch (Exception e) { Toast.makeText(this, "请输入有效经纬度", Toast.LENGTH_LONG).show(); }
    }
    private void launchMock(double lat, double lon) {
        Intent i = new Intent(this, MockLocationService.class); i.setAction(MockLocationService.ACTION_START);
        i.putExtra("lat", lat); i.putExtra("lon", lon);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        status.setText(String.format(java.util.Locale.US, "状态：正在模拟 GPS\n纬度：%.6f\n经度：%.6f", lat, lon));
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 10 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) launchMock(pendingLat, pendingLon);
        else if (requestCode == 10) Toast.makeText(this, "需要位置权限才能运行前台定位服务", Toast.LENGTH_LONG).show();
    }

    private void openMap() {
        try { double lat = Double.parseDouble(latInput.getText().toString()); double lon = Double.parseDouble(lonInput.getText().toString());
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + lat + "," + lon + "?q=" + lat + "," + lon)); startActivity(i);
        } catch (Exception e) { Toast.makeText(this, "请先输入有效坐标", Toast.LENGTH_SHORT).show(); }
    }
}
