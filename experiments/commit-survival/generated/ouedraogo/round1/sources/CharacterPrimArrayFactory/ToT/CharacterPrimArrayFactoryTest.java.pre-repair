package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class CharacterPrimArrayFactoryTest {

    private final CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

    /**
     * Helper that creates a JsonObject with the supplied raw JSON‑array contents.
     *
     * @param items the items that will be returned by {@code JsonObject.getJsonArray()}
     * @return a freshly created JsonObject
     */
    private JsonObject jsonObjectWithArray(Object[] items) {
        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(items);
        return jObj;
    }

    @Test
    public void newInstance_returnsNullWhenJsonArrayIsNull() {
        JsonObject jObj = jsonObjectWithArray(null);

        // Resolver is not used by the implementation, so we can safely pass {@code null}
        char[] result = factory.newInstance(char[].class, jObj, null);

        assertNull("Result should be null when JsonObject contains a null array", result);
    }

    @Test
    public void newInstance_returnsEmptyArrayWhenJsonArrayIsEmpty() {
        JsonObject jObj = jsonObjectWithArray(new Object[0]);

        char[] result = factory.newInstance(char[].class, jObj, null);

        assertNotNull("Result should not be null for an empty JSON array", result);
        assertEquals("Resulting char array should have length 0", 0, result.length);
    }

    @Test
    public void newInstance_convertsSingleStringToCharArray() {
        String source = "JUnit4";
        JsonObject jObj = jsonObjectWithArray(new Object[]{source});

        char[] result = factory.newInstance(char[].class, jObj, null);

        assertNotNull("Result should not be null for a single‑string JSON array", result);
        assertEquals("Length of the char array must match the source string length",
                source.length(), result.length);
        assertArrayEquals("Char array must contain exactly the characters of the source string",
                source.toCharArray(), result);
    }

    @Test(expected = JsonIoException.class)
    public void newInstance_throwsExceptionWhenMoreThanOneElement() {
        JsonObject jObj = jsonObjectWithArray(new Object[]{"a", "b"});

        // The call must throw JsonIoException; the test will pass because of the expected attribute.
        factory.newInstance(char[].class, jObj, null);
    }
}
