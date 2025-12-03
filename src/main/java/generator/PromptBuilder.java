package generator;

public class PromptBuilder {

    /**
     * Build a prompt that instructs the model to return valid JSON ONLY.
     * The JSON must follow the shape of GeneratedArtifacts.
     */
    public String buildPrompt(String inputText) {
        String system = "Act as an expert Test Automation Engineer(Cucumber BDD). Convert plain English test steps into " +
                "three artifacts: feature (Gherkin), stepDefinitions (Java with Cucumber annotations), and pageObjects (list of classes).\n" +
                "RETURN ONLY valid JSON with keys: feature (string), stepDefinitions (string), pageObjects (array of {name, code}).\n" +
                "Do NOT output any explanation or extra text. Make Java code minimal and compilable skeletons.\n\n";

        String user = "Plain English input:\n" + inputText + "\n\n" +
                "Rules:\n" +
                "1) Create a Feature with a clear title and one Scenario (or multiple if input contains multiple scenarios).\n" +
                "2) Steps should be concise and natural language.\n" +
                "3) StepDefinitions should include @Given/@When/@Then/@And with method skeletons and TODO comments.\n" +
                "4) PageObjects should be simple Java class skeletons with field names and placeholder methods.\n" +
                "5) Escape newlines properly in JSON strings.\n\n" +
                "Return JSON now.";
        return system + user;
    }
}
