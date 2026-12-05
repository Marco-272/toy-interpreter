package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.PrgState;
import interpreter.model.statement.NopStatement;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {
    private IHeap heap;
    @BeforeEach
    void setUp() {
        heap = new MyHeap();
    }

    @Test
    void allocateGeneratesSequentialAddresses()throws ADTException{

        int a1 = heap.allocate(new IntValue(10));
        int a2 = heap.allocate(new IntValue(15));
        int a3 = heap.allocate(new BoolValue(true));

        assertEquals(1,a1);
        assertEquals(2,a2);
        assertEquals(3,a3);
        assertEquals(new IntValue(10),heap.get(a1));
        assertEquals(new IntValue(15),heap.get(a2));
        assertEquals(new BoolValue(true),heap.get(a3));
    }
    @Test
    void getAndUpdateMissingAddressThrows(){
        heap.allocate(new IntValue(10));
        assertThrows(ADTException.class, () -> heap.get(0));
        assertThrows(ADTException.class, () -> heap.get(2));
        assertThrows(ADTException.class, () -> heap.update(0, new IntValue(99)));
        assertThrows(ADTException.class, () -> heap.update(5, new IntValue(99)));
    }

    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        }
        assertEquals(10_000, heap.getContent().size());
    }
}