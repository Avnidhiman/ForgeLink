package com.forgelink.util;

import java.util.Scanner;

/**
 * Console presentation helper providing uniform headers, section dividers, and table formatting.
 * Syllabus: Unit 1A - Static methods; Unit 1B - String Formatting & StringBuilder.
 */
public class ConsoleUI {
    public static final String LINE_DOUBLE = "================================================================================";
    public static final String LINE_SINGLE = "--------------------------------------------------------------------------------";

    public static void printBanner() {
        System.out.println(LINE_DOUBLE);
        System.out.println("   ______ ____  _____   _____ ______ _      _____ _   _ _  __");
        System.out.println("  |  ____/ __ \\|  __ \\ / ____|  ____| |    |_   _| \\ | | |/ /");
        System.out.println("  | |__ | |  | | |__) | |  __| |__  | |      | | |  \\| | ' / ");
        System.out.println("  |  __|| |  | |  _  /| | |_ |  __| | |      | | | . ` |  <  ");
        System.out.println("  | |   | |__| | | \\ \\| |__| | |____| |____ _| |_| |\\  | . \\ ");
        System.out.println("  |_|    \\____/|_|  \\_\\\\_____|______|______|_____|_| \\_|_|\\_\\");
        System.out.println();
        System.out.println("   Industrial Asset, Material Exchange & Market Intelligence System");
        System.out.println(LINE_DOUBLE);
    }

    public static void printSectionHeader(String title) {
        System.out.println();
        System.out.println(LINE_DOUBLE);
        System.out.println("  " + title.toUpperCase());
        System.out.println(LINE_DOUBLE);
    }

    public static void printSubHeader(String title) {
        System.out.println();
        System.out.println(LINE_SINGLE);
        System.out.println("  " + title);
        System.out.println(LINE_SINGLE);
    }

    public static void printSuccess(String message) {
        System.out.println("  [OK] " + message);
    }

    public static void printError(String message) {
        System.out.println("  [ERROR] " + message);
    }

    public static void pause(Scanner scanner) {
        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }
}
