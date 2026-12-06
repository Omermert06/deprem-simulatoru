/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.model;

/**
 *
 * @author omerm
 */
public class Depo {
    String id;
    String ad;
    Dugum dugum;
    
    public Depo(String id, String ad, Dugum dugum){
        this.ad = ad;
        this.id = id;
        this.dugum = dugum;
    }
    
    public String getId(){
        return this.id;
    }
    
    public String getAd(){
         return this.ad;
     }
    
    public Dugum getDugum(){
         return this.dugum;
     }
}
