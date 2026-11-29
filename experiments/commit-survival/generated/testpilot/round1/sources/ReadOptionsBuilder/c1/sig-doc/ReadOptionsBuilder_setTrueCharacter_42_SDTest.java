package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_SDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character to a specific value
        Character expected = 'Y';
        ReadOptionsBuilder returned = builder.setTrueCharacter(expected);

        // Assert: the method returns the same builder (fluent API)
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Use reflection to verify the private field was updated
        Field trueCharField = ReadOptionsBuilder.class.getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Object actual = trueCharField.get(builder);

        assertEquals("The true character field should be set to the supplied value",
                     expected, actual);
    }
}
