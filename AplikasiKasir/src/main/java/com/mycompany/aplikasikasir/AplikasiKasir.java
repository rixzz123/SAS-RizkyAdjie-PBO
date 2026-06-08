package com.mycompany.aplikasikasir;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.Date;
import java.text.SimpleDateFormat;

// ================= 1. ENKAPSULASI & CLASS INDUK =================
class Barang {
    private String namaBarang;
    private double hargaBarang;
    private int stokBarang; // Digunakan sebagai kuantitas jumlah beli dalam transaksi

    public Barang(String namaBarang, double hargaBarang, int stokBarang) {
        this.namaBarang = namaBarang;
        this.hargaBarang = hargaBarang;
        this.stokBarang = stokBarang;
    }

    // Method Getter dan Setter
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public double getHargaBarang() { return hargaBarang; }
    public void setHargaBarang(double hargaBarang) { this.hargaBarang = hargaBarang; }

    public int getStokBarang() { return stokBarang; }
    public void setStokBarang(int stokBarang) { this.stokBarang = stokBarang; }

    public double hitungDiskon() { return 0; }

    public double totalBayar() {
        return (this.hargaBarang * this.stokBarang) - hitungDiskon();
    }
}

// ================= 2. PEWARISAN & POLIMORFISME =================
class Makanan extends Barang {
    public Makanan(String namaBarang, double hargaBarang, int stokBarang) {
        super(namaBarang, hargaBarang, stokBarang);
    }

    @Override
    public double hitungDiskon() {
        return (getHargaBarang() * getStokBarang()) * 0.10; // Diskon Makanan 10%
    }
}

class Minuman extends Barang {
    public Minuman(String namaBarang, double hargaBarang, int stokBarang) {
        super(namaBarang, hargaBarang, stokBarang);
    }

    @Override
    public double hitungDiskon() {
        return (getHargaBarang() * getStokBarang()) * 0.05; // Diskon Minuman 5%
    }
}

// ================= 3. CLASS UTAMA (GUI & DETAIL STRUK) =================
public class AplikasiKasir extends JFrame {

    private JLabel lblNama   = new JLabel("Nama Barang");
    private JLabel lblHarga  = new JLabel("Harga");
    private JLabel lblJumlah = new JLabel("Jumlah");
    private JLabel lblJenis  = new JLabel("Jenis");

    private JTextField txtNama   = new JTextField();
    private JTextField txtHarga  = new JTextField();
    private JTextField txtJumlah = new JTextField();

    private String[] jenisBarang = {"Makanan", "Minuman"};
    private JComboBox<String> cmbJenis = new JComboBox<>(jenisBarang);

    private JButton btnTambah = new JButton("Tambah");
    private JButton btnTotal  = new JButton("Hitung Total"); // Teks tombol diubah kembali menjadi Hitung Total

    private JTable table;
    private DefaultTableModel model;
    private JLabel lblTotal = new JLabel("Total Bayar : Rp 0");

    // Penyimpanan objek belanja dinamis untuk kebutuhan cetak nota terperinci
    private ArrayList<Barang> daftarBelanja = new ArrayList<>();
    private double grandTotal = 0;

    public AplikasiKasir() {
        setTitle("Aplikasi Kasir ");
        setSize(720, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        // Layouting Koordinat Komponen
        lblNama.setBounds(30, 25, 120, 25);
        txtNama.setBounds(160, 25, 220, 25);

        lblHarga.setBounds(30, 65, 120, 25);
        txtHarga.setBounds(160, 65, 220, 25);

        lblJumlah.setBounds(30, 105, 120, 25);
        txtJumlah.setBounds(160, 105, 220, 25);

        lblJenis.setBounds(30, 145, 120, 25);
        cmbJenis.setBounds(160, 145, 220, 25);

        btnTambah.setBounds(30, 195, 120, 30);
        btnTotal.setBounds(165, 195, 140, 30);

        // Model JTable
        model = new DefaultTableModel();
        model.addColumn("Nama");
        model.addColumn("Jenis");
        model.addColumn("Harga");
        model.addColumn("Jumlah");
        model.addColumn("Diskon");
        model.addColumn("Total");

        table = new JTable(model);
        JScrollPane pane = new JScrollPane(table);
        pane.setBounds(30, 245, 640, 200);

        lblTotal.setBounds(30, 460, 400, 30);
        lblTotal.setFont(lblTotal.getFont().deriveFont(14.0f));

        add(lblNama); add(txtNama);
        add(lblHarga); add(txtHarga);
        add(lblJumlah); add(txtJumlah);
        add(lblJenis); add(cmbJenis);
        add(btnTambah); add(btnTotal);
        add(pane); add(lblTotal);

        btnTambah.addActionListener(e -> tambahDataTransaksi());
        btnTotal.addActionListener(e -> cetakStrukRingkasan());

        setVisible(true);
    }

    private void tambahDataTransaksi() {
        try {
            String nama = txtNama.getText().trim();
            String strHarga = txtHarga.getText().trim();
            String strJumlah = txtJumlah.getText().trim();

            if (nama.isEmpty() || strHarga.isEmpty() || strJumlah.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Peringatan: Seluruh data input harus diisi!");
                return;
            }

            double harga = Double.parseDouble(strHarga);
            int jumlah = Integer.parseInt(strJumlah);
            String jenisDipilih = (String) cmbJenis.getSelectedItem();

            Barang barangBaru;
            if (jenisDipilih.equals("Makanan")) {
                barangBaru = new Makanan(nama, harga, jumlah);
            } else {
                barangBaru = new Minuman(nama, harga, jumlah);
            }

            // Menyimpan item belanja ke ArrayList agar datanya bisa di-loop saat cetak struk
            daftarBelanja.add(barangBaru);
            grandTotal += barangBaru.totalBayar();

            model.addRow(new Object[]{
                    barangBaru.getNamaBarang(),
                    jenisDipilih,
                    String.format("%.0f", barangBaru.getHargaBarang()),
                    barangBaru.getStokBarang(),
                    String.format("%.0f", barangBaru.hitungDiskon()),
                    String.format("%.0f", barangBaru.totalBayar())
            });

            // Reset field
            txtNama.setText(""); txtHarga.setText(""); txtJumlah.setText("");
            txtNama.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan: Format Harga dan Jumlah harus berupa angka!");
        }
    }

    private void cetakStrukRingkasan() {
        if (daftarBelanja.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi barang yang ditambahkan!");
            return;
        }

        // Format waktu transaksi real-time
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        String waktuSekarang = sdf.format(new Date());

        // Membuat string builder struk
        StringBuilder struk = new StringBuilder();
        struk.append("==========================================\n");
        struk.append("                   Struk                  \n");
        struk.append("==========================================\n");
        struk.append("Waktu : ").append(waktuSekarang).append("\n");
        struk.append("------------------------------------------\n");
        struk.append(String.format("%-15s %-5s %-10s %-10s\n", "Item", "Qty", "Diskon", "Subtotal"));
        struk.append("------------------------------------------\n");

        // Perulangan mengambil data transaksi dari ArrayList
        for (Barang b : daftarBelanja) {
            String namaItem = b.getNamaBarang();
            if (namaItem.length() > 14) namaItem = namaItem.substring(0, 12) + "..";

            struk.append(String.format("%-15s %-5d %-10s %-10s\n", 
                    namaItem, 
                    b.getStokBarang(), 
                    String.format("Rp%,.0f", b.hitungDiskon()), 
                    String.format("Rp%,.0f", b.totalBayar())));
        }

        struk.append("------------------------------------------\n");
        struk.append(String.format("%-32s : Rp%,.0f\n", "GRAND TOTAL", grandTotal));
        struk.append("==========================================\n");
        struk.append("    Terima Kasih Telah Berbelanja di Toko Kami!   \n");
        struk.append("==========================================\n");

        // Meng-update teks ringkasan di bawah tabel GUI
        lblTotal.setText("Total Bayar : Rp " + String.format("%,.0f", grandTotal));

        // Menampilkan teks struk belanja
        JTextArea textArea = new JTextArea(struk.toString());
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        textArea.setEditable(false);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Struk Pembayaran Transaksi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AplikasiKasir());
    }
}