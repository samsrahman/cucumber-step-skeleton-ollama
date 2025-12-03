package llm;

public interface LLMClient {
    /**
     * Send prompt and return raw model output (string).
     */
    String ask(String prompt) throws Exception;
}
