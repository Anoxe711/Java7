import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class Java3 extends JFrame {
    private static final int R = 12;
    private static final Font TEXT_FONT = new Font("Dialog", Font.BOLD, 15);
    private final ArrayList<Ball> balls = new ArrayList<>();
    private final Random random = new Random();
    private final JSpinner limit = new JSpinner(new SpinnerNumberModel(10, 0, 1000, 1));
    private int textX = 0;
    private final Timer timer;
    private static class Ball {
        double x,y,vx,vy;
        Ball(double x,double y,double speed) { this.x=x; this.y=y; vx=speed/Math.sqrt(2); vy=-vx; }
    }
    private final JPanel field = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.ORANGE);
            for(Ball b:balls) g2.fillOval((int)b.x-R,(int)b.y-R,2*R,2*R);
            g2.dispose();
        }
    };
    private final JPanel ticker = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setFont(TEXT_FONT); g.setColor(Color.WHITE);
            g.drawString(message(),textX,22);
        }
    };
    private String message() {
        return "Движется шариков: " + (timer.isRunning()?balls.size():0) + " | Всего: " + balls.size() + " | Максимум: " + limit.getValue();
    }
    public Java3() {
        super("Задание 3 — Анимация"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        timer=new Timer(16,e -> { move(); textX+=2; if(textX>ticker.getWidth()) textX=-ticker.getFontMetrics(TEXT_FONT).stringWidth(message()); field.repaint(); ticker.repaint(); });
        JPanel controls=new JPanel();
        JButton start=new JButton("Запуск"), stop=new JButton("Остановка"), clear=new JButton("Очистить");
        controls.add(start); controls.add(stop); controls.add(new JLabel("Максимум шариков:")); controls.add(limit); controls.add(clear);
        add(controls,BorderLayout.NORTH); field.setBackground(new Color(35,40,45)); add(field,BorderLayout.CENTER);
        ticker.setBackground(new Color(60,65,70)); ticker.setPreferredSize(new Dimension(1,34)); add(ticker,BorderLayout.SOUTH);
        start.addActionListener(e -> {timer.start(); ticker.repaint();});
        stop.addActionListener(e -> {timer.stop(); textX=8; ticker.repaint();});
        clear.addActionListener(e -> {balls.clear(); field.repaint(); ticker.repaint();});
        limit.addChangeListener(e -> {while(balls.size()>(Integer)limit.getValue()) balls.remove(balls.size()-1); field.repaint(); ticker.repaint();});
        field.addMouseListener(new MouseAdapter(){ @Override public void mouseClicked(MouseEvent e){
            if(balls.size()>=(Integer)limit.getValue() || field.getWidth()<2*R || field.getHeight()<2*R) return;
            balls.add(new Ball(R+random.nextDouble()*(field.getWidth()-2*R),R+random.nextDouble()*(field.getHeight()-2*R),1.5+random.nextDouble()*3));
            field.repaint(); ticker.repaint();
        }});
        setSize(720,500); setMinimumSize(new Dimension(580,220)); setLocationRelativeTo(null); timer.start();
    }
    private void move(){
        for(Ball b:balls){
            b.x+=b.vx; b.y+=b.vy;
            if(b.x<=R){b.x=R;b.vx=Math.abs(b.vx);} else if(b.x>=field.getWidth()-R){b.x=field.getWidth()-R;b.vx=-Math.abs(b.vx);}
            if(b.y<=R){b.y=R;b.vy=Math.abs(b.vy);} else if(b.y>=field.getHeight()-R){b.y=field.getHeight()-R;b.vy=-Math.abs(b.vy);}
        }
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new Java3().setVisible(true));}
}
