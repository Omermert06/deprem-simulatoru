package com.mycompany.prolab3.model;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author omerm
 */
public class Dugum {
    public String id;
    public double enlem;
    public double boylam;
    public int indeks;
    
    public Dugum(String id, double enlem, double boylam, int indeks){
        this.id = id;
        this.enlem = enlem;
        this.boylam = boylam;
        this.indeks = indeks;
    }
    
    public String getId(){
        return this.id;
    }
    
    public double getEnlem(){
        return this.enlem;
    }
    
    public double getBoylam(){
        return this.boylam;
    }
    
    public int getIndeks(){
        return this.indeks;
    }
    
}
