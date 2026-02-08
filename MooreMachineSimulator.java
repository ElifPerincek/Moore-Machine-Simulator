
package moore_machine_simulator;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class MooreMachineSimulator {

    private static final Map<String, Map<Character, String>> gecisTablosu = new HashMap<>();
    private static final Map<String, Character> ciktiTablosu = new HashMap<>();
    private static final String BASLANGIC_DURUMU = "q0";

    private static Set<String> Q_DurumlarKumesi = new HashSet<>();
    private static Set<Character> Sigma_GirdiAlfabesi = new HashSet<>();
    private static Set<Character> Gamma_CiktiAlfabesi = new HashSet<>();
    
    public static void main(String[] args) {
        
        if (!kullanicidanMakineTaniminiAl())
        {
            return;
        }
        
        if (!yukleGecisTablosu("GECISTABLOSU.TXT"))
        {
            return;
        }
        
        if (!yukleCiktiTablosu("OUTPUT.TXT"))
        {
            return;
        }
        
        String girdiDizisi = yukleGirdiDizisi("INPUT.TXT");
        
        if (girdiDizisi == null || !girdiDizisiKontrolEt(girdiDizisi))
        {
            return;
        }

        simulasyonuCalistir(girdiDizisi);
    }
    
    private static boolean kullanicidanMakineTaniminiAl()
    {
        Scanner scanner = new Scanner(System.in);
        System.out.println("---- MOORE MAKINESI----");

        System.out.print("1. Durumlar Kumesinin eleman sayisini girin.(Ornek: 3 -> q0, q1, q2): ");
        try
        {
            int durumSayisi = scanner.nextInt();
            scanner.nextLine();
            for (int i = 0; i < durumSayisi; i++)
            {
                Q_DurumlarKumesi.add("q" + i);
            }
            if (!Q_DurumlarKumesi.contains(BASLANGIC_DURUMU))
            {
                System.err.println("Hata: Durum sayisi en az 1 olmali ve q0'i icermelidir.");
                return false;
            }
            System.out.println("-> Q (Durumlar): " + Q_DurumlarKumesi);
        }
        catch (InputMismatchException e)
        {
            System.err.println("Hata: Gecersiz sayi girildi.");
            return false;
        }

        System.out.print("2. Girdi alfabesini sembolleri arasina bosluk birakarak girin.(Ornek: a b): ");
        String[] sigmaSemboller = scanner.nextLine().trim().split("\\s+");
        for (String s : sigmaSemboller)
        {
            if (!s.isEmpty())
            {
                Sigma_GirdiAlfabesi.add(s.charAt(0));
            }
        }
        if (Sigma_GirdiAlfabesi.isEmpty())
        {
            System.err.println("Hata: Girdi alfabesi bos olamaz.");
            return false;
        }
        System.out.println("-> Sigma (Girdi Alfabesi): " + Sigma_GirdiAlfabesi);

        System.out.print("3. Cikti alfabesini sembolleri arasina bosluk birakarak girin.(Ornek: 0 1): ");
        String[] gammaSemboller = scanner.nextLine().trim().split("\\s+");
        for (String s : gammaSemboller)
        {
            if (!s.isEmpty())
            {
                Gamma_CiktiAlfabesi.add(s.charAt(0));
            }
        }
        if (Gamma_CiktiAlfabesi.isEmpty())
        {
            System.err.println("Hata: Cikti alfabesi bos olamaz.");
            return false;
        }
        System.out.println("-> Gamma (Cikti Alfabesi): " + Gamma_CiktiAlfabesi);
        
        System.out.println("--------------------------------\n");
        return true;
    }
    
    private static boolean yukleGecisTablosu(String dosyaAdi)
    {
        System.out.println("----Gecis Tablosu Yukleniyor ve Kontrol Ediliyor----");
        try (BufferedReader br = new BufferedReader(new FileReader(dosyaAdi)))
        {
            String baslikSatiri = br.readLine();
            if (baslikSatiri == null)
            {
                System.err.println("Hata: Gecis tablosu dosyasi bos.");
                return false;
            }

            String[] basliklar = baslikSatiri.split("\t");
            if (basliklar.length - 1 != Sigma_GirdiAlfabesi.size())
            {
                 System.err.println("Hata: Gecis tablosu baslik sayisi (" + (basliklar.length - 1) + ") girdi alfabesi boyutuyla (" + Sigma_GirdiAlfabesi.size() + ") uyusmuyor.");
                 return false;
            }

            List<Character> dosyaGirdileri = new ArrayList<>();
            for (int i = 1; i < basliklar.length; i++)
            {
                char girdi = basliklar[i].trim().charAt(0);
                if (!Sigma_GirdiAlfabesi.contains(girdi))
                {
                    System.err.println("Hata: Gecis tablosundaki girdi sembolu '" + girdi + "' tanimli alfabede yok.");
                    return false;
                }
                dosyaGirdileri.add(girdi);
            }

            String satir;
            int satirSayisi = 0;
            while ((satir = br.readLine()) != null)
            {
                if (satir.trim().isEmpty())
                {
                    continue;
                }
                String[] veriler = satir.split("\t");
                if (veriler.length != basliklar.length)
                {
                    System.err.println("Hata: Gecis tablosu satir formatinda eksik/fazla hucre var: " + satir);
                    return false;
                }
                
                String mevcutDurum = veriler[0].trim();

                if (!Q_DurumlarKumesi.contains(mevcutDurum))
                {
                    System.err.println("Hata: Gecis tablosunda tanimsiz durum kullanilmis: " + mevcutDurum);
                    return false;
                }
                
                Map<Character, String> gecisler = new HashMap<>();
                for (int i = 1; i < veriler.length; i++)
                {
                    char girdiKarakteri = dosyaGirdileri.get(i - 1);
                    String sonrakiDurum = veriler[i].trim();
                    
                    if (!Q_DurumlarKumesi.contains(sonrakiDurum))
                    {
                         System.err.println("Hata: Gecis tablosunda hedef durum (" + sonrakiDurum + ") tanimli degil. Durum: " + mevcutDurum + ", Girdi: " + girdiKarakteri);
                         return false;
                    }
                    gecisler.put(girdiKarakteri, sonrakiDurum);
                }
                gecisTablosu.put(mevcutDurum, gecisler);
                satirSayisi++;
            }

            if (satirSayisi != Q_DurumlarKumesi.size())
            {
                 System.err.println("Hata: Gecis tablosu tanimli tum durumlar (" + Q_DurumlarKumesi.size() + ") icin gecisleri icermiyor. (Isli durum: " + satirSayisi + ")");
                 return false;
            }

            System.out.println("Yukleme ve Kontrol Basarili.\n");
            return true;
        } 
        catch (IOException e) 
        {
            System.err.println("Hata: " + dosyaAdi + " dosyasi okunamadi. Program sonlaniyor.");
            e.printStackTrace();
            return false;
        }
    }
    
    private static boolean yukleCiktiTablosu(String dosyaAdi)
    {
        System.out.println("----Cikti Tablosu Yukleniyor ve Kontrol Ediliyor----");
        try (BufferedReader br = new BufferedReader(new FileReader(dosyaAdi))) 
        {
            br.readLine();
            String satir;
            int satirSayisi = 0;
            
            while ((satir = br.readLine()) != null)
            {
                if (satir.trim().isEmpty())
                {
                    continue;
                }
                String[] veriler = satir.split("\t");
                
                if (veriler.length >= 2)
                {
                    String durum = veriler[0].trim();
                    char cikti = veriler[1].trim().charAt(0);
                    
                    if (!Q_DurumlarKumesi.contains(durum))
                    {
                        System.err.println("Hata: Cikti tablosunda tanimsiz durum kullanilmis: " + durum);
                        return false;
                    }

                    if (!Gamma_CiktiAlfabesi.contains(cikti))
                    {
                        System.err.println("Hata: Cikti tablosundaki cikti sembolu '" + cikti + "' tanimli alfabede yok. Durum: " + durum);
                        return false;
                    }

                    ciktiTablosu.put(durum, cikti);
                    satirSayisi++;
                }
            }
            if (satirSayisi != Q_DurumlarKumesi.size())
            {
                 System.err.println("Hata: Cikti tablosu tanimli tum durumlar (" + Q_DurumlarKumesi.size() + ") icin cikti icermiyor. (Isli durum: " + satirSayisi + ")");
                 return false;
            }

            System.out.println("Yukleme ve Kontrol Basarili.\n");
            return true;
        } 
        catch (IOException e) 
        {
            System.err.println("Hata: " + dosyaAdi + " dosyasi okunamadi. Program sonlaniyor.");
            e.printStackTrace();
            return false;
        }
    }
    
    private static String yukleGirdiDizisi(String dosyaAdi) 
    {
        System.out.println("----Girdi Dizisi Yukleniyor----");
        try (BufferedReader br = new BufferedReader(new FileReader(dosyaAdi))) 
        {
            String girdi = br.readLine();
            if (girdi == null || girdi.trim().isEmpty()) 
            {
                System.err.println("Hata: Girdi dizisi dosyasi bos.");
                return null;
            }
            System.out.println("Girdi: " + girdi + "\n");
            return girdi.trim();
        } 
        catch (IOException e) 
        {
            System.err.println("Hata: " + dosyaAdi + " dosyasi okunamadi. Program sonlaniyor.");
            e.printStackTrace();
            return null;
        }
    }
    
    private static boolean girdiDizisiKontrolEt(String girdiDizisi) 
    {
        System.out.println("----Girdi Dizisi Kontrol Ediliyor----");
        for (char c : girdiDizisi.toCharArray()) 
        {
            if (!Sigma_GirdiAlfabesi.contains(c)) 
            {
                System.err.println("Hata: Girdi dizisindeki sembol '" + c + "' tanimli girdi alfabesinde yok. Simulasyon durduruldu.");
                return false;
            }
        }
        System.out.println("Kontrol Basarili.\n");
        return true;
    }
    
    private static void simulasyonuCalistir(String girdiDizisi) 
    {
        
        System.out.println("---- MOORE MAKINESI SIMULASYONU ----");
        String mevcutDurum = BASLANGIC_DURUMU;
        StringBuilder cikti = new StringBuilder();

        System.out.println("---------------------------------------------------------------");
        System.out.println("| Adim | Girdi | Onceki Durum | Sonraki Durum | Yeni Cikti |");
        System.out.println("---------------------------------------------------------------");

        char ilkCikti = ciktiTablosu.getOrDefault(mevcutDurum, '?');
        cikti.append(ilkCikti);
        System.out.printf("| 0    | -     | %-12s | %-13s | %-10c |%n", mevcutDurum, mevcutDurum, ilkCikti);

        
        for (int i = 0; i < girdiDizisi.length(); i++) 
        {
            char girdiKarakteri = girdiDizisi.charAt(i);
            String oncekiDurum = mevcutDurum;
            
            String sonrakiDurum = gecisTablosu
                .getOrDefault(mevcutDurum, new HashMap<>())
                .getOrDefault(girdiKarakteri, "HATALI_DURUM");

            if (sonrakiDurum.equals("HATALI_DURUM")) 
            {
                System.err.println("Hata: Durum '" + mevcutDurum + "' icin girdi '" + girdiKarakteri + "' tanimsiz. Simulasyon durduruldu.");
                break;
            }

            char sonrakiCikti = ciktiTablosu.getOrDefault(sonrakiDurum, '?');
            
            System.out.printf("| %-4d | %-5c | %-12s | %-13s | %-10c |%n",
                              i + 1, girdiKarakteri, oncekiDurum, sonrakiDurum, sonrakiCikti);

            cikti.append(sonrakiCikti);
            mevcutDurum = sonrakiDurum;
        }

        System.out.println("---------------------------------------------------------------");
        System.out.println("\n--- SIMULASYON SONUCLARI ---");
        System.out.println("Girdi Dizesi: " + girdiDizisi);
        System.out.println("Nihai Cikti:  " + cikti.toString());
        System.out.println("Nihai Durum:  " + mevcutDurum);
        System.out.println("----------------------------");
    }
}
