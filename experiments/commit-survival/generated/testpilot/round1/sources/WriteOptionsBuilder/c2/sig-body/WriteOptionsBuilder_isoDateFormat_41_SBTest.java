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
 */
public class WriteOptionsBuilder_isoDateFormat_41_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.isoDateFormat();

        // Retrieve the value of the private instance field that stores the format.
        // In json‑io the field is named "dateTimeFormat". If the implementation
        // changes, the reflective lookup will still succeed for a field of type
        // String that is not static and whose name contains "date".
        String actualFormat = (String) getInstanceStringField(builder, "dateTimeFormat");

        // Retrieve the expected constant value from the class (static final field)
        String expectedFormat = (String) getStaticStringField(WriteOptionsBuilder.class, "ISO_DATE_FORMAT");

        // Assert: the builder's format must match the ISO constant
        assertEquals("isoDateFormat() should set the date‑time format to ISO_DATE_FORMAT",
                     expectedFormat, actualFormat);
    }

    /**
     * Returns the value of a non‑static String field from the given object.
     *
     * @param target    the object containing the field
     * @param fieldName the expected field name (may be null – then the first matching field is used)
     * @return the field value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getInstanceStringField(Object target, String fieldName) throws Exception {
        Class<?> cls = target.getClass();
        Field field = null;

        // Try the explicit name first
        if (fieldName != null) {
            try {
                field = cls.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                // fall back to search by type/name pattern
            }
        }

        // If not found, search for the first non‑static String field whose name contains "date"
        if (field == null) {
            for (Field f : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())
                        && f.getType() == String.class
                        && f.getName().toLowerCase().contains("date")) {
                    field = f;
                    break;
                }
            }
        }

        if (field == null) {
            throw new NoSuchFieldException("No suitable instance String field found in " + cls);
        }

        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Returns the value of a static String field from the given class.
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
