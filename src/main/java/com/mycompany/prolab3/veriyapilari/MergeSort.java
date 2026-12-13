package com.mycompany.prolab3.veriyapilari;

public class MergeSort {

    public interface Karsilastirici<T> {
        int karsilastir(T a, T b);
    }

    public static <T> void sirala(DinamikDizi<T> liste, Karsilastirici<T> k) {
        int n = liste.getBoyut();
        if (n <= 1) return;
        Object[] gecici = new Object[n];
        mergeSort(liste, gecici, 0, n - 1, k);
    }

    private static <T> void mergeSort(DinamikDizi<T> liste, Object[] gecici, int sol, int sag, Karsilastirici<T> k) {
        if (sol >= sag) return;
        int orta = sol + (sag - sol) / 2;
        mergeSort(liste, gecici, sol, orta, k);
        mergeSort(liste, gecici, orta + 1, sag, k);
        birlestir(liste, gecici, sol, orta, sag, k);
    }

    @SuppressWarnings("unchecked")
    private static <T> void birlestir(DinamikDizi<T> liste, Object[] gecici, int sol, int orta, int sag, Karsilastirici<T> k) {
        int i = sol;
        int j = orta + 1;
        int t = sol;

        while (i <= orta && j <= sag) {
            T a = liste.getir(i);
            T b = liste.getir(j);
            if (k.karsilastir(a, b) <= 0) {
                gecici[t++] = a;
                i++;
            } else {
                gecici[t++] = b;
                j++;
            }
        }
        while (i <= orta) {
            gecici[t++] = liste.getir(i++);
        }
        while (j <= sag) {
            gecici[t++] = liste.getir(j++);
        }
        for (int x = sol; x <= sag; x++) {
            liste.ayarla(x, (T) gecici[x]);
        }
    }
}