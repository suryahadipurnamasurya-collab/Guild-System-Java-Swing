import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

// ============================================================
// Nama : Suryahadi Purnama
// NIM  : 25051204402
// Fitur: Manual Stat Input & Role Selection
// ============================================================

abstract class Hero {
    protected String id, nama, elemen;
    protected int level;
    protected double attack, defense;

    public Hero(String id, String nama, String elemen, int level, double attack, double defense) {
        this.id = id; this.nama = nama; this.elemen = elemen;
        this.level = level; this.attack = attack; this.defense = defense;
    }

    public abstract String getRole();
    public abstract String getActionString();
    public abstract double hitungPower();

    public String getId() { return id; }
    public String getNama() { return nama; }
}

class Warrior extends Hero {
    private double shield;
    public Warrior(String id, String n, String e, int l, double a, double d, double s) {
        super(id, n, e, l, a, d); this.shield = s;
    }
    @Override public String getRole() { return "WARRIOR"; }
    @Override public String getActionString() { return " menghentakkan perisai dan menebas pedang!"; }
    @Override public double hitungPower() { return (attack + defense + shield) * (1 + (level * 0.1)); }
}

class Mage extends Hero {
    private double magic;
    public Mage(String id, String n, String e, int l, double a, double d, double m) {
        super(id, n, e, l, a, d); this.magic = m;
    }
    @Override public String getRole() { return "MAGE"; }
    @Override public String getActionString() { return " merapal mantra Badai Es dan Meteor!"; }
    @Override public double hitungPower() { return (attack + (magic * 2)) * (1 + (level * 0.15)); }
}

class Assassin extends Hero {
    private double crit;
    public Assassin(String id, String n, String e, int l, double a, double d, double c) {
        super(id, n, e, l, a, d); this.crit = c;
    }
    @Override public String getRole() { return "ASSASSIN"; }
    @Override public String getActionString() { return " menghilang dan menebas dari titik buta!"; }
    @Override public double hitungPower() { return (attack * (1 + crit)) + (level * 15); }
}

public class GuildSystemSuryahadi extends JFrame {
    private Hero[] guild = new Hero[100];
    private int counter = 0;
    private DefaultTableModel tableModel;
    private JTextArea battleLog;

    public GuildSystemSuryahadi() {
        // Data Awal Berdasarkan User Data
        guild[counter++] = new Warrior("25051204386", "Halim", "Tanah", 60, 480, 420, 350);
        guild[counter++] = new Mage("25051204390", "Ray", "Air", 58, 130, 110, 980);
        guild[counter++] = new Assassin("25051204388", "Nadhif", "Api", 62, 580, 90, 0.5);

        setTitle("SURYAHADI'S GUILD - 25051204402");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- UI Components ---
        tableModel = new DefaultTableModel(new String[]{"NIM", "NAMA", "ROLE", "POWER"}, 0);
        JTable table = new JTable(tableModel);
        updateTable();

        battleLog = new JTextArea();
        battleLog.setBackground(Color.BLACK);
        battleLog.setForeground(Color.GREEN);
        battleLog.setEditable(false);

        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 5, 5));
        pnlCenter.add(new JScrollPane(table));
        pnlCenter.add(new JScrollPane(battleLog));
        add(pnlCenter, BorderLayout.CENTER);

        // --- Buttons ---
        JPanel pnlSide = new JPanel(new GridLayout(6, 1, 5, 5));
        JButton btnAdd = new JButton("Rekrut Hero");
        JButton btnSort = new JButton("Sortir Power");
        JButton btnSearch = new JButton("Cari NIM");
        JButton btnDuel = new JButton("PERANG!");
        JButton btnDelete = new JButton("Pecat Terakhir");
        
        pnlSide.add(btnAdd); pnlSide.add(btnSort); pnlSide.add(btnSearch); 
        pnlSide.add(btnDuel); pnlSide.add(btnDelete);
        add(pnlSide, BorderLayout.EAST);

        // --- Events ---
        btnAdd.addActionListener(e -> showAddDialog());
        btnSort.addActionListener(e -> {
            // Bubble Sort Implementation
            for (int i = 0; i < counter - 1; i++) {
                for (int j = 0; j < counter - i - 1; j++) {
                    if (guild[j].hitungPower() < guild[j + 1].hitungPower()) {
                        Hero temp = guild[j]; guild[j] = guild[j + 1]; guild[j + 1] = temp;
                    }
                }
            }
            updateTable();
            battleLog.setText(">> Guild diurutkan berdasarkan pahlawan terkuat!");
        });
        
        btnSearch.addActionListener(e -> {
            String cari = JOptionPane.showInputDialog("Masukkan NIM:");
            for (int i = 0; i < counter; i++) {
                if (guild[i].getId().equals(cari)) {
                    battleLog.setText(">> DITEMUKAN: " + guild[i].getNama() + " (" + guild[i].getRole() + ")");
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "NIM Tidak Ditemukan.");
        });

        btnDuel.addActionListener(e -> runBattle());
        btnDelete.addActionListener(e -> {
            if (counter > 0) { counter--; updateTable(); battleLog.setText(">> Hero dilepas."); }
        });
    }

    // MODAL INPUT BARU: UNTUK MENGATUR ROLE & KEKUATAN
    private void showAddDialog() {
        JDialog dialog = new JDialog(this, "Rekrut Hero Baru", true);
        dialog.setLayout(new GridLayout(8, 2, 5, 5));
        dialog.setSize(400, 400);

        JTextField txtID = new JTextField();
        JTextField txtNama = new JTextField();
        String[] roles = {"Warrior", "Mage", "Assassin"};
        JComboBox<String> cbRole = new JComboBox<>(roles);
        JTextField txtAtk = new JTextField("100");
        JTextField txtDef = new JTextField("100");
        JTextField txtSpec = new JTextField("50"); // Shield/Magic/Crit

        dialog.add(new JLabel(" NIM:")); dialog.add(txtID);
        dialog.add(new JLabel(" Nama:")); dialog.add(txtNama);
        dialog.add(new JLabel(" Role:")); dialog.add(cbRole);
        dialog.add(new JLabel(" Attack:")); dialog.add(txtAtk);
        dialog.add(new JLabel(" Defense:")); dialog.add(txtDef);
        dialog.add(new JLabel(" Stat Khusus:")); dialog.add(txtSpec);

        JButton btnSave = new JButton("Simpan");
        btnSave.addActionListener(e -> {
            try {
                String id = txtID.getText();
                String nm = txtNama.getText();
                double atk = Double.parseDouble(txtAtk.getText());
                double def = Double.parseDouble(txtDef.getText());
                double spec = Double.parseDouble(txtSpec.getText());
                int roleIdx = cbRole.getSelectedIndex();

                if (roleIdx == 0) guild[counter++] = new Warrior(id, nm, "Fisik", 50, atk, def, spec);
                else if (roleIdx == 1) guild[counter++] = new Mage(id, nm, "Elemen", 50, atk, def, spec);
                else guild[counter++] = new Assassin(id, nm, "Gelap", 50, atk, def, spec);

                updateTable();
                dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Input Angka Salah!"); }
        });

        dialog.add(new JLabel("")); dialog.add(btnSave);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < counter; i++) {
            tableModel.addRow(new Object[]{guild[i].getId(), guild[i].getNama(), guild[i].getRole(), String.format("%.1f", guild[i].hitungPower())});
        }
    }

    private void runBattle() {
        if (counter < 2) return;
        Random r = new Random();
        int i1 = r.nextInt(counter), i2;
        do { i2 = r.nextInt(counter); } while (i1 == i2);
        
        Hero h1 = guild[i1], h2 = guild[i2];
        battleLog.setText("BATTLE: " + h1.getNama() + " vs " + h2.getNama() + "\n");
        battleLog.append(h1.getNama() + h1.getActionString() + "\n");
        battleLog.append(h2.getNama() + h2.getActionString() + "\n");
        battleLog.append("PEMENANG: " + (h1.hitungPower() > h2.hitungPower() ? h1.getNama() : h2.getNama()).toUpperCase());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuildSystemSuryahadi().setVisible(true));
    }
}