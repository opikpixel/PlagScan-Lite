package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

public class MenuInputGUI extends JFrame {

    public static final String[][] ANGGOTA_KELOMPOK = {
        {"Fathan Syahqila Hariel", "1257050011"},
        {"Ibham Wiradinata", "1257050013"},
        {"Kusnul Khotimah", "1257050023"},
        {"Lutfi Alhamsyah", "1257050117"},
        {"M. Adnan Syarif Ashidik", "1257050025"},
        {"Marcell Putra Pratama", "1257050118"}
    };

    // Palet Hand-Drawn Minimalism White Modern
    private static final Color WHITE_BG = new Color(255, 255, 255);
    private static final Color SOFT_WHITE = new Color(250, 250, 251);
    private static final Color SIDEBAR_WHITE = new Color(248, 249, 250);
    private static final Color INK_CHARCOAL = new Color(24, 24, 27);
    private static final Color INK_SUBTLE = new Color(113, 113, 122);
    private static final Color SHADOW_TINT = new Color(24, 24, 27, 26);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_GREEN = new Color(22, 163, 74);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color ACCENT_LIGHT = new Color(244, 244, 245);

    // Warna macOS traffic light
    private static final Color MAC_RED = new Color(255, 95, 86);
    private static final Color MAC_YELLOW = new Color(255, 189, 46);
    private static final Color MAC_GREEN = new Color(39, 201, 63);

    private final Font fontJudulBesar;
    private final Font fontSubJudul;
    private final Font fontTeks;
    private final Font fontTebal;
    private final BufferedImage appIconMaster;

    private final Object databaseDokumen;
    private final Object riwayatSesi;

    private final JLabel lblBadgeDokumen = new JLabel("0 Dokumen di HashTable");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelCards = new JPanel(cardLayout);
    private final List<HandDrawnNavButton> navButtons = new ArrayList<>();

    private Rectangle normalBounds;
    private boolean isMaximizedCustom = false;

    // Menu 1: Input & HashTable
    private final JTextField fieldNamaFile = new JTextField();
    private final JTextArea areaPratinjauTeks = new JTextArea();
    private final JTextField fieldCariKey = new JTextField();
    private final DefaultTableModel modelTabelDok = new DefaultTableModel(
            new Object[]{"Nama File (Key)", "Bucket", "Token", "Cuplikan Isi"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelDokumen = new JTable(modelTabelDok);
    private final JLabel lblHashMeta = new JLabel("Kapasitas: 17 bucket | Data: 0 | Load Factor: 0.00 (Batas: 0.75) • 0% terisi");
    private final JTextArea areaBuckets = new JTextArea();

    // Menu 2: Cek Kemiripan (Set)
    private final JComboBox<String> comboDok1 = new JComboBox<>();
    private final JComboBox<String> comboDok2 = new JComboBox<>();
    private final JLabel lblPersentase = new JLabel("0.00%");
    private final JLabel lblStatusKemiripan = new JLabel("Status: PILIH 2 DOKUMEN");
    private final JLabel lblDetailSet = new JLabel("Set 1: 0 kata | Set 2: 0 kata | Irisan: 0 | Gabungan: 0");
    private final JTextArea areaKataSama = new JTextArea();

    // Menu 3: Filter Stopwords
    private final JTextField fieldTambahStopword = new JTextField();
    private final JTextArea areaDaftarStopwords = new JTextArea();
    private final JComboBox<String> comboFilterDok = new JComboBox<>();
    private final JTextArea areaKataUnik = new JTextArea();

    // Menu 4: Kamus Kata (BST)
    private final JComboBox<String> comboSumberBST = new JComboBox<>();
    private final JLabel lblTotalNodeBST = new JLabel("Total Node Unik BST: 0");
    private final DefaultTableModel modelTabelBST = new DefaultTableModel(
            new Object[]{"No", "Kata (Urut Alfabetis A-Z)", "Frekuensi Kemunculan", "Proporsi (%)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // Menu 5: Peringkat (QuickSort)
    private final JLabel lblInfoQuickSort = new JLabel("Klik 'Bandingkan Semua & Jalankan QuickSort' untuk mengurutkan pasangan dokumen.");
    private final DefaultTableModel modelTabelPeringkat = new DefaultTableModel(
            new Object[]{"Peringkat", "Dokumen 1", "Dokumen 2", "Skor Kemiripan", "Status Indikasi"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // Menu 6: Riwayat (Stack)
    private final JLabel lblTotalStack = new JLabel("Total entri dalam Stack: 0");
    private final DefaultTableModel modelTabelRiwayat = new DefaultTableModel(
            new Object[]{"Urutan (LIFO)", "Posisi Stack", "Catatan Aktivitas Pemeriksaan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public MenuInputGUI() {
        super("PlagiScan Lite v1.2.0 • Hand-Drawn Minimalism White");
        this.databaseDokumen = buatInstance("HashTable");
        this.riwayatSesi = buatInstance("RiwayatSesi");
        this.appIconMaster = muatAtauBuatAppIcon();

        String namaFont = pilihFontMinimalHandDrawn();
        this.fontJudulBesar = new Font(namaFont, Font.BOLD, 18);
        this.fontSubJudul = new Font(namaFont, Font.PLAIN, 12);
        this.fontTeks = new Font(namaFont, Font.PLAIN, 12);
        this.fontTebal = new Font(namaFont, Font.BOLD, 12);

        pasangWindowIcons();
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(940, 600));
        setLocationRelativeTo(null);

        bangunUI();
        muatUlangDaftarStopwords();
        refreshBucketsDisplay();
        refreshRiwayatDisplay();
    }

    private BufferedImage muatAtauBuatAppIcon() {
        try {
            java.net.URL res = getClass().getResource("/assets/plagiscanlite.png");
            if (res != null) {
                return ImageIO.read(res);
            }
            File f = new File("assets/plagiscanlite.png");
            if (f.exists()) {
                return ImageIO.read(f);
            }
        } catch (Exception ignored) {
        }
        return renderHandDrawnAppIcon(256);
    }

    private static BufferedImage renderHandDrawnAppIcon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double s = size / 256.0;
        g2.scale(s, s);

        // Bayangan dokumen
        g2.setColor(new Color(24, 24, 27, 55));
        g2.fillRoundRect(34, 26, 180, 210, 28, 28);

        // Kertas dokumen putih
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(26, 18, 180, 210, 28, 28);
        g2.setColor(INK_CHARCOAL);
        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(26, 18, 180, 210, 28, 28);

        // Lipatan sudut kanan atas
        Polygon fold = new Polygon(new int[]{154, 206, 154}, new int[]{18, 70, 70}, 3);
        g2.setColor(new Color(244, 244, 245));
        g2.fillPolygon(fold);
        g2.setColor(INK_CHARCOAL);
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawPolygon(fold);

        // Traffic light dots kecil di sudut kiri atas
        g2.setColor(MAC_RED);
        g2.fillOval(48, 38, 12, 12);
        g2.setColor(MAC_YELLOW);
        g2.fillOval(67, 38, 12, 12);
        g2.setColor(MAC_GREEN);
        g2.fillOval(86, 38, 12, 12);

        // Baris teks sketsa
        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(INK_CHARCOAL);
        g2.drawLine(48, 86, 138, 86);
        g2.setColor(ACCENT_BLUE);
        g2.drawLine(48, 112, 168, 112);
        g2.setColor(INK_CHARCOAL);
        g2.drawLine(48, 138, 152, 138);
        g2.setColor(ACCENT_GREEN);
        g2.drawLine(48, 164, 118, 164);

        // Gagang kaca pembesar
        g2.setColor(INK_CHARCOAL);
        g2.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(204, 204, 234, 234);
        g2.setColor(ACCENT_AMBER);
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(204, 204, 232, 232);

        // Lensa kaca pembesar
        g2.setColor(new Color(24, 24, 27, 55));
        g2.fillOval(130, 130, 92, 92);
        g2.setColor(new Color(239, 246, 255));
        g2.fillOval(126, 126, 92, 92);
        g2.setColor(INK_CHARCOAL);
        g2.setStroke(new BasicStroke(8f));
        g2.drawOval(126, 126, 92, 92);

        // Centang hijau di dalam lensa
        g2.setColor(ACCENT_GREEN);
        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(154, 174, 168, 188);
        g2.drawLine(168, 188, 192, 160);

        g2.dispose();
        return img;
    }

    private void pasangWindowIcons() {
        List<Image> icons = new ArrayList<>();
        int[] sizes = {16, 24, 32, 48, 64, 128};
        for (int sz : sizes) {
            icons.add(appIconMaster.getScaledInstance(sz, sz, Image.SCALE_SMOOTH));
        }
        setIconImages(icons);
    }

    private String pilihFontMinimalHandDrawn() {
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        String[] kandidat = {"Comic Sans MS", "Segoe Print", "Ink Free", "Inter", "Segoe UI", "SansSerif"};
        for (String f : kandidat) {
            if (tersedia.contains(f)) {
                return f;
            }
        }
        return "SansSerif";
    }

    // =========================================================================
    // REFLEKSI KE STRUKTUR DATA DI DEFAULT PACKAGE
    // =========================================================================
    private Object buatInstance(String namaKelas) {
        try {
            Class<?> cls = Class.forName(namaKelas);
            Constructor<?> ctor = cls.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Gagal membuat instance " + namaKelas, e);
        }
    }

    private void hashPut(String key, String value) throws Exception {
        Method m = databaseDokumen.getClass().getDeclaredMethod("put", String.class, String.class);
        m.setAccessible(true);
        m.invoke(databaseDokumen, key, value);
    }

    private String hashGet(String key) throws Exception {
        Method m = databaseDokumen.getClass().getDeclaredMethod("get", String.class);
        m.setAccessible(true);
        return (String) m.invoke(databaseDokumen, key);
    }

    private void hashRemove(String key) throws Exception {
        Method m = databaseDokumen.getClass().getDeclaredMethod("remove", String.class);
        m.setAccessible(true);
        m.invoke(databaseDokumen, key);
    }

    private int hashSize() {
        try {
            Method m = databaseDokumen.getClass().getDeclaredMethod("size");
            m.setAccessible(true);
            return (int) m.invoke(databaseDokumen);
        } catch (Exception e) {
            return 0;
        }
    }

    private int hashKapasitas() {
        try {
            Method m = databaseDokumen.getClass().getDeclaredMethod("kapasitas");
            m.setAccessible(true);
            return (int) m.invoke(databaseDokumen);
        } catch (Exception e) {
            return 17;
        }
    }

    private double hashLoadFactor() {
        try {
            Method m = databaseDokumen.getClass().getDeclaredMethod("loadFactor");
            m.setAccessible(true);
            return (double) m.invoke(databaseDokumen);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private int hashIndeks(String key) {
        try {
            Method m = databaseDokumen.getClass().getDeclaredMethod("hitungIndeksHash", String.class);
            m.setAccessible(true);
            return (int) m.invoke(databaseDokumen, key);
        } catch (Exception e) {
            return -1;
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> hashIsiBucket(int idx) {
        try {
            Method m = databaseDokumen.getClass().getDeclaredMethod("isiBucket", int.class);
            m.setAccessible(true);
            return (List<String>) m.invoke(databaseDokumen, idx);
        } catch (Exception e) {
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    private Set<String> hashKeySet() {
        try {
            Method m = databaseDokumen.getClass().getDeclaredMethod("keySet");
            m.setAccessible(true);
            return (Set<String>) m.invoke(databaseDokumen);
        } catch (Exception e) {
            return Set.of();
        }
    }

    private String bacaFileEksternal(File f) throws Exception {
        Class<?> cls = Class.forName("EkstraktorDokumen");
        Method m = cls.getDeclaredMethod("bacaIsiFile", File.class);
        m.setAccessible(true);
        return (String) m.invoke(null, f);
    }

    @SuppressWarnings("unchecked")
    private List<String> tokenisasi(String teks) throws Exception {
        Class<?> cls = Class.forName("MesinKata");
        Method m = cls.getDeclaredMethod("ekstrakSemuaKata", String.class);
        m.setAccessible(true);
        return (List<String>) m.invoke(null, teks);
    }

    @SuppressWarnings("unchecked")
    private List<String> getStopwordsList() throws Exception {
        Class<?> cls = Class.forName("AnalisisHimpunan");
        Method m = cls.getDeclaredMethod("getDaftarStopwords");
        m.setAccessible(true);
        return (List<String>) m.invoke(null);
    }

    private boolean tambahStopwordBaru(String kata) throws Exception {
        Class<?> cls = Class.forName("AnalisisHimpunan");
        Method m = cls.getDeclaredMethod("tambahStopword", String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, kata);
    }

    @SuppressWarnings("unchecked")
    private Set<String> getKataUnik(List<String> tokens) throws Exception {
        Class<?> cls = Class.forName("AnalisisHimpunan");
        Method m = cls.getDeclaredMethod("filterKataUnik", List.class);
        m.setAccessible(true);
        return (Set<String>) m.invoke(null, tokens);
    }

    @SuppressWarnings("unchecked")
    private Set<String> getIrisan(Set<String> a, Set<String> b) throws Exception {
        Class<?> cls = Class.forName("AnalisisHimpunan");
        Method m = cls.getDeclaredMethod("irisan", Set.class, Set.class);
        m.setAccessible(true);
        return (Set<String>) m.invoke(null, a, b);
    }

    @SuppressWarnings("unchecked")
    private Set<String> getGabungan(Set<String> a, Set<String> b) throws Exception {
        Class<?> cls = Class.forName("AnalisisHimpunan");
        Method m = cls.getDeclaredMethod("gabungan", Set.class, Set.class);
        m.setAccessible(true);
        return (Set<String>) m.invoke(null, a, b);
    }

    private double getJaccard(Set<String> a, Set<String> b) throws Exception {
        Class<?> cls = Class.forName("AnalisisHimpunan");
        Method m = cls.getDeclaredMethod("hitungJaccardSimilarity", Set.class, Set.class);
        m.setAccessible(true);
        return (double) m.invoke(null, a, b);
    }

    private void pushRiwayat(String catatan) {
        try {
            Method m = riwayatSesi.getClass().getDeclaredMethod("push", String.class);
            m.setAccessible(true);
            m.invoke(riwayatSesi, catatan);
            refreshRiwayatDisplay();
        } catch (Exception ignored) {
        }
    }

    private void popRiwayat() {
        try {
            Method m = riwayatSesi.getClass().getDeclaredMethod("pop");
            m.setAccessible(true);
            Object popped = m.invoke(riwayatSesi);
            if (popped != null) {
                refreshRiwayatDisplay();
            }
        } catch (Exception ignored) {
        }
    }

    private void clearRiwayat() {
        try {
            Method m = riwayatSesi.getClass().getDeclaredMethod("clear");
            m.setAccessible(true);
            m.invoke(riwayatSesi);
            refreshRiwayatDisplay();
        } catch (Exception ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> getRiwayatList() {
        try {
            Method m = riwayatSesi.getClass().getDeclaredMethod("semuaRiwayat");
            m.setAccessible(true);
            return (List<String>) m.invoke(riwayatSesi);
        } catch (Exception e) {
            return List.of();
        }
    }

    // =========================================================================
    // KONTROL JENDELA ALA MACBOOK + HAND-DRAWN MINIMALISM WHITE
    // =========================================================================
    private void toggleMaximizeWindow() {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (!isMaximizedCustom) {
            normalBounds = getBounds();
            setBounds(screen);
            isMaximizedCustom = true;
        } else {
            if (normalBounds != null) {
                setBounds(normalBounds);
            } else {
                setSize(1280, 780);
                setLocationRelativeTo(null);
            }
            isMaximizedCustom = false;
        }
        validate();
    }

    private JPanel buatMacTopBar() {
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(WHITE_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(INK_CHARCOAL);
                g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        topBar.setPreferredSize(new Dimension(0, 38));
        topBar.setBorder(new EmptyBorder(0, 14, 0, 14));

        JPanel trafficGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        trafficGroup.setOpaque(false);

        MacTrafficDot btnClose = new MacTrafficDot(MAC_RED, "close");
        btnClose.setToolTipText("Tutup aplikasi");
        btnClose.addActionListener(e -> dispose());

        MacTrafficDot btnMin = new MacTrafficDot(MAC_YELLOW, "minimize");
        btnMin.setToolTipText("Perkecil ke taskbar (Minimize)");
        btnMin.addActionListener(e -> setState(Frame.ICONIFIED));

        MacTrafficDot btnMax = new MacTrafficDot(MAC_GREEN, "maximize");
        btnMax.setToolTipText("Perbesar / kembalikan ukuran jendela");
        btnMax.addActionListener(e -> toggleMaximizeWindow());

        trafficGroup.add(btnClose);
        trafficGroup.add(btnMin);
        trafficGroup.add(btnMax);

        ImageIcon miniIcon = new ImageIcon(appIconMaster.getScaledInstance(18, 18, Image.SCALE_SMOOTH));
        JLabel title = new JLabel("PlagiScan Lite v1.2.0  •  Kelompok 6 Alstruk UIN SGD", miniIcon, SwingConstants.CENTER);
        title.setIconTextGap(8);
        title.setFont(fontTebal);
        title.setForeground(INK_SUBTLE);

        JLabel rightHint = new JLabel("Drag tepi / pojok untuk ubah ukuran");
        rightHint.setFont(new Font(fontSubJudul.getFamily(), Font.PLAIN, 11));
        rightHint.setForeground(INK_SUBTLE);

        MouseAdapter windowDrag = new MouseAdapter() {
            private Point offset;

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    toggleMaximizeWindow();
                    return;
                }
                offset = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (offset == null || isMaximizedCustom) return;
                Point screenPt = e.getLocationOnScreen();
                setLocation(screenPt.x - offset.x, screenPt.y - offset.y);
            }
        };
        topBar.addMouseListener(windowDrag);
        topBar.addMouseMotionListener(windowDrag);

        topBar.add(trafficGroup, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);
        topBar.add(rightHint, BorderLayout.EAST);
        return topBar;
    }

    private static class MacTrafficDot extends JButton {
        private final Color fill;
        private final String mode;

        MacTrafficDot(Color fill, String mode) {
            this.fill = fill;
            this.mode = mode;
            setPreferredSize(new Dimension(15, 15));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = 12;
            int x = 1;
            int y = 1;

            g2.setColor(INK_CHARCOAL);
            g2.fillOval(x + 1, y + 1, d, d);

            g2.setColor(fill);
            g2.fillOval(x, y, d, d);

            g2.setColor(INK_CHARCOAL);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawOval(x, y, d, d);

            if (getModel().isRollover()) {
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = x + d / 2;
                int cy = y + d / 2;
                if ("close".equals(mode)) {
                    g2.drawLine(cx - 2, cy - 2, cx + 2, cy + 2);
                    g2.drawLine(cx + 2, cy - 2, cx - 2, cy + 2);
                } else if ("minimize".equals(mode)) {
                    g2.drawLine(cx - 3, cy, cx + 3, cy);
                } else if ("maximize".equals(mode)) {
                    g2.drawRect(cx - 2, cy - 2, 4, 4);
                }
            }
            g2.dispose();
        }
    }

    // =========================================================================
    // HELPER STYLING HAND-DRAWN MINIMALISM WHITE
    // =========================================================================
    private JPanel buatKartuMinimal(Color bg, int padV, int padH) {
        JPanel p = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - 4;
                int h = getHeight() - 4;
                g2.setColor(SHADOW_TINT);
                g2.fillRoundRect(3, 3, w, h, 12, 12);
                g2.setColor(bg);
                g2.fillRoundRect(1, 1, w, h, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                new SketchOutlineBorder(INK_CHARCOAL, 1.4f, 12, 3),
                new EmptyBorder(padV, padH, padV, padH)));
        return p;
    }

    private void rapikanTextFieldMinimal(JTextField tf, int lebar) {
        tf.setPreferredSize(new Dimension(lebar, 32));
        tf.setFont(fontTeks);
        tf.setBackground(WHITE_BG);
        tf.setForeground(INK_CHARCOAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new SketchOutlineBorder(INK_CHARCOAL, 1.3f, 9, 2),
                new EmptyBorder(4, 8, 4, 8)));
    }

    private void rapikanTabel(JTable tabel, int[] lebarKolom) {
        tabel.setRowHeight(27);
        tabel.setFont(fontTeks);
        tabel.setBackground(WHITE_BG);
        tabel.setForeground(INK_CHARCOAL);
        tabel.getTableHeader().setFont(fontTebal);
        tabel.getTableHeader().setBackground(SOFT_WHITE);
        tabel.getTableHeader().setForeground(INK_CHARCOAL);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setShowGrid(true);
        tabel.setGridColor(new Color(228, 228, 231));
        tabel.setIntercellSpacing(new Dimension(8, 2));

        TableColumnModel cm = tabel.getColumnModel();
        for (int i = 0; i < lebarKolom.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
    }

    private void rapikanComboBox(JComboBox<String> combo, int lebarMaks) {
        combo.setPreferredSize(new Dimension(lebarMaks, 32));
        combo.setMaximumSize(new Dimension(lebarMaks, 32));
        combo.setPrototypeDisplayValue("Dokumen_Contoh_Panjang_Nama.docx");
        combo.setFont(fontTeks);
        combo.setBackground(WHITE_BG);
        combo.setForeground(INK_CHARCOAL);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(fontTeks);
                if (value != null) {
                    lbl.setToolTipText(value.toString());
                }
                lbl.setBorder(new EmptyBorder(3, 6, 3, 6));
                return lbl;
            }
        });
    }

    // =========================================================================
    // BANGUN UI UTAMA + DRAG RESIZE ALL SIDES & CORNER
    // =========================================================================
    private void bangunUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(WHITE_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(235, 235, 238));
                for (int x = 18; x < getWidth(); x += 26) {
                    for (int y = 46; y < getHeight(); y += 26) {
                        g2.fillOval(x, y, 2, 2);
                    }
                }
                g2.dispose();
            }
        };
        root.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.5f, 2, 0));

        root.add(buatMacTopBar(), BorderLayout.NORTH);
        root.add(buatSidebarMinimal(), BorderLayout.WEST);

        JPanel centerShell = new JPanel(new BorderLayout());
        centerShell.setOpaque(false);

        panelCards.setOpaque(false);
        panelCards.setBorder(new EmptyBorder(14, 16, 4, 16));

        panelCards.add(buatHalamanInputHashTable(), "HAL_1");
        panelCards.add(buatHalamanCekKemiripan(), "HAL_2");
        panelCards.add(buatHalamanFilterStopwords(), "HAL_3");
        panelCards.add(buatHalamanKamusBST(), "HAL_4");
        panelCards.add(buatHalamanPeringkat(), "HAL_5");
        panelCards.add(buatHalamanRiwayat(), "HAL_6");

        centerShell.add(panelCards, BorderLayout.CENTER);
        centerShell.add(buatBottomResizeBar(), BorderLayout.SOUTH);

        root.add(centerShell, BorderLayout.CENTER);
        setContentPane(root);
        pasangResizeListenerTepi(root);

        if (!navButtons.isEmpty()) {
            navButtons.get(0).setAktif(true);
        }
        cardLayout.show(panelCards, "HAL_1");
    }

    private void pasangResizeListenerTepi(Component target) {
        final int borderGrab = 7;
        MouseAdapter edgeResize = new MouseAdapter() {
            private int resizeDir = 0;
            private Point startScreen;
            private Rectangle startBounds;

            private int detectDir(Point p, Dimension d) {
                boolean left = p.x <= borderGrab;
                boolean right = p.x >= d.width - borderGrab;
                boolean top = p.y <= borderGrab;
                boolean bottom = p.y >= d.height - borderGrab;
                if (top && left) return Cursor.NW_RESIZE_CURSOR;
                if (top && right) return Cursor.NE_RESIZE_CURSOR;
                if (bottom && left) return Cursor.SW_RESIZE_CURSOR;
                if (bottom && right) return Cursor.SE_RESIZE_CURSOR;
                if (left) return Cursor.W_RESIZE_CURSOR;
                if (right) return Cursor.E_RESIZE_CURSOR;
                if (top) return Cursor.N_RESIZE_CURSOR;
                if (bottom) return Cursor.S_RESIZE_CURSOR;
                return 0;
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                if (isMaximizedCustom) {
                    setCursor(Cursor.getDefaultCursor());
                    return;
                }
                int dir = detectDir(e.getPoint(), getSize());
                setCursor(dir != 0 ? Cursor.getPredefinedCursor(dir) : Cursor.getDefaultCursor());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isMaximizedCustom) return;
                resizeDir = detectDir(e.getPoint(), getSize());
                if (resizeDir != 0) {
                    startScreen = e.getLocationOnScreen();
                    startBounds = getBounds();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (resizeDir == 0 || startScreen == null || startBounds == null) return;
                Point now = e.getLocationOnScreen();
                int dx = now.x - startScreen.x;
                int dy = now.y - startScreen.y;
                int minW = getMinimumSize().width;
                int minH = getMinimumSize().height;

                int x = startBounds.x;
                int y = startBounds.y;
                int w = startBounds.width;
                int h = startBounds.height;

                if (resizeDir == Cursor.E_RESIZE_CURSOR || resizeDir == Cursor.NE_RESIZE_CURSOR || resizeDir == Cursor.SE_RESIZE_CURSOR) {
                    w = Math.max(minW, startBounds.width + dx);
                }
                if (resizeDir == Cursor.S_RESIZE_CURSOR || resizeDir == Cursor.SE_RESIZE_CURSOR || resizeDir == Cursor.SW_RESIZE_CURSOR) {
                    h = Math.max(minH, startBounds.height + dy);
                }
                if (resizeDir == Cursor.W_RESIZE_CURSOR || resizeDir == Cursor.NW_RESIZE_CURSOR || resizeDir == Cursor.SW_RESIZE_CURSOR) {
                    int nextW = Math.max(minW, startBounds.width - dx);
                    x = startBounds.x + (startBounds.width - nextW);
                    w = nextW;
                }
                if (resizeDir == Cursor.N_RESIZE_CURSOR || resizeDir == Cursor.NW_RESIZE_CURSOR || resizeDir == Cursor.NE_RESIZE_CURSOR) {
                    int nextH = Math.max(minH, startBounds.height - dy);
                    y = startBounds.y + (startBounds.height - nextH);
                    h = nextH;
                }

                setBounds(x, y, w, h);
                validate();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                resizeDir = 0;
            }
        };
        target.addMouseListener(edgeResize);
        target.addMouseMotionListener(edgeResize);
    }

    private JPanel buatBottomResizeBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(2, 16, 4, 8));

        JLabel hint = new JLabel("Bucket mengelompokkan dokumen berdasarkan indeks hash • Tarik tepi/pojok jendela untuk ubah ukuran");
        hint.setFont(new Font(fontSubJudul.getFamily(), Font.PLAIN, 11));
        hint.setForeground(INK_SUBTLE);

        JPanel grip = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INK_CHARCOAL);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int w = getWidth();
                int h = getHeight();
                g2.drawLine(w - 13, h - 3, w - 3, h - 13);
                g2.drawLine(w - 8, h - 3, w - 3, h - 8);
                g2.drawLine(w - 4, h - 3, w - 3, h - 4);
                g2.dispose();
            }
        };
        grip.setOpaque(false);
        grip.setPreferredSize(new Dimension(22, 18));
        grip.setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
        grip.setToolTipText("Drag pojok kanan bawah untuk memperbesar / memperkecil ukuran");

        MouseAdapter dragResize = new MouseAdapter() {
            private Point startScreen;
            private Dimension startSize;

            @Override
            public void mousePressed(MouseEvent e) {
                startScreen = e.getLocationOnScreen();
                startSize = MenuInputGUI.this.getSize();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (startScreen == null || startSize == null || isMaximizedCustom) return;
                Point now = e.getLocationOnScreen();
                int newW = Math.max(getMinimumSize().width, startSize.width + (now.x - startScreen.x));
                int newH = Math.max(getMinimumSize().height, startSize.height + (now.y - startScreen.y));
                MenuInputGUI.this.setSize(newW, newH);
                MenuInputGUI.this.validate();
            }
        };
        grip.addMouseListener(dragResize);
        grip.addMouseMotionListener(dragResize);

        bar.add(hint, BorderLayout.WEST);
        bar.add(grip, BorderLayout.EAST);
        return bar;
    }

    private JPanel buatSidebarMinimal() {
        JPanel sb = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(SIDEBAR_WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(INK_CHARCOAL);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        sb.setPreferredSize(new Dimension(238, 0));

        JPanel topBox = new JPanel();
        topBox.setLayout(new BoxLayout(topBox, BoxLayout.Y_AXIS));
        topBox.setOpaque(false);
        topBox.setBorder(new EmptyBorder(16, 15, 10, 15));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconLbl = new JLabel(new ImageIcon(appIconMaster.getScaledInstance(34, 34, Image.SCALE_SMOOTH)));
        iconLbl.setBorder(new EmptyBorder(0, 0, 0, 9));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel lblJudul = new JLabel("PLAGISCAN LITE");
        lblJudul.setFont(new Font(fontJudulBesar.getFamily(), Font.BOLD, 16));
        lblJudul.setForeground(INK_CHARCOAL);

        JLabel lblSub = new JLabel("Kelompok 6 • Alstruk");
        lblSub.setFont(new Font(fontSubJudul.getFamily(), Font.PLAIN, 11));
        lblSub.setForeground(INK_SUBTLE);

        brandText.add(lblJudul);
        brandText.add(lblSub);
        brandRow.add(iconLbl);
        brandRow.add(brandText);

        lblBadgeDokumen.setFont(fontTebal);
        lblBadgeDokumen.setForeground(new Color(21, 128, 61));
        lblBadgeDokumen.setBackground(new Color(240, 253, 244));
        lblBadgeDokumen.setOpaque(true);
        lblBadgeDokumen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        lblBadgeDokumen.setBorder(BorderFactory.createCompoundBorder(
                new SketchOutlineBorder(INK_CHARCOAL, 1.3f, 9, 2),
                new EmptyBorder(5, 10, 5, 10)));
        lblBadgeDokumen.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBox.add(brandRow);
        topBox.add(Box.createVerticalStrut(11));
        topBox.add(lblBadgeDokumen);

        JPanel menuBox = new JPanel();
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));
        menuBox.setOpaque(false);
        menuBox.setBorder(new EmptyBorder(8, 10, 8, 10));

        String[][] menus = {
            {"HAL_1", "1. Input & HashTable"},
            {"HAL_2", "2. Cek Kemiripan (Set)"},
            {"HAL_3", "3. Filter Stopwords"},
            {"HAL_4", "4. Kamus Kata (BST)"},
            {"HAL_5", "5. Peringkat (QuickSort)"},
            {"HAL_6", "6. Riwayat (Stack)"}
        };

        for (String[] m : menus) {
            HandDrawnNavButton btn = new HandDrawnNavButton(m[1], fontTebal);
            btn.addActionListener(e -> {
                for (HandDrawnNavButton b : navButtons) {
                    b.setAktif(b == btn);
                }
                cardLayout.show(panelCards, m[0]);
                onPindahHalaman(m[0]);
            });
            navButtons.add(btn);
            menuBox.add(btn);
            menuBox.add(Box.createVerticalStrut(5));
        }

        JPanel bottomBox = new JPanel();
        bottomBox.setLayout(new BoxLayout(bottomBox, BoxLayout.Y_AXIS));
        bottomBox.setOpaque(false);
        bottomBox.setBorder(new EmptyBorder(10, 14, 14, 14));

        JButton btnAnggota = buatTombolMinimal("Anggota Kelompok 6", ACCENT_LIGHT, INK_CHARCOAL);
        btnAnggota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btnAnggota.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAnggota.addActionListener(e -> tampilkanAnggotaKelompok());

        JLabel lblFooter = new JLabel("v1.2.0 • Minimal White Hand-Drawn");
        lblFooter.setFont(new Font(fontSubJudul.getFamily(), Font.PLAIN, 10));
        lblFooter.setForeground(INK_SUBTLE);
        lblFooter.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottomBox.add(btnAnggota);
        bottomBox.add(Box.createVerticalStrut(8));
        bottomBox.add(lblFooter);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setOpaque(false);
        northWrap.add(topBox, BorderLayout.NORTH);
        northWrap.add(menuBox, BorderLayout.CENTER);

        sb.add(northWrap, BorderLayout.NORTH);
        sb.add(bottomBox, BorderLayout.SOUTH);
        return sb;
    }

    // =========================================================================
    // 1. INPUT & HASHTABLE
    // =========================================================================
    private JPanel buatHalamanInputHashTable() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel judul = new JLabel("Manajemen Dokumen & Struktur Hash Table");
        judul.setFont(fontJudulBesar);
        judul.setForeground(INK_CHARCOAL);

        JLabel sub = new JLabel("Mendukung PDF, DOCX, PPTX, TXT & Folder Referensi • Separate Chaining");
        sub.setFont(fontSubJudul);
        sub.setForeground(INK_SUBTLE);

        titleGroup.add(judul);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(sub);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        header.add(titleGroup, gbc);

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchGroup.setOpaque(false);
        JLabel lblCari = new JLabel("Cari Key:");
        lblCari.setFont(fontTebal);
        rapikanTextFieldMinimal(fieldCariKey, 175);
        JButton btnLookup = buatTombolMinimal("Cari Dokumen", ACCENT_BLUE, Color.WHITE);
        btnLookup.setToolTipText("Mencari dokumen langsung ke bucket hash (rata-rata O(1); kasus terburuk O(n))");
        btnLookup.addActionListener(e -> ujiLookupKey());
        searchGroup.add(lblCari);
        searchGroup.add(fieldCariKey);
        searchGroup.add(btnLookup);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        header.add(searchGroup, gbc);

        page.add(header, BorderLayout.NORTH);

        JPanel kiri = buatKartuMinimal(SOFT_WHITE, 12, 12);

        JPanel topForm = new JPanel(new GridBagLayout());
        topForm.setOpaque(false);
        GridBagConstraints fg = new GridBagConstraints();
        fg.gridy = 0;
        fg.insets = new Insets(0, 0, 0, 6);

        JLabel lblNama = new JLabel("Nama File:");
        lblNama.setFont(fontTebal);
        fg.gridx = 0;
        topForm.add(lblNama, fg);

        rapikanTextFieldMinimal(fieldNamaFile, 135);
        fg.gridx = 1;
        fg.weightx = 1.0;
        fg.fill = GridBagConstraints.HORIZONTAL;
        topForm.add(fieldNamaFile, fg);

        JButton btnPilihFile = buatTombolMinimal("Pilih File...", ACCENT_LIGHT, INK_CHARCOAL);
        btnPilihFile.addActionListener(e -> pilihFileDokumen());
        fg.gridx = 2;
        fg.weightx = 0.0;
        fg.fill = GridBagConstraints.NONE;
        topForm.add(btnPilihFile, fg);

        JButton btnFolderRef = buatTombolMinimal("Folder Referensi...", ACCENT_AMBER, INK_CHARCOAL);
        btnFolderRef.setToolTipText("Muat seluruh file referensi (.pdf, .docx, .pptx, .txt) dari 1 folder ke HashTable");
        btnFolderRef.addActionListener(e -> muatFolderReferensi());
        fg.gridx = 3;
        fg.insets = new Insets(0, 0, 0, 0);
        topForm.add(btnFolderRef, fg);

        JPanel tengahForm = new JPanel(new BorderLayout(0, 6));
        tengahForm.setOpaque(false);
        JLabel lblPratinjau = new JLabel("Pratinjau Teks Hasil Ekstraksi (siap dipecah jadi kata oleh MesinKata):");
        lblPratinjau.setFont(fontSubJudul);
        lblPratinjau.setForeground(INK_SUBTLE);

        areaPratinjauTeks.setLineWrap(true);
        areaPratinjauTeks.setWrapStyleWord(true);
        areaPratinjauTeks.setFont(fontTeks);
        areaPratinjauTeks.setBackground(WHITE_BG);
        areaPratinjauTeks.setForeground(INK_CHARCOAL);
        areaPratinjauTeks.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane spPratinjau = new JScrollPane(areaPratinjauTeks);
        spPratinjau.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));

        tengahForm.add(lblPratinjau, BorderLayout.NORTH);
        tengahForm.add(spPratinjau, BorderLayout.CENTER);

        JPanel bawahForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawahForm.setOpaque(false);
        JButton btnSampel = buatTombolMinimal("Isi Data Sampel", ACCENT_LIGHT, INK_CHARCOAL);
        JButton btnReset = buatTombolMinimal("Reset Form", ACCENT_LIGHT, INK_CHARCOAL);
        JButton btnSimpan = buatTombolMinimal("Simpan ke HashTable", ACCENT_GREEN, Color.WHITE);

        btnSampel.addActionListener(e -> isiDataSampel());
        btnReset.addActionListener(e -> {
            fieldNamaFile.setText("");
            areaPratinjauTeks.setText("");
        });
        btnSimpan.addActionListener(e -> simpanDokumenKeHashTable());

        bawahForm.add(btnSampel);
        bawahForm.add(btnReset);
        bawahForm.add(btnSimpan);

        kiri.add(topForm, BorderLayout.NORTH);
        kiri.add(tengahForm, BorderLayout.CENTER);
        kiri.add(bawahForm, BorderLayout.SOUTH);

        JPanel kananAtas = buatKartuMinimal(SOFT_WHITE, 10, 10);

        rapikanTabel(tabelDokumen, new int[]{165, 68, 60, 210});
        tabelDokumen.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDokumen.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelDokumen.getSelectedRow();
                if (row >= 0) {
                    String key = (String) modelTabelDok.getValueAt(row, 0);
                    fieldNamaFile.setText(key);
                    try {
                        areaPratinjauTeks.setText(hashGet(key));
                        areaPratinjauTeks.setCaretPosition(0);
                    } catch (Exception ignored) {
                    }
                }
            }
        });

        JScrollPane spDok = new JScrollPane(tabelDokumen);
        spDok.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));

        JPanel hapusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        hapusBar.setOpaque(false);
        JButton btnHapusTerpilih = buatTombolMinimal("Hapus Terpilih", ACCENT_RED, Color.WHITE);
        btnHapusTerpilih.addActionListener(e -> hapusDokumenTerpilih());
        hapusBar.add(btnHapusTerpilih);

        kananAtas.add(spDok, BorderLayout.CENTER);
        kananAtas.add(hapusBar, BorderLayout.SOUTH);

        JPanel kananBawah = buatKartuMinimal(SOFT_WHITE, 10, 10);

        lblHashMeta.setFont(fontTebal);
        lblHashMeta.setForeground(INK_CHARCOAL);

        areaBuckets.setEditable(false);
        areaBuckets.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaBuckets.setBackground(WHITE_BG);
        areaBuckets.setForeground(INK_CHARCOAL);
        areaBuckets.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane spBuckets = new JScrollPane(areaBuckets);
        spBuckets.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));

        kananBawah.add(lblHashMeta, BorderLayout.NORTH);
        kananBawah.add(spBuckets, BorderLayout.CENTER);

        JSplitPane splitKanan = new JSplitPane(JSplitPane.VERTICAL_SPLIT, kananAtas, kananBawah);
        splitKanan.setDividerLocation(265);
        splitKanan.setResizeWeight(0.52);
        splitKanan.setOpaque(false);
        splitKanan.setBorder(null);

        JSplitPane splitUtama = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, splitKanan);
        splitUtama.setDividerLocation(535);
        splitUtama.setResizeWeight(0.52);
        splitUtama.setOpaque(false);
        splitUtama.setBorder(null);

        page.add(splitUtama, BorderLayout.CENTER);
        return page;
    }

    // =========================================================================
    // 2. CEK KEMIRIPAN (SET)
    // =========================================================================
    private JPanel buatHalamanCekKemiripan() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JLabel judul = new JLabel("Cek Kemiripan 2 Dokumen (Jaccard Similarity & HashSet)");
        judul.setFont(fontJudulBesar);
        judul.setForeground(INK_CHARCOAL);
        page.add(judul, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout(0, 12));
        centerWrap.setOpaque(false);

        JPanel topCard = buatKartuMinimal(SOFT_WHITE, 12, 14);
        JPanel rowBar = new JPanel(new GridBagLayout());
        rowBar.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.insets = new Insets(0, 0, 0, 10);

        JLabel lblPilih = new JLabel("Pilih Pasangan:");
        lblPilih.setFont(fontTebal);
        g.gridx = 0;
        rowBar.add(lblPilih, g);

        JLabel l1 = new JLabel("Dokumen 1:");
        l1.setFont(fontSubJudul);
        g.gridx = 1;
        rowBar.add(l1, g);

        rapikanComboBox(comboDok1, 210);
        g.gridx = 2;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        rowBar.add(comboDok1, g);

        JLabel l2 = new JLabel("Dokumen 2:");
        l2.setFont(fontSubJudul);
        g.gridx = 3;
        g.weightx = 0.0;
        g.fill = GridBagConstraints.NONE;
        rowBar.add(l2, g);

        rapikanComboBox(comboDok2, 210);
        g.gridx = 4;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        rowBar.add(comboDok2, g);

        JButton btnHitung = buatTombolMinimal("Hitung Jaccard Similarity", ACCENT_BLUE, Color.WHITE);
        btnHitung.addActionListener(e -> hitungKemiripanDuaDokumen());
        g.gridx = 5;
        g.weightx = 0.0;
        g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(0, 0, 0, 0);
        rowBar.add(btnHitung, g);

        topCard.add(rowBar, BorderLayout.CENTER);

        JPanel hasilCard = buatKartuMinimal(SOFT_WHITE, 16, 18);

        JPanel infoAtas = new JPanel();
        infoAtas.setLayout(new BoxLayout(infoAtas, BoxLayout.Y_AXIS));
        infoAtas.setOpaque(false);

        lblPersentase.setFont(new Font(fontJudulBesar.getFamily(), Font.BOLD, 34));
        lblPersentase.setForeground(ACCENT_BLUE);

        lblStatusKemiripan.setFont(fontTebal);
        lblStatusKemiripan.setForeground(INK_CHARCOAL);

        lblDetailSet.setFont(fontSubJudul);
        lblDetailSet.setForeground(INK_SUBTLE);

        JLabel lblSama = new JLabel("Daftar Kata Kunci yang Sama (Irisan Set 1 ∩ Set 2):");
        lblSama.setFont(fontTebal);
        lblSama.setForeground(INK_CHARCOAL);

        infoAtas.add(lblPersentase);
        infoAtas.add(Box.createVerticalStrut(6));
        infoAtas.add(lblStatusKemiripan);
        infoAtas.add(Box.createVerticalStrut(10));
        infoAtas.add(lblDetailSet);
        infoAtas.add(Box.createVerticalStrut(14));
        infoAtas.add(lblSama);

        areaKataSama.setEditable(false);
        areaKataSama.setLineWrap(true);
        areaKataSama.setWrapStyleWord(true);
        areaKataSama.setFont(fontTeks);
        areaKataSama.setBackground(WHITE_BG);
        areaKataSama.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane spSama = new JScrollPane(areaKataSama);
        spSama.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));

        hasilCard.add(infoAtas, BorderLayout.NORTH);
        hasilCard.add(spSama, BorderLayout.CENTER);

        centerWrap.add(topCard, BorderLayout.NORTH);
        centerWrap.add(hasilCard, BorderLayout.CENTER);
        page.add(centerWrap, BorderLayout.CENTER);
        return page;
    }

    // =========================================================================
    // 3. FILTER STOPWORDS
    // =========================================================================
    private JPanel buatHalamanFilterStopwords() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JLabel judul = new JLabel("Filter Stopwords & Ekstraksi Kata Unik (HashSet)");
        judul.setFont(fontJudulBesar);
        judul.setForeground(INK_CHARCOAL);
        page.add(judul, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
        grid.setOpaque(false);

        JPanel kiri = buatKartuMinimal(SOFT_WHITE, 12, 12);

        JPanel tambahBar = new JPanel(new BorderLayout(8, 0));
        tambahBar.setOpaque(false);
        rapikanTextFieldMinimal(fieldTambahStopword, 180);
        JButton btnTambah = buatTombolMinimal("Tambah Stopword", ACCENT_BLUE, Color.WHITE);
        btnTambah.addActionListener(e -> aksiTambahStopword());
        tambahBar.add(fieldTambahStopword, BorderLayout.CENTER);
        tambahBar.add(btnTambah, BorderLayout.EAST);

        areaDaftarStopwords.setEditable(false);
        areaDaftarStopwords.setLineWrap(true);
        areaDaftarStopwords.setWrapStyleWord(true);
        areaDaftarStopwords.setFont(fontTeks);
        areaDaftarStopwords.setBackground(WHITE_BG);
        areaDaftarStopwords.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane spStop = new JScrollPane(areaDaftarStopwords);
        spStop.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));

        kiri.add(tambahBar, BorderLayout.NORTH);
        kiri.add(spStop, BorderLayout.CENTER);

        JPanel kanan = buatKartuMinimal(SOFT_WHITE, 12, 12);

        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        filterBar.setOpaque(false);
        rapikanComboBox(comboFilterDok, 220);
        JButton btnFilter = buatTombolMinimal("Filter Kata Unik", ACCENT_GREEN, Color.WHITE);
        btnFilter.addActionListener(e -> aksiFilterKataUnik());
        filterBar.add(comboFilterDok, BorderLayout.CENTER);
        filterBar.add(btnFilter, BorderLayout.EAST);

        areaKataUnik.setEditable(false);
        areaKataUnik.setLineWrap(true);
        areaKataUnik.setWrapStyleWord(true);
        areaKataUnik.setFont(fontTeks);
        areaKataUnik.setBackground(WHITE_BG);
        areaKataUnik.setBorder(new EmptyBorder(10, 12, 10, 12));
        areaKataUnik.setText("Pilih dokumen dari HashTable untuk menyaring kata umum.");

        JScrollPane spUnik = new JScrollPane(areaKataUnik);
        spUnik.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));

        kanan.add(filterBar, BorderLayout.NORTH);
        kanan.add(spUnik, BorderLayout.CENTER);

        grid.add(kiri);
        grid.add(kanan);
        page.add(grid, BorderLayout.CENTER);
        return page;
    }

    // =========================================================================
    // 4. KAMUS KATA (BST)
    // =========================================================================
    private JPanel buatHalamanKamusBST() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JLabel judul = new JLabel("Kamus Frekuensi Kata Terurut Alfabetis (Binary Search Tree)");
        judul.setFont(fontJudulBesar);
        judul.setForeground(INK_CHARCOAL);
        page.add(judul, BorderLayout.NORTH);

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);

        JPanel barCard = buatKartuMinimal(SOFT_WHITE, 10, 12);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);

        JLabel lSrc = new JLabel("Sumber Dokumen:");
        lSrc.setFont(fontTebal);
        rapikanComboBox(comboSumberBST, 260);
        JButton btnBangun = buatTombolMinimal("Bangun & Urutkan BST", ACCENT_BLUE, Color.WHITE);
        btnBangun.addActionListener(e -> bangunTabelBST());

        lblTotalNodeBST.setFont(fontTebal);
        lblTotalNodeBST.setForeground(INK_CHARCOAL);

        bar.add(lSrc);
        bar.add(comboSumberBST);
        bar.add(btnBangun);
        bar.add(lblTotalNodeBST);
        barCard.add(bar, BorderLayout.CENTER);

        JPanel tableCard = buatKartuMinimal(SOFT_WHITE, 10, 10);
        JTable tabelBST = new JTable(modelTabelBST);
        rapikanTabel(tabelBST, new int[]{60, 320, 180, 140});
        JScrollPane scroll = new JScrollPane(tabelBST);
        scroll.getViewport().setBackground(WHITE_BG);
        scroll.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));
        tableCard.add(scroll, BorderLayout.CENTER);

        wrap.add(barCard, BorderLayout.NORTH);
        wrap.add(tableCard, BorderLayout.CENTER);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }

    // =========================================================================
    // 5. PERINGKAT (QUICKSORT)
    // =========================================================================
    private JPanel buatHalamanPeringkat() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JLabel judul = new JLabel("Peringkat Kemiripan Seluruh Pasangan Dokumen (Quick Sort)");
        judul.setFont(fontJudulBesar);
        judul.setForeground(INK_CHARCOAL);
        page.add(judul, BorderLayout.NORTH);

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);

        JPanel barCard = buatKartuMinimal(SOFT_WHITE, 10, 12);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);

        JButton btnQuickSort = buatTombolMinimal("Bandingkan Semua & Jalankan QuickSort", ACCENT_GREEN, Color.WHITE);
        btnQuickSort.addActionListener(e -> jalankanQuickSortSemuaPasangan());

        lblInfoQuickSort.setFont(fontSubJudul);
        lblInfoQuickSort.setForeground(INK_SUBTLE);

        bar.add(btnQuickSort);
        bar.add(lblInfoQuickSort);
        barCard.add(bar, BorderLayout.CENTER);

        JPanel tableCard = buatKartuMinimal(SOFT_WHITE, 10, 10);
        JTable tabelRank = new JTable(modelTabelPeringkat);
        rapikanTabel(tabelRank, new int[]{80, 270, 270, 130, 130});
        JScrollPane scroll = new JScrollPane(tabelRank);
        scroll.getViewport().setBackground(WHITE_BG);
        scroll.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));
        tableCard.add(scroll, BorderLayout.CENTER);

        wrap.add(barCard, BorderLayout.NORTH);
        wrap.add(tableCard, BorderLayout.CENTER);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }

    // =========================================================================
    // 6. RIWAYAT (STACK)
    // =========================================================================
    private JPanel buatHalamanRiwayat() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JLabel judul = new JLabel("Riwayat Pemeriksaan Dokumen (Stack LIFO)");
        judul.setFont(fontJudulBesar);
        judul.setForeground(INK_CHARCOAL);
        page.add(judul, BorderLayout.NORTH);

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);

        JPanel barCard = buatKartuMinimal(SOFT_WHITE, 10, 12);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);

        JButton btnPop = buatTombolMinimal("Pop Riwayat Teratas (LIFO)", ACCENT_AMBER, INK_CHARCOAL);
        JButton btnKosong = buatTombolMinimal("Kosongkan Stack", ACCENT_RED, Color.WHITE);

        btnPop.addActionListener(e -> popRiwayat());
        btnKosong.addActionListener(e -> clearRiwayat());

        lblTotalStack.setFont(fontTebal);
        lblTotalStack.setForeground(INK_CHARCOAL);

        bar.add(btnPop);
        bar.add(btnKosong);
        bar.add(lblTotalStack);
        barCard.add(bar, BorderLayout.CENTER);

        JPanel tableCard = buatKartuMinimal(SOFT_WHITE, 10, 10);
        JTable tabelHist = new JTable(modelTabelRiwayat);
        rapikanTabel(tabelHist, new int[]{110, 160, 620});
        JScrollPane scroll = new JScrollPane(tabelHist);
        scroll.getViewport().setBackground(WHITE_BG);
        scroll.setBorder(new SketchOutlineBorder(INK_CHARCOAL, 1.2f, 8, 0));
        tableCard.add(scroll, BorderLayout.CENTER);

        wrap.add(barCard, BorderLayout.NORTH);
        wrap.add(tableCard, BorderLayout.CENTER);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }

    // =========================================================================
    // LOGIKA AKSI & SINKRONISASI KOMPONEN
    // =========================================================================
    private void onPindahHalaman(String kode) {
        sinkronkanComboDokumen();
        if ("HAL_3".equals(kode)) {
            muatUlangDaftarStopwords();
        } else if ("HAL_6".equals(kode)) {
            refreshRiwayatDisplay();
        }
    }

    private void sinkronkanComboDokumen() {
        String s1 = (String) comboDok1.getSelectedItem();
        String s2 = (String) comboDok2.getSelectedItem();
        String s3 = (String) comboFilterDok.getSelectedItem();
        String s4 = (String) comboSumberBST.getSelectedItem();

        comboDok1.removeAllItems();
        comboDok2.removeAllItems();
        comboFilterDok.removeAllItems();
        comboSumberBST.removeAllItems();
        comboSumberBST.addItem("[Semua Dokumen di HashTable]");

        for (String k : hashKeySet()) {
            comboDok1.addItem(k);
            comboDok2.addItem(k);
            comboFilterDok.addItem(k);
            comboSumberBST.addItem(k);
        }

        if (s1 != null) comboDok1.setSelectedItem(s1);
        if (s2 != null) comboDok2.setSelectedItem(s2);
        else if (comboDok2.getItemCount() > 1) comboDok2.setSelectedIndex(1);
        if (s3 != null) comboFilterDok.setSelectedItem(s3);
        if (s4 != null) comboSumberBST.setSelectedItem(s4);
    }

    private void pilihFileDokumen() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Pilih File Dokumen (.pdf, .docx, .pptx, .txt)");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Dokumen (*.pdf, *.docx, *.pptx, *.txt)", "pdf", "docx", "pptx", "txt"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            String isi = bacaFileEksternal(file);
            fieldNamaFile.setText(file.getName());
            areaPratinjauTeks.setText(isi);
            areaPratinjauTeks.setCaretPosition(0);
            pushRiwayat("Mengekstrak file: " + file.getName());
        } catch (Exception ex) {
            Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
            JOptionPane.showMessageDialog(this, "Gagal membaca file: " + cause.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatFolderReferensi() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Pilih Folder Bank Referensi (.pdf, .docx, .pptx, .txt)");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File folder = chooser.getSelectedFile();
        File[] files = folder.listFiles();
        if (files == null || files.length == 0) {
            JOptionPane.showMessageDialog(this, "Folder kosong.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int berhasil = 0;
        for (File f : files) {
            if (!f.isFile()) continue;
            String low = f.getName().toLowerCase();
            if (low.endsWith(".pdf") || low.endsWith(".docx") || low.endsWith(".pptx") || low.endsWith(".txt")) {
                try {
                    String isi = bacaFileEksternal(f);
                    if (isi != null && !isi.trim().isEmpty()) {
                        hashPut("[REF] " + f.getName(), isi);
                        berhasil++;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        refreshSemuaTabelDokumen();
        pushRiwayat("Memuat " + berhasil + " dokumen referensi dari folder '" + folder.getName() + "'");
        JOptionPane.showMessageDialog(this,
                "Berhasil memuat " + berhasil + " file referensi ke HashTable.",
                "Bank Referensi Lokal", JOptionPane.INFORMATION_MESSAGE);
    }

    private void isiDataSampel() {
        try {
            hashPut("makalah_citra.pdf",
                    "Pencarian informasi dan struktur data hash table mempermudah pemrosesan dokumen teks serta analisis kemiripan kata pada makalah.");
            hashPut("skripsi_budi.docx",
                    "Struktur data pohon pencarian biner dan pencarian kata digunakan untuk mengurutkan kamus istilah pada skripsi.");
            hashPut("laporan_andi.pdf",
                    "Struktur data hash table dan pencarian kata sangat efektif untuk mendeteksi kemiripan teks dokumen tugas mahasiswa.");
            fieldNamaFile.setText("laporan_andi.pdf");
            areaPratinjauTeks.setText(hashGet("laporan_andi.pdf"));
            refreshSemuaTabelDokumen();
            pushRiwayat("Memuat 3 data sampel dokumen ke HashTable");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat sampel: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanDokumenKeHashTable() {
        String nama = fieldNamaFile.getText().trim();
        String isi = areaPratinjauTeks.getText();
        if (nama.isEmpty() || isi == null || isi.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama file dan isi teks tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            hashPut(nama, isi);
            refreshSemuaTabelDokumen();
            pushRiwayat("Menyimpan dokumen '" + nama + "' ke HashTable");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusDokumenTerpilih() {
        int row = tabelDokumen.getSelectedRow();
        if (row < 0) {
            return;
        }
        String key = (String) modelTabelDok.getValueAt(row, 0);
        try {
            hashRemove(key);
            refreshSemuaTabelDokumen();
            pushRiwayat("Menghapus dokumen '" + key + "' dari HashTable");
        } catch (Exception ignored) {
        }
    }

    private void ujiLookupKey() {
        String key = fieldCariKey.getText().trim();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nama key dokumen yang ingin dicari.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int bucket = hashIndeks(key);
        String val = null;
        try {
            val = hashGet(key);
        } catch (Exception ignored) {
        }
        if (val != null) {
            JOptionPane.showMessageDialog(this,
                    "Dokumen ditemukan!\nKey: " + key
                    + "\nBucket: [" + String.format("%02d", bucket) + "]"
                    + "\nKompleksitas: rata-rata O(1) lewat indeks hash",
                    "Hasil Pencarian Dokumen", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Key '" + key + "' tidak ditemukan.\nIndeks Bucket terkait: [" + String.format("%02d", bucket) + "]",
                    "Hasil Pencarian Dokumen", JOptionPane.WARNING_MESSAGE);
        }
        pushRiwayat("Mencari dokumen '" + key + "' pada Bucket [" + String.format("%02d", bucket) + "]");
    }

    private void refreshSemuaTabelDokumen() {
        int total = hashSize();
        lblBadgeDokumen.setText(total + " Dokumen di HashTable");

        modelTabelDok.setRowCount(0);
        for (String key : hashKeySet()) {
            try {
                String teks = hashGet(key);
                int jmlToken = tokenisasi(teks).size();
                int bucket = hashIndeks(key);
                String cuplikan = teks.replaceAll("\\s+", " ").trim();
                if (cuplikan.length() > 75) {
                    cuplikan = cuplikan.substring(0, 75) + "...";
                }
                modelTabelDok.addRow(new Object[]{key, "[" + String.format("%02d", bucket) + "]", jmlToken, cuplikan});
            } catch (Exception ignored) {
            }
        }
        refreshBucketsDisplay();
        sinkronkanComboDokumen();
    }

    private void refreshBucketsDisplay() {
        int cap = hashKapasitas();
        int n = hashSize();
        double lf = hashLoadFactor();
        int persenTerisi = (int) Math.round((n * 100.0) / Math.max(1, cap));

        lblHashMeta.setText(String.format("Kapasitas: %d bucket | Data: %d | Load Factor: %.2f (Batas: 0.75) • %d%% terisi",
                cap, n, lf, persenTerisi));

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cap; i++) {
            List<String> keys = hashIsiBucket(i);
            if (keys.isEmpty()) {
                sb.append(String.format("Bucket [%02d] : kosong%n", i));
            } else {
                sb.append(String.format("Bucket [%02d] : %s%n", i, String.join(" -> ", keys)));
            }
        }
        areaBuckets.setText(sb.toString());
        areaBuckets.setCaretPosition(0);
    }

    private void hitungKemiripanDuaDokumen() {
        String d1 = (String) comboDok1.getSelectedItem();
        String d2 = (String) comboDok2.getSelectedItem();
        if (d1 == null || d2 == null) {
            JOptionPane.showMessageDialog(this, "Simpan minimal 2 dokumen terlebih dahulu pada menu 1.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Set<String> s1 = getKataUnik(tokenisasi(hashGet(d1)));
            Set<String> s2 = getKataUnik(tokenisasi(hashGet(d2)));
            Set<String> irisan = getIrisan(s1, s2);
            Set<String> gabungan = getGabungan(s1, s2);
            double skor = getJaccard(s1, s2);

            lblPersentase.setText(String.format("%.2f%%", skor));
            String status = skor >= 50.0 ? "TINGGI / PERLU DICEK" : (skor >= 20.0 ? "SEDANG" : "AMAN / ORIGINAL");
            lblStatusKemiripan.setText("Status: " + status);
            lblDetailSet.setText(String.format("Set 1 (%s): %d kata | Set 2 (%s): %d kata | Irisan: %d | Gabungan: %d",
                    d1, s1.size(), d2, s2.size(), irisan.size(), gabungan.size()));
            areaKataSama.setText(irisan.isEmpty() ? "(Tidak ada kata kunci yang sama)" : String.join(", ", irisan));
            areaKataSama.setCaretPosition(0);
            pushRiwayat("Cek kemiripan Jaccard: " + d1 + " vs " + d2 + String.format(" (%.2f%%)", skor));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghitung kemiripan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatUlangDaftarStopwords() {
        try {
            List<String> list = getStopwordsList();
            areaDaftarStopwords.setText(String.join(", ", list));
            areaDaftarStopwords.setCaretPosition(0);
        } catch (Exception ignored) {
        }
    }

    private void aksiTambahStopword() {
        String kata = fieldTambahStopword.getText().trim();
        if (kata.isEmpty()) {
            return;
        }
        try {
            if (tambahStopwordBaru(kata)) {
                fieldTambahStopword.setText("");
                muatUlangDaftarStopwords();
                pushRiwayat("Menambah stopword '" + kata.toLowerCase() + "'");
            }
        } catch (Exception ignored) {
        }
    }

    private void aksiFilterKataUnik() {
        String dok = (String) comboFilterDok.getSelectedItem();
        if (dok == null) {
            areaKataUnik.setText("Belum ada dokumen di HashTable.");
            return;
        }
        try {
            Set<String> unik = getKataUnik(tokenisasi(hashGet(dok)));
            areaKataUnik.setText("Dokumen: " + dok + "\nJumlah Kata Unik (Non-Stopword): " + unik.size()
                    + "\n--------------------------------------------\n" + String.join(", ", unik));
            areaKataUnik.setCaretPosition(0);
            pushRiwayat("Filter kata unik non-stopword pada '" + dok + "'");
        } catch (Exception ignored) {
        }
    }

    private void bangunTabelBST() {
        try {
            Object bst = buatInstance("KamusBST");
            Method mInsert = bst.getClass().getDeclaredMethod("insert", String.class);
            mInsert.setAccessible(true);

            String sumber = (String) comboSumberBST.getSelectedItem();
            if (sumber == null || "[Semua Dokumen di HashTable]".equals(sumber)) {
                for (String k : hashKeySet()) {
                    for (String tok : tokenisasi(hashGet(k))) {
                        mInsert.invoke(bst, tok);
                    }
                }
            } else {
                for (String tok : tokenisasi(hashGet(sumber))) {
                    mInsert.invoke(bst, tok);
                }
            }

            Method mInOrder = bst.getClass().getDeclaredMethod("inOrderEntri");
            Method mNode = bst.getClass().getDeclaredMethod("jumlahNodeUnik");
            Method mTotal = bst.getClass().getDeclaredMethod("totalToken");
            mInOrder.setAccessible(true);
            mNode.setAccessible(true);
            mTotal.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<Object> entriList = (List<Object>) mInOrder.invoke(bst);
            int nodeUnik = (int) mNode.invoke(bst);
            int totalTok = Math.max(1, (int) mTotal.invoke(bst));

            lblTotalNodeBST.setText("Total Node Unik BST: " + nodeUnik);
            modelTabelBST.setRowCount(0);

            Class<?> clsEntri = Class.forName("KamusBST$EntriKata");
            Field fKata = clsEntri.getDeclaredField("kata");
            Field fFreq = clsEntri.getDeclaredField("frekuensi");
            fKata.setAccessible(true);
            fFreq.setAccessible(true);

            int no = 1;
            for (Object item : entriList) {
                String kata = (String) fKata.get(item);
                int freq = (int) fFreq.get(item);
                double prop = (freq * 100.0) / totalTok;
                modelTabelBST.addRow(new Object[]{no++, kata, freq, String.format("%.2f%%", prop)});
            }
            pushRiwayat("Membangun Kamus BST (" + nodeUnik + " node unik)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membangun BST: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void jalankanQuickSortSemuaPasangan() {
        try {
            List<String> keys = new ArrayList<>(hashKeySet());
            if (keys.size() < 2) {
                lblInfoQuickSort.setText("Minimal butuh 2 dokumen di HashTable untuk membandingkan pasangan.");
                return;
            }

            Class<?> clsRank = Class.forName("PeringkatKemiripan");
            Class<?> clsHasil = Class.forName("PeringkatKemiripan$HasilBanding");
            Constructor<?> ctor = clsHasil.getDeclaredConstructor(String.class, String.class, double.class, int.class, int.class);
            ctor.setAccessible(true);

            List<Object> pasangan = new ArrayList<>();
            for (int i = 0; i < keys.size(); i++) {
                for (int j = i + 1; j < keys.size(); j++) {
                    String a = keys.get(i);
                    String b = keys.get(j);
                    Set<String> sa = getKataUnik(tokenisasi(hashGet(a)));
                    Set<String> sb = getKataUnik(tokenisasi(hashGet(b)));
                    double skor = getJaccard(sa, sb);
                    pasangan.add(ctor.newInstance(a, b, skor, getIrisan(sa, sb).size(), getGabungan(sa, sb).size()));
                }
            }

            Method mSort = clsRank.getDeclaredMethod("quickSortMenurun", List.class, int.class, int.class);
            mSort.setAccessible(true);
            mSort.invoke(null, pasangan, 0, pasangan.size() - 1);

            Field fA = clsHasil.getDeclaredField("dokA");
            Field fB = clsHasil.getDeclaredField("dokB");
            Field fP = clsHasil.getDeclaredField("persentase");
            fA.setAccessible(true);
            fB.setAccessible(true);
            fP.setAccessible(true);

            modelTabelPeringkat.setRowCount(0);
            for (int i = 0; i < pasangan.size(); i++) {
                Object obj = pasangan.get(i);
                double p = (double) fP.get(obj);
                String indikasi = p >= 50.0 ? "Tinggi" : (p >= 20.0 ? "Sedang" : "Aman");
                modelTabelPeringkat.addRow(new Object[]{
                    "#" + (i + 1),
                    fA.get(obj),
                    fB.get(obj),
                    String.format("%.2f%%", p),
                    indikasi
                });
            }
            lblInfoQuickSort.setText("Berhasil mengurutkan " + pasangan.size() + " pasangan dokumen menggunakan Quick Sort.");
            pushRiwayat("Menjalankan Quick Sort untuk " + pasangan.size() + " pasangan dokumen");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menjalankan Quick Sort: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshRiwayatDisplay() {
        List<String> list = getRiwayatList();
        lblTotalStack.setText("Total entri dalam Stack: " + list.size());
        modelTabelRiwayat.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            String posisi = (i == 0) ? "TOP (Teratas)" : "Elemen #" + (i + 1);
            modelTabelRiwayat.addRow(new Object[]{i + 1, posisi, list.get(i)});
        }
    }

    private void tampilkanAnggotaKelompok() {
        DefaultTableModel m = new DefaultTableModel(new Object[]{"No", "Nama Lengkap", "NIM"}, 0);
        for (int i = 0; i < ANGGOTA_KELOMPOK.length; i++) {
            m.addRow(new Object[]{i + 1, ANGGOTA_KELOMPOK[i][0], ANGGOTA_KELOMPOK[i][1]});
        }
        JTable tbl = new JTable(m);
        rapikanTabel(tbl, new int[]{45, 250, 125});
        JScrollPane sp = new JScrollPane(tbl);
        sp.setPreferredSize(new Dimension(440, 205));
        JOptionPane.showMessageDialog(this, sp, "Anggota Kelompok 6 — PlagiScan Lite v1.2.0", JOptionPane.PLAIN_MESSAGE);
    }

    // =========================================================================
    // KOMPONEN CUSTOM HAND-DRAWN MINIMALISM WHITE
    // =========================================================================
    private JButton buatTombolMinimal(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean pressed = getModel().isPressed();
                boolean hover = getModel().isRollover();
                int shift = pressed ? 2 : 0;
                int w = getWidth() - 4;
                int h = getHeight() - 4;

                if (!pressed) {
                    g2.setColor(SHADOW_TINT);
                    g2.fillRoundRect(3, 3, w, h, 10, 10);
                }
                g2.setColor(hover ? bg.brighter() : bg);
                g2.fillRoundRect(1 + shift, 1 + shift, w, h, 10, 10);

                g2.setColor(INK_CHARCOAL);
                g2.setStroke(new BasicStroke(1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(1 + shift, 1 + shift, w, h, 10, 10);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(fontTebal);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(6, 13, 8, 15));
        return btn;
    }

    private static class SketchOutlineBorder extends AbstractBorder {
        private final Color ink;
        private final float strokeWidth;
        private final int radius;
        private final int shadowPad;

        SketchOutlineBorder(Color ink, float strokeWidth, int radius, int shadowPad) {
            this.ink = ink;
            this.strokeWidth = strokeWidth;
            this.radius = radius;
            this.shadowPad = shadowPad;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = width - shadowPad - 1;
            int h = height - shadowPad - 1;
            g2.setColor(ink);
            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D path = new Path2D.Double();
            double midX = x + w / 2.0;
            double midY = y + h / 2.0;
            path.moveTo(x + radius, y + 1);
            path.quadTo(midX, y + 0.3, x + w - radius, y + 1);
            path.quadTo(x + w, y + 1, x + w, y + radius);
            path.quadTo(x + w - 0.3, midY, x + w, y + h - radius);
            path.quadTo(x + w, y + h, x + w - radius, y + h);
            path.quadTo(midX, y + h - 0.3, x + radius, y + h);
            path.quadTo(x + 1, y + h, x + 1, y + h - radius);
            path.quadTo(x + 1.3, midY, x + 1, y + radius);
            path.quadTo(x + 1, y + 1, x + radius, y + 1);
            g2.draw(path);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2 + shadowPad, 2 + shadowPad);
        }
    }

    private static class HandDrawnNavButton extends JButton {
        private boolean aktif = false;

        HandDrawnNavButton(String label, Font f) {
            super(label);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setPreferredSize(new Dimension(216, 38));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setFont(f);
            setForeground(INK_CHARCOAL);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 12, 0, 10));
        }

        void setAktif(boolean a) {
            this.aktif = a;
            setForeground(a ? Color.WHITE : INK_CHARCOAL);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 3;
            int h = getHeight() - 3;
            if (aktif) {
                g2.setColor(SHADOW_TINT);
                g2.fillRoundRect(3, 3, w, h, 10, 10);
                g2.setColor(INK_CHARCOAL);
                g2.fillRoundRect(1, 1, w, h, 10, 10);
                g2.drawRoundRect(1, 1, w, h, 10, 10);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(228, 228, 231));
                g2.fillRoundRect(1, 1, w, h, 10, 10);
                g2.setColor(INK_CHARCOAL);
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(1, 1, w, h, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MenuInputGUI().setVisible(true);
        });
    }
}
