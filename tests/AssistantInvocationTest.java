package local.tvgpt.assistant;

public class AssistantInvocationTest {
  public static void main(String[] args) {
    AssistantInvocation gate = new AssistantInvocation();
    if (gate.ignoreRestart("", 1000)) throw new AssertionError("First key ignored");
    gate.hidden(2000);
    if (!gate.ignoreRestart("", 2150))
      throw new AssertionError("TCL hide/show pair reopened instead of ending");
    if (gate.ignoreRestart("", 3000)) throw new AssertionError("Next separate key ignored");
    gate.hidden(4000);
    if (gate.ignoreRestart("wake", 4100)) throw new AssertionError("Voice wake must still open");
    if (gate.ignoreRestart("launch", 4100)) throw new AssertionError("Launcher must still open");
    AssistantInvocation sources = new AssistantInvocation();
    if (!sources.fromAssistBroadcast(5000) || sources.fromSystemAssistCallback(5150))
      throw new AssertionError("The system callback must not count a broadcast press twice");
    if (!sources.fromSystemAssistCallback(6000) || sources.fromAssistBroadcast(6040))
      throw new AssertionError("A late broadcast must not count a callback twice");
    if (!sources.fromAssistBroadcast(6900) || !sources.fromAssistBroadcast(7700))
      throw new AssertionError("Distinct broadcasts must register independently");
    System.out.println("AssistantInvocationTest: calls, assist sources and TCL hide/show passed");
  }
}
