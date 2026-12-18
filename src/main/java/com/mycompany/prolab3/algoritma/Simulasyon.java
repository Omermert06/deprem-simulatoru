package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.model.*;
import com.mycompany.prolab3.ui.VeriOkuyucu;
import com.mycompany.prolab3.veriyapilari.DinamikDizi;
import com.mycompany.prolab3.veriyapilari.HashTablosu;
import com.mycompany.prolab3.veriyapilari.MergeSort;

public class Simulasyon {

   
    public interface IlerlemeDinleyici {
        void guncelle(int islenen, int toplam, String mesaj);
    }

    public static class HasarKaydi {
        public Yol yol;
        public double etkiSiddeti;

        public HasarKaydi(Yol yol, double etkiSiddeti) {
            this.yol = yol;
            this.etkiSiddeti = etkiSiddeti;
        }
    }

    public static class AtamaKaydi {
        public Mahalle mahalle;
        public int tahliyeNufusu;
        public ToplanmaAlani atananAlan; 
        public int yolMesafesiM;         
        public DinamikDizi<Dugum> rota;  

        public AtamaKaydi(Mahalle mahalle, int tahliyeNufusu, ToplanmaAlani atananAlan,
                          int yolMesafesiM, DinamikDizi<Dugum> rota) {
            this.mahalle = mahalle;
            this.tahliyeNufusu = tahliyeNufusu;
            this.atananAlan = atananAlan;
            this.yolMesafesiM = yolMesafesiM;
            this.rota = rota;
        }
    }

    private static class MahalleTahliye {
        Mahalle mahalle;
        int mahalleIndeks;
        int tahliyeNufusu;

        MahalleTahliye(Mahalle mahalle, int mahalleIndeks, int tahliyeNufusu) {
            this.mahalle = mahalle;
            this.mahalleIndeks = mahalleIndeks;
            this.tahliyeNufusu = tahliyeNufusu;
        }
    }

    public static class DepremSonucu {
        public int depremNo;
        public double enlem;
        public double boylam;
        public double buyukluk;

        public boolean[] yolKapali;
        public DinamikDizi<HasarKaydi> kapananYollar;
        public DinamikDizi<AtamaKaydi> atamalar;
        public boolean[] mahalleIzole;
        public DinamikDizi<Mahalle> izoleMahalleler;
        public DinamikDizi<Yol> kritikYollar;
        public MST.Sonuc dagitimAgi;

       
        public int kapananYolSayisi;
        public int toplamTahliyeNufusu;
        public int yerlestirilenNufus;
        public int yerlestirilemeyenNufus;
        public int toplamAtamaMesafesiM;
        public int izoleMahalleSayisi;
        public int kritikYolSayisi;
        public int dagitimToplamUzunlukM;
        public int dagitimAgacSayisi;

        
        public long izoleMahalleNufusu;
    }

    public VeriOkuyucu veri;
    public Graf graf;


    public HashTablosu<DepremSonucu> depremTablosu;
    public DinamikDizi<DepremSonucu> depremler;

    public int[] yolKapanmaSayisi;
    public int[] yolKritikSayisi;
    public int[] mahalleIzoleSayisi;
    public int[] mahalleYerlestirilemediSayisi;
    public int[] alanDolmaSayisi;

    public int olasiDepremSayisi;
    public long toplamKapanma;
    public long toplamTahliyeNufusu;
    public long toplamYerlestirilemeyenNufus;
    public long toplamIzoleNufus;
    public String enRiskliYol = "-";
    public String enRiskliMahalle = "-";
    public String enCokDolanAlan = "-";
    public String enKotuDeprem = "-";
    public int enKotuDepremNo = -1;
    public DinamikDizi<Yol> guclendirilecekYollar;

    
    public double enlemMin, enlemMax, boylamMin, boylamMax;

    private BFS bfs;
    private DFS dfs;

    public Simulasyon(VeriOkuyucu veri) {
        this.veri = veri;
        int dugumSayisi = veri.dugumler.getBoyut();
        this.graf = new Graf(dugumSayisi);
        for (int i = 0; i < veri.yollar.getBoyut(); i++) {
            this.graf.yolEkle(veri.yollar.getir(i));
        }
        this.bfs = new BFS(graf);
        this.dfs = new DFS(graf);
        sinirlariHesapla();
    }

    private void sinirlariHesapla() {
        enlemMin = Double.MAX_VALUE;
        enlemMax = -Double.MAX_VALUE;
        boylamMin = Double.MAX_VALUE;
        boylamMax = -Double.MAX_VALUE;
        for (int i = 0; i < veri.dugumler.getBoyut(); i++) {
            Dugum d = veri.dugumler.getir(i);
            if (d.enlem < enlemMin) enlemMin = d.enlem;
            if (d.enlem > enlemMax) enlemMax = d.enlem;
            if (d.boylam < boylamMin) boylamMin = d.boylam;
            if (d.boylam > boylamMax) boylamMax = d.boylam;
        }
    }

    public void calistir(IlerlemeDinleyici dinleyici) {
        int yolSayisi = veri.yollar.getBoyut();
        int mahalleSayisi = veri.mahalleler.getBoyut();
        int alanSayisi = veri.alanlar.getBoyut();

        depremTablosu = new HashTablosu<>();
        depremler = new DinamikDizi<>();
        yolKapanmaSayisi = new int[yolSayisi];
        yolKritikSayisi = new int[yolSayisi];
        mahalleIzoleSayisi = new int[mahalleSayisi];
        mahalleYerlestirilemediSayisi = new int[mahalleSayisi];
        alanDolmaSayisi = new int[alanSayisi];
        guclendirilecekYollar = new DinamikDizi<>();

        toplamKapanma = 0;
        toplamTahliyeNufusu = 0;
        toplamYerlestirilemeyenNufus = 0;
        toplamIzoleNufus = 0;

        int n = veri.senaryo.getIzgaraBoyutu();
        double[] buyuklukler = veri.senaryo.getRiskBuyuklukleri();
        int b = buyuklukler.length;
        olasiDepremSayisi = n * n * b;

        int islenen = 0;
        for (int i = 0; i < n; i++) {
            double enlem = (n == 1) ? enlemMin : enlemMin + (enlemMax - enlemMin) * i / (n - 1);
            for (int j = 0; j < n; j++) {
                double boylam = (n == 1) ? boylamMin : boylamMin + (boylamMax - boylamMin) * j / (n - 1);
                for (int k = 0; k < b; k++) {
                    int depremNo = (i * n + j) * b + k + 1;
                    double buyukluk = buyuklukler[k];

                    DepremSonucu sonuc = depremAnaliz(depremNo, enlem, boylam, buyukluk);
                    depremTablosu.ekle(depremNo, sonuc);
                    depremler.ekle(sonuc);

                    toplamKapanma += sonuc.kapananYolSayisi;
                    toplamTahliyeNufusu += sonuc.toplamTahliyeNufusu;
                    toplamYerlestirilemeyenNufus += sonuc.yerlestirilemeyenNufus;
                    toplamIzoleNufus += sonuc.izoleMahalleNufusu;

                    islenen++;
                    if (dinleyici != null) {
                        dinleyici.guncelle(islenen, olasiDepremSayisi,
                                islenen + " / " + olasiDepremSayisi + " olası deprem");
                    }
                }
            }
        }

        
        ozetHesapla();

        
        if (dinleyici != null) {
            dinleyici.guncelle(olasiDepremSayisi, olasiDepremSayisi, "Güçlendirme planı hesaplanıyor...");
        }
        guclendirmePlaniHesapla();

        if (dinleyici != null) {
            dinleyici.guncelle(olasiDepremSayisi, olasiDepremSayisi, "Simülasyon tamamlandı");
        }
    }

    public DepremSonucu depremAnaliz(int depremNo, double enlem, double boylam, double buyukluk) {
        DepremSonucu s = new DepremSonucu();
        s.depremNo = depremNo;
        s.enlem = enlem;
        s.boylam = boylam;
        s.buyukluk = buyukluk;

        int yolSayisi = veri.yollar.getBoyut();
        int mahalleSayisi = veri.mahalleler.getBoyut();
        int alanSayisi = veri.alanlar.getBoyut();
        int depoSayisi = veri.depolar.getBoyut();

        s.yolKapali = new boolean[yolSayisi];
        s.kapananYollar = new DinamikDizi<>();
        for (int i = 0; i < yolSayisi; i++) {
            Yol y = veri.yollar.getir(i);
            double d = Matematik.haversineHesap(enlem, boylam, y.ortaEnlem, y.ortaBoylam);
            double siddet = Matematik.etkiSiddeti(d, buyukluk);
            if (siddet >= y.dayaniklilik) {
                s.yolKapali[y.indeks] = true;
                s.kapananYollar.ekle(new HasarKaydi(y, siddet));
                yolKapanmaSayisi[y.indeks]++;
            }
        }
        s.kapananYolSayisi = s.kapananYollar.getBoyut();

        DinamikDizi<MahalleTahliye> tahliyeListesi = new DinamikDizi<>();
        s.toplamTahliyeNufusu = 0;
        for (int i = 0; i < mahalleSayisi; i++) {
            Mahalle m = veri.mahalleler.getir(i);
            int tahliye = Matematik.tahliyeNufusYuz(buyukluk, enlem, boylam, m);
            s.toplamTahliyeNufusu += tahliye;
            if (tahliye > 0) {
                tahliyeListesi.ekle(new MahalleTahliye(m, i, tahliye));
            }
        }
        MergeSort.sirala(tahliyeListesi, (a, c) -> {
            if (a.tahliyeNufusu != c.tahliyeNufusu) {
                return c.tahliyeNufusu - a.tahliyeNufusu; 
            }
            return a.mahalle.id.compareTo(c.mahalle.id); 
        });

        
        Dijkstra[] alanDijkstra = new Dijkstra[alanSayisi];
        int[] kalanKapasite = new int[alanSayisi];
        int[] yerlesen = new int[alanSayisi];
        for (int a = 0; a < alanSayisi; a++) {
            ToplanmaAlani ta = veri.alanlar.getir(a);
            kalanKapasite[a] = ta.getKapasite();
            yerlesen[a] = 0;
            alanDijkstra[a] = new Dijkstra(graf);
            alanDijkstra[a].hesapla(ta.getDugum().indeks, s.yolKapali);
        }

        s.atamalar = new DinamikDizi<>();
        s.yerlestirilenNufus = 0;
        s.yerlestirilemeyenNufus = 0;
        s.toplamAtamaMesafesiM = 0;

        for (int i = 0; i < tahliyeListesi.getBoyut(); i++) {
            MahalleTahliye mt = tahliyeListesi.getir(i);
            int mDugumIdx = mt.mahalle.dugum.indeks;

            int enIyiAlan = -1;
            int enKisaMesafe = Integer.MAX_VALUE;

            for (int a = 0; a < alanSayisi; a++) {
                if (kalanKapasite[a] < mt.tahliyeNufusu) continue;
                int dist = alanDijkstra[a].getMesafe()[mDugumIdx];
                if (dist == Integer.MAX_VALUE) continue;

                if (dist < enKisaMesafe
                        || (dist == enKisaMesafe && enIyiAlan != -1
                        && veri.alanlar.getir(a).getId().compareTo(veri.alanlar.getir(enIyiAlan).getId()) < 0)) {
                    enKisaMesafe = dist;
                    enIyiAlan = a;
                }
            }

            if (enIyiAlan != -1) {
                ToplanmaAlani secilen = veri.alanlar.getir(enIyiAlan);
                kalanKapasite[enIyiAlan] -= mt.tahliyeNufusu;
                yerlesen[enIyiAlan] += mt.tahliyeNufusu;
                DinamikDizi<Dugum> rota = rotaOlustur(alanDijkstra[enIyiAlan].getOncekiDugum(), mDugumIdx);
                s.atamalar.ekle(new AtamaKaydi(mt.mahalle, mt.tahliyeNufusu, secilen, enKisaMesafe, rota));
                s.yerlestirilenNufus += mt.tahliyeNufusu;
                s.toplamAtamaMesafesiM += enKisaMesafe;
            } else {
                s.atamalar.ekle(new AtamaKaydi(mt.mahalle, mt.tahliyeNufusu, null, -1, null));
                s.yerlestirilemeyenNufus += mt.tahliyeNufusu;
                mahalleYerlestirilemediSayisi[mt.mahalleIndeks]++;
            }
        }

        
        for (int a = 0; a < alanSayisi; a++) {
            if ((long) yerlesen[a] * 10L >= (long) veri.alanlar.getir(a).getKapasite() * 9L) {
                alanDolmaSayisi[a]++;
            }
        }

        bfs.arama(veri.depolar, s.yolKapali);
        boolean[] ulasilabilir = bfs.getZiyaretEdildi();
        s.mahalleIzole = new boolean[mahalleSayisi];
        s.izoleMahalleler = new DinamikDizi<>();
        s.izoleMahalleNufusu = 0;

        for (int i = 0; i < mahalleSayisi; i++) {
            Mahalle m = veri.mahalleler.getir(i);
            if (!ulasilabilir[m.dugum.indeks]) {
                s.mahalleIzole[i] = true;
                s.izoleMahalleler.ekle(m);
                mahalleIzoleSayisi[i]++;
                s.izoleMahalleNufusu += m.nufus; 
            }
        }
        s.izoleMahalleSayisi = s.izoleMahalleler.getBoyut();

       
        s.kritikYollar = dfs.kritikYollariBul(s.yolKapali);
        s.kritikYolSayisi = s.kritikYollar.getBoyut();
        for (int i = 0; i < s.kritikYollar.getBoyut(); i++) {
            yolKritikSayisi[s.kritikYollar.getir(i).indeks]++;
        }

        
        int kullanilanAlanSayisi = 0;
        for (int a = 0; a < alanSayisi; a++) {
            if (yerlesen[a] > 0) kullanilanAlanSayisi++;
        }
        int noktaSayisi = depoSayisi + kullanilanAlanSayisi;
        String[] noktaId = new String[noktaSayisi];
        Dugum[] noktaDugum = new Dugum[noktaSayisi];
        Dijkstra[] noktaDijkstra = new Dijkstra[noktaSayisi];

        int idx = 0;
        for (int d = 0; d < depoSayisi; d++) {
            Depo dp = veri.depolar.getir(d);
            noktaId[idx] = dp.getId();
            noktaDugum[idx] = dp.getDugum();
            noktaDijkstra[idx] = new Dijkstra(graf);
            noktaDijkstra[idx].hesapla(dp.getDugum().indeks, s.yolKapali);
            idx++;
        }
        for (int a = 0; a < alanSayisi; a++) {
            if (yerlesen[a] > 0) {
                ToplanmaAlani ta = veri.alanlar.getir(a);
                noktaId[idx] = ta.getId();
                noktaDugum[idx] = ta.getDugum();
                noktaDijkstra[idx] = alanDijkstra[a];
                idx++;
            }
        }

        DinamikDizi<MST.Kenar> adayKenarlar = new DinamikDizi<>();
        for (int p1 = 0; p1 < noktaSayisi; p1++) {
            int[] mesafeler = noktaDijkstra[p1].getMesafe();
            int[] onceki = noktaDijkstra[p1].getOncekiDugum();
            for (int p2 = p1 + 1; p2 < noktaSayisi; p2++) {
                int hedefIdx = noktaDugum[p2].indeks;
                int dist = mesafeler[hedefIdx];
                if (dist < Integer.MAX_VALUE) {
                    DinamikDizi<Dugum> rota = rotaOlustur(onceki, hedefIdx);
                    adayKenarlar.ekle(new MST.Kenar(
                            noktaDugum[p1], noktaDugum[p2], dist,
                            noktaId[p1], noktaId[p2], p1, p2, rota));
                }
            }
        }

        s.dagitimAgi = MST.krustalHesapla(noktaSayisi, adayKenarlar);
        s.dagitimToplamUzunlukM = s.dagitimAgi.toplamUzunlukMes;
        s.dagitimAgacSayisi = s.dagitimAgi.agacSayisi;

        return s;
    }

   
    private DinamikDizi<Dugum> rotaOlustur(int[] oncekiDugum, int baslangicIdx) {
        DinamikDizi<Dugum> rota = new DinamikDizi<>();
        int suAn = baslangicIdx;
        while (suAn != -1) {
            rota.ekle(veri.dugumler.getir(suAn));
            suAn = oncekiDugum[suAn];
        }
        return rota;
    }

    private void ozetHesapla() {
        int maxKapanma = 0;
        enRiskliYol = "-";
        for (int i = 0; i < veri.yollar.getBoyut(); i++) {
            Yol y = veri.yollar.getir(i);
            int k = yolKapanmaSayisi[y.indeks];
            if (k > maxKapanma || (k == maxKapanma && k > 0 && y.id.compareTo(enRiskliYol) < 0)) {
                maxKapanma = k;
                enRiskliYol = y.id;
            }
        }

      
        int maxIzole = 0;
        enRiskliMahalle = "-";
        for (int i = 0; i < veri.mahalleler.getBoyut(); i++) {
            Mahalle m = veri.mahalleler.getir(i);
            int iz = mahalleIzoleSayisi[i];
            if (iz > maxIzole || (iz == maxIzole && iz > 0 && m.id.compareTo(enRiskliMahalle) < 0)) {
                maxIzole = iz;
                enRiskliMahalle = m.id;
            }
        }

        int maxDolma = 0;
        enCokDolanAlan = "-";
        for (int i = 0; i < veri.alanlar.getBoyut(); i++) {
            ToplanmaAlani ta = veri.alanlar.getir(i);
            int d = alanDolmaSayisi[i];
            if (d > maxDolma || (d == maxDolma && d > 0 && ta.getId().compareTo(enCokDolanAlan) < 0)) {
                maxDolma = d;
                enCokDolanAlan = ta.getId();
            }
        }

        int maxYerlestirilemeyen = 0;
        enKotuDepremNo = -1;
        enKotuDeprem = "-";
        for (int i = 0; i < depremler.getBoyut(); i++) {
            DepremSonucu ds = depremler.getir(i);
            if (ds.yerlestirilemeyenNufus > maxYerlestirilemeyen
                    || (ds.yerlestirilemeyenNufus == maxYerlestirilemeyen
                    && ds.yerlestirilemeyenNufus > 0 && ds.depremNo < enKotuDepremNo)) {
                maxYerlestirilemeyen = ds.yerlestirilemeyenNufus;
                enKotuDepremNo = ds.depremNo;
                enKotuDeprem = String.valueOf(ds.depremNo);
            }
        }
    }

   
    @SuppressWarnings("unchecked")
    private void guclendirmePlaniHesapla() {
        int yolSayisi = veri.yollar.getBoyut();
        int mahalleSayisi = veri.mahalleler.getBoyut();
        int depremSayisi = depremler.getBoyut();
        int maxTur = veri.senaryo.getGuclendirmeSayisi();

        boolean[][] guncelKapali = new boolean[depremSayisi][yolSayisi];
        long[] guncelIzoleNufus = new long[depremSayisi];
        DinamikDizi<Integer>[] kapandigiDepremler = new DinamikDizi[yolSayisi];
        for (int y = 0; y < yolSayisi; y++) {
            kapandigiDepremler[y] = new DinamikDizi<>();
        }

        for (int d = 0; d < depremSayisi; d++) {
            DepremSonucu ds = depremler.getir(d);
            guncelIzoleNufus[d] = ds.izoleMahalleNufusu;
            for (int y = 0; y < yolSayisi; y++) {
                guncelKapali[d][y] = ds.yolKapali[y];
                if (ds.yolKapali[y]) {
                    kapandigiDepremler[y].ekle(d);
                }
            }
        }

        boolean[] secildi = new boolean[yolSayisi];

        for (int tur = 0; tur < maxTur; tur++) {
            long enIyiAzalma = 0;
            int enIyiYol = -1;

            for (int y = 0; y < yolSayisi; y++) {
                if (secildi[y] || kapandigiDepremler[y].getBoyut() == 0) continue;

                long azalma = 0;
                DinamikDizi<Integer> etkilenenler = kapandigiDepremler[y];
                for (int k = 0; k < etkilenenler.getBoyut(); k++) {
                    int dIdx = etkilenenler.getir(k);
                    if (guncelIzoleNufus[dIdx] == 0) continue;

                    guncelKapali[dIdx][y] = false;
                    long yeniIzole = izoleNufusHesapla(guncelKapali[dIdx], mahalleSayisi);
                    guncelKapali[dIdx][y] = true;

                    azalma += (guncelIzoleNufus[dIdx] - yeniIzole);
                }

                if (azalma > enIyiAzalma
                        || (azalma == enIyiAzalma && azalma > 0
                        && veri.yollar.getir(y).id.compareTo(veri.yollar.getir(enIyiYol).id) < 0)) {
                    enIyiAzalma = azalma;
                    enIyiYol = y;
                }
            }

            if (enIyiAzalma <= 0 || enIyiYol == -1) {
                break;
            }

            secildi[enIyiYol] = true;
            guclendirilecekYollar.ekle(veri.yollar.getir(enIyiYol));

            DinamikDizi<Integer> etkilenenler = kapandigiDepremler[enIyiYol];
            for (int k = 0; k < etkilenenler.getBoyut(); k++) {
                int dIdx = etkilenenler.getir(k);
                guncelKapali[dIdx][enIyiYol] = false;
                if (guncelIzoleNufus[dIdx] > 0) {
                    guncelIzoleNufus[dIdx] = izoleNufusHesapla(guncelKapali[dIdx], mahalleSayisi);
                }
            }
        }
    }

    private long izoleNufusHesapla(boolean[] yolKapali, int mahalleSayisi) {
        bfs.arama(veri.depolar, yolKapali);
        boolean[] ulasilabilir = bfs.getZiyaretEdildi();
        long toplam = 0;
        for (int i = 0; i < mahalleSayisi; i++) {
            Mahalle m = veri.mahalleler.getir(i);
            if (!ulasilabilir[m.dugum.indeks]) {
                toplam += m.nufus;
            }
        }
        return toplam;
    }
}