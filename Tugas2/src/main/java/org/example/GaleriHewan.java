package org.example;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

public class GaleriHewan extends JFrame {

    private static final int UKURAN_GAMBAR = 190;
    private static final Color WARNA_SOROT = new Color(30, 110, 220);
    private static final Font FONT_SUARA = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_TOMBOL = new Font("Segoe UI", Font.BOLD, 14);

    public GaleriHewan() {
        setTitle("Galeri Hewan");
        setSize(750, 480);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        BufferedImage ikon = muatGambar("dog.jpg");
        if (ikon != null) {
            setIconImage(ikon);
        }

        setJMenuBar(buatMenuBar());
        add(buatPanelKartu(), BorderLayout.CENTER);
        add(buatTombolSapa(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                konfirmasiKeluar();
            }
        });
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("File");
        JMenuItem itemSapaSemua = new JMenuItem("Sapa Semua Hewan");
        JMenuItem itemKeluar = new JMenuItem("Keluar");

        itemSapaSemua.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        itemKeluar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));

        itemSapaSemua.addActionListener(e -> JOptionPane.showMessageDialog(
                this, "Semua hewan senang disapa olehmu!"));
        itemKeluar.addActionListener(e -> konfirmasiKeluar());

        menuFile.add(itemSapaSemua);
        menuFile.addSeparator();
        menuFile.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemCaraInteraksi = new JMenuItem("Cara Interaksi");
        itemCaraInteraksi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        itemCaraInteraksi.addActionListener(e -> tampilkanPetunjuk());
        menuBantuan.add(itemCaraInteraksi);

        menuBar.add(menuFile);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private JPanel buatPanelKartu() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(buatKartu("Anjing", "dog.jpg", "Guk Guk", "Guk guk! Aku senang kamu datang."));
        panel.add(buatKartu("Kucing", "cat.jpg", "Meow Meow", "Meow! Elus aku dong."));
        panel.add(buatKartu("Hamster", "hamster.jpg", "Ciittt Cittt", "Cittt cittt! Aku lari dulu ya."));
        return panel;
    }

    private JPanel buatKartu(String namaHewan, String namaFile, String suara, String sapaan) {
        JPanel kartu = new JPanel(new BorderLayout(0, 12));
        kartu.setBackground(Color.WHITE);

        JLabel labelGambar = buatLabelGambar(namaFile);
        JLabel labelSuara = new JLabel(suara, SwingConstants.CENTER);
        labelSuara.setFont(FONT_SUARA);
        labelSuara.setForeground(Color.BLACK);

        Border borderNormal = BorderFactory.createEmptyBorder(3, 3, 3, 3);
        Border borderSorot = BorderFactory.createLineBorder(WARNA_SOROT, 3);
        labelGambar.setBorder(borderNormal);
        labelGambar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        labelGambar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                labelGambar.setBorder(borderSorot);
                labelSuara.setForeground(WARNA_SOROT);
                labelSuara.setText(suara + "!");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                labelGambar.setBorder(borderNormal);
                labelSuara.setForeground(Color.BLACK);
                labelSuara.setText(suara);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(
                        GaleriHewan.this,
                        namaHewan + " berkata: \"" + sapaan + "\"",
                        "Sapa " + namaHewan,
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JPanel wadahGambar = new JPanel(new GridBagLayout());
        wadahGambar.setBackground(Color.WHITE);

        GridBagConstraints atur = new GridBagConstraints();
        atur.gridx = 0;
        atur.gridy = 0;
        atur.weighty = 1.0;
        atur.anchor = GridBagConstraints.SOUTH;
        wadahGambar.add(labelGambar, atur);

        kartu.add(wadahGambar, BorderLayout.CENTER);
        kartu.add(labelSuara, BorderLayout.SOUTH);
        return kartu;
    }

    private JLabel buatLabelGambar(String namaFile) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(UKURAN_GAMBAR, UKURAN_GAMBAR));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);

        BufferedImage gambar = muatGambar(namaFile);
        if (gambar == null) {
            label.setText("[" + namaFile + " tidak ditemukan]");
            label.setBackground(Color.LIGHT_GRAY);
            label.setForeground(Color.DARK_GRAY);
            return label;
        }

        label.setIcon(new ImageIcon(skalaProporsional(gambar, UKURAN_GAMBAR)));
        return label;
    }

    private Image skalaProporsional(BufferedImage sumber, int sisiMaksimal) {
        int lebarAsli = sumber.getWidth();
        int tinggiAsli = sumber.getHeight();

        double rasio = Math.min(
                (double) sisiMaksimal / lebarAsli,
                (double) sisiMaksimal / tinggiAsli);

        int lebarBaru = Math.max(1, (int) Math.round(lebarAsli * rasio));
        int tinggiBaru = Math.max(1, (int) Math.round(tinggiAsli * rasio));

        return sumber.getScaledInstance(lebarBaru, tinggiBaru, Image.SCALE_SMOOTH);
    }

    private BufferedImage muatGambar(String namaFile) {
        URL dariClasspath = getClass().getResource("/images/" + namaFile);
        if (dariClasspath != null) {
            try {
                return ImageIO.read(dariClasspath);
            } catch (IOException ignored) {
            }
        }

        String[] lokasiCadangan = {
                "src/main/resources/images/" + namaFile,
                "images/" + namaFile
        };
        for (String lokasi : lokasiCadangan) {
            File file = new File(lokasi);
            if (file.exists()) {
                try {
                    return ImageIO.read(file);
                } catch (IOException ignored) {
                }
            }
        }
        return null;
    }

    private JButton buatTombolSapa() {
        JButton tombol = new JButton("Sapa Mereka!");
        tombol.setFont(FONT_TOMBOL);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setFocusPainted(false);

        tombol.addActionListener(e -> {
            String pesan = "Halo teman-teman kecil!\n"
                    + "Anjing Guk Guk!\n"
                    + "Kucing Meow Meow!\n"
                    + "Hamster Ciittt Cittt!";
            JOptionPane.showMessageDialog(this, pesan, "Sapaan Terkirim",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        return tombol;
    }

    private void tampilkanPetunjuk() {
        String pesan = "\u2022 Arahkan kursor (hover) ke gambar hewan untuk efek sorotan.\n"
                + "\u2022 Klik gambar hewan untuk melihat suara masing-masing hewan.\n"
                + "\u2022 Klik tombol \"Sapa Mereka!\" di bagian bawah untuk menyapa semuanya.";
        JOptionPane.showMessageDialog(this, pesan, "Petunjuk", JOptionPane.INFORMATION_MESSAGE);
    }

    private void konfirmasiKeluar() {
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Kamu yakin gamau sapa mereka :(",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new GaleriHewan().setVisible(true));
    }
}
