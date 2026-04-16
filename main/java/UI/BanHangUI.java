/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UI;

import DAO.KhachHangDAO;
import DAO.NhanVienDAO;
import DAO.SanPhamChiTietDAO;
import DAO.SanPhamDAO;
import DAO.SeriDAO;
import DAOImpl.HoaDonChiTietDAOImpl;
import DAOImpl.HoaDonDAOImpl;
import DAOImpl.KhachHangDAOImpl;
import DAOImpl.NhanVienDAOImpl;
import DAOImpl.SanPhamChiTietDAOImpl;
import DAOImpl.SanPhamDAOImpl;
import DAOImpl.SeriDAOImpl;
import DAOImpl.SeriDaBanDAOImpl;
import Entity.ComboItem;
import Entity.HoaDonChiTiet;
import Entity.Hoadon;
import Entity.KhachHang;
import Entity.NhanVien;
import Entity.SanPham;
import Entity.SanPhamChiTiet;
import Entity.Seri;
import Entity.SeriDaBan;
import Entity.SeriView;
import Util.XDialog;
import Util.XJdbc;
import java.awt.Frame;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 *
 * @author datno
 */
public class BanHangUI extends javax.swing.JPanel {

    private double tong = 0;
    private List<String> listSeri = new ArrayList<>();

    /**
     * Creates new form BanHangUI
     */
    public BanHangUI() {
        initComponents();
        fillToTable();
        loadComboBox();
        DecimalFormat df = new DecimalFormat("#,###");
        DefaultTableCellRenderer numberRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(df.format(value));
                } else {
                    super.setValue(value);
                }
            }
        };

// Áp dụng renderer cho toàn bộ cột
        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i).setCellRenderer(numberRenderer);
        }
        for (int i = 0; i < jTable4.getColumnCount(); i++) {
            jTable4.getColumnModel().getColumn(i).setCellRenderer(numberRenderer);
        }

        TableColumn column = jTable4.getColumnModel().getColumn(4);
        column.setPreferredWidth(30);  // Chiều rộng 100px
        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{},
                new Object[]{"Mã CT", "Mã SP", "Tên SP", "Seri", "Giá bán", "Chọn"}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 5 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // chỉ cho tick checkbox
            }
        };
        jTable4.setModel(model);
        ((DefaultTableModel) jTable4.getModel()).addTableModelListener(e -> {
            if (e.getColumn() == 5) { // chỉ lắng nghe cột checkbox
                tinhTongTien();
            }
        });
        if (Auth.isLogin()) {
            jTextField1.setText(Auth.user.getManv());
            // Nếu muốn khóa không cho sửa:
            jTextField1.setEditable(false);

        }
    }

    private void tinhTongTien() {
        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        double tong = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean checked = (Boolean) model.getValueAt(i, 5);
            if (checked != null && checked) {  // chỉ cộng nếu tick
                double gia = Double.parseDouble(model.getValueAt(i, 4).toString());
                tong += gia;
            }
        }

        jLabel4.setText(String.format("%.0f", tong)); // lblTongTien là JLabel hiển thị tổng
    }

    private void loadComboBox() {
        try {
            // Khuyến mãi
            jComboBox1.removeAllItems();
            ResultSet rs = XJdbc.executeQuery("SELECT MAKM, TENKM FROM KHUYENMAI where trangthai =2");
            while (rs.next()) {
                jComboBox1.addItem(new ComboItem(rs.getString("MAKM"), rs.getString("TENKM")));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private enum TableState {
        SANPHAM, CHITIET
    }
    private TableState currentState = TableState.SANPHAM;
    private String makh;
    SanPhamDAO spp = new SanPhamDAOImpl();
    List<SanPham> lst = List.of();

    SanPhamChiTietDAO spct = new SanPhamChiTietDAOImpl();
    List<SanPhamChiTiet> lst2 = List.of();

    SeriDAO seri = new SeriDAOImpl();
    List<Seri> lstse = List.of();
    List<SeriView> lstseriview = List.of();

    HoaDonDAOImpl hd = new HoaDonDAOImpl();
    List<Hoadon> lsthd = List.of();
    SeriDaBanDAOImpl srdbdao = new SeriDaBanDAOImpl();

    HoaDonChiTietDAOImpl hdctdao = new HoaDonChiTietDAOImpl();
    NhanVienDAO nv = new NhanVienDAOImpl();

    KhachHangDAO kh = new KhachHangDAOImpl();

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    public void fillToTable() {
        String[] clos = {"Mã sản phẩm", "Tên sản phẩm", "Thương hiệu", "Chất liệu kính", "Đường kính", "Xuất xứ", "Giá niêm yết", "Số lượng", "Trạng thái"};
        DefaultTableModel model = new DefaultTableModel(clos, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // không cho phép sửa bất kỳ ô nào
            }
        };
        jTable1.setModel(model);

        lst = spp.findAll(); // danh sách sản phẩm
        for (SanPham sanPham : lst) {

            // lấy tất cả chi tiết của sản phẩm này
            List<SanPhamChiTiet> chiTietList = spct.findAllByMa(sanPham.getMasp());

            // cộng tổng seri còn lại từ tất cả chi tiết
            int tongSoLuong = 0;
            for (SanPhamChiTiet spc : chiTietList) {
                tongSoLuong += countActiveSeriExceptSelected(spc.getMaCT());
            }

            Object[] row = {
                sanPham.getMasp(),
                sanPham.getTensp(),
                sanPham.getThuonghieu(),
                sanPham.getChatlieumat(),
                sanPham.getDuongkinhmat(),
                sanPham.getXuatxu(),
                sanPham.getGianiemyet(),
                tongSoLuong,
                tongSoLuong > 0 ? "Còn hàng" : "Hết hàng"
            };
            model.addRow(row);
        }
    }

    public void doubleclick(String ma) {
        String[] cols = {"Mã chi tiết", "Mã sản phẩm", "Chất liệu dây", "Màu", "Số lượng", "Giá bán", "Trạng thái"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // không cho phép sửa bất kỳ ô nào
            }
        };
        jTable1.setModel(model);
        lst2 = spct.findAllByMa(ma);
        for (SanPhamChiTiet spc : lst2) {
            int sl = countActiveSeriExceptSelected(spc.getMaCT());
            Object[] roww = {
                spc.getMaCT(),
                spc.getMaSP(),
                spc.getChatLieuDay(),
                spc.getTenMau(),
                sl,
                spc.getGiaBan(),
                spc.isTrangThai() ? "Còn hàng" : "Hết hàng"
            };
            model.addRow(roww);
        }
    }

    public void getSeri(String ma) {
        DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
        model.setRowCount(0);
        lstse = seri.findByMaCT(ma);
        for (Seri seri1 : lstse) {
            if (!maSeriDaChon.contains(seri1.getMaseri())) {
                Object[] row = {
                    seri1.getMaseri(),};
                model.addRow(row);
            }
        }
    }
    private Set<String> maSeriDaChon = new HashSet<>();

    public int countActiveSeriExceptSelected(String maCT) {
        List<Seri> allSeri = seri.findByMaCT(maCT);
        int count = 0;
        for (Seri s : allSeri) {
            // Giả sử Seri có hàm isActive() kiểm tra trạng thái
            if (s.isTrangthai() && !maSeriDaChon.contains(s.getMaseri())) {
                count++;
            }
        }
        return count;
    }

    public void seriview() {

        int roww = jTable3.getSelectedRow();
        String ma = jTable3.getValueAt(roww, 0).toString();
        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        lstseriview = seri.getSeriList(ma);

        for (SeriView s : lstseriview) {
            Object[] row = {
                s.getMaCT(),
                s.getMaSP(),
                s.getTenSP(),
                s.getMaSeri(),
                s.getGiaban(),
                false // mặc định chưa tick
            };
            model.addRow(row);
            maSeriDaChon.add(s.getMaSeri());
        }
        ((DefaultTableModel) jTable3.getModel()).removeRow(roww);
    }

    public Hoadon getFormHoaDon() {
        Hoadon hd = new Hoadon();
        hd.setSDT(jTextField2.getText());
        hd.setMANV(jTextField1.getText());
        ComboItem selected = (ComboItem) jComboBox1.getSelectedItem();
        String maKM = selected != null ? selected.getValue() : null;
        hd.setMAKM(maKM);
        hd.setMAKH(makh);
        return hd;
    }
    private String sdtxoakh;

    public void create() {
        Connection conn = null;
        try {
            conn = XJdbc.openConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            double tientra = Integer.parseInt(jLabel4.getText());
            Hoadon hdd = getFormHoaDon();
            sdtxoakh = hdd.getSDT();
            String mahd = hd.createAndGetId(hdd, conn); // Cần sửa dao để nhận Connection
            if (mahd == null) {
                XDialog.alert("Tạo hóa đơn thất bại!");
                conn.rollback();
                return;
            }

            for (int i = 0; i < jTable4.getRowCount(); i++) {
                Boolean isChecked = (Boolean) jTable4.getValueAt(i, 5);
                if (Boolean.TRUE.equals(isChecked)) {
                    String mact = jTable4.getValueAt(i, 0).toString();
                    int soLuong = 1;
                    Double giaBan = Double.parseDouble(jTable4.getValueAt(i, 4).toString());
                    double thanhTien = giaBan;

                    HoaDonChiTiet cthd = new HoaDonChiTiet();
                    cthd.setMahd(mahd);
                    cthd.setMact(mact);
                    cthd.setSoluong(soLuong);
                    cthd.setGiaban(giaBan);
                    cthd.setThanhtien(thanhTien);

                    String mahdct = hdctdao.createAndGetId(cthd, conn); // Sửa dao nhận connection
                    if (mahdct.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Lỗi tạo chi tiết hóa đơn");

                        conn.rollback();
                        return;
                    } else {
                        SeriDaBan srdb = new SeriDaBan();
                        srdb.setMaseri(jTable4.getValueAt(i, 3).toString());
                        srdb.setMacthd(mahdct);
                        srdb.setNgayban(LocalDate.now().toString());

                        listSeri.add(jTable4.getValueAt(i, 3).toString());
                        System.out.println("lisstserri ddeer xoa" + listSeri.size());
                        srdbdao.create(srdb, conn); // Sửa dao nhận connection
                        seri.deleteById(jTable4.getValueAt(i, 3).toString(), cthd.getMact());
                    }
                }
            }

            hd.capNhatTienPhaiTra(mahd, conn); // Sửa dao nhận connection

            conn.commit(); // Commit transaction

            XDialog.alert("Tạo hóa đơn thành công!");
            Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
            ThanhToanUI dialog = new ThanhToanUI(parent, true, listSeri);
            dialog.setVisible(true);
            listSeri.clear();
            System.out.println("" + listSeri.size());
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (conn != null) {
                    conn.rollback(); // Rollback nếu lỗi
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            kh.deleteBySDT(sdtxoakh);
            XDialog.alert("Lỗi khi tạo hóa đơn!");
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.setAutoCommit(true);
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
            XJdbc.closeConnection();
        }
    }

    public boolean beforeCreate() {
        // Lúc này bạn nên kiểm tra và xử lý từng bước
        String manv = jTextField1.getText().trim();
        String sdt = jTextField2.getText().trim();
        String tenkh = jTextField3.getText().trim();
        // Kiểm tra trống
        if (manv.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Không để trống mã nhân viên!");
            return false;
        }
        // Kiểm tra mã nhân viên
        if (!nv.exists("manv", manv, null)) {
            XDialog.alert("Không có mã nhân viên này!");
            jTextField1.requestFocus();
            return false;
        }
        // Kiểm tra mã nhân viên
        if (!nv.exists("manv", manv, null)) {
            XDialog.alert("Không có mã nhân viên này!");
            jTextField1.requestFocus();
            return false;
        }
        if (!nv.exists("manv", manv, null)) {
            XDialog.alert("Không có mã nhân viên này!");
            jTextField1.requestFocus();
            return false;
        }

        // Kiểm tra trạng thái nhân viên
        if (!nv.isActive(manv)) {  // viết thêm hàm này trong DAO
            XDialog.alert("Nhân viên này không còn hoạt động!");
            jTextField1.requestFocus();
            return false;
        }
        if (jCheckBox1.isSelected()) {
            DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
            boolean coDongDuocChon = false;

            for (int i = 0; i < model.getRowCount(); i++) {
                Boolean isChecked = (Boolean) model.getValueAt(i, 5); // cột checkbox
                if (Boolean.TRUE.equals(isChecked)) {
                    coDongDuocChon = true;
                    break;
                }
                if (!coDongDuocChon) {
                    JOptionPane.showMessageDialog(this, "Bạn chưa chọn sản phẩm nào!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return false;
                }

                int result = JOptionPane.showConfirmDialog(null, "Xác nhận tạo hóa đơn!");
                if (result != JOptionPane.OK_OPTION) {
                    return false;
                }
                makh = null;
            }
            if (!coDongDuocChon) {
                JOptionPane.showMessageDialog(this, "Bạn chưa chọn sản phẩm nào!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return false;
            }

            int result = JOptionPane.showConfirmDialog(null, "Xác nhận tạo hóa đơn!");
            if (result != JOptionPane.OK_OPTION) {
                return false;
            }
        } else {
            if (sdt.isEmpty()) {
                XDialog.alert("Không để trống số điện thoại!");
                return false;
            }

// Kiểm tra số điện thoại hợp lệ (10 số, bắt đầu bằng 0)
            if (!sdt.matches("^0\\d{9}$")) {
                JOptionPane.showMessageDialog(null, "Số điện thoại không hợp lệ!");
                jTextField2.requestFocus();
                return false;
            }

// Kiểm tra khách hàng theo số điện thoại
            if (kh.exists("sdt", sdt, null)) {
                KhachHang khh = kh.findById(sdt);
                // Khách hàng đã có -> không cho nhập tên
                jTextField3.setText(khh.getTenkh());          // Xóa tên cũ nếu có
                jTextField3.setEditable(false);   // Khóa nhập tên
                makh = khh.getMakh();
                System.out.println("369: " + makh);
            } else {
                // Khách hàng chưa có -> bắt nhập tên
                jTextField3.setEditable(true);    // Mở nhập tên
                if (tenkh.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Khách hàng mới, vui lòng nhập tên khách hàng!");
                    jTextField3.requestFocus();
                    return false;
                }
                if (!jTextField3.getText().trim().matches("^[\\p{L}\\s]+$")) {
                    JOptionPane.showMessageDialog(null, "Tên không được chứa số hoặc ký tự đặc biệt.");
                    jTextField3.requestFocus();
                    return false;
                }

            }

// Kiểm tra có chọn sản phẩm chưa
            DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
            boolean coDongDuocChon = false;
            for (int i = 0; i < model.getRowCount(); i++) {
                Boolean isChecked = (Boolean) model.getValueAt(i, 5); // cột checkbox
                if (Boolean.TRUE.equals(isChecked)) {
                    coDongDuocChon = true;
                    break;
                }
            }
            if (!coDongDuocChon) {
                JOptionPane.showMessageDialog(this, "Bạn chưa chọn sản phẩm nào!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return false;
            }

            int result = JOptionPane.showConfirmDialog(null, "Xác nhận tạo hóa đơn!");
            if (result != JOptionPane.OK_OPTION) {
                return false;
            }

// Nếu khách hàng mới, insert khách hàng trước
            if (!kh.exists("sdt", sdt, null)) {
                KhachHang khmoi = new KhachHang();
                khmoi.setSdt(sdt);
                khmoi.setTenkh(tenkh);
                khmoi.setEmail(null);  // hoặc lấy từ form nếu có
                khmoi.setDiachi(null); // hoặc lấy từ form nếu có
                khmoi.setGioitinh(true); // ví dụ mặc định true
                String makhMoi = kh.create1(khmoi); // gọi hàm tạo khách hàng
                if (makhMoi == null) {
                    JOptionPane.showMessageDialog(this, "Tạo khách hàng mới thất bại!");
                    return false;
                }
                makh = makhMoi;
                System.out.println("415" + makh);
            } else {
                KhachHang khh = kh.findById(sdt);
                makh = khh.getMakh();
            }
        }
        return true;
    }

    public void clearGioHang() {
        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        model.setRowCount(0);
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        maSeriDaChon.clear();
        fillToTable();
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox();
        jButton4 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jCheckBox1 = new javax.swing.JCheckBox();

        setBackground(new java.awt.Color(204, 255, 255));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jScrollPane1.setPreferredSize(new java.awt.Dimension(1002, 602));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã sản phẩm", "Tên sản phẩm", "Thương hiệu", "CL Kính", "ĐK mặt kính", "Xuất xứ", "Giá", "Số lượng", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setMinimumSize(new java.awt.Dimension(75, 0));
        jTable1.setPreferredSize(new java.awt.Dimension(650, 400));
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 620, 290));

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Seri"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable3MouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(jTable3);

        add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 40, 170, 210));

        jButton1.setText("Thêm");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 260, 70, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jLabel1.setText("Bán hàng");
        add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 0, -1, -1));

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-home-16.png"))); // NOI18N
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 260, 40, -1));

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã chi tiết", "Mã sản phẩm ", "Tên sản phẩm", "Seri", "Giá bán", ""
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable4MouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(jTable4);

        add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 340, 620, 170));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Tổng tiền:");
        add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 450, -1, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("VNĐ");
        add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 450, 30, 30));

        jLabel4.setForeground(new java.awt.Color(255, 51, 51));
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 450, 70, 30));

        jButton3.setBackground(new java.awt.Color(204, 255, 255));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton3.setText("Tạo hóa đơn");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 480, 170, 30));

        jLabel5.setText("Mã NV");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 290, 50, 30));

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });
        add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 290, 110, 30));

        jLabel6.setText("SĐT KH");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 370, -1, 30));

        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });
        add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 370, 110, 30));

        jLabel7.setText("KM");
        add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 330, 30, 30));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { " " }));
        add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 330, 110, 30));

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-sync-16.png"))); // NOI18N
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 260, 40, -1));

        jLabel8.setText("Tên KH");
        add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 420, -1, 30));

        jTextField3.setEditable(false);
        add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 420, 110, 30));

        jCheckBox1.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jCheckBox1.setText("Không cần SĐT");
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });
        add(jCheckBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 400, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void jTable3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable3MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jTable3MouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        int i = jTable3.getSelectedRow();
        if (i < 0) {
            return;
        } else {
            seriview();

        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 1) {
            int row = jTable1.getSelectedRow();
            if (row == -1) {
                return;
            }

            if (currentState == TableState.SANPHAM) {
                String maSP = jTable1.getValueAt(row, 0).toString();
                doubleclick(maSP);
                currentState = TableState.CHITIET;
            } else if (currentState == TableState.CHITIET) {
                String maCT = jTable1.getValueAt(row, 0).toString();
                getSeri(maCT);
            }
        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        fillToTable();
        currentState = TableState.SANPHAM;
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTable4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable4MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jTable4MouseClicked

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:

        if (beforeCreate()) {
            create();
            clearGioHang();
            fillToTable();
            currentState = TableState.SANPHAM;
        } else {
            XDialog.alert("Tạo hóa đơn không thành công!");
            return;
        }


    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        clearGioHang();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:

        String sdt = jTextField2.getText().trim();

        if (sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập SĐT!");
            return;
        }
        KhachHang khh = kh.findById(sdt);

        if (kh.exists("sdt", sdt, null)) {
            // KH cũ
            jTextField3.setText(khh.getTenkh());
            jTextField3.setEditable(false); // Không cho sửa tên
        } else {
            // KH mới
            JOptionPane.showMessageDialog(this, "SĐT chưa tồn tại. Vui lòng nhập tên khách hàng mới.");
            jTextField3.setEditable(true);
            jTextField3.setText(""); // clear tên để nhập mới
            jTextField3.requestFocus();
        }


    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        // TODO add your handling code here:
        if (jCheckBox1.isSelected()) {
            jTextField2.setEditable(false);
            jTextField3.setEditable(false);
            jTextField2.setText("");
            jTextField3.setText("");
        } else {
            jTextField2.setEditable(true);
        }
    }//GEN-LAST:event_jCheckBox1ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
        String maNV = jTextField1.getText().trim();

        if (maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã nhân viên!");
            return;
        }

        // Gọi DAO để lấy nhân viên
        NhanVien n = nv.selectById(maNV); // bạn phải có hàm selectById trong DAO

        if (n == null) {
            JOptionPane.showMessageDialog(this, "Mã nhân viên không tồn tại!");
        } else if (!n.isTrangthai()) { // hoặc nv.getTrangThai() == false
            JOptionPane.showMessageDialog(this, "Nhân viên đã ngừng hoạt động, không thể đăng nhập!");
        } else {
            JOptionPane.showMessageDialog(this, "Nhân viên hợp lệ, đang hoạt động!");
            // Ở đây bạn có thể tiếp tục cho đăng nhập
        }
    }//GEN-LAST:event_jTextField1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JComboBox jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    // End of variables declaration//GEN-END:variables
}
