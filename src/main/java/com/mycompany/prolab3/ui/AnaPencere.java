package com.mycompany.prolab3.ui;

import com.mycompany.prolab3.algoritma.Simulasyon;
import com.mycompany.prolab3.io.CiktiYazici;
import com.mycompany.prolab3.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Locale;

public class AnaPencere extends JFrame {

    private VeriOkuyucu veri;
    private Simulasyon simulasyon;
    private String senaryoKlasorYolu;
    private Simulasyon.DepremSonucu seciliDeprem;
    private int seciliBuyuklukIndeks = -1;

    private JButton btnSenaryoSec;
    private JButton btnSimulasyonBaslat;
    private JButton btnEnKotuDeprem;
    private JButton btnKaydet;
    private JButton btnSifirla;

    private JPanel buyuklukPaneli;
    private JTextField txtDepremNo;
    private JButton btnDepremGit;

    private JCheckBox chkHasar;
    private JCheckBox chkAtama;
    private JCheckBox chkIzole;
    private JCheckBox chkKritik;
    private JCheckBox chkDagitim;

    private HaritaPaneli haritaPaneli;
    private TitledBorder haritaBaslik;

    private JLabel[] simOzetDegerler = new JLabel[10];
    private JLabel[] depremOzetDegerler = new JLabel[9];
    private TitledBorder depremOzetBaslik;
    private JLabel[] seciliDetayEtiketler = new JLabel[5];
    private JLabel[] seciliDetayDegerler = new JLabel[5];
    private TitledBorder seciliDetayBaslik;

    private JLabel lblSenaryoDurum;
    private JProgressBar progressBar;
    private JLabel lblSimulasyonDurum;

    public AnaPencere() {
        super("Deprem Risk Simülatörü ve Afet Lojistiği Planlama Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        arayuzuKur();
    }

    private void arayuzuKur() {
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(new Color(241, 245, 249));

        JPanel ustKapsayici = new JPanel();
        ustKapsayici.setLayout(new BoxLayout(ustKapsayici, BoxLayout.Y_AXIS));
        ustKapsayici.setBackground(Color.WHITE);
        ustKapsayici.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(8, 12, 8, 12)));

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        satir1.setOpaque(false);

        btnSenaryoSec = butonOlustur("Senaryo Seç", new Color(37, 99, 235), Color.WHITE);
        btnSimulasyonBaslat = butonOlustur("Simülasyonu Başlat", new Color(29, 78, 216), Color.WHITE);
        btnEnKotuDeprem = butonOlustur("En Kötü Deprem", new Color(241, 245, 249), new Color(30, 41, 59));
        btnKaydet = butonOlustur("Kaydet", new Color(22, 163, 74), Color.WHITE);
        btnSifirla = butonOlustur("Haritayı Sıfırla", new Color(241, 245, 249), new Color(30, 41, 59));

        btnSimulasyonBaslat.setEnabled(false);
        btnEnKotuDeprem.setEnabled(false);
        btnKaydet.setEnabled(false);

        satir1.add(btnSenaryoSec);
        satir1.add(btnSimulasyonBaslat);
        satir1.add(btnEnKotuDeprem);
        satir1.add(btnKaydet);
        satir1.add(Box.createHorizontalStrut(12));
        satir1.add(btnSifirla);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        satir2.setOpaque(false);

        satir2.add(new JLabel("Büyüklük:"));
        buyuklukPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        buyuklukPaneli.setOpaque(false);
        satir2.add(buyuklukPaneli);

        satir2.add(Box.createHorizontalStrut(10));
        satir2.add(new JLabel("Deprem no:"));
        txtDepremNo = new JTextField(5);
        txtDepremNo.setEnabled(false);
        btnDepremGit = new JButton("Git");
        btnDepremGit.setEnabled(false);
        satir2.add(txtDepremNo);
        satir2.add(btnDepremGit);

        satir2.add(Box.createHorizontalStrut(16));
        satir2.add(new JLabel("Katmanlar:"));
        chkHasar = katmanKutusu("Hasar", true);
        chkAtama = katmanKutusu("Atama", true);
        chkIzole = katmanKutusu("İzole", true);
        chkKritik = katmanKutusu("Kritik", true);
        chkDagitim = katmanKutusu("Dağıtım", true);

        satir2.add(chkHasar);
        satir2.add(chkAtama);
        satir2.add(chkIzole);
        satir2.add(chkKritik);
        satir2.add(chkDagitim);

        ustKapsayici.add(satir1);
        ustKapsayici.add(Box.createVerticalStrut(4));
        ustKapsayici.add(satir2);
        add(ustKapsayici, BorderLayout.NORTH);

        haritaPaneli = new HaritaPaneli();
        JPanel haritaKapsayici = new JPanel(new BorderLayout());
        haritaKapsayici.setBackground(Color.WHITE);
        haritaBaslik = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Harita", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13), new Color(30, 41, 59));
        haritaKapsayici.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(4, 8, 4, 4), haritaBaslik));
        haritaKapsayici.add(haritaPaneli, BorderLayout.CENTER);
        add(haritaKapsayici, BorderLayout.CENTER);

        JPanel sagPanel = new JPanel();
        sagPanel.setLayout(new BoxLayout(sagPanel, BoxLayout.Y_AXIS));
        sagPanel.setBackground(new Color(241, 245, 249));
        sagPanel.setBorder(new EmptyBorder(4, 4, 4, 8));

        String[] simEtiketler = {
            "Olası deprem sayısı", "Toplam kapanma", "Toplam tahliye nüfusu",
            "Toplam yerleştirilemeyen nüfus", "Toplam izole nüfus",
            "En riskli yol", "En riskli mahalle", "En çok dolan alan",
            "En kötü deprem", "Güçlendirilecek yollar"
        };
        JPanel simKarti = bilgiKartiOlustur("Simülasyon Özeti", simEtiketler, simOzetDegerler, null);

        String[] depremEtiketler = {
            "Kapanan yol", "Tahliye nüfusu", "Yerleştirilen",
            "Yerleştirilemeyen", "Toplam atama mesafesi (m)",
            "İzole mahalle", "Kritik yol", "Dağıtım ağı uzunluğu (m)",
            "Dağıtım ağı ağaç sayısı"
        };
        depremOzetBaslik = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Deprem Özeti", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(30, 41, 59));
        JPanel depremKarti = bilgiKartiOlustur(null, depremEtiketler, depremOzetDegerler, depremOzetBaslik);

        String[] detayVarsayilan = {"Mahalle", "Tahliye nüfusu", "Atandığı alan", "Yol mesafesi", "İzole"};
        seciliDetayBaslik = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Seçili Mahalle / Yol", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(30, 41, 59));
        JPanel detayKarti = dinamikDetayKartiOlustur(detayVarsayilan, seciliDetayEtiketler, seciliDetayDegerler, seciliDetayBaslik);

        sagPanel.add(simKarti);
        sagPanel.add(Box.createVerticalStrut(8));
        sagPanel.add(depremKarti);
        sagPanel.add(Box.createVerticalStrut(8));
        sagPanel.add(detayKarti);
        sagPanel.add(Box.createVerticalGlue());

        JScrollPane sagKaydirma = new JScrollPane(sagPanel);
        sagKaydirma.setBorder(null);
        sagKaydirma.setPreferredSize(new Dimension(350, 0));
        sagKaydirma.getVerticalScrollBar().setUnitIncrement(16);
        add(sagKaydirma, BorderLayout.EAST);

        JPanel altCubuk = new JPanel(new BorderLayout(12, 0));
        altCubuk.setBackground(Color.WHITE);
        altCubuk.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                new EmptyBorder(6, 12, 6, 12)));

        lblSenaryoDurum = new JLabel("Senaryo: Seçilmedi");
        lblSenaryoDurum.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel ilerlemeKapsayici = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        ilerlemeKapsayici.setOpaque(false);
        ilerlemeKapsayici.add(new JLabel("Simülasyon:"));
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(260, 18));
        progressBar.setStringPainted(true);
        progressBar.setString("Hazır");
        ilerlemeKapsayici.add(progressBar);

        lblSimulasyonDurum = new JLabel("Hazır");
        lblSimulasyonDurum.setFont(new Font("SansSerif", Font.PLAIN, 12));

        altCubuk.add(lblSenaryoDurum, BorderLayout.WEST);
        altCubuk.add(ilerlemeKapsayici, BorderLayout.CENTER);
        altCubuk.add(lblSimulasyonDurum, BorderLayout.EAST);
        add(altCubuk, BorderLayout.SOUTH);

        olaylariBagla();
    }

    private JButton butonOlustur(String metin, Color arkaplan, Color yazi) {
        JButton b = new JButton(metin);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(arkaplan);
        b.setForeground(yazi);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(arkaplan.darker(), 1),
                new EmptyBorder(5, 12, 5, 12)));
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        return b;
    }

    private JCheckBox katmanKutusu(String metin, boolean secili) {
        JCheckBox cb = new JCheckBox(metin, secili);
        cb.setOpaque(false);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return cb;
    }

    private JPanel bilgiKartiOlustur(String baslik, String[] etiketler, JLabel[] degerDizisi, TitledBorder ozelBorder) {
        JPanel kart = new JPanel(new GridBagLayout());
        kart.setBackground(Color.WHITE);
        TitledBorder border = (ozelBorder != null) ? ozelBorder : BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                baslik, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(30, 41, 59));
        kart.setBorder(BorderFactory.createCompoundBorder(border, new EmptyBorder(6, 8, 6, 8)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < etiketler.length; i++) {
            gbc.gridy = i;
            gbc.gridx = 0;
            gbc.weightx = 0.55;
            JLabel lbl = new JLabel(etiketler[i]);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lbl.setForeground(new Color(71, 85, 105));
            kart.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.45;
            JLabel val = new JLabel("-");
            val.setFont(new Font("SansSerif", Font.BOLD, 12));
            val.setHorizontalAlignment(SwingConstants.RIGHT);
            val.setForeground(new Color(15, 23, 42));
            degerDizisi[i] = val;
            kart.add(val, gbc);
        }
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, kart.getPreferredSize().height + 24));
        return kart;
    }

    private JPanel dinamikDetayKartiOlustur(String[] baslangicEtiketler, JLabel[] etiketDizisi,
                                            JLabel[] degerDizisi, TitledBorder ozelBorder) {
        JPanel kart = new JPanel(new GridBagLayout());
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(ozelBorder, new EmptyBorder(6, 8, 6, 8)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < baslangicEtiketler.length; i++) {
            gbc.gridy = i;
            gbc.gridx = 0;
            gbc.weightx = 0.45;
            JLabel lbl = new JLabel(baslangicEtiketler[i]);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lbl.setForeground(new Color(71, 85, 105));
            etiketDizisi[i] = lbl;
            kart.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.55;
            JLabel val = new JLabel("-");
            val.setFont(new Font("SansSerif", Font.BOLD, 12));
            val.setHorizontalAlignment(SwingConstants.RIGHT);
            val.setForeground(new Color(15, 23, 42));
            degerDizisi[i] = val;
            kart.add(val, gbc);
        }
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, kart.getPreferredSize().height + 24));
        return kart;
    }

    private void olaylariBagla() {
        btnSenaryoSec.addActionListener(e -> senaryoSec());
        btnSimulasyonBaslat.addActionListener(e -> simulasyonuBaslat());
        btnEnKotuDeprem.addActionListener(e -> {
            if (simulasyon != null && simulasyon.enKotuDepremNo > 0) {
                depremSec(simulasyon.enKotuDepremNo);
            }
        });
        btnKaydet.addActionListener(e -> sonuclariKaydet());
        btnSifirla.addActionListener(e -> haritaPaneli.gorunumuSifirla());

        ActionListener depremNoGit = e -> {
            if (simulasyon == null || simulasyon.depremTablosu == null) return;
            try {
                int no = Integer.parseInt(txtDepremNo.getText().trim());
                if (no < 1 || no > simulasyon.olasiDepremSayisi) {
                    JOptionPane.showMessageDialog(this,
                            "Deprem numarası 1 ile " + simulasyon.olasiDepremSayisi + " arasında olmalıdır.",
                            "Geçersiz Deprem No", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                depremSec(no);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli bir tam sayı girin.",
                        "Hata", JOptionPane.WARNING_MESSAGE);
            }
        };
        txtDepremNo.addActionListener(depremNoGit);
        btnDepremGit.addActionListener(depremNoGit);

        chkHasar.addActionListener(e -> haritaPaneli.setKatmanHasar(chkHasar.isSelected()));
        chkAtama.addActionListener(e -> haritaPaneli.setKatmanAtama(chkAtama.isSelected()));
        chkIzole.addActionListener(e -> haritaPaneli.setKatmanIzole(chkIzole.isSelected()));
        chkKritik.addActionListener(e -> haritaPaneli.setKatmanKritik(chkKritik.isSelected()));
        chkDagitim.addActionListener(e -> haritaPaneli.setKatmanDagitim(chkDagitim.isSelected()));

        haritaPaneli.setHaritaDinleyici(new HaritaPaneli.HaritaDinleyici() {
            @Override
            public void mahalleTiklandi(Mahalle mahalle, int mahalleIndeks) {
                mahalleDetayGoster(mahalle, mahalleIndeks);
            }

            @Override
            public void yolTiklandi(Yol yol) {
                yolDetayGoster(yol);
            }

            @Override
            public void merkezUssuTiklandi(int satirI, int sutunJ) {
                if (simulasyon == null || simulasyon.depremTablosu == null) return;
                int n = veri.senaryo.getIzgaraBoyutu();
                double[] buyuklukler = veri.senaryo.getRiskBuyuklukleri();
                int b = buyuklukler.length;
                int k = (seciliBuyuklukIndeks >= 0) ? seciliBuyuklukIndeks : (b - 1);
                if (seciliBuyuklukIndeks < 0) {
                    double enBuyuk = buyuklukler[0];
                    k = 0;
                    for (int idx = 1; idx < b; idx++) {
                        if (buyuklukler[idx] > enBuyuk) {
                            enBuyuk = buyuklukler[idx];
                            k = idx;
                        }
                    }
                }
                int depremNo = (satirI * n + sutunJ) * b + k + 1;
                depremSec(depremNo);
            }
        });
    }

    private void senaryoSec() {
        JFileChooser secici = new JFileChooser();
        secici.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        secici.setDialogTitle("Senaryo Klasörünü Seçin");
        if (senaryoKlasorYolu != null) {
            secici.setCurrentDirectory(new File(senaryoKlasorYolu).getParentFile());
        }
        if (secici.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File klasor = secici.getSelectedFile();
        try {
            VeriOkuyucu yeniVeri = new VeriOkuyucu();
            yeniVeri.oku(klasor.getAbsolutePath());

            this.veri = yeniVeri;
            this.senaryoKlasorYolu = klasor.getAbsolutePath();
            this.simulasyon = new Simulasyon(veri);
            this.seciliDeprem = null;
            this.seciliBuyuklukIndeks = -1;

            haritaPaneli.setVeri(veri, simulasyon);
            buyuklukSeciciyiKur();
            panelleriSifirla();

            lblSenaryoDurum.setText("Senaryo: " + veri.senaryo.getSenaryoAdi());
            lblSimulasyonDurum.setText(veri.dugumler.getBoyut() + " düğüm, "
                    + veri.yollar.getBoyut() + " yol yüklendi");
            progressBar.setValue(0);
            progressBar.setString("Simülasyona hazır");
            haritaBaslik.setTitle("Harita — " + veri.senaryo.getSenaryoAdi());
            repaint();

            btnSimulasyonBaslat.setEnabled(true);
            btnEnKotuDeprem.setEnabled(false);
            btnKaydet.setEnabled(false);
            txtDepremNo.setEnabled(false);
            btnDepremGit.setEnabled(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Senaryo dosyaları okunamadı:\n" + ex.getMessage(),
                    "Okuma Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buyuklukSeciciyiKur() {
        buyuklukPaneli.removeAll();
        ButtonGroup grup = new ButtonGroup();
        double[] buyuklukler = veri.senaryo.getRiskBuyuklukleri();

        for (int i = 0; i < buyuklukler.length; i++) {
            final int indeks = i;
            JToggleButton btn = new JToggleButton(String.format(Locale.US, "%.1f", buyuklukler[i]));
            btn.setFocusPainted(false);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
            btn.addActionListener(e -> {
                seciliBuyuklukIndeks = indeks;
                haritaPaneli.setSeciliBuyuklukIndeks(indeks);
            });
            grup.add(btn);
            buyuklukPaneli.add(btn);
        }

        JToggleButton btnTumu = new JToggleButton("Tümü", true);
        btnTumu.setFocusPainted(false);
        btnTumu.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnTumu.addActionListener(e -> {
            seciliBuyuklukIndeks = -1;
            haritaPaneli.setSeciliBuyuklukIndeks(-1);
        });
        grup.add(btnTumu);
        buyuklukPaneli.add(btnTumu);

        buyuklukPaneli.revalidate();
        buyuklukPaneli.repaint();
    }

    private void simulasyonuBaslat() {
        if (simulasyon == null) return;

        btnSenaryoSec.setEnabled(false);
        btnSimulasyonBaslat.setEnabled(false);
        btnEnKotuDeprem.setEnabled(false);
        btnKaydet.setEnabled(false);
        txtDepremNo.setEnabled(false);
        btnDepremGit.setEnabled(false);

        int n = veri.senaryo.getIzgaraBoyutu();
        int toplam = n * n * veri.senaryo.getRiskBuyuklukleri().length;
        progressBar.setMaximum(toplam);
        progressBar.setValue(0);
        progressBar.setString("0 / " + toplam);

        final long baslangicMs = System.currentTimeMillis();

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                simulasyon.calistir((islenen, top, mesaj) -> SwingUtilities.invokeLater(() -> {
                    progressBar.setMaximum(top);
                    progressBar.setValue(islenen);
                    progressBar.setString(islenen + " / " + top);
                    lblSimulasyonDurum.setText(mesaj);
                }));
                return null;
            }

            @Override
            protected void done() {
                long sureMs = System.currentTimeMillis() - baslangicMs;
                btnSenaryoSec.setEnabled(true);
                btnSimulasyonBaslat.setEnabled(true);
                btnEnKotuDeprem.setEnabled(simulasyon.enKotuDepremNo > 0);
                btnKaydet.setEnabled(true);
                txtDepremNo.setEnabled(true);
                btnDepremGit.setEnabled(true);

                simulasyonOzetiniGuncelle();
                lblSimulasyonDurum.setText(String.format(Locale.US,
                        "Simülasyon tamamlandı (%.2f sn / %d ms)", sureMs / 1000.0, sureMs));

                if (simulasyon.enKotuDepremNo > 0) {
                    depremSec(simulasyon.enKotuDepremNo);
                } else if (simulasyon.olasiDepremSayisi > 0) {
                    depremSec(1);
                }
            }
        };
        worker.execute();
    }

    private void simulasyonOzetiniGuncelle() {
        simOzetDegerler[0].setText(String.valueOf(simulasyon.olasiDepremSayisi));
        simOzetDegerler[1].setText(String.valueOf(simulasyon.toplamKapanma));
        simOzetDegerler[2].setText(String.valueOf(simulasyon.toplamTahliyeNufusu));
        simOzetDegerler[3].setText(String.valueOf(simulasyon.toplamYerlestirilemeyenNufus));
        simOzetDegerler[4].setText(String.valueOf(simulasyon.toplamIzoleNufus));
        simOzetDegerler[5].setText(simulasyon.enRiskliYol);
        simOzetDegerler[6].setText(simulasyon.enRiskliMahalle);
        simOzetDegerler[7].setText(simulasyon.enCokDolanAlan);
        simOzetDegerler[8].setText(simulasyon.enKotuDeprem);

        StringBuilder guc = new StringBuilder();
        if (simulasyon.guclendirilecekYollar.getBoyut() == 0) {
            guc.append("-");
        } else {
            for (int i = 0; i < simulasyon.guclendirilecekYollar.getBoyut(); i++) {
                if (i > 0) guc.append(", ");
                guc.append(simulasyon.guclendirilecekYollar.getir(i).id);
            }
        }
        simOzetDegerler[9].setText("<html><div style='text-align:right;'>" + guc + "</div></html>");
    }

    private void depremSec(int depremNo) {
        if (simulasyon == null || simulasyon.depremTablosu == null) return;
        Simulasyon.DepremSonucu sonuc = simulasyon.depremTablosu.getir(depremNo);
        if (sonuc == null) return;

        this.seciliDeprem = sonuc;
        txtDepremNo.setText(String.valueOf(depremNo));
        haritaPaneli.setSeciliDeprem(sonuc);

        String baslik = String.format(Locale.US, "Harita — Deprem %d (M = %.1f)", sonuc.depremNo, sonuc.buyukluk);
        haritaBaslik.setTitle(baslik);
        depremOzetBaslik.setTitle(String.format(Locale.US, "Deprem Özeti — %d (M = %.1f)", sonuc.depremNo, sonuc.buyukluk));

        depremOzetDegerler[0].setText(String.valueOf(sonuc.kapananYolSayisi));
        depremOzetDegerler[1].setText(String.valueOf(sonuc.toplamTahliyeNufusu));
        depremOzetDegerler[2].setText(String.valueOf(sonuc.yerlestirilenNufus));
        depremOzetDegerler[3].setText(String.valueOf(sonuc.yerlestirilemeyenNufus));
        depremOzetDegerler[4].setText(String.valueOf(sonuc.toplamAtamaMesafesiM));
        depremOzetDegerler[5].setText(String.valueOf(sonuc.izoleMahalleSayisi));
        depremOzetDegerler[6].setText(String.valueOf(sonuc.kritikYolSayisi));
        depremOzetDegerler[7].setText(String.valueOf(sonuc.dagitimToplamUzunlukM));
        depremOzetDegerler[8].setText(String.valueOf(sonuc.dagitimAgacSayisi));

        repaint();
    }

    private void mahalleDetayGoster(Mahalle m, int mahalleIndeks) {
        seciliDetayBaslik.setTitle("Seçili Mahalle");
        seciliDetayEtiketler[0].setText("Mahalle");
        seciliDetayEtiketler[1].setText("Tahliye nüfusu");
        seciliDetayEtiketler[2].setText("Atandığı alan");
        seciliDetayEtiketler[3].setText("Yol mesafesi");
        seciliDetayEtiketler[4].setText("İzole");

        seciliDetayDegerler[0].setText(m.id + " – " + m.ad);

        if (seciliDeprem == null) {
            seciliDetayDegerler[1].setText("-");
            seciliDetayDegerler[2].setText("-");
            seciliDetayDegerler[3].setText("-");
            seciliDetayDegerler[4].setText("-");
        } else {
            Simulasyon.AtamaKaydi bulunan = null;
            for (int i = 0; i < seciliDeprem.atamalar.getBoyut(); i++) {
                Simulasyon.AtamaKaydi ak = seciliDeprem.atamalar.getir(i);
                if (ak.mahalle == m) {
                    bulunan = ak;
                    break;
                }
            }
            if (bulunan == null) {
                seciliDetayDegerler[1].setText("0");
                seciliDetayDegerler[2].setText("-");
                seciliDetayDegerler[3].setText("-");
            } else {
                seciliDetayDegerler[1].setText(String.valueOf(bulunan.tahliyeNufusu));
                if (bulunan.atananAlan != null) {
                    seciliDetayDegerler[2].setText(bulunan.atananAlan.getId());
                    seciliDetayDegerler[3].setText(bulunan.yolMesafesiM + " m");
                } else {
                    seciliDetayDegerler[2].setText("YERLESTIRILEMEDI");
                    seciliDetayDegerler[3].setText("-");
                }
            }
            seciliDetayDegerler[4].setText(seciliDeprem.mahalleIzole[mahalleIndeks] ? "Evet" : "Hayır");
        }
        repaint();
    }

    private void yolDetayGoster(Yol y) {
        seciliDetayBaslik.setTitle("Seçili Yol");
        seciliDetayEtiketler[0].setText("Yol");
        seciliDetayEtiketler[1].setText("Uzunluk / Dayanıklılık");
        seciliDetayEtiketler[2].setText("Kapanma sayısı");
        seciliDetayEtiketler[3].setText("Kritik olma sayısı");
        seciliDetayEtiketler[4].setText("Bu depremde durum");

        seciliDetayDegerler[0].setText(y.id + " (" + y.dugum1.id + " – " + y.dugum2.id + ")");
        seciliDetayDegerler[1].setText(String.format(Locale.US, "%d m / %.1f", y.uzunlukM, y.dayaniklilik));

        if (simulasyon == null || simulasyon.yolKapanmaSayisi == null) {
            seciliDetayDegerler[2].setText("-");
            seciliDetayDegerler[3].setText("-");
            seciliDetayDegerler[4].setText("-");
        } else {
            seciliDetayDegerler[2].setText(String.valueOf(simulasyon.yolKapanmaSayisi[y.indeks]));
            seciliDetayDegerler[3].setText(String.valueOf(simulasyon.yolKritikSayisi[y.indeks]));
            if (seciliDeprem == null) {
                seciliDetayDegerler[4].setText("-");
            } else {
                seciliDetayDegerler[4].setText(seciliDeprem.yolKapali[y.indeks] ? "Kapalı" : "Açık");
            }
        }
        repaint();
    }

    private void panelleriSifirla() {
        for (int i = 0; i < simOzetDegerler.length; i++) simOzetDegerler[i].setText("-");
        for (int i = 0; i < depremOzetDegerler.length; i++) depremOzetDegerler[i].setText("-");
        for (int i = 0; i < seciliDetayDegerler.length; i++) seciliDetayDegerler[i].setText("-");
        depremOzetBaslik.setTitle("Deprem Özeti");
        seciliDetayBaslik.setTitle("Seçili Mahalle / Yol");
    }

    private void sonuclariKaydet() {
        if (simulasyon == null || simulasyon.depremler == null) return;
        try {
            File klasor = CiktiYazici.kaydet(senaryoKlasorYolu, simulasyon, seciliDeprem);
            JOptionPane.showMessageDialog(this,
                    "Çıktı dosyaları kaydedildi:\n" + klasor.getAbsolutePath(),
                    "Kaydedildi", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Dosyalar kaydedilirken hata oluştu:\n" + ex.getMessage(),
                    "Kaydetme Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }
}
