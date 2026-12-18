package com.mycompany.prolab3.veriyapilari;

public class BagliListe <T> {
    private ListeDugumu<T> bas;
    private ListeDugumu<T> son;
    int boyut;
    
    public BagliListe(){
        this.bas = null;
        this.son = null;
        boyut = 0;
    }
    public static class ListeDugumu <T>{
       public T veri;
       public ListeDugumu<T> sonraki;
       
       public ListeDugumu(T veri){
           this.veri = veri;
           this.sonraki = null;
       }
    }
    
    public void ekle(T eleman){
        ListeDugumu <T> yeni = new ListeDugumu(eleman);
        if(bas == null){
            bas = yeni;
            son = yeni;
            boyut++;
        }else{
            son.sonraki = yeni;
            son = yeni;
            boyut++;
        }
    }
    
    public ListeDugumu <T> basGetir(){
        return bas;
    }
    
    public int boyutGetir(){
        return boyut;
    }
}
