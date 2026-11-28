package juloo.keyboard2;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.view.KeyEvent;

public final class SoundCompat
{
  static SoundPool sound_pool = null;
  static int id_standard = 0;
  static int id_spacebar = 0;
  static int id_delete = 0;
  static int id_return = 0;
  static boolean loaded = false;

  public static void init(Context ctx)
  {
    if (sound_pool != null)
      return;
    try
    {
      AudioAttributes attrs = new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build();
      sound_pool = new SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(attrs)
        .build();
      sound_pool.setOnLoadCompleteListener((sp, sampleId, status) -> {
        if (status == 0)
          loaded = true;
      });
      id_standard = sound_pool.load(ctx, R.raw.keypress_standard, 1);
      id_spacebar = sound_pool.load(ctx, R.raw.keypress_spacebar, 1);
      id_delete = sound_pool.load(ctx, R.raw.keypress_delete, 1);
      id_return = sound_pool.load(ctx, R.raw.keypress_return, 1);
    }
    catch (Exception e) {}
  }

  public static void play(Context ctx, Config config, KeyValue kv)
  {
    if (!config.sound_enabled || config.sound_volume <= 0)
      return;
    if (sound_pool == null)
      init(ctx);
    if (!loaded || sound_pool == null)
      return;

    int sound_id = id_standard;
    if (kv != null)
    {
      switch (kv.getKind())
      {
        case Char:
          if (kv.getChar() == ' ')
            sound_id = id_spacebar;
          break;
        case Keyevent:
          int code = kv.getKeyevent();
          if (code == KeyEvent.KEYCODE_DEL || code == KeyEvent.KEYCODE_FORWARD_DEL)
            sound_id = id_delete;
          else if (code == KeyEvent.KEYCODE_ENTER)
            sound_id = id_return;
          else if (code == KeyEvent.KEYCODE_SPACE)
            sound_id = id_spacebar;
          break;
        default:
          break;
      }
    }

    float vol = Math.min(1.0f, Math.max(0.0f, config.sound_volume / 100.0f));
    sound_pool.play(sound_id, vol, vol, 1, 0, 1.0f);
  }
}
