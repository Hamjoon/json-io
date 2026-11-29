package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonWriter_traceFields_12_SBTest {

    // Simple POJO used for the test
    public static class TestBean {
        private String refString;
        private Integer nonRefInt;
        private String nullString;

        public TestBean(String refString, Integer nonRefInt, String nullString) {
            this.refString = refString;
            this.nonRefInt = nonRefInt;
            this.nullString = nullString;
        }
    }

    @Test
    public void testTraceFields() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a JsonWriter with a mocked WriteOptions that
        // returns three Accessors for TestBean:
        //   1) returns a non‑null, referenceable String ("hello")
        //   2) returns a non‑null, non‑referenceable Integer (42)
        //   3) returns null
        // -----------------------------------------------------------------
        JsonWriter writer = new JsonWriter();                     // default ctor assumed
        WriteOptions mockOptions = mock(WriteOptions.class);
        // inject the mock into the private field 'writeOptions' of JsonWriter
        java.lang.reflect.Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, mockOptions);

        // Mock Accessors
        Accessor accessorString = mock(Accessor.class);
        Accessor accessorInteger = mock(Accessor.class);
        Accessor accessorNull = mock(Accessor.class);

        // Behaviour of each accessor
        when(accessorString.retrieve(any())).thenReturn("hello");
        when(accessorInteger.retrieve(any())).thenReturn(42);
        when(accessorNull.retrieve(any())).thenReturn(null);

        // WriteOptions must return the collection of accessors for TestBean
        Collection<Accessor> accessors = List.of(accessorString, accessorInteger, accessorNull);
        when(mockOptions.getAccessorsForClass(TestBean.class)).thenReturn(accessors);

        // Define which classes are considered non‑referenceable
        when(mockOptions.isNonReferenceableClass(String.class)).thenReturn(false); // referenceable
        when(mockOptions.isNonReferenceableClass(Integer.class)).thenReturn(true); // non‑referenceable

        // -----------------------------------------------------------------
        // Act – invoke the protected traceFields method via reflection
        // -----------------------------------------------------------------
        Deque<Object> stack = new ArrayDeque<>();
        TestBean bean = new TestBean("hello", 42, null);

        Method traceMethod = JsonWriter.class.getDeclaredMethod(
                "traceFields", Deque.class, Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, stack, bean);

        // -----------------------------------------------------------------
        // Assert – only the referenceable, non‑null object should be added
        // -----------------------------------------------------------------
        assertEquals("Stack should contain exactly one element", 1, stack.size());
        assertEquals("The element on the stack must be the String returned by accessorString",
                "hello", stack.peekFirst());

        // Verify that retrieve was called on each accessor exactly once
        verify(accessorString, times(1)).retrieve(bean);
        verify(accessorInteger, times(1)).retrieve(bean);
        verify(accessorNull, times(1)).retrieve(bean);
    }
}
