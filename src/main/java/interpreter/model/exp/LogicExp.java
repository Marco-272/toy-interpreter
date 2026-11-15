package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record LogicExp(LogicOp op, IExp left, IExp right) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!(left.eval(symTable,heap) instanceof BoolValue(boolean val1)))
            throw new ExpressionException("first operand is not boolean");

        if (!(right.eval(symTable,heap) instanceof BoolValue(boolean val2)))
            throw new ExpressionException("second operand is not boolean");
        return switch(op) {
            case AND -> new BoolValue(val1 && val2);
            case OR -> new BoolValue(val1 || val2);
        };
    }
    @Override
    public String toString(){
        return "("+ left +" "+op+" "+right +")";
    }
}
