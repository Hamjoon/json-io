package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBUTest {

    @Test
    public void testReturnAsNativeJsonObjects() throws Exception {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable native JSON object return type and build the options
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Assert: the internal returnType field must be JSON_OBJECTS
        ReadOptions.ReturnType actual = getReturnTypeViaReflection(options);
        assertEquals("Return type should be JSON_OBJECTS after calling returnAsNativeJsonObjects()",
                     ReadOptions.ReturnType.JSON_OBJECTS, actual);
    }

    /**
     * Uses reflection to read the private {@code returnType} field from {@link ReadOptions}.
     *
     * @param options the ReadOptions instance
     * @return the value of the {@code returnType} field
     * @throws Exception if reflection fails
     */
    private ReadOptions.ReturnType getReturnTypeViaReflection(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("returnType");
        field.setAccessible(true);
        return (ReadOptions.ReturnType) field.get(options);
    }
}
