package pt.ipp.isep.dei.ui.console.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @author Paulo Maio pam@isep.ipp.pt
 * UX & Safety Improvements by the Development Team
 */
public class Utils {

    static public String readLineFromConsole(String prompt) {
        try {
            System.out.print("\n" + prompt);

            InputStreamReader converter = new InputStreamReader(System.in);
            BufferedReader in = new BufferedReader(converter);

            return in.readLine();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String readPasswordFromConsole(String prompt) {
        java.io.Console console = System.console();
        if (console == null) {
            System.out.print(prompt);
            java.util.Scanner sc = new java.util.Scanner(System.in);
            return sc.nextLine();
        } else {
            char[] passwordChars = console.readPassword(prompt);
            return new String(passwordChars);
        }
    }

    static public int readIntegerFromConsole(String prompt) {
        do {
            try {
                String input = readLineFromConsole(prompt);
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid number. Please try again.");
            }
        } while (true);
    }

    static public double readDoubleFromConsole(String prompt) {
        do {
            try {
                String input = readLineFromConsole(prompt);
                return Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid decimal number. Please try again.");
            }
        } while (true);
    }

    static public Date readDateFromConsole(String prompt) {
        do {
            try {
                String strDate = readLineFromConsole(prompt);
                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
                return df.parse(strDate);
            } catch (ParseException ex) {
                System.out.println("[ERROR] Invalid date format. Please use DD-MM-YYYY.");
            }
        } while (true);
    }

    static public boolean confirm(String message) {
        String input;
        do {
            input = Utils.readLineFromConsole("\n" + message + "\n");
        } while (!input.equalsIgnoreCase("s") && !input.equalsIgnoreCase("n") && !input.equalsIgnoreCase("y"));

        return input.equalsIgnoreCase("s") || input.equalsIgnoreCase("y");
    }

    static public Object showAndSelectOne(List list, String header) {
        showList(list, header);
        return selectsObject(list);
    }

    static public int showAndSelectIndex(List list, String header) {
        showList(list, header);
        return selectsIndex(list);
    }

    static public void showList(List list, String header) {
        System.out.println(header);

        int index = 0;
        for (Object o : list) {
            index++;
            System.out.println("  " + index + " - " + o.toString());
        }
        System.out.println("  0 - Cancel");
    }

    static public Object selectsObject(List list) {
        String input;
        int value = -1;
        do {
            input = Utils.readLineFromConsole("Type your option: ");
            try {
                value = Integer.parseInt(input);
                if (value < 0 || value > list.size()) {
                    System.out.println("[ERROR] Invalid option. Please select a valid number from the menu.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid input. Please enter a valid number.");
                value = -1;
            }
        } while (value < 0 || value > list.size());

        if (value == 0) {
            return null;
        } else {
            return list.get(value - 1);
        }
    }

    static public int selectsIndex(List list) {
        String input;
        int value = -1;
        do {
            input = Utils.readLineFromConsole("Type your option: ");
            try {
                value = Integer.parseInt(input);
                if (value < 0 || value > list.size()) {
                    System.out.println("[ERROR] Invalid option. Please select a valid number from the menu.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid input. Please enter a valid number.");
                value = -1;
            }
        } while (value < 0 || value > list.size());

        return value - 1;
    }
}