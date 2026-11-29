package local.tvgpt.assistant.settings;

import android.content.Context;
import android.content.SharedPreferences;
import local.tvgpt.assistant.voice.MicrophoneMode;

public final class AssistantPreferences {
  private final SharedPreferences prefs;

  public AssistantPreferences(Context c) {
    prefs = c.getSharedPreferences("appearance_audio", 0);
  }

  public String theme() {
    return OrbPalette.valid(read("theme", "sky"));
  }

  public void theme(String id) {
    prefs.edit().putString("theme", OrbPalette.valid(id)).apply();
  }

  public String voice() {
    String id = read("voice", VoiceCatalogue.DEFAULT);
    return VoiceCatalogue.CANDIDATES.contains(id) ? id : VoiceCatalogue.DEFAULT;
  }

  public void voice(String id) {
    if (!VoiceCatalogue.CANDIDATES.contains(id)) throw new IllegalArgumentException("voice");
    prefs.edit().putString("voice", id).apply();
  }

  public SpeechPreset preset() {
    return SpeechPreset.parse(read("preset", "NORMAL"));
  }

  public void preset(SpeechPreset p) {
    prefs.edit().putString("preset", p.name()).apply();
  }

  public MicrophoneMode microphoneMode() {
    return MicrophoneMode.parse(read("microphone_mode", MicrophoneMode.AUTO.name()));
  }

  public void microphoneMode(MicrophoneMode mode) {
    prefs.edit().putString("microphone_mode", mode.name()).apply();
  }

  private String read(String key, String fallback) {
    try {
      return prefs.getString(key, fallback);
    } catch (ClassCastException e) {
      return fallback;
    }
  }
}
