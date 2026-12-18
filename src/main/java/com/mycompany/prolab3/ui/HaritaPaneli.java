package com.mycompany.prolab3.ui;

import com.mycompany.prolab3.algoritma.MST;
import com.mycompany.prolab3.algoritma.Simulasyon;
import com.mycompany.prolab3.model.*;
import com.mycompany.prolab3.veriyapilari.DinamikDizi;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.Locale;

public class HaritaPaneli extends JPanel {

    public interface HaritaDinleyici {
        void mahalleTiklandi(Mahalle mahalle, int mahalleIndeks);
        void yolTiklandi(Yol yol);
        void merkezUssuTiklandi(int satirI, int sutunJ);
    }

    private VeriOkuyucu veri;
    private Simulasyon sim;
    private Simulasyon.DepremSonucu seciliDeprem;
    private Mahalle seciliMahalle;
    private int seciliMahalleIndeks = -1;
    private Yol seciliYol;

    private int seciliBuyuklukIndeks = -1;

    private boolean katmanHasar = true;
    private boolean katmanAtama = true;
    private boolean katmanIzole = true;
    private boolean katmanKritik = true;
    private boolean katmanDagitim = true;

    private double enlemMin, enlemMax, boylamMin, boylamMax;
    private double cosOrtEnlem = 1.0;

    private double zoom = 1.0;
    private double panX = 0.0;
    private double panY = 0.0;
    private Point sonFare;
    private Point baslangicFare;
    private boolean suruklendi = false;

    private HaritaDinleyici dinleyici;

    private static final int LEJANT_YUKSEKLIK = 54;
    private static final int KENAR_BOSLUK = 36;

    private static final Color RENK_ACIK_YOL = new Color(184, 194, 208);
    private static final Color RENK_KAPANAN_YOL = new Color(220, 38, 38);
    private static final Color RENK_MERKEZ_USSU = new Color(220, 38, 38);
    private static final Color RENK_ETKI_SINIRI = new Color(127, 79, 36);
    private static final Color RENK_ROTA = new Color(29, 78, 216);
    private static final Color RENK_IZOLE = new Color(236, 72, 153);
    private static final Color RENK_KRITIK = new Color(245, 158, 11);
    private static final Color RENK_DAGITIM = new Color(22, 163, 74);
    private static final Color RENK_MAHALLE = new Color(37, 99, 235);
    private static final Color RENK_ALAN = new Color(22, 163, 74);
    private static final Color RENK_DEPO = new Color(124, 58, 237);
    private static final Color RENK_OLASI_MERKEZ = new Color(107, 114, 128);

    public HaritaPaneli() {
        setBackground(Color.WHITE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        fareDinleyicileriniKur();
    }

    public void setHaritaDinleyici(HaritaDinleyici dinleyici) {
        this.dinleyici = dinleyici;
    }

    public void setVeri(VeriOkuyucu veri, Simulasyon sim) {
        this.veri = veri;
        this.sim = sim;
        this.seciliDeprem = null;
        this.seciliMahalle = null;
        this.seciliMahalleIndeks = -1;
        this.seciliYol = null;
        this.seciliBuyuklukIndeks = -1;

        if (sim != null) {
            this.enlemMin = sim.enlemMin;
            this.enlemMax = sim.enlemMax;
            this.boylamMin = sim.boylamMin;
            this.boylamMax = sim.boylamMax;
            double ortEnlem = (enlemMin + enlemMax) / 2.0;
            this.cosOrtEnlem = Math.cos(Math.toRadians(ortEnlem));
        }
        gorunumuSifirla();
    }

    public void setSeciliDeprem(Simulasyon.DepremSonucu deprem) {
        this.seciliDeprem = deprem;
        repaint();
    }

    public void setSeciliBuyuklukIndeks(int indeks) {
        this.seciliBuyuklukIndeks = indeks;
        repaint();
    }

    public void setSeciliMahalle(Mahalle m, int indeks) {
        this.seciliMahalle = m;
        this.seciliMahalleIndeks = indeks;
        this.seciliYol = null;
        repaint();
    }

    public void setSeciliYol(Yol y) {
        this.seciliYol = y;
        repaint();
    }

    public void setKatmanHasar(boolean acik) { this.katmanHasar = acik; repaint(); }
    public void setKatmanAtama(boolean acik) { this.katmanAtama = acik; repaint(); }
    public void setKatmanIzole(boolean acik) { this.katmanIzole = acik; repaint(); }
    public void setKatmanKritik(boolean acik) { this.katmanKritik = acik; repaint(); }
    public void setKatmanDagitim(boolean acik) { this.katmanDagitim = acik; repaint(); }

    public void gorunumuSifirla() {
        this.zoom = 1.0;
        this.panX = 0.0;
        this.panY = 0.0;
        repaint();
    }

    private void fareDinleyicileriniKur() {
        addMouseWheelListener(e -> {
            if (veri == null) return;
            double eskiZoom = zoom;
            double carpan = (e.getWheelRotation() < 0) ? 1.18 : (1.0 / 1.18);
            zoom = Math.max(0.5, Math.min(25.0, zoom * carpan));

            double oran = zoom / eskiZoom;
            double mx = e.getX();
            double my = e.getY();
            panX = mx - oran * (mx - panX);
            panY = my - oran * (my - panY);
            repaint();
        });

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                sonFare = e.getPoint();
                baslangicFare = e.getPoint();
                suruklendi = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (sonFare == null) return;
                int dx = e.getX() - sonFare.x;
                int dy = e.getY() - sonFare.y;
                if (baslangicFare != null && baslangicFare.distance(e.getPoint()) > 5) {
                    suruklendi = true;
                }
                panX += dx;
                panY += dy;
                sonFare = e.getPoint();
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (veri == null || suruklendi) return;
                if (e.getClickCount() == 2) {
                    gorunumuSifirla();
                    return;
                }
                tiklamayiIsle(e.getX(), e.getY());
            }
        };
        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private double tabanOlcek() {
        int cizimW = Math.max(100, getWidth() - 2 * KENAR_BOSLUK);
        int cizimH = Math.max(100, getHeight() - LEJANT_YUKSEKLIK - 2 * KENAR_BOSLUK);
        double dLon = Math.max(1e-6, (boylamMax - boylamMin) * cosOrtEnlem);
        double dLat = Math.max(1e-6, enlemMax - enlemMin);
        return Math.min(cizimW / dLon, cizimH / dLat);
    }

    private double ekranX(double boylam) {
        double olcek = tabanOlcek();
        double dLon = Math.max(1e-6, (boylamMax - boylamMin) * cosOrtEnlem);
        double cizimW = getWidth() - 2 * KENAR_BOSLUK;
        double basX = KENAR_BOSLUK + (cizimW - dLon * olcek) / 2.0;
        double hamX = basX + (boylam - boylamMin) * cosOrtEnlem * olcek;
        return hamX * zoom + panX;
    }

    private double ekranY(double enlem) {
        double olcek = tabanOlcek();
        double dLat = Math.max(1e-6, enlemMax - enlemMin);
        double cizimH = getHeight() - LEJANT_YUKSEKLIK - 2 * KENAR_BOSLUK;
        double basY = KENAR_BOSLUK + (cizimH - dLat * olcek) / 2.0;
        double hamY = basY + (enlemMax - enlem) * olcek;
        return hamY * zoom + panY;
    }

    private void tiklamayiIsle(int mx, int my) {
        if (dinleyici == null || veri == null) return;

        int enYakinMahalle = -1;
        double minMahMesafe = 12.0;
        for (int i = 0; i < veri.mahalleler.getBoyut(); i++) {
            Mahalle m = veri.mahalleler.getir(i);
            double sx = ekranX(m.dugum.boylam);
            double sy = ekranY(m.dugum.enlem);
            double dist = Math.hypot(mx - sx, my - sy);
            if (dist < minMahMesafe) {
                minMahMesafe = dist;
                enYakinMahalle = i;
            }
        }
        if (enYakinMahalle != -1) {
            Mahalle m = veri.mahalleler.getir(enYakinMahalle);
            this.seciliMahalle = m;
            this.seciliMahalleIndeks = enYakinMahalle;
            this.seciliYol = null;
            dinleyici.mahalleTiklandi(m, enYakinMahalle);
            repaint();
            return;
        }

        int n = veri.senaryo.getIzgaraBoyutu();
        int enIyiI = -1, enIyiJ = -1;
        double minMerkezMesafe = 14.0;
        for (int i = 0; i < n; i++) {
            double lat = (n == 1) ? enlemMin : enlemMin + (enlemMax - enlemMin) * i / (n - 1);
            for (int j = 0; j < n; j++) {
                double lon = (n == 1) ? boylamMin : boylamMin + (boylamMax - boylamMin) * j / (n - 1);
                double sx = ekranX(lon);
                double sy = ekranY(lat);
                double dist = Math.hypot(mx - sx, my - sy);
                if (dist < minMerkezMesafe) {
                    minMerkezMesafe = dist;
                    enIyiI = i;
                    enIyiJ = j;
                }
            }
        }
        if (enIyiI != -1) {
            dinleyici.merkezUssuTiklandi(enIyiI, enIyiJ);
            return;
        }

        Yol enYakinYol = null;
        double minYolMesafe = 8.0;
        for (int i = 0; i < veri.yollar.getBoyut(); i++) {
            Yol y = veri.yollar.getir(i);
            double x1 = ekranX(y.dugum1.boylam);
            double y1 = ekranY(y.dugum1.enlem);
            double x2 = ekranX(y.dugum2.boylam);
            double y2 = ekranY(y.dugum2.enlem);
            double dist = Line2D.ptSegDist(x1, y1, x2, y2, mx, my);
            if (dist < minYolMesafe) {
                minYolMesafe = dist;
                enYakinYol = y;
            }
        }
        if (enYakinYol != null) {
            this.seciliYol = enYakinYol;
            dinleyici.yolTiklandi(enYakinYol);
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int haritaH = getHeight() - LEJANT_YUKSEKLIK;

        if (veri == null) {
            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
            String msg = "Başlamak için yukarıdan bir senaryo klasörü seçin.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, haritaH / 2);
            lejantCiz(g2, haritaH);
            g2.dispose();
            return;
        }

        Shape eskiClip = g2.getClip();
        g2.setClip(0, 0, getWidth(), haritaH);

        g2.setColor(RENK_ACIK_YOL);
        g2.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < veri.yollar.getBoyut(); i++) {
            Yol y = veri.yollar.getir(i);
            if (seciliDeprem != null && katmanHasar && seciliDeprem.yolKapali[y.indeks]) {
                continue;
            }
            g2.draw(new Line2D.Double(
                    ekranX(y.dugum1.boylam), ekranY(y.dugum1.enlem),
                    ekranX(y.dugum2.boylam), ekranY(y.dugum2.enlem)));
        }

        if (seciliDeprem != null && katmanDagitim && seciliDeprem.dagitimAgi != null) {
            g2.setColor(RENK_DAGITIM);
            g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            DinamikDizi<MST.Kenar> kenarlar = seciliDeprem.dagitimAgi.kenarlar;
            for (int i = 0; i < kenarlar.getBoyut(); i++) {
                MST.Kenar k = kenarlar.getir(i);
                if (k.rota != null) {
                    rotaCiz(g2, k.rota);
                }
            }
        }

        if (seciliDeprem != null && katmanKritik && seciliDeprem.kritikYollar != null) {
            g2.setColor(RENK_KRITIK);
            g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < seciliDeprem.kritikYollar.getBoyut(); i++) {
                Yol y = seciliDeprem.kritikYollar.getir(i);
                g2.draw(new Line2D.Double(
                        ekranX(y.dugum1.boylam), ekranY(y.dugum1.enlem),
                        ekranX(y.dugum2.boylam), ekranY(y.dugum2.enlem)));
            }
        }

        if (seciliDeprem != null && katmanHasar && seciliDeprem.kapananYollar != null) {
            g2.setColor(RENK_KAPANAN_YOL);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10.0f, new float[]{6.0f, 4.0f}, 0.0f));
            for (int i = 0; i < seciliDeprem.kapananYollar.getBoyut(); i++) {
                Yol y = seciliDeprem.kapananYollar.getir(i).yol;
                g2.draw(new Line2D.Double(
                        ekranX(y.dugum1.boylam), ekranY(y.dugum1.enlem),
                        ekranX(y.dugum2.boylam), ekranY(y.dugum2.enlem)));
            }
        }

        if (seciliYol != null) {
            g2.setColor(new Color(15, 23, 42, 180));
            g2.setStroke(new BasicStroke(3.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Double(
                    ekranX(seciliYol.dugum1.boylam), ekranY(seciliYol.dugum1.enlem),
                    ekranX(seciliYol.dugum2.boylam), ekranY(seciliYol.dugum2.enlem)));
        }

        Simulasyon.AtamaKaydi seciliAtama = seciliMahalleAtamasiBul();
        if (seciliDeprem != null && katmanAtama && seciliAtama != null && seciliAtama.rota != null) {
            g2.setColor(RENK_ROTA);
            g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            rotaCiz(g2, seciliAtama.rota);

            double lx = ekranX(seciliMahalle.dugum.boylam) + 10;
            double ly = ekranY(seciliMahalle.dugum.enlem) - 8;
            String etiket = seciliMahalle.id + " \u2192 " + seciliAtama.atananAlan.getId();
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(new Color(255, 255, 255, 225));
            g2.fillRoundRect((int) lx - 3, (int) ly - fm.getAscent() - 1, fm.stringWidth(etiket) + 6, fm.getHeight() + 2, 6, 6);
            g2.setColor(RENK_ROTA);
            g2.drawString(etiket, (int) lx, (int) ly);
        }

        if (seciliDeprem != null && katmanHasar) {
            etkiDairesiCiz(g2, seciliDeprem.enlem, seciliDeprem.boylam, seciliDeprem.buyukluk, 6.0,
                    new BasicStroke(1.5f));
            etkiDairesiCiz(g2, seciliDeprem.enlem, seciliDeprem.boylam, seciliDeprem.buyukluk, 5.0,
                    new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                            10.0f, new float[]{7.0f, 4.0f}, 0.0f));
            etkiDairesiCiz(g2, seciliDeprem.enlem, seciliDeprem.boylam, seciliDeprem.buyukluk, 4.0,
                    new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            10.0f, new float[]{2.0f, 4.0f}, 0.0f));
        }

        int n = veri.senaryo.getIzgaraBoyutu();
        g2.setColor(RENK_OLASI_MERKEZ);
        g2.setStroke(new BasicStroke(1.4f));
        for (int i = 0; i < n; i++) {
            double lat = (n == 1) ? enlemMin : enlemMin + (enlemMax - enlemMin) * i / (n - 1);
            for (int j = 0; j < n; j++) {
                double lon = (n == 1) ? boylamMin : boylamMin + (boylamMax - boylamMin) * j / (n - 1);
                double sx = ekranX(lon);
                double sy = ekranY(lat);
                g2.draw(new Line2D.Double(sx - 4, sy, sx + 4, sy));
                g2.draw(new Line2D.Double(sx, sy - 4, sx, sy + 4));
            }
        }

        for (int i = 0; i < veri.mahalleler.getBoyut(); i++) {
            Mahalle m = veri.mahalleler.getir(i);
            double sx = ekranX(m.dugum.boylam);
            double sy = ekranY(m.dugum.enlem);
            boolean izole = (seciliDeprem != null && katmanIzole && seciliDeprem.mahalleIzole[i]);

            if (izole) {
                double r = 5.5;
                g2.setColor(RENK_IZOLE);
                g2.fill(new Ellipse2D.Double(sx - r, sy - r, 2 * r, 2 * r));
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new Ellipse2D.Double(sx - r, sy - r, 2 * r, 2 * r));
            } else {
                double r = 4.2;
                g2.setColor(RENK_MAHALLE);
                g2.fill(new Ellipse2D.Double(sx - r, sy - r, 2 * r, 2 * r));
            }
        }

        if (seciliMahalle != null && katmanAtama) {
            double sx = ekranX(seciliMahalle.dugum.boylam);
            double sy = ekranY(seciliMahalle.dugum.enlem);
            double r = 9.0;
            g2.setColor(RENK_ROTA);
            g2.setStroke(new BasicStroke(2.4f));
            g2.draw(new Ellipse2D.Double(sx - r, sy - r, 2 * r, 2 * r));
        }

        for (int i = 0; i < veri.alanlar.getBoyut(); i++) {
            ToplanmaAlani ta = veri.alanlar.getir(i);
            double sx = ekranX(ta.getDugum().boylam);
            double sy = ekranY(ta.getDugum().enlem);
            int s = 9;
            g2.setColor(RENK_ALAN);
            g2.fillRect((int) Math.round(sx - s / 2.0), (int) Math.round(sy - s / 2.0), s, s);
            g2.setColor(new Color(20, 83, 45));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRect((int) Math.round(sx - s / 2.0), (int) Math.round(sy - s / 2.0), s, s);
        }

        for (int i = 0; i < veri.depolar.getBoyut(); i++) {
            Depo dp = veri.depolar.getir(i);
            double sx = ekranX(dp.getDugum().boylam);
            double sy = ekranY(dp.getDugum().enlem);
            Path2D ucgen = new Path2D.Double();
            ucgen.moveTo(sx, sy - 7);
            ucgen.lineTo(sx - 6.5, sy + 5.5);
            ucgen.lineTo(sx + 6.5, sy + 5.5);
            ucgen.closePath();
            g2.setColor(RENK_DEPO);
            g2.fill(ucgen);
            g2.setColor(new Color(76, 29, 149));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(ucgen);
        }

        if (seciliDeprem != null && katmanHasar) {
            double sx = ekranX(seciliDeprem.boylam);
            double sy = ekranY(seciliDeprem.enlem);
            yildizCiz(g2, sx, sy, 9.5, 4.2, RENK_MERKEZ_USSU);
        }

        g2.setClip(eskiClip);
        lejantCiz(g2, haritaH);
        g2.dispose();
    }

    private Simulasyon.AtamaKaydi seciliMahalleAtamasiBul() {
        if (seciliDeprem == null || seciliMahalle == null || seciliDeprem.atamalar == null) {
            return null;
        }
        for (int i = 0; i < seciliDeprem.atamalar.getBoyut(); i++) {
            Simulasyon.AtamaKaydi ak = seciliDeprem.atamalar.getir(i);
            if (ak.mahalle == seciliMahalle) {
                return ak;
            }
        }
        return null;
    }

    private void rotaCiz(Graphics2D g2, DinamikDizi<Dugum> rota) {
        for (int i = 0; i < rota.getBoyut() - 1; i++) {
            Dugum d1 = rota.getir(i);
            Dugum d2 = rota.getir(i + 1);
            g2.draw(new Line2D.Double(
                    ekranX(d1.boylam), ekranY(d1.enlem),
                    ekranX(d2.boylam), ekranY(d2.enlem)));
        }
    }

    private void etkiDairesiCiz(Graphics2D g2, double enlem, double boylam, double M, double I, Stroke stroke) {
        double dKm = Math.pow(2.0, M - I) - 1.0;
        if (dKm <= 0.0) return;

        double kmPerDeg = Math.PI * 6371.0 / 180.0;
        double dLat = dKm / kmPerDeg;
        double dLon = dKm / (kmPerDeg * Math.cos(Math.toRadians(enlem)));

        double cx = ekranX(boylam);
        double cy = ekranY(enlem);
        double rx = Math.abs(ekranX(boylam + dLon) - cx);
        double ry = Math.abs(ekranY(enlem + dLat) - cy);

        g2.setColor(RENK_ETKI_SINIRI);
        g2.setStroke(stroke);
        g2.draw(new Ellipse2D.Double(cx - rx, cy - ry, 2 * rx, 2 * ry));
    }

    private void yildizCiz(Graphics2D g2, double cx, double cy, double disR, double icR, Color renk) {
        Path2D yildiz = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double aci = Math.toRadians(-90 + i * 36);
            double r = (i % 2 == 0) ? disR : icR;
            double x = cx + r * Math.cos(aci);
            double y = cy + r * Math.sin(aci);
            if (i == 0) yildiz.moveTo(x, y);
            else yildiz.lineTo(x, y);
        }
        yildiz.closePath();
        g2.setColor(renk);
        g2.fill(yildiz);
        g2.setColor(new Color(127, 29, 29));
        g2.setStroke(new BasicStroke(1.0f));
        g2.draw(yildiz);
    }

    private void lejantCiz(Graphics2D g2, int yBas) {
        g2.setColor(new Color(248, 250, 252));
        g2.fillRect(0, yBas, getWidth(), LEJANT_YUKSEKLIK);
        g2.setColor(new Color(226, 232, 240));
        g2.drawLine(0, yBas, getWidth(), yBas);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int x1 = 14, y1 = yBas + 20, y2 = yBas + 40;

        cizgiLejant(g2, x1, y1, RENK_ACIK_YOL, new BasicStroke(1.5f), "Açık yol");
        cizgiLejant(g2, x1 + 92, y1, RENK_KAPANAN_YOL,
                new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 3f}, 0f), "Kapanan yol");
        cizgiLejant(g2, x1 + 205, y1, RENK_KRITIK, new BasicStroke(3.0f), "Kritik yol");
        cizgiLejant(g2, x1 + 295, y1, RENK_DAGITIM, new BasicStroke(3.0f), "Dağıtım ağı");
        cizgiLejant(g2, x1 + 400, y1, RENK_ROTA, new BasicStroke(3.2f), "Rota");

        g2.setColor(RENK_MAHALLE);
        g2.fillOval(x1 + 4, y2 - 8, 8, 8);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Mahalle", x1 + 18, y2);

        g2.setColor(RENK_IZOLE);
        g2.fillOval(x1 + 96, y2 - 8, 9, 9);
        g2.setColor(Color.BLACK);
        g2.drawOval(x1 + 96, y2 - 8, 9, 9);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("İzole mahalle", x1 + 112, y2);

        g2.setColor(RENK_ALAN);
        g2.fillRect(x1 + 208, y2 - 8, 9, 9);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Toplanma alanı", x1 + 224, y2);

        Path2D dp = new Path2D.Double();
        dp.moveTo(x1 + 332, y2 - 9);
        dp.lineTo(x1 + 326, y2 + 1);
        dp.lineTo(x1 + 338, y2 + 1);
        dp.closePath();
        g2.setColor(RENK_DEPO);
        g2.fill(dp);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Depo", x1 + 344, y2);

        yildizCiz(g2, x1 + 408, y2 - 4, 6.5, 2.8, RENK_MERKEZ_USSU);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Merkez üssü", x1 + 420, y2);

        g2.setColor(RENK_OLASI_MERKEZ);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawLine(x1 + 510, y2 - 4, x1 + 518, y2 - 4);
        g2.drawLine(x1 + 514, y2 - 8, x1 + 514, y2);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Olası merkez üssü", x1 + 524, y2);

        if (seciliDeprem != null) {
            g2.setColor(RENK_ETKI_SINIRI);
            g2.drawString(String.format(Locale.US, "Etki sınırları: 6.0 / 5.0 / 4.0"), x1 + 650, y2);
        }
    }

    private void cizgiLejant(Graphics2D g2, int x, int y, Color renk, Stroke stroke, String metin) {
        g2.setColor(renk);
        g2.setStroke(stroke);
        g2.drawLine(x, y - 4, x + 20, y - 4);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString(metin, x + 26, y);
    }
}
