package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.statement.*;
import interpreter.model.stmt.AssignmentStatement;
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
}


