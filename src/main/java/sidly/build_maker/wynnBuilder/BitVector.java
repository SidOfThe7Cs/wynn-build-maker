package sidly.build_maker.wynnBuilder;

import java.util.ArrayList;
import java.util.List;

public class BitVector {
    private final List<Boolean> bits = new ArrayList<>();

    protected static final String DIGITS_STR = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz+-";
    protected static final char[] DIGITS = DIGITS_STR.toCharArray();
    protected static final int[] DIGITS_MAP = new int[128]; // ASCII lookup

    static {
        for (int i = 0; i < DIGITS.length; i++) {
            DIGITS_MAP[DIGITS[i]] = i;
        }
    }


    /** Append the lower `length` bits of value into the vector (little-endian). */
    public void append(int value, int length) {
        for (int i = 0; i < length; i++) {
            boolean bit = ((value >> i) & 1) == 1;
            bits.add(bit);
        }
    }

    /** Encode this bitvector into WynnBuilder custom Base64 string. */
    public String toB64() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < bits.size(); i += 6) {
            int chunk = 0;
            for (int j = 0; j < 6; j++) {
                if (i + j < bits.size() && bits.get(i + j)) {
                    chunk |= (1 << j);
                }
            }
            sb.append(DIGITS[chunk]);
        }

        return sb.toString();
    }

    /** Decode back from B64 into a BitVector (optional). */
    public static BitVector fromB64(String str) {
        BitVector bv = new BitVector();
        for (char c : str.toCharArray()) {
            int val = DIGITS_MAP[c];
            for (int j = 0; j < 6; j++) {
                bv.bits.add(((val >> j) & 1) == 1);
            }
        }
        return bv;
    }

    /** Read back an int of a given length (optional helper). */
    public int readInt(int offset, int length) {
        int val = 0;
        for (int i = 0; i < length; i++) {
            if (offset + i < bits.size() && bits.get(offset + i)) {
                val |= (1 << i);
            }
        }
        return val;
    }

    public boolean readBit(int idx) {
        if (idx < 0 || idx >= bits.size()) {
            throw new IndexOutOfBoundsException("Bit index out of range: " + idx);
        }
        return bits.get(idx);
    }

    public String sliceB64(int start, int length) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i += 6) {
            int val = 0;
            for (int j = 0; j < 6; j++) {
                int bitIndex = start + i + j;
                if (bitIndex < start + length && readBit(bitIndex)) {
                    val |= (1 << j); // same bit order as JS (LSB-first)
                }
            }
            sb.append(DIGITS_STR.charAt(val));
        }

        return sb.toString();
    }

    public int size() {
        return bits.size();
    }
}

