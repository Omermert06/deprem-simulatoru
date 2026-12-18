package com.mycompany.prolab3.model;

public class ToplanmaAlani {
    String id;
    String ad;
    int kapasite;
    Dugum dugum;
    
    public ToplanmaAlani(String id, String ad, int kapasite, Dugum dugum){
        this.id = id;
        this.ad = ad;
        this.kapasite = kapasite;
        this.dugum = dugum;
    }
    
      public String getId(){
        return this.id;
    }
      
       public String getAd(){
         return this.ad;
     }
       
       public int getKapasite(){
           return this.kapasite;
       }
       
       public Dugum getDugum(){
         return this.dugum;
     }
}
