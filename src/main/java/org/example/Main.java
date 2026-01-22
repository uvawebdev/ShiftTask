package org.example;

import java.io.*;

public class Main {
    public static void main(String[] args) {
        MyOptions options = MyOptions.parseArgs(args);
        MyTextFileAnalyzer myTextFileAnalyzer = new MyTextFileAnalyzer(options);

        try {
            myTextFileAnalyzer.writeAndAnalyzeAllTextFiles();
        } catch (IOException e) {
            System.err.println("Exception class: " + e.getClass().getName());
            System.err.println("Message: " + e.getMessage());
        }
    }
}