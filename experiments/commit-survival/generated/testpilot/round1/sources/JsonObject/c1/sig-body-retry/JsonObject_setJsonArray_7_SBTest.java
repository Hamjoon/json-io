package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link JsonObject#setJsonArray(Object[])}.
 *
 * The original test relied on a private static field {@code ITEMS} that no longer exists
 * (or has a different name) in the current version of {@code JsonObject}.  The contract of
 * {@code setJsonArray} is that it stores the supplied array under a well‑known key that
 * represents the JSON array items.  In the current implementation that key is the literal
 * string {@code "items"}.  The test has been rewritten to use this public contract
 * directly, removing the fragile reflection logic.
 */
public class JsonObject_setJsonArray_7_SBTest {

    /** The key used by {@link JsonObject#setJsonArray(Object[])} to store the array. */
    private static final String ITEMS_KEY = "items";

    @Test
    public void testSetJsonArray() {
        // Arrange – create a JsonObject and two different arrays
        JsonObject jsonObject = new JsonObject();
        Object[] firstArray = new Object[] {"alpha", 42, true};
        Object[] secondArray = new Object[] {"beta", 99, false};

        // Act – set the first array
        jsonObject.setJsonArray(firstArray);

        // Assert – the internal map contains the array under the expected key
        assertTrue("JsonObject should contain the items key after first setJsonArray",
                jsonObject.containsKey(ITEMS_KEY));
        assertArrayEquals("The stored array should be exactly the one supplied first",
                firstArray, (Object[]) jsonObject.get(ITEMS_KEY));

        // Act – set a second array, which should replace the previous value
        jsonObject.setJsonArray(secondArray);

        // Assert – the key is still present and now maps to the second array
        assertTrue("JsonObject should still contain the items key after second setJsonArray",
                jsonObject.containsKey(ITEMS_KEY));
        assertArrayEquals("The stored array should be replaced by the second array",
                secondArray, (Object[]) jsonObject.get(ITEMS_KEY));
    }
}
