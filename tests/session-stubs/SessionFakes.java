package local.tvgpt.assistant;

import android.content.Context;

class VoicePanel extends android.view.View {
  static VoicePanel active;
  int closes, resumePresses;
  boolean remoteMicrophone = true;

  VoicePanel(Context c, Runnable exit, boolean compact) {}

  void close() {
    if (closes != 0) return;
    closes++;
    if (active == this) active = null;
  }

  void requestEnd() {
    close();
  }

  void begin() {
    active = this;
  }

  void resumeCapture() {
    resumePresses++;
  }

  void checkVoice() {}
}

class TvAccessibility {
  static TvAccessibility current;
  Object owner;
  VoicePanel overlay;
  boolean rejectToken, handledAssist;

  boolean fromSystemAssistCallback() {
    return !handledAssist;
  }

  boolean assistKeyHandledRecently() {
    return handledAssist;
  }

  void detachVoiceSession(Object owner) {
    if (this.owner == owner) this.owner = null;
  }

  boolean hasRemoteMicrophoneOverlay(VoicePanel panel) {
    return panel != null && overlay == panel && panel.remoteMicrophone;
  }

  boolean ownsVoiceOverlay(Object owner) {
    return this.owner == owner && overlay != null;
  }

  void hideVoiceOverlay(Object owner) {
    if (this.owner == owner) {
      if (overlay != null) overlay.close();
      overlay = null;
      this.owner = null;
    }
  }

  void showVoiceOverlay(Object owner, Runnable finish) {
    this.owner = owner;
    if (rejectToken) throw new android.view.WindowManager.BadTokenException("stale token");
  }

  void detachVoiceSessionForHome() {
    Object old = owner;
    owner = null;
    if (old != null) ((android.service.voice.VoiceInteractionSession) old).finish();
  }
}

class RemoteFocus {
  static void attach(android.view.Window w) {}

  static void detach(android.view.Window w) {}
}
