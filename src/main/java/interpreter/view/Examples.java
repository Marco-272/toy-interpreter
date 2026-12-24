package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.statement.*;
import interpreter.model.statement.AssignmentStatement;
import interpreter.model.type.*;
import interpreter.model.value.*;

import java.util.List;

public class Examples {
    public static List<IStatement> all() {
        return List.of(
                EX1, EX2, EX3, EX4, EX5, EX6, EX7,
                EX8, EX9, EX10, EX11, EX12, EX13, EX14
        );
    }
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
    // Ex6: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(v); print(a)
    public static final IStatement EX6 = new CompStatement(
            new VarDeclStatement("v", new RefType(new IntType())),
            new CompStatement(
                    new NewStatement("v", new ValueExp(new IntValue(20))),
                    new CompStatement(
                            new VarDeclStatement("a", new RefType(new RefType(new IntType()))),
                            new CompStatement(
                                    new NewStatement("a", new VarExp("v")),
                                    new CompStatement(
                                            new PrintStatement(new VarExp("v")),
                                            new PrintStatement(new VarExp("a"))
                                    )
                            )
                    )
            )
    );

    // Ex7: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(rH(v)); print(rH(rH(a)) + 5)
    public static final IStatement EX7 = new CompStatement(
            new VarDeclStatement("v", new RefType(new IntType())),
            new CompStatement(
                    new NewStatement("v", new ValueExp(new IntValue(20))),
                    new CompStatement(
                            new VarDeclStatement("a", new RefType(new RefType(new IntType()))),
                            new CompStatement(
                                    new NewStatement("a", new VarExp("v")),
                                    new CompStatement(
                                            new PrintStatement(new ReadHeapExp(new VarExp("v"))),
                                            new PrintStatement(new ArithExp(ArithOp.ADD,
                                                    new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                                                    new ValueExp(new IntValue(5))))
                                    )
                            )
                    )
            )
    );

    // Ex8: Ref int v; new(v, 20); print(rH(v)); wH(v, 30); print(rH(v) + 5)
    public static final IStatement EX8 = new CompStatement(
            new VarDeclStatement("v", new RefType(new IntType())),
            new CompStatement(
                    new NewStatement("v", new ValueExp(new IntValue(20))),
                    new CompStatement(
                            new PrintStatement(new ReadHeapExp(new VarExp("v"))),
                            new CompStatement(
                                    new WriteHeapStatement("v", new ValueExp(new IntValue(30))),
                                    new PrintStatement(new ArithExp(ArithOp.ADD,
                                            new ReadHeapExp(new VarExp("v")),
                                            new ValueExp(new IntValue(5))))
                            )
                    )
            )
    );

    // Ex9: Ref int v; new(v, 20); Ref Ref int a; new(a, v); new(v, 30); print(rH(rH(a)))
    public static final IStatement EX9 = new CompStatement(
            new VarDeclStatement("v", new RefType(new IntType())),
            new CompStatement(
                    new NewStatement("v", new ValueExp(new IntValue(20))),
                    new CompStatement(
                            new VarDeclStatement("a", new RefType(new RefType(new IntType()))),
                            new CompStatement(
                                    new NewStatement("a", new VarExp("v")),
                                    new CompStatement(
                                            new NewStatement("v", new ValueExp(new IntValue(30))),
                                            new PrintStatement(new ReadHeapExp(new ReadHeapExp(new VarExp("a"))))
                                    )
                            )
                    )
            )
    );

    // Ex10: int v; v = 4; (while (v > 0) (print(v); v = v - 1)); print(v)
    public static final IStatement EX10 = new CompStatement(
            new VarDeclStatement("v", new IntType()),
            new CompStatement(
                    new AssignmentStatement("v", new ValueExp(new IntValue(4))),
                    new CompStatement(
                            new WhileStatement(
                                    new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                    new CompStatement(
                                            new PrintStatement(new VarExp("v")),
                                            new AssignmentStatement("v", new ArithExp(ArithOp.SUB,
                                                    new VarExp("v"), new ValueExp(new IntValue(1))))
                                    )
                            ),
                            new PrintStatement(new VarExp("v"))
                    )
            )
    );

    // Ex11: int v; Ref int a; v=10; new(a,22); fork(wH(a,30); v=32; print(v); print(rH(a))); print(v); print(rH(a))
    public static final IStatement EX11 = new CompStatement(
            new VarDeclStatement("v", new IntType()),
            new CompStatement(
                    new VarDeclStatement("a", new RefType(new IntType())),
                    new CompStatement(
                            new AssignmentStatement("v", new ValueExp(new IntValue(10))),
                            new CompStatement(
                                    new NewStatement("a", new ValueExp(new IntValue(22))),
                                    new CompStatement(
                                            new ForkStatement(
                                                    new CompStatement(
                                                            new WriteHeapStatement("a", new ValueExp(new IntValue(30))),
                                                            new CompStatement(
                                                                    new AssignmentStatement("v", new ValueExp(new IntValue(32))),
                                                                    new CompStatement(
                                                                            new PrintStatement(new VarExp("v")),
                                                                            new PrintStatement(new ReadHeapExp(new VarExp("a")))
                                                                    )
                                                            )
                                                    )
                                            ),
                                            new CompStatement(
                                                    new PrintStatement(new VarExp("v")),
                                                    new PrintStatement(new ReadHeapExp(new VarExp("a")))
                                            )
                                    )
                            )
                    )
            )
    );
    // Ex12 (ill-typed): int v; v = true
    public static final IStatement EX12 = new CompStatement(
            new VarDeclStatement("v", new IntType()),
            new AssignmentStatement("v", new ValueExp(new BoolValue(true)))
    );

    // Ex13 (ill-typed scope): bool c; c = true; (if c then int x else int x); print(x)
    public static final IStatement EX13 = new CompStatement(
            new VarDeclStatement("c", new BoolType()),
            new CompStatement(
                    new AssignmentStatement("c", new ValueExp(new BoolValue(true))),
                    new CompStatement(
                            new IfStatement(
                                    new VarExp("c"),
                                    new VarDeclStatement("x", new IntType()),
                                    new VarDeclStatement("x", new IntType())
                            ),
                            new PrintStatement(new VarExp("x"))
                    )
            )
    );

    // Ex14 (ill-typed dead branch)0: int v; if (v < 1) then print(v) else print(true + 1)
    public static final IStatement EX14 = new CompStatement(
            new VarDeclStatement("v", new IntType()),
            new IfStatement(
                    new RelationalExp(RelOp.LT, new VarExp("v"), new ValueExp(new IntValue(1))),
                    new PrintStatement(new VarExp("v")),
                    new PrintStatement(new ArithExp(ArithOp.ADD,
                            new ValueExp(new BoolValue(true)),
                            new ValueExp(new IntValue(1))))
            )
    );

    public static final List<IStatement> ALL = List.of(
            EX1, EX2, EX3, EX4, EX5, EX6, EX7, EX8, EX9, EX10, EX11, EX12, EX13, EX14
    );
    private static IStatement seq(IStatement... stmts) {
        IStatement res = stmts[stmts.length - 1];
        for (int i = stmts.length - 2; i >= 0; i--) {
            res = new CompStatement(stmts[i], res);
        }
        return res;
    }

}


