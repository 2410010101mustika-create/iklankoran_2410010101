/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package konfigdb;

import java.sql.*;
import javax.swing.JOptionPane;
    
/**
 *
 * @author User
 */
public class crud {
    
    public Connection koneksiDB;
    private String username="root";
    private String password="";
    private String jdbcurl="jdbc:mariadb://localhost:3306/db_iklan_koran";
    
    public crud(){
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            this.koneksiDB= DriverManager.getConnection(jdbcurl,username,password);
            System.out.println("database terkoneksi");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            JOptionPane.showMessageDialog(null, "koneksi ke database db_iklan_koran gagal: "+e.getMessage()+"\npastikan MySQL Laragon sudah berjalan dan database db_iklan_koran sudah diimpor");
        }
    }

    // ---------------------------------------------------------------- bantuan
    /** angka double tanpa notasi ilmiah, mis. 1500000 bukan 1.5E6 */
    public static String angka(double nilai){
        return java.math.BigDecimal.valueOf(nilai).stripTrailingZeros().toPlainString();
    }

    private void pesan(String isi){
        JOptionPane.showMessageDialog(null, isi);
    }

    private int hitung(String sql, int param) throws SQLException {
        PreparedStatement ps=koneksiDB.prepareStatement(sql);
        ps.setInt(1, param);
        ResultSet rs=ps.executeQuery();
        rs.next();
        return rs.getInt(1);
    }

    private boolean adaAdmin(int id) throws SQLException {
        return hitung("select count(*) from admin where id_admin=?", id)>0;
    }

    private boolean adaClient(int id) throws SQLException {
        return hitung("select count(*) from client where id_client=?", id)>0;
    }

    private boolean adaIklan(int id) throws SQLException {
        return hitung("select count(*) from iklan where id_iklan=?", id)>0;
    }

    private String pesanError(Exception e){
        if(koneksiDB==null){
            return "koneksi database tidak tersedia, pastikan MySQL Laragon sudah berjalan";
        }
        return e.getMessage();
    }

    // ---------------------------------------------------------------- admin
    public String ambilPassword(String id){
        try {
            PreparedStatement ps=koneksiDB.prepareStatement("select password_2 from admin where id_admin=?");
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs=ps.executeQuery();
            if(rs.next()){
                return rs.getString("password_2");
            }
        } catch (Exception e) {
            pesan(pesanError(e));
        }
        return "";
    }

    public boolean simpanAdmin(String nama, String user, String pass, String hak){
        try {
            PreparedStatement cari=koneksiDB.prepareStatement("select count(*) from admin where username=?");
            cari.setString(1, user);
            ResultSet rs=cari.executeQuery();
            rs.next();
            if(rs.getInt(1)>0){
                pesan("username sudah dipakai");
                return false;
            }
            String sqlSimpan="insert into admin (nama, username, password_2, hak_akses) values (?, ?, ?, ?)";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlSimpan);
            ps.setString(1, nama);
            ps.setString(2, user);
            ps.setString(3, pass);
            ps.setString(4, hak);
            ps.executeUpdate();
            pesan("data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean ubahAdmin(int id, String nama, String user, String pass, String hak){
        try {
            PreparedStatement cari=koneksiDB.prepareStatement("select count(*) from admin where username=? and id_admin<>?");
            cari.setString(1, user);
            cari.setInt(2, id);
            ResultSet rs=cari.executeQuery();
            rs.next();
            if(rs.getInt(1)>0){
                pesan("username sudah dipakai admin lain");
                return false;
            }
            String sqlUbah="update admin set nama=?, username=?, password_2=?, hak_akses=? where id_admin=?";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlUbah);
            ps.setString(1, nama);
            ps.setString(2, user);
            ps.setString(3, pass);
            ps.setString(4, hak);
            ps.setInt(5, id);
            if(ps.executeUpdate()==0){
                pesan("data admin tidak ditemukan");
                return false;
            }
            pesan("data berhasil diubah");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean hapusAdmin(int id){
        try {
            int dipakaiClient=hitung("select count(*) from client where id_admin=?", id);
            int dipakaiIklan=hitung("select count(*) from iklan where admin_id_admin=?", id);
            int dipakaiTransaksi=hitung("select count(*) from transaksi where admin_id_admin=?", id);
            if(dipakaiClient+dipakaiIklan+dipakaiTransaksi>0){
                pesan("admin tidak dapat dihapus karena masih digunakan oleh tabel lain\n"
                        +"(client: "+dipakaiClient+", iklan: "+dipakaiIklan+", transaksi: "+dipakaiTransaksi+")");
                return false;
            }
            PreparedStatement ps=koneksiDB.prepareStatement("delete from admin where id_admin=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            pesan("data berhasil di hapus");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    // ---------------------------------------------------------------- client
    public boolean simpanClient(int idAdmin, String nama, String perusahaan, String alamat, String telp){
        try {
            if(!adaAdmin(idAdmin)){
                pesan("ID Admin "+idAdmin+" tidak ditemukan di tabel admin");
                return false;
            }
            String sqlSimpan="insert into client (id_admin, nama_client, perusahaan, alamat, no_telp) values (?, ?, ?, ?, ?)";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlSimpan);
            ps.setInt(1, idAdmin);
            ps.setString(2, nama);
            ps.setString(3, perusahaan);
            ps.setString(4, alamat);
            ps.setString(5, telp);
            ps.executeUpdate();
            pesan("data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean ubahClient(int id, int idAdmin, String nama, String perusahaan, String alamat, String telp){
        try {
            if(!adaAdmin(idAdmin)){
                pesan("ID Admin "+idAdmin+" tidak ditemukan di tabel admin");
                return false;
            }
            String sqlUbah="update client set id_admin=?, nama_client=?, perusahaan=?, alamat=?, no_telp=? where id_client=?";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlUbah);
            ps.setInt(1, idAdmin);
            ps.setString(2, nama);
            ps.setString(3, perusahaan);
            ps.setString(4, alamat);
            ps.setString(5, telp);
            ps.setInt(6, id);
            if(ps.executeUpdate()==0){
                pesan("data client tidak ditemukan");
                return false;
            }
            pesan("data berhasil diubah");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean hapusClient(int id){
        try {
            int dipakaiIklan=hitung("select count(*) from iklan where id_client=?", id);
            int dipakaiTransaksi=hitung("select count(*) from transaksi where client_id_client=?", id);
            if(dipakaiIklan+dipakaiTransaksi>0){
                pesan("client tidak dapat dihapus karena masih digunakan oleh tabel lain\n"
                        +"(iklan: "+dipakaiIklan+", transaksi: "+dipakaiTransaksi+")");
                return false;
            }
            PreparedStatement ps=koneksiDB.prepareStatement("delete from client where id_client=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            pesan("data berhasil di hapus");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    // ---------------------------------------------------------------- iklan
    // grand_total_iklan dihitung otomatis oleh MySQL (generated column), tidak diisi dari Java
    public boolean simpanIklan(int idAdmin, int idClient, String brand, String frekuensi,
            String format, int ukuran, double harga){
        try {
            if(!adaAdmin(idAdmin)){
                pesan("ID Admin "+idAdmin+" tidak ditemukan di tabel admin");
                return false;
            }
            if(!adaClient(idClient)){
                pesan("ID Client "+idClient+" tidak ditemukan di tabel client");
                return false;
            }
            String sqlSimpan="insert into iklan (admin_id_admin, id_client, brand, frekuensi, format, total_ukuran, harga_satuan) "
                    + "values (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlSimpan);
            ps.setInt(1, idAdmin);
            ps.setInt(2, idClient);
            ps.setString(3, brand);
            ps.setString(4, frekuensi);
            ps.setString(5, format);
            ps.setInt(6, ukuran);
            ps.setDouble(7, harga);
            ps.executeUpdate();
            pesan("data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean ubahIklan(int id, int idAdmin, int idClient, String brand, String frekuensi,
            String format, int ukuran, double harga){
        try {
            if(!adaAdmin(idAdmin)){
                pesan("ID Admin "+idAdmin+" tidak ditemukan di tabel admin");
                return false;
            }
            if(!adaClient(idClient)){
                pesan("ID Client "+idClient+" tidak ditemukan di tabel client");
                return false;
            }
            String sqlUbah="update iklan set admin_id_admin=?, id_client=?, brand=?, frekuensi=?, format=?, "
                    + "total_ukuran=?, harga_satuan=? where id_iklan=?";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlUbah);
            ps.setInt(1, idAdmin);
            ps.setInt(2, idClient);
            ps.setString(3, brand);
            ps.setString(4, frekuensi);
            ps.setString(5, format);
            ps.setInt(6, ukuran);
            ps.setDouble(7, harga);
            ps.setInt(8, id);
            if(ps.executeUpdate()==0){
                pesan("data iklan tidak ditemukan");
                return false;
            }
            pesan("data berhasil diubah");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean hapusIklan(int id){
        try {
            int dipakaiTransaksi=hitung("select count(*) from transaksi where iklan_id_iklan=?", id);
            if(dipakaiTransaksi>0){
                pesan("iklan tidak dapat dihapus karena masih digunakan oleh tabel transaksi ("+dipakaiTransaksi+" data)");
                return false;
            }
            PreparedStatement ps=koneksiDB.prepareStatement("delete from iklan where id_iklan=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            pesan("data berhasil di hapus");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    // ---------------------------------------------------------------- transaksi
    // kolom admin_id_admin/iklan_id_iklan/client_id_client (FK) dan id_client/id_iklan diisi nilai yang sama
    private boolean cekRelasiTransaksi(int idAdmin, int idIklan, int idClient) throws SQLException {
        if(!adaAdmin(idAdmin)){
            pesan("ID Admin "+idAdmin+" tidak ditemukan di tabel admin");
            return false;
        }
        if(!adaIklan(idIklan)){
            pesan("ID Iklan "+idIklan+" tidak ditemukan di tabel iklan");
            return false;
        }
        if(!adaClient(idClient)){
            pesan("ID Client "+idClient+" tidak ditemukan di tabel client");
            return false;
        }
        if(hitung("select count(*) from iklan where id_iklan=? and id_client is not null", idIklan)>0){
            PreparedStatement ps=koneksiDB.prepareStatement("select id_client from iklan where id_iklan=?");
            ps.setInt(1, idIklan);
            ResultSet rs=ps.executeQuery();
            if(rs.next() && rs.getInt("id_client")!=idClient){
                pesan("iklan "+idIklan+" dimiliki client "+rs.getInt("id_client")+", bukan client "+idClient);
                return false;
            }
        }
        return true;
    }

    public boolean simpanTransaksi(int idAdmin, int idIklan, int idClient, java.sql.Date tanggal, String jadwal){
        try {
            if(!cekRelasiTransaksi(idAdmin, idIklan, idClient)){
                return false;
            }
            String sqlSimpan="insert into transaksi (admin_id_admin, iklan_id_iklan, client_id_client, tgl_trans, id_client, id_iklan, jdwl_tayang) "
                    + "values (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlSimpan);
            ps.setInt(1, idAdmin);
            ps.setInt(2, idIklan);
            ps.setInt(3, idClient);
            ps.setDate(4, tanggal);
            ps.setInt(5, idClient);
            ps.setInt(6, idIklan);
            ps.setString(7, jadwal);
            ps.executeUpdate();
            pesan("data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean ubahTransaksi(int id, int idAdmin, int idIklan, int idClient, java.sql.Date tanggal, String jadwal){
        try {
            if(!cekRelasiTransaksi(idAdmin, idIklan, idClient)){
                return false;
            }
            String sqlUbah="update transaksi set admin_id_admin=?, iklan_id_iklan=?, client_id_client=?, tgl_trans=?, "
                    + "id_client=?, id_iklan=?, jdwl_tayang=? where id_transaksi=?";
            PreparedStatement ps=koneksiDB.prepareStatement(sqlUbah);
            ps.setInt(1, idAdmin);
            ps.setInt(2, idIklan);
            ps.setInt(3, idClient);
            ps.setDate(4, tanggal);
            ps.setInt(5, idClient);
            ps.setInt(6, idIklan);
            ps.setString(7, jadwal);
            ps.setInt(8, id);
            if(ps.executeUpdate()==0){
                pesan("data transaksi tidak ditemukan");
                return false;
            }
            pesan("data berhasil diubah");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }

    public boolean hapusTransaksi(int id){
        try {
            PreparedStatement ps=koneksiDB.prepareStatement("delete from transaksi where id_transaksi=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            pesan("data berhasil di hapus");
            return true;
        } catch (Exception e) {
            pesan(pesanError(e));
            return false;
        }
    }
}
