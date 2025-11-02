import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.regex.*;

public class WordCounterApp extends JFrame {
    private JTextArea textArea;
    private JLabel lblWords, lblChars, lblSentences, lblParagraphs;
    private JTextField searchField;
    private JLabel lblSearchResult;

    public WordCounterApp() {
        setTitle("Aplikasi Penghitung Kata");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === PANEL UTAMA ===
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        add(mainPanel, BorderLayout.CENTER);

        // === TEXT AREA + SCROLL ===
        textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // === PANEL HASIL ===
        JPanel resultPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        lblWords = new JLabel("Kata: 0");
        lblChars = new JLabel("Karakter: 0");
        lblSentences = new JLabel("Kalimat: 0");
        lblParagraphs = new JLabel("Paragraf: 0");

        resultPanel.add(lblWords);
        resultPanel.add(lblChars);
        resultPanel.add(lblSentences);
        resultPanel.add(lblParagraphs);

        mainPanel.add(resultPanel, BorderLayout.SOUTH);

        // === PANEL ATAS ===
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnCount = new JButton("Hitung");
        JButton btnSave = new JButton("Simpan ke File");

        topPanel.add(btnCount);
        topPanel.add(btnSave);

        // === FITUR PENCARIAN ===
        topPanel.add(new JLabel("Cari Kata:"));
        searchField = new JTextField(10);
        JButton btnSearch = new JButton("Cari");
        lblSearchResult = new JLabel("");
        topPanel.add(searchField);
        topPanel.add(btnSearch);
        topPanel.add(lblSearchResult);

        add(topPanel, BorderLayout.NORTH);

        // === EVENT LISTENER ===
        btnCount.addActionListener(e -> hitungSemua());
        btnSearch.addActionListener(e -> cariKata());
        btnSave.addActionListener(e -> simpanKeFile());

        // === REAL-TIME UPDATE ===
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungSemua(); }
            public void removeUpdate(DocumentEvent e) { hitungSemua(); }
            public void changedUpdate(DocumentEvent e) { hitungSemua(); }
        });
    }

    private void hitungSemua() {
        String teks = textArea.getText().trim();

        int jumlahKarakter = teks.length();
        int jumlahKata = (teks.isEmpty()) ? 0 : teks.split("\\s+").length;
        int jumlahKalimat = (teks.isEmpty()) ? 0 : teks.split("[.!?]+").length;
        int jumlahParagraf = (teks.isEmpty()) ? 0 : teks.split("\\n{2,}").length;

        lblChars.setText("Karakter: " + jumlahKarakter);
        lblWords.setText("Kata: " + jumlahKata);
        lblSentences.setText("Kalimat: " + jumlahKalimat);
        lblParagraphs.setText("Paragraf: " + jumlahParagraf);
    }

    private void cariKata() {
        String teks = textArea.getText();
        String kataDicari = searchField.getText().trim();

        if (kataDicari.isEmpty()) {
            lblSearchResult.setText("Masukkan kata!");
            return;
        }

        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(kataDicari) + "\\b", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(teks);

        int count = 0;
        while (matcher.find()) count++;

        lblSearchResult.setText("Ditemukan: " + count + " kali");
    }

    private void simpanKeFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Teks dan Hasil");

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("=== TEKS ===\n");
                writer.write(textArea.getText());
                writer.write("\n\n=== HASIL ===\n");
                writer.write(lblWords.getText() + "\n");
                writer.write(lblChars.getText() + "\n");
                writer.write(lblSentences.getText() + "\n");
                writer.write(lblParagraphs.getText() + "\n");
                writer.flush();
                JOptionPane.showMessageDialog(this, "Berhasil disimpan ke: " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan file!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WordCounterApp().setVisible(true));
    }
}
