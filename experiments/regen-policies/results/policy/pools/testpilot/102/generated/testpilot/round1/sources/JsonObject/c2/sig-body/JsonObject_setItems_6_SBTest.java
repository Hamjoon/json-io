package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setItems_6_SBTest {

    @Test
    public void testSetItems() throws Exception {
        // ----- happy path ----------------------------------------------------
        JsonObject jo = new JsonObject();
        String[] expected = new String[] { "alpha", "beta" };

        // invoke setItems with a valid array
        jo.setItems(expected);

        // verify that the internal 'items' field now references the same array
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object actualItems = itemsField.get(jo);
        assertSame("The items field should reference the array passed to setItems()", expected, actualItems);

        // verify that the internal 'hash' field has been cleared (set to null)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull("The hash field should be cleared (null) after setItems()", hashField.get(jo));

        // ----- null argument -------------------------------------------------
        try {
            jo.setItems(null);
            fail("Expected JsonIoException when passing null to setItems()");
        } catch (JsonIoException e) {
            assertEquals("Argument array cannot be null", e.getMessage());
        }
    }
}
