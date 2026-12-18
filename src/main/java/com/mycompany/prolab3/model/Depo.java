package com.mycompany.prolab3.model;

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
