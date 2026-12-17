package interpreter.model.exp;

import interpreter.view.Examples;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.statement.*;
import interpreter.model.statement.AssignmentStatement;
import interpreter.model.type.*;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExpressionTypeCheckTest {
    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    @Test
    void valueExpReturnsItsOwnType() throws MyException {
        assertEquals(new IntType(), new ValueExp(new IntValue(10)).typecheck(emptyEnv()));
        assertEquals(new BoolType(), new ValueExp(new BoolValue(true)).typecheck(emptyEnv()));
        assertEquals(new StringType(), new ValueExp(new StringValue("test")).typecheck(emptyEnv()));
    }

    @Test
    void varExpReturnsDeclaredTypeAndRejectsUndeclared() throws MyException {
        var env = emptyEnv();
        env.put("x", new IntType());
        assertEquals(new IntType(), new VarExp("x").typecheck(env));
        assertThrows(TypeCheckException.class, () -> new VarExp("missing").typecheck(env));
    }

    @Test
    void arithExpRequiresIntOperandsAndReturnsInt() throws MyException {
        IExp valid = new ArithExp(ArithOp.ADD,
                new ValueExp(new IntValue(2)),
                new ValueExp(new IntValue(3)));
        assertEquals(new IntType(), valid.typecheck(emptyEnv()));

        IExp badFirst = new ArithExp(ArithOp.ADD,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(3)));
        IExp badSecond = new ArithExp(ArithOp.SUB,
                new ValueExp(new IntValue(2)),
                new ValueExp(new BoolValue(false)));

        assertThrows(TypeCheckException.class, () -> badFirst.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badSecond.typecheck(emptyEnv()));
    }

    @Test
    void logicExpRequiresBoolOperandsAndReturnsBool() throws MyException {
        IExp valid = new LogicExp(LogicOp.AND,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new BoolValue(false)));
        assertEquals(new BoolType(), valid.typecheck(emptyEnv()));

        IExp badFirst = new LogicExp(LogicOp.AND,
                new ValueExp(new IntValue(1)),
                new ValueExp(new BoolValue(true)));
        IExp badSecond = new LogicExp(LogicOp.OR,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(0)));

        assertThrows(TypeCheckException.class, () -> badFirst.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badSecond.typecheck(emptyEnv()));
    }

    @Test
    void relationalExpRequiresIntOperandsAndReturnsBool() throws MyException {
        IExp valid = new RelationalExp(RelOp.LT,
                new ValueExp(new IntValue(1)),
                new ValueExp(new IntValue(2)));
        assertEquals(new BoolType(), valid.typecheck(emptyEnv()));

        IExp badFirst = new RelationalExp(RelOp.GT,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(2)));
        IExp badSecond = new RelationalExp(RelOp.LT,
                new ValueExp(new IntValue(1)),
                new ValueExp(new StringValue("2")));

        assertThrows(TypeCheckException.class, () -> badFirst.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badSecond.typecheck(emptyEnv()));
    }

    @Test
    void readHeapExpUnwrapsRefTypeAndRejectsNonReference() throws MyException {
        var env = emptyEnv();
        env.put("v", new RefType(new IntType()));
        env.put("a", new RefType(new RefType(new IntType())));
        env.put("x", new IntType());

        assertEquals(new IntType(), new ReadHeapExp(new VarExp("v")).typecheck(env));
        assertEquals(new IntType(), new ReadHeapExp(new ReadHeapExp(new VarExp("a"))).typecheck(env));
        assertThrows(TypeCheckException.class, () -> new ReadHeapExp(new VarExp("x")).typecheck(env));
    }

    @Test
    void allValidExamplesAreAccepted() throws MyException {
        var programs = List.of(
                Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8,
                Examples.EX9, Examples.EX10, Examples.EX11
        );
        for (IStatement program : programs) {
            program.typecheck(emptyEnv());
        }
    }

    @Test
    void illTypedExamplesAreRejected() {
        assertThrows(TypeCheckException.class, () -> Examples.EX12.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> Examples.EX13.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> Examples.EX14.typecheck(emptyEnv()));
    }

    @Test
    void declarationAddsVariableAndSecondDeclarationIsRejected() throws MyException {
        var env = new VarDeclStatement("v", new IntType()).typecheck(emptyEnv());
        assertEquals(new IntType(), env.lookup("v"));

        assertThrows(TypeCheckException.class,
                () -> new VarDeclStatement("v", new BoolType()).typecheck(env));
    }

    @Test
    void assignmentOfWrongTypeIsRejected() {
        IStatement program = new CompStatement(
                new VarDeclStatement("v", new IntType()),
                new AssignmentStatement("v", new ValueExp(new BoolValue(true)))
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void variableDeclaredInIfBranchIsUnknownAfterIf() {
        IStatement program = new CompStatement(
                new VarDeclStatement("c", new BoolType()),
                new CompStatement(
                        new IfStatement(new VarExp("c"),
                                new VarDeclStatement("x", new IntType()),
                                new VarDeclStatement("x", new IntType())),
                        new PrintStatement(new VarExp("x"))
                )
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void variableDeclaredInWhileBodyIsUnknownAfterWhile() {
        IStatement program = new CompStatement(
                new WhileStatement(new ValueExp(new BoolValue(true)),
                        new VarDeclStatement("w", new IntType())),
                new PrintStatement(new VarExp("w"))
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void variableDeclaredInForkIsUnknownAfterFork() {
        IStatement program = new CompStatement(
                new VarDeclStatement("v", new IntType()),
                new CompStatement(
                        new ForkStatement(new VarDeclStatement("w", new IntType())),
                        new PrintStatement(new VarExp("w"))
                )
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void whileWithNonBooleanConditionIsRejected() {
        IStatement program = new CompStatement(
                new VarDeclStatement("v", new IntType()),
                new WhileStatement(new VarExp("v"), new PrintStatement(new VarExp("v")))
        );
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void newAndWriteHeapWithWrongTypeAreRejected() {
        IStatement badNew = new CompStatement(
                new VarDeclStatement("a", new RefType(new IntType())),
                new NewStatement("a", new ValueExp(new BoolValue(true)))
        );
        IStatement badWrite = new CompStatement(
                new VarDeclStatement("a", new RefType(new IntType())),
                new WriteHeapStatement("a", new ValueExp(new BoolValue(true)))
        );
        assertThrows(TypeCheckException.class, () -> badNew.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badWrite.typecheck(emptyEnv()));
    }

    @Test
    void fileStatementsValidateTypes() {
        IStatement badOpen = new OpenRFileStatement(new ValueExp(new IntValue(42)));
        IStatement badClose = new CloseRFileStatement(new ValueExp(new BoolValue(false)));
        IStatement badReadPath = new CompStatement(
                new VarDeclStatement("x", new IntType()),
                new ReadFileStatement(new ValueExp(new IntValue(10)), "x")
        );
        IStatement badReadVar = new CompStatement(
                new VarDeclStatement("s", new StringType()),
                new ReadFileStatement(new ValueExp(new StringValue("test.in")), "s")
        );

        assertThrows(TypeCheckException.class, () -> badOpen.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badClose.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badReadPath.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badReadVar.typecheck(emptyEnv()));
    }
}