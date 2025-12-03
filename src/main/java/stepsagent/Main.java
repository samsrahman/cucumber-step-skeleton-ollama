package stepsagent;

import generator.OutputWriter;
import generator.PromptBuilder;
import generator.ScenarioParser;
import llm.LLMClient;
import llm.OllamaClient;
import model.GeneratedArtifacts;
import model.PageObject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Cucumber Step Skeleton Generator (Ollama) - started");

        if (args.length == 0) {
            System.out.println("Usage: java -jar steps-agent-ollama.jar <input-file>");
            System.out.println("Or place a file at input/scenario.txt and run with no args.");
        }

        String inputPath = (args.length > 0) ? args[0] : "input/scenario.txt";
        String inputText = Files.readString(Path.of(inputPath)).trim();

        if (inputText.isEmpty()) {
            System.err.println("Input file is empty. Please add plain-English steps in " + inputPath);
            System.exit(1);
        }

        PromptBuilder promptBuilder = new PromptBuilder();
        String prompt = promptBuilder.buildPrompt(inputText);

        // Use Ollama local model. Change model name if you pulled other model.
        String modelName = "phi3";

        LLMClient llm = new OllamaClient("http://localhost:11434/api/generate", modelName);

        System.out.println("Sending prompt to local Ollama model (" + modelName + ") ...");
        String llmResponse = llm.ask(prompt);

        System.out.println("Parsing LLM response...");
        // parseMultiple now returns a List<GeneratedArtifacts>
        List<GeneratedArtifacts> artifactsList = ScenarioParser.parseMultiple(llmResponse);

        // Optional: log all parsed artifacts
        for (GeneratedArtifacts artifacts : artifactsList) {
            System.out.println("Feature: " + artifacts.getFeature());
            System.out.println("Steps: " + artifacts.getStepDefinitions());
            if (artifacts.getPageObjects() != null) {
                for (PageObject po : artifacts.getPageObjects()) {
                    System.out.println("PageObject: " + po.getName());
                }
            }
            System.out.println("------------------------");
        }

        System.out.println("Writing output files to ./output/ ...");
        for (GeneratedArtifacts artifacts : artifactsList) {
            OutputWriter.writeAll(artifacts, Path.of("output"));
        }


        System.out.println("Done. Check the 'output' folder for feature, stepdefs, and pageobjects.");
    }
}