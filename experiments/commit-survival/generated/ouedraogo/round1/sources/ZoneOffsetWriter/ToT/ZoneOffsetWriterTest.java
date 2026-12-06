package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class ZoneOffsetWriterTest {

    private final ZoneOffsetWriter writer = new ZoneOffsetWriter();

    // --------------------------------------------------------------------
    //  Typical use cases
    // --------------------------------------------------------------------
    @Test
    public void extractString_ShouldReturnId_ForPositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(5);
        assertEquals("+05:00", writer.extractString(offset));
    }

    @Test
    public void extractString_ShouldReturnId_ForNegativeOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-3, -30);
        assertEquals("-03:30", writer.extractString(offset));
    }

    @Test
    public void extractString_ShouldReturnId_ForZeroOffset() {
        ZoneOffset offset = ZoneOffset.UTC;
        assertEquals("Z", writer.extractString(offset));
    }

    // --------------------------------------------------------------------
    //  Edge cases – maximum/minimum offsets supported by ZoneOffset
    // --------------------------------------------------------------------
    @Test
    public void extractString_ShouldReturnId_ForMaximumPositiveOffset() {
        // Maximum total seconds = +18:00
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(18 * 3600);
        assertEquals("+18:00", writer.extractString(offset));
    }

    @Test
    public void extractString_ShouldReturnId_ForMaximumNegativeOffset() {
        // Minimum total seconds = -18:00
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(-18 * 3600);
        assertEquals("-18:00", writer.extractString(offset));
    }

    // --------------------------------------------------------------------
    //  Error scenarios – null and wrong type arguments
    // --------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void extractString_ShouldThrow_NullPointerException_WhenArgumentIsNull() {
        writer.extractString(null);
    }

    @Test(expected = ClassCastException.class)
    public void extractString_ShouldThrow_ClassCastException_WhenArgumentIsNotZoneOffset() {
        writer.extractString("Not a ZoneOffset");
    }

    // --------------------------------------------------------------------
    //  Integration test – using the inherited writePrimitiveForm method
    //  (We only verify that it writes the same string as extractString.)
    // --------------------------------------------------------------------
    @Test
    public void writePrimitiveForm_ShouldWriteCorrectString() throws IOException {
        // Arrange
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 15, 30);
        StringWriter out = new StringWriter();
        WriterContext dummyContext = null; // WriterContext is not needed for this simple test

        // Act
        writer.writePrimitiveForm(offset, out, dummyContext);

        // Assert
        // The PrimitiveUtf8StringWriter implementation writes exactly the string returned by extractString.
        assertEquals(writer.extractString(offset), out.toString());
    }
}
