package org.j4work.collections.reports.cost;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the few facts the cost counts need from the bytes of one class file, as the Java Virtual Machine
 * Specification lays the file out: the constant pool (skipped by the size of each entry, keeping only the UTF-8 text),
 * the class access flags, the name of this class, the methods (access flags, name, whether a {@code Synthetic}
 * attribute is present) and the class attributes (only to find {@code Synthetic}). Fields, interfaces, code and every
 * other attribute are skipped by their lengths. A file that is cut short, or whose constant pool or names do not make
 * sense, is refused with the source, the byte offset and what was expected.
 */
public final class ClassFileReader {

    private static final int MAGIC = 0xCAFEBABE;
    private static final int ACCESS_SYNTHETIC = 0x1000;
    private static final String SYNTHETIC_ATTRIBUTE = "Synthetic";

    private static final int TAG_UTF8 = 1;
    private static final int TAG_INTEGER = 3;
    private static final int TAG_FLOAT = 4;
    private static final int TAG_LONG = 5;
    private static final int TAG_DOUBLE = 6;
    private static final int TAG_CLASS = 7;
    private static final int TAG_STRING = 8;
    private static final int TAG_FIELD_REFERENCE = 9;
    private static final int TAG_METHOD_REFERENCE = 10;
    private static final int TAG_INTERFACE_METHOD_REFERENCE = 11;
    private static final int TAG_NAME_AND_TYPE = 12;
    private static final int TAG_METHOD_HANDLE = 15;
    private static final int TAG_METHOD_TYPE = 16;
    private static final int TAG_DYNAMIC = 17;
    private static final int TAG_INVOKE_DYNAMIC = 18;
    private static final int TAG_MODULE = 19;
    private static final int TAG_PACKAGE = 20;

    private static final int SIZE_TWO_BYTES = 2;
    private static final int SIZE_THREE_BYTES = 3;
    private static final int SIZE_FOUR_BYTES = 4;
    private static final int SIZE_EIGHT_BYTES = 8;
    // The access flags, the name index and the descriptor index of a field, two bytes each.
    private static final int MEMBER_HEADER_SIZE = 6;

    private final String source;
    private final ByteBuffer buffer;
    private String[] utf8Texts = new String[0];

    private ClassFileReader(String source, byte[] bytes) {
        this.source = source;
        this.buffer = ByteBuffer.wrap(bytes);
    }

    /**
     * Reads one class file.
     *
     * @param source a name for the bytes (the file path), used in the message of a refusal
     * @param bytes  the content of the class file
     * @return the facts of the class
     * @throws IllegalArgumentException if the bytes are not a class file this reader understands
     */
    public static ClassFacts read(String source, byte[] bytes) {
        final ClassFileReader reader = new ClassFileReader(source, bytes);
        try {
            return reader.readClass();
        } catch (BufferUnderflowException exception) {
            throw reader.refuse("more bytes", "the file ended");
        }
    }

    private ClassFacts readClass() {
        final int magic = buffer.getInt();
        if (magic != MAGIC) {
            throw refuse("the magic number CAFEBABE", Integer.toHexString(magic));
        }
        skip(SIZE_FOUR_BYTES);
        final int[] classNames = readConstantPool();
        final int accessFlags = readUnsignedShort();
        final String internalName = textOfClass(classNames, readUnsignedShort());
        skip(SIZE_TWO_BYTES);
        skipInterfaces();
        skipMembers();
        final List<MethodFacts> methods = readMethods();
        final boolean syntheticAttribute = readAttributesHaveSynthetic();
        final boolean synthetic = (accessFlags & ACCESS_SYNTHETIC) != 0 || syntheticAttribute;
        return new ClassFacts(internalName, accessFlags, synthetic, methods);
    }

    private int[] readConstantPool() {
        final int count = readUnsignedShort();
        utf8Texts = new String[count];
        final int[] classNames = new int[count];
        int index = 1;
        while (index < count) {
            final int tag = Byte.toUnsignedInt(buffer.get());
            if (tag == TAG_UTF8) {
                utf8Texts[index] = readUtf8();
            } else if (tag == TAG_CLASS) {
                classNames[index] = readUnsignedShort();
            } else {
                skip(entryBodySize(tag));
            }
            index += tag == TAG_LONG || tag == TAG_DOUBLE ? 2 : 1;
        }
        return classNames;
    }

    private int entryBodySize(int tag) {
        return switch (tag) {
            case TAG_STRING, TAG_METHOD_TYPE, TAG_MODULE, TAG_PACKAGE -> SIZE_TWO_BYTES;
            case TAG_METHOD_HANDLE -> SIZE_THREE_BYTES;
            case TAG_INTEGER, TAG_FLOAT, TAG_FIELD_REFERENCE, TAG_METHOD_REFERENCE, TAG_INTERFACE_METHOD_REFERENCE,
                    TAG_NAME_AND_TYPE, TAG_DYNAMIC, TAG_INVOKE_DYNAMIC -> SIZE_FOUR_BYTES;
            case TAG_LONG, TAG_DOUBLE -> SIZE_EIGHT_BYTES;
            default -> throw refuse("a constant pool tag of the specification", "tag " + tag);
        };
    }

    private String readUtf8() {
        final byte[] text = new byte[readUnsignedShort()];
        buffer.get(text);
        return new String(text, StandardCharsets.UTF_8);
    }

    private String textOfClass(int[] classNames, int classIndex) {
        if (classIndex <= 0 || classIndex >= classNames.length || classNames[classIndex] == 0) {
            throw refuse("a class entry of the constant pool", "index " + classIndex);
        }
        return textAt(classNames[classIndex]);
    }

    private String textAt(int index) {
        if (index <= 0 || index >= utf8Texts.length || utf8Texts[index] == null) {
            throw refuse("a UTF-8 entry of the constant pool", "index " + index);
        }
        return utf8Texts[index];
    }

    private void skipInterfaces() {
        skip(SIZE_TWO_BYTES * readUnsignedShort());
    }

    private void skipMembers() {
        final int count = readUnsignedShort();
        for (int member = 0; member < count; member++) {
            skip(MEMBER_HEADER_SIZE);
            skipAttributes();
        }
    }

    private List<MethodFacts> readMethods() {
        final int count = readUnsignedShort();
        final List<MethodFacts> methods = new ArrayList<>(count);
        for (int method = 0; method < count; method++) {
            final int accessFlags = readUnsignedShort();
            final String name = textAt(readUnsignedShort());
            skip(SIZE_TWO_BYTES);
            final boolean syntheticAttribute = readAttributesHaveSynthetic();
            final boolean synthetic = (accessFlags & ACCESS_SYNTHETIC) != 0 || syntheticAttribute;
            methods.add(new MethodFacts(name, accessFlags, synthetic));
        }
        return methods;
    }

    private boolean readAttributesHaveSynthetic() {
        final int count = readUnsignedShort();
        boolean found = false;
        for (int attribute = 0; attribute < count; attribute++) {
            found |= SYNTHETIC_ATTRIBUTE.equals(textAt(readUnsignedShort()));
            skip(buffer.getInt());
        }
        return found;
    }

    private void skipAttributes() {
        final int count = readUnsignedShort();
        for (int attribute = 0; attribute < count; attribute++) {
            skip(SIZE_TWO_BYTES);
            skip(buffer.getInt());
        }
    }

    private int readUnsignedShort() {
        return Short.toUnsignedInt(buffer.getShort());
    }

    private void skip(int length) {
        if (length < 0 || length > buffer.remaining()) {
            throw refuse(length + " more bytes", buffer.remaining() + " left");
        }
        buffer.position(buffer.position() + length);
    }

    private IllegalArgumentException refuse(String expected, String found) {
        return new IllegalArgumentException("class file " + source + ": at byte offset " + buffer.position()
                + " expected " + expected + " but found " + found);
    }
}
