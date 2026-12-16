/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.veriyapilari.DinamikDizi;

/**
 *
 * @author omerm
 */
public class Minheap {

    public static class Eleman {

        public int dugum;
        public int mesafe;

        public Eleman(int dugum, int mesafe) {
            this.dugum = dugum;
            this.mesafe = mesafe;
        }
    }
    private Eleman[] Heap;
    private int boyut;
    private int kapasite;

    public Minheap(int kapasite) {
        this.kapasite = kapasite;
        this.boyut = 0;
        this.Heap = new Eleman[kapasite];
    }

    public void ekle(int dugum, int mesafe) {
        if (boyut >= kapasite) {
            genislet();
        }
        Heap[boyut] = new Eleman(dugum, mesafe);
        int i = boyut;
        boyut++;
        while (i > 0) {
            int baba = (i - 1) / 2;
            if (Heap[i].mesafe < Heap[baba].mesafe) {
                takas(i, baba);
                i = baba;
            } else {
                break;
            }
        }
    }

    public Eleman cikar() {
        Eleman min = Heap[0];
        Heap[0] = Heap[boyut - 1];
        Heap[boyut - 1] = null;
        boyut--;
        int i = 0;

        while (true) {
            int sol = 2 * i + 1;
            int sag = 2 * i + 2;
            int enKucuk = i;

            if (sol < boyut && Heap[sol].mesafe < Heap[enKucuk].mesafe) {
                enKucuk = sol;
            }
            if (sag < boyut && Heap[sag].mesafe < Heap[enKucuk].mesafe) {
                enKucuk = sag;
            }
            if (enKucuk != i) {
                takas(i, enKucuk);
                i = enKucuk;
            } else {
                break;
            }
        }
        return min;
    }

    private void genislet() {
        Eleman[] yeniVeriler = new Eleman[Heap.length * 2];

        for (int i = 0; i < boyut; i++) {
            yeniVeriler[i] = Heap[i];
        }
        Heap = yeniVeriler;
        kapasite = Heap.length;
    }

    private void takas(int a, int b) {
        Eleman gecici = Heap[a];
        Heap[a] = Heap[b];
        Heap[b] = gecici;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public void temizle() {
        boyut = 0;
    }

}
