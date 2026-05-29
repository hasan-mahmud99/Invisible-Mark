import java.io.*;
import javax.sound.sampled.*;

public class AudioStegoUtil {

    public static void embedMessage(File inputWav, File outputWav, String message, String password) throws Exception {
        String finalMessage = SHA512.hash(password) + message;
        byte[] msgBytes = finalMessage.getBytes();

        AudioInputStream audioStream = AudioSystem.getAudioInputStream(inputWav);
        AudioFormat format = audioStream.getFormat();
        byte[] audioBytes = audioStream.readAllBytes();
        audioStream.close();

        int availableBytes = audioBytes.length / 8 - 2;
        if (msgBytes.length > availableBytes)
            throw new Exception("Message too long for this audio file.");

        byte[] fullBytes = new byte[msgBytes.length + 2];
        fullBytes[0] = (byte) (msgBytes.length >> 8);
        fullBytes[1] = (byte) (msgBytes.length & 0xFF);
        System.arraycopy(msgBytes, 0, fullBytes, 2, msgBytes.length);

        int byteIndex = 0, bitIndex = 0;
        for (int i = 0; i < audioBytes.length; i++) {
            if (byteIndex >= fullBytes.length) break;
            int bit = (fullBytes[byteIndex] >> (7 - bitIndex)) & 1;
            audioBytes[i] = (byte) ((audioBytes[i] & 0xFE) | bit);
            bitIndex++;
            if (bitIndex == 8) {
                bitIndex = 0;
                byteIndex++;
            }
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(audioBytes);
        AudioInputStream outputAIS = new AudioInputStream(bais, format, audioBytes.length / format.getFrameSize());
        AudioSystem.write(outputAIS, AudioFileFormat.Type.WAVE, outputWav);
    }

    public static String extractMessage(File inputWav, String password) throws Exception {
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(inputWav);
        byte[] audioBytes = audioStream.readAllBytes();
        audioStream.close();

        int x = 0;
        byte[] lenBytes = new byte[2];
        for (int i = 0; i < 16; i++) {
            int bit = audioBytes[x] & 1;
            lenBytes[i / 8] = (byte) ((lenBytes[i / 8] << 1) | bit);
            x++;
        }

        int len = ((lenBytes[0] & 0xFF) << 8) | (lenBytes[1] & 0xFF);
        byte[] message = new byte[len];
        int byteIndex = 0, bitIndex = 0;

        for (int i = 0; i < len * 8; i++) {
            int bit = audioBytes[x] & 1;
            message[byteIndex] = (byte) ((message[byteIndex] << 1) | bit);
            bitIndex++;
            if (bitIndex == 8) {
                bitIndex = 0;
                byteIndex++;
            }
            x++;
        }

        String full = new String(message);
        if (full.length() < 128)
            throw new Exception("Invalid or no watermark found.");

        String extractedHash = full.substring(0, 128);
        String payload = full.substring(128);

        String hash = SHA512.hash(password);
        if (!hash.equals(extractedHash))
            throw new Exception("Invalid password or watermark.");

        return payload;
    }
}
