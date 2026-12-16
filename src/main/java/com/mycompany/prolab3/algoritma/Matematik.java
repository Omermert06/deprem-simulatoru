/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.algoritma;

import com.mycompany.prolab3.model.Mahalle;

/**
 *
 * @author omerm
 */
public class Matematik {

    public static double haversineHesap(double enlem1, double boylam1, double enlem2, double boylam2) {
        double enlemRad1 = Math.round(enlem1);
        double enlemRad2 = Math.round(enlem2);
        double boylamRad1 = Math.round(boylam1);
        double boylamRad2 = Math.round(boylam2);

        double kusUcusuMes = 2 * 6371.0 * Math.asin(Math.sqrt(
                Math.pow(Math.sin((enlemRad2 - enlemRad1) / 2.0), 2)
                + Math.cos(enlemRad1) * Math.cos(enlemRad2)
                * Math.pow(Math.sin((boylamRad2 - boylamRad1) / 2.0), 2)
        ));
        return kusUcusuMes;
    }

    public static double etkiSiddeti(double kmesafe, double depremBuyukluk) {
        return depremBuyukluk - Math.log10(1 + kmesafe) / Math.log(2);
    }

    public static int tahliyeNufusYuz(double depremBuyukluk, double depEnlem, double depBoylam, Mahalle mahalle) {
        double kmUzaklik = haversineHesap(mahalle.dugum.enlem, mahalle.dugum.boylam, depEnlem, depBoylam);
        double etkisiddet = etkiSiddeti(kmUzaklik, depremBuyukluk);
        if (etkisiddet >= 6.0) {
            return mahalle.nufus;
        } else if (etkisiddet < 6.0 && etkisiddet >= 5.0) {
            return mahalle.nufus * (60 / 100);
        } else if (etkisiddet < 5.0 && etkisiddet >= 4.0) {
            return mahalle.nufus * (30 / 100);
        } else if (etkisiddet < 4.0) {
            return 0;
        }
        return 0;
    }
}
