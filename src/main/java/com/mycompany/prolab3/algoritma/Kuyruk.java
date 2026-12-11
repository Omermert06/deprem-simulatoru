package com.mycompany.prolab3.algoritma;
       
public class Kuyruk {
    private int[] veriler;
    private int on;
    private int arka;
    private int boyut;
    private int kapasite;

    public Kuyruk(int kapasite) {
        this.kapasite = kapasite;
        this.veriler = new int[kapasite];
        this.on = 0;
        this.arka = -1;
        this.boyut = 0;
    }

    public void ekle(int eleman) {
        if (doluMu()) {
            throw new IllegalStateException("Kuyruk Dolu (Overflow)");
        }
        arka = (arka + 1) % kapasite;
        veriler[arka] = eleman;
        boyut++;
    }

    public int cikar() {
        if (bosMu()) {
            throw new IllegalStateException("Kuyruk Bos (Underflow)");
        }
        int eleman = veriler[on];
        on = (on + 1) % kapasite;
        boyut--;
        return eleman;
    }

    public int enBas() {
        if (bosMu()) {
            throw new IllegalStateException("Kuyruk Bos");
        }
        return veriler[on];
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public boolean doluMu() {
        return boyut == kapasite;
    }

    public void temizle() {
        this.on = 0;
        this.arka = -1;
        this.boyut = 0;
    }
}