import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Java2 extends JFrame {
    private BufferedImage original, image;
    private boolean grayApplied;
    private final JLabel status = new JLabel("Откройте PNG, JPEG или GIF");
    private final JComboBox<String> filters = new JComboBox<>(new String[]{"Поворот 180°", "Оттенки серого", "Размытие 3x3"});
    private final JPanel canvas = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) return;
            double k = Math.min((double)getWidth()/image.getWidth(), (double)getHeight()/image.getHeight());
            int w = (int)Math.round(image.getWidth()*k), h = (int)Math.round(image.getHeight()*k);
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(image, (getWidth()-w)/2, (getHeight()-h)/2, w, h, null);
            g2.dispose();
        }
    };
    public Java2() {
        super("Задание 2 — Фильтры изображения");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel tools = new JPanel();
        JButton open = new JButton("Открыть"), apply = new JButton("Применить"), reset = new JButton("Сбросить");
        tools.add(open); tools.add(new JLabel("Фильтр:")); tools.add(filters); tools.add(apply); tools.add(reset);
        add(tools, BorderLayout.NORTH);
        canvas.setBackground(Color.DARK_GRAY);
        add(canvas, BorderLayout.CENTER); add(status, BorderLayout.SOUTH);
        open.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG / JPEG / GIF", "png", "jpg", "jpeg", "gif"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) load(chooser.getSelectedFile());
        });
        apply.addActionListener(e -> applyFilter());
        reset.addActionListener(e -> { if (original != null) { image = original; grayApplied = false; status.setText("Исходное изображение"); canvas.repaint(); } });
        canvas.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { applyFilter(); } });
        String[] keys = {"R", "G", "B"};
        for (int i = 0; i < keys.length; i++) {
            final int index = i;
            for (String key : new String[]{keys[i], keys[i].toLowerCase()}) {
                canvas.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key.charAt(0)), key);
                canvas.getActionMap().put(key, new AbstractAction() { public void actionPerformed(ActionEvent e) { filters.setSelectedIndex(index); } });
            }
        }
        setSize(750, 540); setLocationRelativeTo(null);
        File sample = new File("image.png");
        if (sample.isFile()) load(sample);
        else {
            try (InputStream in = Java2.class.getResourceAsStream("/image.png")) {
                if (in != null) { original = ImageIO.read(in); image = original; status.setText("Пример изображения"); }
            } catch (IOException ignored) { }
        }
    }
    private void load(File file) {
        try {
            BufferedImage loaded = ImageIO.read(file);
            if (loaded == null) throw new IOException("Неизвестный формат");
            original = loaded; image = loaded; grayApplied = false;
            status.setText(file.getName() + " — выберите фильтр и нажмите на картинку или кнопку");
            canvas.repaint();
        } catch (IOException e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE); }
    }
    private void applyFilter() {
        if (image == null) return;
        int mode = filters.getSelectedIndex();
        if (mode == 1 && grayApplied) { status.setText("Оттенки серого уже применены"); return; }
        int w = image.getWidth(), h = image.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int pixel = image.getRGB(x,y);
            if (mode == 0) result.setRGB(x,y,image.getRGB(w-1-x,h-1-y));
            else if (mode == 1) {
                int avg = (((pixel>>16)&255) + ((pixel>>8)&255) + (pixel&255))/3;
                result.setRGB(x,y,(pixel&0xFF000000)|(avg<<16)|(avg<<8)|avg);
            } else {
                int r=0,g=0,b=0,n=0;
                for (int ny=Math.max(0,y-1);ny<=Math.min(h-1,y+1);ny++)
                    for (int nx=Math.max(0,x-1);nx<=Math.min(w-1,x+1);nx++) {
                        int p=image.getRGB(nx,ny); r+=(p>>16)&255; g+=(p>>8)&255; b+=p&255; n++;
                    }
                result.setRGB(x,y,(pixel&0xFF000000)|((r/n)<<16)|((g/n)<<8)|(b/n));
            }
        }
        image=result; if(mode==1) grayApplied=true;
        status.setText("Применено: " + filters.getSelectedItem()); canvas.repaint();
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new Java2().setVisible(true)); }
}

