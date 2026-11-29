package local.tvgpt.assistant.voice;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;

/** Resolves an input source once per call so capture and remote controls use the same mode. */
public final class MicrophoneInput {
  private MicrophoneInput() {}

  public static MicrophoneMode resolve(Context context, MicrophoneMode mode) {
    if (mode != MicrophoneMode.AUTO) return mode;
    AudioManager audio = context.getSystemService(AudioManager.class);
    if (audio != null) {
      // Some TV firmware exposes a Bluetooth remote as an addressed wired-headset input.
      for (AudioDeviceInfo input : audio.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
        if (input.getType() == AudioDeviceInfo.TYPE_WIRED_HEADSET
            && MicrophoneMode.isBluetoothAddress(input.getAddress())) return mode.resolve(true);
      }
    }
    return mode.resolve(false);
  }
}
