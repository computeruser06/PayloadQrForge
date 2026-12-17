package com.payloadqrforge;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        PayloadBuilder builder = new PayloadBuilder();
        QrMatrixProvider matrixProvider = new DeterministicMatrixProvider();
        QrRenderer renderer = new QrRenderer();

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== PayloadQrForge ===");
            System.out.println("1) Wi-Fi");
            System.out.println("2) vCard (Kartvizit)");
            System.out.println("3) URL (Baglanti)");
            System.out.print("Seciminiz (1-3): ");

            String choice = scanner.nextLine().trim();
            String payload;
            String fileName;

            switch (choice) {
                case "1" -> {
                    System.out.print("Ag adi (SSID): ");
                    String ssid = scanner.nextLine();
                    System.out.print("Guvenlik (WPA/WEP/nopass): ");
                    String auth = scanner.nextLine();
                    System.out.print("Sifre: ");
                    String pass = scanner.nextLine();
                    System.out.print("Gizli ag mi? (true/false): ");
                    boolean hidden = Boolean.parseBoolean(scanner.nextLine().trim());
                    payload = builder.buildWifiPayload(ssid, pass, auth, hidden);
                    fileName = "output/wifi-qr.svg";
                }
                case "2" -> {
                    System.out.print("Ad: ");
                    String firstName = scanner.nextLine();
                    System.out.print("Soyad: ");
                    String lastName = scanner.nextLine();
                    System.out.print("Telefon: ");
                    String phone = scanner.nextLine();
                    System.out.print("E-posta: ");
                    String email = scanner.nextLine();
                    System.out.print("Kurum / Sirket (opsiyonel): ");
                    String org = scanner.nextLine();
                    payload = builder.buildVCardPayload(firstName, lastName, phone, email, org);
                    fileName = "output/vcard-qr.svg";
                }
                case "3" -> {
                    System.out.print("URL (https://...): ");
                    String url = scanner.nextLine();
                    payload = builder.buildUrlPayload(url);
                    fileName = "output/url-qr.svg";
                }
                default -> {
                    System.out.println("Gecersiz secim. Varsayilan olarak ornek URL uretiliyor...");
                    payload = builder.buildUrlPayload("https://example.com");
                    fileName = "output/sample-qr.svg";
                }
            }

            boolean[][] matrix = matrixProvider.generateMatrix(payload);
            System.out.println("\n--- Olusturulan Payload ---");
            System.out.println(payload);

            System.out.println("\n--- ASCII Onizleme ---");
            System.out.println(renderer.toAscii(matrix));

            Path saved = renderer.writeSvgToFile(matrix, Path.of(fileName));
            System.out.println("SVG dosyasi kaydedildi: " + saved.toAbsolutePath());
        } catch (IllegalArgumentException e) {
            System.err.println("Hata: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Dosya yazma hatasi: " + e.getMessage());
        }
    }
}
