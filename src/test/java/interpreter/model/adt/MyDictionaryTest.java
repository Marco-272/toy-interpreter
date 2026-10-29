package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyDictionaryTest {
    private IDictionary<String,Integer> dictionary;

    @BeforeEach
    void setUp(){
        dictionary = new MyDictionary<>();
    }

    @Test
    void putAndLoopupWorkCorrecty()throws ADTException {
        dictionary.put("a",5);
        assertTrue(dictionary.isDefined("a"));
        assertEquals(5,dictionary.lookup("a"));
    }

    @Test
    void updateChangesExistingValue()throws ADTException{
        dictionary.put("v",10);
        dictionary.update("v",15);
        assertEquals(15,dictionary.lookup("v"));
    }

    @Test
    void lookupOnMissingKeyThrowsException(){
        var exception = assertThrows(ADTException.class,()-> dictionary.lookup("m"));
        assertEquals("Key m is not defined.",exception.getMessage());
    }

    @Test
    void removeRemovesKeyAndThrowsOnMissingKey() throws ADTException {
        IDictionary<String, Integer> dict = new MyDictionary<>();
        dict.put("a", 10);
        assertEquals(1, dict.toMap().size());

        dict.remove("a");
        assertFalse(dict.isDefined("a"));
        assertThrows(ADTException.class, () -> dict.remove("a"));
    }
}