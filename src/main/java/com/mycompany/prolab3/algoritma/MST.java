package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.veriyapilari.*;
import com.mycompany.prolab3.model.*;

public class MST {

    public static class Kenar {

        public Dugum kaynak;
        public Dugum hedef;
        public int mesafe;
        public String kaynakId;
        public String hedefId;
        public DinamikDizi<Dugum> rota;
        public int u;
        public int v;

        public Kenar(Dugum kaynak, Dugum hedef, int mesafe, String kaynakId, String hedefId, int u, int v, DinamikDizi<Dugum> rota) {
            this.kaynak = kaynak;
            this.hedef = hedef;
            this.mesafe = mesafe;
            this.kaynakId = kaynakId;
            if (kaynakId.compareTo(hedefId) <= 0) {
                this.kaynakId = kaynakId;
                this.hedefId = hedefId;
            } else {
                this.kaynakId = hedefId;
                this.hedefId = kaynakId;
            }
            this.u = u;
            this.v = v;
            this.rota = rota;
        }
    }


    public static class Sonuc {

        public DinamikDizi<Kenar> kenarlar;
        public int toplamUzunlukMes;
        public int agacSayisi;

        public Sonuc(DinamikDizi<Kenar> kenarlar, int toplamUzunlukMes, int agacSayisi) {
            this.kenarlar = kenarlar;
            this.toplamUzunlukMes = toplamUzunlukMes;
            this.agacSayisi = agacSayisi;
        }
    }

    public static Sonuc krustalHesapla(int noktaSayisi, DinamikDizi<Kenar> adayKenarlar) {
        MergeSort.sirala(adayKenarlar, (a, b) -> a.mesafe - b.mesafe);
        UnionFind uf = new UnionFind(noktaSayisi);
        DinamikDizi<Kenar> secilenler = new DinamikDizi<>();
        int toplamUzunluk = 0;
        int agacSayisi = noktaSayisi;
        for (int i = 0; i < adayKenarlar.getBoyut(); i++) {
            Kenar k = adayKenarlar.getir(i);
            if (uf.birlestir(k.u, k.v)) {
                secilenler.ekle(k);
                toplamUzunluk += k.mesafe;
                agacSayisi--;
            }

        }
        return new Sonuc(secilenler, toplamUzunluk, agacSayisi);
    }
}
