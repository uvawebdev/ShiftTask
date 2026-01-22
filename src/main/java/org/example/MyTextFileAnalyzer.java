package org.example;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class MyTextFileAnalyzer {
    private final MyOptions opts;
    private final File outputDir;
    private final Map<String, BufferedWriter> writers = new HashMap<>();
    private final MyValueTypeParser parser;
    private final Statistics statistics;

    MyTextFileAnalyzer(MyOptions opts, MyValueTypeParser parser) {
        this.opts = opts;
        this.outputDir = new File(opts.getOutputPath());
        this.parser = parser;
        this.statistics = new Statistics(opts.getFullStats());
    }

    MyTextFileAnalyzer(MyOptions opts) {
        this(opts, new DefaultParser());
    }

    public void writeAndAnalyzeAllTextFiles() throws IOException {
        try {
            if (!outputDir.exists() && !outputDir.mkdirs()) {
                throw new IOException("Failed to create given folder: " + outputDir.getAbsolutePath());
            }
        } catch (SecurityException e) {
            throw new IOException("No permission to create given folder: " + outputDir.getAbsolutePath(), e);
        }

        for (String inputFile : opts.getInputFiles()) {
            try {
                processFile(inputFile);
            } catch (IOException e) {
                System.err.println("Failed to process file: " + inputFile + ". Error: " + e.getMessage());
            }
        }
        statistics.showStatistics();
        closeAllWriters();
    }

    private void processFile(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line);
            }
        }
    }

    private void processLine(String line) throws IOException {
        MyValueType dataType = parser.parse(line);
        String outputFilename = getFilenameForType(dataType);

        if (outputFilename != null) {
            String lineToWrite = line;
            if (dataType == MyValueType.INT || dataType == MyValueType.FLOAT) {
                lineToWrite = line.trim();
            }
            BufferedWriter writer = getOrCreateWriter(outputFilename);
            writer.write(lineToWrite);
            writer.newLine();
            statistics.updateStatistics(dataType, lineToWrite);
        }
    }


    private String getFilenameForType(MyValueType type) {
        return switch (type) {
            case INT -> opts.getPrefix() + "integers.txt";
            case FLOAT -> opts.getPrefix() + "floats.txt";
            case STRING -> opts.getPrefix() + "strings.txt";
            default -> null;
        };
    }

    private BufferedWriter getOrCreateWriter(String filename) throws IOException {
        if (!writers.containsKey(filename)) {
            File outputFile = new File(outputDir, filename);
            BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile, opts.getAppend()));
            writers.put(filename, writer);
        }
        return writers.get(filename);
    }

    private void closeAllWriters() {
        for (Map.Entry<String, BufferedWriter> entry : writers.entrySet()) {
            BufferedWriter writer = entry.getValue();
            if (writer != null) {
                try {
                    writer.flush();
                    writer.close();
                } catch (IOException e) {
                    System.err.println("Error closing writer for file: " +
                            entry.getKey() + ". Error: " + e.getMessage());
                }
            }
        }
        writers.clear();
    }
    private class Statistics {
        private final boolean fullStats;

        private long counterInt = 0;
        private long counterFloat = 0;
        private long counterString = 0;

        private BigInteger minIntValue = null;
        private BigInteger maxIntValue = null;
        private BigInteger sumInt = BigInteger.ZERO;

        private BigDecimal minFloatValue = null;
        private BigDecimal maxFloatValue = null;
        private BigDecimal sumFloat = BigDecimal.ZERO;

        private int minStringLength = Integer.MAX_VALUE;
        private int maxStringLength = Integer.MIN_VALUE;

        Statistics(boolean fullStats) {
            this.fullStats = fullStats;
        }

        private void updateStatistics(MyValueType type, String line) {
            String trimmed = line.trim();
            switch (type) {
                case INT -> {
                    BigInteger value = new BigInteger(trimmed);
                    updateIntStatistics(value);
                }
                case FLOAT -> {
                    BigDecimal value = new BigDecimal(trimmed);
                    updateFloatStatistics(value);
                }
                case STRING -> updateStringStatistics(line);
            }
        }

        void updateIntStatistics(BigInteger value) {
            counterInt++;

            if (fullStats) {
                if (minIntValue == null || value.compareTo(minIntValue) < 0)
                    minIntValue = value;

                if (maxIntValue == null || value.compareTo(maxIntValue) > 0)
                    maxIntValue = value;

                sumInt = sumInt.add(value);
            }
        }

        void updateFloatStatistics(BigDecimal value) {
            counterFloat++;

            if (fullStats) {
                if (minFloatValue == null || value.compareTo(minFloatValue) < 0)
                    minFloatValue = value;

                if (maxFloatValue == null || value.compareTo(maxFloatValue) > 0)
                    maxFloatValue = value;

                sumFloat = sumFloat.add(value);
            }
        }

        void updateStringStatistics(String str) {
            counterString++;

            if (fullStats) {
                int length = str.length();
                if (length < minStringLength) minStringLength = length;
                if (length > maxStringLength) maxStringLength = length;
            }
        }

        void showStatistics() {
            showIntStatistics();
            showFloatStatistics();
            showStringStatistics();
        }

        void showIntStatistics() {
            System.out.println("Statistics concerning INT: ");
            System.out.println("INT data written: " + counterInt);

            if (fullStats && counterInt > 0) {
                System.out.println("minIntValue: " + minIntValue);
                System.out.println("maxIntValue: " + maxIntValue);
                System.out.println("sumInt: " + sumInt);

                BigDecimal average = new BigDecimal(sumInt)
                        .divide(BigDecimal.valueOf(counterInt), 10, RoundingMode.HALF_UP);
                System.out.println("averageInt: " + average);
            }
        }

        void showFloatStatistics() {
            System.out.println("Statistics concerning FLOAT: ");
            System.out.println("FLOAT data written: " + counterFloat);

            if (fullStats && counterFloat > 0) {
                System.out.println("minFloatValue: " + minFloatValue);
                System.out.println("maxFloatValue: " + maxFloatValue);
                System.out.println("sumFloat: " + sumFloat);

                BigDecimal average = sumFloat.divide(BigDecimal.valueOf(counterFloat), 10, RoundingMode.HALF_UP);
                System.out.println("averageFloat: " + average);
            }
        }

        void showStringStatistics() {
            System.out.println("Statistics concerning STRING: ");
            System.out.println("STRING data written: " + counterString);
            if (fullStats) {
                if (counterString > 0) {
                    System.out.println("minStringLength: " + minStringLength);
                    System.out.println("maxStringLength: " + maxStringLength);
                }
            }
        }
    }
}