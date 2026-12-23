package com.example.sochitieu;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import java.util.Locale;
import org.json.JSONObject;

public class Speaker {
    private static TextToSpeech tts;
    private static boolean ready = false;
    private static Runnable onReady;

    public static void speak(Context ctx, JSONObject s, final String text) {
        final Context app = ctx.getApplicationContext();
        JSONObject o0 = s.optJSONObject("o");
        final JSONObject o = o0 == null ? new JSONObject() : o0;
        final boolean ting = o.optBoolean("ting", true);
        final boolean repeat = o.optBoolean("repeat", false);
        final boolean silent = o.optBoolean("silent", true);
        final boolean duck = o.optBoolean("duck", true);
        final boolean maxvol = o.optBoolean("maxvol", true);
        final String stream = o.optString("stream", "media");
        final Handler h = new Handler(Looper.getMainLooper());

        h.post(new Runnable() {
            public void run() {
                final int volStream;
                final int usage;
                if (silent) {
                    volStream = AudioManager.STREAM_ALARM;
                    usage = AudioAttributes.USAGE_ALARM;
                } else if (stream.equals("ringtone")) {
                    volStream = AudioManager.STREAM_RING;
                    usage = AudioAttributes.USAGE_NOTIFICATION_RINGTONE;
                } else if (stream.equals("notification")) {
                    volStream = AudioManager.STREAM_NOTIFICATION;
                    usage = AudioAttributes.USAGE_NOTIFICATION;
                } else {
                    volStream = AudioManager.STREAM_MUSIC;
                    usage = AudioAttributes.USAGE_MEDIA;
                }
                final AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
                final int oldVol = am.getStreamVolume(volStream);
                final AudioManager.OnAudioFocusChangeListener nop = new AudioManager.OnAudioFocusChangeListener() {
                    public void onAudioFocusChange(int c) {}
                };
                if (maxvol) {
                    try { am.setStreamVolume(volStream, am.getStreamMaxVolume(volStream), 0); } catch (Exception e) {}
                }
                if (duck) am.requestAudioFocus(nop, volStream, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
                long delay = 0;
                if (ting) {
                    try {
                        ToneGenerator tg = new ToneGenerator(volStream, 100);
                        tg.startTone(ToneGenerator.TONE_PROP_ACK, 400);
                        delay = 600;
                    } catch (Exception e) {}
                }
                final String lastId = repeat ? "b" : "a";
                final Runnable go = new Runnable() {
                    public void run() {
                        tts.setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(usage)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                            public void onStart(String id) {}
                            public void onError(String id) { done(id); }
                            public void onDone(String id) { done(id); }
                            private void done(String id) {
                                if (!id.equals(lastId)) return;
                                try { am.setStreamVolume(volStream, oldVol, 0); } catch (Exception e) {}
                                am.abandonAudioFocus(nop);
                            }
                        });
                        Bundle p = new Bundle();
                        tts.speak(text, TextToSpeech.QUEUE_FLUSH, p, "a");
                        if (repeat) tts.speak(text, TextToSpeech.QUEUE_ADD, p, "b");
                    }
                };
                final long d = delay;
                Runnable start = new Runnable() { public void run() { h.postDelayed(go, d); } };
                if (ready) {
                    start.run();
                } else {
                    onReady = start;
                    if (tts == null) {
                        tts = new TextToSpeech(app, new TextToSpeech.OnInitListener() {
                            public void onInit(int st) {
                                ready = st == TextToSpeech.SUCCESS;
                                if (ready) {
                                    tts.setLanguage(new Locale("vi", "VN"));
                                    if (onReady != null) onReady.run();
                                }
                            }
                        });
                    }
                }
            }
        });
    }
}
