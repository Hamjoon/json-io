package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeArrayElementIfMatching_Test {

    private ByteArrayOutputStream baos;

    @Mock
    private WriteOptions mockWriteOptions;

    private JsonWriter writerSpy;

    private Writer dummyOutput;

    /**
     * Simple class hierarchy used in several test cases.
     */
    static class BaseClass {
    }

    static class SubClass extends BaseClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // JsonWriter has a constructor that accepts (OutputStream, WriteOptions)
        JsonWriter realWriter = new JsonWriter(baos, mockWriteOptions);
        writerSpy = spy(realWriter);
        dummyOutput = new StringWriter();
    }

    @Test
    void writeArrayElementIfMatching_matchingClassAndAllowed_returnsTrue() throws Exception {
        when(mockWriteOptions.isNotCustomWrittenClass(String.class)).thenReturn(false);
        doReturn(true).when(writerSpy).writeCustom(eq(String.class), any(Object.class), anyBoolean(), any(Writer.class));
        boolean result = writerSpy.writeArrayElementIfMatching(String.class, "hello", false, dummyOutput);
        assertTrue(result, "Method should return true when conditions are satisfied");
        verify(writerSpy, times(1)).writeCustom(eq(String.class), eq("hello"), eq(false), eq(dummyOutput));
    }

    @Test
    void writeArrayElementIfMatching_nonMatchingClass_returnsFalse() throws Exception {
        boolean result = writerSpy.writeArrayElementIfMatching(Number.class, "not-a-number", false, dummyOutput);
        assertFalse(result, "Method should return false when component class is not assignable");
        verify(writerSpy, never()).writeCustom(any(), any(), anyBoolean(), any());
    }

    @Test
    void writeArrayElementIfMatching_writeOptionsDisallowsCustomWrite_returnsFalse() throws Exception {
        when(mockWriteOptions.isNotCustomWrittenClass(String.class)).thenReturn(true);
        // No stubbing of writeCustom – it must not be called.
        boolean result = writerSpy.writeArrayElementIfMatching(String.class, "test", false, dummyOutput);
        assertFalse(result, "Method should return false when WriteOptions blocks custom writing");
        verify(writerSpy, never()).writeCustom(any(), any(), anyBoolean(), any());
    }

    @Test
    void writeArrayElementIfMatching_writeCustomThrowsIOException_wrappedInJsonIoException() throws Exception {
        when(mockWriteOptions.isNotCustomWrittenClass(String.class)).thenReturn(false);
        doThrow(new java.io.IOException("boom")).when(writerSpy).writeCustom(eq(String.class), any(Object.class), anyBoolean(), any(Writer.class));
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writerSpy.writeArrayElementIfMatching(String.class, "oops", false, dummyOutput));
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object as array element"), "Exception message should indicate the failure point");
        assertTrue(ex.getCause() instanceof IOException, "Cause should be the original IOException");
    }

    @Test
    void assignableAndCustomAllowedWriteCustomTrue() throws Exception {
        // Arrange
        when(mockWriteOptions.isNotCustomWrittenClass(SubClass.class)).thenReturn(false);
        doReturn(true).when(writerSpy).writeCustom(eq(BaseClass.class), any(Object.class), anyBoolean(), any(Writer.class));
        // Act
        boolean result = writerSpy.writeArrayElementIfMatching(BaseClass.class, new SubClass(), false, dummyOutput);
        // Assert
        assertTrue(result, "Method should return true when writeCustom returns true");
        verify(writerSpy, times(1)).writeCustom(eq(BaseClass.class), any(SubClass.class), eq(false), eq(dummyOutput));
    }

    @Test
    void assignableAndCustomAllowedWriteCustomFalse() throws Exception {
        // Arrange
        when(mockWriteOptions.isNotCustomWrittenClass(SubClass.class)).thenReturn(false);
        doReturn(false).when(writerSpy).writeCustom(eq(BaseClass.class), any(Object.class), anyBoolean(), any(Writer.class));
        // Act
        boolean result = writerSpy.writeArrayElementIfMatching(BaseClass.class, new SubClass(), true, dummyOutput);
        // Assert
        assertFalse(result, "Method should propagate false result from writeCustom");
        verify(writerSpy, times(1)).writeCustom(eq(BaseClass.class), any(SubClass.class), eq(true), eq(dummyOutput));
    }

    @Test
    void nonAssignableReturnsFalse() throws Exception {
        // No stubbing needed – method should exit before touching WriteOptions.
        boolean result = writerSpy.writeArrayElementIfMatching(String.class, Integer.valueOf(5), false, dummyOutput);
        assertFalse(result, "Method should return false when class is not assignable");
        verify(writerSpy, never()).writeCustom(any(), any(), anyBoolean(), any());
    }

    @Test
    void notCustomWrittenClassReturnsFalse() throws Exception {
        // Arrange: WriteOptions says this class is NOT custom‑writable.
        when(mockWriteOptions.isNotCustomWrittenClass(SubClass.class)).thenReturn(true);
        // No stubbing of writeCustom – it must not be invoked.
        // Act
        boolean result = writerSpy.writeArrayElementIfMatching(BaseClass.class, new SubClass(), false, dummyOutput);
        // Assert
        assertFalse(result, "Method should return false when WriteOptions disallows custom write");
        verify(writerSpy, never()).writeCustom(any(), any(), anyBoolean(), any());
    }

    @Test
    void writeCustomThrowsIOException_wrappedInJsonIoException() throws Exception {
        // Arrange
        when(mockWriteOptions.isNotCustomWrittenClass(SubClass.class)).thenReturn(false);
        doThrow(new IOException("boom")).when(writerSpy).writeCustom(eq(BaseClass.class), any(Object.class), anyBoolean(), any(Writer.class));
        // Act & Assert
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writerSpy.writeArrayElementIfMatching(BaseClass.class, new SubClass(), true, dummyOutput));
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object as array element"), "Exception message should indicate the failure point");
        assertTrue(ex.getCause() instanceof IOException, "Cause should be the original IOException");
    }

    @Test
    void nullArrayComponentClassThrowsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writerSpy.writeArrayElementIfMatching(null, new Object(), false, dummyOutput));
    }

    @Test
    void nullObjectParameterThrowsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writerSpy.writeArrayElementIfMatching(Object.class, null, true, dummyOutput));
    }

    @Test
    void nullWriteOptionsThrowsNPE() throws Exception {
        // Use reflection to set the private final field to null.
        Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writerSpy, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writerSpy.writeArrayElementIfMatching(String.class, "test", false, dummyOutput));
    }

    @Test
    void nullOutputParameterThrowsNPEInsideWriteCustom() throws Exception {
        // Arrange: allow the call to reach writeCustom.
        when(mockWriteOptions.isNotCustomWrittenClass(SubClass.class)).thenReturn(false);
        // Stub writeCustom to actually use the Writer, which will be null.
        doAnswer(invocation -> {
            Writer out = invocation.getArgument(3);
            // This line will throw NPE because out is null.
            out.write("should fail");
            return true;
        }).when(writerSpy).writeCustom(eq(BaseClass.class), any(Object.class), anyBoolean(), any());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writerSpy.writeArrayElementIfMatching(BaseClass.class, new SubClass(), false, null));
    }
}
