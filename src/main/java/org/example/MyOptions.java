package org.example;

import java.util.ArrayList;
import java.util.List;

public class MyOptions {
    private String outputPath = ".";
    private String prefix = "";
    private boolean append = false;
    private boolean fullStats = false;
    private List<String> inputFiles = new ArrayList<>();

    public static MyOptions parseArgs(String[] args) {
        MyOptions options = new MyOptions();

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-o":
                    if (i + 1 < args.length) {
                        options.outputPath = args[++i];
                    } else {
                        throw new IllegalArgumentException("Option -o requires an argument");
                    }
                    break;
                case "-p":
                    if (i + 1 < args.length) {
                        options.prefix = args[++i];
                    } else {
                        throw new IllegalArgumentException("Option -p requires an argument");
                    }
                    break;
                case "-a":
                    options.append = true;
                    break;
                case "-f":
                    options.fullStats = true;
                    break;
                case "-s":
                    options.fullStats = false;
                    break;
                default:
                    if (!args[i].startsWith("-")) {
                        options.inputFiles.add(args[i]);
                    } else {
                        throw new IllegalArgumentException("Check your options and try again: " + args[i]);
                    }
            }
        }

        if (options.inputFiles.isEmpty()) {
            throw new IllegalArgumentException("No input files");
        }

        return options;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public List<String> getInputFiles() {
        return inputFiles;
    }

    public boolean getFullStats() {
        return fullStats;
    }

    public boolean getAppend() {
        return append;
    }

    public String getPrefix() {
        return prefix;
    }
}