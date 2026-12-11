package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.model.Dugum;
import com.mycompany.prolab3.model.Yol;
import com.mycompany.prolab3.veriyapilari.BagliListe;

public class Graf {
    private int dugumSayisi;
    private BagliListe<Yol>[] komsuluklar;

    @SuppressWarnings("unchecked")
    public Graf(int dugumSayisi) {
        this.dugumSayisi = dugumSayisi;
        this.komsuluklar = new BagliListe[dugumSayisi];
        for (int i = 0; i < dugumSayisi; i++) {
            this.komsuluklar[i] = new BagliListe<>();
        }
    }

    public void yolEkle(Yol yol) {
        komsuluklar[yol.dugum1.indeks].ekle(yol);
        komsuluklar[yol.dugum2.indeks].ekle(yol);
    }

    public BagliListe<Yol> getKomsular(int dugumIndeks) {
        return komsuluklar[dugumIndeks];
    }

    public int getDugumSayisi() {
        return dugumSayisi;
    }

    public static Dugum digerUc(Yol yol, Dugum dugum) {
        return (yol.dugum1 == dugum) ? yol.dugum2 : yol.dugum1;
    }
}