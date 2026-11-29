package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a builder and enable JSON objects return type
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal returnType field is set to JSON_OBJECTS
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actualReturnType = returnTypeField.get(options);

        // The enum constant we expect
        Object expectedReturnType = ReadOptions.ReturnType.JSON_OBJECTS;

        assertEquals("ReadOptions should have returnType set to JSON_OBJECTS after calling returnAsJsonObjects()",
                expectedReturnType, actualReturnType);
    }
}
