package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_skipNullFields_27_SBTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // Create a new builder and enable skipping of null fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.skipNullFields(true);

        // Access the private 'options' field inside the builder
        Object options = getPrivateField(builder, "options");
        assertNotNull("The internal options object should not be null", options);

        // Verify that the flag was set to true
        boolean flagTrue = (boolean) getPrivateField(options, "skipNullFields");
        assertTrue("skipNullFields should be true after calling skipNullFields(true)", flagTrue);

        // Now disable the flag and verify the change
        builder.skipNullFields(false);
        boolean flagFalse = (boolean) getPrivateField(options, "skipNullFields");
        assertFalse("skipNullFields should be false after calling skipNullFields(false)", flagFalse);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
