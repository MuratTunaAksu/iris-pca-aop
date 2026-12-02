package com.pca;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.util.*;

@Aspect
@Component
public class PcaAspect {

    // Performans metriklerini biriktirmek için
    private final List<String> performansRaporu = new ArrayList<>();

    // Yardımcı metod: Hem ekrana hem log.txt dosyasına yazar
    private void logYaz(String mesaj) {
        String satir = "[" + LocalTime.now().withNano(0) + "] " + mesaj;
        System.out.println(satir);
        try (FileWriter fw = new FileWriter("log.txt", true)) {
            fw.write(satir + "\n");
        } catch (IOException ignored) {}
    }

    // 1. VERİ DOĞRULAMA + BAŞLANGIÇ LOGU
    @Before("execution(* com.pca.IrisPcaService.*(..))")
    public void dogrulaVeLogla(JoinPoint jp) {
        String metod = jp.getSignature().getName();
        logYaz("[BAŞLADI] " + metod);

        for (Object arg : jp.getArgs()) {
            if (arg == null) {
                throw new IllegalArgumentException("HATA: " + metod + " metoduna null (boş) veri gönderilemez!");
            }
            if (arg instanceof double[][] matris && matris.length == 0) {
                throw new IllegalArgumentException("HATA: " + metod + " metoduna boş matris gönderilemez!");
            }
        }
    }

    // 2. ZAMANLAMA VE PERFORMANS METRİKLERİ (Süre + Bellek)
    @Around("execution(* com.pca.IrisPcaService.*(..))")
    public Object sureVeBellekOlc(ProceedingJoinPoint pjp) throws Throwable {
        String metod = pjp.getSignature().getName();
        Runtime rt = Runtime.getRuntime();

        long baslangicBellek = rt.totalMemory() - rt.freeMemory();
        long baslangicZaman = System.nanoTime();

        Object sonuc = pjp.proceed(); // Asıl metodu çalıştır

        long gecenMs = (System.nanoTime() - baslangicZaman) / 1_000_000;
        long bellekFarkiKb = ((rt.totalMemory() - rt.freeMemory()) - baslangicBellek) / 1024;

        String metrik = String.format("Metod: %-15s | Süre: %4d ms | Bellek Değişimi: %+d KB",
                metod, gecenMs, bellekFarkiKb);
        performansRaporu.add(metrik);
        logYaz("[PERFORMANS] " + metrik);

        return sonuc;
    }

    // 3. BİTİŞ LOGU
    @AfterReturning("execution(* com.pca.IrisPcaService.*(..))")
    public void bitisLogla(JoinPoint jp) {
        logYaz("[BİTTİ] " + jp.getSignature().getName() + " başarıyla tamamlandı.");
    }

    // 4. HATA YÖNETİMİ
    @AfterThrowing(pointcut = "execution(* com.pca.IrisPcaService.*(..))", throwing = "hata")
    public void hataYakala(JoinPoint jp, Throwable hata) {
        logYaz("[HATA YAKALANDI] Metod: " + jp.getSignature().getName() + " -> " + hata.getMessage());
    }

    // Program sonunda tüm performans özetini ekrana basar
    public void ozetRaporYazdir() {
        System.out.println("\n=== GENEL PERFORMANS METRİKLERİ ÖZETİ ===");
        for (String s : performansRaporu) {
            System.out.println(s);
        }
    }
}