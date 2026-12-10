import java.awt.*;
import javax.swing.*;

public class Java1 extends JFrame {
    public Java1() {
        super("Задание 1 — Look and Feel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        UIManager.LookAndFeelInfo[] looks = UIManager.getInstalledLookAndFeels();
        JComboBox<String> combo = new JComboBox<>();
        for (UIManager.LookAndFeelInfo look : looks) combo.addItem(look.getName());
        JLabel label = new JLabel("Оформление:");
        JButton button = new JButton("Проверить кнопку");
        JCheckBox check = new JCheckBox("Независимый флажок");
        JRadioButton radio1 = new JRadioButton("Вариант 1", true);
        JRadioButton radio2 = new JRadioButton("Вариант 2");
        ButtonGroup group = new ButtonGroup();
        group.add(radio1); group.add(radio2);
        JPanel controls = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(label); top.add(combo); top.add(button);
        JPanel flags = new JPanel(new FlowLayout(FlowLayout.LEFT));
        flags.add(check); flags.add(radio1); flags.add(radio2);
        controls.add(top); controls.add(flags);
        String[] columns = {"Язык", "Автор", "Год"};
        String[][] data = {
            {"Си", "Деннис Ритчи", "1972"},
            {"C++", "Бьерн Страуструп", "1983"},
            {"Python", "Гвидо ван Россум", "1991"},
            {"Java", "Джеймс Гослинг", "1995"},
            {"JavaScript", "Брендон Айк", "1995"},
            {"C#", "Андерс Хейлсберг", "2001"},
            {"Scala", "Мартин Одерски", "2003"}
        };
        JTable table = new JTable(data, columns);
        table.setRowHeight(25);
        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        for (int i = 0; i < looks.length; i++) {
            if (looks[i].getClassName().equals(UIManager.getLookAndFeel().getClass().getName()))
                combo.setSelectedIndex(i);
        }
        combo.addActionListener(e -> {
            int i = combo.getSelectedIndex();
            if (i < 0) return;
            try {
                UIManager.setLookAndFeel(looks[i].getClassName());
                SwingUtilities.updateComponentTreeUI(this);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Не удалось сменить оформление: " + ex.getMessage());
            }
        });
        button.addActionListener(e -> JOptionPane.showMessageDialog(this, "Кнопка работает!"));
        setSize(650, 360);
        setLocationRelativeTo(null);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Java1().setVisible(true));
    }
}
