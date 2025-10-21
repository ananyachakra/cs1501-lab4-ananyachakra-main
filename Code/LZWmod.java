/*************************************************************************
 *  Compilation:  javac LZWmod.java
 *  Compression: java LZWmod - < code.txt > code.lzw
 *  Expansion: java LZWmod + < code.lzw > code.rec
 *  Checking if the expanded file is the same as the original one: diff code.txt code.rec
 *
 *  In the previous commands, replace code.txt with other files inside the Test Files folder. Make sure that you either 
 *  place the file in the same folder as the java file or include the path to the file in the command (e.g., "Test Files\code.txt"). 
 *  The input files must be in the lab’s root folder (i.e., not inside the Code folder) for debugging.
 *  Dependencies: BinaryStdIn.java BinaryStdOut.java
 *
 *  Compress or expand binary input from standard input using LZW.
 *
 *
 *************************************************************************/

public class LZWmod {
    private static final int R = 256;        // number of input chars
    private static final int L = 4096;       // number of codewords = 2^W
    private static final int W = 12;         // codeword width

    public static void compress() {
        TSTmod<Integer> st = new TSTmod<Integer>();
        for (int i = 0; i < R; i++)
            st.put(new StringBuilder().append((char) i), i);
        int code = R + 1;  // R is codeword for EOF

        if (BinaryStdIn.isEmpty()) {
            BinaryStdOut.write(R, W);
            BinaryStdOut.close();
            return;
        }

        StringBuilder current = new StringBuilder();
        current.append(BinaryStdIn.readChar());

        while (!BinaryStdIn.isEmpty()) {
            char next = BinaryStdIn.readChar();
            current.append(next);

            if (st.contains(current)) {
                continue; // still in dictionary, try extending
            } else {
                // emit codeword for prefix (all but last char)
                StringBuilder prefixSB = new StringBuilder(current);
                prefixSB.setLength(prefixSB.length() - 1);
                Integer cw = st.get(prefixSB);

                BinaryStdOut.write(cw, W);
                if (code < L)
                    st.put(current, code++);

                // reset current to only last character
                current.setLength(0);
                current.append(next);
            }
        }

        // write codeword for remaining sequence
        Integer last = st.get(current);
        if (last != null)
            BinaryStdOut.write(last, W);

        // write EOF
        BinaryStdOut.write(R, W);
        BinaryStdOut.close();
    }

    public static void expand() {
        String[] st = new String[L];
        int i;
        for (i = 0; i < R; i++)
            st[i] = "" + (char) i;
        st[i++] = "";

        int codeword = BinaryStdIn.readInt(W);
        if (codeword == R) return;
        String val = st[codeword];

        while (true) {
            BinaryStdOut.write(val);
            codeword = BinaryStdIn.readInt(W);
            if (codeword == R) break;
            String s = st[codeword];
            if (i == codeword) s = val + val.charAt(0);
            if (i < L) st[i++] = val + s.charAt(0);
            val = s;
        }
        BinaryStdOut.close();
    }

    public static void main(String[] args) {
        if      (args[0].equals("-")) compress();
        else if (args[0].equals("+")) expand();
        else throw new RuntimeException("Illegal command line argument");
    }
}
