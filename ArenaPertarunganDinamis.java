import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;

public class ArenaPertarunganDinamis {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        ArrayList<Musuh> gelombangMonster = new ArrayList<>();

        gelombangMonster.add(new Slime());
        gelombangMonster.add(new Naga());
        gelombangMonster.add(new Zombie());

        System.out.println("==================================");
        System.out.println(" SELAMAT DATANG DI ARENA RPG ");
        System.out.println("==================================\n");
        System.out.println("AWAS! Sekelompok monster menghadang Anda!");

        boolean isBermain = true;

        while (isBermain && !gelombangMonster.isEmpty()) {

            System.out.println("\n--- STATUS MONSTER ---");

            for (int i = 0; i < gelombangMonster.size(); i++) {

                Musuh monster = gelombangMonster.get(i);

                System.out.println(
                        (i + 1) + ". "
                                + monster.namaMusuh
                                + " (HP: "
                                + monster.healthPoint + ")");
            }

            System.out.println("----------------------");
            System.out.println("4. [SAVE GAME] Simpan progress pertarungan");
            System.out.println("5. [LOAD GAME] Muat progress pertarungan sebelumnya");
            System.out.println("6. Kabur dari pertarungan");

            System.out.print(
                    "\nPilih target monster (1-"
                            + gelombangMonster.size()
                            + ") atau aksi lainnya: ");

            try {

                int pilihanTarget = input.nextInt();

                if (pilihanTarget == 6) {

                    System.out.println(
                            "Anda lari terbirit-birit dari arena...");

                    isBermain = false;
                    continue;
                }

                else if (pilihanTarget == 4) {

                    try (ObjectOutputStream oos =
                                 new ObjectOutputStream(
                                         new FileOutputStream("savegame_rpg.dat"))) {

                        oos.writeObject(gelombangMonster);

                        System.out.println(
                                ">>> BERHASIL: Game telah disimpan! <<<");

                    } catch (IOException e) {

                        System.out.println(
                                ">>> GAGAL: Terjadi kesalahan saat menyimpan game: "
                                        + e.getMessage() + " <<<");
                    }

                    continue;
                }

                else if (pilihanTarget == 5) {

                    try (ObjectInputStream ois =
                                 new ObjectInputStream(
                                         new FileInputStream("savegame_rpg.dat"))) {

                        gelombangMonster =
                                (ArrayList<Musuh>) ois.readObject();

                        System.out.println(
                                ">>> BERHASIL: Game berhasil dimuat! <<<");

                    } catch (FileNotFoundException e) {

                        System.out.println(
                                ">>> GAGAL: File save game belum ada. "
                                        + "Silahkan SAVE GAME terlebih dahulu! <<<");

                    } catch (IOException | ClassNotFoundException e) {

                        System.out.println(
                                ">>> GAGAL: Terjadi kesalahan saat membaca file save: "
                                        + e.getMessage() + " <<<");
                    }

                    continue;
                }

                if (pilihanTarget < 1
                        || (pilihanTarget > gelombangMonster.size()
                        && pilihanTarget != 4
                        && pilihanTarget != 5
                        && pilihanTarget != 6)) {

                    System.out.println(
                            "Pilihan tidak valid! Anda membuang giliran.");

                    continue;
                }

                int indeksMonster = pilihanTarget - 1;

                Musuh target = gelombangMonster.get(indeksMonster);

                System.out.print(
                        "Masukkan kekuatan serangan Anda (10 - 100): ");

                int power = input.nextInt();

                if (power < 10 || power > 100) {

                    throw new SeranganTidakValidException(
                            "Kekuatan serangan harus di antara 10 sampai 100!");
                }

                System.out.println(
                        "\n>>> HASIL SERANGAN ANDA <<<");

                target.terimaDamage(power);

                if (target.healthPoint <= 0) {

                    System.out.println(
                            target.namaMusuh
                                    + " berhasil dikalahkan!");

                    if (target instanceof Bisaloot) {

                        Bisaloot loot =
                                (Bisaloot) target;

                        loot.jatuhkanItem();
                    }

                    gelombangMonster.remove(indeksMonster);
                }

            } catch (Exception e) {

                System.out.println(
                        "Terjadi kesalahan sistem: "
                                + e.getMessage());

                input.nextLine();
                continue;
            }

            if (gelombangMonster.isEmpty()) {

                System.out.println(
                        "\nSelamat! Anda berhasil mengalahkan semua monster!");

                break;
            }

            System.out.println(
                    "\n<<< GILIRAN MONSTER MEMBALAS >>>");

            for (int i = 0; i < gelombangMonster.size(); i++) {

                Musuh monsterAktif = gelombangMonster.get(i);

                monsterAktif.suaraKhas();

                if (monsterAktif instanceof Bisaterbang) {

                    System.out.println(
                            "[PERINGATAN! SERANGAN UDARA TERDETEKSI]");

                    Bisaterbang monsterTerbang =
                            (Bisaterbang) monsterAktif;

                    monsterTerbang.lepasLandas();
                    monsterTerbang.serangUdara();

                } else {

                    monsterAktif.serangPemain();
                }
            }

            System.out.println("-------------------------------");
        }

        input.close();

        System.out.println("Permainan Berakhir.");
    }
}