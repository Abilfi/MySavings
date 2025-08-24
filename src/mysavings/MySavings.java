package mysavings;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.*;
import java.util.Timer;
import java.util.TimerTask;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class MySavings {
    
    private static List<Target> targets = new ArrayList<>();
    private static LocalDate lastSavingDate = null;
    private static Timer reminderTimer = new Timer();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        

        while (running) {
            displayMenu();
            int choice = getValidChoice(scanner, 0, 6);

            switch (choice) {
                case 1: setTarget(scanner); break;
                case 2: saveMoney(scanner); break;
                case 3: viewProgress(); break;
                case 4: viewSavingHistory(); break;
                case 5: manageTargets(scanner); break;
                case 6: showHelp(); break;
                case 0:
                    System.out.print("Apakah Anda yakin ingin keluar? (y/t): ");
                    String confirmExit = scanner.next();
                    if (confirmExit.equalsIgnoreCase("y")) {
                        running = false;
                        System.out.println("\nTerima kasih telah menggunakan MySavings! Sampai jumpa lagi!");
                    } else {
                        System.out.println("Kembali ke menu utama.");
                    }
                    break;
                }
            }
        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n\n\n====================================================== WELCOME TO MY SAVINGS =========================================================");
        System.out.println("------------------------------------------------------------ MENU UTAMA --------------------------------------------------------------");
        System.out.println("\n1. Buat Target Tabungan");
        System.out.println("2. Menabung Target");
        System.out.println("3. Lihat Progres Tabungan");
        System.out.println("4. Lihat Riwayat Tabungan");
        System.out.println("5. Hapus atau Edit Tabungan");
        System.out.println("6. Panduan Aplikasi");
        System.out.println("0. Keluar");
        System.out.print("\nMasukkan pilihan (0-6): ");
    }

    private static int getValidChoice(Scanner scanner, int min, int max) {
        while (!scanner.hasNextInt()) {
            System.out.println("Input tidak valid! Masukkan angka pilihan antara " + min + " sampai " + max + ".");
            System.out.print("Masukkan pilihan: ");
            scanner.next();
        }
        int choice = scanner.nextInt();
        if (choice < min || choice > max) {
            System.out.println("Input tidak valid! Masukkan angka pilihan antara " + min + " sampai " + max + ".");
            System.out.print("Masukkan pilihan: ");
            return getValidChoice(scanner, min, max);
        }
        return choice;
    }
    
    private static void setTarget(Scanner scanner) {
        System.out.println("\n\n\n\n\n============================================================ MY SAVINGS ==============================================================");
        System.out.println("---------------------------------------------------- MENU MEMBUAT TARGET TABUNGAN ----------------------------------------------------");
        scanner.nextLine(); 

        System.out.print("\nMasukkan nama untuk target tabunganmu                        : ");
        String targetName = scanner.nextLine();

        System.out.print("Berapa jumlah uang yang ingin kamu tabung? (Misal: 5000000)  : ");
        double targetAmount = getValidAmount(scanner);

        System.out.println("\nPilih opsi tabungan: ");
        System.out.println("1. Harian");
        System.out.println("2. Mingguan");
        System.out.println("3. Bulanan");
        System.out.print("Masukkan pilihan (1-3): ");
        int frequencyChoice = getValidChoice(scanner, 1, 3);

        double savingFrequency = 0;
        String frequencyType = "";

        switch (frequencyChoice) {
            case 1: 
                frequencyType = "Harian";
                System.out.print("Berapa uang yang bisa kamu tabung setiap hari? (Misal: 50000): ");
                savingFrequency = getValidAmount(scanner);
                break;
            case 2: 
                frequencyType = "Mingguan";
                System.out.print("Berapa uang yang bisa kamu tabung setiap minggu? (Misal: 350000): ");
                savingFrequency = getValidAmount(scanner);
                break;
            case 3: 
                frequencyType = "Bulanan";
                System.out.print("Berapa uang yang bisa kamu tabung setiap bulan? (Misal: 2000000): ");
                savingFrequency = getValidAmount(scanner);
                break;
        }
        

        System.out.print("\nApakah kamu ingin set notifikasi pengingat untuk menabung? (y/t) : ");
        String reminderChoice = scanner.next();

        LocalTime reminderTime = null;
        if (reminderChoice.equalsIgnoreCase("y")) {
            System.out.print("Masukkan waktu pengingat (format jam:menit, contoh 07:00)        : ");
            scanner.nextLine(); 
            reminderTime = getValidTime(scanner);
        }

        int estimatedPeriods = (int) Math.ceil(targetAmount / savingFrequency);
        LocalDate creationDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String formattedDate = creationDate.format(formatter);

        Target target = new Target(targetName, targetAmount, savingFrequency, 0, estimatedPeriods, formattedDate, frequencyType);
        targets.add(target);

        if (reminderTime != null) {
            scheduleReminder(target, reminderTime);
        }

        System.out.printf("Target %s telah dibuat! Kamu perlu menabung Rp %.2f setiap %s untuk mencapai target Rp %.2f dalam waktu sekitar %d %s.%n",
                targetName, savingFrequency, frequencyType.toLowerCase(), targetAmount, estimatedPeriods, frequencyType.toLowerCase());
        
        System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");
        
        
    }

    private static double getValidAmount(Scanner scanner) {
        while (!scanner.hasNextDouble()) {
            System.out.println("Input tidak valid! Masukkan jumlah uang dengan format yang benar (misal: 500000). ");
            System.out.print("Masukkan jumlah uang: ");
            scanner.next();
        }
        double amount = scanner.nextDouble();
        if (amount <= 0) {
            System.out.println("Jumlah uang harus lebih besar dari 0. Coba lagi.");
            return getValidAmount(scanner);
        }
        return amount;
    }
    
    private static LocalTime getValidTime(Scanner scanner) {
    while (true) {
        try {
            String timeInput = scanner.nextLine().trim();
            return LocalTime.parse(timeInput, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            System.out.println("Format waktu tidak valid. Coba lagi (format jam:menit, contoh 07:00)");
            System.out.print("Masukan waktu : ");
        }
    }
}

    private static void scheduleReminder(Target target, LocalTime reminderTime) {
     
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime nextReminder = LocalDateTime.of(now.toLocalDate(), reminderTime);
    if (nextReminder.isBefore(now)) {
        nextReminder = nextReminder.plusDays(1); 
    }

    long delay = java.time.Duration.between(now, nextReminder).toMillis();

    reminderTimer.scheduleAtFixedRate(new TimerTask() {
        @Override
        public void run() {
            System.out.printf("\nReminder!! Saatnya menabung untuk target %s!%n", target.name);
            System.out.print("Masukkan pilihan: ");
            playNotificationSound();
        }
    }, delay, 24 * 60 * 60 * 1000);
    
    System.out.printf("\nTime reminder telah di set untuk target \"%s\" pada pukul %s.%n", target.name, reminderTime);
}

    private static void playNotificationSound() {
    try {
        File soundFile = new File("src\\wav\\mixkit-happy-bells-notification-937.wav"); 
        if (!soundFile.exists()) {
            System.out.println("File notifikasi suara tidak ditemukan: " + soundFile.getAbsolutePath());
            return;
        }

        AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
        Clip clip = AudioSystem.getClip();
        clip.open(audioStream);
        clip.start();
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
        System.out.println("Gagal memutar suara notifikasi: " + e.getMessage());
    }
}

    private static void saveMoney(Scanner scanner) {
        System.out.println("\n\n\n\n\n============================================================ MY SAVINGS ==============================================================");
        System.out.println("---------------------------------------------------------- MENABUNG TARGET -----------------------------------------------------------");
        System.out.println("");
        
        if (targets.isEmpty()) {
        System.out.println("[Belum ada target tabungan yang dibuat. Ayo buat target terlebih dahulu!]");
        System.out.print("Apakah Anda ingin membuat target tabungan sekarang? (ya/tidak): ");
        String choice = scanner.next();
        if (choice.equalsIgnoreCase("ya")) {
            setTarget(scanner);
        }
        return;
    }

        if (lastSavingDate == null || !lastSavingDate.equals(LocalDate.now())) {
            System.out.println("[Kamu belum menabung hari ini ayo segera menabung!!].");
        }

        double totalHarian = targets.stream().filter(t -> t.frequencyType.equals("Harian")).mapToDouble(t -> t.savingFrequency).sum();
        double totalMingguan = targets.stream().filter(t -> t.frequencyType.equals("Mingguan")).mapToDouble(t -> t.savingFrequency).sum();
        double totalBulanan = targets.stream().filter(t -> t.frequencyType.equals("Bulanan")).mapToDouble(t -> t.savingFrequency).sum();

        
        System.out.printf("\nTotal uang yang harus ditabung hari ini                                  : Rp %.2f%n", totalHarian);
        System.out.printf("Total uang yang harus ditabung minggu ini                                : Rp %.2f%n", totalMingguan);
        System.out.printf("Total uang yang harus ditabung bulan ini                                 : Rp %.2f%n", totalBulanan);
        System.out.printf("Total uang yang harus ditabung jika kamu ingin menabung ke seluruh target: Rp %.2f%n", totalHarian + totalMingguan + totalBulanan);

        System.out.println("\n1. Menabung untuk Semua Target");
        System.out.println("2. Menabung untuk Target Tertentu");
        System.out.print("Masukkan pilihan (1/2): ");
        int option = getValidChoice(scanner, 1, 2);

        if (option == 1) {
            saveForAllTargets(scanner, totalHarian + totalMingguan + totalBulanan);
        } else {
            saveForSpecificTarget(scanner);
        }
    }

    private static void saveForAllTargets(Scanner scanner, double totalAmountRequired) {
        System.out.print("\nMasukkan jumlah uang yang ingin kamu tabung untuk semua target: ");
        double savedToday = getValidAmount(scanner);

        if (savedToday < totalAmountRequired) {
            System.out.println("Uang yang kamu tabung kurang dari jumlah yang dibutuhkan untuk semua target.");
        }

        for (Target target : targets) {
            double proportion = target.savingFrequency / totalAmountRequired;
            target.addSaving(savedToday * proportion);
        }

        System.out.println("\nUang berhasil disetorkan untuk semua target!");
        System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");

        lastSavingDate = LocalDate.now();
    }

    private static void saveForSpecificTarget(Scanner scanner) {
        System.out.println("\nPilih target menabung yang ingin kamu tambah tabungan:");
        System.out.println("");
        System.out.printf("%-5s %-20s %-15s %-15s %-15s%n", "No.", "Nama Target", "Target (Rp)", "Tersisa (Rp)", "Opsi Menabung");
        System.out.println("----------------------------------------------------------------------------------");
        for (int i = 0; i < targets.size(); i++) {
        Target target = targets.get(i);
        System.out.printf("%-5d %-20s %-15.2f %-15.2f %-15s%n", 
            i + 1, target.name, target.targetAmount, target.remainingAmount(), target.frequencyType);
        }

        System.out.print("\nPilih nomor target: ");
        int targetChoice = getValidChoice(scanner, 1, targets.size()) - 1;

        Target selectedTarget = targets.get(targetChoice);
        System.out.print("Masukkan jumlah uang yang kamu tabung hari ini: ");
        double savedToday = getValidAmount(scanner);
        
        System.out.println("");

        if (savedToday < selectedTarget.savingFrequency) {
            System.out.println("Kamu menabung belum mencapai target progres mu. Jangan khawatir, besok kamu bisa menabung lebih banyak!");
        } else if (savedToday >= 2 * selectedTarget.savingFrequency) {
            System.out.println("WOWW!! Kamu menabung lebih dari 2 kali lipat dari nominal target *o* ");
        }

        selectedTarget.addSaving(savedToday);
        System.out.printf("Total uang yang telah kamu tabung untuk target %s : Rp %.2f%n", selectedTarget.name, selectedTarget.totalSaved);

        if (selectedTarget.totalSaved >= selectedTarget.targetAmount) {
            System.out.printf("Selamat! Kamu telah mencapai target %s sebesar Rp %.2f!%n", selectedTarget.name, selectedTarget.targetAmount);
        } else {
            int remainingDays = (int) Math.ceil(selectedTarget.remainingAmount() / selectedTarget.savingFrequency);
            System.out.printf("Estimasi sisa waktu untuk mencapai target ini          : %d %s.%n",
                    remainingDays, selectedTarget.frequencyType.toLowerCase());
        }
        
        System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");

        lastSavingDate = LocalDate.now();
    }

    private static void viewProgress() {
        System.out.println("\n\n\n\n\n============================================================ MY SAVINGS ==============================================================");
        System.out.println("---------------------------------------------------------- PROGRES TABUNAGAN ----------------------------------------------------------");
        
        if (targets.isEmpty()) {
        System.out.println("\nBelum ada target tabungan yang dibuat. Ayo buat target terlebih dahulu!");
        System.out.print("Apakah Anda ingin membuat target tabungan sekarang? (ya/tidak): ");
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.next();
        if (choice.equalsIgnoreCase("ya")) {
            setTarget(scanner);
        }
        return;
    }

        for (Target target : targets) {
            System.out.printf("\nNama Tabungan                 : %s\nTarget Tabungan               : Rp %.2f\nUang yang Telah di tabung     : Rp %.2f\nSisa Uang yang Harus di Tabung: Rp %.2f\nOpsi Target Tabungan          : %s\n",
                    target.name, target.targetAmount, target.totalSaved, target.remainingAmount(), target.frequencyType);
            int remainingDays = (int) Math.ceil(target.remainingAmount() / target.savingFrequency);
            System.out.printf("Estimasi waktu mencapai target: %d %s.%n",
                    remainingDays, target.frequencyType.toLowerCase());
            System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");
        }
    }

    private static void viewSavingHistory() {
        System.out.println("\n\n\n\n\n============================================================ MY SAVINGS ==============================================================");
        System.out.println("----------------------------------------------------- RIWAYAT TABUNAGAN ----------------------------------------------------------");
        
        if (targets.isEmpty()) {
        System.out.println("\nBelum ada target tabungan yang dibuat. Ayo buat target terlebih dahulu!");
        System.out.print("Apakah Anda ingin membuat target tabungan sekarang? (ya/tidak): ");
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.next();
        if (choice.equalsIgnoreCase("ya")) {
            setTarget(scanner);
        }
        return;
    }
        
         DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
         for (Target target : targets) {
             System.out.println("\nRiwayat tabungan untuk target: " + target.name);
             System.out.printf("Tanggal target dibuat        : %s%n", target.creationDate);

             List<Double> history = target.savingHistory;
             LocalDate savingDate = LocalDate.parse(target.creationDate, dateFormatter);

         for (int i = 0; i < history.size(); i++) {
            System.out.printf("%s - Menabung ke-%d   : Rp %.2f%n",
                savingDate.plusDays(i).format(dateFormatter), i + 1, history.get(i));
            }
         
            System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");
         }
    }

   private static void manageTargets(Scanner scanner) {
    System.out.println("\n\n\n\n\n============================================================ MY SAVINGS ==============================================================");
    System.out.println("---------------------------------------------------- MENGHAPUS ATAU EDIT TARGET ------------------------------------------------------");
    System.out.println("");
    
    if (targets.isEmpty()) {
        System.out.println("Belum ada target tabungan yang dibuat. Ayo buat target terlebih dahulu!");
        System.out.print("Apakah Anda ingin membuat target tabungan sekarang? (ya/tidak): ");
        String choice = scanner.next();
        if (choice.equalsIgnoreCase("ya")) {
            setTarget(scanner);
        }
        return;
    }
    
    System.out.printf("%-5s %-20s %-15s %-15s %-15s%n", "No.", "Nama Target", "Target (Rp)", "Tersisa (Rp)", "Opsimenabung");
    System.out.println("----------------------------------------------------------------------------------");
    for (int i = 0; i < targets.size(); i++) {
        Target target = targets.get(i);
        System.out.printf("%-5d %-20s %-15.2f %-15.2f %-15s%n", 
            i + 1, target.name, target.targetAmount, target.remainingAmount(), target.frequencyType);
    }

    System.out.print("\nPilih nomor target yang ingin dihapus atau diedit: ");
    int targetChoice = getValidChoice(scanner, 1, targets.size()) - 1; 

    Target selectedTarget = targets.get(targetChoice);

    System.out.println("1. Hapus Target");
    System.out.println("2. Edit Target");
    System.out.print("Masukkan pilihan (1/2): ");
    int actionChoice = getValidChoice(scanner, 1, 2); 

    switch (actionChoice) {
        case 1:
            targets.remove(targetChoice);
            System.out.printf("\nTarget %s berhasil dihapus.%n", selectedTarget.name);
            System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");
            break;
        case 2:
            editTarget(scanner, selectedTarget);
            break;
        default:
            System.out.println("Pilihan tidak valid.");
    }
}


   private static void editTarget(Scanner scanner, Target target) {
    scanner.nextLine();  

    System.out.printf("\nMengedit target: %s%n", target.name);

    System.out.print("Masukkan nama baru (atau tekan Enter untuk melewati)                       : ");
    String newName = scanner.nextLine().trim();
    if (!newName.isEmpty()) {
        target.name = newName;
    }

    while (true) {
        System.out.print("Masukkan jumlah target baru (atau tekan Enter untuk melewati)              : ");
        String newAmountInput = scanner.nextLine().trim();
        if (newAmountInput.isEmpty()) {
            break;
        }
        try {
            double newAmount = Double.parseDouble(newAmountInput);
            if (newAmount > 0) {
                target.targetAmount = newAmount;
                break;
            } else {
                System.out.println("Jumlah target harus lebih besar dari 0.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Input tidak valid. Harap masukkan angka yang benar.");
        }
    }

    while (true) {
        System.out.print("Masukkan jumlah tabungan per periode baru (atau tekan Enter untuk melewati): ");
        String newFrequencyInput = scanner.nextLine().trim();
        if (newFrequencyInput.isEmpty()) {
            break;
        }
        try {
            double newFrequency = Double.parseDouble(newFrequencyInput);
            if (newFrequency > 0) {
                target.savingFrequency = newFrequency;
                break;
            } else {
                System.out.println("Jumlah tabungan per periode harus lebih besar dari 0.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Input tidak valid. Harap masukkan angka yang benar.");
        }
    }

    target.estimatedPeriods = (int) Math.ceil(target.targetAmount / target.savingFrequency);
    
    System.out.print("\nApakah kamu ingin mengatur ulang pengingat untuk target ini? (y/t): ");
    String reminderChoice = scanner.nextLine().trim();
    if (reminderChoice.equalsIgnoreCase("y")) {
        while (true) {
            System.out.print("Masukkan waktu pengingat baru (format jam:menit, contoh 07:00)    : ");
            try {
                LocalTime newReminderTime = getValidTime(scanner);
                scheduleReminder(target, newReminderTime);
                System.out.printf("\nPengingat untuk target %s telah diperbarui.%n", target.name);
                break;
            } catch (Exception e) {
                System.out.println("Waktu tidak valid. Coba lagi.");
            }
        }
    } else if (reminderChoice.equalsIgnoreCase("t")) {
        System.out.print("Apakah kamu ingin menghentikan pengingat untuk target ini? (y/t)  : ");
        String stopChoice = scanner.nextLine().trim();
        if (stopChoice.equalsIgnoreCase("y")) {
            reminderTimer.cancel();
            reminderTimer = new Timer(); 
            System.out.printf("\nPengingat untuk target %s telah dihentikan.%n", target.name);
        }
    }

    System.out.printf("Target %s berhasil diperbarui.%n", target.name);
    System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------");
}


    private static void showHelp() {
        System.out.println("\n\n\n\n\n============================================================ MY SAVINGS ==============================================================");
        System.out.println("---------------------------------------------------------- PANDUAN APLIKASI ----------------------------------------------------------");
        System.out.println("");
        System.out.println("1. Buat Target Tabungan     : Tentukan berapa banyak yang ingin kamu tabung, kapan kamu ingin mencapai target tersebut");
        System.out.println("                              dan set notifikasi time reminder jika perlu.");
        System.out.println("2. Daftar Target Tabungan   : Kamu bisa menabung sesuai dengan target yang telah kamu buat.");
        System.out.println("3. Lihat Progres Tabungan   : Kamu bisa melihat progres dari semua target tabungan yang telah kamu buat.");
        System.out.println("4. Lihat Riwayat Tabungan   : Cek riwayat setiap kali kamu menabung.");
        System.out.println("5. Hapus atau Edit Tabungan : Menghapus atau mengedit target tabungan yang sudah dibuat.");
        System.out.println("6. Keluar                   : Keluar dari aplikasi.");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------");
    }
}

class Target {
    String name;
    double targetAmount;
    double savingFrequency;
    double totalSaved;
    int estimatedPeriods;
    String creationDate;
    String frequencyType;
    List<Double> savingHistory;

    public Target(String name, double targetAmount, double savingFrequency, double totalSaved, int estimatedPeriods, String creationDate, String frequencyType) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.savingFrequency = savingFrequency;
        this.totalSaved = totalSaved;
        this.estimatedPeriods = estimatedPeriods;
        this.creationDate = creationDate;
        this.frequencyType = frequencyType;
        this.savingHistory = new ArrayList<>();
    }

    public void addSaving(double amount) {
        totalSaved += amount;
        savingHistory.add(amount);
    }

    public void printSavingHistory() {
        for (int i = 0; i < savingHistory.size(); i++) {
            System.out.printf("Hari ke-%d: Rp %.2f%n", i + 1, savingHistory.get(i));
        }
    }

    public double remainingAmount() {
        return targetAmount - totalSaved;
    }
}