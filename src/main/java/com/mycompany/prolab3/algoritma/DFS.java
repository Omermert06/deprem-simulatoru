/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.model.*;
import com.mycompany.prolab3.veriyapilari.*;

/**
 *
 * @author omerm
 */
public class DFS {

    private Graf graf;
    private Yigit yigit;
    private int[] kesif;
    private int[] enDusuk;
    private int[] ebeveyn;
    private Yol[] gelenYol;
    private BagliListe.ListeDugumu<Yol>[] siradakiKomsu;

    public DFS(Graf graf) {
        this.graf = graf;
        this.kesif = new int[graf.getDugumSayisi()];
        this.enDusuk = new int[graf.getDugumSayisi()];
        this.ebeveyn = new int[graf.getDugumSayisi()];
        this.gelenYol = new Yol[graf.getDugumSayisi()];
        this.yigit = new Yigit(graf.getDugumSayisi());
        this.siradakiKomsu = new BagliListe.ListeDugumu[graf.getDugumSayisi()];
    }

    public DinamikDizi<Yol> kritikYollariBul(boolean[] yolKapali) {
        int n = graf.getDugumSayisi();
        for (int i = 0; i < n; i++) {
            kesif[i] = 0;
            enDusuk[i] = 0;
            ebeveyn[i] = -1;
            gelenYol[i] = null;
            siradakiKomsu[i] = null;
        }
        yigit.temizle();
        int zaman = 0;
        DinamikDizi<Yol> kritikYollar = new DinamikDizi<>();

        for (int bas = 0; bas < n; bas++) {
            if (kesif[bas] != 0) {
                continue;
            }

            kesif[bas] = enDusuk[bas] = ++zaman;
            siradakiKomsu[bas] = graf.getKomsular(bas).basGetir();
            yigit.ekle(bas);

            while (!yigit.bosMu()) {
                int u = yigit.tepeGetir();

                if (siradakiKomsu[u] != null) {
                    Yol yol = siradakiKomsu[u].veri;
                    siradakiKomsu[u] = siradakiKomsu[u].sonraki;

                    if (yolKapali[yol.indeks]) {
                        continue;
                    }

                    int v = (yol.dugum1.indeks == u) ? yol.dugum2.indeks : yol.dugum1.indeks;

                    if (kesif[v] == 0) {
                        ebeveyn[v] = u;
                        gelenYol[v] = yol;
                        kesif[v] = enDusuk[v] = ++zaman;
                        siradakiKomsu[v] = graf.getKomsular(v).basGetir();
                        yigit.ekle(v);
                    } else if (v != ebeveyn[u]) {
                        if (kesif[v] < enDusuk[u]) {
                            enDusuk[u] = kesif[v];
                        }
                    }
                } else {
                    yigit.cikar();
                    int p = ebeveyn[u];
                    if (p != -1) {
                        if (enDusuk[u] < enDusuk[p]) {
                            enDusuk[p] = enDusuk[u];
                        }
                        if (enDusuk[u] > kesif[p]) {
                            kritikYollar.ekle(gelenYol[u]);
                        }
                    }
                }
            }
        }
        return kritikYollar;
    }
}
