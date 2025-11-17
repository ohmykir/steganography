package org.example;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class LSBDecoder {
    public static String decode(String stegoPath) {
        try {
            BufferedImage stegoImage = ImageIO.read(new File(stegoPath));
            int width = stegoImage.getWidth();
            int height = stegoImage.getHeight();

            StringBuilder lengthBits = new StringBuilder();
            int bitCount = 0;
            boolean lengthRead = false;
            int messageLength = 0;

            StringBuilder messageBits = new StringBuilder();

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int pixel = stegoImage.getRGB(x, y);

                    int r = (pixel >> 16) & 0xff;
                    int g = (pixel >> 8) & 0xff;
                    int b = pixel & 0xff;

                    if (!lengthRead) {
                        lengthBits.append(r & 1);
                        bitCount++;
                        if (bitCount == 32) {
                            messageLength = Integer.parseInt(lengthBits.toString(), 2);
                            lengthRead = true;
                            bitCount = 0;
                        }
                    } else {
                        if (bitCount < messageLength * 8) {
                            messageBits.append(r & 1);
                            bitCount++;
                        }
                    }

                    if (lengthRead && bitCount >= messageLength * 8) {
                        break;
                    }

                    if (!lengthRead) {
                        lengthBits.append(g & 1);
                        bitCount++;
                        if (bitCount == 32) {
                            messageLength = Integer.parseInt(lengthBits.toString(), 2);
                            lengthRead = true;
                            bitCount = 0;
                        }
                    } else {
                        if (bitCount < messageLength * 8) {
                            messageBits.append(g & 1);
                            bitCount++;
                        }
                    }

                    if (lengthRead && bitCount >= messageLength * 8) {
                        break;
                    }

                    if (!lengthRead) {
                        lengthBits.append(b & 1);
                        bitCount++;
                        if (bitCount == 32) {
                            messageLength = Integer.parseInt(lengthBits.toString(), 2);
                            lengthRead = true;
                            bitCount = 0;
                        }
                    } else {
                        if (bitCount < messageLength * 8) {
                            messageBits.append(b & 1);
                            bitCount++;
                        }
                    }

                    if (lengthRead && bitCount >= messageLength * 8) {
                        break;
                    }
                }

                if (lengthRead && bitCount >= messageLength * 8) {
                    break;
                }
            }

            byte[] messageBytes = new byte[messageLength];
            String bitString = messageBits.toString();

            for (int i = 0; i < messageLength; i++) {
                String byteBits = bitString.substring(i * 8, (i + 1) * 8);
                messageBytes[i] = (byte) Integer.parseInt(byteBits, 2);
            }

            String message = new String(messageBytes, StandardCharsets.UTF_8);

            return message;
        } catch (IOException e) {
            return null;
        }
    }
}
