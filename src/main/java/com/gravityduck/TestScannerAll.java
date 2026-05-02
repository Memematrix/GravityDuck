package com.gravityduck;

import java.io.File;
import java.util.Scanner;

public class TestScannerAll {
    public static void main(String[] args) {
        for (int level = 1; level <= 15; level++) {
            String filePath = "GravityDuckJava/Maps/" + level + ".txt";
            try {
                Scanner scanner = new Scanner(new File(filePath));
                for(int i = 0; i < 6; i++) scanner.nextDouble();
                int count = 0;
                for (int i = 2; i < Utils.MAX_Y_NO_PADDING; i++) {
                    for (int j = 2; j < Utils.MAX_X_NO_PADDING; j++) {
                        if (scanner.hasNextInt()) {
                            scanner.nextInt();
                            count++;
                        }
                    }
                }
                if (!scanner.hasNextDouble()) {
                    System.out.println("Level " + level + ": No double found after " + count + " ints.");
                } else {
                    double numButton = scanner.nextDouble();
                    System.out.println("Level " + level + ": numButton = " + numButton);
                }
            } catch (Exception e) {
                System.out.println("Level " + level + ": Exception " + e);
            }
        }
    }
}
