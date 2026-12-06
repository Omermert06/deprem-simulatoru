/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.veriyapilari;

/**
 *
 * @author omerm
 */
public class DinamikDizi <T>{
    private Object[] veriler;
    private int boyut;
            
        public DinamikDizi(Object[] veriler, int boyut){
            this.boyut = boyut;
            this.veriler = veriler;
            }
        
        private void genislet(){
            Object[] yeniVeriler = new Object[veriler.length * 2];
            
            for(int i = 0; i < boyut ; i++){
                yeniVeriler[i] = veriler[i];
            }
        }
        
        private void ekle(T eleman){
            if(boyut == veriler.length){
                genislet();
            }
            veriler[boyut] = eleman;
            boyut++;
        }
        
        private T getir(int indeks){
            if(indeks < 0 || indeks >= boyut){
                throw new IndexOutOfBoundsException("Geçersiz indeks: " + indeks);
            }
            return (T) veriler[indeks];
        }
        
        public void ayarla(int indeks, T eleman){
            if(indeks < 0 || indeks >= boyut){
                throw new IndexOutOfBoundsException("Geçersiz indeks: " + indeks);
            }            
            veriler[indeks] = eleman;
        }
        
        public int getBoyut(){
            return this.boyut;
        }
        
        public boolean bosMu(){
            return boyut == 0;
        }
        
        public void temizle(){
            for(int i = 0; i < boyut; i++){
                veriler[i] = null;
            }
            boyut = 0;
        }
     
}
