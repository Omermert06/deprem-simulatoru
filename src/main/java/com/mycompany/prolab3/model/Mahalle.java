/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.model;

/**
 *
 * @author omerm
 */
public class Mahalle {
    String id;
    String ad;
    int nufus;
    Dugum dugum;
    
    public Mahalle(String id, String ad, int nufus, Dugum dugum){
        this.id = id;
        this.ad = ad;
        this.nufus = nufus;
        this.dugum = dugum;
    }
    
     public String getId(){
        return this.id;
    }
     
     public String getAd(){
         return this.ad;
     }
     
     public int getNufus(){
         return this.nufus;
     }
     
     public Dugum getDugum(){
         return this.dugum;
     }
     
}
