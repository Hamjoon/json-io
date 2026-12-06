package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        JsonValue jsonValue = new JsonValue();

        // first invocation – finished = true
        String firstTarget = "first";
        Object returned = jsonValue.setFinishedTarget(firstTarget, true);
        assertSame("Returned object should be the same as the supplied target", firstTarget, returned);

        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        assertSame("Internal target field should be set to the supplied object", firstTarget, targetField.get(jsonValue));

        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        assertEquals("javaType should reflect the class of the supplied object", String.class, javaTypeField.get(jsonValue));

        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);
        assertTrue("isFinished flag should be true after first call", (Boolean) isFinishedField.get(jsonValue));

        // second invocation – finished = false, different target type
        Integer secondTarget = 123;
        returned = jsonValue.setFinishedTarget(secondTarget, false);
        assertSame("Returned object should be the same as the new supplied target", secondTarget, returned);

        assertSame("Internal target field should be updated to the new object", secondTarget, targetField.get(jsonValue));
        assertEquals("javaType should be updated to the new object's class", Integer.class, javaTypeField.get(jsonValue));
        assertFalse("isFinished flag should be false after second call", (Boolean) isFinishedField.get(jsonValue));
    }
}
