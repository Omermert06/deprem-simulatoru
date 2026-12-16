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
public class Dijkstra {

    private Graf graf;
    private int[] mesafe;
    private int[] oncekiDugum;

    public Dijkstra(Graf graf) {
        this.graf = graf;
        this.mesafe = new int[graf.getDugumSayisi()];
        this.oncekiDugum = new int[graf.getDugumSayisi()];
    }

    public void hesapla(int baslangic, boolean[] yolKapali) {
        for (int i = 0; i < graf.getDugumSayisi(); i++) {
            mesafe[i] = Integer.MAX_VALUE;
            oncekiDugum[i] = -1;
        }
        mesafe[baslangic] = 0;
        Minheap heap = new Minheap(graf.getDugumSayisi());
        heap.ekle(baslangic, 0);
        while (!heap.bosMu()) {
            Minheap.Eleman mevcut = heap.cikar();
            int u = mevcut.dugum;

            if (mevcut.mesafe > mesafe[u]) {
                continue;
            }
            BagliListe.ListeDugumu<Yol> suan = graf.getKomsular(u).basGetir();
            while (suan != null) {
                Yol yol = suan.veri;
                if (!yolKapali[yol.indeks]) {
                    int v = (yol.dugum1.indeks == u) ? yol.dugum2.indeks : yol.dugum1.indeks;
                    int yeni_mesafe = mesafe[u] + yol.uzunlukM;
                    if (yeni_mesafe < mesafe[v]) {
                        mesafe[v] = yeni_mesafe;
                        oncekiDugum[v] = u;
                        heap.ekle(v, yeni_mesafe);
                    }
                }
                suan = suan.sonraki;
            }
        }
    }

    public int[] getMesafe() {
        return this.mesafe;
    }

    public int[] getOncekiDugum() {
        return oncekiDugum;
    }

}
