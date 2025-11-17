package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class LSBAnalyzer {
    public static boolean analyze(String coverPath, String stegoPath, String payload) {
        try {
            String pythonScript = "../python/analysis.py";
            if (!new java.io.File(pythonScript).exists()) {
                System.err.println("Ошибка: файл не найден: " + pythonScript);
                return false;
            }

            ProcessBuilder pb = new ProcessBuilder(
                    "python",
                    pythonScript,
                    coverPath,
                    stegoPath,
                    payload
            );

            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                System.err.println("Python скрипт завершился с ошибкой (код: " + exitCode + ")");
                return false;
            } else {
                System.out.println("Анализ завершён успешно!");
                return true;
            }
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
}
