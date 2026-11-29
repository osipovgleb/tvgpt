package local.tvgpt.assistant;

/** Deduplicates callbacks from the system assistant. */
final class AssistantInvocation {
  private long hiddenAt = -10000;
  private long broadcastAt = -10000;
  private long callbackAt = -10000;

  boolean fromAssistBroadcast(long now) {
    if (now >= callbackAt && now - callbackAt < 400) {
      callbackAt = -10000;
      return false;
    }
    broadcastAt = now;
    return true;
  }

  boolean fromSystemAssistCallback(long now) {
    if (now >= broadcastAt && now - broadcastAt < 400) {
      broadcastAt = -10000;
      return false;
    }
    callbackAt = now;
    return true;
  }

  void hidden(long now) {
    hiddenAt = now;
  }

  boolean ignoreRestart(String source, long now) {
    if (source.isEmpty() && now >= hiddenAt && now - hiddenAt < 600) {
      hiddenAt = -10000;
      return true;
    }
    return false;
  }
}
