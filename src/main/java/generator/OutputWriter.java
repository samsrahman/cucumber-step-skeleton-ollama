package generator;

import model.GeneratedArtifacts;
import model.PageObject;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class OutputWriter {

    public static void writeAll(GeneratedArtifacts artifacts, Path baseOutput) throws Exception {
        if (artifacts == null) throw new IllegalArgumentException("artifacts is null");

        Path featuresDir = baseOutput.resolve("features");
        Path stepsDir = baseOutput.resolve("stepdefinitions");
        Path poDir = baseOutput.resolve("pageobjects");

        Files.createDirectories(featuresDir);
        Files.createDirectories(stepsDir);
        Files.createDirectories(poDir);

        // write feature
        String featureText = artifacts.getFeature() == null ? "" : artifacts.getFeature();
        Files.writeString(featuresDir.resolve("generated_scenario.feature"), featureText, StandardCharsets.UTF_8);

        // write step definitions
        String stepText = artifacts.getStepDefinitions() == null ? "" : artifacts.getStepDefinitions();
        Files.writeString(stepsDir.resolve("StepDefinitions.java"), stepText, StandardCharsets.UTF_8);

        // write page objects
        List<PageObject> pos = artifacts.getPageObjects();
        if (pos != null) {
            for (PageObject p : pos) {
                String name = (p.getName() == null || p.getName().isBlank()) ? "PageObject" : p.getName();
                String code = p.getCode() == null ? "" : p.getCode();
                Files.writeString(poDir.resolve(name + ".java"), code, StandardCharsets.UTF_8);
            }
        }
    }
}
