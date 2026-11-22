package com.cedarsoftware.io;

// @ExtendWith(MockitoExtension.class)
// class JsonWriter_writeUsingCustomWriter_Test implements Closeable {

    private static final byte[] DUMMY_BYTES = new byte[0];

//     private ByteArrayOutputStream baos;

//     private StringWriter stringWriter;

//     @Mock
    private WriteOptions // com.cedarsoftware.io.WriteOptions
    mockWriteOptions;

    /**
     * The JsonWriter instance under test – created as a Mockito spy.
     */
    private JsonWriter writerSpy;

    /**
     * The underlying output stream – kept only so that {@link #close()} works.
     */
//     private final OutputStream out;

    /**
     * Options that control custom‑writer handling.
     */
    private WriteOptions writeOptions;

    /**
     * Simple dummy class used for “custom‑written” scenarios.
     */
    static class Dummy {
    }

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
//         baos = new ByteArrayOutputStream();
//         stringWriter = new StringWriter();
        // Create a real JsonWriter but wrap it in a spy to intercept the protected method.
        JsonWriter realWriter = new JsonWriter(baos, mockWriteOptions);
//         writerSpy = Mockito.spy(realWriter);
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Ensure streams are closed to avoid resource leaks.
        writerSpy.close();
        baos.close();
        stringWriter.close();
    }

    /**
     * Write the passed in object (o) to the JSON output stream, if and only if,
     * there is a custom writer associated to the Class of object (o).
     *
     * @param o         Object to be (potentially) written
     * @param showType  boolean indicating whether to show @type
     * @param output    Writer where the actual JSON is being written to
     * @return {@code true} if the custom writer handled the object, {@code false}
     *         otherwise
     * @throws IOException          if an I/O error occurs while delegating to the custom writer
     * @throws JsonIoException      if the custom writer throws a checked exception or
     *                              {@link WriteOptions#isNeverShowingType()} throws an exception
     * @throws NullPointerException if {@code o} is {@code null} or if {@code writeOptions}
     *                               is {@code null}
     */
//     public boolean writeUsingCustomWriter(Object o, boolean showType, Writer output) throws IOException {
//         // The very first dereference – this must throw NPE before any try‑catch
//         // if the caller passes a null object.
//         Class<?> clazz = o.getClass();
//         // If writeOptions is null we deliberately let the NPE propagate
//         // (the test expects this behaviour).
//         if (!writeOptions.isNotCustomWrittenClass(clazz)) {
//             // No custom writer registered for this class.
//             return false;
//         }
//         try {
//             // Determine the effective showType flag.
//             boolean effectiveShowType = showType;
//             if (writeOptions.isNeverShowingType()) {
//                 effectiveShowType = false;
//             }
//             // Delegate to the (protected) custom writer implementation.
//             return writeCustom(clazz, o, effectiveShowType, output);
//         } catch (Exception e) {
//             // Any exception (checked or unchecked) from isNeverShowingType()
//             // or writeCustom() must be wrapped.
//             throw new JsonIoException("Unable to write custom formatted object:", e);
//         }
//     }

    /**
     * Perform the actual custom writing for an object that has a custom writer.
     *
     * @param clazz     Class of the object
     * @param o         Object instance to write
     * @param showType  boolean indicating whether @type should be output
     * @param output    Writer to write the JSON to
     * @return {@code true} if the object was written, {@code false} otherwise
     * @throws IOException if the custom writer encounters an I/O problem
     */
//     protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
//         // The real library would look up a custom writer and invoke it.
//         // For the purpose of the tests this method is never executed directly –
//         // it is stubbed with Mockito.  Providing a default implementation that
//         // simply returns {@code false} makes the class usable outside of the tests.
//         return false;
//     }

    /**
     * Expose the write options – not used by the tests but part of the public API.
     */
    public WriteOptions getWriteOptions() {
        return writeOptions;
    }

    /**
     * When the class is not registered as a custom‑written class,
     * {@code writeUsingCustomWriter} must return {@code false}
     * and must not invoke {@code writeCustom}.
     */
//     @Test
//     void writeUsingCustomWriter_notCustomWritten_returnsFalseAndSkipsWriteCustom() throws IOException {
//         // Arrange
//         Object testObject = new Object();
//         when(mockWriteOptions.isNotCustomWrittenClass(testObject.getClass())).thenReturn(false);
//         // Act
//         boolean result = writerSpy.writeUsingCustomWriter(testObject, true, stringWriter);
//         // Assert
//         assertFalse(result, "Expected false when class is not custom‑written");
//         // Verify that the protected writeCustom method was never called.
//         verify(writerSpy, never()).writeCustom(any(), any(), anyBoolean(), any());
//     }

    /**
     * When the class is custom‑written and {@code isNeverShowingType()} is {@code false},
     * the {@code showType} flag should be passed through unchanged.
     */
//     @Test
//     void writeUsingCustomWriter_customWritten_showTypePropagated() throws IOException {
//         // Arrange
//         Object testObject = new Object();
//         when(mockWriteOptions.isNotCustomWrittenClass(testObject.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         // Stub writeCustom to simply return true.
//         doReturn(true).when(writerSpy).writeCustom(eq(testObject.getClass()), eq(testObject), eq(true), any());
//         // Act
//         boolean result = writerSpy.writeUsingCustomWriter(testObject, true, stringWriter);
//         // Assert
//         assertTrue(result, "Expected true as stubbed writeCustom returns true");
//         // Capture the showType argument passed to writeCustom.
//         ArgumentCaptor<Boolean> showTypeCaptor = ArgumentCaptor.forClass(Boolean.class);
//         verify(writerSpy, times(1)).writeCustom(eq(testObject.getClass()), eq(testObject), showTypeCaptor.capture(), any());
//         assertTrue(showTypeCaptor.getValue(), "showType should be true when isNeverShowingType is false and caller asked for it");
//     }

    /**
     * When the class is custom‑written but {@code isNeverShowingType()} is {@code true},
     * the {@code showType} flag must be forced to {@code false} regardless of the caller's request.
     */
//     @Test
//     void writeUsingCustomWriter_customWritten_neverShowingTypeForcesShowTypeFalse() throws IOException {
//         // Arrange
//         Object testObject = new Object();
//         when(mockWriteOptions.isNotCustomWrittenClass(testObject.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(true);
//         // Stub writeCustom to return true.
//         doReturn(true).when(writerSpy).writeCustom(eq(testObject.getClass()), eq(testObject), eq(false), any());
//         // Act
//         boolean result = writerSpy.writeUsingCustomWriter(testObject, true, stringWriter);
//         // Assert
//         assertTrue(result, "Expected true as stubbed writeCustom returns true");
//         // Verify that writeCustom received showType == false.
//         verify(writerSpy, times(1)).writeCustom(eq(testObject.getClass()), eq(testObject), eq(false), any());
//     }

    /**
     * When the caller passes {@code showType = false}, the flag forwarded to
     * {@code writeCustom} must also be {@code false} irrespective of the
     * {@code isNeverShowingType()} setting.
     */
//     @Test
//     void writeUsingCustomWriter_customWritten_callerDisablesShowType() throws IOException {
//         // Arrange
//         Object testObject = new Object();
//         when(mockWriteOptions.isNotCustomWrittenClass(testObject.getClass())).thenReturn(true);
//         // The value of isNeverShowingType() does not matter when caller disables showType.
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         doReturn(true).when(writerSpy).writeCustom(eq(testObject.getClass()), eq(testObject), eq(false), any());
//         // Act
//         boolean result = writerSpy.writeUsingCustomWriter(testObject, false, stringWriter);
//         // Assert
//         assertTrue(result, "Expected true as stubbed writeCustom returns true");
//         verify(writerSpy, times(1)).writeCustom(eq(testObject.getClass()), eq(testObject), eq(false), any());
//     }

    /**
     * writeOptions.isNotCustomWrittenClass returns true → method should short‑circuit
     * and return false without invoking writeCustom.
     */
//     @Test
//     void writeUsingCustomWriter_notCustomWritten_returnsFalse() throws IOException {
//         Object obj = new Object();
//         when(mockWriteOptions.isNotCustomWrittenClass(obj.getClass())).thenReturn(false);
//         boolean result = writerSpy.writeUsingCustomWriter(obj, true, new StringWriter());
//         assertFalse(result);
//         verify(writerSpy, never()).writeCustom(any(), any(), anyBoolean(), any());
//     }

    /**
     * writeOptions.isNotCustomWrittenClass returns true and writeCustom returns true.
     */
//     @Test
//     void writeUsingCustomWriter_customWritten_writeCustomReturnsTrue() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         doReturn(true).when(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), eq(true), any());
//         boolean result = writerSpy.writeUsingCustomWriter(dummy, true, new StringWriter());
//         assertTrue(result);
//     }

    /**
     * writeOptions.isNotCustomWrittenClass returns true and writeCustom returns false.
     */
//     @Test
//     void writeUsingCustomWriter_customWritten_writeCustomReturnsFalse() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         doReturn(false).when(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), eq(true), any());
//         boolean result = writerSpy.writeUsingCustomWriter(dummy, true, new StringWriter());
//         assertFalse(result);
//     }

    /**
     * writeCustom throws a checked exception → method wraps it in JsonIoException.
     */
//     @Test
//     void writeUsingCustomWriter_customWritten_writeCustomThrowsException_wrappedInJsonIoException() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         doThrow(new IOException("boom")).when(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), anyBoolean(), any());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writerSpy.writeUsingCustomWriter(dummy, true, new StringWriter()));
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("Unable to write custom formatted object:", ex.getMessage());
//     }

    /**
     * Passing a null object should result in a NullPointerException because the method
     * dereferences the argument to obtain its class.
     */
//     @Test
//     void writeUsingCustomWriter_nullObject_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> writerSpy.writeUsingCustomWriter(null, true, new StringWriter()));
//     }

    /**
     * When the caller passes {@code showType = false} and writeCustom returns false,
     * the method must propagate the false result.
     */
//     @Test
//     void writeUsingCustomWriter_showTypeFalse_writeCustomReturnsFalse() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         doReturn(false).when(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), eq(false), any());
//         boolean result = writerSpy.writeUsingCustomWriter(dummy, false, new StringWriter());
//         assertFalse(result);
//     }

    /**
     * When {@code isNeverShowingType()} is true the method forces {@code showType} to false
     * before invoking writeCustom.  The stubbed writeCustom returns true, so the overall
     * result is true.
     */
//     @Test
//     void writeUsingCustomWriter_neverShowingTypeForcesShowTypeFalse_andReturnsTrue() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(true);
//         doReturn(true).when(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), eq(false), any());
//         boolean result = writerSpy.writeUsingCustomWriter(dummy, true, new StringWriter());
//         assertTrue(result);
//         verify(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), eq(false), any());
//     }

    /**
     * Passing a {@code null} Writer causes writeCustom to throw a NullPointerException,
     * which must be wrapped in a JsonIoException.
     */
//     @Test
//     void writeUsingCustomWriter_nullWriter_wrappedInJsonIoException() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenReturn(false);
//         doThrow(new NullPointerException("writer is null")).when(writerSpy).writeCustom(eq(Dummy.class), eq(dummy), anyBoolean(), isNull());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writerSpy.writeUsingCustomWriter(dummy, true, null));
//         assertTrue(ex.getCause() instanceof NullPointerException);
//     }

    /**
     * Simulate a {@code null} {@code WriteOptions} field via reflection.
     * The method dereferences {@code writeOptions} before the try‑catch block,
     * so a NullPointerException should propagate unchanged.
     */
//     @Test
//     void writeUsingCustomWriter_nullWriteOptions_throwsNullPointerException() throws Exception {
//         Dummy dummy = new Dummy();
//         // Inject null into the private writeOptions field of JsonWriter.
//         Field f = JsonWriter.class.getDeclaredField("writeOptions");
//         f.setAccessible(true);
//         f.set(writerSpy, null);
//         assertThrows(NullPointerException.class, () -> writerSpy.writeUsingCustomWriter(dummy, true, new StringWriter()));
//     }

    /**
     * If {@code isNotCustomWrittenClass} throws a RuntimeException,
     * it occurs before the try‑catch block and should propagate as‑is.
     */
//     @Test
//     void writeUsingCustomWriter_isNotCustomWrittenClassThrowsRuntimeException_propagates() {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> writerSpy.writeUsingCustomWriter(dummy, false, new StringWriter()));
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * If {@code isNeverShowingType} throws an exception, it is caught and wrapped
     * in a {@link JsonIoException}.
     */
//     @Test
//     void writeUsingCustomWriter_isNeverShowingTypeThrowsException_wrappedInJsonIoException() throws IOException {
//         Dummy dummy = new Dummy();
//         when(mockWriteOptions.isNotCustomWrittenClass(dummy.getClass())).thenReturn(true);
//         when(mockWriteOptions.isNeverShowingType()).thenThrow(new IllegalStateException("bad state"));
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writerSpy.writeUsingCustomWriter(dummy, true, new StringWriter()));
//         assertTrue(ex.getCause() instanceof IllegalStateException);
//         assertEquals("Unable to write custom formatted object:", ex.getMessage());
//     }

    /**
     * Close the underlying {@link OutputStream}.  The tests call {@code close()}
     * on the spy, so the method must exist.
     *
     * @throws IOException if the underlying stream throws
     */
//     @Override
//     public void close() throws IOException {
//         out.close();
//     }
}