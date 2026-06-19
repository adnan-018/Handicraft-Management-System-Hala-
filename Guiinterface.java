package gui;
import javax.swing.*;

import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
/**
 * PROJECT : Hala Handicraft Management System
 * AUTHOR  : Adnan Aslam Rahu (25CS018)
 FEATURES:
 *  - Customer registration (username, email, password, confirm password)
 *  - Customer login validated against registered accounts
 *  - Management login uses a fixed hardcoded credential (no self-registration)
 *  - Per-item pricing with live total calculation
 *  - Delivery charges notice
 *  - Payment method: Cash on Delivery  OR  Bank Transfer (shows account details)
 */
public class Guiinterface {
    /* ── Window & routing ─────────────────────────────────────── */
    private JFrame     mainFrame;
    private JPanel     cardPanel;
    private CardLayout cardLayout;
    /* ── Registered customer store  username -> password ──────── */
    private final Map<String, String> customerAccounts = new HashMap<>();
    /* ── Order store ──────────────────────────────────────────── */
    private final List<OrderRecord> orders = new ArrayList<>();
    /* ── Product widgets (rebuilt per session) ────────────────── */
    private final Map<String, JCheckBox>  checkMap = new LinkedHashMap<>();
    private final Map<String, JTextField> qtyMap   = new LinkedHashMap<>();

    /* ── Management dashboard live labels ─────────────────────── */
    private JPanel feedPanel;
    private JLabel statTotal;
    private JLabel statDeliv;
     //  PRICING
    private static final Map<String, Integer> PRICES = new LinkedHashMap<>();
    static {
        PRICES.put("Ajrak",       3000);
        PRICES.put("Chaddars",    1800);
        PRICES.put("Shawls",      2000);
        PRICES.put("Sindhi Topi", 6000);
        PRICES.put("Handbags",    1000);
    }
    private static final int DELIVERY_CHARGE = 200;

    /* ── Bank account details shown for bank-transfer payment ─── */
    private static final String BANK_ACCOUNT = "pkBAHL123456789-1234";
    private static final String BANK_NAME    = "Al Habib Bank";
    /* ── Management credential (fixed — no self-registration) ─── */
    private static final String MGT_USER = "admin";
    private static final String MGT_PASS = "admin123";
 // color
    private static final Color C_NAVY     = new Color(28,  40,  51);
    private static final Color C_GREEN    = new Color(39,  174, 96);
    private static final Color C_BG       = new Color(245, 246, 248);
    private static final Color C_WHITE    = Color.WHITE;
    private static final Color C_BORDER   = new Color(215, 218, 224);
    private static final Color C_TEXT     = new Color(25,  25,  25);
    private static final Color C_MUTED    = new Color(105, 110, 125);
    private static final Color C_DISABLED = new Color(240, 241, 244);
    private static final Color C_ERR_BG   = new Color(253, 237, 237);
    private static final Color C_ERR_FG   = new Color(163, 45,  45);
    private static final Color C_WARN_BG  = new Color(255, 247, 230);
    private static final Color C_WARN_FG  = new Color(133, 79,  11);
    private static final Color C_OK_BG    = new Color(234, 243, 222);
    private static final Color C_OK_FG    = new Color(55,  110, 15);
    private static final Color C_INFO_BG  = new Color(230, 242, 255);
    private static final Color C_INFO_FG  = new Color(20,  90,  160);

  //FONTS
    private static final Font F_TITLE = new Font("SansSerif", Font.BOLD,  18);
    private static final Font F_HEAD  = new Font("SansSerif", Font.BOLD,  13);
    private static final Font F_BODY  = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font F_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font F_MONO  = new Font("Monospaced",Font.BOLD,  13);
//ORDER RECORD 
    static class OrderRecord {
        String customer, phone, address, time, paymentMethod;
        boolean delivery;
        Map<String, Integer> items;
        int subtotal, deliveryCharge, grandTotal;

        OrderRecord(String customer, String phone, boolean delivery,
                    String address, Map<String, Integer> items,
                    String paymentMethod, int subtotal, int deliveryCharge,
                    int grandTotal, String time) {
            this.customer      = customer;
            this.phone         = phone;
            this.delivery      = delivery;
            this.address       = address;
            this.items         = items;
            this.paymentMethod = paymentMethod;
            this.subtotal      = subtotal;
            this.deliveryCharge= deliveryCharge;
            this.grandTotal    = grandTotal;
            this.time          = time;
        }
    }
  //     BOOTSTRAP
    public Guiinterface() {
        mainFrame = new JFrame("Hala Handicraft System · ");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(540, 750);
        mainFrame.setMinimumSize(new Dimension(420, 580));
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        buildSplash();
        buildLogin();
        buildRegister();
        buildCustomer();
        buildManagement();
        mainFrame.add(cardPanel);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }
     //  SCREEN 0 · SPLASH
    private void buildSplash() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_NAVY);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.anchor = GridBagConstraints.CENTER;

        JLabel region = new JLabel("SINDH, PAKISTAN  ·  EST. 2025");
        region.setFont(new Font("SansSerif", Font.BOLD, 10));
        region.setForeground(C_GREEN);
        g.gridy = 0; g.insets = new Insets(0, 0, 10, 0);
        p.add(region, g);

        JLabel title = new JLabel("Hala Handicraft");
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        g.gridy = 1; g.insets = new Insets(0, 0, 6, 0);
        p.add(title, g);
        JLabel sub = new JLabel("Management System");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sub.setForeground(new Color(180, 190, 200));
        g.gridy = 2; g.insets = new Insets(0, 0, 50, 0);
        p.add(sub, g);
        JButton btn = makeButton("Open System", C_GREEN, Color.WHITE);
        btn.setPreferredSize(new Dimension(220, 44));
        btn.addActionListener(e -> cardLayout.show(cardPanel, "Login"));
        g.gridy = 3; g.insets = new Insets(0, 0, 18, 0);
        p.add(btn, g);
        JLabel author = new JLabel("Adnan Aslam · ");
        author.setFont(F_SMALL);
        author.setForeground(new Color(100, 115, 130));
        g.gridy = 4; g.insets = new Insets(0, 0, 0, 0);
        p.add(author, g);
        cardPanel.add(p, "Splash");
    }
//       SCREEN 1 · LOGIN
    private void buildLogin() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(C_BG);
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(C_WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(28, 28, 24, 28)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;

        JLabel heading = new JLabel("System access");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        gc.gridy = 0; gc.insets = new Insets(0, 0, 2, 0); card.add(heading, gc);

        JLabel hint = new JLabel("Sign in to your account");
        hint.setFont(F_BODY); hint.setForeground(C_MUTED);
        gc.gridy = 1; gc.insets = new Insets(0, 0, 18, 0); card.add(hint, gc);

        JTextField userField = makeInput();
        gc.gridy = 2; gc.insets = new Insets(0, 0, 3, 0); card.add(labelFor("Username"), gc);
        gc.gridy = 3; gc.insets = new Insets(0, 0, 12, 0); card.add(userField, gc);

        JPasswordField passField = new JPasswordField();
        styleInput(passField);
        gc.gridy = 4; gc.insets = new Insets(0, 0, 3, 0); card.add(labelFor("Password"), gc);
        gc.gridy = 5; gc.insets = new Insets(0, 0, 12, 0); card.add(passField, gc);

        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Customer", "Handicraft Management"});
        roleBox.setFont(F_BODY); roleBox.setBackground(C_WHITE);
        gc.gridy = 6; gc.insets = new Insets(0, 0, 3, 0); card.add(labelFor("Role"), gc);
        gc.gridy = 7; gc.insets = new Insets(0, 0, 20, 0); card.add(roleBox, gc);

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(F_SMALL); errLbl.setForeground(C_ERR_FG); errLbl.setOpaque(true);
        errLbl.setBackground(C_WHITE);
        gc.gridy = 8; gc.insets = new Insets(0, 0, 6, 0); card.add(errLbl, gc);

        JButton loginBtn = makeButton("Sign in", C_NAVY, Color.WHITE);
        loginBtn.setPreferredSize(new Dimension(284, 40));
        gc.gridy = 9; gc.insets = new Insets(0, 0, 14, 0); card.add(loginBtn, gc);

        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER);
        gc.gridy = 10; gc.insets = new Insets(0, 0, 14, 0); card.add(sep, gc);

        // Register link (customers only)
        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regRow.setOpaque(false);
        JLabel regPrompt = new JLabel("New customer?");
        regPrompt.setFont(F_SMALL); regPrompt.setForeground(C_MUTED);
        JButton regLink = new JButton("Create an account");
        regLink.setFont(F_SMALL); regLink.setForeground(C_INFO_FG);
        regLink.setBackground(C_WHITE); regLink.setBorderPainted(false);
        regLink.setFocusPainted(false); regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.addActionListener(e -> { errLbl.setText(" "); userField.setText(""); passField.setText(""); cardLayout.show(cardPanel, "Register"); });
        regRow.add(regPrompt); regRow.add(regLink);
        gc.gridy = 11; gc.insets = new Insets(0, 0, 0, 0); card.add(regRow, gc);
        
        // Management note
        JLabel mgtNote = new JLabel("Management: use admin / admin123");
        mgtNote.setFont(F_SMALL); mgtNote.setForeground(C_MUTED);
        mgtNote.setHorizontalAlignment(SwingConstants.CENTER);
        gc.gridy = 12; gc.insets = new Insets(8, 0, 0, 0); card.add(mgtNote, gc);

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            String role = (String) roleBox.getSelectedItem();
            errLbl.setBackground(C_WHITE);

            if ("Handicraft Management".equals(role)) {
                if (MGT_USER.equals(user) && MGT_PASS.equals(pass)) {
                    userField.setText(""); passField.setText("");
                    errLbl.setText(" ");
                    cardLayout.show(cardPanel, "Management");
                } else {
                    showErr(errLbl, "Invalid management credentials.");
                }
            } else {
                if (!customerAccounts.containsKey(user)) {
                    showErr(errLbl, "Account not found. Please register first.");
                } else if (!customerAccounts.get(user).equals(pass)) {
                    showErr(errLbl, "Incorrect password.");
                } else {
                    userField.setText(""); passField.setText("");
                    errLbl.setText(" ");
                    cardLayout.show(cardPanel, "Customer");
                }
            }
        });

        outer.add(card, new GridBagConstraints());
        cardPanel.add(outer, "Login");
    }
  //     SCREEN 2 · CUSTOMER REGISTRATION
    private void buildRegister() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(C_BG);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(C_WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(28, 28, 24, 28)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;

        JLabel heading = new JLabel("Create an account");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        gc.gridy = 0; gc.insets = new Insets(0, 0, 2, 0); card.add(heading, gc);

        JLabel sub = new JLabel("Customer registration");
        sub.setFont(F_BODY); sub.setForeground(C_MUTED);
        gc.gridy = 1; gc.insets = new Insets(0, 0, 18, 0); card.add(sub, gc);

        JTextField regUser  = makeInput();
        JTextField regEmail = makeInput();
        JPasswordField regPass    = new JPasswordField(); styleInput(regPass);
        JPasswordField regConfirm = new JPasswordField(); styleInput(regConfirm);

        gc.gridy = 2; gc.insets = new Insets(0,0,3,0); card.add(labelFor("Username"), gc);
        gc.gridy = 3; gc.insets = new Insets(0,0,10,0); card.add(regUser, gc);

        gc.gridy = 4; gc.insets = new Insets(0,0,3,0); card.add(labelFor("Email address"), gc);
        gc.gridy = 5; gc.insets = new Insets(0,0,10,0); card.add(regEmail, gc);

        gc.gridy = 6; gc.insets = new Insets(0,0,3,0); card.add(labelFor("Password"), gc);
        gc.gridy = 7; gc.insets = new Insets(0,0,10,0); card.add(regPass, gc);

        gc.gridy = 8; gc.insets = new Insets(0,0,3,0); card.add(labelFor("Confirm password"), gc);
        gc.gridy = 9; gc.insets = new Insets(0,0,14,0); card.add(regConfirm, gc);
        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(F_SMALL); errLbl.setForeground(C_ERR_FG);
        errLbl.setOpaque(true); errLbl.setBackground(C_WHITE);
        gc.gridy = 10; gc.insets = new Insets(0,0,6,0); card.add(errLbl, gc);

        JButton regBtn = makeButton("Register", C_GREEN, Color.WHITE);
        regBtn.setPreferredSize(new Dimension(284, 40));
        gc.gridy = 11; gc.insets = new Insets(0,0,14,0); card.add(regBtn, gc);

        JSeparator sep = new JSeparator(); sep.setForeground(C_BORDER);
        gc.gridy = 12; gc.insets = new Insets(0,0,12,0); card.add(sep, gc);

        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        backRow.setOpaque(false);
        JLabel haveAcc = new JLabel("Already have an account?");
        haveAcc.setFont(F_SMALL); haveAcc.setForeground(C_MUTED);
        JButton backLink = new JButton("Sign in");
        backLink.setFont(F_SMALL); backLink.setForeground(C_INFO_FG);
        backLink.setBackground(C_WHITE); backLink.setBorderPainted(false);
        backLink.setFocusPainted(false); backLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLink.addActionListener(e -> { errLbl.setText(" "); cardLayout.show(cardPanel, "Login"); });
        backRow.add(haveAcc); backRow.add(backLink);
        gc.gridy = 13; gc.insets = new Insets(0,0,0,0); card.add(backRow, gc);
                     
        regBtn.addActionListener(e -> {
            String user  = regUser.getText().trim();
            String email = regEmail.getText().trim();
            String pass  = new String(regPass.getPassword());
            String conf  = new String(regConfirm.getPassword());
            errLbl.setBackground(C_WHITE);

            if (user.isEmpty() || email.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
                showErr(errLbl, "All fields are required."); return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                showErr(errLbl, "Please enter a valid email address."); return;
            }
            if (pass.length() < 6) {
                showErr(errLbl, "Password must be at least 6 characters."); return;
            }
            if (!pass.equals(conf)) {
                showErr(errLbl, "Passwords do not match."); return;
            }
            if (customerAccounts.containsKey(user)) {
                showErr(errLbl, "Username already taken. Choose another."); return;
            }
            customerAccounts.put(user, pass);
            JOptionPane.showMessageDialog(mainFrame,
                "Account created successfully!\nYou can now sign in.",
                "Registration successful", JOptionPane.INFORMATION_MESSAGE);
            regUser.setText(""); regEmail.setText("");
            regPass.setText(""); regConfirm.setText("");
            errLbl.setText(" ");
            cardLayout.show(cardPanel, "Login");
        });
        outer.add(card, new GridBagConstraints());
        cardPanel.add(outer, "Register");      }
   //    SCREEN 3 · CUSTOMER ORDER FORM
    private void buildCustomer() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);
        root.add(topBar("Place an order", "Hala Handicraft",
                 () -> cardLayout.show(cardPanel, "Login")), BorderLayout.NORTH);
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(14, 14, 14, 14));
        /* ── Contact ──────────────────────────────────────────── */
        JTextField nameIn  = makeInput();
        JTextField phoneIn = makeInput();
        
        JCheckBox delivCb = new JCheckBox("Home delivery required");
        delivCb.setFont(F_BODY); delivCb.setOpaque(false); delivCb.setForeground(C_TEXT);
        delivCb.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea addrIn = new JTextArea(2, 20);
        addrIn.setFont(F_BODY); addrIn.setLineWrap(true); addrIn.setWrapStyleWord(true);
        addrIn.setEnabled(false); addrIn.setBackground(C_DISABLED);
        addrIn.setBorder(new CompoundBorder(new LineBorder(C_BORDER), new EmptyBorder(5,8,5,8)));
        JScrollPane addrScroll = new JScrollPane(addrIn);
        addrScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        addrScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JPanel addrBlock = fieldBlock("Delivery address", addrScroll);
        addrBlock.setVisible(false);
        /* Delivery charges notice */
        JLabel delivNote = makeNotice(
            "Delivery charge of Rs. " + DELIVERY_CHARGE + " will be added to your total.",
            C_WARN_BG, C_WARN_FG);
        delivNote.setVisible(false);
        delivCb.addActionListener(e -> {
            boolean sel = delivCb.isSelected();
            addrIn.setEnabled(sel); addrIn.setBackground(sel ? C_WHITE : C_DISABLED);
            addrBlock.setVisible(sel); delivNote.setVisible(sel);
            body.revalidate(); body.repaint();    });
        JPanel contactCard = sectionCard("Contact details");
        contactCard.add(fieldBlock("Full name",    nameIn));
        contactCard.add(fieldBlock("Phone number", phoneIn));
        contactCard.add(vGap(4));
        contactCard.add(delivCb); contactCard.add(vGap(6));
        contactCard.add(addrBlock);
        contactCard.add(delivNote);
        body.add(contactCard); body.add(vGap(12));
        /* ── Products with pricing ────────────────────────────── */
        JLabel totalLbl = new JLabel("Total: Rs. 0");
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalLbl.setForeground(C_TEXT);
        totalLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel delivChargeLbl = new JLabel("");
        delivChargeLbl.setFont(F_SMALL); delivChargeLbl.setForeground(C_MUTED);
        delivChargeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        delivChargeLbl.setVisible(false);

        JLabel grandLbl = new JLabel("");
        grandLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        grandLbl.setForeground(C_NAVY);
        grandLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        grandLbl.setVisible(false);
        Runnable recalc = () -> {
            int sub = 0;
            for (String item : PRICES.keySet()) {
                JCheckBox cb = checkMap.get(item);
                JTextField qf = qtyMap.get(item);
                if (cb != null && cb.isSelected() && qf != null && !qf.getText().trim().isEmpty()) {
                    try {
                        int q = Integer.parseInt(qf.getText().trim());
                        if (q > 0) sub += PRICES.get(item) * q;
                    } catch (NumberFormatException ignored) {}
                }           }
            totalLbl.setText("Subtotal: Rs. " + sub);
            boolean del = delivCb.isSelected();
            if (del) {
                int grand = sub + DELIVERY_CHARGE;
                delivChargeLbl.setText("Delivery charge: Rs. " + DELIVERY_CHARGE);
                grandLbl.setText("Grand total: Rs. " + grand);
                delivChargeLbl.setVisible(true); grandLbl.setVisible(true);
            } else {
                grandLbl.setText("Grand total: Rs. " + sub);
                delivChargeLbl.setVisible(false); grandLbl.setVisible(true);
            }
        };
        delivCb.addActionListener(e -> recalc.run());
        JPanel prodCard = sectionCard("Select items & quantities");
        // Header row
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hItem = new JLabel("Item");
        hItem.setFont(F_SMALL); hItem.setForeground(C_MUTED);
        JPanel hRight = new JPanel(new GridLayout(1, 3, 0, 0));
        hRight.setOpaque(false);
        for (String h : new String[]{"Price", "Qty", "Amount"}) {
            JLabel l = new JLabel(h, SwingConstants.CENTER);
            l.setFont(F_SMALL); l.setForeground(C_MUTED);
            hRight.add(l);
        }
        header.add(hItem, BorderLayout.WEST); header.add(hRight, BorderLayout.EAST);
        prodCard.add(header); prodCard.add(vGap(4));
        for (String item : PRICES.keySet()) {
            prodCard.add(productRow(item, PRICES.get(item), recalc));
        }
        prodCard.add(vGap(10));
        JSeparator ps = new JSeparator(); ps.setForeground(C_BORDER);
        ps.setAlignmentX(Component.LEFT_ALIGNMENT);
        ps.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        prodCard.add(ps); prodCard.add(vGap(8));
        prodCard.add(totalLbl); prodCard.add(vGap(3));
        prodCard.add(delivChargeLbl); prodCard.add(vGap(3));
        prodCard.add(grandLbl);
        body.add(prodCard); body.add(vGap(12));
        /* ── Payment method ────────────────────────────────────── */
        JPanel payCard = sectionCard("Payment method");
        JRadioButton codBtn  = new JRadioButton("Cash on delivery");
        JRadioButton bankBtn = new JRadioButton("Bank transfer");
        codBtn.setFont(F_BODY);  codBtn.setOpaque(false);  codBtn.setForeground(C_TEXT);
        bankBtn.setFont(F_BODY); bankBtn.setOpaque(false); bankBtn.setForeground(C_TEXT);
        codBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        bankBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        codBtn.setSelected(true);

        ButtonGroup payGroup = new ButtonGroup();
        payGroup.add(codBtn); payGroup.add(bankBtn);
        /* Bank details panel */
        JPanel bankDetails = new JPanel();
        bankDetails.setLayout(new BoxLayout(bankDetails, BoxLayout.Y_AXIS));
        bankDetails.setBackground(C_INFO_BG);
        bankDetails.setBorder(new CompoundBorder(
            new LineBorder(new Color(190, 220, 250), 1),
            new EmptyBorder(10, 14, 10, 14)));
        bankDetails.setAlignmentX(Component.LEFT_ALIGNMENT);
        bankDetails.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        bankDetails.setVisible(false);

        JLabel bankTitle = new JLabel("Bank transfer details");
        bankTitle.setFont(F_HEAD); bankTitle.setForeground(C_INFO_FG);
        bankTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel acctNo = new JLabel("Account No: " + BANK_ACCOUNT);
        acctNo.setFont(F_MONO); acctNo.setForeground(C_INFO_FG);
        acctNo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bankNameLbl = new JLabel("Bank: " + BANK_NAME);
        bankNameLbl.setFont(F_BODY); bankNameLbl.setForeground(C_INFO_FG);
        bankNameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        bankDetails.add(bankTitle); bankDetails.add(vGap(6));
        bankDetails.add(acctNo); bankDetails.add(vGap(2));
        bankDetails.add(bankNameLbl);
        bankBtn.addActionListener(e -> { bankDetails.setVisible(true);  payCard.revalidate(); payCard.repaint(); });
        codBtn.addActionListener (e -> { bankDetails.setVisible(false); payCard.revalidate(); payCard.repaint(); });
        payCard.add(codBtn); payCard.add(vGap(6));
        payCard.add(bankBtn); payCard.add(vGap(10));
        payCard.add(bankDetails);
        body.add(payCard); body.add(vGap(12));
        /* ── Feedback & confirm ────────────────────────────────── */
        JLabel feedback = new JLabel(" ");
        feedback.setFont(F_BODY); feedback.setOpaque(true); feedback.setBackground(C_BG);
        feedback.setBorder(new EmptyBorder(1,1,1,1));
        feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        feedback.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        body.add(feedback); body.add(vGap(6));
        JButton confirmBtn = makeButton("Confirm Purchase", C_GREEN, Color.WHITE);
        confirmBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        body.add(confirmBtn);
        confirmBtn.addActionListener(e -> {
            String name  = nameIn.getText().trim();
            String phone = phoneIn.getText().trim();
            boolean del  = delivCb.isSelected();
            String addr  = addrIn.getText().trim();
            String payMethod = codBtn.isSelected() ? "Cash on delivery" : "Bank transfer";
            if (name.isEmpty() || phone.isEmpty()) {
                setFeedback(feedback, "Please fill in your name and phone number.", C_ERR_BG, C_ERR_FG); return;
            }
            if (del && addr.isEmpty()) {
                setFeedback(feedback, "Please enter a delivery address.", C_WARN_BG, C_WARN_FG); return;       }
            Map<String, Integer> items = new LinkedHashMap<>();
            int sub = 0;
            for (String item : PRICES.keySet()) {
                JCheckBox cb = checkMap.get(item);
                JTextField qf = qtyMap.get(item);
                if (cb.isSelected() && !qf.getText().trim().isEmpty()) {
                    try {
                        int qty = Integer.parseInt(qf.getText().trim());
                        if (qty > 0) { items.put(item, qty); sub += PRICES.get(item) * qty; }
                    } catch (NumberFormatException ignored) {}
                }        }
            if (items.isEmpty()) {
                setFeedback(feedback, "Please select at least one item with a quantity.", C_WARN_BG, C_WARN_FG); return;
            }
            int dc    = del ? DELIVERY_CHARGE : 0;
            int grand = sub + dc;
            String time = new SimpleDateFormat("hh:mm a").format(new Date());
            orders.add(new OrderRecord(name, phone, del, addr, items, payMethod, sub, dc, grand, time));
            setFeedback(feedback, "Order confirmed! Details sent to the workshop.", C_OK_BG, C_OK_FG);
            // Reset
            nameIn.setText(""); phoneIn.setText(""); addrIn.setText("");
            delivCb.setSelected(false); addrBlock.setVisible(false);
            delivNote.setVisible(false);
            addrIn.setEnabled(false); addrIn.setBackground(C_DISABLED);
            checkMap.values().forEach(cb -> cb.setSelected(false));
            qtyMap.forEach((k, f) -> { f.setText(""); f.setEnabled(false); f.setBackground(C_DISABLED); });
            codBtn.setSelected(true); bankDetails.setVisible(false);
            totalLbl.setText("Subtotal: Rs. 0"); grandLbl.setVisible(false); delivChargeLbl.setVisible(false);
        });
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        root.add(scroll, BorderLayout.CENTER);
        cardPanel.add(root, "Customer");
    }
       //SCREEN 4 · MANAGEMENT DASHBOARd
    private void buildManagement() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);
        root.add(topBar("Workshop live feed", "Management dashboard",
                 () -> cardLayout.show(cardPanel, "Login")), BorderLayout.NORTH);
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(14, 14, 14, 14));
        statTotal = new JLabel("0");
        statDeliv = new JLabel("0");
        JPanel statsRow = new JPanel(new GridLayout(1, 2, 10, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsRow.add(buildStatCard("Total orders",    statTotal));
        statsRow.add(buildStatCard("Home deliveries", statDeliv));
        body.add(statsRow); body.add(vGap(12));
        JButton refreshBtn = makeButton("Refresh feed", C_NAVY, Color.WHITE);
        refreshBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        body.add(refreshBtn); body.add(vGap(12));
        feedPanel = new JPanel();
        feedPanel.setLayout(new BoxLayout(feedPanel, BoxLayout.Y_AXIS));
        feedPanel.setBackground(C_WHITE);
        feedPanel.setBorder(new LineBorder(C_BORDER, 1));
        feedPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel feedOuter = new JPanel(new BorderLayout());
        feedOuter.setOpaque(false);
        feedOuter.setAlignmentX(Component.LEFT_ALIGNMENT);
        feedOuter.add(feedPanel, BorderLayout.CENTER);
        body.add(feedOuter);
        refreshBtn.addActionListener(e -> refreshFeed());
        root.addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { refreshFeed(); }           });
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        root.add(scroll, BorderLayout.CENTER);
        cardPanel.add(root, "Management");    }
    private void refreshFeed() {
        feedPanel.removeAll();
        statTotal.setText(String.valueOf(orders.size()));
        long d = orders.stream().filter(o -> o.delivery).count();
        statDeliv.setText(String.valueOf(d));
        if (orders.isEmpty()) {
            JLabel empty = new JLabel("No orders yet — awaiting customer submissions");
            empty.setFont(F_BODY); empty.setForeground(C_MUTED);
            empty.setBorder(new EmptyBorder(24, 20, 24, 20));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            feedPanel.add(empty);
        } else {
            List<OrderRecord> rev = new ArrayList<>(orders);
            Collections.reverse(rev);
            for (int i = 0; i < rev.size(); i++) {
                feedPanel.add(orderRow(rev.get(i)));
                if (i < rev.size() - 1) {
                    JSeparator sep = new JSeparator();
                    sep.setForeground(C_BORDER);
                    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    feedPanel.add(sep);
                }
            }       }
        feedPanel.revalidate();
        feedPanel.repaint();               }
     //  COMPONENT HELPERS
    private JPanel topBar(String title, String subtitle, Runnable logout) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_WHITE);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(11, 16, 11, 16)));
        JLabel t = new JLabel(title); t.setFont(F_HEAD); t.setForeground(C_TEXT);
        JLabel s = new JLabel(subtitle); s.setFont(F_SMALL); s.setForeground(C_MUTED);
        JPanel left = new JPanel(); left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false); left.add(t); left.add(s);
        JButton out = new JButton("Sign out");
        out.setFont(F_SMALL); out.setForeground(C_MUTED); out.setBackground(C_WHITE);
        out.setBorder(new LineBorder(C_BORDER, 1)); out.setFocusPainted(false);
        out.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        out.addActionListener(e -> logout.run());
        bar.add(left, BorderLayout.WEST); bar.add(out, BorderLayout.EAST);
        return bar;     }
    private JPanel sectionCard(String heading) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JLabel lbl = new JLabel(heading);
        lbl.setFont(F_HEAD); lbl.setForeground(C_TEXT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl); card.add(vGap(10));
        return card;
    }
    private JPanel buildStatCard(String heading, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_BG);
        card.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1), new EmptyBorder(12,14,12,14)));
        JLabel h = new JLabel(heading); h.setFont(F_SMALL); h.setForeground(C_MUTED);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(C_TEXT); valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(h); card.add(vGap(4)); card.add(valueLabel);
        return card;
    }
    /** Product row: checkbox | price label | qty field | amount label */
    private JPanel productRow(String name, int unitPrice, Runnable recalc) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox cb = new JCheckBox(name);
        cb.setFont(F_BODY); cb.setOpaque(false); cb.setForeground(C_TEXT);
        checkMap.put(name, cb);
        JTextField qf = new JTextField(3);
        qf.setFont(F_BODY); qf.setEnabled(false); qf.setBackground(C_DISABLED);
        qf.setHorizontalAlignment(SwingConstants.CENTER);
        qf.setBorder(new CompoundBorder(new LineBorder(C_BORDER,1), new EmptyBorder(3,4,3,4)));
        qf.setPreferredSize(new Dimension(46, 28));
        qtyMap.put(name, qf);
        JLabel amtLbl = new JLabel("Rs. 0");
        amtLbl.setFont(F_SMALL); amtLbl.setForeground(C_MUTED);
        amtLbl.setPreferredSize(new Dimension(72, 20));
        amtLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        JLabel priceLbl = new JLabel("Rs." + unitPrice);
        priceLbl.setFont(F_SMALL); priceLbl.setForeground(C_MUTED);
        priceLbl.setPreferredSize(new Dimension(72, 20));
        priceLbl.setHorizontalAlignment(SwingConstants.CENTER);
        cb.addActionListener(e -> {
            qf.setEnabled(cb.isSelected());
            qf.setBackground(cb.isSelected() ? C_WHITE : C_DISABLED);
            if (!cb.isSelected()) { qf.setText(""); amtLbl.setText("Rs. 0"); }
            recalc.run();
        });
        qf.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                try {
                    int q = Integer.parseInt(qf.getText().trim());
                    amtLbl.setText("Rs." + (unitPrice * q));
                } catch (NumberFormatException ex) {
                    amtLbl.setText("Rs. 0");
                }
                recalc.run();
            }
        });
        JPanel right = new JPanel(new GridLayout(1, 3, 4, 0));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(220, 38));
        right.add(priceLbl); right.add(qf); right.add(amtLbl);
        row.add(cb,    BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return row;       }
    private JPanel orderRow(OrderRecord o) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_WHITE);
        p.setBorder(new EmptyBorder(12, 16, 12, 16));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false); top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JLabel nameLbl = new JLabel(o.customer);
        nameLbl.setFont(F_HEAD); nameLbl.setForeground(C_TEXT);
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightTop.setOpaque(false);
        rightTop.add(makePill(o.delivery ? "Home delivery" : "Shop pickup",
            o.delivery ? C_INFO_BG : C_OK_BG,
            o.delivery ? C_INFO_FG : C_OK_FG));
        rightTop.add(makePill(o.paymentMethod,
            "Cash on delivery".equals(o.paymentMethod) ? C_OK_BG : C_WARN_BG,
            "Cash on delivery".equals(o.paymentMethod) ? C_OK_FG : C_WARN_FG));
        JLabel timeLbl = new JLabel(o.time);
        timeLbl.setFont(F_SMALL); timeLbl.setForeground(C_MUTED);
        rightTop.add(timeLbl);
        top.add(nameLbl, BorderLayout.WEST); top.add(rightTop, BorderLayout.EAST);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        String detail = o.phone + (o.delivery && !o.address.isEmpty() ? "  ·  " + o.address : "");
        JLabel detLbl = new JLabel(detail);
        detLbl.setFont(F_SMALL); detLbl.setForeground(C_MUTED);
        detLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        StringBuilder sb = new StringBuilder();
        o.items.forEach((k, v) -> {
            if (sb.length() > 0) sb.append("  ·  ");
            sb.append(k).append(" ×").append(v);
        });
        JLabel itemLbl = new JLabel(sb.toString());
        itemLbl.setFont(F_BODY); itemLbl.setForeground(C_TEXT);
        itemLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Payment summary
        String payLine = "Subtotal: Rs." + o.subtotal;
        if (o.delivery) payLine += "  +  Delivery: Rs." + o.deliveryCharge;
        payLine += "  =  Grand total: Rs." + o.grandTotal;
        JLabel payLbl = new JLabel(payLine);
        payLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        payLbl.setForeground(C_NAVY);
        payLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(top); p.add(vGap(3)); p.add(detLbl); p.add(vGap(2));
        p.add(itemLbl); p.add(vGap(3)); p.add(payLbl);
        return p;
    }
    /* ── Micro helpers ─────────────────────────────────────────── */
    private JTextField makeInput() {
        JTextField f = new JTextField(); styleInput(f); return f;
    }
    private void styleInput(JComponent f) {
        f.setFont(F_BODY);
        f.setBorder(new CompoundBorder(new LineBorder(C_BORDER,1), new EmptyBorder(7,10,7,10)));
        f.setBackground(C_WHITE);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    private JLabel labelFor(String text) {
        JLabel l = new JLabel(text); l.setFont(F_SMALL); l.setForeground(C_MUTED); return l;
    }
    private JPanel fieldBlock(String label, JComponent input) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JLabel lbl = new JLabel(label); lbl.setFont(F_SMALL); lbl.setForeground(C_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl); p.add(vGap(3)); p.add(input); p.add(vGap(10));
        return p;
    }
    private JLabel makeNotice(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text);
        l.setFont(F_SMALL); l.setForeground(fg); l.setBackground(bg); l.setOpaque(true);
        l.setBorder(new CompoundBorder(new LineBorder(fg.brighter(), 1), new EmptyBorder(6,10,6,10)));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return l;
    }
    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(F_BODY); btn.setForeground(fg); btn.setBackground(bg);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }
    private JLabel makePill(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text);
        l.setFont(F_SMALL); l.setForeground(fg); l.setBackground(bg);
        l.setOpaque(true); l.setBorder(new EmptyBorder(3, 9, 3, 9));
        return l;
    }
    private void setFeedback(JLabel lbl, String msg, Color bg, Color fg) {
        lbl.setText(msg); lbl.setBackground(bg); lbl.setForeground(fg);
        lbl.setBorder(new CompoundBorder(new LineBorder(fg,1), new EmptyBorder(6,12,6,12)));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
    }
    private void showErr(JLabel lbl, String msg) {
        lbl.setText(msg); lbl.setForeground(C_ERR_FG); lbl.setBackground(C_ERR_BG);
        lbl.setBorder(new EmptyBorder(4, 0, 4, 0));
    }
    private Component vGap(int h) { return Box.createVerticalStrut(h); }
//MAIN 
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(Guiinterface::new);
    }
}