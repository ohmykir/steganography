package org.example;

public class LSBSteganography {
    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0].toLowerCase();

        switch (command) {
            case "encode":
                handleEncode(args);
                break;
            case "decode":
                handleDecode(args);
                break;
            case "analyze":
                handleAnalyze(args);
                break;
            default:
                System.err.println("Unknown command: " + command);
                printUsage();
        }
    }

    private static void handleEncode(String[] args) {
        if (args.length < 4) {
            System.err.println("Usage: java -jar steganography-1.0-SNAPSHOT.jar encode <cover_image> <message> <stego_image> [payload]");
            return;
        }

        String coverPath = "../imgs/" + args[1];
        //String message = "../" + args[2];
        String message = args[2];
        String stegoPath = "../imgs/encoded/" + args[3];
        double payload = args.length > 4 ? Double.parseDouble(args[4]) : 1.0;

        System.out.println("LSB Steganography: encoding \n" +
                            "Cover: " + coverPath + "\n" +
                            "Stego: " + stegoPath + "\n" +
                            "Payload: " + (payload * 100) + "%");

        boolean completed = LSBEncoder.encode(coverPath, message, stegoPath, payload);
        if (completed) {
            System.out.println("LSB Steganography completed.");
        } else {
            System.err.println("LSB Steganography failed.");
        }
    }

    private static void handleDecode(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java -jar steganography-1.0-SNAPSHOT.jar decode <stego_image>");
            return;
        }

        String stegoPath = "../imgs/encoded/" + args[1];

        System.out.println("LSB Steganography: decoding \n" +
                            "Stego: " + stegoPath);

        String message = LSBDecoder.decode(stegoPath);
        if (message != null) {
            System.out.println("LSB Steganography completed. \n" +
                                "Message: " + message);
        } else {
            System.err.println("LSB Steganography failed.");
        }
    }

    private static void handleAnalyze(String[] args) {
        if (args.length < 3) {
            System.err.println("Usage: java -jar steganography-1.0-SNAPSHOT.jar analyze <cover_image> <stego_image> [payload]");
            return;
        }

        String coverPath = "../imgs/" + args[1];
        String stegoPath = "../imgs/encoded/" + args[2];
        String payload = args.length > 3 ? args[3] : "1.0";

        System.out.println("LSB Steganography: analyzing \n" +
                            "Cover: " + coverPath + "\n" +
                            "Stego: " + stegoPath + "\n");

        boolean completed = LSBAnalyzer.analyze(coverPath, stegoPath, payload);
        if (completed) {
            System.out.println("LSB Steganography completed.");
        } else {
            System.err.println("LSB Steganography failed.");
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java -jar steganography-1.0-SNAPSHOT.jar encode|decode|analyze [cover] <stego> [message] [payload]");
    }
}
