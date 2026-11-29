package local.tvgpt.assistant.voice;

import java.util.regex.Pattern;

public enum MicrophoneMode {
  AUTO("Авто"),
  MIC("MIC"),
  VOICE_RECOGNITION("VOICE_RECOGNITION");

  private static final Pattern BLUETOOTH_ADDRESS =
      Pattern.compile("(?i)(?:[0-9a-f]{2}:){5}[0-9a-f]{2}");
  public final String label;

  MicrophoneMode(String label) {
    this.label = label;
  }

  public static MicrophoneMode parse(String name) {
    if (name == null) return AUTO;
    try {
      return valueOf(name);
    } catch (IllegalArgumentException invalid) {
      return AUTO;
    }
  }

  public MicrophoneMode resolve(boolean bridgeInputPresent) {
    if (this != AUTO) return this;
    return bridgeInputPresent ? VOICE_RECOGNITION : MIC;
  }

  public static boolean isBluetoothAddress(String address) {
    return address != null && BLUETOOTH_ADDRESS.matcher(address).matches();
  }
}
