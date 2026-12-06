package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_coerceClass_45_STest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – register a coercion and capture the returned builder
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);

        // Assert – the method should be fluent (return the same instance)
        assertSame("coerceClass should return the same builder instance", builder, returned);

        // Use reflection to obtain the private map that stores the class‑coercion entries
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("coerceClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(builder);

        // Verify the map is not null and contains the expected entry
        assertNotNull("The internal coercion map must not be null", coerceMap);
        assertThat("The coercion map should contain the registered entry",
                coerceMap, Matchers.hasEntry("java.util.ArrayList", java.util.LinkedList.class));
    }
}
