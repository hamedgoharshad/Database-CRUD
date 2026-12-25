package com.hamed.company;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        String path = args.length > 0 ? args[0] : "company.db";
        try (Connection connection = Database.open(path)) {
            new ConsoleApp(connection, new Scanner(System.in), System.out).run();
        } catch (SQLException e) {
            System.err.println("Cannot use database " + path + ": " + e.getMessage());
            System.exit(1);
        }
    }
}
