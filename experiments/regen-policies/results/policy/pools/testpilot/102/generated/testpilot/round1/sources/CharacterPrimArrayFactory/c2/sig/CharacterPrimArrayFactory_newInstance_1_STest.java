package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – factory under test
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        // -------------------------------------------------
        // 1) JSON value is a String – should become char[]
        // -------------------------------------------------
        JsonObject stringObj = Mockito.mock(JsonObject.class);
        Mockito.when(stringObj.getValue()).thenReturn("hello");

        char[] fromString = (char[]) factory.newInstance(char[].class, stringObj, null);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // -------------------------------------------------
        // 2) JSON value is a List of single‑character strings – should become char[]
        // -------------------------------------------------
        JsonObject listObj = Mockito.mock(JsonObject.class);
        List<String> charList = Arrays.asList("a", "b", "c", "d");
        Mockito.when(listObj.getValue()).thenReturn(charList);

        char[] fromList = (char[]) factory.newInstance(char[].class, listObj, null);
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd'}, fromList);
    }
}
