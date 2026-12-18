package com.mycompany.prolab3.model;

public class Yol {
    public String id;
    public Dugum dugum1, dugum2;
    public int uzunlukM;
    public double dayaniklilik;
    public double ortaEnlem, ortaBoylam;
    public int indeks;
    
    public Yol(String id, 
            Dugum dugum1, 
            Dugum dugum2, 
            int uzunlukM, 
            double dayaniklilik,  
            int indeks){
        this.id = id;
        this.dugum1 = dugum1;
        this.dugum2 = dugum2;
        this.uzunlukM = uzunlukM;
        this.dayaniklilik = dayaniklilik;
        this.ortaEnlem = (dugum1.enlem + dugum2.enlem) / 2.0;
        this.ortaBoylam = (dugum1.boylam + dugum2.boylam) / 2.0;
        this.indeks = indeks;
    }
    
}
