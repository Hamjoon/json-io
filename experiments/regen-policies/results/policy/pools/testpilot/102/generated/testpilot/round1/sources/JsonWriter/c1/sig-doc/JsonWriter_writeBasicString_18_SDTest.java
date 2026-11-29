package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;

public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Arrange
        StringWriter writer = new StringWriter();
        String input = "a\"b\\c\n\r\t"; // contains characters that would normally need escaping

        // Act
        JsonWriter.writeBasicString(writer, input);

        // Assert
        // writeBasicString is documented to write the string *as‑is* without any escaping.
        // Therefore the output should be exactly the same as the input.
        assertEquals("The writer should contain the exact input string without any escaping",
                     input, writer.toString());
    }
}
