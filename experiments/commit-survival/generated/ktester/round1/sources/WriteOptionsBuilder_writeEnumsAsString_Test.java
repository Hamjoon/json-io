package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

class WriteOptionsBuilder_writeEnumsAsString_Test {

    /**
     * Helper to fetch a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Helper to fetch the {@code enumWriter} field from the builder's internal {@code DefaultWriteOptions}.
     */
    private static Object getEnumWriter(WriteOptionsBuilder builder) throws Exception {
        Object options = getPrivateField(builder, "options");
        return getPrivateField(options, "enumWriter");
    }

//     @Test
//     void writeEnumsAsString_setsEnumWriter() {
//         // given
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // when
//         builder.writeEnumsAsString();
//         WriteOptions options = builder.build();
//         // then
//         JsonWriter.JsonClassWriter writer = options.getCustomWriter(TestEnum.class);
//         assertNotNull(writer, "Custom writer for enum should not be null");
//         assertTrue(writer instanceof Writers.EnumsAsStringWriter, "Enum writer should be an instance of Writers.EnumsAsStringWriter");
//     }

    @Test
    void writeEnumsAsString_returnsSameBuilder_instanceCheck() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        WriteOptionsBuilder returned = builder.writeEnumsAsString();
        // then
        assertSame(builder, returned, "writeEnumsAsString() should return the same builder instance for chaining");
    }

    @Test
    void writeEnumsAsString_setsEnumWriter_toEnumsAsStringWriter() throws Exception {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when
        builder.writeEnumsAsString();
        // then
        Object writer = getEnumWriter(builder);
        assertNotNull(writer, "enumWriter should not be null after writeEnumsAsString()");
        assertTrue(writer instanceof Writers.EnumsAsStringWriter, "enumWriter should be an instance of Writers.EnumsAsStringWriter");
    }

    @Test
    void writeEnumsAsString_overwritesPreviousEnumWriter() throws Exception {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first set a different writer via the related API
        builder.writeEnumAsJsonObject(true);
        Object before = getEnumWriter(builder);
        assertNotNull(before, "enumWriter should be set by writeEnumAsJsonObject(true)");
        assertFalse(before instanceof Writers.EnumsAsStringWriter, "Initial writer should NOT be EnumsAsStringWriter");
        // when
        builder.writeEnumsAsString();
        // then
        Object after = getEnumWriter(builder);
        assertNotNull(after, "enumWriter should not be null after writeEnumsAsString()");
        assertTrue(after instanceof Writers.EnumsAsStringWriter, "enumWriter should be replaced with Writers.EnumsAsStringWriter");
    }

    @Test
    void writeEnumsAsString_allowsMethodChaining_withPrettyPrint() {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // when: chain writeEnumsAsString() -> prettyPrint(true)
        WriteOptionsBuilder chained = builder.writeEnumsAsString().prettyPrint(true);
        // then
        assertSame(builder, chained, "Chaining should return the same builder instance");
        // verify prettyPrint flag is set (via public API)
        WriteOptions options = builder.build();
        try {
            WriteOptionsBuilder.DefaultWriteOptions internal = (WriteOptionsBuilder.DefaultWriteOptions) getPrivateField(options, "options");
            assertTrue(internal.isPrettyPrint(), "prettyPrint flag should be true after chaining");
        } catch (Exception e) {
            fail("Reflection failed while checking prettyPrint flag: " + e);
        }
    }

    @Test
    void writeEnumsAsString_multipleCalls_useSameWriterInstance() throws Exception {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first call
        builder.writeEnumsAsString();
        Object first = getEnumWriter(builder);
        // second call
        builder.writeEnumsAsString();
        Object second = getEnumWriter(builder);
        // then
        assertSame(first, second, "Multiple invocations should keep the same Writers.EnumsAsStringWriter instance");
    }

//     @Test
//     void builtWriteOptions_reflectsEnumWriterChange() throws Exception {
//         // given
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // when
//         builder.writeEnumsAsString();
//         WriteOptions options = builder.build();
//         // then: the built WriteOptions should return the same writer for an enum class
//         JsonWriter.JsonClassWriter writer = options.getCustomWriter(TestEnum.class);
//         assertNotNull(writer, "Custom writer retrieved from built WriteOptions must not be null");
//         assertTrue(writer instanceof Writers.EnumsAsStringWriter, "Built WriteOptions should contain Writers.EnumsAsStringWriter for enums");
//     }

    @Test
    void writeEnumsAsString_doesNotAffectOtherOptions() throws Exception {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).shortMetaKeys(true);
        // when
        builder.writeEnumsAsString();
        WriteOptions options = builder.build();
        // then: verify unrelated flags are unchanged
        WriteOptionsBuilder.DefaultWriteOptions internal = (WriteOptionsBuilder.DefaultWriteOptions) getPrivateField(options, "options");
        assertTrue(internal.isPrettyPrint(), "prettyPrint should remain true");
        assertTrue(internal.isShortMetaKeys(), "shortMetaKeys should remain true");
    }

    @Test
    void writeEnumsAsString_onNullBuilder_throwsNullPointerException() {
        // given
        WriteOptionsBuilder builder = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.writeEnumsAsString(), "Calling writeEnumsAsString() on a null reference should throw NPE");
    }

    @Test
    void writeEnumsAsString_whenInternalOptionsNull_throwsNullPointerException() throws Exception {
        // given
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // forcibly nullify the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // when / then
        assertThrows(NullPointerException.class, builder::writeEnumsAsString, "If internal options are null, writeEnumsAsString() should throw NPE");
    }
}