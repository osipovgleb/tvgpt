package local.tvgpt.assistant.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Voice IDs offered by the settings and used for Live calls. */
public final class VoiceCatalogue {
  public static final String DEFAULT = "cove";
  public static final List<String> CANDIDATES =
      Collections.unmodifiableList(
          Arrays.asList(
              "cove", "juniper", "maple", "spruce", "ember", "vale", "breeze", "arbor", "sol"));

  private VoiceCatalogue() {}
}
