package ca.umanitoba.comp3350.cashyy.presentation;

import java.io.IOException;
import java.util.Scanner;

public class CLI {
    public static Scanner console;
    public static String inputLine;
    public static String[] inputTokens;

    public static void run() {
        console = new Scanner(System.in);
        process();
        console.close();
    }

    public static void process() {
        readLine();

        while ((inputLine != null) && (!inputLine.equalsIgnoreCase("exit")) && (!inputLine.equalsIgnoreCase("quit")) && (!inputLine.equalsIgnoreCase("q")) && (!inputLine.equalsIgnoreCase("bye"))) {
            inputTokens = inputLine.split("\\s+");
            parse();
            readLine();
        }
    }

    public static void readLine() {
        System.out.print("> ");
        inputLine = console.nextLine();
    }

    public static void parse() {
        if (inputTokens[0].equalsIgnoreCase("get")) {
            processGet();
        } else {
            System.out.println("Invalid command.");
        }
    }

    public static void processGet() {

    }
}