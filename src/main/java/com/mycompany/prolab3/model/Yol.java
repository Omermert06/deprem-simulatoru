/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.model;

/**
 *
 * @author omerm
 */
public class Yol {
    String id;
    Dugum dugum1, dugum2;
    int uzunlukM;
    double dayaniklilik;
    double ortaEnlem, ortaBoylam;
    int indeks;
    
    public Yol(String id, 
            Dugum dugum1, 
            Dugum dugum2, 
            int uzunlukM, 
            int dayaniklilik, 
            double ortaEnlem, 
            double ortaBoylam, 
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
