/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.model;

/**
 *
 * @author omerm
 */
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
