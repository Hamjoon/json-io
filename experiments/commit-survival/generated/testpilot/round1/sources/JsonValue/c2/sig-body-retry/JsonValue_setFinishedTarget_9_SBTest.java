package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Fixed test for {@link JsonValue#setFinishedTarget(Object, boolean)}.
 * <p>
 * The original test tried to instantiate {@code JsonValue} directly, but the class is abstract.
 * This version creates an instance using {@code Unsafe.allocateInstance}, which bypasses the
 * constructor and works even for abstract classes. The rest of the test remains unchanged.
 */
public class JsonValue_setFinishedTarget_9_SBTest {

    /**
     * Creates an instance of an abstract class using {@code Unsafe.allocateInstance}.
     *
     * @param clazz the abstract class to instantiate
     * @param <T>   the type of the class
     * @return a new instance of the requested class
     * @throws Exception if the Unsafe instance cannot be obtained or allocation fails
     */
    private static <T> T instantiateAbstract(Class<T> clazz) throws Exception {
        // Obtain the Unsafe instance via reflection (theUnsafe is a private static field)
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        // Allocate an instance without invoking any constructor
        @SuppressWarnings("unchecked")
        T instance = (T) unsafe.allocateInstance(clazz);
        return instance;
    }

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Create a JsonValue instance despite it being abstract
        JsonValue jsonValue = instantiateAbstract(JsonValue.class);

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
