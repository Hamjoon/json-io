package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Set;

class WriteOptionsBuilder_addIncludedField_Test {

    /**
     * Builder instance used in the tests.
     */
    private WriteOptionsBuilder builder;

    /**
     * Simple class used as the target for included‑field registration.
     */
    private static class SampleClass {

        public int a;

        public String b;
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that extracts the private {@code options} field from the builder
     * and returns it as a {@link WriteOptionsBuilder.DefaultWriteOptions} instance.
     */
    private WriteOptionsBuilder.DefaultWriteOptions getInternalOptions() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("options");
        f.setAccessible(true);
        return (WriteOptionsBuilder.DefaultWriteOptions) f.get(builder);
    }

    @Test
    void addSingleIncludedField_isStored() throws Exception {
        // given
        Class<?> target = SampleClass.class;
        String fieldName = "a";
        // when
        WriteOptionsBuilder returned = builder.addIncludedField(target, fieldName);
        // then
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
        Set<String> included = opts.getIncludedFields(target);
        assertNotNull(included, "Included‑fields set should never be null");
        assertTrue(included.contains(fieldName), "The field name must be present in the included set");
    }

    @Test
    void addMultipleIncludedFields_areAllStored() throws Exception {
        // given
        Class<?> target = SampleClass.class;
        String field1 = "a";
        String field2 = "b";
        // when
        builder.addIncludedField(target, field1).addIncludedField(target, field2);
        // then
        WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
        Set<String> included = opts.getIncludedFields(target);
        assertEquals(2, included.size(), "Both fields should be stored");
        assertTrue(included.contains(field1));
        assertTrue(included.contains(field2));
    }

    @Test
    void addIncludedField_nullFieldName_throwsException() {
        // given
        Class<?> target = SampleClass.class;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> builder.addIncludedField(target, null), "Passing a null field name must result in an IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Group: addIncludedField - null includedFieldName
     * -------------------------------------------------------------- */
    @Test
    void addIncludedField_nullFieldName_throwsIllegalArgumentException() {
        // given
        Class<?> target = SampleClass.class;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addIncludedField(target, null), "Passing a null field name must result in an IllegalArgumentException");
        // Verify that the message mentions the parameter name (as defined in Convention.throwIfNull)
        assertTrue(ex.getMessage().contains("includedFieldName"), "Exception message should contain the name of the null parameter");
    }

    /* --------------------------------------------------------------
     *  Group: addIncludedField - normal single field
     * -------------------------------------------------------------- */
    @Test
    void addIncludedField_normalSingleField_isStored() throws Exception {
        // given
        Class<?> target = SampleClass.class;
        String fieldName = "a";
        // when
        WriteOptionsBuilder returned = builder.addIncludedField(target, fieldName);
        // then
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        WriteOptionsBuilder.DefaultWriteOptions opts = getInternalOptions();
        Set<String> included = opts.getIncludedFields(target);
        assertNotNull(included, "Included‑fields set should never be null");
        assertTrue(included.contains(fieldName), "The field name must be present in the included set");
    }

    /* --------------------------------------------------------------
     *  Group: addIncludedField - null clazz
     * -------------------------------------------------------------- */
    @Test
    void addIncludedField_nullClazz_throwsException() {
        // given
        String fieldName = "anyField";
        // when / then
        // The underlying ClassValueMap does not accept null keys, so a NPE (or IllegalArgumentException) is expected.
        Exception ex = assertThrows(Exception.class, () -> builder.addIncludedField(null, fieldName), "Passing a null class should result in an exception");
        // Accept both NPE and IllegalArgumentException – they both indicate the illegal null key.
        assertTrue(ex instanceof NullPointerException || ex instanceof IllegalArgumentException, "Expected NullPointerException or IllegalArgumentException, but got: " + ex.getClass());
    }
}
