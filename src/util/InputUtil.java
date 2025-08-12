package util;

import java.util.Scanner;

public class InputUtil {
    private static Scanner sc = new Scanner(System.in);

    public static String readLine(String prompt){
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
    public static int readInt(String prompt){
        while(true){
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try { return Integer.parseInt(s); } catch(Exception e){ System.out.println("Invalid integer"); }
        }
    }
    public static double readDouble(String prompt){
        while(true){
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try { return Double.parseDouble(s); } catch(Exception e){ System.out.println("Invalid number"); }
        }
    }
}
