package com.mycompany.prolab3.model;

public class Mahalle {

    public String id;
    public String ad;
    public int nufus;
    public Dugum dugum;

    public Mahalle(String id, String ad, int nufus, Dugum dugum) {
        this.id = id;
        this.ad = ad;
        this.nufus = nufus;
        this.dugum = dugum;
    }

    public String getId() {
        return this.id;
    }

    public String getAd() {
        return this.ad;
    }

    public int getNufus() {
        return this.nufus;
    }

    public Dugum getDugum() {
        return this.dugum;
    }

}
