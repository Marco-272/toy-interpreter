package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VarExpTest {
    @Test
    void undefinedVariableThrows() {
        IExp varExp = new VarExp("x");
        assertThrows(MyException.class, () -> varExp.eval(new MyDictionary<>(),new MyHeap()));
    }
}