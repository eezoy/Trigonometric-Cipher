import java.security.SecureRandom;
import java.util.Scanner;

public class TrigAlgo {
    enum TrigType {SIN, COS, TAN, COT}

    static double[] encrypt(String text, TrigType type, double key) {
        double[] result = new double[text.length()];
        double prevCipher = key;

        for (int i = 0; i < text.length(); i++) {
            // Зажимаем позиционный фактор до 0.02
            double posFactor = (Math.sin(i) + 1.0) / 2.0 * 0.02;

            // Зажимаем фактор зацепления до 0.02
            double chainFactor = (Math.cos(prevCipher) + 1.0) / 2.0 * 0.02;

            // Сильно сжимаем сам символ (в 2.5 раза сильнее, чем раньше)
            double scaledChar = text.charAt(i) / 500000.0;

            // Итоговый аргумент при максимуме ключа (1.0) не превысит ~1.17
            double val = scaledChar + key + posFactor + chainFactor;

            double cipher = 0;
            switch (type) {
                case SIN -> cipher = Math.sin(val);
                case COS -> cipher = Math.cos(val);
                case TAN -> cipher = Math.tan(val);
                case COT -> cipher = 1.0 / Math.tan(val);
            }

            result[i] = cipher;
            prevCipher = cipher;
        }
        return result;
    }

    static String decrypt(double[] cipherData, TrigType type, double key) {
        StringBuilder sb = new StringBuilder();
        double prevCipher = key;

        for (int i = 0; i < cipherData.length; i++) {
            double cipher = cipherData[i];
            double recovered = 0;

            switch (type) {
                case SIN -> recovered = Math.asin(cipher);
                case COS -> recovered = Math.acos(cipher);
                case TAN -> recovered = Math.atan(cipher);
                case COT -> recovered = Math.atan(1.0 / cipher);
            }

            double posFactor = (Math.sin(i) + 1.0) / 2.0 * 0.02;
            double chainFactor = (Math.cos(prevCipher) + 1.0) / 2.0 * 0.02;

            // Извлекаем значение и умножаем на 500000.0
            double originalCharVal = recovered - key - posFactor - chainFactor;
            char originalChar = (char) Math.round(originalCharVal * 500000.0);

            sb.append(originalChar);
            prevCipher = cipher;
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        SecureRandom random = new SecureRandom();

        System.out.print("Введите текст для максимальной защиты: ");
        String message = in.nextLine();
        in.close();

        if (message.isEmpty()) return;

        TrigType selectedType = TrigType.values()[random.nextInt(4)];

        // РАСШИРЕННЫЙ ДИАПАЗОН КЛЮЧА: от 0.1 до 1.0
        double secretKey = 0.1 + (1.0 - 0.1) * random.nextDouble();

        System.out.println("\n--- Параметры шифрования (Макс. Стойкость) ---");
        System.out.println("Выбранная функция: " + selectedType);
        System.out.printf("Случайный ключ (широкий диапазон): %.16f\n", secretKey);

        // Шифрование
        double[] encrypted = encrypt(message, selectedType, secretKey);

        System.out.println("\nПервые зашифрованные блоки:");

        for (int i = 0; i < message.length(); i++) {
            System.out.printf("[%d]: %.12f\n", i, encrypted[i]);
        }

        // Дешифровка
        String decrypted = decrypt(encrypted, selectedType, secretKey);
        System.out.println("\nРезультат дешифровки: " + decrypted);
    }
}