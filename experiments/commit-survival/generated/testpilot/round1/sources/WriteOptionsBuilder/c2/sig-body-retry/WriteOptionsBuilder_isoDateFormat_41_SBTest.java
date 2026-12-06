package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the {@code isoDateFormat()} method of {@link WriteOptionsBuilder}.
 * The method should set the internal date‑time format to the constant
 * {@code ISO_DATE_FORMAT}.
 *
 * The original test failed because the field that stores the format is
 * declared in a superclass of {@code WriteOptionsBuilder}.  The helper
 * method {@code getInstanceStringField} now walks the class hierarchy
 * looking for a non‑static {@code String} field whose name contains the word
 * “date”.  This makes the test robust against the exact field name or the
 * class in which it is declared.
 */
public class WriteOptionsBuilder_isoDateFormat_41_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.isoDateFormat();

        // Retrieve the value of the private instance field that stores the format.
        // The field is named something like "dateFormat" or "dateTimeFormat"
        // and may be declared in a superclass.
        String actualFormat = (String) getInstanceStringField(builder, null);

        // Retrieve the expected constant value from the class (static final field)
        String expectedFormat = (String) getStaticStringField(WriteOptionsBuilder.class, "ISO_DATE_FORMAT");

        // Assert: the builder's format must match the ISO constant
        assertEquals("isoDateFormat() should set the date‑time format to ISO_DATE_FORMAT",
                     expectedFormat, actualFormat);
    }

    /**
     * Returns the value of a non‑static {@code String} field from the given object.
     * If {@code fieldName} is {@code null} the method searches the class hierarchy
     * for the first non‑static {@code String} field whose name (case‑insensitive)
     * contains the word “date”.
     *
     * @param target    the object containing the field
     * @param fieldName the exact field name, or {@code null} to search by pattern
     * @return the field value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getInstanceStringField(Object target, String fieldName) throws Exception {
        Class<?> cls = target.getClass();
        Field field = null;

        // 1. Try the explicit name first (if supplied)
        if (fieldName != null) {
            try {
                field = cls.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                // fall back to pattern search
            }
        }

        // 2. Walk the class hierarchy looking for a matching field
        while (field == null && cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())
                        && f.getType() == String.class
                        && (fieldName != null ? f.getName().equals(fieldName)
                                              : f.getName().toLowerCase().contains("date"))) {
                    field = f;
                    break;
                }
            }
            cls = cls.getSuperclass();
        }

        if (field == null) {
            throw new NoSuchFieldException("No suitable instance String field found in the class hierarchy of "
                                            + target.getClass());
        }

        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Returns the value of a static {@code String} field from the given class.
     *
     * @param cls       the class containing the static field
     * @param fieldName the exact name of the static field
     * @return the field value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getStaticStringField(Class<?> cls, String fieldName) throws Exception {
        Field field = cls.getDeclaredField(fieldName);
        if (!Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) {
            throw new IllegalArgumentException("Field " + fieldName + " is not a static String");
        }
        field.setAccessible(true);
        return field.get(null);
    }
}
