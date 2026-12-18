package com.mycompany.prolab3.model;

public class Senaryo {
    String senaryoAdi;
    int izgaraBoyutu;
    double[] riskBuyuklukleri;
    int guclendirmeSayisi;

    public Senaryo(String senaryoAdi, 
            int izgaraBoyutu, 
            double[] riskBuyuklukleri, 
            int guclendirmeSayisi){
        this.senaryoAdi = senaryoAdi;
        this.izgaraBoyutu = izgaraBoyutu;
        this.guclendirmeSayisi = guclendirmeSayisi;
        this.riskBuyuklukleri = riskBuyuklukleri;
    }
  
    public String getSenaryoAdi(){
        return this.senaryoAdi;
    }
    
    public int getIzgaraBoyutu(){
        return this.izgaraBoyutu;
    }
    
    public double[] getRiskBuyuklukleri(){
        return this.riskBuyuklukleri;
    }
    
    public int getGuclendirmeSayisi(){
        return this.guclendirmeSayisi;
    }
}
