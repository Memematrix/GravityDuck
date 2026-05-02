package com.gravityduck;

import java.io.File;
import java.util.Scanner;

public class TestScanner {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(new File("GravityDuckJava/Maps/2.txt"));
        double s_x = scanner.nextDouble();
        double s_y = scanner.nextDouble();
        double s_gra = scanner.nextDouble();
        double destX = scanner.nextDouble();
        double destY = scanner.nextDouble();
        double destGra = scanner.nextDouble();
        
        System.out.println("destGra: " + destGra);
        int count = 0;
        for (int i = 2; i < Utils.MAX_Y_NO_PADDING; i++) {
            for (int j = 2; j < Utils.MAX_X_NO_PADDING; j++) {
                if (scanner.hasNextInt()) {
                    scanner.nextInt();
                    count++;
                } else {
                    System.out.println("Ran out of ints at count " + count + ". Next token: " + (scanner.hasNext() ? scanner.next() : "EOF"));
                }
            }
        }
        System.out.println("Read " + count + " ints");
        if (scanner.hasNextDouble()) {
            double numButton = scanner.nextDouble();
            System.out.println("numButton: " + numButton);
        } else {
            System.out.println("No numButton left! Has next: " + scanner.hasNext());
        }
    }
}
