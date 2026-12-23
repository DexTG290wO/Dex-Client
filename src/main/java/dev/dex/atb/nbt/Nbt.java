package dev.dex.atb.nbt;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Minimal, dependency-free NBT codec covering the tag types used by Litematica
 * .litematic files. Self-contained so the parser can be unit-tested without Minecraft.
 *
 * <p>Format notes:
 *  - Big-endian (Java NBT standard).
 *  - .litematic files are GZIP-compressed NBT with a compound root.
 *  - A compound body is a sequence of (type byte, UTF name, payload) terminated by END.
 *  - A list body is (element-type byte, int length, elements...); elements carry no name.</p>
 */
public final class Nbt {
    public static final byte END = 0, BYTE = 1, SHORT = 2, INT = 3, LONG = 4, FLOAT = 5,
            DOUBLE = 6, BYTE_ARRAY = 7, STRING = 8, LIST = 9, COMPOUND = 10,
            INT_ARRAY = 11, LONG_ARRAY = 12;

    public interface Tag {
        byte typeId();

        void writeBody(DataOutput out) throws IOException;
    }

    public static final class Compound implements Tag {
        public final Map<String, Tag> value = new LinkedHashMap<>();

        public void put(String k, Tag v) {
            value.put(k, v);
        }

        public Tag get(String k) {
            return value.get(k);
        }

        public String getString(String k) {
            Tag t = value.get(k);
            return t instanceof StringT s ? s.value : "";
        }

        public int getInt(String k) {
            Tag t = value.get(k);
            return t instanceof IntT i ? i.value : 0;
        }

        public long getLong(String k) {
            Tag t = value.get(k);
            return t instanceof LongT l ? l.value : 0;
        }

        public int[] getIntArray(String k) {
            Tag t = value.get(k);
            return t instanceof IntArrayT a ? a.value : new int[0];
        }

        public long[] getLongArray(String k) {
            Tag t = value.get(k);
            return t instanceof LongArrayT a ? a.value : new long[0];
        }

        public Compound getCompound(String k) {
            Tag t = value.get(k);
            return t instanceof Compound c ? c : null;
        }

        public ListT getList(String k) {
            Tag t = value.get(k);
            return t instanceof ListT l ? l : null;
        }

        @Override
        public byte typeId() {
            return COMPOUND;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            for (Map.Entry<String, Tag> e : value.entrySet()) {
                out.writeByte(e.getValue().typeId());
                out.writeUTF(e.getKey());
                e.getValue().writeBody(out);
            }
            out.writeByte(END);
        }
    }

    public static final class ListT implements Tag {
        public byte elemType = END;
        public final List<Tag> value = new ArrayList<>();

        @Override
        public byte typeId() {
            return LIST;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeByte(elemType);
            out.writeInt(value.size());
            for (Tag t : value) t.writeBody(out);
        }
    }

    public static final class StringT implements Tag {
        public String value;

        public StringT(String v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return STRING;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeUTF(value);
        }
    }

    public static final class ByteT implements Tag {
        public byte value;

        public ByteT(byte v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return BYTE;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeByte(value);
        }
    }

    public static final class ShortT implements Tag {
        public short value;

        public ShortT(short v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return SHORT;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeShort(value);
        }
    }

    public static final class IntT implements Tag {
        public int value;

        public IntT(int v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return INT;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeInt(value);
        }
    }

    public static final class LongT implements Tag {
        public long value;

        public LongT(long v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return LONG;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeLong(value);
        }
    }

    public static final class FloatT implements Tag {
        public float value;

        public FloatT(float v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return FLOAT;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeFloat(value);
        }
    }

    public static final class DoubleT implements Tag {
        public double value;

        public DoubleT(double v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return DOUBLE;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeDouble(value);
        }
    }

    public static final class ByteArrayT implements Tag {
        public byte[] value;

        public ByteArrayT(byte[] v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return BYTE_ARRAY;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeInt(value.length);
            out.write(value);
        }
    }

    public static final class IntArrayT implements Tag {
        public int[] value;

        public IntArrayT(int[] v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return INT_ARRAY;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeInt(value.length);
            for (int v : value) out.writeInt(v);
        }
    }

    public static final class LongArrayT implements Tag {
        public long[] value;

        public LongArrayT(long[] v) {
            this.value = v;
        }

        @Override
        public byte typeId() {
            return LONG_ARRAY;
        }

        @Override
        public void writeBody(DataOutput out) throws IOException {
            out.writeInt(value.length);
            for (long v : value) out.writeLong(v);
        }
    }

    // ---- Reading ----

    public static Compound readRoot(InputStream in) throws IOException {
        DataInputStream dis = in instanceof DataInputStream d ? d : new DataInputStream(in);
        byte t = dis.readByte();
        if (t != COMPOUND) throw new IOException("Root tag is not a compound (got " + t + ")");
        dis.readUTF(); // root name (usually empty)
        Compound c = new Compound();
        readCompoundBody(dis, c);
        return c;
    }

    /** Read a gzip-compressed NBT stream (.litematic). */
    public static Compound readGzip(InputStream in) throws IOException {
        try (InputStream gz = new GZIPInputStream(new BufferedInputStream(in))) {
            return readRoot(gz);
        }
    }

    public static Compound readGzip(byte[] data) throws IOException {
        return readGzip(new ByteArrayInputStream(data));
    }

    private static void readCompoundBody(DataInput in, Compound c) throws IOException {
        while (true) {
            byte t = in.readByte();
            if (t == END) return;
            String name = in.readUTF();
            c.value.put(name, readTag(in, t));
        }
    }

    private static Tag readTag(DataInput in, byte t) throws IOException {
        return switch (t) {
            case COMPOUND -> {
                Compound c = new Compound();
                readCompoundBody(in, c);
                yield c;
            }
            case LIST -> {
                byte et = in.readByte();
                int n = in.readInt();
                ListT l = new ListT();
                l.elemType = et;
                for (int i = 0; i < n; i++) l.value.add(readTag(in, et));
                yield l;
            }
            case STRING -> new StringT(in.readUTF());
            case BYTE -> new ByteT(in.readByte());
            case SHORT -> new ShortT(in.readShort());
            case INT -> new IntT(in.readInt());
            case LONG -> new LongT(in.readLong());
            case FLOAT -> new FloatT(in.readFloat());
            case DOUBLE -> new DoubleT(in.readDouble());
            case BYTE_ARRAY -> {
                int n = in.readInt();
                byte[] b = new byte[n];
                in.readFully(b);
                yield new ByteArrayT(b);
            }
            case INT_ARRAY -> {
                int n = in.readInt();
                int[] a = new int[n];
                for (int i = 0; i < n; i++) a[i] = in.readInt();
                yield new IntArrayT(a);
            }
            case LONG_ARRAY -> {
                int n = in.readInt();
                long[] a = new long[n];
                for (int i = 0; i < n; i++) a[i] = in.readLong();
                yield new LongArrayT(a);
            }
            default -> throw new IOException("Unsupported NBT tag type " + t);
        };
    }

    // ---- Writing ----

    public static void writeGzip(OutputStream out, Compound root) throws IOException {
        try (DataOutputStream dos = new DataOutputStream(new GZIPOutputStream(out))) {
            dos.writeByte(COMPOUND);
            dos.writeUTF("");
            root.writeBody(dos);
        }
    }

    public static byte[] writeGzip(Compound root) throws IOException {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        writeGzip(bos, root);
        return bos.toByteArray();
    }

    private Nbt() {
    }
}
