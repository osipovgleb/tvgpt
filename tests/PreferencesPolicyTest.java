package local.tvgpt.assistant;

import local.tvgpt.assistant.settings.*;
import local.tvgpt.assistant.voice.MicrophoneMode;

public final class PreferencesPolicyTest {
  public static void main(String[] args) {
    if (OrbPalette.IDS.size() != 12 || new java.util.HashSet<>(OrbPalette.IDS).size() != 12)
      throw new AssertionError("12 colours");
    if (OrbPalette.colour("invalid") != OrbPalette.colour("sky"))
      throw new AssertionError("default");
    if (SpeechPreset.values().length != 6
        || SpeechPreset.parse("broken") != SpeechPreset.NORMAL
        || SpeechPreset.QUIET.outputGain != .35) throw new AssertionError("presets");
    for (SpeechPreset p : SpeechPreset.values())
      if (p.instructions.isEmpty()) throw new AssertionError("instructions");
    try {
      OrbPalette.IDS.set(0, "changed");
      throw new AssertionError("mutable palette");
    } catch (UnsupportedOperationException expected) {
    }
    for (String id : OrbPalette.IDS) {
      float[] matrix = OrbPalette.matrix(id);
      for (float value : matrix)
        if (!Float.isFinite(value)) throw new AssertionError("invalid matrix");
      for (int row = 0; row < 3; row++) {
        float white =
            matrix[row * 5]
                + matrix[row * 5 + 1]
                + matrix[row * 5 + 2]
                + matrix[row * 5 + 4] / 255f;
        if (Math.abs(white - 1) > .0001) throw new AssertionError("cloud whites changed");
      }
    }
    for (MicrophoneMode mode : MicrophoneMode.values()) {
      if (MicrophoneMode.parse(mode.name()) != mode) throw new AssertionError("microphone mode");
    }
    if (MicrophoneMode.parse("broken") != MicrophoneMode.AUTO
        || MicrophoneMode.parse(null) != MicrophoneMode.AUTO
        || MicrophoneMode.AUTO.resolve(false) != MicrophoneMode.MIC
        || MicrophoneMode.AUTO.resolve(true) != MicrophoneMode.VOICE_RECOGNITION
        || MicrophoneMode.MIC.resolve(true) != MicrophoneMode.MIC
        || MicrophoneMode.VOICE_RECOGNITION.resolve(false) != MicrophoneMode.VOICE_RECOGNITION)
      throw new AssertionError("microphone selection");
    if (!MicrophoneMode.isBluetoothAddress("AA:bb:01:02:03:04")
        || MicrophoneMode.isBluetoothAddress(null)
        || MicrophoneMode.isBluetoothAddress("")
        || MicrophoneMode.isBluetoothAddress("card=1;device=0")
        || MicrophoneMode.isBluetoothAddress("AA:BB:CC:DD:EE"))
      throw new AssertionError("Bluetooth address detection");
    System.out.println("Preferences policy tests passed");
  }
}
