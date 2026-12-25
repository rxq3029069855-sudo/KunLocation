package com.kun.location;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.widget.Toast;

public class MockLocationService extends Service {
    public static final String ACTION_START = "com.kun.location.START";
    private static final String CHANNEL = "kun_mock_location";
    private LocationManager manager;
    private boolean providerAdded = false;
    private double latitude, longitude;

    @Override public void onCreate() { super.onCreate(); manager = (LocationManager)getSystemService(LOCATION_SERVICE); createChannel(); }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_START.equals(intent.getAction())) { stopSelf(); return START_NOT_STICKY; }
        latitude = intent.getDoubleExtra("lat", 31.2304); longitude = intent.getDoubleExtra("lon", 121.4737);
        startForeground(7, buildNotification());
        try {
            if (!providerAdded) {
                try { manager.removeTestProvider(LocationManager.GPS_PROVIDER); } catch (Exception ignored) {}
                manager.addTestProvider(LocationManager.GPS_PROVIDER, false, true, false, false, true, true, true, android.location.Criteria.POWER_HIGH, android.location.Criteria.ACCURACY_FINE);
                providerAdded = true;
            }
            manager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true);
            pushLocation();
        } catch (SecurityException e) {
            stopForeground(true); stopSelf(); Toast.makeText(this, "未获模拟位置授权：请在开发者选项中选择 Kun Location", Toast.LENGTH_LONG).show();
        } catch (Exception e) { stopForeground(true); stopSelf(); }
        return START_STICKY;
    }

    private void pushLocation() {
        Location loc = new Location(LocationManager.GPS_PROVIDER);
        loc.setLatitude(latitude); loc.setLongitude(longitude); loc.setAccuracy(3.0f);
        loc.setAltitude(10.0); loc.setSpeed(0.0f); loc.setBearing(0.0f);
        loc.setTime(System.currentTimeMillis()); loc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        if (Build.VERSION.SDK_INT >= 26) loc.setVerticalAccuracyMeters(3.0f);
        manager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) { NotificationChannel c = new NotificationChannel(CHANNEL, "模拟定位运行状态", NotificationManager.IMPORTANCE_LOW); getSystemService(NotificationManager.class).createNotificationChannel(c); }
    }
    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= 26) return new Notification.Builder(this, CHANNEL).setContentTitle("Kun Location 正在运行").setContentText("正在提供模拟 GPS 坐标").setSmallIcon(android.R.drawable.ic_menu_mylocation).setOngoing(true).build();
        return new Notification.Builder(this).setContentTitle("Kun Location 正在运行").setContentText("正在提供模拟 GPS 坐标").setSmallIcon(android.R.drawable.ic_menu_mylocation).setOngoing(true).build();
    }
    @Override public void onDestroy() {
        try { if (providerAdded) { manager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, false); manager.removeTestProvider(LocationManager.GPS_PROVIDER); } } catch (Exception ignored) {}
        providerAdded = false; super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
