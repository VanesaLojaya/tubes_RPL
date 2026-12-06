package pelaporanBencana.demo;

import java.util.Scanner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 1. Enkripsi otomatis daftar password dummy sekaligus
        String[] daftarDummy = {
            "Petugas1", "Petugas2",
            "Pelapor1", "Pelapor2",
            "Admin1", "Admin2"
        };

        System.out.println("=== HASIL ENKRIPSI DUMMY (BCRYPT) ===");
        for (String teks : daftarDummy) {
            String hash = encoder.encode(teks);
            System.out.println(teks + " -> " + hash);
        }

        // 2. Mode input manual untuk mengenkripsi kata/password tambahan
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("\nKetik teks lain untuk dienkripsi (ketik 'exit' untuk selesai):");
            while (true) {
                System.out.print("> ");
                String input = scanner.nextLine();
                if ("exit".equalsIgnoreCase(input.trim())) {
                    break;
                }
                if (!input.isEmpty()) {
                    System.out.println("Hash: " + encoder.encode(input));
                }
            }
        }
    }
}