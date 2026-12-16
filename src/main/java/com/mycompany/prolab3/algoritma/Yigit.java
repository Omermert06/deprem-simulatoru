/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.algoritma;

/**
 *
 * @author omerm
 */
public class Yigit {

    private int[] veriler;
    private int tepe;
    private int kapasite;

    public Yigit(int kapasite) {
        this.kapasite = kapasite;
        veriler = new int[kapasite];
        this.tepe = -1;
    }

    public void ekle(int eleman) {
        if (doluMu()) {
            int[] yeni = new int[veriler.length * 2];
            for (int i = 0; i < veriler.length; i++) {
                yeni[i] = veriler[i];
            }
            veriler = yeni;
            kapasite = veriler.length;
        }
        tepe++;
        veriler[tepe] = eleman;
    }

    public int cikar() {
        if (bosMu()) {
            throw new IllegalStateException("Kuyruk Bos (Underflow)");
        }
        int eleman = veriler[tepe];
        tepe--;
        return eleman;
    }

    public int boyut() {
        return tepe + 1;
    }

    public boolean bosMu() {
        return tepe == -1;
    }

    public boolean doluMu() {
        return boyut() == kapasite;
    }

    public int tepeGetir() {
        return veriler[tepe];
    }

    public void temizle() {

    }

}
