/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.veriyapilari;

/**
 *
 * @author omerm
 */
public class HashTablosu<V> {

    private String[] anahtarlar;
    private Object[] degerler;
    private int kapasite;
    private int elemanSayisi;

    public HashTablosu(String[] anahtarlar, Object[] degerler, int kapasite, int elemanSayisi) {
        this.kapasite = 53;
        this.anahtarlar = new String[kapasite];
        this.degerler = new Object[kapasite];
        this.elemanSayisi = 0;
    }

    private int hashFonksiyonu(String anahtar, int mod) {
        long h = 0;

        for (int i = 0; i < anahtar.length(); i++) {
            h = (h * 31 + anahtar.charAt(i)) % mod;
        }
        return (int) (h % mod);
    }

    private boolean asalMi(int n) {
        if (n <= 1) {
            return false;
        }

        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

    private int sonrakiAsal(int sayi) {

        while (!asalMi(sayi)) {
            if (sayi % 2 == 0) {
                sayi++;
            } else {
                sayi += 2;
            }
        }
        return sayi;
    }
    
    private void genislet(){
            int yeniKapasite = sonrakiAsal(kapasite * 2 + 1);
            String[] yeniAnahtarlar = new String[yeniKapasite];
            Object[] yeniDegerler = new Object[yeniKapasite];
            
            for(int i = 0; i < kapasite; i++){              
                if(anahtarlar[i] != null){
                    int yeniIndeks = hashFonksiyonu(anahtarlar[i],yeniKapasite);
                    while(yeniAnahtarlar[yeniIndeks] != null){
                        yeniIndeks = (yeniIndeks + 1) % yeniKapasite;        
                    }
                        yeniAnahtarlar[yeniIndeks] = anahtarlar[i];
                        yeniDegerler[yeniIndeks] = degerler[i];
                }
            }
            kapasite = yeniKapasite;
            degerler = yeniDegerler;
            anahtarlar = yeniAnahtarlar;
        }

    public int boyut() {
        return anahtarlar.length;
    }
    
    public boolean icerirMi(String anahtar){
        int indeks = hashFonksiyonu(anahtar, kapasite);
        while (anahtarlar[indeks] != null) {
        if (anahtarlar[indeks].equals(anahtar)) {
            return true;
        }
        indeks = (indeks + 1) % kapasite;
    }
    return false;
    }
    
    public void ekle(String anahtar, V deger){
        int indeks = hashFonksiyonu(anahtar, kapasite);
        
        while(anahtarlar[indeks] != null){
            if(anahtarlar[indeks].equals(deger)){
                anahtarlar[indeks] = anahtar;
            }
            else{
                indeks = (indeks + 1) % kapasite;
            }
            anahtarlar[indeks] = anahtar;
            degerler[indeks] = deger;
            elemanSayisi++;
            if ((double) elemanSayisi / kapasite > 0.7) {
                genislet();
            }
        }
    }
    
        public V getir(String anahtar) {
    int indeks = hashFonksiyonu(anahtar, kapasite);
    while (anahtarlar[indeks] != null) {
        if (anahtarlar[indeks].equals(anahtar)) {
            return (V) degerler[indeks];
        }
        indeks = (indeks + 1) % kapasite;
    }
    return null;
}
    
    public V getir(int anahtar){
        return getir(String.valueOf(anahtar));
    }
   
}
