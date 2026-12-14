package com.fasterxml.jackson.databind.deser.dos;

import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

public class DeepArrayWrappingForDeser3590Test extends BaseMapTest
{
    // 05-Sep-2022, tatu: Before fix, failed with 5000
    private final static int TOO_DEEP_NESTING = 12;

    private final static int NOT_TOO_DEEP_NESTING = 10;

    private final static int VERY_DEEP_NESTING = 9999;

    private final ObjectMapper MAPPER = newObjectMapper()
            .enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS);

    private final static String TOO_DEEP_DOC = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "123");

    public void testArrayWrappingForBoolean() throws Exception
    {
        _testArrayWrappingFor(Boolean.class);
        _testArrayWrappingFor(Boolean.TYPE);
    }

    public void testArrayWrappingForByte() throws Exception
    {
        _testArrayWrappingFor(Byte.class);
        _testArrayWrappingFor(Byte.TYPE);
    }

    public void testArrayWrappingForShort() throws Exception
    {
        _testArrayWrappingFor(Short.class);
        _testArrayWrappingFor(Short.TYPE);
    }

    public void testArrayWrappingForInt() throws Exception
    {
        _testArrayWrappingFor(Integer.class);
        _testArrayWrappingFor(Integer.TYPE);
    }

    public void testArrayWrappingForLong() throws Exception
    {
        _testArrayWrappingFor(Long.class);
        _testArrayWrappingFor(Long.TYPE);
    }

    public void testArrayWrappingForFloat() throws Exception
    {
        _testArrayWrappingFor(Float.class);
        _testArrayWrappingFor(Float.TYPE);
    }

    public void testArrayWrappingForDouble() throws Exception
    {
        _testArrayWrappingFor(Double.class);
        _testArrayWrappingFor(Double.TYPE);
    }

    public void testArrayWrappingForDate() throws Exception
    {
        _testArrayWrappingFor(Date.class);
    }

    public void testArrayWrappingForPoint() throws Exception
    {
        try {
            MAPPER.readValue("[[[[[[{\"x\":[[[[[[[5]]]]]]],\"y\":[[[[[[[[[[[[[3]]]]]]]]]]]]]}]]]]]]", Point.class);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays not allowed");
        }
    }
    public void testArrayWrappingForPointPass() throws Exception
    {
        try {
            MAPPER.readValue("[[[[[[{\"x\":[[[[[[[5]]]]]]],\"y\":[[[[[[[[[3]]]]]]]]]}]]]]]]", Point.class);
        } catch (MismatchedInputException e) {
            fail("Should not throw exception");
        }
    }
    public void testArrayWrappingForAtomicBoolean() throws Exception
    {
        _testArrayWrappingFor(AtomicBoolean.class);
    }

    // Before fix, nesting this deep failed with StackOverflowError
    public void testVeryDeepArrayWrapping() throws Exception
    {
        final String doc = _nestedDoc(VERY_DEEP_NESTING, "[ ", "] ", "123");
        _testArrayWrappingFor(doc, Boolean.class);
        _testArrayWrappingFor(doc, Integer.class);
        _testArrayWrappingFor(doc, Integer.TYPE);
        _testArrayWrappingFor(doc, Long.class);
        _testArrayWrappingFor(doc, Double.class);
        _testArrayWrappingFor(doc, Date.class);
        _testArrayWrappingFor(doc, AtomicBoolean.class);
        _testArrayWrappingFor(doc, boolean[].class);
        _testArrayWrappingFor(doc, int[].class);
        _testArrayWrappingFor(doc, long[].class);
        _testArrayWrappingFor(doc, float[].class);
        _testArrayWrappingFor(doc, double[].class);
    }

    public void testArrayWrappingNotTooDeepPass() throws Exception
    {
        final String doc = _nestedDoc(NOT_TOO_DEEP_NESTING, "[ ", "] ", "123");
        assertEquals(Integer.valueOf(123), MAPPER.readValue(doc, Integer.class));
        assertEquals(Integer.valueOf(123), MAPPER.readValue(doc, Integer.TYPE));
        assertEquals(Long.valueOf(123L), MAPPER.readValue(doc, Long.class));
        assertEquals(123L, MAPPER.readValue(doc, Date.class).getTime());
        assertTrue(MAPPER.readValue(doc, AtomicBoolean.class).get());
        int[] ints = MAPPER.readValue("[" + doc + "]", int[].class);
        assertEquals(1, ints.length);
        assertEquals(123, ints[0]);
        double[] doubles = MAPPER.readValue("[" + doc + "]", double[].class);
        assertEquals(1, doubles.length);
        assertEquals(123.0, doubles[0], 0.0);
    }

    private void _testArrayWrappingFor(Class<?> cls) throws Exception
    {
        _testArrayWrappingFor(TOO_DEEP_DOC, cls);
    }

    private void _testArrayWrappingFor(String doc, Class<?> cls) throws Exception
    {
        try {
            MAPPER.readValue(doc, cls);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays not allowed");
        }
    }

    private static String _nestedDoc(int nesting, String open, String close, String content) {
        StringBuilder sb = new StringBuilder(nesting * (open.length() + close.length()));
        for (int i = 0; i < nesting; ++i) {
            sb.append(open);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        sb.append("\n").append(content).append("\n");
        for (int i = 0; i < nesting; ++i) {
            sb.append(close);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

}