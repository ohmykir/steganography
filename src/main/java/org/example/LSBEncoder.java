package org.example;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class LSBEncoder {
    public static boolean encode(String coverPath, String message, String stegoPath, double payload) {
        try {
            BufferedImage coverImage = ImageIO.read(new File(coverPath));
            int width = coverImage.getWidth();
            int height = coverImage.getHeight();

            int capacityBits = width * height * 3;

            //String message = String.join("\n", Files.readAllLines(Paths.get(messagePath)));

            byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
            int messageBits = messageBytes.length * 8;

            int usedBits = (int) (capacityBits * payload);
            int headerBits = 32;

            if (messageBits + headerBits > usedBits) {
                System.err.println("Message too large.");
                return false;
            }

            BufferedImage stegoImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            String lengthBits = String.format("%32s", Integer.toBinaryString(messageBytes.length)).replace(' ', '0');
            String messageBitString = bytesToBinaryString(messageBytes);
            String allBits = lengthBits + messageBitString;

            int bitIndex = 0;
            boolean done = false;

            for (int y = 0; y < height && !done; y++) {
                for (int x = 0; x < width && !done; x++) {
                    int pixel = coverImage.getRGB(x, y);

                    int r = (pixel >> 16) & 0xff;
                    int g = (pixel >> 8) & 0xff;
                    int b = (pixel) & 0xff;

                    if (bitIndex < allBits.length()) {
                        r = (r & 0xFE) | (allBits.charAt(bitIndex++) - '0');
                    }
                    if (bitIndex < allBits.length()) {
                        g = (g & 0xFE) | (allBits.charAt(bitIndex++) - '0');
                    }
                    if (bitIndex < allBits.length()) {
                        b = (b & 0xFE) | (allBits.charAt(bitIndex++) - '0');
                    }

                    if (bitIndex >= allBits.length()) {
                        done = true;
                    }

                    int newPixel = (r << 16) | (g << 8) | b;
                    stegoImage.setRGB(x, y, newPixel);
                }
            }


            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (stegoImage.getRGB(x, y) == -16777216) {
                        stegoImage.setRGB(x, y, coverImage.getRGB(x, y));
                    }
                }
            }

            ImageIO.write(stegoImage, "PNG", new File(stegoPath));

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String bytesToBinaryString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0'));
        }

        return sb.toString();
    }
}
