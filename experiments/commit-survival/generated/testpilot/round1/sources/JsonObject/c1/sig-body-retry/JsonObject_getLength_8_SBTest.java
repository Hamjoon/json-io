package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonObject#getLength()}.
 *
 * The original test attempted to stub the private method {@code getLenientSize()},
 * which is not allowed.  Instead we set the private {@code lenientSize} field
 * directly via reflection, which is the value {@code getLength()} uses.
 */
public class JsonObject_getLength_8_SBTest {

    @Test
    public void testGetLength() throws Exception {
        // ----- Successful path: lenientSize is a non‑null Integer -----
        JsonObject successObj = Mockito.mock(JsonObject.class, Mockito.CALLS_REAL_METHODS);
        setPrivateField(successObj, "lenientSize", Integer.valueOf(7));

        assertEquals("getLength() should return the value supplied by lenientSize",
                     7, successObj.getLength());

        // ----- Failure path: lenientSize is null, causing an exception -----
        JsonObject failureObj = Mockito.mock(JsonObject.class, Mockito.CALLS_REAL_METHODS);
        setPrivateField(failureObj, "lenientSize", null);

        // Set the internal line/col fields so the exception message can be verified
        setPrivateField(failureObj, "line", 12);
        setPrivateField(failureObj, "col", 34);

        try {
            failureObj.getLength();
            fail("Expected JsonIoException to be thrown when lenientSize is null");
        } catch (JsonIoException ex) {
            // Verify that the exception message contains the line and column numbers we set
            assertThat(ex.getMessage(), Matchers.containsString("line 12"));
            assertThat(ex.getMessage(), Matchers.containsString("col 34"));
        }
    }

    /**
     * Utility method to set a private field via reflection.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value the value to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = JsonObject.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        // handle primitive int fields specially
        if (f.getType() == int.class && value instanceof Integer) {
            f.setInt(target, (Integer) value);
        } else {
            f.set(target, value);
        }
    }
}
