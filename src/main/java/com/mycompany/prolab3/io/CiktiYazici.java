package com.mycompany.prolab3.io;

import com.mycompany.prolab3.algoritma.*;
import com.mycompany.prolab3.veriyapilari.*;
import com.mycompany.prolab3.model.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class CiktiYazici {

    private static class Indeksli<T> {

        T nesne;
        int indeks;

        Indeksli(T nesne, int indeks) {
            this.indeks = indeks;
            this.nesne = nesne;
        }
    }

    private static BufferedWriter yaziciAc(File dosya) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8));
    }

    private static void simulasyonOzetiYaz(File dosya, Simulasyon sim) throws IOException {
        StringBuilder guclendirilenStr = new StringBuilder();
        if (sim.guclendirilecekYollar.getBoyut() == 0) {
            guclendirilenStr.append("-");
        } else {
            for (int i = 0; i < sim.guclendirilecekYollar.getBoyut(); i++) {
                if (i > 0) {
                    guclendirilenStr.append(",");
                }
                guclendirilenStr.append(sim.guclendirilecekYollar.getir(i).id);
            }
        }
        try (BufferedWriter bw = yaziciAc(dosya)) {
            bw.write("OLASI_DEPREM_SAYISI;" + sim.olasiDepremSayisi);
            bw.newLine();
            bw.write("TOPLAM_KAPANMA;" + sim.toplamKapanma);
            bw.newLine();
            bw.write("TOPLAM_TAHLIYE_NUFUSU;" + sim.toplamTahliyeNufusu);
            bw.newLine();
            bw.write("TOPLAM_YERLESTIRILEMEYEN_NUFUS;" + sim.toplamYerlestirilemeyenNufus);
            bw.newLine();
            bw.write("TOPLAM_IZOLE_NUFUS;" + sim.toplamIzoleNufus);
            bw.newLine();
            bw.write("EN_RISKLI_YOL;" + sim.enRiskliYol);
            bw.newLine();
            bw.write("EN_RISKLI_MAHALLE;" + sim.enRiskliMahalle);
            bw.newLine();
            bw.write("EN_COK_DOLAN_ALAN;" + sim.enCokDolanAlan);
            bw.newLine();
            bw.write("EN_KOTU_DEPREM;" + sim.enKotuDeprem);
            bw.newLine();
            bw.write("GUCLENDIRILECEK_YOLLAR;" + guclendirilenStr.toString());
            bw.newLine();
        }
    }

    private static void depremlerYaz(File dosya, Simulasyon sim) throws IOException {
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sim.depremler.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sim.depremler.getBoyut(); i++) {
                Simulasyon.DepremSonucu d = sim.depremler.getir(i);
                bw.write(String.format(Locale.US, "%d;%.6f;%.6f;%.1f;%d;%d;%d;%d;%d;%d;%d",
                        d.depremNo, d.enlem, d.boylam, d.buyukluk,
                        d.kapananYolSayisi, d.toplamTahliyeNufusu, d.yerlestirilemeyenNufus,
                        d.izoleMahalleSayisi, d.kritikYolSayisi,
                        d.dagitimToplamUzunlukM, d.dagitimAgacSayisi));
                bw.newLine();
            }
        }
    }

    private static void riskYollarYaz(File dosya, Simulasyon sim) throws IOException {
        DinamikDizi<Yol> sirali = new DinamikDizi<>();
        for (int i = 0; i < sim.veri.yollar.getBoyut(); i++) {
            sirali.ekle(sim.veri.yollar.getir(i));
        }
        MergeSort.sirala(sirali, (a, b) -> a.id.compareTo(b.id));
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                Yol y = sirali.getir(i);
                bw.write(y.id + ";" + sim.yolKapanmaSayisi[y.indeks] + ";" + sim.yolKritikSayisi[y.indeks]);
                bw.newLine();
            }
        }
    }

    private static void riskMahallelerYaz(File dosya, Simulasyon sim) throws IOException {
        DinamikDizi<Indeksli<Mahalle>> sirali = new DinamikDizi<>();
        for (int i = 0; i < sim.veri.mahalleler.getBoyut(); i++) {
            sirali.ekle(new Indeksli<>(sim.veri.mahalleler.getir(i), i));
        }
        MergeSort.sirala(sirali, (a, b) -> a.nesne.id.compareTo(b.nesne.id));
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                Indeksli<Mahalle> im = sirali.getir(i);
                bw.write(im.nesne.id + ";" + sim.mahalleIzoleSayisi[im.indeks] + ";"
                        + sim.mahalleYerlestirilemediSayisi[im.indeks]);
                bw.newLine();
            }
        }
    }

    private static void riskAlanlarYaz(File dosya, Simulasyon sim) throws IOException {
        DinamikDizi<Indeksli<ToplanmaAlani>> sirali = new DinamikDizi<>();
        for (int i = 0; i < sim.veri.alanlar.getBoyut(); i++) {
            sirali.ekle(new Indeksli<>(sim.veri.alanlar.getir(i), i));
        }
        MergeSort.sirala(sirali, (a, b) -> a.nesne.getId().compareTo(b.nesne.getId()));
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                Indeksli<ToplanmaAlani> ia = sirali.getir(i);
                bw.write(ia.nesne.getId() + ";" + sim.alanDolmaSayisi[ia.indeks]);
                bw.newLine();
            }
        }
    }

    private static void depremOzetiYaz(File dosya, Simulasyon.DepremSonucu d) throws IOException {
        try (BufferedWriter bw = yaziciAc(dosya)) {
            bw.write("KAPANAN_YOL_SAYISI;" + d.kapananYolSayisi);
            bw.newLine();
            bw.write("TOPLAM_TAHLIYE_NUFUSU;" + d.toplamTahliyeNufusu);
            bw.newLine();
            bw.write("YERLESTIRILEN_NUFUS;" + d.yerlestirilenNufus);
            bw.newLine();
            bw.write("YERLESTIRILEMEYEN_NUFUS;" + d.yerlestirilemeyenNufus);
            bw.newLine();
            bw.write("TOPLAM_ATAMA_MESAFESI_M;" + d.toplamAtamaMesafesiM);
            bw.newLine();
            bw.write("IZOLE_MAHALLE_SAYISI;" + d.izoleMahalleSayisi);
            bw.newLine();
            bw.write("KRITIK_YOL_SAYISI;" + d.kritikYolSayisi);
            bw.newLine();
            bw.write("DAGITIM_TOPLAM_UZUNLUK_M;" + d.dagitimToplamUzunlukM);
            bw.newLine();
            bw.write("DAGITIM_AGAC_SAYISI;" + d.dagitimAgacSayisi);
            bw.newLine();
        }
    }

    private static void hasarRaporuYaz(File dosya, Simulasyon.DepremSonucu d) throws IOException {
        DinamikDizi<Simulasyon.HasarKaydi> sirali = new DinamikDizi<>();
        for (int i = 0; i < d.kapananYollar.getBoyut(); i++) {
            sirali.ekle(d.kapananYollar.getir(i));
        }
        MergeSort.sirala(sirali, (a, b) -> a.yol.id.compareTo(b.yol.id));
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                Simulasyon.HasarKaydi hk = sirali.getir(i);
                bw.write(String.format(Locale.US, "%s;%.2f;%.1f",
                        hk.yol.id, hk.etkiSiddeti, hk.yol.dayaniklilik));
                bw.newLine();
            }
        }
    }

    private static void atamalarYaz(File dosya, Simulasyon.DepremSonucu d) throws IOException {
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (d.atamalar.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < d.atamalar.getBoyut(); i++) {
                Simulasyon.AtamaKaydi ak = d.atamalar.getir(i);
                if (ak.atananAlan == null) {
                    bw.write(ak.mahalle.id + ";" + ak.tahliyeNufusu + ";YERLESTIRILEMEDI;-;-");
                } else {
                    StringBuilder rotaStr = new StringBuilder();
                    for (int r = 0; r < ak.rota.getBoyut(); r++) {
                        if (r > 0) {
                            rotaStr.append(",");
                        }
                        rotaStr.append(ak.rota.getir(r).id);
                    }
                    bw.write(ak.mahalle.id + ";" + ak.tahliyeNufusu + ";"
                            + ak.atananAlan.getId() + ";" + ak.yolMesafesiM + ";" + rotaStr.toString());
                }
                bw.newLine();
            }
        }
    }

    private static void izoleMahallelerYaz(File dosya, Simulasyon.DepremSonucu d) throws IOException {
        DinamikDizi<Mahalle> sirali = new DinamikDizi<>();
        for (int i = 0; i < d.izoleMahalleler.getBoyut(); i++) {
            sirali.ekle(d.izoleMahalleler.getir(i));
        }
        MergeSort.sirala(sirali, (a, b) -> a.id.compareTo(b.id));
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                bw.write(sirali.getir(i).id);
                bw.newLine();
            }
        }
    }

    private static void kritikYollarYaz(File dosya, Simulasyon.DepremSonucu d) throws IOException {
        DinamikDizi<Yol> sirali = new DinamikDizi<>();
        for (int i = 0; i < d.kritikYollar.getBoyut(); i++) {
            sirali.ekle(d.kritikYollar.getir(i));
        }
        MergeSort.sirala(sirali, (a, b) -> a.id.compareTo(b.id));
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                bw.write(sirali.getir(i).id);
                bw.newLine();
            }
        }
    }

    private static void dagitimAgiYaz(File dosya, Simulasyon.DepremSonucu d) throws IOException {
        DinamikDizi<MST.Kenar> sirali = new DinamikDizi<>();
        for (int i = 0; i < d.dagitimAgi.kenarlar.getBoyut(); i++) {
            sirali.ekle(d.dagitimAgi.kenarlar.getir(i));
        }
        MergeSort.sirala(sirali, (a, b) -> {
            int c = a.kaynakId.compareTo(b.kaynakId);
            return (c != 0) ? c : a.hedefId.compareTo(b.hedefId);
        });
        try (BufferedWriter bw = yaziciAc(dosya)) {
            if (sirali.getBoyut() == 0) {
                bw.write("-");
                bw.newLine();
                return;
            }
            for (int i = 0; i < sirali.getBoyut(); i++) {
                MST.Kenar k = sirali.getir(i);
                bw.write(k.kaynakId + ";" + k.hedefId + ";" + k.mesafe);
                bw.newLine();
            }
        }
    }

    public static File kaydet(String senaryoKlasorYolu, Simulasyon sim,
            Simulasyon.DepremSonucu seciliDeprem) throws IOException {
        File senaryoKlasoru = new File(senaryoKlasorYolu);
        File ustKlasor = senaryoKlasoru.getParentFile();
        String ciktiAdi = sim.veri.senaryo.getSenaryoAdi() + "_cikti";
        File ciktiKlasoru = (ustKlasor != null) ? new File(ustKlasor, ciktiAdi) : new File(ciktiAdi);
        ciktiKlasoru.mkdirs();

        simulasyonOzetiYaz(new File(ciktiKlasoru, "simulasyon_ozeti.txt"), sim);
        depremlerYaz(new File(ciktiKlasoru, "depremler.txt"), sim);
        riskYollarYaz(new File(ciktiKlasoru, "risk_yollar.txt"), sim);
        riskMahallelerYaz(new File(ciktiKlasoru, "risk_mahalleler.txt"), sim);
        riskAlanlarYaz(new File(ciktiKlasoru, "risk_alanlar.txt"), sim);

        if (seciliDeprem != null) {
            File depremKlasoru = new File(ciktiKlasoru, "deprem_" + seciliDeprem.depremNo);
            depremKlasoru.mkdirs();
            depremOzetiYaz(new File(depremKlasoru, "deprem_ozeti.txt"), seciliDeprem);
            hasarRaporuYaz(new File(depremKlasoru, "hasar_raporu.txt"), seciliDeprem);
            atamalarYaz(new File(depremKlasoru, "atamalar.txt"), seciliDeprem);
            izoleMahallelerYaz(new File(depremKlasoru, "izole_mahalleler.txt"), seciliDeprem);
            kritikYollarYaz(new File(depremKlasoru, "kritik_yollar.txt"), seciliDeprem);
            dagitimAgiYaz(new File(depremKlasoru, "dagitim_agi.txt"), seciliDeprem);
        }
        return ciktiKlasoru;
    }

}
