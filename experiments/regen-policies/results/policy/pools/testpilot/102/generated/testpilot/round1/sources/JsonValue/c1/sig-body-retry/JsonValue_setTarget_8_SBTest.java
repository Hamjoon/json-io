package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class JsonValue_setTarget_8_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Create a mock of the abstract JsonValue that calls real methods
        JsonValue jsonValue = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // ---------- Test non‑null target ----------
        String nonNullTarget = "hello world";

        // invoke setTarget
        Object returned = jsonValue.setTarget(nonNullTarget);

        // verify the method returns the same object
        assertSame("setTarget should return the supplied target", nonNullTarget, returned);

        // verify the internal 'target' field was set
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        assertSame("Internal target field should be set", nonNullTarget, targetField.get(jsonValue));

        // verify the internal 'type' field was set to the class of the target
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals("Internal type field should be set to target's class",
                String.class, typeField.get(jsonValue));

        // verify that setType was called exactly once with the correct class
        Mockito.verify(jsonValue, Mockito.times(1)).setType(String.class);

        // ---------- Test null target ----------
        // reset interactions to isolate the null case
        Mockito.reset(jsonValue);

        // invoke setTarget with null
        Object nullReturned = jsonValue.setTarget(null);

        // method should return null
        assertNull("setTarget should return null when supplied null", nullReturned);

        // internal target field should now be null
        assertNull("Internal target field should be null after setting null",
                targetField.get(jsonValue));

        // internal type field should remain unchanged (still String.class from previous call)
        assertEquals("Internal type field should stay unchanged when target is null",
                String.class, typeField.get(jsonValue));

        // setType should NOT be called for a null argument
        Mockito.verify(jsonValue, Mockito.never()).setType(Mockito.any());
    }
}
