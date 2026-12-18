package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.model.*;
import com.mycompany.prolab3.veriyapilari.*;

public class BFS {

    private boolean[] ziyaretEdildi;
    private Graf graf;
    private Kuyruk kuyruk;

    public BFS(Graf graf) {
        this.graf = graf;
        this.ziyaretEdildi = new boolean[graf.getDugumSayisi()];
        this.kuyruk = new Kuyruk(graf.getDugumSayisi());
    }

    public void arama(DinamikDizi<Depo> depolar, boolean[] yolKapali) {
        kuyruk.temizle();
        for (int i = 0; i < graf.getDugumSayisi(); i++) {
            ziyaretEdildi[i] = false;
        }
        for (int i = 0; i < depolar.getBoyut(); i++) {
            int depoId = depolar.getir(i).getDugum().indeks;
            if (!ziyaretEdildi[depoId]) {
                ziyaretEdildi[depoId] = true;
                kuyruk.ekle(depoId);
            }
        }
        while (!kuyruk.bosMu()) {
            int u = kuyruk.cikar();
            BagliListe.ListeDugumu<Yol> suan = graf.getKomsular(u).basGetir();
            while (suan != null) {
                Yol yol = suan.veri;
                if (!yolKapali[yol.indeks]) {
                    int v = (yol.dugum1.indeks == u) ? yol.dugum2.indeks : yol.dugum1.indeks;
                    if (!ziyaretEdildi[v]) {
                        ziyaretEdildi[v] = true;
                        kuyruk.ekle(v);
                    }
                }
                suan = suan.sonraki;
            }
        }
    }

    public boolean[] getZiyaretEdildi() {
        return ziyaretEdildi;
    }

}
