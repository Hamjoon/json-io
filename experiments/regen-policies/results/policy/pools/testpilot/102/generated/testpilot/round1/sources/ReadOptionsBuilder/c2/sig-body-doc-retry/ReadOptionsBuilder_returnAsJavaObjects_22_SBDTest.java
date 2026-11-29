package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJavaObjects()} correctly sets the
 * {@link ReadOptions.ReturnType} to {@code JAVA_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test and build the options object
        ReadOptions options = builder.returnAsJavaObjects().build();

        // Assert – locate the ReturnType field (its name may vary across versions)
        Field returnTypeField = null;
        for (Field f : ReadOptions.class.getDeclaredFields()) {
            if (f.getType() == ReadOptions.ReturnType.class) {
                returnTypeField = f;
                break;
            }
        }
        assertNotNull("ReadOptions should contain a field of type ReturnType", returnTypeField);
        returnTypeField.setAccessible(true);
        Object actual = returnTypeField.get(options);

        assertEquals("returnAsJavaObjects() should set ReturnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, actual);
    }
}
