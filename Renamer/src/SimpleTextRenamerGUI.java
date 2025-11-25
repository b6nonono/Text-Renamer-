package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class SimpleTextRenamerGUI extends JFrame {
    private JTextField filePathField;
    private JTextField oldTextField;
    private JTextField newTextField;
    private JTextArea statusArea;
    private JButton selectFileButton;
    private JButton renameButton;
    private JButton infoButton;
    
    public SimpleTextRenamerGUI() {
        setTitle("Text Renamer - 1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        createAndAddComponents();
        setVisible(true);
    }
    
    private void createAndAddComponents() {
        // Панель выбора файла
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel fileLabel = new JLabel("Файл:");
        filePathField = new JTextField(30);
        selectFileButton = new JButton("Выбрать файл");
        selectFileButton.setBackground(Color.BLUE);
        selectFileButton.setForeground(Color.WHITE);
        selectFileButton.setPreferredSize(new Dimension(120, 30));
        
        filePanel.add(fileLabel);
        filePanel.add(filePathField);
        filePanel.add(selectFileButton);
        
        // Панель старого текста
        JPanel oldTextPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel oldTextLabel = new JLabel("Старый текст:");
        oldTextField = new JTextField(40);
        oldTextPanel.add(oldTextLabel);
        oldTextPanel.add(oldTextField);
        
        // Панель нового текста
        JPanel newTextPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel newTextLabel = new JLabel("Новый текст:");
        newTextField = new JTextField(40);
        newTextPanel.add(newTextLabel);
        newTextPanel.add(newTextField);
        
        // Панель кнопки
        JPanel buttonPanel = new JPanel();
        renameButton = new JButton("Заменить текст");
        renameButton.setBackground(Color.GREEN);
        renameButton.setForeground(Color.WHITE);
        renameButton.setPreferredSize(new Dimension(150, 40));
        
        infoButton = new JButton("Информация о программе");
        infoButton.setBackground(Color.GRAY);
        infoButton.setForeground(Color.WHITE);
        infoButton.setPreferredSize(new Dimension(160, 30));
        
        buttonPanel.add(renameButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        buttonPanel.add(infoButton);
        
        // Панель статуса
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createTitledBorder("Статус операции:"));
        statusArea = new JTextArea(10, 50);
        statusArea.setEditable(false);
        statusArea.setBackground(Color.LIGHT_GRAY);
        JScrollPane scrollPane = new JScrollPane(statusArea);
        statusPanel.add(scrollPane);
        
        // Сборка главной панели
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(filePanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(oldTextPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(newTextPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(statusPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Обработчики событий
        selectFileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectFile();
            }
        });
        
        renameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                renameText();
            }
        });
        
        infoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showInfoDialog();
            }
        });
    }
    
    private void selectFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Выберите текстовый файл");
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            filePathField.setText(selectedFile.getAbsolutePath());
            logMessage("✅ Файл выбран: " + selectedFile.getName());
        }
    }
    
    private void renameText() {
        String filePath = filePathField.getText().trim();
        String oldText = oldTextField.getText().trim();
        String newText = newTextField.getText().trim();
        
        if (filePath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Выберите файл!");
            return;
        }
        
        if (oldText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите старый текст!");
            return;
        }
        
        if (newText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите новый текст!");
            return;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Файл не существует!");
            return;
        }
        
        try {
            logMessage("🔄 Начинаю обработку...");
            
            List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
            int totalLines = lines.size();
            int changes = 0;
            StringBuilder result = new StringBuilder();
            
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                String newLine = line.replace(oldText, newText);
                
                if (!newLine.equals(line)) {
                    changes++;
                    logMessage("Изменена строка " + (i + 1));
                }
                
                result.append(newLine);
                if (i < lines.size() - 1) {
                    result.append("\n");
                }
            }
            
            Files.write(Paths.get(filePath), result.toString().getBytes(StandardCharsets.UTF_8));
            
            logMessage("✅ Операция завершена!");
            logMessage("📊 Изменено " + changes + " строк из " + totalLines);
            
            JOptionPane.showMessageDialog(this, "✅ Текст успешно заменён!\nИзменено " + changes + " строк");
            
        } catch (IOException ex) {
            logMessage("❌ Ошибка: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }
    
    private void showInfoDialog() {
        String infoText = "Text Renamer — мощный и гибкий инструмент для пакетного переименования файлов.\n\n" +
                         "Замучились вручную менять названия сотен файлов? Наш ренеймер сделает это за секунды!\n\n" +
                         "Возможности:\n" +
                         "• Замена, удаление и добавление текста в внутри файлов.\n" +
                         "• Быстрая Работа.\n" +
                         "• Поддержка Большого количества текста.\n" +                          
                         "• Простой и интуитивно понятный интерфейс.\n\n" +
                         "📖 Исходный код и документация: GitHub: https://github.com/b6nonono\n" +
                         "📞 Связь с создателем: Telegram: https://t.me/nightlyswag";
        
        JTextArea textArea = new JTextArea(infoText);
        textArea.setEditable(false);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setBackground(getBackground());
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Информация о программе", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void logMessage(String message) {
        String timestamp = java.time.LocalTime.now().toString().substring(0, 8);
        statusArea.append("[" + timestamp + "] " + message + "\n");
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SimpleTextRenamerGUI();
            }
        });
    }
}