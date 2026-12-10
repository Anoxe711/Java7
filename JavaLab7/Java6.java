import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.beans.*;
import java.util.Random;
import javax.swing.*;

public class Java6 {
    public static class Dice extends JComponent {
        private Color dotsColor=Color.BLACK, faceColor=Color.WHITE;
        private int dots=1;
        private boolean active=true;
        private final Random random=new Random();
        public Dice(){
            setPreferredSize(new Dimension(105,105));
            addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){roll();}});
        }
        public Color getDotsColor(){return dotsColor;}
        public void setDotsColor(Color c){Color old=dotsColor;dotsColor=c;firePropertyChange("dotsColor",old,c);repaint();}
        public Color getFaceColor(){return faceColor;}
        public void setFaceColor(Color c){Color old=faceColor;faceColor=c;firePropertyChange("faceColor",old,c);repaint();}
        public int getDots(){return dots;}
        public void setDots(int n){if(n<1||n>6)throw new IllegalArgumentException("От 1 до 6");int old=dots;dots=n;firePropertyChange("dots",old,n);repaint();}
        public boolean isActive(){return active;}
        public void setActive(boolean value){boolean old=active;active=value;firePropertyChange("active",old,value);repaint();}
        public void roll(){if(!active||!isEnabled())return;setDots(1+random.nextInt(6));firePropertyChange("roll",0,dots);}
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int size=Math.min(getWidth(),getHeight())-8;if(size<8){g2.dispose();return;}
            int x=(getWidth()-size)/2,y=(getHeight()-size)/2;
            g2.setColor(active?faceColor:faceColor.darker());g2.fillRect(x,y,size,size);g2.setColor(Color.DARK_GRAY);g2.drawRect(x,y,size,size);
            g2.setColor(active?dotsColor:dotsColor.darker());int d=Math.max(2,size/6);
            if(dots%2==1)dot(g2,x+size/2,y+size/2,d);
            if(dots>=2){dot(g2,x+size/4,y+size/4,d);dot(g2,x+3*size/4,y+3*size/4,d);}
            if(dots>=4){dot(g2,x+3*size/4,y+size/4,d);dot(g2,x+size/4,y+3*size/4,d);}
            if(dots==6){dot(g2,x+size/4,y+size/2,d);dot(g2,x+3*size/4,y+size/2,d);}
            g2.dispose();
        }
        private void dot(Graphics2D g,int x,int y,int d){g.fillOval(x-d/2,y-d/2,d,d);}
    }
    public static class DiceBeanInfo extends SimpleBeanInfo {
        @Override public PropertyDescriptor[] getPropertyDescriptors(){
            try{
                String[] names={"dotsColor","faceColor","dots","active"};PropertyDescriptor[] p=new PropertyDescriptor[names.length];
                for(int i=0;i<names.length;i++){p[i]=new PropertyDescriptor(names[i],Dice.class);p[i].setBound(true);}return p;
            }catch(IntrospectionException e){throw new IllegalStateException(e);}
        }
        @Override public Image getIcon(int kind){
            if(kind!=ICON_COLOR_16x16&&kind!=ICON_COLOR_32x32)return null;
            int s=kind==ICON_COLOR_16x16?16:32;Image icon=loadImage("dice"+s+".gif");if(icon!=null)return icon;
            BufferedImage im=new BufferedImage(s,s,BufferedImage.TYPE_INT_RGB);Graphics g=im.getGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,s,s);g.setColor(Color.BLACK);g.drawRect(0,0,s-1,s-1);int d=s/5;g.fillOval(s/4-d/2,s/4-d/2,d,d);g.fillOval(s/2-d/2,s/2-d/2,d,d);g.fillOval(3*s/4-d/2,3*s/4-d/2,d,d);g.dispose();return im;
        }
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->{
        JFrame f=new JFrame("Задание 6 — Игральная кость");f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);Dice dice=new Dice();
        JLabel status=new JLabel("Щелкните по кости. Выпало: 1",SwingConstants.CENTER);f.add(status,BorderLayout.NORTH);f.add(dice,BorderLayout.CENTER);
        JPanel tools=new JPanel();JCheckBox active=new JCheckBox("Активна",true);JSpinner dots=new JSpinner(new SpinnerNumberModel(1,1,6,1));JButton dotColor=new JButton("Цвет точек"),faceColor=new JButton("Фон");
        tools.add(active);tools.add(dots);tools.add(dotColor);tools.add(faceColor);f.add(tools,BorderLayout.SOUTH);
        active.addActionListener(e->dice.setActive(active.isSelected()));dots.addChangeListener(e->dice.setDots((Integer)dots.getValue()));
        dice.addPropertyChangeListener("dots",e->{dots.setValue(e.getNewValue());status.setText("Выпало: "+e.getNewValue());});
        dotColor.addActionListener(e->{Color c=JColorChooser.showDialog(f,"Цвет точек",dice.getDotsColor());if(c!=null)dice.setDotsColor(c);});
        faceColor.addActionListener(e->{Color c=JColorChooser.showDialog(f,"Цвет фона",dice.getFaceColor());if(c!=null)dice.setFaceColor(c);});
        f.setSize(430,300);f.setLocationRelativeTo(null);f.setVisible(true);
    });}
}
