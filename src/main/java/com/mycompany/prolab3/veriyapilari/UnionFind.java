package com.mycompany.prolab3.veriyapilari;

public class UnionFind {
    private int[] ebeveyn;
    private int[] derece;

    public UnionFind(int n) {
        ebeveyn = new int[n];
        derece = new int[n];
        for (int i = 0; i < n; i++) {
            ebeveyn[i] = i;
            derece[i] = 0;
        }
    }

    public int bul(int x) {
        if (ebeveyn[x] != x) {
            ebeveyn[x] = bul(ebeveyn[x]);
        }
        return ebeveyn[x];
    }

    public boolean birlestir(int a, int b) {
        int kokA = bul(a);
        int kokB = bul(b);
        if (kokA == kokB) {
            return false; // zaten bağlı (döngü oluşur)
        }
        if (derece[kokA] < derece[kokB]) {
            ebeveyn[kokA] = kokB;
        } else if (derece[kokA] > derece[kokB]) {
            ebeveyn[kokB] = kokA;
        } else {
            ebeveyn[kokB] = kokA;
            derece[kokA]++;
        }
        return true;
    }
}