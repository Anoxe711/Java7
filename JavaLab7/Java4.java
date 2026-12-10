import java.awt.*;
import java.util.function.DoubleUnaryOperator;
import javax.swing.*;

public class Java4 extends JFrame {
    private final JTextField from = new JTextField("-3.14159", 8), to = new JTextField("3.14159", 8);
    private final JComboBox<String> functions = new JComboBox<>(new String[]{"sin(x)", "sin(x*x) + cos(x*x)", "2*sin(x)+cos(2*x)"});
    private final Graph graph = new Graph();
    public Java4() {
        super("Задание 4 — Графики функций"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel controls = new JPanel(new GridLayout(2,1));
        JPanel row1 = new JPanel(), row2 = new JPanel();
        JButton plot = new JButton("Построить"), color = new JButton("Цвет кривой");
        row1.add(new JLabel("X min:")); row1.add(from); row1.add(new JLabel("X max:")); row1.add(to); row1.add(plot);
        row2.add(new JLabel("Функция:")); row2.add(functions); row2.add(color);
        controls.add(row1); controls.add(row2); add(controls,BorderLayout.NORTH); add(graph,BorderLayout.CENTER);
        plot.addActionListener(e -> updateGraph()); from.addActionListener(e -> updateGraph()); to.addActionListener(e -> updateGraph());
        functions.addActionListener(e -> updateGraph());
        color.addActionListener(e -> {Color c=JColorChooser.showDialog(this,"Цвет кривой",graph.curve.color); if(c!=null){graph.curve.color=c;graph.repaint();}});
        updateGraph(); setSize(720,520); setMinimumSize(new Dimension(500,280)); setLocationRelativeTo(null);
    }
    private void updateGraph(){
        try{
            double a=Double.parseDouble(from.getText().trim().replace(',','.')), b=Double.parseDouble(to.getText().trim().replace(',','.'));
            if(!Double.isFinite(a)||!Double.isFinite(b)||a>=b||!Double.isFinite(b-a)||Math.max(Math.abs(a),Math.abs(b))>1e6) throw new NumberFormatException();
            DoubleUnaryOperator f;
            switch(functions.getSelectedIndex()){
                case 1: f=x->Math.sin(x*x)+Math.cos(x*x); break;
                case 2: f=x->2*Math.sin(x)+Math.cos(2*x); break;
                default: f=Math::sin;
            }
            graph.curve.setData(f,a,b); graph.repaint();
        }catch(NumberFormatException ex){JOptionPane.showMessageDialog(this,"Введите конечные числа: X min < X max, |X| ≤ 1000000.","Ошибка",JOptionPane.ERROR_MESSAGE);}
    }
    static class Axis {
        double xmin,xmax,ymin,ymax;
        int x(double x,Rectangle r){return r.x+(int)Math.round((x-xmin)/(xmax-xmin)*r.width);}
        int y(double y,Rectangle r){return r.y+r.height-(int)Math.round((y-ymin)/(ymax-ymin)*r.height);}
        void draw(Graphics2D g,Rectangle r){
            for(int i=0;i<=5;i++){
                int px=r.x+i*r.width/5, py=r.y+r.height-i*r.height/5;
                g.setColor(new Color(225,225,225)); g.drawLine(px,r.y,px,r.y+r.height); g.drawLine(r.x,py,r.x+r.width,py);
                g.setColor(Color.DARK_GRAY);
                g.drawString(String.format(java.util.Locale.US,"%.2f",xmin+(xmax-xmin)*i/5),px-15,r.y+r.height+17);
                g.drawString(String.format(java.util.Locale.US,"%.2f",ymin+(ymax-ymin)*i/5),5,py+4);
            }
            g.setColor(Color.BLACK);g.drawRect(r.x,r.y,r.width,r.height);
            if(xmin<=0&&xmax>=0) g.drawLine(x(0,r),r.y,x(0,r),r.y+r.height);
            if(ymin<=0&&ymax>=0) g.drawLine(r.x,y(0,r),r.x+r.width,y(0,r));
        }
    }
    static class Curve {
        double[] xs=new double[2001], ys=new double[2001]; Color color=Color.BLUE;
        void setData(DoubleUnaryOperator f,double a,double b){for(int i=0;i<xs.length;i++){xs[i]=a+(b-a)*i/(xs.length-1);ys[i]=f.applyAsDouble(xs[i]);}}
        void draw(Graphics2D g,Axis axis,Rectangle r){
            g.setColor(color);g.setStroke(new BasicStroke(2f));
            for(int i=1;i<xs.length;i++) g.drawLine(axis.x(xs[i-1],r),axis.y(ys[i-1],r),axis.x(xs[i],r),axis.y(ys[i],r));
        }
    }
    static class Graph extends JPanel {
        final Curve curve=new Curve(); final Axis axis=new Axis();
        Graph(){setBackground(Color.WHITE);curve.setData(Math::sin,-Math.PI,Math.PI);}
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g); if(getWidth()<100||getHeight()<80)return;
            Rectangle r=new Rectangle(75,18,getWidth()-115,getHeight()-55);
            axis.xmin=curve.xs[0];axis.xmax=curve.xs[curve.xs.length-1];
            double min=0,max=0;for(double y:curve.ys){min=Math.min(min,y);max=Math.max(max,y);}
            double pad=Math.max(0.0001,(max-min)*0.1);axis.ymin=min-pad;axis.ymax=max+pad;
            Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            axis.draw(g2,r);g2.clip(r);curve.draw(g2,axis,r);g2.dispose();
        }
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new Java4().setVisible(true));}
}
