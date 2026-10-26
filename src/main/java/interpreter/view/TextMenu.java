package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.statement.IStatement;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;

import java.util.Scanner;

public class TextMenu {
    public void show() {
        Scanner scanner = new Scanner(System.in);
        boolean done = false;

        while (!done) {
            System.out.println("\n=== TOY LANGUAGE MENU ===");
            System.out.println("1. Run Example 1 (int v; v=2; print(v))");
            System.out.println("2. Run Example 2 (int a; int b; a=2+3*5; b=a+1; print(b))");
            System.out.println("3. Run Example 3 (bool a; int v; a=true; (if a then v=2 else v=3); print(v))");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1" -> runProgram(Examples.EX1);
                case "2" -> runProgram(Examples.EX2);
                case "3" -> runProgram(Examples.EX3);
                case "0" -> {
                    System.out.println("Exiting...");
                    done = true;
                }
                default -> System.out.println("Invalid option! Please try again.");
            }
        }
    }

    private void runProgram(IStatement program) {
        try {
            PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), program);
            IRepository repo = new Repository(state);
            Controller controller = new Controller(repo, true);

            controller.allStep();
            System.out.println("\nProgram executed successfully!");
        } catch (MyException e) {
            // Erorile sunt prinse in view, deci meniul nu va crăpa
            System.out.println("\n[EXECUTION ERROR] " + e.getMessage());
        }
    }
}