package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.function.Supplier;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 */
public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Helper to read the private 'indent' field via reflection
        Supplier<Integer> getIndent = () -> {
            try {
                Field f = JsonWriter.class.getDeclaredField("indent");
                f.setAccessible(true);
                return f.getInt(writer);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Capture the initial indentation level
        int initialIndent = getIndent.get();

        // Act – increase indentation twice
        writer.tabOut();
        writer.tabOut();

        // Assert – indentation should have increased by 2
        int afterTwoTabOut = getIndent.get();
        assertEquals("Indent should increase by 2 after two tabOut calls",
                initialIndent + 2, afterTwoTabOut);

        // Act – decrease indentation once
        writer.tabIn();

        // Assert – indentation should be one level higher than the original
        int afterFirstTabIn = getIndent.get();
        assertEquals("Indent should decrease by 1 after a single tabIn",
                initialIndent + 1, afterFirstTabIn);

        // Act – decrease indentation a second time
        writer.tabIn();

        // Assert – indentation should be back to the original level
        int afterSecondTabIn = getIndent.get();
        assertEquals("Indent should return to the original level after the second tabIn",
                initialIndent, afterSecondTabIn);
    }
}
