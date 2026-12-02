package com.pca;

import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.knowm.xchart.*;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

@Service
public class IrisPcaService {

    // Tür isimlerini (Setosa, Versicolor, Virginica) burada tutacağız
    public List<String> turler = new ArrayList<>();

    // 1. Veri setini yükle ve içeriğini yazdır
    public double[][] veriYukle(String dosyaAdi) throws Exception {
        InputStream is = getClass().getClassLoader().getResourceAsStream(dosyaAdi);
        if (is == null) {
            throw new FileNotFoundException("Dosya bulunamadı: " + dosyaAdi);
        }

        List<double[]> satirlar = new ArrayList<>();
        turler.clear();

        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        br.readLine(); // İlk satır başlık, atla

        String satir;
        while ((satir = br.readLine()) != null) {
            if (satir.trim().isEmpty()) continue;
            String[] parcalar = satir.split(",");
            double[] ozellikler = {
                    Double.parseDouble(parcalar[0]),
                    Double.parseDouble(parcalar[1]),
                    Double.parseDouble(parcalar[2]),
                    Double.parseDouble(parcalar[3])
            };
            satirlar.add(ozellikler);
            turler.add(parcalar[4]);
        }
        br.close();

        System.out.println("Veri Seti Özeti: " + satirlar.size() + " çiçek, 4 özellik (Sepal/Petal Uzunluk-Genişlik), 3 tür.");
        return satirlar.toArray(new double[0][]);
    }

    // 2. Ön İşleme: Verileri standartlaştır (Ortalama=0, Standart Sapma=1)
    public double[][] veriOnIsleme(double[][] hamVeri) {
        int satirSayisi = hamVeri.length;
        int sutunSayisi = 4;
        double[][] sonuc = new double[satirSayisi][sutunSayisi];

        for (int j = 0; j < sutunSayisi; j++) {
            double toplam = 0;
            for (int i = 0; i < satirSayisi; i++) toplam += hamVeri[i][j];
            double ortalama = toplam / satirSayisi;

            double kareToplam = 0;
            for (int i = 0; i < satirSayisi; i++) kareToplam += Math.pow(hamVeri[i][j] - ortalama, 2);
            double std = Math.sqrt(kareToplam / satirSayisi);

            for (int i = 0; i < satirSayisi; i++) {
                sonuc[i][j] = (hamVeri[i][j] - ortalama) / std;
            }
        }
        return sonuc;
    }

    // 3. PCA Analizi: 4 boyutu 2 boyuta (PC1 ve PC2) indirge
    public double[][] pcaUygula(double[][] veri) {
        RealMatrix matris = MatrixUtils.createRealMatrix(veri);

        // Kovaryans matrisi ve özdeğer/özvektör hesabı
        RealMatrix kovaryans = new Covariance(matris).getCovarianceMatrix();
        EigenDecomposition eigen = new EigenDecomposition(kovaryans);
        double[] ozdegerler = eigen.getRealEigenvalues();

        // En büyük 2 özdeğerin indeksini bul
        Integer[] sirali = {0, 1, 2, 3};
        Arrays.sort(sirali, (a, b) -> Double.compare(ozdegerler[b], ozdegerler[a]));

        double toplamVaryans = Arrays.stream(ozdegerler).sum();
        System.out.printf("PC1 Açıklanan Varyans: %%%.2f%n", (ozdegerler[sirali[0]] / toplamVaryans) * 100);
        System.out.printf("PC2 Açıklanan Varyans: %%%.2f%n", (ozdegerler[sirali[1]] / toplamVaryans) * 100);

        // En iyi 2 özvektörü al ve veriyi bunlara yansıt
        double[][] vektorler = new double[4][2];
        double[] v1 = eigen.getEigenvector(sirali[0]).toArray();
        double[] v2 = eigen.getEigenvector(sirali[1]).toArray();
        for (int i = 0; i < 4; i++) {
            vektorler[i][0] = v1[i];
            vektorler[i][1] = v2[i];
        }

        RealMatrix sonucMatris = matris.multiply(MatrixUtils.createRealMatrix(vektorler));
        return sonucMatris.getData();
    }

    // 4. Görselleştirme: 2D Nokta Grafiği çiz ve PNG kaydet
    public void grafikCiz(double[][] pcaVeri) throws Exception {
        XYChart chart = new XYChartBuilder()
                .width(800).height(600)
                .title("Iris Veri Seti - PCA Sonucu")
                .xAxisTitle("PC1").yAxisTitle("PC2")
                .build();
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);

        Map<String, List<Double>> xMap = new LinkedHashMap<>();
        Map<String, List<Double>> yMap = new LinkedHashMap<>();

        for (int i = 0; i < pcaVeri.length; i++) {
            String tur = turler.get(i);
            xMap.computeIfAbsent(tur, k -> new ArrayList<>()).add(pcaVeri[i][0]);
            yMap.computeIfAbsent(tur, k -> new ArrayList<>()).add(pcaVeri[i][1]);
        }

        for (String tur : xMap.keySet()) {
            chart.addSeries(tur, xMap.get(tur), yMap.get(tur));
        }

        BitmapEncoder.saveBitmap(chart, "iris_pca", BitmapEncoder.BitmapFormat.PNG);
        System.out.println("Grafik kaydedildi: iris_pca.png");
    }
}
