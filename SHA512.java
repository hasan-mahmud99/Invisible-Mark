import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class SHA512 {
    private static final long[] H = {
        0x6A09E667F3BCC908L, 0xBB67AE8584CAA73BL,
        0x3C6EF372FE94F82BL, 0xA54FF53A5F1D36F1L,
        0x510E527FADE682D1L, 0x9B05688C2B3E6C1FL,
        0x1F83D9ABFB41BD6BL, 0x5BE0CD19137E2179L
    };

    private static final long[] K = {
        0x428a2f98d728ae22L, 0x7137449123ef65cdL, 0xb5c0fbcfec4d3b2fL, 0xe9b5dba58189dbbcL,
        0x3956c25bf348b538L, 0x59f111f1b605d019L, 0x923f82a4af194f9bL, 0xab1c5ed5da6d8118L,
        0xd807aa98a3030242L, 0x12835b0145706fbeL, 0x243185be4ee4b28cL, 0x550c7dc3d5ffb4e2L,
        0x72be5d74f27b896fL, 0x80deb1fe3b1696b1L, 0x9bdc06a725c71235L, 0xc19bf174cf692694L,
        0xe49b69c19ef14ad2L, 0xefbe4786384f25e3L, 0x0fc19dc68b8cd5b5L, 0x240ca1cc77ac9c65L,
        0x2de92c6f592b0275L, 0x4a7484aa6ea6e483L, 0x5cb0a9dcbd41fbd4L, 0x76f988da831153b5L,
        0x983e5152ee66dfabL, 0xa831c66d2db43210L, 0xb00327c898fb213fL, 0xbf597fc7beef0ee4L,
        0xc6e00bf33da88fc2L, 0xd5a79147930aa725L, 0x06ca6351e003826fL, 0x142929670a0e6e70L,
        0x27b70a8546d22ffcL, 0x2e1b21385c26c926L, 0x4d2c6dfc5ac42aedL, 0x53380d139d95b3dfL,
        0x650a73548baf63deL, 0x766a0abb3c77b2a8L, 0x81c2c92e47edaee6L, 0x92722c851482353bL,
        0xa2bfe8a14cf10364L, 0xa81a664bbc423001L, 0xc24b8b70d0f89791L, 0xc76c51a30654be30L,
        0xd192e819d6ef5218L, 0xd69906245565a910L, 0xf40e35855771202aL, 0x106aa07032bbd1b8L,
        0x19a4c116b8d2d0c8L, 0x1e376c085141ab53L, 0x2748774cdf8eeb99L, 0x34b0bcb5e19b48a8L,
        0x391c0cb3c5c95a63L, 0x4ed8aa4ae3418acbL, 0x5b9cca4f7763e373L, 0x682e6ff3d6b2b8a3L,
        0x748f82ee5defb2fcL, 0x78a5636f43172f60L, 0x84c87814a1f0ab72L, 0x8cc702081a6439ecL,
        0x90befffa23631e28L, 0xa4506cebde82bde9L, 0xbef9a3f7b2c67915L, 0xc67178f2e372532bL,
        0xca273eceea26619cL, 0xd186b8c721c0c207L, 0xeada7dd6cde0eb1eL, 0xf57d4f7fee6ed178L,
        0x06f067aa72176fbaL, 0x0a637dc5a2c898a6L, 0x113f9804bef90daeL, 0x1b710b35131c471bL,
        0x28db77f523047d84L, 0x32caab7b40c72493L, 0x3c9ebe0a15c9bebcL, 0x431d67c49c100d4cL,
        0x4cc5d4becb3e42b6L, 0x597f299cfc657e2aL, 0x5fcb6fab3ad6faecL, 0x6c44198c4a475817L
    };

    private static long ROTR(long x, int n) {
        return (x >>> n) | (x << (64 - n));
    }

    private static long Ch(long x, long y, long z) {
        return (x & y) ^ (~x & z);
    }

    private static long Maj(long x, long y, long z) {
        return (x & y) ^ (x & z) ^ (y & z);
    }

    private static long Sigma0(long x) {
        return ROTR(x, 28) ^ ROTR(x, 34) ^ ROTR(x, 39);
    }

    private static long Sigma1(long x) {
        return ROTR(x, 14) ^ ROTR(x, 18) ^ ROTR(x, 41);
    }

    private static long sigma0(long x) {
        return ROTR(x, 1) ^ ROTR(x, 8) ^ (x >>> 7);
    }

    private static long sigma1(long x) {
        return ROTR(x, 19) ^ ROTR(x, 61) ^ (x >>> 6);
    }

    public static String hash(String input) {
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        int blocks = ((bytes.length + 17) / 128) + 1;
        byte[] padded = new byte[blocks * 128];

        System.arraycopy(bytes, 0, padded, 0, bytes.length);
        padded[bytes.length] = (byte) 0x80;

        long bitLen = (long) bytes.length * 8;
        for (int i = 0; i < 8; i++) {
            padded[padded.length - 1 - i] = (byte) ((bitLen >>> (8 * i)) & 0xFF);
        }

        long[] H0 = Arrays.copyOf(H, H.length);

        for (int i = 0; i < blocks; i++) {
            long[] W = new long[80];
            for (int t = 0; t < 16; t++) {
                int idx = i * 128 + t * 8;
                W[t] = 0;
                for (int b = 0; b < 8; b++) {
                    W[t] = (W[t] << 8) | (padded[idx + b] & 0xFF);
                }
            }

            for (int t = 16; t < 80; t++) {
                W[t] = sigma1(W[t - 2]) + W[t - 7] + sigma0(W[t - 15]) + W[t - 16];
            }

            long a = H0[0], b = H0[1], c = H0[2], d = H0[3];
            long e = H0[4], f = H0[5], g = H0[6], h = H0[7];

            for (int t = 0; t < 80; t++) {
                long T1 = h + Sigma1(e) + Ch(e, f, g) + K[t] + W[t];
                long T2 = Sigma0(a) + Maj(a, b, c);
                h = g; g = f; f = e;
                e = d + T1;
                d = c; c = b; b = a;
                a = T1 + T2;
            }

            H0[0] += a; H0[1] += b; H0[2] += c; H0[3] += d;
            H0[4] += e; H0[5] += f; H0[6] += g; H0[7] += h;
        }

        StringBuilder sb = new StringBuilder();
        for (long hVal : H0) {
            sb.append(String.format("%016x", hVal));
        }
        return sb.toString();
    }
}
