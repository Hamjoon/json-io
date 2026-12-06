package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

    /**
     * Helper that creates a JsonObject with the supplied items.
     * The {@code Resolver} argument is not used by {@code CharacterPrimArrayFactory},
     * so we can safely pass {@code null}.
     */
    private JsonObject jsonObjectWithItems(Object[] items) {
        JsonObject jObj = new JsonObject();
        // The JsonObject API exposes {@code setItems}.  When {@code items} is null
        // we leave the internal array untouched so that {@code getItems()} returns {@code null}.
        if (items != null) {
            jObj.setItems(items);
        }
        return jObj;
    }

    @Test
    public void newInstance_returnsNullWhenItemsAreNull() {
        JsonObject jObj = jsonObjectWithItems(null); // items == null
        char[] result = factory.newInstance(char[].class, jObj, null);
        assertNull("Result should be null when JsonObject has no items", result);
    }

    @Test
    public void newInstance_returnsEmptyArrayWhenItemsArrayIsEmpty() {
        JsonObject jObj = jsonObjectWithItems(new Object[0]); // empty items
        char[] result = factory.newInstance(char[].class, jObj, null);
        assertNotNull("Result should not be null for empty items array", result);
        assertEquals("Result length should be 0 for empty items array", 0, result.length);
    }

    @Test
    public void newInstance_convertsSingleStringToCharArray() {
        JsonObject jObj = jsonObjectWithItems(new Object[]{"hello"});
        char[] result = factory.newInstance(char[].class, jObj, null);
        assertArrayEquals("String \"hello\" should be converted to char[] {'h','e','l','l','o'}",
                new char[]{'h', 'e', 'l', 'l', 'o'}, result);
    }

    @Test
    public void newInstance_convertsEmptyStringToEmptyCharArray() {
        JsonObject jObj = jsonObjectWithItems(new Object[]{""});
        char[] result = factory.newInstance(char[].class, jObj, null);
        assertNotNull("Result should not be null for empty string", result);
        assertEquals("Result length should be 0 for empty string", 0, result.length);
    }

    @Test
    public void newInstance_throwsExceptionWhenMoreThanOneItem() {
        JsonObject jObj = jsonObjectWithItems(new Object[]{"a", "b"});
        try {
            factory.newInstance(char[].class, jObj, null);
            fail("Expected JsonIoException because more than one item was supplied");
        } catch (JsonIoException ex) {
            // Verify that the message mentions the expected rule and includes the length (2)
            assertTrue("Exception message should contain the rule description",
                    ex.getMessage().contains("char[] should only have one String"));
            assertTrue("Exception message should contain the offending length",
                    ex.getMessage().contains("found 2"));
        }
    }

    @Test
    public void newInstance_throwsClassCastExceptionWhenItemIsNotString() {
        JsonObject jObj = jsonObjectWithItems(new Object[]{123}); // not a String
        try {
            factory.newInstance(char[].class, jObj, null);
            fail("Expected ClassCastException because the item is not a String");
        } catch (ClassCastException ex) {
            // Expected path – the factory casts the item to String without checking.
        }
    }
}
