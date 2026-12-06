package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SBDTest {

    // Simple hierarchy for testing assignability
    static class Parent {}
    static class Child extends Parent {}

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // Arrange ------------------------------------------------------------
        Writer output = new StringWriter();

        // Spy a concrete JsonWriter instance (JsonWriter is not final)
        JsonWriter writer = Mockito.spy(new JsonWriter() {});

        // Stub the protected writeCustom method to simply return true
        Mockito.doReturn(true)
               .when(writer)
               .writeCustom(Mockito.any(Class.class),
                            Mockito.any(),
                            Mockito.anyBoolean(),
                            Mockito.any(Writer.class));

        // Act & Assert --------------------------------------------------------
        // 1. arrayComponentClass is assignable from o's class → should delegate to writeCustom
        boolean resultAssignable = writer.writeArrayElementIfMatching(Parent.class,
                                                                      new Child(),
                                                                      false,
                                                                      output);
        assertTrue("Expected true when component class is assignable", resultAssignable);
        // Verify that writeCustom was invoked exactly once with the expected arguments
        Mockito.verify(writer, Mockito.times(1))
               .writeCustom(Mockito.eq(Parent.class),
                           Mockito.any(Child.class),
                           Mockito.eq(false),
                           Mockito.eq(output));

        // 2. arrayComponentClass is NOT assignable from o's class → should return false
        boolean resultNotAssignable = writer.writeArrayElementIfMatching(Child.class,
                                                                         new Parent(),
                                                                         false,
                                                                         output);
        assertFalse("Expected false when component class is not assignable", resultNotAssignable);
        // Verify that writeCustom was NOT called a second time
        Mockito.verify(writer, Mockito.times(1))
               .writeCustom(Mockito.any(Class.class),
                           Mockito.any(),
                           Mockito.anyBoolean(),
                           Mockito.any(Writer.class));
    }
}
