package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class ReadOptionsBuilder_setFalseCharacter_43_STest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange: create a builder and a test character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character testChar = 'N';

        // Act: set the false character and verify the builder is returned for chaining
        ReadOptionsBuilder returnedBuilder = builder.setFalseCharacter(testChar);
        assertSame("setFalseCharacter should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions instance via reflection (avoids a direct dependency on the concrete class)
        Method buildMethod = builder.getClass().getMethod("build");
        Object readOptions = buildMethod.invoke(builder);
        assertNotNull("The built ReadOptions object must not be null", readOptions);

        // Use the public getter to obtain the stored false character.
        // In json‑io the getter is named getFalseChar().
        Method getFalseCharMethod = readOptions.getClass().getMethod("getFalseChar");
        Object actualChar = getFalseCharMethod.invoke(readOptions);

        // Assert: the stored character matches the one we set
        assertEquals("The false character should be stored correctly in ReadOptions",
                     testChar, actualChar);
    }
}
