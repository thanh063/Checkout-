package com.shop.app;

import com.shop.infra.*;
import com.shop.model.*;
import com.shop.pricing.*;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public class GuiMain extends JFrame {
  // --- data / service ---
  private final Db db = new Db(System.getProperty("db.path", "Database/shop.db"));
  private final ProductRepoSqlite repo = new ProductRepoSqlite(db);
  private final GuiCheckoutService service = new GuiCheckoutService();

  // --- table models ---
  private final DefaultTableModel productsModel =
      new DefaultTableModel(new Object[]{"SKU","Name","Unit Price"}, 0){ public boolean isCellEditable(int r,int c){return false;} };
  private final DefaultTableModel cartModel =
      new DefaultTableModel(new Object[]{"SKU","Name","Qty","Unit","Line Total"}, 0){ public boolean isCellEditable(int r,int c){return c==2;} };

  // --- widgets ---
  private JTable productsTable, cartTable;
  private JTextField searchField;
  private JComboBox<String> strategyBox, regionBox;
  private JSlider percentSlider;
  private JTextArea receiptArea;
  private JLabel lbSubtotal, lbVat, lbShip, lbTotal;
  private TableRowSorter<TableModel> productSorter;

  // CRUD panel (nhập tay dưới bảng)
  private JTextField tfSku, tfName, tfPrice;
  private JButton btnCreate, btnUpdate, btnDelete;

  @SuppressWarnings("deprecation")
  private static final NumberFormat VND = NumberFormat.getIntegerInstance(new Locale("vi","VN"));

  public GuiMain() {
    super("Checkout Demo (SQLite + Swing)");
    setNimbusLAF();
    buildUI();
    loadProducts();
    loadRegions();
    wireShortcuts();
    recompute();
  }

  // ========================= UI =========================
  private void buildUI() {
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout(8,8));

    // Toolbar search
    JToolBar tb = new JToolBar(); tb.setFloatable(false);
    searchField = new JTextField(24);
    tb.add(new JLabel("Search: ")); tb.add(searchField);
    add(tb, BorderLayout.NORTH);

    // Left: Products + CRUD
    productsTable = new JTable(productsModel);
    productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    productsTable.setAutoCreateRowSorter(true);
    productSorter = new TableRowSorter<>(productsModel);
    productsTable.setRowSorter(productSorter);
    JScrollPane spProducts = new JScrollPane(productsTable);

    JButton btnAdd = new JButton("Thêm vào giỏ");
    JSpinner spQty = new JSpinner(new SpinnerNumberModel(1,1,999,1));
    JPanel leftFooter = new JPanel(new FlowLayout(FlowLayout.LEFT));
    leftFooter.add(new JLabel("Qty:")); leftFooter.add(spQty); leftFooter.add(btnAdd);

    tfSku = new JTextField(6); tfName = new JTextField(12); tfPrice = new JTextField(8);
    btnCreate = new JButton("Thêm (Insert)");
    btnUpdate = new JButton("Sửa (Update)");
    btnDelete = new JButton("Xóa (Delete)");
    JPanel admin = new JPanel(new FlowLayout(FlowLayout.LEFT));
    admin.add(new JLabel("SKU:"));   admin.add(tfSku);
    admin.add(new JLabel("Name:"));  admin.add(tfName);
    admin.add(new JLabel("Price:")); admin.add(tfPrice);
    admin.add(btnCreate); admin.add(btnUpdate); admin.add(btnDelete);

    JPanel leftSouth = new JPanel(new BorderLayout());
    leftSouth.add(leftFooter, BorderLayout.NORTH);
    leftSouth.add(admin, BorderLayout.SOUTH);

    JPanel left = titled("Products", spProducts, leftSouth);

    // Center: Cart
    cartTable = new JTable(cartModel);
    cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    cartTable.getColumnModel().getColumn(2).setPreferredWidth(60);
    JScrollPane spCart = new JScrollPane(cartTable);
    JButton btnRemove = new JButton("Xóa dòng (Del)");
    JPanel center = titled("Giỏ hàng", spCart, btnRemove);

    // Right: Controls + Summary + Receipt
    strategyBox = new JComboBox<>(new String[]{"NoDiscount","PercentOff","BuyXGetY(B,2,1)"});
    percentSlider = new JSlider(0, 80, 20); percentSlider.setMajorTickSpacing(20);
    percentSlider.setPaintTicks(true); percentSlider.setPaintLabels(true);
    regionBox = new JComboBox<>(new String[]{"HN","HCM","DN"});

    JButton btnCalc = new JButton("Tính tiền & In hóa đơn  (Ctrl+S = lưu)");
    receiptArea = new JTextArea(16, 40); receiptArea.setEditable(false);
    var summary = makeSummaryPanel();

    JPanel ctrl = new JPanel(new GridBagLayout());
    GridBagConstraints g = new GridBagConstraints();
    g.insets = new Insets(4,4,4,4); g.gridx=0; g.gridy=0; g.anchor=GridBagConstraints.WEST;
    ctrl.add(new JLabel("Chiến lược giá:"), g);
    g.gridy++; ctrl.add(strategyBox, g);
    g.gridy++; ctrl.add(new JLabel("PercentOff:"), g);
    g.gridy++; ctrl.add(percentSlider, g);
    g.gridy++; ctrl.add(new JLabel("Khu vực:"), g);
    g.gridy++; ctrl.add(regionBox, g);
    g.gridy++; ctrl.add(btnCalc, g);
    g.gridy++; ctrl.add(summary, g);

    JPanel right = new JPanel(new BorderLayout(4,4));
    right.add(ctrl, BorderLayout.NORTH);
    right.add(new JScrollPane(receiptArea), BorderLayout.CENTER);

    add(left, BorderLayout.WEST);
    add(center, BorderLayout.CENTER);
    add(right, BorderLayout.EAST);

    // Listeners
    searchField.getDocument().addDocumentListener(simpleListener(this::applySearch));
    btnAdd.addActionListener(e -> addSelectedProduct((Integer)spQty.getValue()));
    productsTable.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ if(e.getClickCount()==2) addSelectedProduct(1);} });
    btnRemove.addActionListener(e -> removeSelectedCartRow());
    cartModel.addTableModelListener(lvChangeRecalc());
    strategyBox.addActionListener(e -> recompute());
    percentSlider.addChangeListener(e -> { if("PercentOff".equals(strategyBox.getSelectedItem())) recompute(); });
    regionBox.addActionListener(e -> recompute());
    btnCalc.addActionListener(e -> recompute());

    // CRUD listeners
    btnCreate.addActionListener(e -> onCreate());
    btnUpdate.addActionListener(e -> onUpdate());
    btnDelete.addActionListener(e -> onDelete());
    productsTable.getSelectionModel().addListSelectionListener(ev -> {
      int vr = productsTable.getSelectedRow(); if (vr<0) return;
      int r = productsTable.convertRowIndexToModel(vr);
      tfSku.setText(productsModel.getValueAt(r,0).toString());
      tfName.setText(productsModel.getValueAt(r,1).toString());
      tfPrice.setText(productsModel.getValueAt(r,2).toString());
    });

    pack(); setLocationRelativeTo(null); setVisible(true);
  }

  private JPanel titled(String title, JComponent center, JComponent south){
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(center, BorderLayout.CENTER);
    if (south!=null) p.add(south, BorderLayout.SOUTH);
    p.setPreferredSize(new Dimension(520, 480));
    return p;
  }

  private JPanel makeSummaryPanel(){
    lbSubtotal = boldLabel("0");
    lbVat = new JLabel("0"); lbShip = new JLabel("0"); lbTotal = bigBold("0");
    JPanel p = new JPanel(new GridLayout(0,2,6,4));
    p.add(new JLabel("Subtotal:")); p.add(lbSubtotal);
    p.add(new JLabel("VAT:"));      p.add(lbVat);
    p.add(new JLabel("Shipping:")); p.add(lbShip);
    p.add(new JLabel("TOTAL:"));    p.add(lbTotal);
    return p;
  }
  private JLabel boldLabel(String s){ JLabel l=new JLabel(s); l.setFont(l.getFont().deriveFont(Font.BOLD)); return l; }
  private JLabel bigBold(String s){ JLabel l=new JLabel(s); l.setFont(l.getFont().deriveFont(Font.BOLD, l.getFont().getSize2D()+2)); return l; }

  // ========================= Actions =========================
  private void addSelectedProduct(int qty){
    int vr = productsTable.getSelectedRow();
    if (vr < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 sản phẩm ở bảng Products"); return; }
    int r = productsTable.convertRowIndexToModel(vr);
    String sku  = productsModel.getValueAt(r,0).toString();
    String name = productsModel.getValueAt(r,1).toString();
    int unit    = Integer.parseInt(productsModel.getValueAt(r,2).toString());

    for (int i=0;i<cartModel.getRowCount();i++){
      if (cartModel.getValueAt(i,0).equals(sku)){
        int newQty = Integer.parseInt(cartModel.getValueAt(i,2).toString()) + qty;
        cartModel.setValueAt(newQty, i, 2);
        updateLineTotal(i); recompute(); return;
      }
    }
    cartModel.addRow(new Object[]{sku,name,qty,unit,unit*qty});
    recompute();
  }

  private void removeSelectedCartRow(){
    int r = cartTable.getSelectedRow();
    if (r>=0) { cartModel.removeRow(r); recompute(); }
  }

  private void updateLineTotal(int row){
    int unit = Integer.parseInt(cartModel.getValueAt(row,3).toString());
    int qty  = Integer.parseInt(cartModel.getValueAt(row,2).toString());
    cartModel.setValueAt(unit * qty, row, 4);
  }

  private void applySearch(){
    String q = searchField.getText().trim();
    if (q.isEmpty()){ productSorter.setRowFilter(null); return; }
    productSorter.setRowFilter(RowFilter.regexFilter("(?i)"+ Pattern.quote(q)));
  }

  private void recompute() {
    Cart cart = new Cart();
    for (int i=0;i<cartModel.getRowCount();i++){
      String sku  = cartModel.getValueAt(i,0).toString();
      String name = cartModel.getValueAt(i,1).toString();
      int qty     = Integer.parseInt(cartModel.getValueAt(i,2).toString());
      int unit    = Integer.parseInt(cartModel.getValueAt(i,3).toString());
      cart.add(new CartItem(new Product(sku,name,unit), qty));
    }

    String opt = (String) strategyBox.getSelectedItem();
    PricingStrategy st = switch (opt) {
      case "PercentOff" -> new PercentOff(percentSlider.getValue());
      case "BuyXGetY(B,2,1)" -> new BuyXGetY("B",2,1);
      default -> new NoDiscount();
    };
    service.setStrategy(st);

    String region = (String) regionBox.getSelectedItem();
    int total = service.computeTotal(cart, region);
    receiptArea.setText(service.renderReceipt(total, cart));

    int subtotal = cart.subTotal();
    int ship = shippingFeeFor(region);
    int vat = total - (subtotal + ship);
    lbSubtotal.setText(VND.format(subtotal));
    lbVat.setText(VND.format(vat));
    lbShip.setText(VND.format(ship));
    lbTotal.setText(VND.format(total));
  }

  private int shippingFeeFor(String region){
    try (var con = db.get();
         var ps = con.prepareStatement("SELECT fee FROM region_shipping WHERE region=?")){
      ps.setString(1, region);
      try (var rs = ps.executeQuery()){ if(rs.next()) return rs.getInt(1); }
    } catch (Exception ignored){}
    return switch (region){ case "HN"->15000; case "HCM"->20000; case "DN"->25000; default->30000; };
  }

  // ========================= Loaders =========================
  private void loadProducts() {
    productsModel.setRowCount(0);
    for (var p : repo.listAll()) {
      productsModel.addRow(new Object[]{p.sku(), p.name(), p.unitPrice()});
    }
  }

  private void loadRegions() {
    try (var con = db.get(); var st = con.createStatement();
         var rs = st.executeQuery("SELECT region FROM region_shipping ORDER BY region")) {
      java.util.List<String> regions = new ArrayList<>();
      while (rs.next()) regions.add(rs.getString(1));
      if (!regions.isEmpty()) regionBox.setModel(new DefaultComboBoxModel<>(regions.toArray(new String[0])));
    } catch (Exception ignore) {}
  }

  // ========================= Shortcuts & helpers =========================
  private void wireShortcuts(){
    // Delete: xóa dòng trong giỏ
    cartTable.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "delRow");
    cartTable.getActionMap().put("delRow", new AbstractAction(){ public void actionPerformed(ActionEvent e){ removeSelectedCartRow(); }});

    // Ctrl+S: lưu hóa đơn ra file
    var root = getRootPane();
    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save");
    root.getActionMap().put("save", new AbstractAction(){ public void actionPerformed(ActionEvent e){ saveReceipt(); }});

    // Ctrl+N: hộp thoại thêm nhanh (upsert vào SQLite)
    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "newProduct");
    root.getActionMap().put("newProduct", new AbstractAction(){
      @Override public void actionPerformed(ActionEvent e){ showQuickAddDialog(); }
    });
  }

  private void saveReceipt(){
    try {
      Files.createDirectories(Paths.get("receipts"));
      String filename = "receipts/receipt-" + System.currentTimeMillis() + ".txt";
      try (var fw = new FileWriter(filename)) { fw.write(receiptArea.getText()); }
      JOptionPane.showMessageDialog(this, "Đã lưu: " + filename);
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(this, "Lỗi lưu hóa đơn: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private TableModelListener lvChangeRecalc(){
    return e -> {
      if (e.getType()==TableModelEvent.UPDATE && e.getColumn()==2 && e.getFirstRow()>=0) {
        updateLineTotal(e.getFirstRow());
      }
      recompute();
    };
  }

  private void setNimbusLAF(){
    try {
      for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
        if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
    } catch (Exception ignore) {}
  }

  private static DocumentListener simpleListener(Runnable onChange) {
    return new DocumentListener() {
      @Override public void insertUpdate(DocumentEvent e) { onChange.run(); }
      @Override public void removeUpdate(DocumentEvent e) { onChange.run(); }
      @Override public void changedUpdate(DocumentEvent e) { onChange.run(); }
    };
  }

  // ========================= CRUD (DB) =========================
  private void onCreate() {
    var p = readFormOrAlert(); if (p==null) return;
    try {
      repo.create(p);
      JOptionPane.showMessageDialog(this, "Đã thêm: " + p.sku());
      reloadProductsKeepFilter();
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Lỗi thêm: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void onUpdate() {
    var p = readFormOrAlert(); if (p==null) return;
    try {
      int n = repo.update(p);
      if (n==0) {
        int opt = JOptionPane.showConfirmDialog(this, "SKU chưa tồn tại. Thêm mới?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (opt==JOptionPane.YES_OPTION) repo.create(p);
      }
      JOptionPane.showMessageDialog(this, "Đã lưu: " + p.sku());
      reloadProductsKeepFilter();
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void onDelete() {
    String sku = tfSku.getText().trim();
    if (sku.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập SKU để xóa"); return; }
    int opt = JOptionPane.showConfirmDialog(this, "Xóa sản phẩm " + sku + "?", "Confirm", JOptionPane.YES_NO_OPTION);
    if (opt != JOptionPane.YES_OPTION) return;
    try {
      int n = repo.delete(sku);
      JOptionPane.showMessageDialog(this, n>0 ? "Đã xóa " + sku : "Không tìm thấy " + sku);
      reloadProductsKeepFilter();
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Lỗi xóa: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private Product readFormOrAlert() {
    String sku = tfSku.getText().trim();
    String name = tfName.getText().trim();
    String priceStr = tfPrice.getText().trim();
    if (sku.isEmpty() || name.isEmpty() || priceStr.isEmpty()){
      JOptionPane.showMessageDialog(this, "Điền đủ SKU/Name/Price"); return null;
    }
    int price;
    try { price = Integer.parseInt(priceStr); }
    catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Price phải là số nguyên VND"); return null; }
    if (price < 0) { JOptionPane.showMessageDialog(this, "Price >= 0"); return null; }
    return new Product(sku, name, price);
  }

  private void reloadProductsKeepFilter(){
    String q = searchField.getText();
    loadProducts();
    searchField.setText(q);
    applySearch();
  }

  // === Hộp thoại thêm nhanh (Ctrl+N) – upsert vào SQLite ===
  private void showQuickAddDialog(){
    JTextField fSku = new JTextField(8);
    JTextField fName = new JTextField(14);
    JSpinner spPrice = new JSpinner(new SpinnerNumberModel(10000, 0, 10_000_000, 1000));
    JPanel p = new JPanel(new GridLayout(0,2,6,6));
    p.add(new JLabel("SKU:"));   p.add(fSku);
    p.add(new JLabel("Name:"));  p.add(fName);
    p.add(new JLabel("Price:")); p.add(spPrice);

    int ok = JOptionPane.showConfirmDialog(this, p, "Thêm sản phẩm (Ctrl+N)",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (ok == JOptionPane.OK_OPTION){
      String sku = fSku.getText().trim();
      String name = fName.getText().trim();
      int price = ((Number)spPrice.getValue()).intValue();
      if (sku.isEmpty() || name.isEmpty()){
        JOptionPane.showMessageDialog(this, "SKU/Name không được trống"); return;
      }
      try {
        repo.upsert(new Product(sku, name, price)); // lưu/ cập nhật trực tiếp vào SQLite
        JOptionPane.showMessageDialog(this, "Đã lưu: " + sku);
        reloadProductsKeepFilter();
      } catch (RuntimeException ex){
        JOptionPane.showMessageDialog(this, "Lỗi lưu: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  public static void main(String[] args) { SwingUtilities.invokeLater(GuiMain::new); }
}
