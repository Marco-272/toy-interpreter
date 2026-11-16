package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.statement.*;
import interpreter.model.statement.AssignmentStatement;
import interpreter.model.type.*;
import interpreter.model.value.*;

public class Examples {

    // Ex1: int v; v=2; print(v)
    public static final IStatement EX1 = new CompStatement(
            new VarDeclStatement("v", new IntType()),
            new CompStatement(
                    new AssignmentStatement("v", new ValueExp(new IntValue(2))),
                    new PrintStatement(new VarExp("v"))
            )
    );

    // Ex2: int a; int b; a=2+3*5; b=a+1; print(b)
    public static final IStatement EX2 = new CompStatement(
            new VarDeclStatement("a", new IntType()),
            new CompStatement(
                    new VarDeclStatement("b", new IntType()),
                    new CompStatement(
                            new AssignmentStatement("a", new ArithExp(ArithOp.ADD,
                                    new ValueExp(new IntValue(2)),
                                    new ArithExp(ArithOp.MUL, new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5))))),
                            new CompStatement(
                                    new AssignmentStatement("b", new ArithExp(ArithOp.ADD, new VarExp("a"), new ValueExp(new IntValue(1)))),
                                    new PrintStatement(new VarExp("b"))
                            )
                    )
            )
    );

    // Ex3: bool a; int v; a=true; (if a then v=2 else v=3); print(v)
    public static final IStatement EX3 = new CompStatement(
            new VarDeclStatement("a", new BoolType()),
            new CompStatement(
                    new VarDeclStatement("v", new IntType()),
                    new CompStatement(
                            new AssignmentStatement("a", new ValueExp(new BoolValue(true))),
                            new CompStatement(
                                    new IfStatement(new VarExp("a"),
                                            new AssignmentStatement("v", new ValueExp(new IntValue(2))),
                                            new AssignmentStatement("v", new ValueExp(new IntValue(3)))
                                    ),
                                    new PrintStatement(new VarExp("v"))
                            )
                    )
            )
    );

    public static IStatement fileExample(String fileName) {
        return new CompStatement(new VarDeclStatement("varf", new StringType()),
                new CompStatement(new AssignmentStatement("varf", new ValueExp(new StringValue(fileName))),
                        new CompStatement(new OpenRFileStatement(new VarExp("varf")),
                                new CompStatement(new VarDeclStatement("varc", new IntType()),
                                        new CompStatement(new ReadFileStatement(new VarExp("varf"), "varc"),
                                                new CompStatement(new PrintStatement(new VarExp("varc")),
                                                        new CompStatement(new ReadFileStatement(new VarExp("varf"), "varc"),
                                                                new CompStatement(new PrintStatement(new VarExp("varc")),
                                                                        new CloseRFileStatement(new VarExp("varf"))))))))));
    }

    public static final IStatement EX4 = fileExample("test.in");

    public static final IStatement EX5 = new CompStatement(
            new VarDeclStatement("a", new IntType()),
            new CompStatement(
                    new VarDeclStatement("b", new IntType()),
                    new CompStatement(
                            new AssignmentStatement("a", new ValueExp(new IntValue(5))),
                            new CompStatement(
                                    new AssignmentStatement("b", new ValueExp(new IntValue(7))),
                                    new IfStatement(
                                            new RelationalExp(RelOp.LT, new VarExp("a"), new VarExp("b")),
                                            new PrintStatement(new VarExp("a")),
                                            new PrintStatement(new VarExp("b"))
                                    )
                            )
                    )
            )
    );
}


