package com.pca;

import org.springframework.context.annotation.*;

@Configuration
@ComponentScan
@EnableAspectJAutoProxy
public class Main {
    public static void main(String[] args) throws Exception {
        // Spring'i başlat (AOP burada devreye girer)
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(Main.class);

        IrisPcaService servis = context.getBean(IrisPcaService.class);
        PcaAspect aspect = context.getBean(PcaAspect.class);

        // 1. Normal Akış
        double[][] hamVeri = servis.veriYukle("iris.csv");
        double[][] hazirVeri = servis.veriOnIsleme(hamVeri);
        double[][] pcaSonucu = servis.pcaUygula(hazirVeri);
        servis.grafikCiz(pcaSonucu);

        // 2. Hata Yönetimi ve Doğrulama Testi (Videoda göstermek için)
        System.out.println("\n--- AOP Hata Yakalama Testi ---");
        try {
            servis.veriOnIsleme(new double[0][0]); // Bilerek boş matris gönderiyoruz
        } catch (Exception e) {
            System.out.println("com.pca.Main tarafında hata kontrollü durduruldu.");
        }

        // 3. Performans Raporu
        aspect.ozetRaporYazdir();
        context.close();
    }
}
