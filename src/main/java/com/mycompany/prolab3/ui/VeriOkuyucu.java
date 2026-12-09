/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab3.ui;

import com.mycompany.prolab3.model.*;
import com.mycompany.prolab3.veriyapilari.*;
import java.io.IOException;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author omerm
 */
public class VeriOkuyucu {

    public Senaryo senaryo;
    public HashTablosu<Dugum> dugumTablosu;
    public HashTablosu<Yol> yolTablosu;
    public HashTablosu<Mahalle> mahalleTablosu;
    public HashTablosu<ToplanmaAlani> alanTablosu;
    public HashTablosu<Depo> depoTablosu;

    public DinamikDizi<Dugum> dugumler;
    public DinamikDizi<Yol> yollar;
    public DinamikDizi<Mahalle> mahalleler;
    public DinamikDizi<ToplanmaAlani> alanlar;
    public DinamikDizi<Depo> depolar;

    public void oku(String klasorYolu) throws IOException {

        dugumTablosu = new HashTablosu<>();
        yolTablosu = new HashTablosu<>();
        mahalleTablosu = new HashTablosu<>();
        alanTablosu = new HashTablosu<>();
        depoTablosu = new HashTablosu<>();

        dugumler = new DinamikDizi<>();
        yollar = new DinamikDizi<>();
        mahalleler = new DinamikDizi<>();
        alanlar = new DinamikDizi<>();
        depolar = new DinamikDizi<>();

        senaryoOku(new File(klasorYolu, "senaryo.txt"));
        dugumleriOku(new File(klasorYolu, "dugumler.csv"));
        yollariOku(new File(klasorYolu, "yollar.csv"));
        mahalleleriOku(new File(klasorYolu, "mahalleler.csv"));
        alanlariOku(new File(klasorYolu, "toplanma_alanlari.csv"));
        depolariOku(new File(klasorYolu, "depolar.csv"));
    }

    private void senaryoOku(File dosya) throws IOException {
        String senaryoad = null;
        int izgaraboyut = 0;
        double[] riskbuyuklukleri = null;
        int guclendirmesayisi = 0;

        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            String[] parcalar;
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                parcalar = satir.split("=");

                switch (parcalar[0]) {
                    case "senaryo_adi":
                        senaryoad = parcalar[1];
                        break;
                    case "izgara_boyutu":
                        izgaraboyut = Integer.parseInt(parcalar[1]);
                        break;
                    case "risk_buyuklukleri":
                        String[] parcaparca;
                        parcaparca = parcalar[1].split(",");
                        riskbuyuklukleri = new double[parcaparca.length];
                        for (int i = 0; i < parcaparca.length; i++) {
                            riskbuyuklukleri[i] = Double.parseDouble(parcaparca[i]);
                        }
                        break;
                    case "guclendirme_sayisi":
                        guclendirmesayisi = Integer.parseInt(parcalar[1]);
                        break;
                    default:
                        break;
                }
            }
            senaryo = new Senaryo(senaryoad, izgaraboyut, riskbuyuklukleri, guclendirmesayisi);
        }
    }

    private void dugumleriOku(File dosya) throws IOException {
        String id = null;
        double enlem = 0.0;
        double boylam = 0.0;
        int index = 0;

        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            String[] parcalar;
            okuyucu.readLine();
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                parcalar = satir.split(";");
                id = parcalar[0];
                enlem = Double.parseDouble(parcalar[1]);
                boylam = Double.parseDouble(parcalar[2]);
                Dugum d = new Dugum(id, enlem, boylam, index);
                dugumler.ekle(d);
                dugumTablosu.ekle(id, d);
                index++;
            }
        }
    }

    private void yollariOku(File dosya) throws IOException {
        int index = 0;
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            okuyucu.readLine();
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                String id = parcalar[0].trim();
                Dugum d1 = dugumTablosu.getir(parcalar[1].trim());
                Dugum d2 = dugumTablosu.getir(parcalar[2].trim());
                int uzunlukM = Integer.parseInt(parcalar[3].trim());
                double dayaniklilik = Double.parseDouble(parcalar[4].trim());
                Yol y = new Yol(id, d1, d2, uzunlukM, dayaniklilik, index);
                yollar.ekle(y);
                yolTablosu.ekle(id, y);
                index++;
            }
        }
    }

    private void mahalleleriOku(File dosya) throws IOException {
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            okuyucu.readLine();
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                String id = parcalar[0].trim();
                String ad = parcalar[1].trim();
                int nufus = Integer.parseInt(parcalar[2].trim());
                Dugum d = dugumTablosu.getir(parcalar[3].trim());
                Mahalle m = new Mahalle(id, ad, nufus, d);
                mahalleler.ekle(m);
                mahalleTablosu.ekle(id, m);
            }
        }
    }

    private void alanlariOku(File dosya) throws IOException {
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            okuyucu.readLine();
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                String id = parcalar[0].trim();
                String ad = parcalar[1].trim();
                int kapasite = Integer.parseInt(parcalar[2].trim());
                Dugum d = dugumTablosu.getir(parcalar[3].trim());
                ToplanmaAlani ta = new ToplanmaAlani(id, ad, kapasite, d);
                alanlar.ekle(ta);
                alanTablosu.ekle(id, ta);
            }
        }
    }

    private void depolariOku(File dosya) throws IOException {
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            okuyucu.readLine();
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                String id = parcalar[0].trim();
                String ad = parcalar[1].trim();
                Dugum d = dugumTablosu.getir(parcalar[2].trim());
                Depo dp = new Depo(id, ad, d);
                depolar.ekle(dp);
                depoTablosu.ekle(id, dp);
            }
        }
    }
}
