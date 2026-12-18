package com.yanki.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

/**
 * Yankı — görüşme sırasında çalışan ön plan servisi.
 *
 * Ekran kapansa veya uygulama arka plana geçse de görüşmenin sürmesini sağlar:
 *   • Sürekli (ongoing) bildirim gösterir — kullanıcı görüşmenin açık olduğunu görür.
 *   • Kısmi wakelock alır — işlemci uykuya geçip ses kesilmez.
 *   • Sesi iletişim moduna alır (kulaklık varsa kulaklığa, yoksa hoparlöre yönlendirir).
 *
 * Bildirim üzerine dokununca uygulama öne gelir. Görüşme bitince arayüz
 * YankiNative.setCallActive(false) çağırır ve servis kendini kapatır.
 */
public class CallService extends Service {

    public static final String ACTION_START = "com.yanki.app.action.CALL_START";
    public static final String ACTION_STOP = "com.yanki.app.action.CALL_STOP";

    private static final String CHANNEL_ID = "yanki_call";
    private static final String WAKE_TAG = "Yanki::Call";
    private static final int NOTIF_ID = 2001;

    private AudioManager audio;
    private AudioFocusRequest focusRequest;
    private PowerManager.WakeLock wake;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        try {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null) {
                wake = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_TAG);
                wake.setReferenceCounted(false);
            }
        } catch (Exception ignored) {
        }
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopCall();
            return START_NOT_STICKY;
        }
        startCall();
        return START_STICKY;
    }

    /** Ön plan bildirimini başlatır, wakelock alır ve sesi görüşme moduna alır. */
    private void startCall() {
        Notification notification = buildNotification();
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                // Android 11+: mikrofon tipi belirtilmeden startForeground SecurityException verir.
                startForeground(NOTIF_ID, notification,
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                                | android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(NOTIF_ID, notification);
            }
        } catch (Exception e) {
            try {
                startForeground(NOTIF_ID, notification);
            } catch (Exception ignored) {
                // Bildirim gösterilemiyorsa (izin yok) görüşme yine de sürer.
            }
        }
        try {
            if (wake != null && !wake.isHeld()) wake.acquire();
        } catch (Exception ignored) {
        }
        routeAudio(true);
    }

    private void stopCall() {
        routeAudio(false);
        releaseWake();
        try {
            stopForeground(true);
        } catch (Exception ignored) {
        }
        stopSelf();
    }

    private void releaseWake() {
        try {
            if (wake != null && wake.isHeld()) wake.release();
        } catch (Exception ignored) {
        }
    }

    /**
     * Ses yönlendirmesi. Açıkken: ses akışına odak alınır, ses modu iletişime çevrilir ve
     * ses çıkışı yönlendirilir (kulaklık takılıysa kulaklık, değilse hoparlör).
     * Kapanırken: her şey eski hâline döndürülür.
     */
    private void routeAudio(boolean on) {
        if (audio == null) return;
        try {
            if (on) {
                if (Build.VERSION.SDK_INT >= 26) {
                    AudioAttributes attributes = new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build();
                    focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                            .setAudioAttributes(attributes)
                            .setAcceptsDelayedFocusGain(false)
                            .build();
                    audio.requestAudioFocus(focusRequest);
                }
                audio.setMode(AudioManager.MODE_IN_COMMUNICATION);
                audio.setSpeakerphoneOn(true);
            } else {
                audio.setSpeakerphoneOn(false);
                audio.setMode(AudioManager.MODE_NORMAL);
                if (Build.VERSION.SDK_INT >= 26 && focusRequest != null) {
                    audio.abandonAudioFocusRequest(focusRequest);
                }
                focusRequest = null;
            }
        } catch (Exception ignored) {
        }
    }

    private Notification buildNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        // minSdk 24 olduğu için FLAG_IMMUTABLE her sürümde kullanılabilir (Android 12+ zorunlu).
        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        builder.setContentTitle(getString(R.string.call_notification_title))
                .setContentText(getString(R.string.call_notification_text))
                .setSmallIcon(R.drawable.ic_stat)
                .setContentIntent(contentIntent)
                .setOngoing(true)
                .setShowWhen(false)
                .setOnlyAlertOnce(true);
        return builder.build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, getString(R.string.call_channel_name), NotificationManager.IMPORTANCE_LOW);
            channel.setDescription(getString(R.string.call_channel_desc));
            channel.setShowBadge(false);
            channel.setSound(null, null);
            nm.createNotificationChannel(channel);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onDestroy() {
        routeAudio(false);
        releaseWake();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;                       // bağlanma kullanılmıyor
    }
}
