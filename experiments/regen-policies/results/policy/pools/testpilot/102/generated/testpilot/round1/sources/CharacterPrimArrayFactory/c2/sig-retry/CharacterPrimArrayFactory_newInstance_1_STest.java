package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;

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
        JsonObject stringObj = new JsonObject();
        // The type field is not used by the factory but setting it mirrors a real JsonObject.
        stringObj.type = "char[]";
        stringObj.value = "hello";

        char[] fromString = (char[]) factory.newInstance(char[].class, stringObj, null);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // -------------------------------------------------
        // 2) JSON value is a List of single‑character strings – should become char[]
        // -------------------------------------------------
        JsonObject listObj = new JsonObject();
        listObj.type = "char[]";
        List<String> charList = Arrays.asList("a", "b", "c", "d");
        listObj.value = charList;

        char[] fromList = (char[]) factory.newInstance(char[].class, listObj, null);
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd'}, fromList);
    }
}
